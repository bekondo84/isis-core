package com.teratech.isis.platform.impl;

import com.teratech.config.TenantContext;
import com.teratech.dao.FlexibleSearch;
import com.teratech.dao.PersistenceManager;
import com.teratech.exceptions.ModelServiceException;
import com.teratech.isis.platform.PlatformBootstrap;
import com.teratech.model.PluginModel;
import com.teratech.model.PluginStateModel;
import com.teratech.model.platform.*;
import com.teratech.model.security.BusinessModel;
import com.teratech.model.security.UserModel;
import com.teratech.services.MenuNodeService;
import com.teratech.services.MetaTypeService;
import com.teratech.services.PageTemplateService;
import com.teratech.services.SqlScriptService;
import com.teratech.tools.persistence.RestrictionsContainer;
import com.teratech.utils.ApplicationConstans;
import jakarta.persistence.EntityManager;
import org.jspecify.annotations.NonNull;
import org.pf4j.PluginManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.info.BuildProperties;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Component
public class PlatformBootstrapImpl implements PlatformBootstrap {
    private static Logger LOG = LoggerFactory.getLogger(PlatformBootstrapImpl.class);

    private static final String CHECK_IF_TABLE_EXIST_IN_SCHEMA_QUERY ="SELECT to_regclass('\"%s\".\"bs_user\"') IS NOT NULL";
    private static final String CHECK_IF_SCHEME_EXIST_QUERY ="SELECT EXISTS (SELECT 1 FROM pg_namespace WHERE nspname = :schemaName)";
    private static final String INSTALL_TABLE = "adm_install";

    private final EntityManager entityManager;
    private final FlexibleSearch flexibleSearch;
    private final BuildProperties buildProperties;
    private final SqlScriptService sqlScriptService;
    private final PersistenceManager  persistenceManager;
    private final TransactionTemplate transactionTemplate;
    private final PasswordEncoder encoder;
    private final PluginManager pluginManager;
    private final MenuNodeService  menuNodeService;
    private final MetaTypeService metaTypeService;
    private final PageTemplateService pageTemplateService;


    public PlatformBootstrapImpl(EntityManager entityManager, FlexibleSearch flexibleSearch, BuildProperties buildProperties, SqlScriptService sqlScriptService, PersistenceManager persistenceManager, TransactionTemplate transactionTemplate, PasswordEncoder encoder, PluginManager pluginManager, MenuNodeService menuNodeService, MetaTypeService metaTypeService, PageTemplateService pageTemplateService) {
        this.entityManager = entityManager;
        this.flexibleSearch = flexibleSearch;
        this.buildProperties = buildProperties;
        this.sqlScriptService = sqlScriptService;
        this.persistenceManager = persistenceManager;
        this.transactionTemplate = transactionTemplate;
        this.encoder = encoder;
        this.pluginManager = pluginManager;
        this.menuNodeService = menuNodeService;
        this.metaTypeService = metaTypeService;
        this.pageTemplateService = pageTemplateService;
    }

    @Override
    public boolean isSchemeExist(String scheme) {
        //Check if the scheme exists
        List results = entityManager.createNativeQuery(CHECK_IF_SCHEME_EXIST_QUERY)
                .setParameter("schemaName", scheme).getResultList();
        //LOG.info(String.format(" ----+++++++++++++++++++++++------------------------ %s", results));
        if (CollectionUtils.isEmpty(results)
                || Boolean.FALSE.equals(results.get(0))) {
            return false;
        }
        return true;
    }

    @Override
    public boolean isInitialized(final String tenantId) throws Exception {
          TenantContext.setCurrentTenant(ApplicationConstans.Actions.SYSTEM_TENANT_ID);
          try {
              PlatformInstallModel platform = flexibleSearch.find(new PlatformInstallModel(tenantId));
              return Objects.nonNull(platform)
                      && platform.getStatus().getCode().equalsIgnoreCase(PlatformInstallStatusModel.COMPLETED.getCode());
          } finally {
              TenantContext.clear();
          }
    }

