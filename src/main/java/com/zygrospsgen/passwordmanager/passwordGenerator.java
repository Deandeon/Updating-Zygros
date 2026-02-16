package com.zygrospsgen.passwordmanager;

import com.zygrospsgen.passwordmanager.DBConnection;

import java.util.Random;
import java.util.Scanner;
import java.util.List;



public class passwordGenerator {
    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        DBConnection.connect();
        DBSetup.createTables();
        Menu();
    }

    // Password generation logic (unchanged)
    public static String generatePassword(
            int minPassLength, //Minimum password Length
            int minUppercase,  // No. of uppercase
            int minNumOfDigits, //No. of digits
            int minNumOfSpecials, // No of special chars ( for some reason it loops when you input a number inside it)
            String allowedSpecials) {

        Random random = new Random();
        String password;

        do {
            char[] randomPass = new char[minPassLength];

            // Uppercase letters
            for (int i = 0; i < minUppercase; i++) {
                randomPass[i] = randomGenUppercaseChar();
            }

            // Digits
            for (int i = minUppercase; i < minUppercase + minNumOfDigits; i++) {
                randomPass[i] = randomNumGen();
            }

            // Special characters
            int specialLength = allowedSpecials.length();
            for (int i = minUppercase + minNumOfDigits;
                 i < minUppercase + minNumOfDigits + minNumOfSpecials;
                 i++) {
                int randIndex = random.nextInt(specialLength);
                randomPass[i] = allowedSpecials.charAt(randIndex);
            }

            // Remaining lowercase letters
            for (int i = minUppercase + minNumOfDigits + minNumOfSpecials;
                 i < minPassLength; i++) {
                randomPass[i] = randomGenLetterChar('a', 'z');
            }

            // Shuffle
            for (int i = minPassLength - 1; i > 0; i--) {
                int index = random.nextInt(i + 1);
                char temp = randomPass[index];
                randomPass[index] = randomPass[i];
                randomPass[i] = temp;
            }

            password = new String(randomPass);

        } while (!checkPassword(password, minPassLength, minUppercase, minNumOfDigits, minNumOfSpecials, allowedSpecials));

        return password;
    }


    public static Boolean checkPassword(String password,
                                        int minPassLength,
                                        int minUppercase,
                                        int minNumOfDigits,
                                        int minNumOfSpecials,
                                        String allowedSpecials) {

        if (password.length() < minPassLength) {
            return false;
        }

        int uppercaseCount = 0;
        int digitCount = 0;
        int specialCount = 0;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                uppercaseCount++;
            } else if (Character.isDigit(c)) {
                digitCount++;
            } else if (allowedSpecials.indexOf(c) != -1) {
                specialCount++;
            }
        }

        boolean hasEnoughUppercase = uppercaseCount >= minUppercase;
        boolean hasEnoughDigits = digitCount >= minNumOfDigits;
        boolean hasEnoughSpecials = specialCount >= minNumOfSpecials;

        return hasEnoughUppercase && hasEnoughDigits && hasEnoughSpecials;
    }

    public static char randomGenLetterChar(int i, int j) {
        return (char) (i + Math.random() * (j - i + 1));
    }

    public static char randomGenUppercaseChar() {
        return randomGenLetterChar('A', 'Z');
    }

    public static char randomNumGen() {
        return (char) ('0' + (int) (Math.random() * 10));
    }

    public static String Menu() {
        while (true) {
            System.out.println("\nPlease Indicate what you would like to do:");
            System.out.println("1. Generate Custom Password");
            System.out.println("2. View Saved Passwords");
            System.out.println("3. Search Passwords");
            System.out.println("4. Close Program");

            int menChoice = getNumericInput("Enter your choice 1, 2 or 3");


            if (menChoice == 1) {
                input.nextLine(); // consume leftover newline
                PasswordGeneration();
            }

            else if (menChoice == 2) {
                input.nextLine();
                List<PasswordEntry> passwords = PasswordDAO.getAllPasswords(1); // assume user_id = 1 for songle user
                if (passwords.isEmpty()) {
                    System.out.println("No saved passwords.");
                } else {
                    for (PasswordEntry entry : passwords) {
                        System.out.println(entry);
                    }
                }
            } else if (menChoice == 3) {
                input.nextLine();
                System.out.println("Enter search term (site name or username): ");
                String query = input.nextLine();
                List<PasswordEntry> found = PasswordDAO.searchPasswords(1, query);
                if (found.isEmpty()) {
                    System.out.println("No matching passwords found.");
                } else {
                    for (PasswordEntry entry : found) {
                        System.out.println(entry);
                    }
                }
            } else if (menChoice == 4) {
                System.out.println("Closing program. Goodbye!");
                break;
            } else {
                System.out.println("Invalid choice. Try again.");
            }
        }
        return null;
    }

    private static void PasswordGeneration() {
        String validSpecials = "!@#$%^&*+=";
        String allowedSpecials;

        while (true) {
            System.out.println("Enter allowed special characters (only from " + validSpecials + "): ");
            allowedSpecials = input.nextLine();
            boolean allValid = true;
            for (char c : allowedSpecials.toCharArray()) {
                if (validSpecials.indexOf(c) == -1) {
                    allValid = false;
                    break;
                }
            }
            if (allValid && !allowedSpecials.isEmpty()) {
                break;
            }
            System.out.println("Error: Allowed specials must come from the list. Try again.");
        }


        int minPasslength;
        while (true) {
            System.out.println("Enter minimum password length: ");
            if (input.hasNextInt()) {
                minPasslength = input.nextInt();
                break;
            } else {
                System.out.println("Error: Please enter numbers only!");
                input.next(); // discard invalid input
            }
        }


        int minUppercase;
        while (true) {
            minUppercase =getNumericInput("Enter minimum number of Uppercase Characters: ");

            if (minUppercase <= minPasslength) break;
            System.out.println("Error: Uppercase count cannot exceed password length!");
        }

        int minNumOfDigits;
        while (true) {
            minNumOfDigits = getNumericInput("Enter minimum number of digit characters: ");

            if (minUppercase + minNumOfDigits <= minPasslength) break;
            System.out.println("Error: Uppercase + Digits cannot exceed password length!");
        }

        int minNumOfSpecials;
        while (true) {

            minNumOfSpecials = getNumericInput("Enter minimum number of special characters:");

            if (minUppercase + minNumOfDigits + minNumOfSpecials <= minPasslength) break;
            System.out.println("Error: Uppercase + Digits + Specials cannot exceed password length!");
        }
        input.nextLine(); // consume leftover newline

        String randomPassword = generatePassword(
                minPasslength,
                minUppercase,
                minNumOfDigits,
                minNumOfSpecials,
                allowedSpecials
        );

        System.out.println("Here is your randomly generated password:");
        System.out.println(randomPassword);

        System.out.println("Would you like to save this password? (1 = Yes, 2 = No)");
        int shouldSave = input.nextInt();
        input.nextLine(); // consume newline

        if (shouldSave == 1) {
            System.out.println("Enter Site Name: ");
            String siteName = input.nextLine();

            System.out.println("Enter Site Username: ");
            String siteUsername = input.nextLine();

            int userId = 1; // placeholder until authentication added
            PasswordDAO.addPassword(userId, siteName, siteUsername, randomPassword);
        } else {
            System.out.println("Password not saved.");
        }
    }



    private static int getNumericInput(String prompt) {
        while (true) {
            System.out.println(prompt);
            String entry = input.next();

            if (entry.matches("\\d+")) {
                return Integer.parseInt(entry);
            } else {
                System.out.println("Error: Please enter numbers only!");
            }
        }
    }

}
