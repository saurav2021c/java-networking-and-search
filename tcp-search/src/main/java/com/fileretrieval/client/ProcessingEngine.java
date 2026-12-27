package com.fileretrieval.client;


import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

// The ProcessingEngine class handles dataset indexing and communication with the server.
public class ProcessingEngine extends com.fileretrieval.server.ProcessingEngine {
    private final ExecutorService executor; // ExecutorService to manage threads for processing files

    // Constructor to initialize ProcessingEngine with server details and number of threads
    public ProcessingEngine(int numThreads) {
        this.executor = Executors.newFixedThreadPool(numThreads); // Create a thread pool
    }

    public void close() {
        executor.shutdownNow();
    }

    // Method to index a dataset located at the specified path
    public void indexDataset(String datasetPath) throws IOException {
        File datasetDirectory = new File(datasetPath); // Create a File object for the dataset path

        // Check if the provided path is a directory
        if (datasetDirectory.isDirectory()) {
            List<File> textFiles = new ArrayList<>(); // List to hold text files found in the directory
            collectTextFiles(datasetDirectory, textFiles); // Collect all text files

            // If there are text files, process them in parallel
            if (!textFiles.isEmpty()) {
                List<Future<Boolean>> results = new ArrayList<>(); // List to hold results of file processing tasks

                // Submit each file to the executor for processing
                for (File file : textFiles) {
                    Future<Boolean> result = executor.submit(() -> processFileTask(file));
                    results.add(result); // Store the future result for later checking
                }

                // Wait for all tasks to complete and handle any errors
                for (Future<Boolean> result : results) {
                    try {
                        result.get(); // Retrieve the result of each processing task
                    } catch (InterruptedException | ExecutionException e) {
                        System.err.println("Error during indexing task: " + e.getMessage());
                    }
                }

            } else {
                System.out.println("No text files found in the specified directory."); // No files to process
            }
        } else {
            System.out.println("Provided path is not a directory."); // Error if the path is not a directory
        }
    }

    // Method to process individual file tasks
    private Boolean processFileTask(File file) {
        try {
            // Check if the file is a valid text file
            if (file.isFile() && file.getName().toLowerCase().endsWith(".txt")) {
                processFile(file); // Process the text file (implementation not shown)
                return true; // Return true indicating successful processing
            } else {
                System.err.println("Skipping non-text file: " + file.getAbsolutePath()); // Log non-text files
                return false; // Return false for non-text files
            }
        } catch (IOException e) {
            System.err.println("Failed to read file " + file.getName() + ": " + e.getMessage());
            return false; // Return false if an error occurs during file reading
        }
    }

    // Method to recursively collect text files from the given directory
    private void collectTextFiles(File directory, List<File> textFiles) {
        File[] files = directory.listFiles(); // List all files in the directory
        if (files != null) {
            // Iterate through each file
            for (File file : files) {
                if (file.isDirectory()) {
                    collectTextFiles(file, textFiles); // Recursively collect text files from subdirectories
                } else if (file.getName().toLowerCase().endsWith(".txt")) {
                    textFiles.add(file); // Add text files to the list
                }
            }
        }
    }
}
