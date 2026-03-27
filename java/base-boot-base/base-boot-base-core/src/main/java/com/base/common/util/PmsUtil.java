package com.base.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@Slf4j
@Component
public class PmsUtil {

    private static String uploadPath;

    @Value("${base.path.upload}")
    public void setUploadPath(String uploadPath) {
        PmsUtil.uploadPath = uploadPath;
    }

    public static String saveErrorTxtByList(List<String> msg, String name) {
        if (msg == null || msg.isEmpty() || oConvertUtils.isEmpty(name)) {
            log.warn("保存错误日志失败：参数为空");
            return null;
        }

        Date d = new Date();
        String dateDir = DateUtils.yyyyMMdd.get().format(d);
        String saveDir = "logs" + File.separator + dateDir + File.separator;
        String saveFullDir = uploadPath + File.separator + saveDir;

        File saveFile = new File(saveFullDir);
        if (!saveFile.exists()) {
            saveFile.mkdirs();
        }

        String timeRand = DateUtils.yyyymmddhhmmss.get().format(d) + (int) (Math.random() * 10000);
        String fileName = name + timeRand;
        String saveFilePath = saveFullDir + fileName + ".txt";

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(saveFilePath))) {
            for (String s : msg) {
                if (s.contains("_")) {
                    String[] arr = s.split("_");
                    bw.write("第" + arr[0] + "行:" + arr[1]);
                } else {
                    bw.write(s);
                }
                bw.write("\r\n");
            }
            bw.flush();
        } catch (IOException e) {
            log.error("excel导入生成错误日志文件异常:", e);
        }

        return saveDir + fileName + ".txt";
    }

}