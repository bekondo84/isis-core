package com.teratech.model;

import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "adm_plugin_depends")
public class PluginDependsModel extends AbstractItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "depend_id")
    private String dependId;
    @Column(name = "depend_version")
    private String dependVersion;
    private boolean optional;
    private String comment ;


    public PluginDependsModel() {
    }

    public PluginDependsModel(String id, String version, boolean optional) {
        this.dependId = id;
        this.dependVersion = version;
        this.optional = optional;
    }

    public PluginDependsModel(String id, String version, boolean optional, String comment) {
        this.dependId = id;
        this.dependVersion = version;
        this.comment = comment;
        this.optional = optional;
    }

    public String getDependId() {
        return dependId;
    }

    public void setDependId(String dependId) {
        this.dependId = dependId;
    }

    public String getDependVersion() {
        return dependVersion;
    }

    public void setDependVersion(String dependVersion) {
        this.dependVersion = dependVersion;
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

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public Object getPk() {
        return dependId;
    }

    @Override
    public void toStringValue() {
        stringValue = comment != null ? comment : "";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PluginDependsModel that = (PluginDependsModel) o;
        return Objects.equals(dependId, that.dependId) && Objects.equals(dependVersion, that.dependVersion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dependId, dependVersion);
    }
}
