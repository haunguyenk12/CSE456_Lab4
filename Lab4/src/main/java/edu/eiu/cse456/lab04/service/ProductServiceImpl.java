package edu.eiu.cse456.lab04.service;

import edu.eiu.cse456.lab04.entity.Product;
import edu.eiu.cse456.lab04.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Product createProduct(String name, BigDecimal price, int stockQuantity) {
        Product product = new Product(name, price, stockQuantity);
        return productRepository.save(product);
    }
}
