package com.shy.common.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class JsoupUtil {

    /**
     * 根据url获取Document对象
     *
     * @param url
     * @return
     */
    public static Document getUrlHtml(String url) {
        Document doc = null;

        try {
            //doc = Jsoup.connect(url).followRedirects(true).validateTLSCertificates(false).timeout(10000).get();
            doc = Jsoup.connect(url).followRedirects(true).timeout(10000).get();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return doc;
    }

    public static List<TextNode> getTextNode(Document document) {
        List<TextNode> nodes = new ArrayList<>();
        Queue<Node> queue = new LinkedList<>();
        queue.add(document);
        while (!queue.isEmpty()) {
            Node node = queue.poll();
            if (node instanceof TextNode) {
                TextNode textNode = (TextNode) node;
                if (!textNode.isBlank()) {
                    nodes.add(textNode);
                }
            }
            if (node.childNodes() != null) {
                queue.addAll(node.childNodes());
            }
        }
        return nodes;
    }

}
