package com.teratech.isis.controller;

import com.teratech.beans.PlatformStatusData;
import com.teratech.isis.platform.PlatformBootstrap;
import com.teratech.utils.ApplicationConstans;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Objects;

@RestController
@RequestMapping(ApplicationConstans.API.API_PREFIX+"/public/platform")
public class PlatformController {

    private final PlatformBootstrap platformBootstrap;


    public PlatformController(PlatformBootstrap platformBootstrap) {
        this.platformBootstrap = platformBootstrap;
    }

    @CrossOrigin("*")
    @GetMapping("/status")
    public ResponseEntity<PlatformStatusData> platformStatus(Principal principal) throws Exception {
         PlatformStatusData platformStatus = new PlatformStatusData();
         platformStatus.setInitialized(platformBootstrap.isInitialized());
         platformStatus.setAuthenticated(Objects.isNull(principal)? false : true);
         platformStatus.setServerVersion(platformBootstrap.getProperties().get("version"));
         return ResponseEntity.ok(platformStatus);
    }

    @CrossOrigin("*")
    @PostMapping("/setup/schema")
    public ResponseEntity<Boolean> dataBaseInitializer(Principal principal) throws Exception {

        return  ResponseEntity.ok(true);
    }

    @CrossOrigin("*")
    @PostMapping("/setup/seed-data")
    public ResponseEntity<Boolean> seedDatabase(Principal principal) throws Exception {
        return  ResponseEntity.ok(true);
    }

    @CrossOrigin("*")
    @PostMapping("/setup/organization")
    public ResponseEntity<Boolean> setOrganization(Principal principal) throws Exception {
        return  ResponseEntity.ok(true);
    }

    @CrossOrigin("*")
    @PostMapping("/setup/admin")
    public ResponseEntity<Boolean> setAdminstator(Principal principal) throws Exception {
        return  ResponseEntity.ok(true);
    }

    @CrossOrigin("*")
    @PostMapping("/setup/plugins")
    public ResponseEntity<Boolean> instalPlugins(Principal principal) throws Exception {
        return  ResponseEntity.ok(true);
    }
}
