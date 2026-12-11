package com.teratech.model.platform;

import com.teratech.annotations.Action;
import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Action("platformDefaultAction")
@Entity
@Table(name = "adm_install_status")
public class PlatformInstallStatusModel extends AbstractItem {
    public static final PlatformInstallStatusModel NOT_INSTALLED = new PlatformInstallStatusModel("NOT_INSTALLED");
    public static final PlatformInstallStatusModel IN_PROGRESS = new PlatformInstallStatusModel("IN_PROGRESS");
    public static final PlatformInstallStatusModel FAILLED = new PlatformInstallStatusModel("FAILLED");
    public static final PlatformInstallStatusModel COMPLETED = new PlatformInstallStatusModel("COMPLETED");
    public static final PlatformInstallStatusModel UPGRADING = new PlatformInstallStatusModel("UPGRADING");


    @Id
    private String code;
    private String description;

    public PlatformInstallStatusModel() {
    }

    public PlatformInstallStatusModel(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public PlatformInstallStatusModel(String code) {
        this.code = code;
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

    @Override
    public Object getPk() {
        return code;
    }

    @Override
    public void toStringValue() {
            stringValue = code;
    }
}
