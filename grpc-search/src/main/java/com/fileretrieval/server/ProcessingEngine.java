package com.fileretrieval.server;


import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ProcessingEngine {
    private final IndexStore indexStore; // Manages the global index of terms and file paths

    public ProcessingEngine() {
        this.indexStore = new IndexStore(); // Initialize the IndexStore instance
    }

    public boolean indexFile(String documentPath, Map<String, Integer> wordCounts) {
        if (documentPath.isBlank()) {
            return false;
        }

        // Index each term in the wordCounts map, updating the global index
        wordCounts.forEach((term, count) ->
                indexStore.updateIndex(term.toLowerCase(), documentPath, count)
        );

        return true; // Return true if indexing is successful
    }

    public List<Map.Entry<String, Integer>> search(String query) {
        Map<String, Integer> results = indexStore.search(query); // Search the index for the query

        // Sort the results by occurrence count in descending order, limit to the top 10, and collect into a list
        return results.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue())) // Sort results by count
                .limit(10) // Keep only the top 10 results
                .collect(Collectors.toList()); // Collect sorted results into a list
    }
}
