package com.fileretrieval.server;

import org.zeromq.ZMQ;
import org.zeromq.ZMQ.Socket;
import org.zeromq.ZMQ.Poller;
import org.zeromq.ZMQException;
import org.zeromq.ZMQ.Context;
import java.util.ArrayList;
import java.util.List;

public class ServerProcessingEngine {
    private String serverIp;
    private int serverPort;
    private int numWorkerThreads;
    private Context context;  // ZeroMQ context to manage sockets and threads
    private Socket routerSocket;  // ROUTER socket to manage incoming client connections
    private Socket dealerSocket;  // DEALER socket for communication between proxy and worker threads
    private IndexStore indexStore;  // IndexStore to hold the document index
    private List<Thread> workerThreads;  // List of worker threads to process client requests

    // Constructor to initialize server parameters and resources
    public ServerProcessingEngine(String serverIp, int serverPort, int numWorkerThreads) {
        this.serverIp = serverIp;  // The IP address of the server
        this.serverPort = serverPort;  // The port to bind the server on
        this.numWorkerThreads = numWorkerThreads;  // The number of worker threads to be created
        this.context = ZMQ.context(1);  // Initialize the ZeroMQ context
        this.indexStore = new IndexStore();  // Initialize the IndexStore to manage the word index
        this.workerThreads = new ArrayList<>();  // Initialize the worker threads list
    }

    // Method to start the server, bind sockets, and start worker threads
    public void start() {
        try {
            // Create a ROUTER socket to handle incoming client requests
            routerSocket = context.socket(ZMQ.ROUTER);
            // Create a DEALER socket for internal communication with worker threads
            dealerSocket = context.socket(ZMQ.DEALER);

            // Bind the ROUTER socket to the server's IP and port
            routerSocket.bind("tcp://" + serverIp + ":" + serverPort);
            // Bind the DEALER socket to an in-process communication channel (inproc)
            dealerSocket.bind("inproc://dealer");

            // Start the ZeroMQ proxy which connects the ROUTER and DEALER sockets
            // The proxy will route messages from clients to worker threads and back
            new Thread(() -> ZMQ.proxy(routerSocket, dealerSocket, null)).start();

            // Start the specified number of worker threads
            for (int i = 0; i < numWorkerThreads; i++) {
                // Each worker thread will communicate via the DEALER socket
                WorkerThread worker = new WorkerThread(context, indexStore, "inproc://dealer");
                Thread workerThread = new Thread(worker);  // Create a new thread for each worker
                workerThreads.add(workerThread);  // Add the thread to the worker list
                workerThread.start();  // Start the worker thread
            }

            // Print message indicating that the server has started
            System.out.println("Server started with " + numWorkerThreads + " worker threads.");
        } catch (ZMQException e) {
            System.out.println("Error starting server: " + e.getMessage());
        }
    }

    // Method to stop the server by closing sockets and cleaning up resources
    public void stop() {
        // Close the ROUTER and DEALER sockets
        routerSocket.close();
        dealerSocket.close();
        // Close the ZeroMQ context
        context.close();
        // Print message indicating the server has stopped
        System.out.println("Server stopped.");
    }
}
