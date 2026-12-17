package com.teratech.model.cms;

import java.util.Objects;

public class MetaFieldId implements java.io.Serializable {
    private String name;
    private MetaTypeModel metatype;

    public MetaFieldId(String name, MetaTypeModel metatype) {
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

    public MetaTypeModel getMetatype() {
        return metatype;
    }

    public void setMetatype(MetaTypeModel metatype) {
        this.metatype = metatype;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        MetaFieldId that = (MetaFieldId) o;
        return Objects.equals(name, that.name) && Objects.equals(metatype, that.metatype);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, metatype);
    }
}
