package com.fileretrieval;

import java.util.*;

public class IndexStore {

    // Map to store words, with each word mapped to a file map containing file names and word counts
    private final Map<String, Map<String, Integer>> index;

    // Constructor initializing the index as a HashMap
    public IndexStore() {
        index = new HashMap<>();
    }

    // Method to add a word to the index for a specific file
    public void updateWord(String word, String fileName) {
        // Check if the word is already in the index, if not, create an entry with an empty file map
        index.putIfAbsent(word, new HashMap<>());
        // Retrieve the map of file names and word counts for the word
        Map<String, Integer> fileMap = index.get(word);
        // Update the word count for the file, incrementing it by 1
        fileMap.put(fileName, fileMap.getOrDefault(fileName, 0) + 1);
    }

    // Method to search for the list of files containing the search terms, returning files sorted by relevance
    public List<Map.Entry<String, Integer>> search(String[] terms) {
        // Map to store the total score (word occurrences) for each file
        Map<String, Integer> fileScores = new HashMap<>();

        // Loop through each search term
        for (String term : terms) {
            // Retrieve the file map (files and word counts) for the current term, case-insensitive
            Map<String, Integer> fileMap = index.get(term.toLowerCase());

            // If the term isn't found in the index, print a message and return an empty result list
            if (fileMap == null) {
                System.out.println("No results found for term: " + term);
                return Collections.emptyList();
            }

            // Loop through each file entry in the map for the current term
            for (Map.Entry<String, Integer> entry : fileMap.entrySet()) {
                // Accumulate the word count for each file in the fileScores map
                fileScores.put(entry.getKey(), fileScores.getOrDefault(entry.getKey(), 0) + entry.getValue());
            }
        }

        // Convert the fileScores map into a list of entries
        List<Map.Entry<String, Integer>> sortedFiles = new ArrayList<>(fileScores.entrySet());
        // Sort the list by word count (relevance score) in descending order
        sortedFiles.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

        // Return the sorted list of files and their scores
        return sortedFiles;
    }
}
