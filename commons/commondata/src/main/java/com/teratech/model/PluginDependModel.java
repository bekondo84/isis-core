package com.teratech.model;

import com.teratech.model.generic.AbstractItem;
import com.teratech.model.settings.PluginDependId;
import jakarta.persistence.*;
import org.apache.commons.lang.StringUtils;

//@Entity
@Table(name = "adm_plugin_depend")
@IdClass(PluginDependId.class)
public class PluginDependModel extends AbstractItem {

    @Id
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "plugin_id"),
            @JoinColumn(name = "plugin_version")
    })
    private PluginModel plugin;

    @Id
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "depend_id"),
            @JoinColumn(name = "depend_version")
    })
    private PluginModel dependency;

    private boolean optional = false;

    private String comment ;

    public PluginModel getPlugin() {
        return plugin;
    }

    public void setPlugin(PluginModel plugin) {
        this.plugin = plugin;
    }

    public PluginModel getDependency() {
        return dependency;
    }

    public void setDependency(PluginModel dependency) {
        this.dependency = dependency;
    }

    public boolean isOptional() {
        return optional;
    }

    public void setOptional(boolean optional) {
        this.optional = optional;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Object getPk() {
        return new PluginDependId(new PluginId(plugin.getId(), plugin.getVersion()), new PluginId(dependency.getId(), dependency.getVersion()));
    }

    @Override
    public void toStringValue() {
        stringValue = StringUtils.isNotBlank(comment) ? "" : comment;
    }
}
