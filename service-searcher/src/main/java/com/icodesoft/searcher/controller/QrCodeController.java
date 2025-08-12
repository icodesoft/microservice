package com.icodesoft.searcher.controller;

import com.icodesoft.searcher.service.QrCodeService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.File;

@RestController
@RequestMapping("/api/qrcode")
public class QrCodeController {
    private final QrCodeService qrCodeService;

    public QrCodeController(QrCodeService qrCodeService) {
        this.qrCodeService = qrCodeService;
    }

    @GetMapping(produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] generateQRCode(@RequestParam String content,
                                 @RequestParam(defaultValue = "200") int width,
                                 @RequestParam(defaultValue = "200") int height) throws Exception {
        return qrCodeService.generateQRCode(content, width, height);
    }

    @GetMapping("/decode")
    public String decodeQRCode(@RequestParam String fileName) throws Exception {
        ClassPathResource resource = new ClassPathResource(fileName);
        File file = resource.getFile();
        return qrCodeService.decodeQRCode(file);
    }
}

