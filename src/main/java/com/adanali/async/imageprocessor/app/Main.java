package com.adanali.async.imageprocessor.app;

import com.adanali.async.imageprocessor.controller.ImageController;

import java.io.IOException;
import java.util.Scanner;

public class Main {
    static void main() {
        try {
            ImageController controller = new ImageController(8080);
            controller.start();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\nReceived Shutdown Signal!");
                controller.stop();
            }));

            System.out.println("Server is running. Type 'stop' to exit.");
            try (Scanner scanner = new Scanner(System.in)) {
                while (scanner.hasNextLine()) {
                    String command = scanner.nextLine();
                    if ("stop".equalsIgnoreCase(command.trim())) {
                        System.out.println("Manual stop requested.");
                        System.exit(0);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
