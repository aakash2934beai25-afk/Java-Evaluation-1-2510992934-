package com.warrantytracker;

/**
 * JAVA-P023: Digital Warranty Claim Tracker.
 * Run THIS file in Eclipse: Right-click Main.java > Run As > Java Application.
 * All output appears in the Console; no Launcher, Swing, GUI or colors.
 */
public class Main {
    public static void main(String[] args) {
        try {
            DatabaseManager.open();

            // Each responsibility lives in its own Java class/file.
            ProductRepository products = new ProductRepository();
            ClaimRepository claims = new ClaimRepository();
            ServiceRepository services = new ServiceRepository();
            ReplacementRepository replacements = new ReplacementRepository();

            WarrantyService warranty = new WarrantyService(products);
            ClaimService claimService = new ClaimService(
                    claims, services, replacements, warranty);
            ReportService reports = new ReportService(
                    products, claims, services, replacements);
            DemoData demo = new DemoData(products, warranty, claimService);
            UserProfileService userProfile = new UserProfileService(new UserProfileRepository());

            new ConsoleMenu(warranty, claimService, reports, demo, userProfile).start();
        } catch (Exception e) {
            System.out.println("Could not start application: " + e.getMessage());
        } finally {
            DatabaseManager.close();
        }
    }
}
