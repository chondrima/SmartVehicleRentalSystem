package com.vrs.test;

import com.vrs.controller.UserController;

public class TestUserRegistration {
    public static void main(String[] args) {
        System.out.println("Testing user registration...\n");
        
        UserController userController = new UserController();
        
        String username = "johndoe";
        String password = "password123";
        String firstName = "John";
        String lastName = "Doe";
        String email = "john.doe@example.com";
        String phone = "1234567890";
        String license = "DL123456";
        String securityQuestion = "What is your favorite color?";
        String securityAnswer = "Blue";
        
        System.out.println("Attempting to register user with:");
        System.out.println("  Username: " + username);
        System.out.println("  Email: " + email);
        System.out.println("  Security Question: " + securityQuestion);
        System.out.println("  Security Answer: " + securityAnswer);
        System.out.println();
        
        try {
            boolean success = userController.registerUser(
                username, password, firstName, lastName, email, phone, license,
                securityQuestion, securityAnswer
            );
            
            if (success) {
                System.out.println("✓ Registration successful!");
            } else {
                System.out.println("✗ Registration failed (returned false)");
            }
        } catch (Exception e) {
            System.out.println("✗ Registration failed with exception:");
            System.out.println("  " + e.getClass().getSimpleName() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
