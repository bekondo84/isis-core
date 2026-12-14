package com.teratech.isis.platform.impl;

import com.teratech.config.TenantContext;
import com.teratech.dao.FlexibleSearch;
import com.teratech.exceptions.ApplicationException;
import com.teratech.isis.platform.PlatformBootstrap;
import com.teratech.model.platform.PlatformInstallModel;
import com.teratech.utils.ApplicationConstans;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.info.BuildProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class PlatformBootstrapImpl implements PlatformBootstrap {
    private static Logger LOG = LoggerFactory.getLogger(PlatformBootstrapImpl.class);

    private static final String CHECK_IF_TABLE_EXIST_QUERY = "SELECT to_regclass('%s') IS NOT NULL AS table_exists";
    private static final String CHECK_IF_SCHEME_EXIST_QUERY ="SELECT EXISTS (SELECT 1 FROM pg_namespace WHERE nspname = :schemaName)";
    private static final String INSTALL_TABLE = "adm_install";

    private final EntityManager entityManager;
    private final FlexibleSearch flexibleSearch;
    private final BuildProperties buildProperties;

    public PlatformBootstrapImpl(EntityManager entityManager, FlexibleSearch flexibleSearch, BuildProperties buildProperties) {
        this.entityManager = entityManager;
        this.flexibleSearch = flexibleSearch;
        this.buildProperties = buildProperties;
    }

    @Override
    public boolean isInitialized(final String tenantId) throws Exception {

        try {
            //Check if the scheme exists
            List results = entityManager.createNativeQuery(CHECK_IF_SCHEME_EXIST_QUERY)
                    .setParameter("schemaName", tenantId).getResultList();
            LOG.info(String.format(" ----+++++++++++++++++++++++------------------------ %s", results));
            if (CollectionUtils.isEmpty(results)
               || Boolean.FALSE.equals(results.get(0))) {
                return false;
            }

            //Check if the table exists
            //TenantContext.setCurrentTenant(ApplicationConstans.Actions.SYSTEM_TENANT_ID);
            results = entityManager.createQuery(String.format(CHECK_IF_TABLE_EXIST_QUERY, INSTALL_TABLE))
                    .getResultList();
            if (CollectionUtils.isEmpty(results)
              || Boolean.FALSE.equals(results.get(0))) {
                return false;
            }
            //The table exist nor check if the plugin state is complete
            PlatformInstallModel platformInstall = new PlatformInstallModel(buildProperties.getName(), buildProperties.getVersion());
            platformInstall = flexibleSearch.find(platformInstall);
            return Objects.nonNull(platformInstall);
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    public Map<String, String> getProperties() throws Exception {
        return Map.of("id", buildProperties.getArtifact(),
                "version", buildProperties.getVersion(),
                "name", buildProperties.getName(),
                "group", buildProperties.getGroup());
    }
}
