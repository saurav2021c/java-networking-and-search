package com.fileretrieval.server;

import java.util.Map;
import java.util.HashMap;

public class IndexStore {
    private Map<String, Map<String, Integer>> index;  // The main index structure: term -> (document path -> frequency)

    // Constructor to initialize the index as an empty HashMap
    public IndexStore() {
        index = new HashMap<>();
    }

    // Synchronized method to update the index with a new term, document path, and word frequency
    public synchronized void updateIndex(String term, String document, int frequency) {
        // Compute or create a new sub-map for the term, then add or update the frequency for the document
        index.computeIfAbsent(term, k -> new HashMap<>()).put(document, frequency);

        // Print debug information for index update
        System.out.println("Updated index with term: " + term + " in document: " + document + " frequency: " + frequency);
    }

    // Synchronized method to search for a term in the index and return the corresponding document frequencies
    public synchronized Map<String, Integer> search(String term) {
        // Return the map of document paths and their frequencies for the term, or an empty map if the term is not found
        return index.getOrDefault(term, new HashMap<>());
    }
}
