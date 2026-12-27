package com.fileretrieval.server;

import java.io.FileReader;
import java.util.Scanner;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class AppInterface {
    private ServerProcessingEngine processingEngine; // Instance of ServerProcessingEngine to handle server operations
    private String serverIp; // Server IP address
    private int serverPort; // Server port number
    private int numWorkerThreads; // Number of worker threads for processing client requests

    // Constructor loads configuration and initializes the ServerProcessingEngine
    public AppInterface() {
        loadConfig(); // Load configuration from a file
        processingEngine = new ServerProcessingEngine(serverIp, serverPort, numWorkerThreads); // Initialize server engine
    }

    // Method to load the server configuration from the config.json file
    private void loadConfig() {
        try {
            JSONParser parser = new JSONParser(); // JSON parser to read the configuration file
            JSONObject config = (JSONObject) parser.parse(new FileReader("src/main/resources/config.json")); // Read and parse the config file
            serverIp = (String) config.get("server_ip"); // Get the server IP from the config file
            serverPort = ((Long) config.get("server_port")).intValue(); // Get the server port number from the config file
            numWorkerThreads = ((Long) config.get("num_worker_threads")).intValue(); // Get the number of worker threads
        } catch (Exception e) {
            System.out.println("Error loading configuration: " + e.getMessage()); // Handle configuration loading errors
        }
    }

    // Start the server and begin listening for commands
    public void start() {
        System.out.println("Starting server on " + serverIp + ":" + serverPort); // Print server startup info
        processingEngine.start(); // Start the server processing engine, which likely manages incoming client requests
        listenForQuitCommand(); // Listen for quit command to shut down the server
    }

    // Method to listen for quit command from the console and shut down the server
    private void listenForQuitCommand() {
        Scanner scanner = new Scanner(System.in); // Scanner to read user input from the console

        while (true) {
            String command = scanner.nextLine(); // Read the user's command from the console
            if (command.equalsIgnoreCase("quit")) {
                System.out.println("Shutting down the server..."); // Print shutdown message
                shutdown(); // Initiate server shutdown
                break; // Exit the loop and terminate the server
            } else {
                System.out.println("Unknown command. Valid command: quit."); // Handle invalid commands
            }
        }
        scanner.close(); // Close the scanner when done
    }

    // Method to shut down the server
    private void shutdown() {
        // Perform necessary server cleanup and shutdown procedures
        System.exit(0); // Exit the program
        processingEngine.stop(); // Assuming stop() method is implemented to stop the server processing engine
        System.out.println("Server shutdown complete."); // Print shutdown completion message
    }

    // Main method to start the server application
    public static void main(String[] args) {
        AppInterface appInterface = new AppInterface(); // Create an instance of AppInterface
        appInterface.start(); // Start the server application
    }
}
