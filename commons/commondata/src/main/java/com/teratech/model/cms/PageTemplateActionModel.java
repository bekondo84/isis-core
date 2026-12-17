package com.teratech.model.cms;

import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.*;

@IdClass(PageTemplateActionId.class)
@Entity
@Table (name = "cms_template_action")
public class PageTemplateActionModel extends AbstractItem {

    @Id
    private String code ;
    @Id
    @ManyToOne
    @JoinColumn(name = "page_id")
    private PageTemplateModel page;
    private String action;
    private String method;
    private String type;
    private String icon;
    private boolean askconfirmation =  false;
    private String operation;
    private String messageKey;
    private String position;
    private String color;
    private String typeCode;
    private String visibleWhen;

    public PageTemplateActionModel() {
    }

    /**
     *
     * @param code
     * @param page
     */
    public PageTemplateActionModel(String code, PageTemplateModel page) {
        this.code = code;
        this.page = page;
    }

    @Override
    public Object getPk() {
        return new PageTemplateActionId(code, page.getCode());
    }

    @Override
    public void toStringValue() {
         stringValue = code;
    }
}
