package com.fileretrieval.server;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

// The ProcessingEngine class is responsible for processing files, indexing their contents, and handling search queries.
public class ProcessingEngine {
    // The IndexStore instance is used to manage the global index of terms and their corresponding file paths.
    private final IndexStore indexStore;

    // Constructor to initialize the ProcessingEngine and its associated IndexStore.
    public ProcessingEngine() {
        this.indexStore = new IndexStore();
    }

    // Method to process a given file for indexing.
    public void processFile(File file) throws IOException {
        // Check if the provided file exists and is a valid file.
        if (!file.exists() || !file.isFile()) {
            throw new IOException("File does not exist or is not a file: " + file.getAbsolutePath());
        }
        // If the file is valid, index its contents.
        indexFile(file);
    }

    // Private method to index the contents of the file.
    private void indexFile(File file) throws IOException {
        // Read all lines from the file into a list of strings.
        List<String> lines = Files.readAllLines(file.toPath());

        // Process each line in the file.
        for (String line : lines) {
            // Split the line into terms using a regular expression that matches non-alphanumeric characters.
            String[] terms = line.split("[^a-zA-Z0-9]+");

            // Iterate through each extracted term.
            for (String term : terms) {
                // Only process non-empty terms.
                if (!term.isEmpty()) {
                    // Update the index store with the term (converted to lowercase) and the file's absolute path.
                    indexStore.updateIndex(term.toLowerCase(), file.getAbsolutePath());
                }
            }
        }
    }

    // Method to search for terms in the index and return the top results.
    public List<Map.Entry<String, Integer>> search(String query) {
        // Search for the query in the index store and retrieve the results as a map of file paths and their counts.
        Map<String, Integer> results = indexStore.search(query);

        // Sort the results by count in descending order, limit to the top 10 results, and collect them into a list.
        return results.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue())) // Sort by value in descending order
                .limit(10) // Limit the results to the top 10
                .collect(Collectors.toList()); // Collect the results into a list
    }
}
