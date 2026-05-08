package com.parcial.leytonpar.inventory.service;

import com.parcial.leytonpar.inventory.dto.InventoryDTO;
import com.parcial.leytonpar.inventory.model.Inventory;
import com.parcial.leytonpar.inventory.repository.InventoryRepository;
import com.parcial.leytonpar.products.model.Product;
import com.parcial.leytonpar.products.repository.ProductRepository;
import com.parcial.leytonpar.shared.exception.BadRequestException;
import com.parcial.leytonpar.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public InventoryService(InventoryRepository inventoryRepository, ProductRepository productRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional("mysqlTransactionManager")
    public InventoryDTO.Response create(InventoryDTO.Request request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));
        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setAvailableQuantity(request.getAvailableQuantity());
        Inventory saved = inventoryRepository.save(inventory);
        return toResponse(saved);
    }

    @Transactional(readOnly = true, transactionManager = "mysqlTransactionManager")
    public List<InventoryDTO.Response> findAll() {
        return inventoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true, transactionManager = "mysqlTransactionManager")
    public InventoryDTO.Response findById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional("mysqlTransactionManager")
    public InventoryDTO.Response update(Long id, InventoryDTO.Request request) {
        Inventory inventory = findEntityById(id);
        if (!inventory.getProduct().getId().equals(request.getProductId())) {
            Product product = productRepository.findById(request.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));
            inventory.setProduct(product);
        }
        inventory.setAvailableQuantity(request.getAvailableQuantity());
        return toResponse(inventoryRepository.save(inventory));
    }

    @Transactional("mysqlTransactionManager")
    public InventoryDTO.Response moveStock(Long id, InventoryDTO.MovementRequest request) {
        Inventory inventory = findEntityById(id);
        int updatedQuantity = inventory.getAvailableQuantity() + request.getQuantityChange();
        if (updatedQuantity < 0) {
            throw new BadRequestException("Inventory cannot be negative");
        }
        inventory.setAvailableQuantity(updatedQuantity);
        return toResponse(inventoryRepository.save(inventory));
    }

    @Transactional("mysqlTransactionManager")
    public void delete(Long id) {
        inventoryRepository.delete(findEntityById(id));
    }

    @Transactional(readOnly = true, transactionManager = "mysqlTransactionManager")
    public Inventory findByProductId(Long productId) {
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product id: " + productId));
    }

    @Transactional("mysqlTransactionManager")
    public void decreaseStockByProductId(Long productId, int quantity) {
        Inventory inventory = findByProductId(productId);
        int updatedQuantity = inventory.getAvailableQuantity() - quantity;
        if (updatedQuantity < 0) {
            throw new BadRequestException("Not enough stock for this product");
        }
        inventory.setAvailableQuantity(updatedQuantity);
        inventoryRepository.save(inventory);
    }

    private Inventory findEntityById(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found with id: " + id));
    }

    private InventoryDTO.Response toResponse(Inventory inventory) {
        InventoryDTO.Response response = new InventoryDTO.Response();
        response.setId(inventory.getId());
        response.setProductId(inventory.getProduct().getId());
        response.setProductName(inventory.getProduct().getName());
        response.setAvailableQuantity(inventory.getAvailableQuantity());
        response.setLastUpdated(inventory.getLastUpdated());
        return response;
    }
}
