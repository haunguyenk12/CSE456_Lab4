package edu.eiu.cse456.lab04.service;

import edu.eiu.cse456.lab04.entity.Product;

import java.math.BigDecimal;

public interface ProductService {

    Product createProduct(String name, BigDecimal price, int stockQuantity);
}
