package com.base.common.util;

import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

public class QRcodeUtil {

    private static final String CHARSET = "utf-8";
    private static final String FORMAT_NAME = "JPG";
    private static final int QRCODE_SIZE = 200;
    private static final int LOGO_WIDTH = 60;
    private static final int LOGO_HEIGHT = 60;

    private QRcodeUtil() {
    }

    /**
     * 生成二维码
     */
    public static BufferedImage createImage(String content) throws WriterException {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.CHARACTER_SET, CHARSET);
        hints.put(EncodeHintType.MARGIN, 1);

        BitMatrix bitMatrix = new MultiFormatWriter().encode(
                content, BarcodeFormat.QR_CODE, QRCODE_SIZE, QRCODE_SIZE, hints);

        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }

    /**
     * 插入LOGO
     */
    private static void insertImage(BufferedImage source, InputStream logo, boolean needCompress) {
        if (logo == null) {
            return;
        }
        try {
            Image src = ImageIO.read(logo);
            int width = src.getWidth(null);
            int height = src.getHeight(null);

            if (needCompress) {
                width = Math.min(width, LOGO_WIDTH);
                height = Math.min(height, LOGO_HEIGHT);

                Image scaled = src.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                BufferedImage tag = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
                Graphics g = tag.getGraphics();
                g.drawImage(scaled, 0, 0, null);
                g.dispose();
                src = scaled;
            }

            Graphics2D graph = source.createGraphics();
            int x = (QRCODE_SIZE - width) / 2;
            int y = (QRCODE_SIZE - height) / 2;
            graph.drawImage(src, x, y, width, height, null);

            Shape shape = new RoundRectangle2D.Float(x, y, width, width, 6, 6);
            graph.setStroke(new BasicStroke(3f));
            graph.draw(shape);
            graph.dispose();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== 生成二维码（简化重载，无冗余） ====================
    public static void encode(String content, OutputStream output) throws Exception {
        BufferedImage image = createImage(content);
        ImageIO.write(image, FORMAT_NAME, output);
    }

    public static void encode(String content, String outPath) throws Exception {
        try (FileOutputStream out = new FileOutputStream(outPath)) {
            encode(content, out);
        }
    }

    // ==================== 解析二维码 ====================
    public static String decode(InputStream input) throws Exception {
        BufferedImage image = ImageIO.read(input);
        if (image == null) {
            return null;
        }

        BufferedImageLuminanceSource source = new BufferedImageLuminanceSource(image);
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

        Map<DecodeHintType, Object> hints = new HashMap<>();
        hints.put(DecodeHintType.CHARACTER_SET, CHARSET);

        Result result = new MultiFormatReader().decode(bitmap, hints);
        return result.getText();
    }

    public static String decode(String path) throws Exception {
        try (FileInputStream in = new FileInputStream(path)) {
            return decode(in);
        }
    }

    // ==================== 内部 luminance 源 ====================
    private static class BufferedImageLuminanceSource extends LuminanceSource {
        private final BufferedImage image;
        private final int left;
        private final int top;

        public BufferedImageLuminanceSource(BufferedImage image) {
            this(image, 0, 0, image.getWidth(), image.getHeight());
        }

        public BufferedImageLuminanceSource(BufferedImage image, int left, int top, int width, int height) {
            super(width, height);
            this.image = image;
            this.left = left;
            this.top = top;
        }

        @Override
        public byte[] getRow(int y, byte[] row) {
            if (y < 0 || y >= getHeight()) {
                throw new IllegalArgumentException("Requested row is outside the image: " + y);
            }
            int width = getWidth();
            if (row == null || row.length < width) {
                row = new byte[width];
            }
            image.getRaster().getDataElements(left, top + y, width, 1, row);
            return row;
        }

        @Override
        public byte[] getMatrix() {
            int width = getWidth();
            int height = getHeight();
            byte[] matrix = new byte[width * height];
            image.getRaster().getDataElements(left, top, width, height, matrix);
            return matrix;
        }

        @Override
        public boolean isCropSupported() {
            return true;
        }

        @Override
        public LuminanceSource crop(int left, int top, int width, int height) {
            return new BufferedImageLuminanceSource(image, this.left + left, this.top + top, width, height);
        }

        @Override
        public boolean isRotateSupported() {
            return true;
        }

        @Override
        public LuminanceSource rotateCounterClockwise() {
            return this;
        }
    }

    // TEST
    public static void main(String[] args) throws Exception {
        QRcodeUtil.encode("http://baike.xsoftlab.net/view/1114.html", "D:/abc/qr/1.jpg");
        String data = QRcodeUtil.decode("D:/abc/qr/1.jpg");
        System.out.println(data);
    }
}