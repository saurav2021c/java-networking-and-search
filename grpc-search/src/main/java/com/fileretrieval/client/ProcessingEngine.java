package com.fileretrieval.client;

import com.fileretrieval.FileRetrievalServiceGrpc;
import com.fileretrieval.IndexRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.*;

public class ProcessingEngine {
    private final FileRetrievalServiceGrpc.FileRetrievalServiceBlockingStub stub;
    private final int numThreads;

    public ProcessingEngine(FileRetrievalServiceGrpc.FileRetrievalServiceBlockingStub stub, int numThreads) {
        this.stub = stub;
        this.numThreads = numThreads;
    }

    public void indexDataset(String datasetPath) throws IOException {
        File directory = new File(datasetPath);
        if (!directory.isDirectory()) {
            throw new IOException("Invalid directory: " + datasetPath);
        }
        List<File> files = new ArrayList<>();
        collectTextFiles(directory, files);
        if (files.isEmpty()) {
            throw new IOException("No text files found.");
        }
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        try {
            List<Future<Boolean>> results = new ArrayList<>();
            for (File file : files) {
                results.add(executor.submit(() -> processFileTask(file)));
            }
            for (Future<Boolean> result : results) {
                if (!result.get()) {
                    throw new IOException("Document indexing failed.");
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Indexing interrupted", e);
        } catch (ExecutionException e) {
            throw new IOException("Indexing failed", e.getCause());
        } finally {
            executor.shutdownNow();
        }
    }

    // Processes individual file tasks for indexing
    private Boolean processFileTask(File file) {
        try {
            if (file.isFile() && file.getName().toLowerCase().endsWith(".txt")) { // Check if the file is a valid text file
                Map<String, Integer> wordCounts = new HashMap<>(); // Map to store word counts
                List<String> lines = Files.readAllLines(file.toPath()); // Read all lines from the file

                // Calculate word counts for each line in the file
                for (String line : lines) {
                    String[] terms = line.split("[^a-zA-Z0-9]+"); // Split line into words
                    for (String term : terms) {
                        if (!term.isEmpty()) {
                            wordCounts.put(term.toLowerCase(), wordCounts.getOrDefault(term.toLowerCase(), 0) + 1); // Count occurrences
                        }
                    }
                }

                IndexRequest request = IndexRequest.newBuilder()
                        .setDocumentPath(file.getAbsolutePath())
                        .putAllFileMapping(wordCounts)
                        .build();
                return stub.indexFile(request).getSuccess();
            } else {
                System.err.println("Skipping non-text file: " + file.getAbsolutePath()); // Log non-text file
                return false; // Indicate failure for non-text files
            }
        } catch (IOException e) {
            System.err.println("Failed to read file " + file.getName() + ": " + e.getMessage()); // Log read failure
            return false; // Indicate failure on IO exception
        }
    }

    // Recursively collects text files from the specified directory
    private void collectTextFiles(File directory, List<File> textFiles) {
        File[] files = directory.listFiles(); // List all files in the directory
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    collectTextFiles(file, textFiles); // Recursively collect text files from subdirectories
                } else if (file.getName().toLowerCase().endsWith(".txt")) {
                    textFiles.add(file); // Add valid text files to the list
                }
            }
        }
    }
}
