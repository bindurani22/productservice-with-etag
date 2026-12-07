package com.simple.productservice.controller;

import com.simple.productservice.model.Product;
import com.simple.productservice.model.ProductRequest;
import com.simple.productservice.service.ProductService;
import org.apache.coyote.Response;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import static java.util.regex.Pattern.matches;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Get product list
    @GetMapping
    public ResponseEntity<List<Product>> list(@RequestHeader(value = HttpHeaders.IF_NONE_MATCH, required = false) String ifNoneMatch) {
        String etag = "\"products-rev-" + productService.getRevision() + "\"";
        if (ifNoneMatch != null && ifNoneMatch.equals(etag)) {
            return ResponseEntity.status(HttpStatus.NOT_MODIFIED).eTag(etag).build();
        }
        return ResponseEntity.ok().eTag(etag).body(productService.findAll());
    }

    // Get individual product
    @GetMapping("{id}")
    public ResponseEntity<Product> get(@PathVariable long id,
                                       @RequestHeader(value = HttpHeaders.IF_NONE_MATCH, required = false) String ifNoneMatch) {
        Optional<Product> found = productService.findById(id);

        if (found.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Product product = found.get();
        String etag = product.etag();
        if (ifNoneMatch != null && ifNoneMatch.equals(etag)) {
            return ResponseEntity.status(HttpStatus.NOT_MODIFIED).eTag(etag).build();
        }
        return ResponseEntity.ok().eTag(etag).body(product);
    }

    // Create new product
    @PostMapping
    public ResponseEntity<Product> create(@RequestBody ProductRequest request) {
        if(!isValidRequest(request)) {
            return ResponseEntity.badRequest().build();
        }
        Product new_product = productService.create(request.name(), request.price());
        return ResponseEntity.ok()//created(URI.create("/api/products" + new_product.id()))
                .eTag(new_product.etag())
                .body(new_product);
    }
    //Update new product
    public ResponseEntity<Product> update(@PathVariable long id,
            @RequestHeader(value = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @RequestBody ProductRequest request) {

        if (!isValidRequest(request)) {
            return ResponseEntity.badRequest().build();
        }
        Optional<Product> updated = productService.update(
                id,
                current -> ifMatch == null || matches(ifMatch, current.etag()),
                request.name(),
                request.price());
        if (updated.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Product product = updated.get();
        return ResponseEntity.ok()
                .eTag(product.etag())
                .body(product);
    }


    private static boolean isValidRequest(ProductRequest request) {
        return request.name() != null && request.price() != null;
    }

    public ResponseEntity<String> handlePreconditionFailed(ProductService.PreconditionFailedException ex) {
        return ResponseEntity.status(HttpStatus.PRECONDITION_FAILED).body(ex.getMessage());
    }
}
