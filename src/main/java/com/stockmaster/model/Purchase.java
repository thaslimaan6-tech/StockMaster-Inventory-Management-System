package com.stockmaster.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Purchase {

    private int purchaseId;
    private int supplierId;
    private int adminId;
    private LocalDateTime purchaseDate;
    private BigDecimal totalAmount;

    public Purchase() {
    }

    public Purchase(int supplierId, int adminId,
                    BigDecimal totalAmount) {

        this.supplierId = supplierId;
        this.adminId = adminId;
        this.totalAmount = totalAmount;
    }

    public int getPurchaseId() {
        return purchaseId;
    }

    public void setPurchaseId(int purchaseId) {
        this.purchaseId = purchaseId;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDateTime purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
