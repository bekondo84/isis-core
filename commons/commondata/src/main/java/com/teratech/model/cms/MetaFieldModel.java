package com.teratech.model.cms;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.teratech.annotations.Action;
import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.*;

import java.util.Objects;

@IdClass(MetaFieldId.class)
@Entity
@Table(name = "cms_metafield")
public class MetaFieldModel extends AbstractItem {

    @Id
    private String name;

    @Id
    @ManyToOne
    @JoinColumn(name = "metatype_id")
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

    /**
     *
     * @param name
     * @param metatype
     */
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

    /**
     * Retour the primary key object
     *
     * @return
     */
    @Override
    public Object getPk() {
        return new MetaFieldId(name, metatype.getCode());
    }

    /**
     * Build and convert the entity in String
     */
    @Override
    public void toStringValue() {
        stringValue = name;
    }
}
