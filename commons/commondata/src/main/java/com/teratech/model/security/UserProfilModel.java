package com.teratech.model.security;

import com.teratech.annotations.Action;
import com.teratech.model.PluginModel;
import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "bs_userprofil")
public class UserProfilModel extends AbstractItem {

    @Id
    private String code;
    @Column(nullable = false)
    private String name;
    private String description;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "plugin_id", referencedColumnName = "id"),
            @JoinColumn (name = "plugin_version", referencedColumnName = "version")
    })
    //@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private PluginModel plugin;

    @OneToMany (fetch = FetchType.EAGER, cascade = CascadeType.ALL,orphanRemoval = true)
    @JoinColumn (name = "up_code", referencedColumnName = "code")
    private List<UserRigthModel> userRigths = new ArrayList<>();

    @OneToMany (fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "up_code", referencedColumnName = "code")
    private List<UserActionRigthModel> actionRigths = new ArrayList<>();


    public void addActionRigth(UserActionRigthModel actionRigth) {
        this.actionRigths.add(actionRigth);
    }

    public List<UserActionRigthModel> getActionRigths() {
        return Collections.unmodifiableList(actionRigths);
    }

    public void setActionRigths(List<UserActionRigthModel> actionRigths) {
        this.actionRigths = actionRigths;
    }

    public List<UserRigthModel> getUserRigths() {
        return userRigths;
    }

    public void setUserRigths(List<UserRigthModel> userRigths) {
        this.userRigths = userRigths;
    }

    public void addUserRigth(UserRigthModel userRigth) {
        if (!userRigths.contains(userRigth)) {
            userRigths.add(userRigth);
        }
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public void  setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public void setLastModif(LocalDateTime lastModif) {
        this.lastModif = lastModif;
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
        stringValue = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserProfilModel that = (UserProfilModel) o;
        return Objects.equals(code, that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(code);
    }
}
