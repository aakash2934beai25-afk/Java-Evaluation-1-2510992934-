package com.warrantytracker;

import java.time.LocalDate;

/** Details of a purchased product and its warranty period. */
public class Product {
    private final int id;
    private final String name;
    private final String invoiceNumber;
    private final LocalDate purchaseDate;
    private final int warrantyMonths;

    public Product(int id, String name, String invoiceNumber,
                   LocalDate purchaseDate, int warrantyMonths) {
        this.id = id;
        this.name = name;
        this.invoiceNumber = invoiceNumber;
        this.purchaseDate = purchaseDate;
        this.warrantyMonths = warrantyMonths;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public int getWarrantyMonths() { return warrantyMonths; }

    // The purchase date is day one of the warranty.
    public LocalDate getWarrantyEndDate() {
        return purchaseDate.plusMonths(warrantyMonths).minusDays(1);
    }

    public boolean isCoveredOn(LocalDate date) {
        return !date.isBefore(purchaseDate) && !date.isAfter(getWarrantyEndDate());
    }
}
