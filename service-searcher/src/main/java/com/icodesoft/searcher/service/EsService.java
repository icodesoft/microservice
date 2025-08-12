package com.icodesoft.searcher.service;

import com.icodesoft.searcher.model.Document;
import com.icodesoft.searcher.model.ProcessingResult;

import java.io.File;
import java.util.List;

public interface EsService {
    void createIndexIfNotExists() throws Exception;

    boolean deleteIndex(String indexName) throws Exception;

    ProcessingResult processFiles(List<File> files);

    List<Document> searchDocuments(String java) throws Exception;
}
