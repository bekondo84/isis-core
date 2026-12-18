package com.teratech.model.cms;

import com.teratech.model.PluginModel;

import java.util.Objects;

public class PageTemplateId implements java.io.Serializable {
    private String code;
    private PluginModel plugin;

    public PageTemplateId() {
    }
    public PageTemplateId(String code, PluginModel plugin) {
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
        PageTemplateId that = (PageTemplateId) o;
        return Objects.equals(code, that.code) && Objects.equals(plugin, that.plugin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, plugin);
    }
}
