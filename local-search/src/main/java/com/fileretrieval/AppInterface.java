package com.fileretrieval;

import java.util.Scanner;

public class AppInterface {

    // Initialize the ProcessingEngine to handle indexing and searching
    private final ProcessingEngine processingEngine;

    // Constructor to create a new instance of ProcessingEngine
    public AppInterface() {
        processingEngine = new ProcessingEngine();
    }

    // Method to start the command-line interface (CLI)
    public void start() {
        Scanner scanner = new Scanner(System.in);  // Create a scanner to read user input
        String query;  // Variable to store the user's command

        // Infinite loop to keep the application running until 'quit' is entered
        while (true) {
            System.out.print("Enter the command: ");  // Prompt for user input
            query = scanner.nextLine().trim();  // Read and trim the input to remove extra spaces

            // Check if the user entered the 'quit' command to exit the application
            if (query.equalsIgnoreCase("quit")) {
                System.out.println("Closing the application.");  // Message indicating app is closing
                break;  // Exit the loop and close the application
            }
            // Check if the command is 'index' followed by a dataset path
            else if (query.startsWith("index")) {
                String datasetPath = query.substring(6).trim();  // Extract the dataset path from the command
                processingEngine.indexDataset(datasetPath);  // Call the indexDataset method with the dataset path
            }
            // Check if the command is 'search' followed by the query parameters
            else if (query.startsWith("search")) {
                String parameter = query.substring(7).trim();  // Extract the search query from the command
                processingEngine.searching(parameter);  // Call the search method with the query parameter
            }
            // If the command is unknown, display a help message with valid commands
            else {
                System.out.println("Unknown command. Use the given formats:- 'index <path>', 'search <query>', or 'quit'.");
            }
        }

        scanner.close();  // Close the scanner to prevent resource leakage
    }

    // Main method to start the application
    public static void main(String[] args) {
        AppInterface appInterface = new AppInterface();  // Create an instance of AppInterface
        appInterface.start();  // Start the command-line interface
    }
}
