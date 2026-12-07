package com.simple.productservice.model;

import java.math.BigDecimal;

public record ProductRequest(String name, BigDecimal price) {
}
