package com.example.ecommerce.service;

import com.example.ecommerce.entity.Product;
import com.example.ecommerce.repository.ProductRepository;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private ProductRepository productRepository;

    public ProductService(ProductRepository productRepository){
        this.productRepository = productRepository;
    }

    public Product getProductById(Long id){
        return productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found  "+ id)
                );
    }

    public Product createProduct(Product product)
    {
        boolean alreadyExits = productRepository.existsByName(product.getName());

        if(alreadyExits){
            throw new IllegalArgumentException(
              "Product already exists"
            );
        }
        return productRepository.save(product);
    }
}
