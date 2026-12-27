package com.fileretrieval.server;

import com.fileretrieval.*;
import io.grpc.stub.ServerCallStreamObserver;
import io.grpc.stub.StreamObserver;

import java.util.List;
import java.util.Map;

public class FileRetrievalServiceImpl extends FileRetrievalServiceGrpc.FileRetrievalServiceImplBase {
    private final ProcessingEngine processingEngine; // Instance of ProcessingEngine to handle indexing and searching

    public FileRetrievalServiceImpl() {
        this.processingEngine = new ProcessingEngine(); // Initialize the processing engine
    }

    @Override
    public void indexFile(IndexRequest request, StreamObserver<IndexResponse> responseObserver) {
        ServerCallStreamObserver<IndexResponse> serverObserver = (ServerCallStreamObserver<IndexResponse>) responseObserver;

        boolean success = processingEngine.indexFile(request.getDocumentPath(), request.getFileMappingMap()); // Index the file using the processing engine
        IndexResponse response = IndexResponse.newBuilder().setSuccess(success).build(); // Build response indicating success or failure

        serverObserver.onNext(response); // Send response to the client
        serverObserver.onCompleted(); // Complete the RPC call
    }

    @Override
    public void searchFiles(SearchRequest request, StreamObserver<SearchResponse> responseObserver) {
        ServerCallStreamObserver<SearchResponse> serverObserver = (ServerCallStreamObserver<SearchResponse>) responseObserver;

        List<Map.Entry<String, Integer>> results = processingEngine.search(request.getQuery()); // Perform search and retrieve results
        SearchResponse.Builder responseBuilder = SearchResponse.newBuilder(); // Create a response builder for search results

        for (Map.Entry<String, Integer> entry : results) {
            responseBuilder.addResults(SearchResult.newBuilder()
                    .setDocumentName(entry.getKey()) // Set the document name in the response
                    .setOccurrences(entry.getValue()) // Set the occurrences count in the response
                    .build()); // Build the search result entry
        }

        serverObserver.onNext(responseBuilder.build()); // Send the constructed response back to the client
        serverObserver.onCompleted(); // Complete the RPC call
    }
}
