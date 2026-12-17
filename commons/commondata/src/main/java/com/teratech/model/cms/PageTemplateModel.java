package com.teratech.model.cms;

import com.teratech.model.PluginModel;
import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.*;

@Entity
@Table(name = "cms_page_template")
public class PageTemplateModel extends AbstractItem  implements Serializable{

    @Id
    private String code ;
    private String description;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "plugin_id", referencedColumnName = "id"),
            @JoinColumn(name = "plugin_version", referencedColumnName = "version")
    })
    private PluginModel plugin;

    @Transient
    private String template;

    @OneToMany(mappedBy = "page")
    private List<PageTemplateActionModel> actions = new ArrayList<PageTemplateActionModel>();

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

    public List<PageTemplateActionModel> getActions() {
        return Collections.unmodifiableList(actions);
    }

    public void setActions(List<PageTemplateActionModel> actions) {
        this.actions = actions;
    }

    public void addAction(PageTemplateActionModel action){
        this.actions.add(action);
    }

    /**
     * Retour the primary key object
     *
     * @return
     */
    @Override
    public Object getPk() {
        return code;
    }

    /**
     * Build and convert the entity in String
     */
    @Override
    public void toStringValue() {
        stringValue = code;
    }


}
