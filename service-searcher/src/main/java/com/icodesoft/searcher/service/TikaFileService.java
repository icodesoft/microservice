package com.icodesoft.searcher.service;

import org.apache.tika.Tika;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.ocr.TesseractOCRConfig;
import org.apache.tika.parser.pdf.PDFParserConfig;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

@Service
public class TikaFileService {

    private final Tika tika;
    private final AutoDetectParser parser;

    public TikaFileService(Tika tika, AutoDetectParser parser) {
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
     * 提取文件文本内容（带大小限制）
     *
     * @param file      文件
     * @param maxLength 最大字符数
     * @return 文本内容
     * @throws Exception 解析异常
     */
    public String extractText(File file, Metadata metadata, int maxLength) throws Exception {
        try (InputStream stream = Files.newInputStream(file.toPath())) {
            return tika.parseToString(stream, metadata, maxLength);
        }
    }

    /**
     * 创建适合PDF解析的配置
     * @return PDF解析配置
     */
    public PDFParserConfig createPDFConfig() {
        PDFParserConfig config = new PDFParserConfig();

        // 基本配置
        config.setExtractInlineImages(true); // 减少解析错误
        config.setExtractUniqueInlineImagesOnly(true);

        // 文本提取配置
        config.setEnableAutoSpace(true);
        config.setSuppressDuplicateOverlappingText(true);

//        // 关键：启用OCR以识别图像中的中文
//        config.setOcrStrategy(PDFParserConfig.OCR_STRATEGY.OCR_AND_TEXT_EXTRACTION); // 启用OCR
         // 或者使用：仅在文本提取失败时使用OCR
         config.setOcrStrategy(PDFParserConfig.OCR_STRATEGY.AUTO);

        config.setCatchIntermediateIOExceptions(true); // 捕获中间IO异常

        // 内存优化
        config.setMaxMainMemoryBytes(1024 * 1024 * 100); // 100MB

        return config;
    }

    /**
     * 创建支持中文的OCR配置
     * @return TesseractOCR配置
     */
    public TesseractOCRConfig createOCRConfig() {
        TesseractOCRConfig config = new TesseractOCRConfig();

        // 设置语言包（确保这些语言包已安装）
        config.setLanguage("chi_sim+eng"); // 简体中文+英文

        // 可选：添加更多配置
        config.setPageSegMode("1"); // 自动页面分割
        config.setTimeoutSeconds(300); // 增加超时时间（秒）

        // 设置DPI（根据PDF质量调整）
        config.setDensity(300); // 提高OCR精度

        return config;
    }

    /**
     * 获取文本内容和元数据
     *
     * @param file 文件
     * @return 解析结果
     * @throws Exception 解析异常
     */
    public ParseResult parseFile(File file, PDFParserConfig pdfConfig) throws Exception {
//        System.setProperty("TESSDATA_PREFIX", "/usr/local/share/tessdata");
//        System.setProperty("tika.ocr.language", "chi_sim+eng");
        checkTesseractSetup();
        String fileType = this.detectFileType(file);
        Metadata metadata = new Metadata();
        BodyContentHandler handler = new BodyContentHandler(-1);
        ParseContext context = new ParseContext();
        if (fileType.startsWith("image/")) {
            // 设置Tesseract OCR配置
            TesseractOCRConfig ocrConfig = createOCRConfig();
            context.set(TesseractOCRConfig.class, ocrConfig);
        }


        if (fileType.startsWith("application/pdf")) {
            // 创建PDF解析配置
            PDFParserConfig config = pdfConfig != null ? pdfConfig : createPDFConfig();
            context.set(PDFParserConfig.class, config);
        }

//        if (pdfConfig != null) {
//            context.set(PDFParserConfig.class, pdfConfig);
//        }

        try (InputStream stream = Files.newInputStream(file.toPath())) {
            parser.parse(stream, handler, metadata, context);
        }

        return new ParseResult(handler.toString(), metadata, true);
    }

    /**
     * 检查Tesseract配置
     */
    public void checkTesseractSetup() {
        try {
            // 检查Tesseract是否可用
//            TesseractOCRConfig config = new TesseractOCRConfig();
//            boolean isAvailable = config. != null &&
//                    new File(config.getTesseractPath()).exists();

//            System.out.println("Tesseract available: " + isAvailable);
            System.out.println("TESSDATA_PREFIX: " + System.getProperty("TESSDATA_PREFIX"));
            System.out.println("Languages: chi_sim+eng");

            // 检查语言包是否存在
            String tessdataPath = System.getProperty("TESSDATA_PREFIX", "/usr/local/share/tessdata");
            File chiSimTraineddata = new File(tessdataPath, "chi_sim.traineddata");
            File engTraineddata = new File(tessdataPath, "eng.traineddata");

            System.out.println("chi_sim.traineddata exists: " + chiSimTraineddata.exists());
            System.out.println("eng.traineddata exists: " + engTraineddata.exists());

        } catch (Exception e) {
            e.printStackTrace();
        }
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
