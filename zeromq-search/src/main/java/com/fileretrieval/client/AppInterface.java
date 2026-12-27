package com.fileretrieval.client;

import java.util.Scanner;

public class AppInterface {
    private ClientProcessingEngine processingEngine; // Instance of ClientProcessingEngine to handle file operations

    // Constructor initializes the ClientProcessingEngine
    public AppInterface() {
        processingEngine = new ClientProcessingEngine();
    }

    // Start method initiates the client interface, prompting the user for commands
    public void start() {
        Scanner scanner = new Scanner(System.in); // Scanner to read user input from the console
        System.out.println("File Retrieval Engine Client Started. Type 'quit' to exit.");

        while (true) {
            // Prompt user for command input
            System.out.print("Enter command: ");
            String command = scanner.nextLine(); // Read the command entered by the user

            // Check if the user wants to exit the program
            if (command.equalsIgnoreCase("quit")) {
                processingEngine.disconnect(); // Call disconnect on processing engine to cleanly disconnect
                break; // Exit the loop and terminate the client
            }
            // Command for connecting to the server
            else if (command.startsWith("connect")) {
                String[] parts = command.split(" "); // Split command to extract server IP and port
                if (parts.length == 3) {
                    String ip = parts[1]; // Extract IP address
                    int port = Integer.parseInt(parts[2]); // Extract port number and convert to integer
                    processingEngine.connect(ip, port); // Call connect method to establish connection
                } else {
                    System.out.println("Usage: connect <server IP> <port>"); // Show usage instructions if command is incorrect
                }
            }
            // Command for indexing files in the specified folder
            else if (command.startsWith("index")) {
                String folderPath = command.substring(6); // Extract folder path after 'index' keyword
                processingEngine.index(folderPath); // Call the index method to index files in the given folder
            }
            // Command for searching files based on the query
            else if (command.startsWith("search")) {
                String query = command.substring(7); // Extract the search query from the command
                processingEngine.search(query); // Call the search method to perform a search on the server
            }
            // Handle invalid commands
            else {
                System.out.println("Unknown command. Valid commands are: connect, index, search, quit.");
            }
        }

        scanner.close(); // Close the scanner to release resources
        System.out.println("Client terminated."); // Inform user that the client has been terminated
    }

    // Main method to start the application
    public static void main(String[] args) {
        new AppInterface().start(); // Create an instance of AppInterface and call start() to run the client
    }
}
