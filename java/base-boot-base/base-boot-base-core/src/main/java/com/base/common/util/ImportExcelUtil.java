package com.base.common.util;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.SpringContextUtils;

import java.io.File;
import java.util.List;

/**
 * Excel 导入工具类
 * 提供导入结果返回、数据批量保存、错误信息处理等通用功能
 *
 * @author base-boot
 */
@Slf4j
public class ImportExcelUtil {

    /**
     * 封装 Excel 导入返回结果（带错误日志文件）
     *
     * @param errorLines    错误行数
     * @param successLines  成功行数
     * @param errorMessage  错误信息列表
     * @return 统一返回结果
     */
    public static Result<?> importReturnRes(int errorLines, int successLines, List<String> errorMessage) {
        // 全部导入成功
        if (errorLines == 0) {
            return Result.ok("共" + successLines + "行数据全部导入成功！");
        }

        // 部分失败，返回错误统计 + 日志文件
        JSONObject result = new JSONObject(5);
        int totalCount = successLines + errorLines;

        result.put("totalCount", totalCount);
        result.put("errorCount", errorLines);
        result.put("successCount", successLines);
        result.put("msg", "总上传行数：" + totalCount + "，已导入：" + successLines + "，错误：" + errorLines);

        // 保存错误日志
        String fileUrl;
        fileUrl = PmsUtil.saveErrorTxtByList(errorMessage, "userImportExcelErrorLog");
        String fileName = fileUrl.substring(fileUrl.lastIndexOf(File.separator) + 1);
        result.put("fileUrl", "/sys/common/static/" + fileUrl);
        result.put("fileName", fileName);

        Result<?> res = Result.ok(String.valueOf(result));
        res.setCode(201);
        res.setMessage("文件导入完成，存在错误数据！");
        return res;
    }

    /**
     * 批量导入数据保存（自动捕获重复索引异常）
     */
    @SuppressWarnings("unchecked")
    public static List<String> importDateSave(List<?> list, Class<?> serviceClass, List<String> errorMessage, String errorFlag) {
        IService<Object> service = (IService<Object>) SpringContextUtils.getBean(serviceClass);

        for (int i = 0; i < list.size(); i++) {
            try {
                boolean saveSuccess = service.save(list.get(i));
                if (!saveSuccess) {
                    throw new Exception(errorFlag);
                }
            } catch (Exception e) {
                addImportErrorMessage(errorMessage, i, e);
            }
        }
        return errorMessage;
    }

    /**
     * 单条数据导入保存（自动捕获重复索引异常）
     */
    @SuppressWarnings("unchecked")
    public static List<String> importDateSaveOne(Object obj, Class<?> serviceClass, List<String> errorMessage, int i, String errorFlag) {
        IService<Object> service = (IService<Object>) SpringContextUtils.getBean(serviceClass);

        try {
            boolean saveSuccess = service.save(obj);
            if (!saveSuccess) {
                throw new Exception(errorFlag);
            }
        } catch (Exception e) {
            addImportErrorMessage(errorMessage, i, e);
        }
        return errorMessage;
    }

    /**
     * 统一提取：添加导入错误信息（公共逻辑抽取）
     */
    private static void addImportErrorMessage(List<String> errorMessage, int index, Exception e) {
        int lineNumber = index + 1;
        String msg = e.getMessage() == null ? "" : e.getMessage().toLowerCase();

        // 根据数据库唯一索引判断错误
        if (msg.contains(CommonConstant.SQL_INDEX_UNIQ_SYS_ROLE_CODE)) {
            errorMessage.add("第 " + lineNumber + " 行：角色编码已存在，忽略导入");
        } else if (msg.contains(CommonConstant.SQL_INDEX_UNIQ_JOB_CLASS_NAME)) {
            errorMessage.add("第 " + lineNumber + " 行：任务类名已存在，忽略导入");
        } else if (msg.contains(CommonConstant.SQL_INDEX_UNIQ_CODE)) {
            errorMessage.add("第 " + lineNumber + " 行：职务编码已存在，忽略导入");
        } else if (msg.contains(CommonConstant.SQL_INDEX_UNIQ_DEPART_ORG_CODE)) {
            errorMessage.add("第 " + lineNumber + " 行：部门编码已存在，忽略导入");
        } else {
            errorMessage.add("第 " + lineNumber + " 行：未知错误，忽略导入");
            log.error("Excel导入数据异常", e);
        }
    }

    public static Result<?> imporReturnRes(int errorLines, int successLines, List<String> errorMessage) {
        return ImportExcelUtil.importReturnRes(errorLines, successLines, errorMessage);
    }
}