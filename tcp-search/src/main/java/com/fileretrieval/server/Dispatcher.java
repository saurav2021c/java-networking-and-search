package com.fileretrieval.server;

import java.io.PrintWriter;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

// The Dispatcher class manages connected client worker threads.
public class Dispatcher {
    // A synchronized set to hold all connected client handlers (WorkerThreads).
    private final Set<WorkerThread> clientHandlers = Collections.synchronizedSet(new HashSet<>());

    // Method to add a new client to the dispatcher.
    public void addClient(WorkerThread workerThread) {
        clientHandlers.add(workerThread); // Add the worker thread to the set of client handlers
    }

    // Method to remove a client from the dispatcher.
    public void removeClient(WorkerThread workerThread) {
        clientHandlers.remove(workerThread); // Remove the specified worker thread from the set
    }

    // Method to list all connected clients.
    public void listClients(PrintWriter out) {
        // Check if there are no connected clients
        if (clientHandlers.isEmpty()) {
            out.println("No clients connected."); // Inform the user that there are no clients
            return; // Exit the method
        }

        out.println("Connected clients:"); // Print header for connected clients
        // Synchronize access to the clientHandlers set while iterating
        synchronized (clientHandlers) {
            // Iterate through each connected client and print their information
            for (WorkerThread client : clientHandlers) {
                out.println(client.getClientInfo()); // Call method to get client info and print it
            }
        }
    }
}
