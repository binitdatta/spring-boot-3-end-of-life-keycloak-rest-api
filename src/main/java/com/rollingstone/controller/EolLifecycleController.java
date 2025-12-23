package com.rollingstone.controller;


import com.rollingstone.dto.ProductLifecycleResponse;
import com.rollingstone.services.EolLifecycleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/eol")
public class EolLifecycleController {

    private final EolLifecycleService service;

    public EolLifecycleController(EolLifecycleService service) {
        this.service = service;
    }

    @GetMapping("/{product}/lifecycle")
    public ResponseEntity<ProductLifecycleResponse> lifecycle(
            @PathVariable String product,
            @RequestParam(defaultValue = "2") int inactiveCount
    ) {
        return ResponseEntity.ok(service.fetchLifecycle(product, inactiveCount));
    }
}
