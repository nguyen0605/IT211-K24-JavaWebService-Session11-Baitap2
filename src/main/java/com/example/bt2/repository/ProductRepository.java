package com.example.bt2.repository;

import com.example.bt2.model.Product;

import java.util.Optional;

public interface ProductRepository {

    Optional<Product> findById(String id);

    Product save(Product product);
}
