package com.base.common.util;

import org.krysalis.barcode4j.HumanReadablePlacement;
import org.krysalis.barcode4j.impl.code128.Code128Bean;
import org.krysalis.barcode4j.output.bitmap.BitmapCanvasProvider;
import org.krysalis.barcode4j.tools.UnitConv;
import org.springframework.util.StringUtils;

import java.awt.image.BufferedImage;
import java.io.*;

/**
 * 条形码生成工具类（Code128 格式）
 * 支持生成文件、字节数组、输入流、输出流
 *
 * @author base-boot
 */
public class BarcodeUtil {

    /**
     * 生成条形码文件
     *
     * @param msg  条形码内容
     * @param path 文件保存路径
     * @return 生成的文件
     */
    public static File generateFile(String msg, String path) {
        File file = new File(path);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            generate(msg, fos);
        } catch (FileNotFoundException e) {
            throw new RuntimeException("文件未找到", e);
        } catch (IOException e) {
            throw new RuntimeException("生成条形码失败", e);
        }
        return file;
    }

    /**
     * 生成条形码字节数组
     *
     * @param msg 条形码内容
     * @return byte[]
     */
    public static byte[] generate(String msg) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            generate(msg, baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("生成条形码失败", e);
        }
    }

    /**
     * 生成条形码到输出流
     *
     * @param msg 条形码内容
     * @param ous 输出流
     */
    public static void generate(String msg, OutputStream ous) {
        if (StringUtils.isEmpty(msg) || ous == null) {
            return;
        }

        // 使用 Code128 编码
        Code128Bean bean = new Code128Bean();

        // 分辨率
        final int dpi = 250;
        // 模块宽度
        final double moduleWidth = UnitConv.in2mm(2.0f / dpi);

        // 配置
        bean.setModuleWidth(moduleWidth);
        bean.setHeight(10f);
        bean.doQuietZone(false);
        // 不显示文本
        bean.setMsgPosition(HumanReadablePlacement.HRP_NONE);

        String format = "image/png";
        try {
            BitmapCanvasProvider canvas = new BitmapCanvasProvider(
                    ous, format, dpi, BufferedImage.TYPE_BYTE_BINARY, false, 0);
            bean.generateBarcode(canvas, msg);
            canvas.finish();
        } catch (IOException e) {
            throw new RuntimeException("条形码生成失败", e);
        }
    }

    /**
     * 生成条形码并返回输入流
     *
     * @param msg 条形码内容
     * @return ByteArrayInputStream
     */
    public static ByteArrayInputStream generateToStream(String msg) {
        byte[] data = generate(msg);
        return new ByteArrayInputStream(data);
    }

    /**
     * 测试方法
     */
    public static void main(String[] args) {
        String msg = "123456789asdfxXW12";
        String path = "D:/barcode.png";
        generateFile(msg, path);
    }
}