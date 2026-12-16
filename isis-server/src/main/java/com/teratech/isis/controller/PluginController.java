package com.teratech.isis.controller;

import com.teratech.config.TenantContext;
import com.teratech.exceptions.ApplicationException;
import com.teratech.exceptions.ModelServiceException;
import com.teratech.isis.actions.DefaultAction;
import com.teratech.metadata.ActionContextData;
import com.teratech.model.PluginModel;
import com.teratech.services.PluginService;
import com.teratech.utils.ApplicationConstans;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.xml.bind.JAXBException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.text.ParseException;
import java.util.List;

@RestController
@RequestMapping(ApplicationConstans.API.API_PREFIX+"/plugins")
public class PluginController {

    @Autowired
    private PluginService pluginService;
    @Autowired
    private DefaultAction defaultAction;


    @CrossOrigin("*")
    @PostMapping
    public ResponseEntity<List<PluginModel>> getPlugins(HttpServletRequest request, @RequestBody ActionContextData context) throws ApplicationException {
       try {
           String tenantId = request.getHeader(ApplicationConstans.Actions.TENANT_HEADER);
           TenantContext.setCurrentTenant(tenantId);
           context = defaultAction.getItems(context);
           return ResponseEntity.ok((List<PluginModel>) context.get(ApplicationConstans.Actions.DATA));
       } catch (Exception e) {
           throw new ApplicationException("500", e);
       } finally {
           TenantContext.clear();
       }
    }

    @CrossOrigin("*")
    @PostMapping("/refresh")
    public ResponseEntity<String> refresh(HttpServletRequest request) throws ApplicationException {
      try {
          String tenantId = request.getHeader(ApplicationConstans.Actions.TENANT_HEADER);
          TenantContext.setCurrentTenant(tenantId);
          return ResponseEntity.ok(pluginService.refresh());
      } catch (Exception e) {
          throw new ApplicationException("500", e);
      } finally {
          TenantContext.clear();
      }
    }

    @CrossOrigin("*")
    @PostMapping("/initialize")
    public ResponseEntity<String> initialize(HttpServletRequest request) throws ApplicationException {
       try {
           String tenantId = request.getHeader(ApplicationConstans.Actions.TENANT_HEADER);
           TenantContext.setCurrentTenant(tenantId);
           return ResponseEntity.ok(pluginService.initialize());
       } catch (Exception e) {
           throw new ApplicationException("500", e);
       } finally {
           TenantContext.clear();
       }
    }

    @CrossOrigin("*")
    @PostMapping ("/install")
    public ResponseEntity<Boolean> sayHello(HttpServletRequest request, @RequestParam String plugin, @RequestParam(required = false) String version) throws ApplicationException {
        try {
            String tenantId = request.getHeader(ApplicationConstans.Actions.TENANT_HEADER);
            TenantContext.setCurrentTenant(tenantId);
            return ResponseEntity.ok(pluginService.install(plugin));
        } finally {
            TenantContext.clear();
        }
    }

    @CrossOrigin("*")
    @GetMapping
    public ResponseEntity<List<PluginModel>> getAllPlugins(HttpServletRequest request, @RequestParam int start, @RequestParam int max) throws ApplicationException {

        try {
            String tenantId = request.getHeader(ApplicationConstans.Actions.TENANT_HEADER);
            TenantContext.setCurrentTenant(tenantId);
            return ResponseEntity.ok(pluginService.getPlugins(start, max));
        } catch (Exception e) {
            throw new ApplicationException("500", e);
        } finally {
            TenantContext.clear();
        }

    }
}
