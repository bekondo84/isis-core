package com.teratech.isis.platform;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;

public interface PlatformBootstrap {


    /**
     * Check if the tenant instance is initialize
     * @return
     */
    boolean isInitialized(String tenantId) throws Exception;

    Map<String, String> getProperties() throws Exception;

    default public boolean isUnauthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null
                || !auth.isAuthenticated()
                || auth instanceof AnonymousAuthenticationToken;
    }
}
