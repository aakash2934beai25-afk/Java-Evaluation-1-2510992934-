package com.warrantytracker;

import java.sql.SQLException;
import java.time.LocalDate;

/** Product registration and invoice/warranty validation rules. */
public class WarrantyService {
    private final ProductRepository products;

    public WarrantyService(ProductRepository products) {
        this.products = products;
    }

    public Product register(String name, String invoice, LocalDate purchaseDate, int months)
            throws SQLException {
        name = name.trim();
        invoice = invoice.trim().toUpperCase();
        if (name.isEmpty() || invoice.isEmpty()) {
            throw new IllegalArgumentException("Product name and invoice cannot be empty.");
        }
        if (purchaseDate == null || purchaseDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Purchase date cannot be in the future.");
        }
        if (months < 1 || months > 120) {
            throw new IllegalArgumentException("Warranty period must be 1 to 120 months.");
        }
        if (products.findByInvoice(invoice) != null) {
            throw new IllegalArgumentException("This invoice number is already registered.");
        }
        return products.save(name, invoice, purchaseDate, months);
    }

    public Product validateClaim(int productId, LocalDate claimDate) throws SQLException {
        Product product = products.findById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product ID not found.");
        }
        if (claimDate == null || claimDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Claim date cannot be in the future.");
        }
        if (claimDate.isBefore(product.getPurchaseDate())) {
            throw new IllegalArgumentException("Claim cannot predate the purchase date.");
        }
        if (!product.isCoveredOn(claimDate)) {
            throw new IllegalArgumentException("Warranty expired before claim date: " +
                    product.getWarrantyEndDate());
        }
        return product;
    }
}
