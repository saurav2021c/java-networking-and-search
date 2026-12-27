package com.fileretrieval.client;

import com.fileretrieval.server.Dispatcher;
import com.fileretrieval.server.WorkerThread;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

// The AppInterface class manages the server's lifecycle and client interactions.
public class AppInterface {
    private final int port; // Port number on which the server listens for connections
    private final int numThreads; // Number of worker threads to handle client requests
    private final Dispatcher dispatcher; // Dispatcher for managing connected clients
    private ServerSocket serverSocket; // Socket to listen for client connections

    // Constructor to initialize AppInterface with port and number of threads
    public AppInterface(int port, int numThreads) {
        this.port = port;
        this.numThreads = numThreads;
        this.dispatcher = new Dispatcher(); // Initialize the dispatcher
    }

    // Main method to start the server application
    public static void main(String[] args) {
        int port = 3000; // Default port
        int numThreads = 4; // Default number of threads

        // If a configuration file path is provided as an argument, read settings from it
        if (args.length > 0) {
            String configPath = args[0];
            port = readPortFromConfig(configPath); // Read server port from config
            numThreads = readThreadFromConfig(configPath); // Read number of worker threads from config
        }

        // Create an instance of AppInterface and start the server
        AppInterface server = new AppInterface(port, numThreads);
        server.start();
    }

    // Method to read the server port from the configuration file
    private static int readPortFromConfig(String configPath) {
        try (FileReader reader = new FileReader(configPath)) {
            // Parse the JSON configuration file
            JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
            return jsonObject.get("server_port").getAsInt(); // Return the server port
        } catch (IOException e) {
            System.err.println("Error reading configuration file: " + e.getMessage());
            return 3000; // Return default port if there's an error
        }
    }

    // Method to read the number of worker threads from the configuration file
    private static int readThreadFromConfig(String configPath) {
        try (FileReader reader = new FileReader(configPath)) {
            // Parse the JSON configuration file
            JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
            return jsonObject.get("num_worker_threads").getAsInt(); // Return the number of worker threads
        } catch (IOException e) {
            System.err.println("Error reading configuration file: " + e.getMessage());
            return 4; // Return default number of threads if there's an error
        }
    }

    // Method to start the server
    private void start() {
        try {
            serverSocket = new ServerSocket(port); // Create a ServerSocket to listen on the specified port
            System.out.println("Server started on port " + port);

            // Start a new thread to listen for commands from the console
            new Thread(this::listenForCommands).start();

            // Main loop to accept client connections
            while (true) {
                Socket clientSocket = serverSocket.accept(); // Accept a new client connection
                WorkerThread worker = new WorkerThread(clientSocket, dispatcher, "localhost", port, numThreads); // Create a worker thread for the client

                new Thread(worker).start(); // Start the worker thread to handle client requests
            }
        } catch (IOException e) {
            // Handle any exceptions during server operation
            if (!serverSocket.isClosed()) {
                System.err.println("Server exception: " + e.getMessage());
            }
        }
    }

    // Method to listen for commands from the console
    private void listenForCommands() {
        Scanner scanner = new Scanner(System.in); // Create a scanner to read console input
        while (true) {
            String command = scanner.nextLine().trim().toLowerCase(); // Read and process user input
            switch (command) {
                case "quit":
                    System.exit(0); // Exit the application if "quit" command is received
                    break;
                case "list":
                    listConnectedClients(); // List connected clients if "list" command is received
                    break;
                default:
                    // Handle unknown commands
                    System.out.println("Unknown command. Please enter 'quit' to exit or 'list' to list clients.");
                    break;
            }
        }
    }

    // Method to list all connected clients
    private void listConnectedClients() {
        PrintWriter consoleOut = new PrintWriter(System.out, true); // Print output to console
        dispatcher.listClients(consoleOut); // Delegate the listing of clients to the dispatcher
    }


}
