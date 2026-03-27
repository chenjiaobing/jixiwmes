package com.base.modules.demo.test.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.modules.demo.test.entity.BaseDemo;
import com.base.modules.demo.test.service.IBaseDemoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 单表示例控制器
 *
 * @author base-boot
 * @date 2018-12-29
 * @version V2.0
 */
@Slf4j
@Api(tags = "单表DEMO")
@RestController
@RequestMapping("/test/baseDemo")
public class BaseDemoController extends BaseController<BaseDemo, IBaseDemoService> {

    private final IBaseDemoService baseDemoService;
    private final RedisUtil redisUtil;

    public BaseDemoController(IBaseDemoService baseDemoService, RedisUtil redisUtil) {
        this.baseDemoService = baseDemoService;
        this.redisUtil = redisUtil;
    }

    /**
     * 分页列表查询
     */
    @ApiOperation(value = "获取Demo数据列表", notes = "获取所有Demo数据列表")
    @GetMapping("/list")
    @PermissionData(pageComponent = "base/BaseDemoList")
    public Result<?> list(BaseDemo baseDemo,
                          @RequestParam(defaultValue = "1") Integer pageNo,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          HttpServletRequest req) {
        QueryWrapper<BaseDemo> queryWrapper = QueryGenerator.initQueryWrapper(baseDemo, req.getParameterMap());
        Page<BaseDemo> page = new Page<>(pageNo, pageSize);
        IPage<BaseDemo> pageList = baseDemoService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 新增Demo
     */
    @PostMapping("/add")
    @AutoLog("添加测试DEMO")
    @ApiOperation(value = "添加DEMO", notes = "添加DEMO")
    public Result<?> add(@RequestBody BaseDemo baseDemo) {
        baseDemoService.save(baseDemo);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑Demo
     */
    @PutMapping("/edit")
    @ApiOperation(value = "编辑DEMO", notes = "编辑DEMO")
    @AutoLog(value = "编辑DEMO", operateType = CommonConstant.OPERATE_TYPE_3)
    public Result<?> edit(@RequestBody BaseDemo baseDemo) {
        baseDemoService.updateById(baseDemo);
        return Result.OK("更新成功！");
    }

    /**
     * 根据ID删除
     */
    @AutoLog("删除测试DEMO")
    @DeleteMapping("/delete")
    @ApiOperation(value = "通过ID删除DEMO", notes = "通过ID删除DEMO")
    public Result<?> delete(@RequestParam String id) {
        baseDemoService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/deleteBatch")
    @ApiOperation(value = "批量删除DEMO", notes = "批量删除DEMO")
    public Result<?> deleteBatch(@RequestParam String ids) {
        baseDemoService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/queryById")
    @ApiOperation(value = "通过ID查询DEMO", notes = "通过ID查询DEMO")
    public Result<?> queryById(@ApiParam(name = "id", value = "示例ID", required = true) @RequestParam String id) {
        BaseDemo baseDemo = baseDemoService.getById(id);
        return Result.OK(baseDemo);
    }

    /**
     * 导出Excel
     */
    @RequestMapping("/exportXls")
    @PermissionData(pageComponent = "base/BaseDemoList")
    public ModelAndView exportXls(HttpServletRequest request, BaseDemo baseDemo) {
        String exportFields = baseDemoService.getExportFields();
        return super.exportXlsSheet(request, baseDemo, BaseDemo.class, "单表模型", exportFields, 500);
    }

    /**
     * Excel导入
     */
    @PostMapping("/importExcel")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, BaseDemo.class);
    }

    // ==================== Redis 示例 ====================

    /**
     * Redis存储字符串
     */
    @GetMapping("/redisSet")
    public void redisSet() {
        redisUtil.set("name", "张三" + DateUtils.now());
    }

    /**
     * Redis获取字符串
     */
    @GetMapping("/redisGet")
    public String redisGet() {
        return (String) redisUtil.get("name");
    }

    /**
     * Redis存储对象
     */
    @GetMapping("/redisSetObj")
    public void redisSetObj() {
        BaseDemo p = new BaseDemo();
        p.setAge(10);
        p.setBirthday(new Date());
        p.setContent("hello");
        p.setName("张三");
        p.setSex("男");
        redisUtil.set("user-zdh", p);
    }

    /**
     * Redis获取对象
     */
    @GetMapping("/redisGetObj")
    public Object redisGetObj() {
        return redisUtil.get("user-zdh");
    }

    /**
     * 缓存查询Demo
     */
    @GetMapping("/redis/{id}")
    public BaseDemo redisGetBaseDemo(@PathVariable String id) {
        BaseDemo t = baseDemoService.getByIdCacheable(id);
        log.info(t.toString());
        return t;
    }

    // ==================== Freemarker 示例 ====================

    /**
     * Freemarker页面渲染
     */
    @RequestMapping("/html")
    public ModelAndView ftl(ModelAndView modelAndView) {
        modelAndView.setViewName("demo3");
        List<String> userList = new ArrayList<>();
        userList.add("admin");
        userList.add("user1");
        userList.add("user2");
        modelAndView.addObject("userList", userList);
        return modelAndView;
    }

    // ==================== 动态表单测试 ====================

    /**
     * 动态表单JSON接收
     */
    @PostMapping("/testOnlineAdd")
    public Result<?> testOnlineAdd(@RequestBody JSONObject json) {
        log.info(json.toJSONString());
        return Result.OK("添加成功！");
    }

    // ==================== 数据权限示例 ====================

    /**
     * MyBatisPlus 数据权限（编程式）
     */
    @GetMapping("/mpList")
    @PermissionData(pageComponent = "base/BaseDemoList")
    public Result<?> loadMpPermissionList(@RequestParam(defaultValue = "1") Integer pageNo,
                                          @RequestParam(defaultValue = "10") Integer pageSize) {
        QueryWrapper<BaseDemo> queryWrapper = new QueryWrapper<>();
        QueryGenerator.getRuleMap();
        Page<BaseDemo> page = new Page<>(pageNo, pageSize);
        IPage<BaseDemo> pageList = baseDemoService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * XML SQL 数据权限（编程式）
     */
    @GetMapping("/sqlList")
    @PermissionData(pageComponent = "base/BaseDemoList")
    public Result<?> loadSqlPermissionList(@RequestParam(defaultValue = "1") Integer pageNo,
                                           @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<BaseDemo> pageList = baseDemoService.queryListWithPermission(pageSize, pageNo);
        return Result.OK(pageList);
    }
}