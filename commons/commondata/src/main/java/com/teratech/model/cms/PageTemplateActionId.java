package com.teratech.model.cms;

import java.io.Serializable;
import java.util.Objects;

public class PageTemplateActionId implements Serializable {
    private String code;
    private PageTemplateModel page;

    public PageTemplateActionId() {
    }

    public PageTemplateActionId(String code, PageTemplateModel page) {
        this.code = code;
        this.page = page;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public PageTemplateModel getPage() {
        return page;
    }

    public void setPage(PageTemplateModel page) {
        this.page = page;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PageTemplateActionId that = (PageTemplateActionId) o;
        return Objects.equals(code, that.code) && Objects.equals(page, that.page);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, page);
    }
}
