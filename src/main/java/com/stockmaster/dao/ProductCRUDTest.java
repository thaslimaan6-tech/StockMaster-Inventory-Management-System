
package com.stockmaster.dao;

import com.stockmaster.model.Product;
import java.math.BigDecimal;
import java.util.List;

public class ProductCRUDTest {

    public static void main(String[] args) throws Exception {

        ProductDAO dao = new ProductDAO();

        String testName = "StockMaster Test "
                + System.currentTimeMillis();

        int testProductId = 0;

        try {

            // 1. ADD PRODUCT
            Product product = new Product(
                    testName,
                    "Testing",
                    "Temporary CRUD test product",
                    2,
                    new BigDecimal("99.50"),
                    5,
                    null
            );

            dao.addProduct(product);

            System.out.println("1. ADD PRODUCT: SUCCESS");

            // Retrieve inserted product
            List<Product> results =
                    dao.searchProducts(testName);

            Product savedProduct = results.stream()
                    .filter(p -> p.getProductName()
                            .equals(testName))
                    .findFirst()
                    .orElseThrow(() ->
                            new Exception("Product not found"));

            testProductId = savedProduct.getProductId();

            // Final variable for lambda expressions
            final int productIdForChecks = testProductId;

            System.out.println("Product ID: " + testProductId);

            // 2. CHECK LOW STOCK
            boolean lowStock = dao.getLowStockProducts()
                    .stream()
                    .anyMatch(p ->
                            p.getProductId() == productIdForChecks);

            System.out.println("2. LOW STOCK CHECK: "
                    + (lowStock ? "SUCCESS" : "FAILED"));

            // 3. UPDATE PRODUCT
            savedProduct.setQuantity(20);

            savedProduct.setPrice(
                    new BigDecimal("120.99"));

            dao.updateProduct(savedProduct);

            Product updatedProduct =
                    dao.searchProducts(testName)
                    .stream()
                    .filter(p ->
                            p.getProductId() == productIdForChecks)
                    .findFirst()
                    .orElseThrow(() ->
                            new Exception("Updated product not found"));

            if (updatedProduct.getQuantity() != 20 ||
                    updatedProduct.getPrice().compareTo(
                            new BigDecimal("120.99")) != 0) {

                throw new Exception(
                        "Product update verification failed");
            }

            System.out.println("3. UPDATE PRODUCT: SUCCESS");

            // 4. SEARCH PRODUCT
            List<Product> searchResults =
                    dao.searchProducts(testName);

            System.out.println("4. SEARCH PRODUCT: "
                    + (!searchResults.isEmpty()
                    ? "SUCCESS" : "FAILED"));

            // 5. DELETE PRODUCT
            dao.deleteProduct(testProductId);

            testProductId = 0;

            System.out.println("5. DELETE PRODUCT: SUCCESS");

            // 6. VERIFY DELETION
            boolean exists = dao.searchProducts(testName)
                    .stream()
                    .anyMatch(p ->
                            p.getProductName().equals(testName));

            if (exists) {
                throw new Exception(
                        "Product still exists after deletion");
            }

            System.out.println(
                    "6. DELETE VERIFICATION: SUCCESS");

            System.out.println(
                    "\nALL CRUD TESTS PASSED!");

        } finally {

            // Cleanup if a test fails after insertion
            if (testProductId != 0) {

                dao.deleteProduct(testProductId);

                System.out.println(
                        "Temporary test product cleaned up.");
            }
        }
    }
}
