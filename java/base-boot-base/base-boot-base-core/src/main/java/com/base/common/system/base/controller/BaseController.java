package com.base.common.system.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.common.constant.CommonConstant;
import com.base.common.excel.myimport.MyExcelImportUtil;
import com.base.common.system.util.BeanUtils;
import com.base.common.system.util.VariableNameStringUtils;
import com.base.common.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.oConvertUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.base.mapper.BaseCommonMapper;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.entity.enmus.ExcelType;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Controller 基类（提供通用 CRUD、Excel 导入导出、权限、国际化支持）
 *
 * @author dangzhenghui@163.com
 * @date 2019-4-21
 */
@Slf4j
public class BaseController<T, S extends IService<T>> {

    @Autowired
    protected S service;

    @Autowired
    private BaseCommonMapper baseCommonMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Value("${base.path.upload}")
    private String upLoadPath;

    // -------------------------------------------------------------------------
    // Excel 导出
    // -------------------------------------------------------------------------
    protected ModelAndView exportXls(HttpServletRequest request, T object, Class<T> clazz, String title) {
        QueryWrapper<T> queryWrapper = QueryGenerator.initQueryWrapper(object, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        List<T> pageList = service.list(queryWrapper);
        List<T> exportList = filterSelectedData(request, pageList);

        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject("fileName", title);
        mv.addObject("clazz", clazz);

        ExportParams exportParams = new ExportParams(title + "报表", "导出人:" + sysUser.getRealname(), title);
        exportParams.setImageBasePath(upLoadPath);

        mv.addObject("params", exportParams);
        mv.addObject("dataList", exportList);
        return mv;
    }

    protected ModelAndView exportXls(HttpServletRequest request, T object, Class<T> clazz, String title, String exportFields) {
        ModelAndView mv = exportXls(request, object, clazz, title);
        mv.addObject("exportFields", exportFields);
        return mv;
    }

    // -------------------------------------------------------------------------
    // 多 Sheet 导出
    // -------------------------------------------------------------------------
    protected ModelAndView exportXlsSheet(HttpServletRequest request, T object, Class<T> clazz,
                                          String title, String exportFields, Integer pageNum) {
        QueryWrapper<T> queryWrapper = QueryGenerator.initQueryWrapper(object, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        int total = service.count(queryWrapper);
        int sheetCount = (int) Math.ceil((double) total / pageNum);

        List<Map<String, Object>> listMap = new ArrayList<>();
        for (int i = 1; i <= sheetCount; i++) {
            Page<T> page = new Page<>(i, pageNum);
            IPage<T> pageList = service.page(page, queryWrapper);
            List<T> records = pageList.getRecords();
            List<T> exportList = filterSelectedData(request, records);

            Map<String, Object> map = new HashMap<>();
            ExportParams exportParams = new ExportParams(title + "报表",
                    "导出人:" + sysUser.getRealname(),
                    title + i,
                    upLoadPath);
            exportParams.setType(ExcelType.XSSF);

            map.put("params", exportParams);
            map.put("clazz", clazz);
            map.put("dataList", exportList);
            listMap.add(map);
        }

        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject("fileName", title);
        mv.addObject("mapList", listMap);
        return mv;
    }

    // -------------------------------------------------------------------------
    // Excel 导入
    // -------------------------------------------------------------------------
    protected Result<?> importExcel(HttpServletRequest request, HttpServletResponse response, Class<T> clazz) {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();

        for (MultipartFile file : fileMap.values()) {
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);

            try {
                List<T> list = MyExcelImportUtil.importExcel(file.getInputStream(), clazz, params);
                list = redoImportData(list, clazz);

                long start = System.currentTimeMillis();
                service.saveBatch(list);
                log.info("批量导入耗时：{} 毫秒", (System.currentTimeMillis() - start));

                redisUtil.del(CommonConstant.REDIS_MULTILING_ALL);
                return Result.ok("导入成功！数据行数：" + list.size());

            } catch (Exception e) {
                log.error("导入失败", e);
                return Result.error("文件导入失败：" + e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    log.error("流关闭失败", e);
                }
            }
        }
        return Result.error("未获取到上传文件");
    }

    // -------------------------------------------------------------------------
    // 导入重复数据处理（更新/新增）
    // -------------------------------------------------------------------------
    private List<T> redoImportData(List<T> list, Class<T> clazz) {
        String dictValue = clazz.getName();
        List<Map<String, String>> mapList = baseCommonMapper.queryMapByCodeValue(
                CommonConstant.DICT_CODE_IMPORT, dictValue);

        if (CollectionUtils.isEmpty(mapList)) {
            return list;
        }

        List<T> insertList = new ArrayList<>();
        for (T t : list) {
            Map<String, Object> condition = getColumnAndValue(t, mapList);
            QueryWrapper<T> qw = new QueryWrapper<>();
            condition.forEach(qw::eq);

            T exist = service.getOne(qw, false);
            if (exist != null) {
                try {
                    BeanUtils.copyBeanNotNull2Bean(t, exist);
                    service.updateById(exist);
                } catch (Exception e) {
                    log.error("更新数据失败", e);
                }
            } else {
                insertList.add(t);
            }
        }
        return insertList;
    }

    private Map<String, Object> getColumnAndValue(T t, List<Map<String, String>> columns) {
        Map<String, Object> map = new HashMap<>();
        try {
            for (Map<String, String> colMap : columns) {
                String column = colMap.get("itemText");
                if (StringUtils.isBlank(column)) continue;

                String[] colArray = column.split(",");
                for (String col : colArray) {
                    String dbColumn = VariableNameStringUtils.humpToLowerLine(col);
                    Object value = BeanUtils.forceGetFieldValue(t, col);
                    map.put(dbColumn, value);
                }
            }
        } catch (Exception e) {
            log.error("获取字段值失败", e);
        }
        return map;
    }

    // -------------------------------------------------------------------------
    // 通用工具方法
    // -------------------------------------------------------------------------
    private List<T> filterSelectedData(HttpServletRequest request, List<T> sourceList) {
        String selections = request.getParameter("selections");
        if (oConvertUtils.isEmpty(selections)) {
            return sourceList;
        }

        List<String> selectionList = Arrays.asList(selections.split(","));
        return sourceList.stream()
                .filter(item -> selectionList.contains(getId(item)))
                .collect(Collectors.toList());
    }

    private String getId(T item) {
        try {
            return BeanUtils.forceGetFieldValue(item, "id").toString();
        } catch (Exception e) {
            log.error("获取ID失败", e);
            return null;
        }
    }

    protected void startPage() {
        Page<T> page = new Page<>(1, 10);
        IPage<T> iPage = service.page(page);
    }
}