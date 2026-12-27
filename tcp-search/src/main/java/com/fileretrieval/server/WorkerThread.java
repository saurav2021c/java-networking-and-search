package com.fileretrieval.server;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import com.fileretrieval.client.ProcessingEngine;

// The WorkerThread class handles communication with a connected client.
// It processes commands sent by the client, such as indexing datasets and searching for terms.
public class WorkerThread implements Runnable {
    private final Socket clientSocket; // The socket for communication with the client
    private final Dispatcher dispatcher; // Dispatcher to manage connected clients
    private PrintWriter out; // Output stream to send messages to the client
    private BufferedReader in; // Input stream to read messages from the client
    private final ProcessingEngine processingEngine; // Processing engine for indexing and searching
    private final String serverAddress; // The address of the server

    // Constructor to initialize the WorkerThread with necessary components.
    public WorkerThread(Socket socket, Dispatcher dispatcher, String serverAddress, int serverPort, int numThreads) {
        this.clientSocket = socket; // Assign the provided client socket
        this.dispatcher = dispatcher; // Assign the dispatcher
        this.serverAddress = serverAddress; // Assign the server address
        // Initialize the ProcessingEngine with server address and port
        this.processingEngine = new ProcessingEngine(numThreads);
    }

    // The run method is executed when the thread is started.
    @Override
    public void run() {
        try {
            // Initialize input and output streams for client communication.
            out = new PrintWriter(clientSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            // Register this client with the dispatcher.
            dispatcher.addClient(this);

            String inputLine;
            // Continuously read commands from the client until the connection is closed.
            while ((inputLine = in.readLine()) != null) {
                processCommand(inputLine.trim()); // Process the received command.
            }
        } catch (IOException e) {
            // Handle exceptions (if any).
        } finally {
            // Ensure the connection is closed properly when done.
            closeConnection();
        }
    }

    // Method to retrieve the client's connection information.
    public String getClientInfo() {
        return clientSocket.getInetAddress().getHostAddress() + ":" + clientSocket.getPort();
    }

    // Method to close the connection with the client.
    public void closeConnection() {
        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close(); // Close the socket connection.
            }
        } catch (IOException e) {
            // Log an error if the connection fails to close.
            System.err.println("Failed to close connection: " + e.getMessage() + " for Server " + serverAddress);
        } finally {
            // Remove this client from the dispatcher.
            processingEngine.close();
            dispatcher.removeClient(this);
        }
    }

    // Method to process commands received from the client.
    private void processCommand(String inputLine) {
        String[] commandParts = inputLine.split(" ", 2); // Split the input into command and arguments.
        String command = commandParts[0].toLowerCase(); // Extract the command in lowercase.

        // Switch case to handle different commands.
        switch (command) {
            case "quit":
                out.println("Closing connection. Goodbye!"); // Acknowledge the quit command.
                closeConnection(); // Close the connection.
                break;
            case "index":
                handleIndex(commandParts); // Handle indexing command.
                break;
            case "search":
                handleSearch(inputLine); // Handle search command.
                break;
            default:
                out.println("Unknown command: " + inputLine); // Inform about unknown commands.
                break;
        }
    }

    // Method to handle the indexing command.
    private void handleIndex(String[] commandParts) {
        out.println("Indexing Started...."); // Inform the client that indexing has started.
        if (commandParts.length == 2) {
            String datasetPath = commandParts[1]; // Extract the dataset path from the command.
            try {
                long startTime = System.nanoTime(); // Start timing
                // Call the indexing method in ProcessingEngine.
                processingEngine.indexDataset(datasetPath);
                long endTime = System.nanoTime(); // End timing
                double elapsedTime = (endTime - startTime) / 1_000_000_000.0; // Convert to seconds
                out.println("Indexing completed for the Dataset in " + String.format("%.2f", elapsedTime) + " seconds."); // Confirm completion to the client.
            } catch (IOException e) {
                out.println("Error during indexing: " + e.getMessage()); // Report any errors that occur during indexing.
            }
        } else {
            out.println("Invalid input. Please enter in the format 'index <path>'."); // Inform about invalid input.
        }
    }

    // Method to handle search commands.
    private void handleSearch(String inputLine) {
        // Extract the search query from the command.
        String query = inputLine.substring(inputLine.indexOf(" ") + 1);
        if (!query.isEmpty()) {
            // Perform the search using ProcessingEngine and retrieve the results.
            List<Map.Entry<String, Integer>> results = processingEngine.search(query);

            if (results.isEmpty()) {
                out.println("No results found for query: " + query); // Inform if no results are found.
            } else {
                // Prepare the output for the top 10 results.
                StringBuilder resultOutput = new StringBuilder("Top 10 files:\n");
                for (int i = 0; i < results.size(); i++) {
                    Map.Entry<String, Integer> entry = results.get(i);
                    String fileName = new File(entry.getKey()).getName(); // Get just the file name.
                    int count = entry.getValue(); // Get the count of occurrences.
                    resultOutput.append(i + 1).append(". ").append(fileName).append(" : ").append(count).append("\n");
                }
                out.println(resultOutput); // Send the results to the client.
            }
        } else {
            out.println("Invalid input. Please enter a search query in the format 'search <query>'."); // Inform about invalid input.
        }
    }
}
