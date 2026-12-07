package com.teratech.model.settings;

import com.teratech.model.PluginId;

import java.util.Objects;

public class PluginDependId implements java.io.Serializable {
    private PluginId pluginId;
    private PluginId dependId;

    public PluginDependId() {
    }
    public PluginDependId(PluginId pluginId, PluginId dependId) {
        this.pluginId = pluginId;
        this.dependId = dependId;
    }

    public PluginId getPluginId() {
        return pluginId;
    }

    public void setPluginId(PluginId pluginId) {
        this.pluginId = pluginId;
    }

    public PluginId getDependId() {
        return dependId;
    }

    public void setDependId(PluginId dependId) {
        this.dependId = dependId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PluginDependId that)) return false;
        return Objects.equals(pluginId, that.pluginId) &&
                Objects.equals(dependId, that.dependId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pluginId, dependId);
    }
}
