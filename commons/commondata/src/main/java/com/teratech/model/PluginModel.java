package com.teratech.model;

import com.teratech.model.generic.AbstractItem;
import com.teratech.model.media.MediaModel;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@IdClass(PluginId.class)
@Table(name = "adm_plugin")
public class PluginModel extends AbstractItem implements Serializable {

    @Id
    private String id ;
    @Id
    private String version;
    private String name;
    private String icon;
    private String color;
    private String author;
    private int sequence;
    @ManyToOne
    @JoinColumn(name = "state")
    private PluginStateModel state;
    @ManyToOne
    @JoinColumn(name = "type")
    private PluginTypeModel type;
    private String entryPoint;
    private boolean autoInstall = false;
    private String summary;
    private String description;
    private String category;
    private String email ;
    private String website;
    private String phone;
    private boolean install = false;
    //@Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime instaldate;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name = "plugin_id"),
            @JoinColumn(name="plugin_version")
    })
    private List<PluginDependsModel> dependencies = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "adm_plugin_media",
          joinColumns = {
                  @JoinColumn(name = "plugin_id" , referencedColumnName = "id"),
                  @JoinColumn (name = "plugin_version", referencedColumnName = "version")
          },
    inverseJoinColumns = @JoinColumn(name = "media_id", referencedColumnName = "id"))
    private List<MediaModel> medias = new ArrayList<>();


    public PluginModel() {
    }

    /**
     *
     * @param id
     * @param version
     */
    public PluginModel(String id, String version) {
        this.id = id;
        this.version = version;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getSequence() {
        return sequence;
    }

    public void setSequence(int sequence) {
        this.sequence = sequence;
    }

    public boolean isAutoInstall() {
        return autoInstall;
    }

    public void setAutoInstall(boolean autoInstall) {
        this.autoInstall = autoInstall;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isInstall() {
        return install;
    }

    public void setInstall(boolean install) {
        this.install = install;
    }

    public LocalDateTime getInstaldate() {
        return instaldate;
    }

    public void setInstaldate(LocalDateTime instaldate) {
        this.instaldate = instaldate;
    }

    public PluginStateModel getState() {
        return state;
    }

    public void setState(PluginStateModel state) {
        this.state = state;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public PluginTypeModel getType() {
        return type;
    }

    public void setType(PluginTypeModel type) {
        this.type = type;
    }

    public String getEntryPoint() {
        return entryPoint;
    }

    public void setEntryPoint(String entryPoint) {
        this.entryPoint = entryPoint;
    }

    public List<PluginDependsModel> getDependencies() {
        return Collections.unmodifiableList(dependencies);
    }

    public void setDependencies(List<PluginDependsModel> dependencies) {
        this.dependencies = dependencies;
    }

    public void  addDependency(PluginDependsModel dependency) {

        if (this.dependencies == null) {
            this.dependencies = new ArrayList<>();
        }
        if (!this.dependencies.contains(dependency)) {
            this.dependencies.add(dependency);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PluginModel that = (PluginModel) o;
        return Objects.equals(id, that.id) && Objects.equals(version, that.version);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, version);
    }

    /**
     * Retour the primary key object
     *
     * @return
     */
    @Override
    public Object getPk() {
        return new PluginId(id, version);
    }

    /**
     * Build and convert the entity in String
     */
    @Override
    public void toStringValue() {
        stringValue = id+ " - "+version;
    }
}
