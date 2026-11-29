package com.warrantytracker;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Prints plain-text reports in the Eclipse Console (no GUI or colors). */
public class ReportService {
    private final ProductRepository products;
    private final ClaimRepository claims;
    private final ServiceRepository services;
    private final ReplacementRepository replacements;

    public ReportService(ProductRepository products, ClaimRepository claims,
                         ServiceRepository services, ReplacementRepository replacements) {
        this.products = products;
        this.claims = claims;
        this.services = services;
        this.replacements = replacements;
    }

    public void printProducts() throws SQLException {
        System.out.println("\nREGISTERED PRODUCTS");
        List<Product> all = products.findAll();
        if (all.isEmpty()) { System.out.println("No products registered."); return; }
        System.out.printf("%-4s %-23s %-17s %-12s %-12s%n",
                "ID", "PRODUCT", "INVOICE", "PURCHASE", "WARRANTY END");
        for (Product p : all) {
            System.out.printf("%-4d %-23s %-17s %-12s %-12s%n",
                    p.getId(), shorten(p.getName(), 22), p.getInvoiceNumber(),
                    p.getPurchaseDate(), p.getWarrantyEndDate());
        }
    }

    public void printClaims() throws SQLException {
        System.out.println("\nALL WARRANTY CLAIMS");
        List<WarrantyClaim> all = claims.findAll();
        if (all.isEmpty()) { System.out.println("No claims submitted."); return; }
        System.out.printf("%-4s %-23s %-12s %-15s %-30s%n",
                "ID", "PRODUCT", "CLAIM DATE", "STATUS", "ISSUE");
        for (WarrantyClaim c : all) {
            Product p = products.findById(c.getProductId());
            System.out.printf("%-4d %-23s %-12s %-15s %-30s%n",
                    c.getId(), shorten(p.getName(), 22), c.getClaimDate(),
                    c.getStatus().getLabel(), shorten(c.getIssue(), 28));
            if (c.getResolution() != null && !c.getResolution().isBlank()) {
                System.out.println("     Resolution/reason: " + c.getResolution());
            }
        }
    }

    public void printServiceActions() throws SQLException {
        System.out.println("\nSERVICE ACTIONS");
        List<ServiceAction> all = services.findAll();
        if (all.isEmpty()) { System.out.println("No service actions recorded."); return; }
        for (ServiceAction a : all) {
            System.out.printf("Service #%d | Claim #%d | %s | %s%n",
                    a.getId(), a.getClaimId(), a.getActionDate(), a.getDetails());
        }
    }

    public void printReplacements() throws SQLException {
        System.out.println("\nREPLACEMENT RECORDS");
        List<Replacement> all = replacements.findAll();
        if (all.isEmpty()) { System.out.println("No replacements recorded."); return; }
        for (Replacement r : all) {
            System.out.printf("Replacement #%d | Claim #%d | %s | %s | %s%n",
                    r.getId(), r.getClaimId(), r.getReplacementDate(),
                    r.getItemName(), r.getNotes());
        }
    }

    public void printExpiredWarranties() throws SQLException {
        System.out.println("\nEXPIRED WARRANTY REPORT (as of " + LocalDate.now() + ")");
        List<Product> expired = products.findAll().stream()
                .filter(p -> p.getWarrantyEndDate().isBefore(LocalDate.now()))
                .collect(Collectors.toList());
        if (expired.isEmpty()) { System.out.println("No expired warranties."); return; }
        for (Product p : expired) {
            System.out.println("Product #" + p.getId() + " | " + p.getName() +
                    " | Invoice " + p.getInvoiceNumber() +
                    " | Expired " + p.getWarrantyEndDate());
        }
        System.out.println("Total expired warranties: " + expired.size());
    }

    public void printPendingClaims() throws SQLException {
        System.out.println("\nPENDING CLAIM REPORT");
        List<WarrantyClaim> pending = claims.findAll().stream()
                .filter(c -> c.getStatus().isPending())
                .collect(Collectors.toList());
        if (pending.isEmpty()) { System.out.println("No pending claims."); return; }
        for (WarrantyClaim c : pending) {
            Product p = products.findById(c.getProductId());
            System.out.println("Claim #" + c.getId() + " | " + p.getName() +
                    " | " + c.getStatus().getLabel() + " | " + c.getClaimDate());
        }
        System.out.println("Total pending claims: " + pending.size());
    }

    public void printProductWiseService() throws SQLException {
        System.out.println("\nPRODUCT-WISE SERVICE REPORT");

        // HashMap connects every claim to the correct registered product.
        HashMap<Integer, Integer> claimToProduct = new HashMap<>();
        List<WarrantyClaim> claimList = claims.findAll();
        for (WarrantyClaim c : claimList) {
            claimToProduct.put(c.getId(), c.getProductId());
        }

        // Stream API counts claims, repairs and replacements per product.
        Map<Integer, Long> claimCounts = claimList.stream().collect(
                Collectors.groupingBy(WarrantyClaim::getProductId, Collectors.counting()));
        Map<Integer, Long> serviceCounts = services.findAll().stream()
                .map(s -> claimToProduct.get(s.getClaimId()))
                .filter(id -> id != null)
                .collect(Collectors.groupingBy(id -> id, Collectors.counting()));
        Map<Integer, Long> replacementCounts = replacements.findAll().stream()
                .map(r -> claimToProduct.get(r.getClaimId()))
                .filter(id -> id != null)
                .collect(Collectors.groupingBy(id -> id, Collectors.counting()));

        List<Product> all = products.findAll();
        if (all.isEmpty()) { System.out.println("No products registered."); return; }
        System.out.printf("%-24s %-10s %-10s %-12s%n",
                "PRODUCT", "CLAIMS", "SERVICES", "REPLACEMENTS");
        for (Product p : all) {
            int id = p.getId();
            System.out.printf("%-24s %-10d %-10d %-12d%n",
                    shorten(p.getName(), 23), claimCounts.getOrDefault(id, 0L),
                    serviceCounts.getOrDefault(id, 0L),
                    replacementCounts.getOrDefault(id, 0L));
        }
    }

    private String shorten(String s, int max) {
        return s.length() > max ? s.substring(0, max - 3) + "..." : s;
    }
}
