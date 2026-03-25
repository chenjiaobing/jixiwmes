package com.base.modules.base;

import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.RedisKeyConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.wms.busi.entity.BusiScanLogTwoImport;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiStockFreeze;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import com.base.modules.jeewl.entity.BaseInterExp;
import com.base.modules.jeewl.service.IBaseInterExpService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

/**
 * @Description: 国际化翻译表
 * @Author: jeecg-boot
 * @Date: 2024-05-13
 * @Version: V1.0
 */
@Api(tags = "国际化翻译表")
@RestController
@RequestMapping("/jeewl/baseInterExp")
@Slf4j
public class BaseInterExpController extends BaseController<BaseInterExp, IBaseInterExpService> {
    @Autowired
    private IBaseInterExpService baseInterExpService;
    @Autowired
    private RedisUtil redisUtil;

    /**
     * 分页列表查询
     *
     * @param baseInterExp
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "国际化翻译表-分页列表查询")
    @ApiOperation(value = "国际化翻译表-分页列表查询", notes = "国际化翻译表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(BaseInterExp baseInterExp,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<BaseInterExp> queryWrapper = QueryGenerator.initQueryWrapper(baseInterExp, req.getParameterMap());
        Page<BaseInterExp> page = new Page<BaseInterExp>(pageNo, pageSize);
        IPage<BaseInterExp> pageList = baseInterExpService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param baseInterExp
     * @return
     */
    @AutoLog(value = "国际化翻译表-添加")
    @ApiOperation(value = "国际化翻译表-添加", notes = "国际化翻译表-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody BaseInterExp baseInterExp) {
        baseInterExpService.save(baseInterExp);
        this.reloadInterRedis();
        return Result.OK("添加成功！");
    }

    private void reloadInterRedis() {
        QueryWrapper<BaseInterExp> w1 = new QueryWrapper<>();
        w1.orderByDesc("len(cn_msg)");
        List<BaseInterExp> list = baseInterExpService.list(w1);
        List<String> cnlist = new ArrayList<>();
        Map<String, Map<String, Object>> expmap = new HashMap<>();
        List<String> lanlist = new ArrayList<>();
        for (BaseInterExp exp : list) {
            if (cnlist.contains(exp.getCnMsg())) {
                continue;
            }
            cnlist.add(exp.getCnMsg());
            if (StringUtil.isNotEmpty(exp.getLan1()) && StringUtil.isNotEmpty(exp.getExp1())) {
                if (!lanlist.contains(exp.getLan1())) {
                    lanlist.add(exp.getLan1());
                }
                Map<String, Object> mymap = new HashMap<>();
                String key = exp.getLan1() + ":" + exp.getCnMsg();
                if (expmap.containsKey(exp.getLan1())) {
                    mymap = expmap.get(exp.getLan1());
                }
                mymap.put(key, exp.getExp1());
                expmap.put(exp.getLan1(), mymap);
            }

            if (StringUtil.isNotEmpty(exp.getLan2()) && StringUtil.isNotEmpty(exp.getExp2())) {
                if (!lanlist.contains(exp.getLan2())) {
                    lanlist.add(exp.getLan2());
                }
                Map<String, Object> mymap = new HashMap<>();
                String key = exp.getLan2() + ":" + exp.getCnMsg();
                if (expmap.containsKey(exp.getLan2())) {
                    mymap = expmap.get(exp.getLan2());
                }
                mymap.put(key, exp.getExp2());
                expmap.put(exp.getLan2(), mymap);
            }

            if (StringUtil.isNotEmpty(exp.getLan3()) && StringUtil.isNotEmpty(exp.getExp3())) {
                if (!lanlist.contains(exp.getLan3())) {
                    lanlist.add(exp.getLan3());
                }
                Map<String, Object> mymap = new HashMap<>();
                String key = exp.getLan3() + ":" + exp.getCnMsg();
                if (expmap.containsKey(exp.getLan3())) {
                    mymap = expmap.get(exp.getLan3());
                }
                mymap.put(key, exp.getExp3());
                expmap.put(exp.getLan3(), mymap);
            }

            if (StringUtil.isNotEmpty(exp.getLan4()) && StringUtil.isNotEmpty(exp.getExp4())) {
                if (!lanlist.contains(exp.getLan4())) {
                    lanlist.add(exp.getLan4());
                }
                Map<String, Object> mymap = new HashMap<>();
                String key = exp.getLan4() + ":" + exp.getCnMsg();
                if (expmap.containsKey(exp.getLan4())) {
                    mymap = expmap.get(exp.getLan4());
                }
                mymap.put(key, exp.getExp4());
                expmap.put(exp.getLan4(), mymap);
            }
        }
        for (String lan : lanlist) {
            redisUtil.del(RedisKeyConstant.INTER_EXP_PREFIX + lan);
        }
        //设置redis
        redisUtil.del(RedisKeyConstant.INTER_PREFIX);
        redisUtil.lSet(RedisKeyConstant.INTER_PREFIX, cnlist);
        for (Map.Entry<String, Map<String, Object>> entry : expmap.entrySet()) {
            String key = entry.getKey();
            Map<String, Object> values = entry.getValue();
            if (values != null && values.size() > 0) {
                redisUtil.hmset(RedisKeyConstant.INTER_EXP_PREFIX + key, values);
            }
        }
    }

    /**
     * 编辑
     *
     * @param baseInterExp
     * @return
     */
    @AutoLog(value = "国际化翻译表-编辑")
    @ApiOperation(value = "国际化翻译表-编辑", notes = "国际化翻译表-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody BaseInterExp baseInterExp) {
        baseInterExpService.updateById(baseInterExp);
        this.reloadInterRedis();
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "国际化翻译表-通过id删除")
    @ApiOperation(value = "国际化翻译表-通过id删除", notes = "国际化翻译表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        baseInterExpService.removeById(id);
        this.reloadInterRedis();
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "国际化翻译表-批量删除")
    @ApiOperation(value = "国际化翻译表-批量删除", notes = "国际化翻译表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.baseInterExpService.removeByIds(Arrays.asList(ids.split(",")));
        this.reloadInterRedis();
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "国际化翻译表-通过id查询")
    @ApiOperation(value = "国际化翻译表-通过id查询", notes = "国际化翻译表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        BaseInterExp baseInterExp = baseInterExpService.getById(id);
        if (baseInterExp == null) {
            return Result.error("C008(01):未找到对应数据");
        }
        return Result.OK(baseInterExp);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param baseInterExp
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseInterExp baseInterExp) {
        return super.exportXls(request, baseInterExp, BaseInterExp.class, "国际化翻译表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
		Result<?> res = super.importExcel(request, response, BaseInterExp.class);
		if(res.isSuccess()){
			this.reloadInterRedis();
		}
		return res;
    }

}
