package com.fileretrieval.server;

import java.util.*;

// The IndexStore class manages the global index of terms and their associated file paths and frequencies.
public class IndexStore {
    // A map that associates each search term with another map of file paths and their occurrence counts.
    private final Map<String, Map<String, Integer>> globalIndex = new HashMap<>();

    // Synchronized method to update the index for a given term with the corresponding file path.
    public synchronized void updateIndex(String term, String filePath) {
        // Add a new term to the index if it doesn't already exist
        globalIndex.putIfAbsent(term, new HashMap<>());
        // Get the map of file paths for the term
        Map<String, Integer> fileMap = globalIndex.get(term);
        // Update the count for the file path, incrementing it by 1 (or set to 1 if it’s the first occurrence)
        fileMap.put(filePath, fileMap.getOrDefault(filePath, 0) + 1);
    }

    // Synchronized method to search for files associated with the query.
    public synchronized Map<String, Integer> search(String query) {
        // Split the query into terms using " AND " as the delimiter.
        String[] terms = query.split(" AND ");
        // A map to store the result of file paths and their combined occurrence counts.
        Map<String, Integer> resultMap = new HashMap<>();

        // Iterate through each term in the query
        for (String term : terms) {
            // Check if the term exists in the global index
            if (globalIndex.containsKey(term)) {
                // Get the map of files associated with the term
                Map<String, Integer> files = globalIndex.get(term);
                // Iterate through each file entry
                for (Map.Entry<String, Integer> entry : files.entrySet()) {
                    // Update the resultMap with the occurrence count, summing up values for the same file
                    resultMap.put(entry.getKey(), resultMap.getOrDefault(entry.getKey(), 0) + entry.getValue());
                }
            }
        }
        // Return the map of file paths with their corresponding occurrence counts
        return resultMap;
    }

    // Synchronized method to retrieve a copy of the global index.
    public synchronized Map<String, Map<String, Integer>> getGlobalIndex() {
        // Return a new HashMap containing the contents of the globalIndex to prevent external modifications
        return new HashMap<>(globalIndex);
    }
}
