package com.parcial.leytonpar.inventory.controller;

import com.parcial.leytonpar.inventory.dto.InventoryDTO;
import com.parcial.leytonpar.inventory.service.InventoryService;
import com.parcial.leytonpar.shared.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<InventoryDTO.Response>> create(@Valid @RequestBody InventoryDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Inventory created successfully", inventoryService.create(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<InventoryDTO.Response>>> findAll() {
        return ResponseEntity.ok(ApiResponse.ok("Inventory fetched successfully", inventoryService.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InventoryDTO.Response>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Inventory fetched successfully", inventoryService.findById(id)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InventoryDTO.Response>> update(
            @PathVariable Long id,
            @Valid @RequestBody InventoryDTO.Request request) {
        return ResponseEntity.ok(ApiResponse.ok("Inventory updated successfully", inventoryService.update(id, request)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/movement")
    public ResponseEntity<ApiResponse<InventoryDTO.Response>> moveStock(
            @PathVariable Long id,
            @Valid @RequestBody InventoryDTO.MovementRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Inventory movement applied successfully", inventoryService.moveStock(id, request)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        inventoryService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Inventory deleted successfully", null));
    }
}
