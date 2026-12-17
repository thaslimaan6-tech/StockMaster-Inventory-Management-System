
package com.stockmaster.dao;

import com.stockmaster.model.Supplier;
import java.util.List;

public class SupplierCRUDTest {

    public static void main(String[] args) {

        SupplierDAO dao = new SupplierDAO();

        try {

            // 1. ADD SUPPLIER
            Supplier supplier = new Supplier(
                "Tech World",
                "Rahul Kumar",
                "9876543210",
                "techworld@example.com",
                "Hyderabad"
            );

            dao.addSupplier(supplier);
            System.out.println("1. ADD SUPPLIER: SUCCESS");

            // 2. VIEW ALL SUPPLIERS
            List<Supplier> suppliers = dao.getAllSuppliers();

            System.out.println("\n2. VIEW SUPPLIERS: SUCCESS");

            for (Supplier s : suppliers) {
                System.out.println(
                    s.getSupplierId() + " - " +
                    s.getSupplierName()
                );
            }

            // Find the newly inserted supplier
            Supplier added = suppliers.stream()
                .filter(s -> "techworld@example.com"
                    .equals(s.getEmail()))
                .findFirst()
                .orElseThrow(() ->
                    new RuntimeException("Supplier not found")
                );

            int supplierId = added.getSupplierId();

            // 3. UPDATE SUPPLIER
            added.setPhone("9123456780");
            dao.updateSupplier(added);

            System.out.println("3. UPDATE SUPPLIER: SUCCESS");

            // 4. SEARCH SUPPLIER
            List<Supplier> results =
                dao.searchSuppliers("Tech World");

            System.out.println(
                "4. SEARCH SUPPLIER: " +
                (results.isEmpty() ? "FAILED" : "SUCCESS")
            );

            // 5. DELETE SUPPLIER
            dao.deleteSupplier(supplierId);

            System.out.println("5. DELETE SUPPLIER: SUCCESS");

            System.out.println(
                "\nALL SUPPLIER CRUD TESTS COMPLETED!"
            );

        } catch (Exception e) {

            System.out.println("TEST FAILED!");
            e.printStackTrace();
        }
    }
}
