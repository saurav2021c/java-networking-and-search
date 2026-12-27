package com.fileretrieval.client;

import com.fileretrieval.FileRetrievalServiceGrpc;
import com.fileretrieval.SearchRequest;
import com.fileretrieval.SearchResponse;
import io.grpc.ManagedChannel;

import java.io.IOException;
import java.util.Scanner;

public class ClientAppInterface {
    private final FileRetrievalServiceGrpc.FileRetrievalServiceBlockingStub stub; // gRPC stub for communication
    private final ProcessingEngine processingEngine; // Processing engine for handling indexing and searching

    public ClientAppInterface(ManagedChannel channel, int numThreads) {
        stub = FileRetrievalServiceGrpc.newBlockingStub(channel); // Create a blocking stub for gRPC communication
        this.processingEngine = new ProcessingEngine(stub, numThreads); // Initialize ProcessingEngine with server details and thread count
    }

    public void start(Scanner scanner) {
        try {
            while (true) {
                System.out.println("Enter a command (index <folder>, search <query>, quit):");
                String command = scanner.nextLine().trim(); // Read user command

                if (command.equalsIgnoreCase("quit")) {
                    System.out.println("Closing connection. Goodbye!"); // Exit the loop on quit command
                    break;
                } else if (command.startsWith("index ")) {
                    String folderPath = command.substring(6); // Extract folder path from command
                    handleIndex(folderPath); // Handle indexing request
                } else if (command.startsWith("search ")) {
                    String query = command.substring(7); // Extract search query from command
                    handleSearch(query); // Handle search request
                } else {
                    System.out.println("Unknown command."); // Handle unrecognized command
                }
            }
        } catch (Exception e) {
            System.err.println("Error in communication: " + e.getMessage()); // Handle communication errors
        }
    }

    private void handleIndex(String folderPath) {
        if (folderPath.isEmpty()) {
            System.out.println("Folder path cannot be empty."); // Validate folder path
            return;
        }

        System.out.println("Indexing Started....");
        System.out.println("Starting indexing for folder: " + folderPath); // Notify about indexing start
        long startTime = System.nanoTime(); // Record start time for indexing

        try {
            processingEngine.indexDataset(folderPath); // Index the specified folder dataset
        } catch (IOException e) {
            System.err.println("Indexing failed: " + e.getMessage()); // Handle indexing failures
            return; // Exit if indexing fails
        }

        long endTime = System.nanoTime(); // Record end time for indexing
        double elapsedTime = (endTime - startTime) / 1_000_000_000.0; // Calculate elapsed time
        System.out.println("Indexing completed for the Dataset in " + String.format("%.2f", elapsedTime) + " seconds."); // Confirm completion with elapsed time
    }

    private void handleSearch(String query) {
        SearchRequest request = SearchRequest.newBuilder().setQuery(query).build(); // Build search request with the query
        SearchResponse response = stub.searchFiles(request); // Send search request to the server

        if (response.getResultsList().isEmpty()) {
            System.out.println("No results found."); // Notify if no results are found
        } else {
            System.out.println("Top 10 results:"); // Display results if found
            response.getResultsList().forEach(result ->
                    System.out.println(result.getDocumentName() + " : " + result.getOccurrences())); // Print document names and occurrences
        }
    }
}
