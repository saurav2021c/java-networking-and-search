package com.fileretrieval.server;

import java.util.HashMap;
import java.util.Map;

public class IndexStore {
    private final Map<String, Map<String, Integer>> globalIndex = new HashMap<>(); // Maps search terms to their associated file paths and counts

    public synchronized void updateIndex(String term, String filePath, int count) {
        globalIndex.putIfAbsent(term, new HashMap<>()); // Initialize term in the index if not present
        Map<String, Integer> fileMap = globalIndex.get(term); // Retrieve the file map for the term
        fileMap.put(filePath, count); // Update the count for the given file path
    }

    public synchronized Map<String, Integer> search(String query) {
        String[] terms = query.split(" AND "); // Split the query into individual terms
        Map<String, Integer> resultMap = new HashMap<>(); // Initialize a map to store cumulative counts for file paths

        for (String term : terms) {
            if (globalIndex.containsKey(term)) { // Check if the term is indexed
                Map<String, Integer> files = globalIndex.get(term); // Get the file map for the term
                for (Map.Entry<String, Integer> entry : files.entrySet()) {
                    resultMap.put(entry.getKey(), resultMap.getOrDefault(entry.getKey(), 0) + entry.getValue()); // Aggregate counts for files
                }
            }
        }
        return resultMap; // Return the final count map for all files associated with the query terms
    }

    public synchronized Map<String, Map<String, Integer>> getGlobalIndex() {
        return new HashMap<>(globalIndex); // Return a copy of the global index to prevent modification
    }
}
