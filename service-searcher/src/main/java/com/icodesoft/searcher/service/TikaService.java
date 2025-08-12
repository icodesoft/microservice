package com.icodesoft.searcher.service;

import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import org.apache.tika.Tika;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;

@Service
public class TikaService {

    private final Tika tika;
    private final AutoDetectParser parser;

    public TikaService(Tika tika, AutoDetectParser parser) {
        this.tika = tika;
        this.parser = parser;
    }

    /**
     * 检测文件类型
     *
     * @param file 文件
     * @return 文件MIME类型
     * @throws IOException IO异常
     */
    public String detectFileType(File file) throws IOException {
        return tika.detect(file);
    }

    /**
     * 检测文件类型（通过文件名）
     *
     * @param fileName 文件名
     * @return 文件MIME类型
     */
    public String detectFileType(String fileName) {
        return tika.detect(fileName);
    }

    /**
     * 提取文件文本内容
     *
     * @param file 文件
     * @return 文本内容
     * @throws Exception 解析异常
     */
    public String extractText(File file) throws Exception {
        String content = tika.parseToString(file);
        return content;
    }

    /**
     * 获取文本内容和元数据
     *
     * @param file 文件
     * @return 解析结果
     * @throws Exception 解析异常
     */
    public ParseResult parseFile(InputStream stream) throws Exception {
        Metadata metadata = new Metadata();
        BodyContentHandler handler = new BodyContentHandler(-1);
        ParseContext context = new ParseContext();

//        try (InputStream stream = Files.newInputStream(file.toPath())) {
        try (InputStream inputStream = stream) {
            parser.parse(inputStream, handler, metadata, context);
        }

        return new ParseResult(handler.toString(), metadata, true);
    }

    /**
     * 解析结果封装类
     */
    public static class ParseResult {
        private final String content;
        private final Metadata metadata;
        private final boolean isComplete;

        public ParseResult(String content, Metadata metadata, boolean isComplete) {
            this.content = content;
            this.metadata = metadata;
            this.isComplete = isComplete;
        }

        public String getContent() { return content; }
        public Metadata getMetadata() { return metadata; }
        public boolean isComplete() { return isComplete; }

        @Override
        public String toString() {
            return "ParseResult{contentLength=" + (content != null ? content.length() : 0) +
                    ", metadataCount=" + metadata.size() + ", isComplete=" + isComplete + "}";
        }
    }
}
