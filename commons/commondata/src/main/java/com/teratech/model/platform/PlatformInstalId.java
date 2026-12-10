package com.teratech.model.platform;

import java.util.Objects;

public class PlatformInstalId {
    private String id;
    private String version;

    public PlatformInstalId() {
    }
    public PlatformInstalId(String id, String version) {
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

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PlatformInstalId that = (PlatformInstalId) o;
        return Objects.equals(id, that.id) && Objects.equals(version, that.version);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, version);
    }
}
