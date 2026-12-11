package com.teratech.isis.controller;

import com.teratech.beans.PlatformStatusData;
import com.teratech.exceptions.ApplicationException;
import com.teratech.isis.platform.PlatformBootstrap;
import com.teratech.utils.ApplicationConstans;
import org.apache.commons.lang.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Objects;

@RestController
@RequestMapping(ApplicationConstans.API.API_PREFIX)
public class PlatformController {

    private final PlatformBootstrap platformBootstrap;


    public PlatformController(PlatformBootstrap platformBootstrap) {
        this.platformBootstrap = platformBootstrap;
    }

    @CrossOrigin("*")
    @GetMapping("/public/platform/status")
    public ResponseEntity<PlatformStatusData> platformStatus(Principal principal) throws Exception {
         PlatformStatusData platformStatus = new PlatformStatusData(true, false, null);

         platformStatus.setInitialized(platformBootstrap.isInitialized());
         platformStatus.setAuthenticated(false);
         platformStatus.setServerVersion(platformBootstrap.getProperties().get("version"));

         return ResponseEntity.ok(platformStatus);
    }

    @GetMapping("/secured/platform/status")
    public ResponseEntity<PlatformStatusData> securePlatformStatus(Principal principal) throws Exception {
        PlatformStatusData platformStatus = new PlatformStatusData(true, false, null);

        platformStatus.setInitialized(platformBootstrap.isInitialized());
        platformStatus.setAuthenticated(true);
        platformStatus.setServerVersion(platformBootstrap.getProperties().get("version"));

        return ResponseEntity.ok(platformStatus);
    }


    @CrossOrigin("*")
    @PostMapping("/public/platform/setup/schema")
    public ResponseEntity<Boolean> dataBaseInitializer(Principal principal) throws Exception {

        return  ResponseEntity.ok(true);
    }

    @CrossOrigin("*")
    @PostMapping("/public/platform/setup/seed-data")
    public ResponseEntity<Boolean> seedDatabase(Principal principal) throws Exception {
        return  ResponseEntity.ok(true);
    }

    @CrossOrigin("*")
    @PostMapping("/public/platform/setup/organization")
    public ResponseEntity<Boolean> setOrganization(Principal principal) throws Exception {
        return  ResponseEntity.ok(true);
    }

    @CrossOrigin("*")
    @PostMapping("/public/platform/setup/admin")
    public ResponseEntity<Boolean> setAdminstator(Principal principal) throws Exception {
        return  ResponseEntity.ok(true);
    }

    @CrossOrigin("*")
    @PostMapping("/public/platform/setup/plugins")
    public ResponseEntity<Boolean> instalPlugins(Principal principal) throws Exception {
        return  ResponseEntity.ok(true);
    }
}
