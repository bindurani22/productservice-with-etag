package com.simple.productservice.service;

import com.simple.productservice.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;

@Service
public class ProductService {

    private final List<Product> products = new ArrayList<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    private final AtomicLong revision = new AtomicLong(0);

     public ProductService(){
         System.out.println("Initial revision: "+ revision.get());
         create("Keyboard", new BigDecimal("399.90"));
         create("Monitor", new BigDecimal("799.90"));
     }

     public List<Product> findAll(){
         return products;
     }

     public Optional<Product> findById(long id){
         for(Product product : products){
             if(product.id() == id)
                 return Optional.of(product);
         }
         return Optional.empty();
     }

    public synchronized Product create(String name, BigDecimal price) {
        long id = idSequence.incrementAndGet();
        Product product = new Product(id, name, price,1L);
        products.add(product);
        revision.incrementAndGet();
        System.out.println("Current revision: "+ revision.get());
        System.out.println("Created product: "+ product);
        return product;
    }

    public synchronized Optional<Product> update(long id, Predicate<Product> precondition,
                                                 String name, BigDecimal price) {

         Optional<Product> current = findById(id);
         if(current.isEmpty()){
             return Optional.empty();
         }

         if(!precondition.test(current.get())){
             throw new PreconditionFailedException();
         }
         Product current_product = current.get();
         Product updated = new Product(id,name,price,current_product.version() + 1);
         products.add(updated);
         revision.incrementAndGet();
         System.out.println("Current revision: "+ revision.get());
         System.out.println("Updated product: "+ updated);
         return Optional.of(updated);
    }

     public Long getRevision(){
         return revision.get();
     }

    public static class PreconditionFailedException extends RuntimeException {
        public PreconditionFailedException() {
            super("ETag does not match the current version");
        }
    }
}
