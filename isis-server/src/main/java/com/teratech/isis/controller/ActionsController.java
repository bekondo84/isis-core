package com.teratech.isis.controller;

import com.teratech.actions.ActionService;
import com.teratech.config.TenantContext;
import com.teratech.dao.FlexibleSearch;
import com.teratech.exceptions.ApplicationException;
import com.teratech.extensions.ActionExtension;
import com.teratech.metadata.ActionContextData;
import com.teratech.metadata.DashboardData;
import com.teratech.metadata.MetaData;
import com.teratech.model.PluginModel;
import com.teratech.model.cms.*;
import com.teratech.services.DashboardDataService;
import com.teratech.services.MetaDataService;
import com.teratech.utils.ApplicationConstans;
import com.teratech.utils.ApplicationConstans.Actions;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.xml.bind.JAXBException;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.pf4j.PluginManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.InvocationTargetException;
import java.security.Principal;
import java.util.*;

@RestController
@RequestMapping(ApplicationConstans.API.API_PREFIX+"/actions")
public class ActionsController {
    public final static Logger LOGGER = LoggerFactory.getLogger(ActionsController.class.getName());

    @Autowired
    private FlexibleSearch flexibleSearch;
    @Autowired
    private MetaDataService metaDataService;
    @Autowired
    private ApplicationContext applicationContext;
   @Autowired
    private PluginManager pluginManager;
    @Autowired
   private DashboardDataService dashboardDataService;

    /**
     * Get MetaData for entity associate to navigation node
     * @param name
     * @param principal
     * @param request
     * @return
     */
    @CrossOrigin("*")
      @GetMapping("/navigation/meta/{name}")
      public ResponseEntity<MetaData>  processNavigationMenu(HttpServletRequest request, @PathVariable final String name, final Principal principal) throws Exception {
              try {
                  String tenantId = request.getHeader(Actions.TENANT_HEADER);
                  TenantContext.setCurrentTenant(tenantId);
                  final MenuItemModel menuItem = (MenuItemModel) flexibleSearch.find(new MenuItemModel(name));

                  if (Objects.isNull(menuItem))
                      throw new IllegalArgumentException(String.format("No Navigation node found with name %s", name));
                  return ResponseEntity.ok(metaDataService.buildMetaDataFrom(menuItem));
              } finally {
                  TenantContext.clear();
              }

      }

      @CrossOrigin("*")
      @GetMapping("/navigation/dashboard/{name}")
      public ResponseEntity<DashboardData> processNavigationDashboard(HttpServletRequest request, @PathVariable final String name, final Principal principal) throws Exception {
          String tenantId = request.getHeader(Actions.TENANT_HEADER);
        try {
            TenantContext.setCurrentTenant(tenantId);
            final MenuItemModel menuItem = flexibleSearch.find(new MenuItemModel(name));

            if (Objects.isNull(menuItem))
                throw new IllegalArgumentException(String.format("No Navigation node found with name %s", name));
            //Find Dashboard associate
            final DashboardModel dashboard = flexibleSearch.find(new DashboardModel(menuItem.getType()));
            if (Objects.isNull(dashboard))
                throw new IllegalArgumentException(String.format("No Dashboard record found with name %s", menuItem.getType()));
            return ResponseEntity.ok(dashboardDataService.buildDashboardData(dashboard));
        } finally {
            TenantContext.clear();
        }
      }


    /**
     * Get meta data for entity base on it name, if custom action is provided then use this action to get
     * @param name
     * @param principal
     * @return
     */
    @CrossOrigin("*")
    @GetMapping("/entity/meta/{pluginId}/{pluginVersion}/{name}")
      public ResponseEntity<MetaData> getMetaForTypeCode(HttpServletRequest request, @PathVariable String pluginId, @PathVariable String pluginVersion, @PathVariable final String name, final Principal principal) throws Exception {
        String tenantId = request.getHeader(Actions.TENANT_HEADER);
        try {
            TenantContext.setCurrentTenant(tenantId);
            final PluginModel plugin = flexibleSearch.find(new PluginModel(pluginId, pluginVersion));
            final MetaTypeModel metaType = (MetaTypeModel) flexibleSearch.find(new MetaTypeModel(name, plugin));

            if (Objects.isNull(metaType)) {
                throw new IllegalArgumentException(String.format("No meta type found with name %s", name));
            }
            return ResponseEntity.ok(metaDataService.buildMetaDataFrom(metaType));
        } finally {
            TenantContext.clear();
        }
      }

      @CrossOrigin("*")
      @GetMapping("/dashboard/{code}")
      public  ResponseEntity<DashboardData> getDashboardByCode(HttpServletRequest request, String code, Principal principal) throws Exception {
          String tenantId = request.getHeader(Actions.TENANT_HEADER);
         try {
             TenantContext.setCurrentTenant(tenantId);

             final DashboardModel dashboard = (DashboardModel) flexibleSearch.find(new DashboardModel(code));

             if (Objects.isNull(dashboard)) {
                 throw new IllegalArgumentException(String.format("No dashboard found with code %s", code));
             }

             return ResponseEntity.ok(dashboardDataService.buildDashboardData(dashboard));
         } finally {
             TenantContext.clear();
         }
      }


    /**
     * Execute Post method action, when the value is defautAction then use the defaut action
     * @param context
     * @param action
     * @param principal
     * @return
     */
      @CrossOrigin("*")
      @PostMapping("execute/{action}/{method}")
      public ResponseEntity<ActionContextData> executePostAction(HttpServletRequest request, @RequestBody ActionContextData context, @PathVariable final String action, @PathVariable final String method, final Principal principal) throws ApplicationException {
          String tenantId = request.getHeader(Actions.TENANT_HEADER);
          return executeAction(context, action, method, ActionType.POST, tenantId);
      }

