
package com.stockmaster.dao;

import com.stockmaster.model.Product;

import java.math.BigDecimal;

public class ProductTest {

    public static void main(String[] args) {

        ProductDAO dao = new ProductDAO();

        try {

            // Test 1: Display existing products
            System.out.println("===== ALL PRODUCTS =====");

            dao.getAllProducts().forEach(product ->
                    System.out.println(
                            product.getProductId() + " | " +
                            product.getProductName() + " | " +
                            product.getQuantity() + " | " +
                            product.getPrice()
                    )
            );

            // Test 2: Display low-stock products
            System.out.println("\n===== LOW STOCK PRODUCTS =====");

            dao.getLowStockProducts().forEach(product ->
                    System.out.println(product.getProductName())
            );

            System.out.println("\nPRODUCT DAO TEST COMPLETED!");

        } catch (Exception e) {
            System.out.println("TEST FAILED!");
            e.printStackTrace();
        }
    }
}
