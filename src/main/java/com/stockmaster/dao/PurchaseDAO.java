
package com.stockmaster.dao;

import com.stockmaster.database.DBConnection;
import com.stockmaster.model.Purchase;
import com.stockmaster.model.PurchaseItem;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PurchaseDAO {

    // 1. CREATE PURCHASE AND UPDATE STOCK
    public int createPurchase(
            Purchase purchase,
            List<PurchaseItem> items) throws SQLException {

        if (items == null || items.isEmpty()) {
            throw new SQLException("Purchase must contain at least one item.");
        }

        BigDecimal total = BigDecimal.ZERO;

        for (PurchaseItem item : items) {

            if (item.getQuantity() <= 0 ||
                item.getUnitPrice() == null ||
                item.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {

                throw new SQLException("Invalid purchase item details.");
            }

            total = total.add(item.getSubtotal());
        }

        String purchaseSQL =
                "INSERT INTO purchases " +
                "(supplier_id, admin_id, total_amount) " +
                "VALUES (?, ?, ?)";

        String itemSQL =
                "INSERT INTO purchase_items " +
                "(purchase_id, product_id, quantity, unit_price) " +
                "VALUES (?, ?, ?, ?)";

        String stockSQL =
                "UPDATE products SET quantity = quantity + ? " +
                "WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Insert purchase record
                int purchaseId;

                try (PreparedStatement ps =
                        con.prepareStatement(
                            purchaseSQL,
                            Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, purchase.getSupplierId());
                    ps.setInt(2, purchase.getAdminId());
                    ps.setBigDecimal(3, total);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                "Failed to generate purchase ID."
                            );
                        }

                        purchaseId = keys.getInt(1);
                    }
                }

                // Insert purchase items and update stock
                try (PreparedStatement itemPS =
                        con.prepareStatement(itemSQL);

                     PreparedStatement stockPS =
                        con.prepareStatement(stockSQL)) {

                    for (PurchaseItem item : items) {

                        // Insert purchase item
                        itemPS.setInt(1, purchaseId);
                        itemPS.setInt(2, item.getProductId());
                        itemPS.setInt(3, item.getQuantity());
                        itemPS.setBigDecimal(4, item.getUnitPrice());

                        itemPS.executeUpdate();

                        // Increase product stock
                        stockPS.setInt(1, item.getQuantity());
                        stockPS.setInt(2, item.getProductId());

                        int updated = stockPS.executeUpdate();

                        if (updated != 1) {
                            throw new SQLException(
                                "Product not found: " +
                                item.getProductId()
                            );
                        }

                    }
                }

                // Save all changes
                con.commit();

                purchase.setPurchaseId(purchaseId);
                purchase.setTotalAmount(total);

                return purchaseId;

            } catch (SQLException e) {

                // Undo all changes if anything fails
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }

        }
    }

    // 2. VIEW ALL PURCHASES
    public List<Purchase> getAllPurchases()
            throws SQLException {

        List<Purchase> purchases = new ArrayList<>();

        String sql =
                "SELECT * FROM purchases " +
                "ORDER BY purchase_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Purchase purchase = new Purchase();

                purchase.setPurchaseId(
                    rs.getInt("purchase_id")
                );

                purchase.setSupplierId(
                    rs.getInt("supplier_id")
                );

                purchase.setAdminId(
                    rs.getInt("admin_id")
                );

                purchase.setPurchaseDate(
                    rs.getTimestamp("purchase_date")
                      .toLocalDateTime()
                );

                purchase.setTotalAmount(
                    rs.getBigDecimal("total_amount")
                );

                purchases.add(purchase);
            }
        }

        return purchases;
    }

    // 3. VIEW PURCHASE ITEMS
    public List<PurchaseItem> getPurchaseItems(int purchaseId)
            throws SQLException {

        List<PurchaseItem> items = new ArrayList<>();

        String sql =
                "SELECT * FROM purchase_items " +
                "WHERE purchase_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, purchaseId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    PurchaseItem item = new PurchaseItem();

                    item.setPurchaseItemId(
                        rs.getInt("purchase_item_id")
                    );

                    item.setPurchaseId(
                        rs.getInt("purchase_id")
                    );

                    item.setProductId(
                        rs.getInt("product_id")
                    );

                    item.setQuantity(
                        rs.getInt("quantity")
                    );

                    item.setUnitPrice(
                        rs.getBigDecimal("unit_price")
                    );

                    items.add(item);
                }
            }
        }

        return items;
    }
}

