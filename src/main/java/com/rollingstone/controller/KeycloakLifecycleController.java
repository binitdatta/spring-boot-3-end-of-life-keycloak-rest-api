package com.rollingstone.controller;

import com.rollingstone.dto.KeycloakLifecycleResponse;
import com.rollingstone.services.KeycloakLifecycleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class KeycloakLifecycleController {

    private final KeycloakLifecycleService service;

    public KeycloakLifecycleController(KeycloakLifecycleService service) {
        this.service = service;
    }

    @GetMapping("/api/keycloak/lifecycle")
    public ResponseEntity<KeycloakLifecycleResponse> lifecycle() {
        return ResponseEntity.ok(service.fetchLifecycle());
    }
}
