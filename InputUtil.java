package com.warrantytracker;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Reads and checks simple input typed in the Eclipse Console. */
public class InputUtil {
    private final Scanner scanner = new Scanner(System.in);

    public String readText(String message) {
        System.out.print(message);
        if (!scanner.hasNextLine()) throw new IllegalStateException("Input ended.");
        return scanner.nextLine().trim();
    }

    /** Pauses after a menu operation; returns false if Console input was closed. */
    public boolean waitForEnter() {
        System.out.print("\nPress Enter to return to the main menu...");
        if (!scanner.hasNextLine()) {
            return false;
        }
        scanner.nextLine();
        return true;
    }

    public int readInt(String message) {
        while (true) {
            try {
                return Integer.parseInt(readText(message));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    public LocalDate readDate(String message) {
        while (true) {
            try {
                return LocalDate.parse(readText(message));
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use yyyy-mm-dd (example: 2026-11-24).");
            }
        }
    }
}
