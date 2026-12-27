package com.fileretrieval.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.grpc.Server;
import io.grpc.ServerBuilder;

import java.io.FileReader;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Scanner;

public class FileRetrievalEngineServer {
    private final int port; // Port number on which the server listens for connections
    private final int numThreads; // Number of worker threads to handle client requests

    public FileRetrievalEngineServer(int port, int numThreads) {
        this.port = port;
        this.numThreads = numThreads;
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        int port = 3002; // Default port for the server
        int numThreads = 4; // Default number of threads for handling requests

        if (args.length > 0) {
            String configPath = args[0]; // Configuration file path provided as argument
            port = readPortFromConfig(configPath); // Read server port from configuration
            numThreads = readThreadFromConfig(configPath); // Read number of worker threads from configuration
        }

        FileRetrievalEngineServer server = new FileRetrievalEngineServer(port, numThreads);
        server.start(); // Start the server
    }

    private static int readPortFromConfig(String configPath) {
        try (FileReader reader = new FileReader(configPath)) {
            JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
            return jsonObject.get("server_port").getAsInt(); // Get and return the server port from the config
        } catch (IOException e) {
            System.err.println("Error reading configuration file: " + e.getMessage());
            return 3000; // Default port if there's an error reading the config
        }
    }

    private static int readThreadFromConfig(String configPath) {
        try (FileReader reader = new FileReader(configPath)) {
            JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
            return jsonObject.get("num_worker_threads").getAsInt(); // Get and return the number of worker threads from the config
        } catch (IOException e) {
            System.err.println("Error reading configuration file: " + e.getMessage());
            return 4; // Default number of threads if there's an error reading the config
        }
    }

    private void start() throws IOException {
        ExecutorService workers = Executors.newFixedThreadPool(numThreads);
        Server server = ServerBuilder.forPort(port)
                .executor(workers)
                .addService(new FileRetrievalServiceImpl())
                .build();
        try (Scanner scanner = new Scanner(System.in)) {
            server.start();
            System.out.println("gRPC server listening on port " + port);
            while (scanner.hasNextLine()) {
                if ("quit".equalsIgnoreCase(scanner.nextLine().trim())) {
                    break;
                }
                System.out.println("Enter quit to stop the server.");
            }
        } finally {
            server.shutdownNow();
            workers.shutdownNow();
        }
    }
}
