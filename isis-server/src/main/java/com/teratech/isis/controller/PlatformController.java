package com.teratech.isis.controller;

import com.teratech.beans.PlatformStatusData;
import com.teratech.exceptions.ApplicationException;
import com.teratech.isis.platform.PlatformBootstrap;
import com.teratech.model.security.BusinessModel;
import com.teratech.utils.ApplicationConstans;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping(ApplicationConstans.API.API_PREFIX)
public class PlatformController {
    private static Logger logger = LoggerFactory.getLogger(PlatformController.class);

    private final PlatformBootstrap platformBootstrap;


    public PlatformController(PlatformBootstrap platformBootstrap) {
        this.platformBootstrap = platformBootstrap;
    }

    /**
     *
     * @param tenantId
     * @return
     * @throws Exception
     */
    @CrossOrigin("*")
    @GetMapping("public/platform/validate/{tenantId}")
    public ResponseEntity<Boolean> checkIfSchemeExist(@PathVariable("tenantId") final String tenantId) throws Exception{
        return ResponseEntity.ok(platformBootstrap.isSchemeExist(tenantId));
    }

    @CrossOrigin("*")
    @GetMapping("/public/platform/status")
    public ResponseEntity<PlatformStatusData> platformStatus(HttpServletRequest request, Principal principal) throws Exception {
         PlatformStatusData platformStatus = new PlatformStatusData(true, false, null);
         String tenantId = request.getHeader("X-Tenant-ID");

         platformStatus.setInitialized(platformBootstrap.isInitialized(tenantId));
         platformStatus.setAuthenticated(platformBootstrap.isUnauthenticated(tenantId));
         platformStatus.setServerVersion(platformBootstrap.getProperties().get("version"));

         return ResponseEntity.ok(platformStatus);
    }

    @GetMapping("/secured/platform/status")
    public ResponseEntity<PlatformStatusData> securePlatformStatus(HttpServletRequest request, Principal principal) throws Exception {
        PlatformStatusData platformStatus = new PlatformStatusData(true, false, null);

        String tenantId = request.getHeader("X-Tenant-ID");

        platformStatus.setInitialized(platformBootstrap.isInitialized(tenantId));
        platformStatus.setAuthenticated(true);
        platformStatus.setServerVersion(platformBootstrap.getProperties().get("version"));

        return ResponseEntity.ok(platformStatus);
    }


    @CrossOrigin("*")
    @PostMapping("/public/platform/setup/schema/{tenantId}")
    public ResponseEntity<Boolean> dataBaseInitializer(@PathVariable("tenantId") String tenantId, Principal principal) throws Exception {
         platformBootstrap.schemeInitialization(tenantId);
        return  ResponseEntity.ok(true);
    }

    @CrossOrigin("*")
    @PostMapping("/public/platform/setup/seed-data/{tenantId}")
    public ResponseEntity<Boolean> seedDatabase(@PathVariable("tenantId") String tenantId,Principal principal) throws Exception {
        platformBootstrap.schemeDataUpdate(tenantId);
        return  ResponseEntity.ok(true);
    }

    @CrossOrigin("*")
    @PostMapping("/public/platform/setup/organization/{tenantId}")
    public ResponseEntity<Boolean> setOrganization(@RequestBody Map<String, String> organization,  @PathVariable("tenantId") String tenantId, Principal principal) throws Exception {
        platformBootstrap.createIfNoExistsOrganization(tenantId, organization);
        return  ResponseEntity.ok(true);
    }

    @CrossOrigin("*")
    @PostMapping("/public/platform/setup/admin/{tenantId}")
    public ResponseEntity<Boolean> setAdminstator(@RequestBody Map<String, String> admin, @PathVariable("tenantId") String tenantId, Principal principal) throws Exception {
        platformBootstrap.createAdminIfNotExists(tenantId, admin);
        return  ResponseEntity.ok(true);
    }

    @CrossOrigin("*")
    @PostMapping("/public/platform/setup/plugins/{tenantId}")
    public ResponseEntity<Boolean> instalPlugins(@PathVariable("tenantId") String tenantId, Principal principal) throws Exception {
        platformBootstrap.installBackofficePlugin(tenantId);
        return  ResponseEntity.ok(true);
    }
}
