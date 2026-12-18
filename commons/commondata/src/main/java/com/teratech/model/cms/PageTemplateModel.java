package com.teratech.model.cms;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.teratech.model.PluginModel;
import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.*;

@IdClass(PageTemplateId.class)
@Entity
@Table(name = "cms_page_template")
public class PageTemplateModel extends AbstractItem  implements Serializable{

    @Id
    private String code ;
    private String description;

    @Id
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "plugin_id", referencedColumnName = "id"),
            @JoinColumn(name = "plugin_version", referencedColumnName = "version")
    })
    private PluginModel plugin;

    @Transient
    private String template;


    public PageTemplateModel() {
    }

    /**
     *
     * @param code
     * @param plugin
     */
    public PageTemplateModel(String code, PluginModel plugin) {
        this.code = code;
        this.plugin = plugin;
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

    public PluginModel getPlugin() {
        return plugin;
    }

    public void setPlugin(PluginModel plugin) {
        this.plugin = plugin;
    }

    public String getTemplate() {
        return template;
    }

    public void setTemplate(String template) {
        this.template = template;
    }

    /**
     * Retour the primary key object
     *
     * @return
     */
    @Override
    public Object getPk() {
        return new PageTemplateId(code, plugin);
    }

    /**
     * Build and convert the entity in String
     */
    @Override
    public void toStringValue() {
        stringValue = code;
    }


}
