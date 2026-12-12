package ru.edu.pr13;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class BatchProcessor {
    private final DocumentProcessor processor;
    private ExecutorService executor;

    public BatchProcessor(DocumentProcessor processor) {
        if (processor == null) {
            throw new IllegalArgumentException("processor is required");
        }
        this.processor = processor;
    }

    public BatchResult processAll(List<Document> documents, int poolSize) {
        if (documents == null) {
            throw new IllegalArgumentException("documents are required");
        }
        if (poolSize < 1 || poolSize > 8) {
            throw new IllegalArgumentException("pool size must be from 1 to 8");
        }
        for (Document document : documents) {
            if (document == null || document.id() == null || document.id().isBlank()) {
                throw new IllegalArgumentException("document and id are required");
            }
        }

        BatchResult result = new BatchResult();
        executor = Executors.newFixedThreadPool(poolSize);
        try {
            List<Future<ProcessingResult>> futures = new ArrayList<>();
            for (Document document : documents) {
                futures.add(executor.submit(() -> processor.process(document)));
            }
            for (int i = 0; i < documents.size(); i++) {
                Document document = documents.get(i);
                try {
                    ProcessingResult processed = futures.get(i).get();
                    result.registerSuccess(processed.checksum());
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    result.registerError(document.id(), cause == null ? "unknown error" : cause.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    result.registerError(document.id(), "interrupted");
                    break;
                }
            }
        } finally {
            executor.shutdown();
        }
        return result;
    }
}
