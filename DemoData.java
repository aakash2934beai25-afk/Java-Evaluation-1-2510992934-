package com.warrantytracker;

import java.sql.SQLException;
import java.time.LocalDate;

/** One-click example records for classroom demonstrations. */
public class DemoData {
    private final ProductRepository products;
    private final WarrantyService warranty;
    private final ClaimService claims;

    public DemoData(ProductRepository products, WarrantyService warranty, ClaimService claims) {
        this.products = products;
        this.warranty = warranty;
        this.claims = claims;
    }

    public void load() throws SQLException {
        if (!products.findAll().isEmpty()) {
            System.out.println("Sample data was not added: the product table is not empty.");
            return;
        }
        LocalDate today = LocalDate.now();
        Product laptop = warranty.register("HP Victus Laptop", "INV-1001",
                today.minusMonths(9), 24);
        Product mouse = warranty.register("Wireless Mouse", "INV-1002",
                today.minusMonths(20), 12);
        Product headphones = warranty.register("Bluetooth Headphones", "INV-1003",
                today.minusMonths(4), 12);

        WarrantyClaim c1 = claims.submit(laptop.getId(), today.minusDays(60),
                "Battery backup issue");
        claims.changeStatus(c1.getId(), ClaimStatus.UNDER_REVIEW, "");
        claims.changeStatus(c1.getId(), ClaimStatus.APPROVED, "");
        claims.addService(c1.getId(), today.minusDays(5), "Battery tested and repaired");
        claims.addReplacement(c1.getId(), today.minusDays(3),
                "Battery pack", "Replacement under warranty");

        WarrantyClaim c2 = claims.submit(mouse.getId(),
                mouse.getPurchaseDate().plusMonths(6), "Scroll wheel not working");
        claims.changeStatus(c2.getId(), ClaimStatus.UNDER_REVIEW, "");
        claims.changeStatus(c2.getId(), ClaimStatus.APPROVED, "");
        claims.addService(c2.getId(), mouse.getPurchaseDate().plusMonths(6).plusDays(2),
                "Mouse checked by service team");
        claims.changeStatus(c2.getId(), ClaimStatus.RESOLVED, "Issue repaired successfully");

        claims.submit(headphones.getId(), today.minusDays(7), "Left earphone not charging");
        System.out.println("Sample records added: 3 products, 3 claims, 2 service actions, " +
                "1 replacement.");
    }
}
