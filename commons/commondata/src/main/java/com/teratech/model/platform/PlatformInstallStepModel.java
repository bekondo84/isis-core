package com.teratech.model.platform;

import com.teratech.annotations.Action;
import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;

@Action("platformDefaultAction")
@Entity
@Table(name = "adm_install_step")
public class PlatformInstallStepModel extends AbstractItem {
    public static final PlatformInstallStepModel INIT_SCHEME = new PlatformInstallStepModel("INIT_SCHEME");
    public static final PlatformInstallStepModel SEED_DATA = new PlatformInstallStepModel("SEED_DATA");
    public static final PlatformInstallStepModel CREATE_ORG = new PlatformInstallStepModel("CREATE_ORG");
    public static final PlatformInstallStepModel CREATE_ADMIN = new PlatformInstallStepModel("CREATE_ADMIN");
    public static final PlatformInstallStepModel INSTALL_PLUGIN = new PlatformInstallStepModel("INSTALL_PLUGIN");

    @Id
    private String code;
    private String description;

    public PlatformInstallStepModel() {
    }

    public PlatformInstallStepModel(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public PlatformInstallStepModel(String code) {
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

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PlatformInstallStepModel that = (PlatformInstallStepModel) o;
        return Objects.equals(code, that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(code);
    }
}
