package com.teratech.model.cms;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@IdClass(MetaFieldId.class)
@Entity
@Table(name = "cms_metafield")
public class MetaFieldModel extends AbstractItem {

    @Id
    private String name;

    @Id
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "metatype_id", referencedColumnName = "code"),
            @JoinColumn(name = "plugin_id", referencedColumnName = "plugin_id"),
            @JoinColumn(name = "plugin_version", referencedColumnName = "plugin_version")
    })
    @JsonBackReference
    private MetaTypeModel metatype;

    @Column(name = "class_name")
    private String className;

    private String bdcolumn;
    private Boolean persist;

    @Column(name = "default_value")
    private String defaultValue;

    @Column(name = "primary_key")
    private boolean primaryKey;

    public MetaFieldModel() {
    }

    public MetaFieldModel(String name, MetaTypeModel metatype) {
        this.name = name;
        this.metatype = metatype;
    }

    public String getName() {
        return name;
    }

    public MetaFieldModel setName(String name) {
        this.name = name;
        return this;
    }

    public String getClassName() {
        return className;
    }

    public MetaFieldModel setClassName(String className) {
        this.className = className;
        return this;
    }

    public Boolean getPersist() {
        return persist;
    }

    public MetaFieldModel setPersist(Boolean persist) {
        this.persist = persist;
        return this;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public MetaFieldModel setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
        return this;
    }

    public boolean isPrimaryKey() {
        return primaryKey;
    }

    public MetaFieldModel setPrimaryKey(boolean primaryKey) {
        this.primaryKey = primaryKey;
        return this;
    }

    public String getBdcolumn() {
        return bdcolumn;
    }

    public MetaFieldModel setBdcolumn(String bdcolumn) {
        this.bdcolumn = bdcolumn;
        return this;
    }

    public MetaTypeModel getMetatype() {
        return metatype;
    }

    public void setMetatype(MetaTypeModel metatype) {
        this.metatype = metatype;
    }

    @JsonIgnore
    @Override
    public Object getPk() {
        return new MetaFieldId(name, metatype);
    }

    @Override
    public void toStringValue() {
        stringValue = name;
    }

    public void setCreatedAt (LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public void setLastModif (LocalDateTime lastModif) {
        this.lastModif = lastModif;
    }
}
