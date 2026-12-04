package com.teratech;

import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "adm_plugin_type")
public class PluginTypeModel extends AbstractItem {

    public static final PluginTypeModel ADDON = new PluginTypeModel("ADDON");
    public static final PluginTypeModel LIBRARY = new PluginTypeModel("LIBRARY");
    public static final PluginTypeModel WEBAPP = new PluginTypeModel("WEBAPP");

    @Id
    private String code;
    private String description;


    public PluginTypeModel() {
    }

    public PluginTypeModel(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public Object getPk() {
        return code;
    }

    @Override
    public void toStringValue() {
         stringValue = code;
    }
}
