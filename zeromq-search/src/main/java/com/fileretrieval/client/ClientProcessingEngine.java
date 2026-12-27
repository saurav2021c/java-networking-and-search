package com.fileretrieval.client;

import org.zeromq.ZMQ;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class ClientProcessingEngine {
    private ZMQ.Context context; // ZeroMQ context for managing communication
    private ZMQ.Socket socket;  // ZeroMQ socket for sending and receiving messages

    // Constructor initializes the ZeroMQ context
    public ClientProcessingEngine() {
        context = ZMQ.context(1); // Initialize a context with 1 I/O thread
    }

    // Method to connect to the server via ZeroMQ
    public void connect(String ip, int port) {
        socket = context.socket(ZMQ.REQ); // Create a request socket
        socket.connect("tcp://" + ip + ":" + port); // Connect to the server using the provided IP and port
        System.out.println("Connected to server at " + ip + ":" + port);
    }

    // Method to disconnect from the server and close the socket
    public void disconnect() {
        if (socket != null) {
            socket.close();
        }
        context.close();
        context.close(); // Close the ZeroMQ context
        System.out.println("Disconnected from server.");
    }

    // Method to index a folder's text files by reading their contents and sending word frequencies to the server
    public void index(String folderPath) {
        File folder = new File(folderPath); // Create a File object for the provided folder path
        if (!folder.exists() || !folder.isDirectory()) {
            System.out.println("Invalid folder path."); // Check if the folder exists and is valid
            return;
        }

        System.out.println("Indexing folder: " + folderPath);
        // Get all text files in the folder
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt"));

        if (files != null) {
            for (File file : files) {
                try {
                    // Read file content as a string and calculate word frequencies
                    String content = new String(Files.readAllBytes(file.toPath()));
                    Map<String, Integer> wordFrequency = getWordFrequencies(content); // Get word frequencies

                    // Send each word and its frequency to the server
                    for (Map.Entry<String, Integer> entry : wordFrequency.entrySet()) {
                        String term = entry.getKey(); // Word (term)
                        int frequency = entry.getValue(); // Frequency of the word in the file
                        System.out.println("Sending index request: index:" + term + " " + file.getPath() + " " + frequency);
                        socket.send("index:" + term + " " + file.getPath() + " " + frequency); // Send message to the server
                        String response = socket.recvStr(); // Receive response from server
                        System.out.println("Server response: " + response); // Print the server's response
                    }
                } catch (IOException e) {
                    System.out.println("Error reading file " + file.getName() + ": " + e.getMessage()); // Handle file read errors
                }
            }
        } else {
            System.out.println("No text files found in the folder."); // Handle case where no text files are found
        }
    }

    // Method to search for a query term on the server
    public void search(String query) {
        // Placeholder for query breakdown and processing (future implementation for more complex queries)
        System.out.println("Searching for: " + query);
        socket.send("search:" + query); // Send search query to the server
        String response = socket.recvStr(); // Receive search results from the server
        System.out.println("Server response: " + response); // Print the search results
    }

    // Helper method to get word frequencies from the file content
    private Map<String, Integer> getWordFrequencies(String content) {
        Map<String, Integer> wordFrequency = new HashMap<>(); // Map to store word frequencies
        String[] words = content.split("\\W+");  // Split content by non-word characters (e.g., spaces, punctuation)
        for (String word : words) {
            if (word.length() > 0) {
                word = word.toLowerCase();  // Normalize word to lowercase for uniformity
                wordFrequency.put(word, wordFrequency.getOrDefault(word, 0) + 1); // Update word count in map
            }
        }
        return wordFrequency; // Return the map of word frequencies
    }
}
