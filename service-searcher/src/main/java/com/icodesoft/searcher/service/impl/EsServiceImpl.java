package com.icodesoft.searcher.service.impl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.mapping.Property;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import co.elastic.clients.elasticsearch.indices.DeleteIndexResponse;
import co.elastic.clients.elasticsearch.indices.GetMappingResponse;
import com.icodesoft.searcher.model.Document;
import com.icodesoft.searcher.model.ProcessingResult;
import com.icodesoft.searcher.service.EsService;
import com.icodesoft.searcher.service.TikaFileService;
import org.apache.tika.parser.pdf.PDFParserConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class EsServiceImpl implements EsService {
    private static final String INDEX_NAME = "docsgary";

    @Autowired
    private ElasticsearchClient elasticsearchClient;
    @Autowired
    private TikaFileService tikaFileService;

    public boolean deleteIndex(String indexName) throws Exception {
        boolean exists = elasticsearchClient.indices().exists(e -> e.index(indexName)).value();
        if (exists) {
            DeleteIndexResponse deleteIndexResponse = elasticsearchClient.indices().delete(d -> d.index(INDEX_NAME));
            return deleteIndexResponse.acknowledged();
        }
        return false;
    }

    /**
     * 创建Elasticsearch索引
     *
     * @throws Exception 创建索引异常
     */
    public void createIndexIfNotExists() throws Exception {
        boolean exists = elasticsearchClient.indices().exists(e -> e.index(INDEX_NAME)).value();

//        // 删除索引
//        DeleteIndexResponse deleteIndexResponse = elasticsearchClient.indices().delete(d -> d.index(INDEX_NAME));
//
//        if (deleteIndexResponse.acknowledged()) {
//            System.out.println("索引 '" + INDEX_NAME + "' 删除成功");
//        } else {
//            System.out.println("索引 '" + INDEX_NAME + "' 删除请求未被确认");
//        }

        if (!exists) {
            CreateIndexResponse createIndexResponse = elasticsearchClient.indices().create(c -> c
                    .index(INDEX_NAME)
                    .mappings(m -> m
                            .properties("fileName", Property.of(p -> p.keyword(k -> k)))
                            .properties("fileType", Property.of(p -> p.keyword(k -> k)))
                            .properties("content", Property.of(p -> p.text(t -> t)))
                            .properties("fileSize", Property.of(p -> p.long_(l -> l)))
//                            .properties("createdAt", Property.of(p -> p.date(d -> d.format("yyyy-MM-dd HH:mm:ss"))))
                            .properties("createdAt", Property.of(p -> p.text(t -> t)))
                            .properties("metadata", Property.of(p -> p.object(o -> o.enabled(false))))
                    )
            );

            System.out.println("索引创建结果: " + createIndexResponse.acknowledged());
            GetMappingResponse response = elasticsearchClient.indices().getMapping(g -> g.index(INDEX_NAME));
            System.out.println("当前索引映射: " + response.result().get(INDEX_NAME).mappings());
        }
    }

    /**
     * 提取文件内容并创建文档对象
     *
     * @return 文档对象
     * @throws Exception 解析异常
     */
    public Document extractDocument(String content, String fileName, String fileType, long filesize, Map<String, Object> metadataMap) throws Exception {
        // 提取文本内容
//        String content = extractTextSafely(file);

        // 提取元数据
//        Metadata metadata = extractMetadata(file);

        // 创建文档对象
        Document document = new Document();
        document.setId(UUID.randomUUID().toString());
        document.setFileName(fileName);
        document.setFileType(fileType);
        document.setContent(content);
        document.setFileSize(filesize);
//        DateTimeFormatter customFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        document.setCreatedAt(LocalDateTime.now().toString());

        // 转换元数据
//        Map<String, Object> metadataMap = new HashMap<>();
//        for (String name : metadata.names()) {
//            metadataMap.put(name, metadata.get(name));
//        }
        document.setMetadata(metadataMap);

        return document;
    }

    /**
     * 将文档保存到Elasticsearch
     *
     * @param document 文档对象
     * @return 索引响应
     * @throws Exception 索引异常
     */
    public IndexResponse saveDocument(Document document) throws Exception {
        IndexResponse response = elasticsearchClient.index(i -> i
                .index(INDEX_NAME)
                .id(document.getId())
                .document(document)
        );

        System.out.println("文档保存成功: " + response.result());
        return response;
    }

    /**
     * 批量处理文件并保存到Elasticsearch
     *
     * @param files 文件列表
     * @return 处理结果
     */
    public ProcessingResult processFiles(List<File> files) {
        ProcessingResult result = new ProcessingResult();

        try {
            // 确保索引存在
            createIndexIfNotExists();

            for (File file : files) {
                try {
                    if (file.exists() && file.isFile()) {

                        String fileType = tikaFileService.detectFileType(file);
                        // 检测文件类型
                        System.out.println("文件类型: " + fileType);
                        PDFParserConfig pdfConfig = null;
                        if (fileType.endsWith("/pdf")) {
                            pdfConfig = tikaFileService.createPDFConfig();
                        }

                        // 提取文本内容
                        TikaFileService.ParseResult fileParseResult = tikaFileService.parseFile(file, pdfConfig);
                        // 转换元数据
                        Map<String, Object> metadataMap = new HashMap<>();
                        for (String name : fileParseResult.getMetadata().names()) {
                            metadataMap.put(name, fileParseResult.getMetadata().get(name));
                        }
                        Document document = extractDocument(fileParseResult.getContent(), file.getName(), fileType, file.length(), metadataMap);
                        IndexResponse response = saveDocument(document);
                        result.addSuccess(file.getName(), response);
                    } else {
                        result.addFailure(file.getName(), "文件不存在或不是有效文件");
                    }
                } catch (Exception e) {
                    result.addFailure(file.getName(), e.getMessage());
                }
            }
        } catch (Exception e) {
            result.setErrorMessage("批量处理失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 搜索文档
     *
     * @param query 搜索查询
     * @return 搜索结果
     * @throws Exception 搜索异常
     */
    public List<Document> searchDocuments(String query) throws Exception {
        SearchResponse<Document> response = elasticsearchClient.search(s -> s
                        .index(INDEX_NAME)
                        .query(q -> q
                                .multiMatch(m -> m
                                        .query(query)
                                        .fields("content", "fileName", "metadata.*")
                                )
                        ),
                Document.class
        );

        return response.hits().hits().stream()
                .map(Hit::source)
                .collect(Collectors.toList());
    }
}
