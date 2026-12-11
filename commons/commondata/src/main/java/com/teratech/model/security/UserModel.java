package com.teratech.model.security;

import com.teratech.annotations.Media;
import com.teratech.annotations.Password;
import com.teratech.model.generic.AbstractBusinessEntity;
import com.teratech.model.i18n.LocalModel;
import com.teratech.model.media.MediaModel;
import jakarta.persistence.*;
import org.apache.commons.lang.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "bs_user")
public class UserModel extends AbstractBusinessEntity {

    @Id
    @Column(nullable = false)
    private String code ;
    @Column(nullable = false)
    private String name ;
    private String surname;
    @Column(nullable = false)
    private String email;
    @Password
    private String password;
    @ManyToOne
    @JoinColumn(name = "image", referencedColumnName = "id")
    @Media
    private MediaModel image ;
    private boolean active = true;
    private boolean locked = false;
    @ManyToOne
    @JoinColumn (name = "langue", referencedColumnName = "code")
    private LocalModel language ;
    private String token ;

    @ManyToMany (fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "bs_user_profil",
            joinColumns = @JoinColumn(name = "us_code",  referencedColumnName = "code"),
            inverseJoinColumns =@JoinColumn(name = "up_code", referencedColumnName = "code")
    )
    private List<UserProfilModel> userGroups = new ArrayList<>();

    /**
     *
     */
    public UserModel() {
    }

    /**
     *
     * @param code
     */
    public UserModel(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public UserModel setCode(String code) {
        this.code = code;
        return this;
    }

    public String getName() {
        return name;
    }

    public UserModel setName(String name) {
        this.name = name;
        return this;
    }

    public String getSurname() {
        return surname;
    }

    public UserModel setSurname(String surname) {
        this.surname = surname;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public UserModel setEmail(String email) {
        this.email = email;
        return this;
    }

    public String getPassword() {
        return password;
    }

    public UserModel setPassword(String password) {
        this.password = password;
        return this;
    }

    public MediaModel getImage() {
        return image;
    }

    public UserModel setImage(MediaModel image) {
        this.image = image;
        return this;
    }

    public boolean isActive() {
        return active;
    }

    public UserModel setActive(boolean active) {
        this.active = active;
        return this;
    }

    public boolean isLocked() {
        return locked;
    }

    public UserModel setLocked(boolean locked) {
        this.locked = locked;
        return this;
    }

    public LocalModel getLanguage() {
        return language;
    }

    public UserModel setLanguage(LocalModel language) {
        this.language = language;
        return this;
    }

    public String getToken() {
        return token;
    }

    public UserModel setToken(String token) {
        this.token = token;
        return this;
    }

    public void addGroup (UserProfilModel group) {
        userGroups.add(group);
    }
    public List<UserProfilModel> getUserGroups() {
        return Collections.unmodifiableList(userGroups);
    }

    public void setUserGroups(List<UserProfilModel> userGroups) {
        this.userGroups = userGroups;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setLastModif(LocalDateTime lastModif) {
        this.lastModif = lastModif;
    }

    public void setBusiness(BusinessModel business) {
        this.business = business;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserModel userModel = (UserModel) o;
        return Objects.equals(code, userModel.code);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(code);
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
        stringValue = StringUtils.defaultString(name, StringUtils.EMPTY);
    }
}
