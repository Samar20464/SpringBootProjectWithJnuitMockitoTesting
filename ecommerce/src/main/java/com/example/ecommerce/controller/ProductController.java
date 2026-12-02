package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Product;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Web layer for products: it receives HTTP requests, calls
 * {@link ProductService} and returns HTTP responses with JSON bodies.
 *
 * <p>The controller contains no business logic. It only maps HTTP to service
 * calls, so it can be tested with {@code @WebMvcTest} and a mocked
 * {@link ProductService}.
 *
 * <p>Note: this class has no {@code @RestController} (or {@code @Controller})
 * annotation and no class-level {@code @RequestMapping}. Spring therefore does
 * not register it as a bean, and the endpoints below are not exposed yet.
 * See "Known issues" in the README.
 */
public class ProductController {

    /** Service that holds the product business logic. */
    ProductService productService;

    /**
     * Constructor injection of the {@link ProductService} bean.
     *
     * @param productService the product service
     */
    public ProductController(ProductService productService){
        this.productService = productService;
    }


    /**
     * Returns one product by id.
     *
     * <p>Example: {@code GET /1} returns {@code 200 OK} and the product as JSON.
     *
     * @param id the product id, taken from the URL path
     * @return {@code 200 OK} with the product in the body
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id){
        Product product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }



    /**
     * Creates a product from the JSON request body.
     *
     * <p>Note: the path is {@code "/{product}"}, so the client must send an extra
     * path segment (for example {@code POST /new}). The path variable is not
     * used; the product comes from the request body.
     *
     * @param product the product to create, deserialised from JSON by Jackson
     * @return {@code 201 Created} with the stored product (including its new id)
     */
    @PostMapping("/{product}")
    public ResponseEntity<Product> createProduct(
            @RequestBody Product product){

        Product saveProduct = productService.createProduct(product);

        // 201 Created is the correct status for a newly created resource.
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(saveProduct);
    }

}
