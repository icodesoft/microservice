package com.icodesoft.searcher.service;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

@Service
public class QrCodeService {

    public byte[] generateQRCode(String text, int width, int height) throws Exception {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");  // 支持中文:ml-citation{ref="3,9" data="citationList"}
        hints.put(EncodeHintType.ERROR_CORRECTION, com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.H); // 30%容错率
        hints.put(EncodeHintType.MARGIN, 1); // 二维码边框空白宽度

        MultiFormatWriter writer = new MultiFormatWriter();
        BitMatrix matrix = writer.encode(text, BarcodeFormat.QR_CODE, width, height, hints);
        MatrixToImageConfig config = new MatrixToImageConfig(Color.decode("#FF0000").getRGB(), Color.decode("#FFFFFF").getRGB());

        BufferedImage bufferedImage = MatrixToImageWriter.toBufferedImage(matrix, config);
        // 生成彩色二维码
//        BufferedImage bufferedImage = toBufferedImage(matrix, Color.decode("#FF0000").getRGB(), 0xFFFFFFFF);
        // 添加Logo（如果存在）
        ClassPathResource resource = new ClassPathResource("test.png");
        File file = resource.getFile();
//        MultipartFile logo = ;
//        if (logo != null) {
        if (file.exists()) {
//            BufferedImage logoImage = ImageIO.read(logo.getInputStream());
            BufferedImage logoImage = ImageIO.read(file);
            bufferedImage = addLogo(bufferedImage, logoImage);
        }

        String format = "PNG";
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            if (!ImageIO.write(bufferedImage, format, out)) {
                throw new RuntimeException("Could not write an image of format " + format);
            }
//            MatrixToImageWriter.writeToStream(matrix, "PNG", out, config);
            return out.toByteArray();
        }
    }

    private BufferedImage toBufferedImage(BitMatrix matrix, int qrColor, int bgColor) {
        int width = matrix.getWidth();
        int height = matrix.getHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                image.setRGB(x, y, matrix.get(x, y) ? qrColor : bgColor);
            }
        }
        return image;
    }

    public BufferedImage addLogo(BufferedImage qrImage, BufferedImage logo) {
        Graphics2D graphics = qrImage.createGraphics();

        // 计算Logo位置（居中）
        int logoWidth = qrImage.getWidth() / 5;
        int logoHeight = qrImage.getHeight() / 5;
        int x = (qrImage.getWidth() - logoWidth) / 2;
        int y = (qrImage.getHeight() - logoHeight) / 2;

        // 绘制圆角Logo背景
        graphics.setComposite(AlphaComposite.SrcOver);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.drawImage(logo, x, y, logoWidth, logoHeight, null);

        graphics.dispose();
        return qrImage;
    }

    public String decodeQRCode(File qrCodeImage) throws Exception {
        BufferedImage image = ImageIO.read(qrCodeImage);
        LuminanceSource source = new BufferedImageLuminanceSource(image);
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

        Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        hints.put(DecodeHintType.CHARACTER_SET, "UTF-8");

        Result result = new MultiFormatReader().decode(bitmap, hints);
        return result.getText(); // 返回解析内容
    }
}

