
package com.stockmaster.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Product {

    private int productId;
    private String productName;
    private String category;
    private String description;
    private int quantity;
    private BigDecimal price;
    private int reorderLevel;
    private Integer supplierId;
    private LocalDateTime createdAt;

    // Default constructor
    public Product() {
    }

    // Constructor for adding a new product
    public Product(String productName, String category,
                   String description, int quantity,
                   BigDecimal price, int reorderLevel,
                   Integer supplierId) {

        this.productName = productName;
        this.category = category;
        this.description = description;
        this.quantity = quantity;
        this.price = price;
        this.reorderLevel = reorderLevel;
        this.supplierId = supplierId;
    }

    // Getters and Setters

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public Integer getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Integer supplierId) {
        this.supplierId = supplierId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return productName;
    }
}
