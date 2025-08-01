package com.linkedin;

import java.io.*;
import java.util.*;

/**
 * SwiftBot Controller Program
 * Converts decimal numbers to binary, hexadecimal, and octal
 * Controls SwiftBot movement based on the conversions
 */
public class SwiftBotController {
    private static final Scanner scanner = new Scanner(System.in);
    private static final List<String> processedInputs = new ArrayList<>();
    private static final String OUTPUT_FILENAME = "swiftbot_log.txt";
    
    // Valid colors (case-insensitive)
    private static final Set<String> VALID_COLORS = Set.of("RED", "GREEN", "BLUE", "WHITE");
    
    // SwiftBot constraints
    private static final int MAX_SPEED = 100;
    private static final int MIN_DECIMAL = 1;
    private static final int MAX_DECIMAL = 100;
    
    public static void main(String[] args) {
        System.out.println("=== SwiftBot Movement Controller ===");
        System.out.println("Press 'A' button to start the program...");
        
        waitForButtonPress('A');
        
        boolean continueProgram = true;
        while (continueProgram) {
            try {
                // Get QR code input
                String qrInput = getQRCodeInput();
                
                // Parse and validate input
                QRData qrData = parseQRInput(qrInput);
                if (qrData == null) {
                    continue; // Invalid input, try again
                }
                
                // Convert decimal to other bases
                NumberConversions conversions = convertNumber(qrData.decimal);
                
                // Display input and conversions
                displayConversions(qrData, conversions);
                
                // Execute SwiftBot movement
                executeSwiftBotMovement(qrData, conversions);
                
                // Log the data
                logData(qrData, conversions);
                
                // Ask for next QR code
                System.out.println("\nScan another QR code? Press 'Y' to continue or 'X' to quit:");
                char button = waitForButtonPress('Y', 'X');
                continueProgram = (button == 'Y');
                
            } catch (Exception e) {
                System.err.println("An error occurred: " + e.getMessage());
                System.out.println("Please try again.");
            }
        }
        
        // Program termination
        System.out.println("\nProgram terminated.");
        System.out.println("Log file saved as: " + OUTPUT_FILENAME);
        System.out.println("Location: " + new File(OUTPUT_FILENAME).getAbsolutePath());
    }
    
    /**
     * Custom decimal to binary conversion (without built-in methods)
     */
    private static String decimalToBinary(int decimal) {
        if (decimal == 0) return "0";
        
        StringBuilder binary = new StringBuilder();
        while (decimal > 0) {
            binary.insert(0, decimal % 2);
            decimal /= 2;
        }
        return binary.toString();
    }
    
    /**
     * Custom decimal to hexadecimal conversion (without built-in methods)
     */
    private static String decimalToHexadecimal(int decimal) {
        if (decimal == 0) return "0";
        
        StringBuilder hex = new StringBuilder();
        char[] hexChars = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
        
        while (decimal > 0) {
            hex.insert(0, hexChars[decimal % 16]);
            decimal /= 16;
        }
        return hex.toString();
    }
    
    /**
     * Custom decimal to octal conversion (without built-in methods)
     */
    private static String decimalToOctal(int decimal) {
        if (decimal == 0) return "0";
        
        StringBuilder octal = new StringBuilder();
        while (decimal > 0) {
            octal.insert(0, decimal % 8);
            decimal /= 8;
        }
        return octal.toString();
    }
    
    private static NumberConversions convertNumber(int decimal) {
        return new NumberConversions(
            decimalToBinary(decimal),
            decimalToHexadecimal(decimal),
            decimalToOctal(decimal)
        );
    }
    
    private static String getQRCodeInput() {
        System.out.println("\nPlease scan QR code (format: Value1-Value2):");
        System.out.print("Enter QR code data: ");
        return scanner.nextLine().trim();
    }
    
    private static QRData parseQRInput(String input) {
        if (input == null || input.isEmpty()) {
            System.err.println("Error: Empty input. Please try again.");
            return null;
        }
        
        String[] parts = input.split("-");
        if (parts.length != 2) {
            System.err.println("Error: Invalid format. Expected format: Value1-Value2");
            return null;
        }
        
        // Parse decimal value
        int decimal;
        try {
            decimal = Integer.parseInt(parts[0].trim());
            if (decimal < MIN_DECIMAL || decimal > MAX_DECIMAL) {
                System.err.println("Error: Decimal value must be between " + MIN_DECIMAL + " and " + MAX_DECIMAL);
                return null;
            }
        } catch (NumberFormatException e) {
            System.err.println("Error: Invalid decimal number: " + parts[0]);
            return null;
        }
        
        // Parse color
        String color = parts[1].trim().toUpperCase();
        if (!VALID_COLORS.contains(color)) {
            System.err.println("Error: Invalid color. Valid colors are: Red, Green, Blue, White");
            return null;
        }
        
        return new QRData(decimal, color);
    }
    
