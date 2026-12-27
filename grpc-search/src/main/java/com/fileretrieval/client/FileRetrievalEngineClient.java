package com.fileretrieval.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.Scanner;

public class FileRetrievalEngineClient {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in); // Create a scanner for user input
        System.out.println("Enter server address (host:port): ");
        String address = scanner.nextLine(); // Read server address input

        String[] parts = address.split(":"); // Split address into host and port
        String host = parts[0]; // Extract host from the address
        int port = Integer.parseInt(parts[1]); // Parse port as an integer

        int numThreads = 4; // Define number of threads for processing

        ManagedChannel channel = ManagedChannelBuilder.forAddress(host, port).usePlaintext().build(); // Create a gRPC channel for communication

        ClientAppInterface appInterface = new ClientAppInterface(channel, numThreads); // Initialize ClientAppInterface with the channel and server details
        appInterface.start(scanner); // Start the command interface for user interaction

        channel.shutdown(); // Shutdown the gRPC channel to release resources
    }
}
