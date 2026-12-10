package com.teratech.isis.platform;

import java.util.Map;

public interface PlatformBootstrap {


    /**
     * Check if the tenant instance is initialize
     * @return
     */
    boolean isInitialized() throws Exception;
    Map<String, String> getProperties() throws Exception;
}
