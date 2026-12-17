package com.teratech.model.cms;

public class MetaFieldId implements java.io.Serializable {
    private String name;
    private String metatype;

    public MetaFieldId(String name, String metatype) {
        this.name = name;
        this.metatype = metatype;
    }

    public MetaFieldId() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMetatype() {
        return metatype;
    }

    public void setMetatype(String metatype) {
        this.metatype = metatype;
    }
}
