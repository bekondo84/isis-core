package com.teratech.model.platform;

import java.util.Objects;

public class PlatformInstallHistoryId implements java.io.Serializable {
    private String install;
    private String step;

    public PlatformInstallHistoryId() {
    }
    public PlatformInstallHistoryId(String install, String step) {
        this.install = install;
        this.step = step;
    }

    public String getInstall() {
        return install;
    }

    public void setInstall(String install) {
        this.install = install;
    }

    public String getStep() {
        return step;
    }

    public void setStep(String step) {
        this.step = step;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PlatformInstallHistoryId that = (PlatformInstallHistoryId) o;
        return Objects.equals(install, that.install) && Objects.equals(step, that.step);
    }

    @Override
    public int hashCode() {
        return Objects.hash(install, step);
    }
}
