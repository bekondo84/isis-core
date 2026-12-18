package com.teratech.model.cms;

import com.fasterxml.jackson.annotation.JsonBackReference;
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
    @JoinColumns({
            @JoinColumn (name = "page_id"),
            @JoinColumn (name = "plugin_id"),
            @JoinColumn (name = "plugin_version")
    })
    private PageTemplateModel page;
    private String action;
    private String method;
    private String type;
    private String icon;
    private boolean askconfirmation =  false;
    private String operation;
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
        return new PageTemplateActionId(code, page);
    }

    @Override
    public void toStringValue() {
         stringValue = code;
    }

    public String getCode() {
        return code;
    }

    public PageTemplateActionModel setCode(String code) {
        this.code = code;
        return this;
    }

    public PageTemplateModel getPage() {
        return page;
    }

    public PageTemplateActionModel setPage(PageTemplateModel page) {
        this.page = page;
        return this;
    }

    public String getAction() {
        return action;
    }

    public PageTemplateActionModel setAction(String action) {
        this.action = action;
        return this;
    }

    public String getMethod() {
        return method;
    }

    public PageTemplateActionModel setMethod(String method) {
        this.method = method;
        return this;
    }

    public String getType() {
        return type;
    }

    public PageTemplateActionModel setType(String type) {
        this.type = type;
        return this;
    }

    public String getIcon() {
        return icon;
    }

    public PageTemplateActionModel setIcon(String icon) {
        this.icon = icon;
        return this;
    }

    public boolean isAskconfirmation() {
        return askconfirmation;
    }

    public PageTemplateActionModel setAskconfirmation(boolean askconfirmation) {
        this.askconfirmation = askconfirmation;
        return this;
    }

    public String getOperation() {
        return operation;
    }

    public PageTemplateActionModel setOperation(String operation) {
        this.operation = operation;
        return this;
    }

    public String getPosition() {
        return position;
    }

    public PageTemplateActionModel setPosition(String position) {
        this.position = position;
        return this;
    }

    public String getColor() {
        return color;
    }

    public PageTemplateActionModel setColor(String color) {
        this.color = color;
        return this;
    }

    public String getTypeCode() {
        return typeCode;
    }

    public PageTemplateActionModel setTypeCode(String typeCode) {
        this.typeCode = typeCode;
        return this;
    }

    public String getVisibleWhen() {
        return visibleWhen;
    }

    public PageTemplateActionModel setVisibleWhen(String visibleWhen) {
        this.visibleWhen = visibleWhen;
        return this;
    }
}