    @Override
    public boolean isUnauthenticated(String tenantId) {
        String previousTenant = TenantContext.getCurrentTenant();
        try {
            if (tenantId != null && !tenantId.isBlank()) {
                TenantContext.setCurrentTenant(tenantId);
            }

            String schema = (tenantId != null && !tenantId.isBlank())
                    ? tenantId.trim().toLowerCase()
                    : TenantContext.DEFAULT_TENANT;

            // Valider le nom de schéma avant formatage SQL
            if (!schema.matches("^[a-z][a-z0-9_]{0,62}$")) {
                throw new IllegalArgumentException("Identifiant de tenant invalide : " + tenantId);
            }

            Object result = entityManager
                    .createNativeQuery(String.format(CHECK_IF_TABLE_EXIST_IN_SCHEMA_QUERY, schema))
                    .getSingleResult();
            boolean userTableExists = Boolean.TRUE.equals(result);

            if (!userTableExists) {
                // À ajuster selon ta règle : true = non authentifié tant que la table n'existe pas
                return true;
            }

            return PlatformBootstrap.super.isUnauthenticated(tenantId);
        } finally {
            if (previousTenant != null && !previousTenant.isBlank()) {
                TenantContext.setCurrentTenant(previousTenant);
            } else {
                TenantContext.clear();
            }
        }
    }

    @Override
    public Map<String, String> getProperties() throws Exception {
        return Map.of("id", buildProperties.getArtifact(),
                "version", buildProperties.getVersion(),
                "name", buildProperties.getName(),
                "group", buildProperties.getGroup());
    }

    @Override
    public void schemeInitialization(String tenantId) throws Exception {
        PlatformInstallStatusModel status = PlatformInstallStatusModel.COMPLETED;
        PlatformInstallModel platform = initPlatformInstall(tenantId);
        PlatformInstallHistoryModel stepHistory = beforePlatformInstallStep(tenantId, PlatformInstallStepModel.INIT_SCHEME);
        try {
            if (!stepHistory.getStatus().getCode().equalsIgnoreCase(PlatformInstallStatusModel.COMPLETED.getCode())) {
                Resource resource = new ClassPathResource("sql/schema/create-backoffice-tables.sql");
                executeSqlScript(tenantId, resource);
            }
        } catch (Exception e) {
            status = PlatformInstallStatusModel.FAILLED;
            throw e;
        } finally {
            afterPlatformInstallStep(stepHistory, status);
            changePlatformInstallStatus(tenantId);
        }
    }

    /**
     *
     * @param tenantId
     * @return
     * @throws IllegalAccessException
     * @throws InstantiationException
     * @throws NoSuchFieldException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws ModelServiceException
     */
    private @NonNull PlatformInstallModel initPlatformInstall(String tenantId) throws IllegalAccessException, InstantiationException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException, ModelServiceException {
        try {
            TenantContext.setCurrentTenant(ApplicationConstans.Actions.SYSTEM_TENANT_ID);
           return transactionTemplate.execute(status -> {
               try{
                   PlatformInstallModel platform = flexibleSearch.find(new PlatformInstallModel(tenantId));

                   if (Objects.isNull(platform)) {
                       platform = new PlatformInstallModel(tenantId);
                       platform.setId(tenantId);
                       platform.setStartedAt(LocalDateTime.now());
                       platform.setStatus(flexibleSearch.find(PlatformInstallStatusModel.NOT_INSTALLED));
                       persistenceManager.save(platform);
                   }
                   return platform;
               } catch (Exception e) {
                   throw new RuntimeException(e);
               }
            });
        } finally {
            TenantContext.clear();
        }
    }