    private static void displayConversions(QRData qrData, NumberConversions conversions) {
        System.out.println("\n=== Input Analysis ===");
        System.out.println("Scanned QR Code: " + qrData.decimal + "-" + qrData.color);
        System.out.println("Decimal: " + qrData.decimal);
        System.out.println("Binary: " + conversions.binary);
        System.out.println("Hexadecimal: " + conversions.hexadecimal);
        System.out.println("Octal: " + conversions.octal);
    }
    
    private static void executeSwiftBotMovement(QRData qrData, NumberConversions conversions) {
        System.out.println("\n=== SwiftBot Movement Execution ===");
        
        // Calculate speed from octal (treat octal digits as decimal number)
        int octalValue = Integer.parseInt(conversions.octal);
        int speed = calculateSpeed(octalValue);
        System.out.println("Movement speed: " + speed);
        
        // Determine underlight blink pattern
        boolean hasLetters = conversions.hexadecimal.matches(".*[A-F].*");
        int blinkCount = hasLetters ? 2 : 1;
        
        // Initial underlight blink
        blinkUnderlights(qrData.color, blinkCount, "before movement");
        
        // Execute movement based on binary
        executeMovementSequence(conversions.binary, speed);
        
        // Final underlight blink
        blinkUnderlights(qrData.color, blinkCount, "after movement");
        
        System.out.println("Movement sequence completed!");
    }
    
    private static int calculateSpeed(int octalValue) {
        if (octalValue < 30) {
            return Math.min(octalValue + 25, MAX_SPEED);
        }
        return Math.min(octalValue, MAX_SPEED);
    }
    
    private static void executeMovementSequence(String binary, int speed) {
        System.out.println("\nExecuting movement sequence (reading binary right to left):");
        
        // Read binary from right to left
        for (int i = binary.length() - 1; i >= 0; i--) {
            char bit = binary.charAt(i);
            int position = binary.length() - i;
            
            if (bit == '1') {
                System.out.println("Bit " + position + " (1): Moving forward for 2 seconds at speed " + speed);
                simulateForwardMovement(speed);
            } else {
                System.out.println("Bit " + position + " (0): Turning 90° clockwise");
                simulateClockwiseTurn();
            }
        }
    }
    
    private static void blinkUnderlights(String color, int count, String timing) {
        System.out.println("Blinking underlights " + color.toLowerCase() + " " + count + " time(s) " + timing);
        for (int i = 0; i < count; i++) {
            System.out.println("  Underlight " + color.toLowerCase() + " ON");
            sleep(500); // Simulate blink timing
            System.out.println("  Underlight " + color.toLowerCase() + " OFF");
            if (i < count - 1) sleep(200);
        }
    }
    
    private static void simulateForwardMovement(int speed) {
        System.out.println("  SwiftBot moving forward...");
        sleep(2000); // 2 seconds movement
        System.out.println("  SwiftBot stopped.");
    }
    
    private static void simulateClockwiseTurn() {
        System.out.println("  SwiftBot turning 90° clockwise...");
        sleep(1000); // Simulate turn time
        System.out.println("  SwiftBot completed turn.");
    }
    
    private static void sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    private static void logData(QRData qrData, NumberConversions conversions) {
        String logEntry = String.format(
            "Input: %d-%s | Binary: %s | Hex: %s | Octal: %s | Timestamp: %s%n",
            qrData.decimal, qrData.color, conversions.binary, 
            conversions.hexadecimal, conversions.octal, new Date()
        );
        
        processedInputs.add(logEntry);
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(OUTPUT_FILENAME, true))) {
            writer.print(logEntry);
            System.out.println("Data logged to " + OUTPUT_FILENAME);
        } catch (IOException e) {
            System.err.println("Error writing to log file: " + e.getMessage());
        }
    }
    
    private static void waitForButtonPress(char expectedButton) {
        System.out.print("Press '" + expectedButton + "' and then Enter: ");
        while (true) {
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.length() == 1 && input.charAt(0) == expectedButton) {
                break;
            }
            System.out.print("Invalid input. Press '" + expectedButton + "' and then Enter: ");
        }
    }
    
    private static char waitForButtonPress(char... validButtons) {
        String validStr = Arrays.toString(validButtons).replaceAll("[\\[\\], ]", "");
        System.out.print("Press " + validStr + " and then Enter: ");
        
        while (true) {
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.length() == 1) {
                char pressed = input.charAt(0);
                for (char valid : validButtons) {
                    if (pressed == valid) {
                        return pressed;
                    }
                }
            }
            System.out.print("Invalid input. Press " + validStr + " and then Enter: ");
        }
    }
    
    // Data classes
    static class QRData {
        final int decimal;
        final String color;
        
        QRData(int decimal, String color) {
            this.decimal = decimal;
            this.color = color;
        }
    }
    
    static class NumberConversions {
        final String binary;
        final String hexadecimal;
        final String octal;
        
        NumberConversions(String binary, String hexadecimal, String octal) {
            this.binary = binary;
            this.hexadecimal = hexadecimal;
            this.octal = octal;
        }
    }
}