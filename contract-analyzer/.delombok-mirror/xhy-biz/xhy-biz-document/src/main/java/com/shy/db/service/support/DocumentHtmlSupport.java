package com.shy.db.service.support;

import com.shy.common.util.AssertUtils;
import com.shy.common.util.ArticleContentUtil;
import com.shy.common.util.XhyStorageUrlUtils;
import com.shy.db.entity.XhyOfficialDocument;
import com.shy.db.entity.XhyOfficialDocumentTemplate;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 公文渲染：预览（接口 7 / 详情 previewHtml）与出件 PDF **共用同一套**，保证"预览=成稿"。
 * <p>
 * 版式按《协会红头文件各要素字体字号一览》落地（表里给的是磅值，CSS 直接写 pt，不经 px 折算）：
 * 发文机关标志（方正小标宋简体·红色·初号/小初·上距版心上缘 35mm）→ 发文字号（仿宋三号·居中·标志下空两行）
 * → 红色分隔线 → 标题（方正小标宋简体二号·居中·线下空两行）
 * → 正文（仿宋三号·两端对齐·首行缩进 2 字符·固定行距 30 磅，段首序号决定 黑体/楷体/仿宋加粗）
 * → 落款机关 + 成文日期（仿宋三号·右对齐）。
 * 字体族一律「国标字体名在前、{@code xhy-simfang} 兜底在后」：预览端装了对应字体就是真字形，
 * 而 PDF 渲染器只注册了 {@code xhy-simfang}，匹配不到会自动落回仿宋，不会出乱码。
 * <p>
 * ⚠️ 顺序必须是「变量值先转义 → 再替换 → 最后清洗整个 body」，否则存进变量值里的 HTML 会绕过清洗
 * （存储型 XSS 直接打审批人）：{@code docNo}/{@code title}/{@code signOrg} 都是用户可编辑字段。
 * <p>
 * 为什么清洗的是 body 片段、随后才套外层样式：外层 {@code <style>}/{@code <html>} 由本类硬编码产出，
 * 不含任何用户输入；若把外层一起丢给 {@link Safelist}，样式会被整段剥掉，版式就没了。
 */
@Component
public class DocumentHtmlSupport {

    /** A4 宽度（96dpi），与项目其它 PDF 出件口径一致 */
    public static final float PAGE_WIDTH_PX = 794F;
    /** 版心左右内边距（px）：落款右对齐边界与盖章 X 位置都按它推算，盖章侧引用本常量 */
    public static final float DOC_PADDING_X_PX = 56F;
    /** 至少按一页 A4 高度输出，短公文不留空白页 */
    public static final float MIN_PAGE_HEIGHT_PX = 1123F;
    /** 高度测量上限，防异常模板撑爆 PDF */
    public static final float MAX_PAGE_HEIGHT_PX = 20000F;

    /** 落款容器锚点：二期盖章要在落款处定位，保留这个 id 方便后续演进为固定章位 */
    private static final String SEAL_ANCHOR_ID = "xhy-seal-anchor";

    /*
     * 字体族：国标字体名放最前、xhy-simfang 兜底放最后。
     * 浏览器预览用的是打开预览那台机器的系统字体（装了方正小标宋简体/黑体/楷体就是真字形）；
     * PDF 渲染器（HtmlPdfUtils.renderSimple）只注册了 xhy-simfang 一个中文别名，前面几个字体名匹配不到时
     * 会自动落到它身上 —— 所以出件不会出乱码方块，只是统一按仿宋排。
     */
    /** 仿宋（正文/发文字号/落款，表里的主力字体） */
    private static final String FONT_FANGSONG = "'仿宋','FangSong','仿宋_GB2312','xhy-simfang',serif";
    /** 方正小标宋简体（发文机关标志与标题） */
    private static final String FONT_XIAOBIAOSONG = "'方正小标宋简体','FZXiaoBiaoSong-B05S','xhy-simfang',serif";
    /** 黑体（一级标题） */
    private static final String FONT_HEITI = "'黑体','SimHei','xhy-simfang',serif";
    /** 楷体（二级标题） */
    private static final String FONT_KAITI = "'楷体','KaiTi','楷体_GB2312','xhy-simfang',serif";

