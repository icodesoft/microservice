package com.icodesoft.searcher.model;

import co.elastic.clients.elasticsearch.core.IndexResponse;

import java.util.HashMap;
import java.util.Map;

public class ProcessingResult {
    private Map<String, String> successes = new HashMap<>();
    private Map<String, String> failures = new HashMap<>();
    private String errorMessage;

    public void addSuccess(String fileName, IndexResponse response) {
        successes.put(fileName, response.result().toString());
    }

    public void addFailure(String fileName, String error) {
        failures.put(fileName, error);
    }

    public Map<String, String> getSuccesses() { return successes; }
    public Map<String, String> getFailures() { return failures; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public boolean hasErrors() {
        return errorMessage != null || !failures.isEmpty();
    }

    @Override
    public String toString() {
        return "ProcessingResult{" +
                "successes=" + successes.size() +
                ", failures=" + failures.size() +
                ", errorMessage='" + errorMessage + '\'' +
                '}';
    }
}
