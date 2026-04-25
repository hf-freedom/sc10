package com.inventory.service;

import com.inventory.model.Product;
import com.inventory.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private DataStore dataStore;

    public List<Product> findAll() {
        return new ArrayList<>(dataStore.getProducts().values());
    }

    public Product findById(Long id) {
        return dataStore.getProducts().get(id);
    }

    public Product create(Product product) {
        product.setId(dataStore.nextProductId());
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        dataStore.getProducts().put(product.getId(), product);
        return product;
    }

    public Product update(Long id, Product product) {
        Product existing = dataStore.getProducts().get(id);
        if (existing == null) {
            return null;
        }
        if (product.getName() != null) {
            existing.setName(product.getName());
        }
        if (product.getSpec() != null) {
            existing.setSpec(product.getSpec());
        }
        if (product.getUnit() != null) {
            existing.setUnit(product.getUnit());
        }
        if (product.getStatus() != null) {
            existing.setStatus(product.getStatus());
        }
        existing.setUpdateTime(LocalDateTime.now());
        return existing;
    }

    public boolean delete(Long id) {
        return dataStore.getProducts().remove(id) != null;
    }
}
