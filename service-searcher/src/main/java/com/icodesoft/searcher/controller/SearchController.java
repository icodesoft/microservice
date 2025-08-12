package com.icodesoft.searcher.controller;

import com.icodesoft.searcher.service.TikaFileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

@RestController
public class SearchController {
    private static final Logger logger = LoggerFactory.getLogger(SearchController.class);

    @Autowired
    private TikaFileService tikaService;

    @GetMapping("/test")
    public String test(@RequestParam String fileName) {
        try {
            ClassPathResource resource = new ClassPathResource(fileName);
            File file = resource.getFile();
            String fileType = this.tikaService.detectFileType(file);
            logger.info("fileType: " + fileType);
//            InputStream inputStream = Files.newInputStream(file.toPath());
            TikaFileService.ParseResult parseResult = this.tikaService.parseFile(file,null);
            logger.info("Result: " + parseResult);
            logger.info("File Metadata: " + parseResult.getMetadata());
            String fileText = parseResult.getContent();
            logger.info("File Content: " + fileText.substring(0, Math.min(100, fileText.length())));
            return "File Type: " + fileType + "\n" +
                    "File Content: " + fileText.substring(0, Math.min(100, fileText.length()));
        } catch (Exception e) {
            e.printStackTrace();
            return "File parse Error: " + e.getMessage();
        }
    }

    @PostMapping("/parse")
    public ResponseEntity<?> parseDocument(@RequestParam MultipartFile file) {
        try {
            return ResponseEntity.ok(
                    tikaService.parseFile(file.getResource().getFile(),null)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
