package com.teratech.beans;

public class PlatformStatusData implements java.io.Serializable{
    private Boolean isInitialized;
    private Boolean isAuthenticated;
    private String serverVersion;


    public PlatformStatusData(Boolean isInitialized, Boolean isAuthenticated, String serverVersion) {
        this.isInitialized = isInitialized;
        this.isAuthenticated = isAuthenticated;
        this.serverVersion = serverVersion;
    }

    public PlatformStatusData() {
    }

    public Boolean getInitialized() {
        return isInitialized;
    }

    public void setInitialized(Boolean initialized) {
        isInitialized = initialized;
    }

    public Boolean getAuthenticated() {
        return isAuthenticated;
    }

    public void setAuthenticated(Boolean authenticated) {
        isAuthenticated = authenticated;
    }

    public String getServerVersion() {
        return serverVersion;
    }

    public void setServerVersion(String serverVersion) {
        this.serverVersion = serverVersion;
    }
}
