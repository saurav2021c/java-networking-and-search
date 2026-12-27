package com.fileretrieval.server;

import org.zeromq.ZMQ;
import java.util.Map;

public class WorkerThread implements Runnable {
    private ZMQ.Context context;  // ZeroMQ context to manage sockets
    private ZMQ.Socket socket;  // ZeroMQ REP (reply) socket to communicate with the proxy
    private IndexStore indexStore;  // IndexStore to perform indexing and search operations
    private String endpoint;  // The endpoint for ZeroMQ communication with the proxy

    // Constructor to initialize the worker with context, index store, and the endpoint
    public WorkerThread(ZMQ.Context context, IndexStore indexStore, String endpoint) {
        this.context = context;  // Set ZeroMQ context
        this.indexStore = indexStore;  // Set the index store to update and search terms
        this.endpoint = endpoint;  // Set the endpoint to connect to the DEALER socket
    }

    @Override
    public void run() {
        // Create a REP (reply) socket for communication with the ZeroMQ proxy
        socket = context.socket(ZMQ.REP);
        socket.connect(endpoint);  // Connect to the in-process endpoint

        // The worker continuously listens for requests until the thread is interrupted
        while (!Thread.currentThread().isInterrupted()) {
            // Receive the request from the proxy
            String request = socket.recvStr();
            if (request != null) {
                // Handle index requests and search requests based on the command prefix
                if (request.startsWith("index:")) {
                    handleIndexRequest(request.substring(6));  // Process indexing requests
                } else if (request.startsWith("search:")) {
                    handleSearchRequest(request.substring(7));  // Process search queries
                }
            }
        }

        // Close the socket when the worker thread is stopped
        socket.close();
    }

    // Handle an index request which updates the index with a term and its document frequency
    private void handleIndexRequest(String data) {
        // The data is expected in the format: "term document frequency"
        String[] parts = data.split(" ");
        if (parts.length == 3) {
            String term = parts[0];  // The term to be indexed
            String document = parts[1];  // The document where the term appears
            int frequency = Integer.parseInt(parts[2]);  // Frequency of the term in the document

            // Update the index with the term, document, and frequency
            indexStore.updateIndex(term, document, frequency);
            // Send a response back to the client confirming the index update
            socket.send("Indexed term: " + term + " in document: " + document);
        } else {
            // If the format is incorrect, send an error message
            socket.send("Invalid index data format.");
        }
    }

    // Handle a search request by querying the index for the specified terms
    private void handleSearchRequest(String query) {
        // Split the query into individual terms, assuming an AND query (terms separated by " AND ")
        String[] terms = query.split(" AND ");
        StringBuilder response = new StringBuilder();

        // For each term, search the index and gather results
        for (String term : terms) {
            // Trim spaces and search for the term in the index
            Map<String, Integer> results = indexStore.search(term.trim());

            // If results are found, append them to the response
            if (!results.isEmpty()) {
                response.append("Search results for term: ").append(term).append(" -> ");
                results.forEach((doc, freq) -> response.append(doc).append(": ").append(freq).append(", "));
                response.append("\n");
            }
        }

        // If no results were found, send a "No results found" message
        socket.send(response.toString().isEmpty() ? "No results found." : response.toString());
    }
}