    /**
     * Execute Put method action, when the value is defautAction then use the defaut action
     * @param context
     * @param action
     * @param method
     * @param principal
     * @return
     */
    @CrossOrigin("*")
    @PutMapping("execute/{action}/{method}")
    public ResponseEntity<ActionContextData> executePutAction(HttpServletRequest request, @RequestBody ActionContextData context, @PathVariable final String action, @PathVariable String method, final Principal principal) throws ApplicationException {
        String tenantId = request.getHeader(Actions.TENANT_HEADER);
        return executeAction(context, action, method, ActionType.PUT, tenantId);
    }

    /**
     * Execute Delete method action, when the value is defautAction then use the defaut action
     * @param context
     * @param action
     * @param method
     * @param principal
     * @return
     */
    @CrossOrigin("*")
    @DeleteMapping("execute/{action}/{method}")
    public ResponseEntity<ActionContextData> executeDeleteAction(HttpServletRequest request, @RequestBody ActionContextData context, @PathVariable final String action, @PathVariable String method, final Principal principal) throws ApplicationException {
        String tenantId = request.getHeader(Actions.TENANT_HEADER);
        return executeAction(context, action, method, ActionType.DELETE,  tenantId);
    }

    @CrossOrigin("*")
    @GetMapping("execute/{action}/{method}")
    public ResponseEntity<ActionContextData> executeAction(HttpServletRequest request, @ModelAttribute Map<String, String> context, @PathVariable String action, @PathVariable String method) throws Exception {
           ActionContextData appcontext = new ActionContextData();
           appcontext.put(Actions.TYPECODE, context.get(Actions.TYPECODE));
           appcontext.put(Actions.TYPE, context.get(Actions.TYPE));
           appcontext.put(Actions.PLUGIN, context.get(Actions.PLUGIN));
           appcontext.put(Actions.PAGESIZE, context.get(Actions.PAGESIZE));
           appcontext.put(Actions.NBREOFITEMS, context.get(Actions.NBREOFITEMS));
           final Map<String, String> data = new HashMap<>();

           if (Objects.nonNull(context)) {
               for (String key : context.keySet()) {
                   if (!Arrays.asList(Actions.TYPECODE, Actions.TYPE, Actions.NBREOFITEMS, Actions.PLUGIN, Actions.PAGESIZE).contains(context.get(key))) {
                       data.put(key, context.get(key));
                   }
               }
           }
          appcontext.put(Actions.DATA, data);
          String tenantId = request.getHeader(Actions.TENANT_HEADER);
          return executeAction(appcontext, action, method, ActionType.GET,  tenantId);
    }

    /**
     * Invoke Action method if exists
     * @param context
     * @param actionId
     * @param tenantId
     * @return
     * @throws IllegalAccessException
     * @throws InstantiationException
     * @throws NoSuchFieldException
     * @throws InvocationTargetException
     */
    private ResponseEntity<ActionContextData> executeAction(ActionContextData context, String actionId, String method, ActionType type, String tenantId) throws ApplicationException {

        try {
            TenantContext.setCurrentTenant(tenantId);
            ActionModel action = (ActionModel) flexibleSearch.find(new ActionModel(actionId));
            //Check if the action exists
            if (Objects.isNull(action))
                throw new ApplicationException("500", String.format("No action found with ID %s", actionId));

            //Case where action it is a global action
            if (Objects.isNull(action.getPlugin())) {
                Object bean = applicationContext.getBean(action.getBean());
                //Check that bean implement ActionService interface
                if (!ActionService.class.isAssignableFrom(bean.getClass()))
                    throw new IllegalStateException(String.format("Bean with name %s don't implement Service interface. Please make sure it implement ActionService interface", action.getBean()));

                return ResponseEntity.ok(((ActionService) bean).invoke(action, method, type, context));
            }
            //The Action is link to specific plugin
            List actionExtensions = pluginManager.getExtensions(ActionExtension.class, action.getPlugin().getId());

            if (CollectionUtils.isEmpty(actionExtensions))
                throw new IllegalStateException(String.format("Plugin Configuration Error : No ActionExtension implementation found for plugin %s", action.getPlugin().getId()));

            ActionExtension actionExtension = (ActionExtension) actionExtensions.get(0);

            return ResponseEntity.ok(actionExtension.invoke(context, action, method, type));
        }  catch (ApplicationException e) {
            // Relance telle quelle pour préserver son code d'erreur et sa stacktrace exacte
            throw e;
        } catch (Exception e) {
            // 1. Si une ApplicationException est encapsulée (ex. via InvocationTargetException ou RuntimeException)
            Throwable cause = ExceptionUtils.getRootCause(e);
            if (cause instanceof ApplicationException appEx) {
                throw appEx;
            }

            // 2. Journalisation de la stacktrace complète avant conversion pour l'API
            LOGGER.error("Erreur inattendue lors de l'exécution de l'action '{}' (method={}, type={}, tenant={})",
                    actionId, method, type, tenantId, e);

            // 3. Conserve 'e' comme cause complète et évite un NullPointerException si getMessage() est null
            String errorMessage = (cause != null && StringUtils.isNotBlank(cause.getMessage()))
                    ? cause.getMessage()
                    : e.getClass().getSimpleName();

            throw new ApplicationException("500", errorMessage, e);
        }  finally {
            TenantContext.clear();
        }
    }

}