    /** 字号（pt）：三号 16 磅，表里正文/文号/落款/各级标题都是三号 */
    private static final int FONT_SIZE_PT_SAN_HAO = 16;
    /** 二号 22 磅：标题 */
    private static final int FONT_SIZE_PT_ER_HAO = 22;
    /** 小初 36 磅：发文机关标志名称较长时用 */
    private static final int FONT_SIZE_PT_XIAO_CHU = 36;
    /** 初号 42 磅：发文机关标志名称较短时用 */
    private static final int FONT_SIZE_PT_CHU = 42;
    /** 正文固定行距（磅）：表要求 29—30 磅，取上限 30 磅（写死行距，不随字号放大而变） */
    private static final int LINE_HEIGHT_PT = 30;
    /** 一个「空行」的间距（磅）：表里的「空一行/空两行」都按 1 个行距乘，与正文固定行距保持一致 */
    private static final int BLANK_LINE_PT = LINE_HEIGHT_PT;
    /** 发文机关标志上距版心上缘（mm）：表给 35mm，CSS 直接用 mm 单位，换算交给渲染器 */
    private static final int HEAD_TOP_MARGIN_MM = 35;
    /** 发文机关标志的字号档位：名称 ≤8 字用初号，更多用小初（国标只给「初号至小初」区间，取两端最稳） */
    private static final int HEAD_NAME_CHU_HAO_MAX_LENGTH = 8;

    /** 承载正文段落的块级标签：只有「没有块级子节点」的叶子段落才参与分级标题判定 */
    private static final Set<String> CONTENT_BLOCK_TAGS = new HashSet<>(Arrays.asList(
            "p", "div", "section", "article", "h1", "h2", "h3", "h4", "h5", "h6"));
    /*
     * 正文分级标题只看「段首序号」：一、→ 一级， （一）→ 二级， 1./（1）→ 三、四级。
     * 用 lookingAt() 从段首匹配（不是全文 contains）；段首允许空白、全角空格与 &nbsp;（U+00A0，
     * 富文本编辑器缩进常用它，Java 的 \s 不覆盖，必须单独列）。
     */
    /** 一级标题：一、二、…（段首中文序号 + 顿号） */
    private static final Pattern CONTENT_H1_PATTERN =
            Pattern.compile("[\\s\\u3000\\u00A0]*[一二三四五六七八九十百]+、");
    /** 二级标题：（一）（二）…（段首中文序号 + 括号） */
    private static final Pattern CONTENT_H2_PATTERN =
            Pattern.compile("[\\s\\u3000\\u00A0]*[（(][一二三四五六七八九十百]+[）)]");
    /** 三、四级标题：1. / 1、 / （1）（段首阿拉伯数字 + 点/顿号/括号） */
    private static final Pattern CONTENT_H3_PATTERN =
            Pattern.compile("[\\s\\u3000\\u00A0]*(\\d+[.．、]|[（(]\\d+[）)])");
    /** 一级标题 class：套黑体 */
    private static final String CONTENT_H1_CLASS = "xhy-doc-h1";
    /** 二级标题 class：套楷体 */
    private static final String CONTENT_H2_CLASS = "xhy-doc-h2";
    /** 三、四级标题 class：仿宋加粗 */
    private static final String CONTENT_H3_CLASS = "xhy-doc-h3";

    /** 富文本里可能出现的样式攻击，与 FormSignServiceImpl 同一套口径 */
    private static final Pattern UNSAFE_STYLE_PATTERN = Pattern.compile(
            "(?i)(expression\\s*\\(|javascript\\s*:|vbscript\\s*:|behavior\\s*:|-moz-binding|@import|url\\s*\\()");

    private static final String DATE_PATTERN = "yyyy年M月d日";

    /**
     * 渲染完整公文 HTML（已清洗、变量已替换）。
     *
     * @param document 公文主体（变量取数来源）
     * @param template 公文模板（红头文字/落款机关，已校验属本协会且未删）
     * @param content  正文 HTML 原文（含 {{变量}}）；为空时按 content_url 去 COS 取
     */
    public String render(XhyOfficialDocument document, XhyOfficialDocumentTemplate template, String content) {
        String body = buildBody(document, template, content);
        // 最后一步统一净化：模板里的红头文字、变量值、正文富文本都在这一步过安全检查
        return wrapPdfHtml(sanitize(body));
    }

