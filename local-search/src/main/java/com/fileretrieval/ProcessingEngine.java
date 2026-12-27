package com.fileretrieval;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

public class ProcessingEngine {

    // IndexStore handles the indexing and storing of words and their occurrences
    private final IndexStore indexStore;

    // Constructor to initialize the IndexStore
    public ProcessingEngine() {
        indexStore = new IndexStore();
    }

    // Method to index a dataset from a given path
    public void indexDataset(String datasetPath) {
        File datasetLoc = new File(datasetPath);  // Create a File object for the dataset path

        // Check if the dataset path is valid and is a directory
        if (!datasetLoc.exists() || !datasetLoc.isDirectory()) {
            System.out.println("You have provided an invalid dataset path.");  // Print error if path is invalid
            return;  // Exit if the dataset path is invalid
        }

        // Start timing before indexing begins
        long startTime = System.nanoTime();  // Record the start time in nanoseconds

        // Loop through each folder in the dataset directory
        for (File folder : Objects.requireNonNull(datasetLoc.listFiles())) {
            if (folder.isDirectory()) {
                // Loop through each file in the folder
                for (File file : Objects.requireNonNull(folder.listFiles())) {
                    // If the file is a valid .txt file, index it
                    if (file.isFile() && file.getName().endsWith(".txt")) {
                        indexFile(file);  // Call method to index the file
                    }
                }
            }
        }

        // End timing after indexing is complete
        long endTime = System.nanoTime();  // Record the end time in nanoseconds
        long duration = endTime - startTime;  // Calculate the time taken for indexing in nanoseconds
        double seconds = duration / 1_000_000_000.0;  // Convert nanoseconds to seconds

        System.out.println("Indexing complete. Time taken: " + seconds + " seconds.");  // Print the time taken
    }

    // Method to index a single file
    private void indexFile(File file) {
        try {
            List<String> lines = Files.readAllLines(file.toPath());  // Read all lines of the file
            StringBuilder text = new StringBuilder();  // Create a StringBuilder to accumulate text content

            // Append each line of the file to the text
            for (String line : lines) {
                text.append(line).append(" ");
            }

            // Split the text into words based on non-alphanumeric characters
            String[] words = text.toString().split("[^a-zA-Z0-9]+");

            // Add each word to the IndexStore, converting it to lowercase
            for (String word : words) {
                if (!word.isEmpty()) {
                    indexStore.updateWord(word.toLowerCase(), file.getName());  // Add word to index
                }
            }
        } catch (IOException e) {
            System.out.println("Failed to index file: " + file.getName());  // Handle file reading errors
        }
    }

    // Method to search the indexed words based on a query
    public void searching(String query) {
        String[] terms = query.split(" AND ");  // Split the query into terms based on "AND"
        List<Map.Entry<String, Integer>> result = indexStore.search(terms);  // Search for the terms in the index

        // Print the top 10 search results with their scores
        System.out.println("Search result output:");
        for (int i = 0; i < Math.min(10, result.size()); i++) {
            System.out.println((i + 1) + ". " + result.get(i).getKey() + " (Total Count: " + result.get(i).getValue() + ")");
        }
    }
}
