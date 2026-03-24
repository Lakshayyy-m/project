package com.example.project.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.project.PageResult;
import com.example.project.entity.CategoryEntity;
import com.example.project.entity.ProductEntity;
import com.example.project.repository.CategoryRepository;
import com.example.project.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<ProductEntity> findFiltered(String name, Long categoryId, Boolean inStock,
                                            String sortBy, String sortDir, int page, int size) {
        return productRepository.findFiltered(name, categoryId, inStock, sortBy, sortDir, page, size);
    }

    public PageResult<ProductEntity> findFilteredPaged(String name, Long categoryId, Boolean inStock,
                                                       String sortBy, String sortDir, int page, int size) {
        List<ProductEntity> items = productRepository.findFiltered(name, categoryId, inStock, sortBy, sortDir, page, size);
        long totalItems = productRepository.countFiltered(name, categoryId, inStock);
        return new PageResult<>(items, totalItems, page, size);
    }

    public ProductEntity findById(Long id) {
        return productRepository.findById(id);
    }

    public List<ProductEntity> findAll() {
        return productRepository.findAll();
    }

    public ProductEntity create(String name, String description, BigDecimal price,
                                int stockQty, Long categoryId) {
        CategoryEntity category = categoryRepository.findById(categoryId);
        if (category == null) {
            throw new IllegalArgumentException("Category not found");
        }
        ProductEntity product = new ProductEntity(name, description, price, stockQty, true, category);
        return productRepository.save(product);
    }

    public ProductEntity update(Long id, String name, String description, BigDecimal price,
                                int stockQty, Long categoryId) {
        ProductEntity product = productRepository.findById(id);
        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }
        CategoryEntity category = categoryRepository.findById(categoryId);
        if (category == null) {
            throw new IllegalArgumentException("Category not found");
        }
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStockQty(stockQty);
        product.setCategory(category);
        return productRepository.save(product);
    }

    public void deactivate(Long id) {
        ProductEntity product = productRepository.findById(id);
        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }
        product.setActive(false);
        productRepository.save(product);
    }
}
