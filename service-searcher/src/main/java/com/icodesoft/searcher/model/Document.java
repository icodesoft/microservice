package com.icodesoft.searcher.model;

import java.time.LocalDateTime;
import java.util.Map;

public class Document {
    private String id;
    private String fileName;
    private String fileType;
    private String content;
    private long fileSize;
    private String createdAt;
    private Map<String, Object> metadata;
    
    // 构造函数
    public Document() {}
    
    public Document(String id, String fileName, String fileType, String content) {
        this.id = id;
        this.fileName = fileName;
        this.fileType = fileType;
        this.content = content;
//        DateTimeFormatter customFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        this.createdAt = LocalDateTime.now().toString();
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }
    
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    
    @Override
    public String toString() {
        return "Document{" +
                "id='" + id + '\'' +
                ", fileName='" + fileName + '\'' +
                ", fileType='" + fileType + '\'' +
                ", contentLength=" + (content != null ? content.length() : 0) +
                ", fileSize=" + fileSize +
                ", createdAt=" + createdAt +
                '}';
    }
}
