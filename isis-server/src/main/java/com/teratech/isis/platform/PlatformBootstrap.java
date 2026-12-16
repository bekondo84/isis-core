package com.teratech.isis.platform;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;

public interface PlatformBootstrap {


    /**
     * Check if the given tenantId scheme exists in the database
     * @param scheme
     * @return
     */
    boolean isSchemeExist(final String scheme);

    /**
     * Check if the tenant instance is initialize
     * @return
     */
    boolean isInitialized(String tenantId) throws Exception;

    Map<String, String> getProperties() throws Exception;

    default public boolean isUnauthenticated(String tenantId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null
                || auth.isAuthenticated()
                || !(auth instanceof AnonymousAuthenticationToken);
    }

    /**
     * Intialization du schema de la base de données
     * @param tenantId
     * @throws Exception
     */
    void schemeInitialization(String tenantId) throws Exception;

    /**
     *
     * @param tenantId
     * @throws Exception
     */
    void schemeDataUpdate(String tenantId) throws Exception;

    /**
     *
     * @param tenantId
     * @param organization
     * @throws Exception
     */
    void createIfNoExistsOrganization(String tenantId, Map<String, String> organization) throws Exception;

    /**
     *
     * @param tenantId
     * @param organization
     * @throws Exception
     */
    void createAdminIfNotExists(String tenantId, Map<String, String> organization) throws Exception;

    /**
     *
     * @param tenantId
     * @throws Exception
     */
    void installBackofficePlugin(String tenantId) throws Exception;

    /**
     *
     * @throws Exception
     */
    void platformInitialization () throws Exception;

    void platformDataInitialization () throws Exception;
}
