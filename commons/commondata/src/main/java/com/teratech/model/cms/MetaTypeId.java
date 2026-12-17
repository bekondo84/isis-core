package com.teratech.model.cms;

import com.teratech.model.PluginModel;

import java.io.Serializable;
import java.util.Objects;

public class MetaTypeId implements Serializable {
    private String code;
    private PluginModel plugin;


    public MetaTypeId() {
    }

    public MetaTypeId(String code, PluginModel plugin) {
        this.code = code;
        this.plugin = plugin;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public PluginModel getPlugin() {
        return plugin;
    }

    public void setPlugin(PluginModel plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        MetaTypeId that = (MetaTypeId) o;
        return Objects.equals(code, that.code) && Objects.equals(plugin, that.plugin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, plugin);
    }
}
