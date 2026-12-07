package com.simple.productservice.model;

import java.math.BigDecimal;

public record Product(long id, String name, BigDecimal price, long version ) {

    public String etag() {
        return "\"product-" + id + "-v" + version + "\""; }
}