    /**
     *
     * @param tenantId
     * @throws Exception
     */
    private void changePlatformInstallStatus(@NonNull String tenantId)  throws Exception {
        try {
            TenantContext.setCurrentTenant(ApplicationConstans.Actions.SYSTEM_TENANT_ID);
            final PlatformInstallModel platform = flexibleSearch.find(new PlatformInstallModel(tenantId));
            if (Objects.isNull(platform)) {
                return;
            }
            boolean allStepCompleted = platform.getHistories()
                    .stream().allMatch(history -> history.getStatus().getCode().equalsIgnoreCase(PlatformInstallStatusModel.COMPLETED.getCode()));
           boolean inErrors = platform.getHistories()
                   .stream().anyMatch(history -> history.getStatus().getCode().equalsIgnoreCase(PlatformInstallStatusModel.FAILLED.getCode()));

           boolean inProgess = platform.getHistories()
                   .stream().anyMatch(history -> history.getStatus().getCode().equalsIgnoreCase(PlatformInstallStatusModel.IN_PROGRESS.getCode()));
           if (allStepCompleted) {
               platform.setStatus(flexibleSearch.find(PlatformInstallStatusModel.COMPLETED));
           } else if (inErrors) {
               platform.setStatus(flexibleSearch.find(PlatformInstallStatusModel.FAILLED));
           } else if (inProgess) {
               platform.setStatus(flexibleSearch.find(PlatformInstallStatusModel.IN_PROGRESS));
           }
            transactionTemplate.execute(status -> {
               try {
                   persistenceManager.save(platform);
                   return status;
               } catch (Exception e) {
                   throw new RuntimeException(e);
               }
            });
        } catch (RuntimeException e) {
            throw new Exception(e.getMessage(), e);
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    public void platformDataInitialization() throws Exception {
        //Update the schema table
        Resource resource = new ClassPathResource("sql/data/01-insert-platform-data.sql");
        executeSqlScript(ApplicationConstans.Actions.SYSTEM_TENANT_ID, resource);
    }

    @Override
    public void platformInitialization() throws Exception {
        //Create scheme if not existe
        try {
            transactionTemplate.execute(status -> {
                try {
                    final String createSchemeQuery = "CREATE SCHEMA IF NOT EXISTS %s";
                    persistenceManager.executeNativeQuery(String.format(createSchemeQuery, ApplicationConstans.Actions.SYSTEM_TENANT_ID), new HashMap<>());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                return status;
            });
        } catch (RuntimeException e) {
            throw new Exception(e.getMessage(), e);
        }

        Resource resource = new ClassPathResource("sql/schema/01-create-config-tables.sql");
        executeSqlScript(ApplicationConstans.Actions.SYSTEM_TENANT_ID, resource);
    }

    @Override
    public void schemeDataUpdate(String tenantId) throws Exception {
        PlatformInstallHistoryModel historyStep = beforePlatformInstallStep(tenantId, PlatformInstallStepModel.SEED_DATA);
        PlatformInstallStatusModel status = PlatformInstallStatusModel.COMPLETED;
       try {
           if (!historyStep.getStatus().getCode().equalsIgnoreCase(PlatformInstallStatusModel.COMPLETED.getCode())) {
               Resource resource = null;
               //Insert custom Action
               resource = new ClassPathResource("sql/data/01-insert-actions.sql");
               executeSqlScript(tenantId, resource);
               //Insert Plugins and workflow elements
               resource = new ClassPathResource("sql/data/02-insert-plugnandworkflows.sql");
               executeSqlScript(tenantId, resource);
               //Initilalisation Backoffice plugin
               resource = new ClassPathResource("sql/data/03-insert-dashboard.sql");
               executeSqlScript(tenantId, resource);
               //Initialisation of metatype
               resource = new ClassPathResource("sql/data/04-update-metatypes.sql");
               executeSqlScript(tenantId, resource);
               //Others
               resource = new ClassPathResource("sql/data/02-insert-others.sql");
               executeSqlScript(tenantId, resource);
           }
       } catch (Exception e) {
           status = PlatformInstallStatusModel.FAILLED;
           throw e;
       } finally {
           afterPlatformInstallStep(historyStep, status);
           changePlatformInstallStatus(tenantId);
       }

    }

    @Override
    public void createIfNoExistsOrganization(String tenantId, Map<String, String> organization) throws Exception {
        PlatformInstallHistoryModel history = beforePlatformInstallStep(tenantId, PlatformInstallStepModel.CREATE_ORG);
        PlatformInstallStatusModel status = PlatformInstallStatusModel.COMPLETED;
        try {
          if (!history.getStatus().getCode().equalsIgnoreCase(PlatformInstallStatusModel.COMPLETED.getCode())) {
              BusinessModel business = new BusinessModel();
              business.setCode(organization.get("code"));
              business.setName(organization.get("name"));
              business.setEmail(organization.get("email"));
              business.setPhone(organization.get("phone"));
              business.setNui(organization.get("nui"));

              BusinessModel dbBusiness = new BusinessModel();
              dbBusiness.setCode(organization.get("code"));
              TenantContext.setCurrentTenant(tenantId);
              dbBusiness = flexibleSearch.find(dbBusiness);

              if (Objects.isNull(dbBusiness)) {
                  try {
                      transactionTemplate.execute(transactionStatus -> {
                          try {
                              persistenceManager.save(business);
                              return transactionStatus;
                          } catch (Exception e) {
                              throw new RuntimeException(e.getMessage(), e);
                          }
                      });

                  } catch (RuntimeException ex) {
                      throw new Exception(ex.getMessage(), ex);
                  }
              }
          }

      } catch (Exception e) {
            status = PlatformInstallStatusModel.FAILLED;
            throw e;
     } finally {
          TenantContext.clear();
          afterPlatformInstallStep(history, status);
          changePlatformInstallStatus(tenantId);
      }
    }

    @Override
    public void createAdminIfNotExists(String tenantId, Map<String, String> admin) throws Exception {
        PlatformInstallHistoryModel history = beforePlatformInstallStep(tenantId, PlatformInstallStepModel.CREATE_ADMIN);
        PlatformInstallStatusModel status = PlatformInstallStatusModel.COMPLETED;
       try {
           if (!history.getStatus().getCode().equalsIgnoreCase(PlatformInstallStatusModel.COMPLETED.getCode())) {
               UserModel user = new UserModel();
               user.setCode(admin.get("username"));
               user.setName(admin.get("fullName"));
               user.setEmail(admin.get("email"));
               user.setPassword(encoder.encode(admin.get("password")));
               UserModel dbUser = new UserModel();
               dbUser.setCode(admin.get("username"));

               TenantContext.setCurrentTenant(tenantId);
               dbUser = flexibleSearch.find(dbUser);

               if (Objects.isNull(dbUser)) {
                   try {

                       transactionTemplate.execute(transactionStatus -> {
                           try {
                               persistenceManager.save(user);
                           } catch (Exception e) {
                               throw new RuntimeException(e.getMessage(), e);
                           }
                           return transactionStatus;
                       });
                   } catch (RuntimeException ex) {
                       throw new Exception(ex.getMessage(), ex);
                   }
               }
           }
       } catch (Exception e) {
           throw e;
       }finally {
           TenantContext.clear();
           afterPlatformInstallStep(history, status);
           changePlatformInstallStatus(tenantId);
       }
    }

    @Override
    public void installBackofficePlugin(String tenantId) throws Exception {
        PlatformInstallHistoryModel history = beforePlatformInstallStep(tenantId, PlatformInstallStepModel.INSTALL_PLUGIN);
        PlatformInstallStatusModel status = PlatformInstallStatusModel.COMPLETED;
        try {
            TenantContext.setCurrentTenant(tenantId);
            transactionTemplate.execute(transactionStatus -> {
                try {
                    RestrictionsContainer container = new RestrictionsContainer();
                    container.addEq("id", "backoffice");
                    List<PluginModel> plugins = flexibleSearch.doSearch(PluginModel.class, container, new HashMap<>(), new HashSet<>(), 0, -1);
                    PluginModel backofficePlugin = plugins.get(0);
                    backofficePlugin.setState(flexibleSearch.find(PluginStateModel.INSTALL));
                    persistenceManager.save(backofficePlugin);
                    pluginManager.stopPlugin(backofficePlugin.getId());
                    pluginManager.startPlugin(backofficePlugin.getId());
                    //Create navigation nodes of the plugin
                    menuNodeService.cleanPluginMenus(backofficePlugin);
                    menuNodeService.buildMenus(backofficePlugin);
                    //Upgrade metatype fields
                    metaTypeService.updateMetaTypeEntities(backofficePlugin.getId());
                    //Create PageTemplate
                    pageTemplateService.createPluginTemplates(backofficePlugin);
                } catch (Exception e)  {
                    throw new RuntimeException(e.getMessage(), e);
                }
                return transactionStatus;
            });
        } catch (RuntimeException e) {
            status = PlatformInstallStatusModel.FAILLED;
            throw new Exception(e.getMessage(), e);
        } finally {
            TenantContext.clear();
            afterPlatformInstallStep(history, status);
            changePlatformInstallStatus(tenantId);
        }
    }


    private void afterPlatformInstallStep(PlatformInstallHistoryModel stepHistory, PlatformInstallStatusModel platformStatus) throws Exception {

        try {
            TenantContext.setCurrentTenant(ApplicationConstans.Actions.SYSTEM_TENANT_ID);
            transactionTemplate.execute(status -> {
                try {
                    stepHistory.setStatus(flexibleSearch.find(platformStatus));
                    stepHistory.setCompletedAt(LocalDateTime.now());
                    persistenceManager.save(stepHistory);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                return null;
            });
        } catch (RuntimeException e) {
            throw new Exception(e.getMessage(), e);
        } finally {
            TenantContext.clear();
        }
    }

    private @NonNull PlatformInstallHistoryModel beforePlatformInstallStep(String tenantId, PlatformInstallStepModel step) throws Exception {
        //Create the database history step if not exist
        try {
            TenantContext.setCurrentTenant(ApplicationConstans.Actions.SYSTEM_TENANT_ID);
            return transactionTemplate.execute(status ->  {
               try {
                   PlatformInstallModel platform = flexibleSearch.find(new PlatformInstallModel(tenantId));
                   PlatformInstallStepModel steps = flexibleSearch.find(step);
                   PlatformInstallHistoryModel stepHistory = flexibleSearch.find(new PlatformInstallHistoryModel(platform, steps));

                   if (Objects.isNull(stepHistory)) {
                       stepHistory = new PlatformInstallHistoryModel(flexibleSearch.find(platform), steps);
                       stepHistory.setStatus(flexibleSearch.find(PlatformInstallStatusModel.IN_PROGRESS));
                       stepHistory.setStartedAt(LocalDateTime.now());
                       persistenceManager.save(stepHistory);
                   }
                   return stepHistory;
               } catch (Exception e) {
                   throw new RuntimeException(e.getMessage(), e);
               }
            });

        } catch (RuntimeException e) {
            throw new Exception(e.getMessage(),e);
        } finally {
            TenantContext.clear();
        }
    }

    /**
     *
     * @param tenantId
     * @param resource
     * @throws Exception
     */
    private void executeSqlScript(String tenantId, Resource resource) throws Exception {
        if (resource.exists()) {
            try {
                TenantContext.setCurrentTenant(tenantId);
                sqlScriptService.executeSqlScript(resource.getContentAsString(StandardCharsets.UTF_8));
            } finally {
                TenantContext.clear();
            }
        }
    }

}
