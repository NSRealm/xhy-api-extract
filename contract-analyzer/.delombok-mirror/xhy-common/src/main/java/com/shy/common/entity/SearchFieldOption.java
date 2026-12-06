package com.shy.common.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

/**
 * 2024-12-24 小程序版本弃用
 * @author lxl
 * @Description 表单选项
 * @createTime 2024年04月28日 10:33:00
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class SearchFieldOption extends FormOption {
   public String getLevel() {
      return super.getT();
   }

   public Integer getOptionId() {
      return super.getId();
   }

   public SearchFieldOption() {
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) return true;
      if (!(o instanceof SearchFieldOption)) return false;
      final SearchFieldOption other = (SearchFieldOption) o;
      if (!other.canEqual((Object) this)) return false;
      return true;
   }

   protected boolean canEqual(final Object other) {
      return other instanceof SearchFieldOption;
   }

   @Override
   public int hashCode() {
      final int result = 1;
      return result;
   }

   @Override
   public String toString() {
      return "SearchFieldOption()";
   }
}