    /** 正文读取：content 为空时回 COS 取；取不到就报错，不生成半截 PDF */
    public String resolveContent(String contentUrl, String content) {
        if (StringUtils.isNotBlank(content)) {
            return content;
        }
        // ArticleContentUtil 读失败返空串不抛，判空必须自己来
        String fetched = ArticleContentUtil.getContent(contentUrl);
        AssertUtils.error(StringUtils.isBlank(fetched), "正文读取失败，请稍后重试");
        return fetched;
    }

    /** 组装红头 + 文号 + 红色分隔线 + 标题 + 正文 + 落款机关与成文日期（落款容器带盖章锚点） */
    private String buildBody(XhyOfficialDocument document, XhyOfficialDocumentTemplate template, String content) {
        String rawHeadText = StringUtils.trimToEmpty(template.getHeadText());
        String headText = escape(rawHeadText);
        // 落款机关：公文上填的优先，没填回退模板默认名（二期盖章定位也按这个顺序取关键字）
        String signOrg = StringUtils.defaultIfBlank(StringUtils.trimToEmpty(document.getSignOrg()),
                StringUtils.trimToEmpty(template.getOrgName()));
        String signDateText = formatDate(document.getSignDate());

        StringBuilder html = new StringBuilder(1024);
        html.append("<div class=\"xhy-doc\">");
        // 红头文字：模板配置项，独立成行居中；字号按名称长短在初号/小初之间选一档（表：初号至小初，按名称长短调整）
        if (StringUtils.isNotBlank(headText)) {
            // 字数按「码点」数，避免生僻字被按 2 个 char 算进去把档位判大
            boolean shortName = rawHeadText.codePointCount(0, rawHeadText.length()) <= HEAD_NAME_CHU_HAO_MAX_LENGTH;
            html.append("<div class=\"xhy-doc-head ").append(shortName ? "xhy-doc-head--chu" : "xhy-doc-head--xiaochu")
                    .append("\">").append(headText).append("</div>");
        }
        // 发文字号在红头之下、红色分隔线之上（GB/T 9704 版式顺序：机关标志 → 发文字号 → 分隔线 → 标题）
        html.append("<div class=\"xhy-doc-no\">").append(escape(StringUtils.trimToEmpty(document.getDocNo())))
                .append("</div>");
        // 分隔线独立成行：原来挂在红头的 border-bottom 上，导致文号只能排在线下面
        html.append("<div class=\"xhy-doc-rule\"></div>");
        html.append("<div class=\"xhy-doc-title\">").append(escape(StringUtils.trimToEmpty(document.getTitle())))
                .append("</div>");
        html.append("<div class=\"xhy-doc-content\">")
                // 变量替换完再给分级标题段落打 class：字体统一由外层 CSS 控制，正文 HTML 本身不改
                .append(markContentHeadings(replaceVariables(content, document, template)))
                .append("</div>");
        // 落款：右侧对齐；id 供二期用印定位，属性不进 PDF 文本层
        html.append("<div class=\"xhy-doc-sign\" id=\"").append(SEAL_ANCHOR_ID).append("\">")
                .append("<div>").append(escape(signOrg)).append("</div>")
                .append("<div>").append(escape(signDateText)).append("</div>")
                .append("</div>");
        html.append("</div>");
        return html.toString();
    }

    /**
     * 给正文里的分级标题段落打 class（一级→黑体、二级→楷体、三/四级→仿宋加粗，字号都是三号）。
     * <p>
     * 只加 class、不改文字与层级结构：样式由 {@link #wrapPdfHtml} 里的 .xhy-doc-h1/2/3 统一控制，
     * 作者在富文本里写「一、」「（一）」「1.」时不必自己调字体，成稿自动符合版式表，同一份公文不会出现两种字体。
     * 判定只看段首序号，作者手工标的加粗/颜色不参与（版式优先）。
     */
    private String markContentHeadings(String content) {
        if (StringUtils.isBlank(content)) {
            return content;
        }
        Document fragment = Jsoup.parseBodyFragment(content);
        fragment.outputSettings().prettyPrint(false);
        for (Element element : fragment.body().getAllElements()) {
            // 只认叶子段落：容器 div 里包着整篇正文时，别把整块都染成黑体
            if (!CONTENT_BLOCK_TAGS.contains(element.tagName()) || hasBlockChild(element)) {
                continue;
            }
            String className = resolveHeadingClass(element.text());
            // addClass 自带去重，重复渲染同一段不会叠出多个同名 class
            if (className != null) {
                element.addClass(className);
            }
        }
        return fragment.body().html();
    }

