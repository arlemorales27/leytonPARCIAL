package com.parcial.leytonpar.products.service;

import com.parcial.leytonpar.inventory.model.Inventory;
import com.parcial.leytonpar.inventory.repository.InventoryRepository;
import com.parcial.leytonpar.products.dto.ProductDTO;
import com.parcial.leytonpar.products.model.Product;
import com.parcial.leytonpar.products.repository.ProductRepository;
import com.parcial.leytonpar.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    public ProductService(ProductRepository productRepository, InventoryRepository inventoryRepository) {
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional("mysqlTransactionManager")
    public ProductDTO.Response create(ProductDTO.Request request) {
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(request.getCategory());
        Product savedProduct = productRepository.save(product);

        Inventory inventory = new Inventory();
        inventory.setProduct(savedProduct);
        inventory.setAvailableQuantity(request.getStock());
        inventoryRepository.save(inventory);
        return toResponse(savedProduct);
    }

    @Transactional(readOnly = true, transactionManager = "mysqlTransactionManager")
    public List<ProductDTO.Response> findAll() {
        return productRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true, transactionManager = "mysqlTransactionManager")
    public ProductDTO.Response findById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional("mysqlTransactionManager")
    public ProductDTO.Response update(Long id, ProductDTO.Request request) {
        Product product = findEntityById(id);
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(request.getCategory());
        Product saved = productRepository.save(product);

        inventoryRepository.findByProductId(saved.getId()).ifPresent(inventory -> {
            inventory.setAvailableQuantity(request.getStock());
            inventoryRepository.save(inventory);
        });
        return toResponse(saved);
    }

    @Transactional("mysqlTransactionManager")
    public void delete(Long id) {
        Product product = findEntityById(id);
        product.setActive(false);
        productRepository.save(product);
    }

    @Transactional(readOnly = true, transactionManager = "mysqlTransactionManager")
    public Product findEntityById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    private ProductDTO.Response toResponse(Product product) {
        ProductDTO.Response response = new ProductDTO.Response();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setStock(product.getStock());
        response.setCategory(product.getCategory());
        response.setActive(product.isActive());
        inventoryRepository.findByProductId(product.getId())
                .ifPresent(inventory -> response.setAvailableQuantity(inventory.getAvailableQuantity()));
        return response;
    }
}
