package com.adanali.async.imageprocessor.app;

import com.adanali.async.imageprocessor.controller.ImageController;

import java.io.IOException;

public class Main {
    static void main() {
        try {
            // Initialize Controller on port 8080
            ImageController controller = new ImageController(8080);
            controller.start();

            // Keep alive logic (for simplicity, just running forever)
            System.out.println("Press Ctrl+C to stop.");

        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