    /** 段落里是否还嵌着块级子节点（有就是容器，不是正文段落） */
    private boolean hasBlockChild(Element element) {
        for (Element child : element.children()) {
            if (CONTENT_BLOCK_TAGS.contains(child.tagName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 按段首序号判定分级标题
     * @param text 段落纯文本
     * @return 一级/二级/三四级对应的 class 名，普通段落返回 null
     */
    private String resolveHeadingClass(String text) {
        String value = StringUtils.defaultString(text);
        // 一级优先判：一、 的顿号不会被二级/三级的括号规则命中，顺序只是为了让「（一）」先于「（1）」判定
        if (CONTENT_H1_PATTERN.matcher(value).lookingAt()) {
            return CONTENT_H1_CLASS;
        }
        if (CONTENT_H2_PATTERN.matcher(value).lookingAt()) {
            return CONTENT_H2_CLASS;
        }
        if (CONTENT_H3_PATTERN.matcher(value).lookingAt()) {
            return CONTENT_H3_CLASS;
        }
        return null;
    }

    /**
     * 变量替换：**先转义再替换**。
     * <p>
     * 支持两套写法（历史文案与页面占位符不一致，都认）：
     * {{文号}}/{{docNo}}、{{标题}}/{{title}}、{{协会名称}}/{{落款机关}}/{{signOrg}}、{{发文日期}}/{{成文日期}}/{{signDate}}。
     */
    private String replaceVariables(String content, XhyOfficialDocument document, XhyOfficialDocumentTemplate template) {
        if (StringUtils.isBlank(content)) {
            return "";
        }
        String signOrg = StringUtils.defaultIfBlank(StringUtils.trimToEmpty(document.getSignOrg()),
                StringUtils.trimToEmpty(template.getOrgName()));
        String docNo = escape(StringUtils.trimToEmpty(document.getDocNo()));
        String title = escape(StringUtils.trimToEmpty(document.getTitle()));
        String org = escape(signOrg);
        String signDate = escape(formatDate(document.getSignDate()));

        return content
                .replace("{{文号}}", docNo).replace("{{docNo}}", docNo)
                .replace("{{标题}}", title).replace("{{title}}", title)
                .replace("{{协会名称}}", org).replace("{{落款机关}}", org).replace("{{signOrg}}", org)
                .replace("{{发文日期}}", signDate).replace("{{成文日期}}", signDate).replace("{{signDate}}", signDate);
    }

    /** 清空白名单过滤：正文由富文本编辑器产出，只保留排版标签与安全样式 */
    private String sanitize(String html) {
        if (StringUtils.isBlank(html)) {
            return "";
        }
        Safelist safelist = Safelist.none()
                .addTags("a", "article", "b", "blockquote", "br", "caption", "col", "colgroup",
                        "div", "em", "font", "h1", "h2", "h3", "h4", "h5", "h6", "header", "hr",
                        "i", "img", "li", "ol", "p", "section", "span", "strong", "sub", "sup",
                        "table", "tbody", "td", "tfoot", "th", "thead", "tr", "u", "ul")
                .addAttributes(":all", "align", "class", "dir", "id", "style", "title")
                .addAttributes("a", "href", "target")
                .addAttributes("col", "span", "width")
                .addAttributes("img", "alt", "height", "src", "width")
                .addAttributes("ol", "start", "type")
                .addAttributes("table", "border", "cellpadding", "cellspacing", "height", "width")
                .addAttributes("td", "colspan", "height", "rowspan", "valign", "width")
                .addAttributes("th", "colspan", "height", "rowspan", "valign", "width")
                .addAttributes("ul", "type")
                .addProtocols("a", "href", "http", "https", "mailto", "tel")
                .addProtocols("img", "src", "http", "https");

        String cleaned = Jsoup.clean(html, "", safelist, new Document.OutputSettings().prettyPrint(false));
        Document document = Jsoup.parseBodyFragment(cleaned);
        document.outputSettings().prettyPrint(false);
        for (Element element : document.getAllElements()) {
            if (element.hasAttr("style") && UNSAFE_STYLE_PATTERN.matcher(element.attr("style")).find()) {
                element.removeAttr("style");
            }
            // PDF 渲染器不联网取图（renderSimple 没装图片解析器）：不可信域名会让渲染器去拉远程 URL，
            // 既是 SSRF 也是超时来源，直接剥掉 src 让图片退化为空
            if ("img".equalsIgnoreCase(element.tagName())) {
                String src = element.attr("src");
                if (StringUtils.isNotBlank(src) && !XhyStorageUrlUtils.isTrustedStorageUrl(src)) {
                    element.removeAttr("src");
                }
            }
        }
        return document.body().html();
    }

    /**
     * 套外层样式：PDF 渲染器默认字体不含中文字形，不声明字体中文会变成 #。
     * <p>
     * 各要素的字体/字号/版式**逐条照《协会红头文件各要素字体字号一览》**落地（磅值直接写 pt）：
     * 发文机关标志 方正小标宋简体·红色·初号/小初·居中·上距版心上缘 35mm；发文字号 仿宋三号·居中·标志下空两行；
     * 红色分隔线；标题 方正小标宋简体二号·居中·线下空两行；正文 仿宋三号·两端对齐·首行缩进 2 字符·固定行距 30 磅；
     * 落款机关 + 成文日期 仿宋三号·右对齐。
     * <p>
     * 字体族里带了国标字体名，但 <b>PDF 里只有 xhy-simfang 一个真字体</b>（见类注释）：装了
     * 方正小标宋简体/黑体/楷体的机器看预览是真字形，导出的 PDF 统一落回仿宋，只靠字号/加粗区分层级。
     * 表里的「多行标题按梯形或菱形排」「名称后加'文件'二字」属于文字内容与手工断行（后者由模板 head_text 配），
     * 不在样式层做自动处理。
     */
    private String wrapPdfHtml(String bodyHtml) {
        return "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"/><style>"
                // 不写 @page size：页面尺寸由调用方 useDefaultPageSize 决定（短公文单页、长公文按 A4 分页）；
                // 留 20px 下边距是为了给页码的 margin box 腾出位置，否则页码无处渲染
                + "@page{margin:0 0 20px 0;@bottom-center{content:counter(page);font-size:10px;color:#888;}}"
                // 全文底子：三号仿宋、固定行距 30 磅（表：正文 29—30 磅）
                + "body{font-family:" + FONT_FANGSONG + ";font-size:" + FONT_SIZE_PT_SAN_HAO + "pt;"
                + "line-height:" + LINE_HEIGHT_PT + "pt;margin:0;padding:0;color:#000;}"
                // 版心上留白 = 发文机关标志上距版心上缘 35mm（表）；左右仍用 DOC_PADDING_X_PX，
                // 二期盖章按它反推落款右边界（DocumentSealServiceImpl.SIGN_RIGHT_PADDING_PT），不能单独改。
                // 红头为空时这段留白落在发文字号上，不至于贴住页顶。
                + ".xhy-doc{padding:" + HEAD_TOP_MARGIN_MM + "mm " + (int) DOC_PADDING_X_PX + "px 48px;}"
                // 发文机关标志（红头）：方正小标宋简体、红色、居中、独立成行；不再带 border-bottom，红线改由 .xhy-doc-rule 画
                // 字间距用 em 而不是 px：初号与小初两档的字距要随字号等比，写死 px 在大字号上会显得挤
                + ".xhy-doc-head{font-family:" + FONT_XIAOBIAOSONG + ";font-weight:bold;"
                + "text-align:center;letter-spacing:0.1em;color:#c00;padding:8pt 0 12pt;}"
                // 字号两档（表：初号至小初，按名称长短调整）：名称短用初号，否则用小初
                + ".xhy-doc-head--chu{font-size:" + FONT_SIZE_PT_CHU + "pt;}"
                + ".xhy-doc-head--xiaochu{font-size:" + FONT_SIZE_PT_XIAO_CHU + "pt;}"
                // 发文字号：三号仿宋、居中，机关标志下空两行（表），排在红色分隔线之上
                + ".xhy-doc-no{font-family:" + FONT_FANGSONG + ";font-size:" + FONT_SIZE_PT_SAN_HAO + "pt;"
                + "text-align:center;letter-spacing:1px;margin-top:" + 2 * BLANK_LINE_PT + "pt;margin-bottom:6pt;}"
                // 红色分隔线：与版心等宽，位于发文字号之下、标题之上（空两行由标题的 margin-top 给）
                + ".xhy-doc-rule{border-top:3px solid #c00;}"
                // 标题：方正小标宋简体二号、居中、红色分隔线下空两行（表）
                + ".xhy-doc-title{font-family:" + FONT_XIAOBIAOSONG + ";font-size:" + FONT_SIZE_PT_ER_HAO + "pt;"
                + "font-weight:bold;text-align:center;margin:" + 2 * BLANK_LINE_PT + "pt 0 " + BLANK_LINE_PT + "pt;}"
                // 正文：三号仿宋、两端对齐、首行缩进 2 字符、固定行距 30 磅（表）
                + ".xhy-doc-content{font-family:" + FONT_FANGSONG + ";font-size:" + FONT_SIZE_PT_SAN_HAO + "pt;"
                + "text-align:justify;text-indent:2em;line-height:" + LINE_HEIGHT_PT + "pt;min-height:240pt;}"
                // 正文是从富文本编辑器/网页粘来的，元素上常带 font-family:mp-quote、-apple-system-font、
                // "Helvetica Neue"、"PingFang SC" 这类字体栈；PDF 渲染器只注册了少量中文字体别名，
                // 解析不到就会退回 Helvetica，中文会全部渲染成 #。用 !important 压掉内联字体栈，
                // 统一落到已注册的仿宋上（其余字号、颜色、对齐等内联样式仍保留）。
                + ".xhy-doc-content,.xhy-doc-content *{font-family:" + FONT_FANGSONG + " !important;}"
                // 正文分级标题（表）：一级黑体、二级楷体、三/四级仿宋加粗；字号仍是三号、首行缩进 2 字符（继承正文）。
                // 选择器必须连 " * " 一起写：上一行给所有后代塞了仿宋 !important，只覆盖容器压不住段落里的 span/strong。
                // 黑体额外加粗一层：它是三档里最重的一档，PDF 落回仿宋时靠加粗保住与正文的层级（否则与二级同级）。
                + ".xhy-doc-content .xhy-doc-h1,.xhy-doc-content .xhy-doc-h1 *{font-family:" + FONT_HEITI
                + " !important;font-weight:bold;}"
                + ".xhy-doc-content .xhy-doc-h2,.xhy-doc-content .xhy-doc-h2 *{font-family:" + FONT_KAITI + " !important;}"
                + ".xhy-doc-content .xhy-doc-h3,.xhy-doc-content .xhy-doc-h3 *{font-weight:bold;}"
                // 图片/表格不参与正文的「首行缩进 2 字符」，否则表头与图片会被推歪
                + ".xhy-doc-content img{max-width:100%;text-indent:0;}"
                + ".xhy-doc-content table{border-collapse:collapse;text-indent:0;}"
                + ".xhy-doc-content td,.xhy-doc-content th{padding:4pt;text-indent:0;}"
                // 落款机关与成文日期：三号仿宋、右侧对齐（表未单列落款，沿用正文的三号仿宋口径）
                + ".xhy-doc-sign{font-family:" + FONT_FANGSONG + ";font-size:" + FONT_SIZE_PT_SAN_HAO + "pt;"
                + "text-align:right;margin-top:" + BLANK_LINE_PT + "pt;line-height:" + LINE_HEIGHT_PT + "pt;}"
                + "</style></head><body>" + bodyHtml + "</body></html>";
    }

    /** 成文日期按中文习惯输出；为空时留空，不造一个假日期 */
    private String formatDate(Date date) {
        return date == null ? "" : new SimpleDateFormat(DATE_PATTERN, Locale.CHINA).format(date);
    }

    /** 变量值一律转义：它们最终进 HTML，不转义就是存储型 XSS 入口 */
    private String escape(String value) {
        return HtmlUtils.htmlEscape(StringUtils.defaultString(value));
    }
}
