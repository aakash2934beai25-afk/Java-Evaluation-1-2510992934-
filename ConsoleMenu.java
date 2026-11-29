package com.warrantytracker;

import java.sql.SQLException;
import java.time.LocalDate;

/** The ONLY class that handles the text menu and the user's choices. */
public class ConsoleMenu {
    private final InputUtil input = new InputUtil();
    private final WarrantyService warranty;
    private final ClaimService claimService;
    private final ReportService reports;
    private final DemoData demo;
    private final UserProfileService userProfile;

    public ConsoleMenu(WarrantyService warranty, ClaimService claimService,
                       ReportService reports, DemoData demo, UserProfileService userProfile) {
        this.warranty = warranty;
        this.claimService = claimService;
        this.reports = reports;
        this.demo = demo;
        this.userProfile = userProfile;
    }

    public void start() {
        while (true) {
            printMenu();
            int choice = input.readInt("Enter choice: ");
            if (choice == 0) {
                System.out.println("Goodbye. Your data has been saved.");
                return;
            }
            try {
                switch (choice) {
                    case 1 -> registerProduct();
                    case 2 -> reports.printProducts();
                    case 3 -> submitClaim();
                    case 4 -> reports.printClaims();
                    case 5 -> updateClaim();
                    case 6 -> addService();
                    case 7 -> reports.printServiceActions();
                    case 8 -> addReplacement();
                    case 9 -> reports.printReplacements();
                    case 10 -> reports.printExpiredWarranties();
                    case 11 -> reports.printPendingClaims();
                    case 12 -> reports.printProductWiseService();
                    case 13 -> demo.load();
                    case 14 -> saveUserDetails();
                    case 15 -> viewUserDetails();
                    default -> System.out.println("Invalid choice. Enter 0 to 15.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Validation error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
            // Keep the result on the screen until the user presses Enter.
            // Option 0 returns before reaching this line, so Exit is immediate.
            if (!input.waitForEnter()) {
                System.out.println("\nInput closed. Exiting.");
                return;
            }
        }
    }

    private void printMenu() {
        System.out.println("\nDIGITAL WARRANTY CLAIM TRACKER - JAVA P023");
        System.out.println("---------------------------------------");
        System.out.println(" 1. Register purchased product");
        System.out.println(" 2. View registered products");
        System.out.println(" 3. Submit warranty claim");
        System.out.println(" 4. View all claims");
        System.out.println(" 5. Change claim status");
        System.out.println(" 6. Add service action");
        System.out.println(" 7. View service actions");
        System.out.println(" 8. Add replacement record");
        System.out.println(" 9. View replacement records");
        System.out.println("10. Report: expired warranties");
        System.out.println("11. Report: pending claims");
        System.out.println("12. Report: product-wise service");
        System.out.println("13. Add sample data (once)");
        System.out.println("14. Save / update my details");
        System.out.println("15. View my saved details");
        System.out.println(" 0. Exit");
    }

    private void registerProduct() throws SQLException {
        System.out.println("\nREGISTER NEW PRODUCT");
        String name = input.readText("Product name: ");
        String invoice = input.readText("Invoice number: ");
        LocalDate purchase = input.readDate("Purchase date (yyyy-mm-dd): ");
        int months = input.readInt("Warranty months: ");
        Product product = warranty.register(name, invoice, purchase, months);
        System.out.println("Product registered. ID: " + product.getId());
        System.out.println("Warranty ends: " + product.getWarrantyEndDate());
    }

    private void submitClaim() throws SQLException {
        System.out.println("\nSUBMIT WARRANTY CLAIM");
        int productId = input.readInt("Product ID: ");
        LocalDate date = input.readDate("Claim date (yyyy-mm-dd): ");
        String issue = input.readText("Issue description: ");
        WarrantyClaim claim = claimService.submit(productId, date, issue);
        System.out.println("Claim submitted. Claim ID: " + claim.getId() +
                " | Status: " + claim.getStatus().getLabel());
    }

    private void updateClaim() throws SQLException {
        System.out.println("\nCHANGE CLAIM STATUS");
        int id = input.readInt("Claim ID: ");
        System.out.println("1. Under Review");
        System.out.println("2. Approved");
        System.out.println("3. Rejected");
        System.out.println("4. Resolved");
        int choice = input.readInt("New status: ");
        ClaimStatus status = switch (choice) {
            case 1 -> ClaimStatus.UNDER_REVIEW;
            case 2 -> ClaimStatus.APPROVED;
            case 3 -> ClaimStatus.REJECTED;
            case 4 -> ClaimStatus.RESOLVED;
            default -> throw new IllegalArgumentException("Unknown status option.");
        };
        String details = "";
        if (status == ClaimStatus.REJECTED || status == ClaimStatus.RESOLVED) {
            details = input.readText("Resolution/rejection reason: ");
        }
        WarrantyClaim claim = claimService.changeStatus(id, status, details);
        System.out.println("Claim #" + claim.getId() + " updated to " +
                claim.getStatus().getLabel());
    }

    private void addService() throws SQLException {
        System.out.println("\nADD SERVICE ACTION");
        int claimId = input.readInt("Claim ID: ");
        LocalDate date = input.readDate("Service date (yyyy-mm-dd): ");
        String details = input.readText("Service/repair details: ");
        ServiceAction result = claimService.addService(claimId, date, details);
        System.out.println("Service action recorded. ID: " + result.getId());
    }

    private void addReplacement() throws SQLException {
        System.out.println("\nADD REPLACEMENT RECORD");
        int claimId = input.readInt("Claim ID: ");
        LocalDate date = input.readDate("Replacement date (yyyy-mm-dd): ");
        String item = input.readText("Replacement item: ");
        String notes = input.readText("Notes: ");
        Replacement result = claimService.addReplacement(claimId, date, item, notes);
        System.out.println("Replacement recorded. ID: " + result.getId());
    }
    private void saveUserDetails() throws SQLException {
        UserProfile saved = userProfile.getProfile();
        System.out.println("\nSAVE USER DETAILS");
        if (saved == null) {
            System.out.println("Enter details for the person using this application.");
        } else {
            System.out.println("Profile already exists. Press Enter to keep an old value.");
        }
        String name = readProfileField("Full name", saved == null ? null : saved.getFullName());
        String email = readProfileField("Email", saved == null ? null : saved.getEmail());
        String phone = readProfileField("Phone", saved == null ? null : saved.getPhone());
        String city = readProfileField("City", saved == null ? null : saved.getCity());
        UserProfile profile = userProfile.saveOrUpdate(name, email, phone, city);
        System.out.println("User details saved locally. Profile ID: " + profile.getId());
    }

    private String readProfileField(String label, String previous) {
        String prompt = previous == null ? label + ": " : label + " [" + previous + "]: ";
        String entered = input.readText(prompt);
        return entered.isEmpty() && previous != null ? previous : entered;
    }

    private void viewUserDetails() throws SQLException {
        System.out.println("\nSAVED USER DETAILS");
        UserProfile profile = userProfile.getProfile();
        if (profile == null) {
            System.out.println("No user profile saved. Choose 14 to add one.");
            return;
        }
        System.out.println("Profile ID : " + profile.getId());
        System.out.println("Full name  : " + profile.getFullName());
        System.out.println("Email      : " + profile.getEmail());
        System.out.println("Phone      : " + profile.getPhone());
        System.out.println("City       : " + profile.getCity());
    }

}
