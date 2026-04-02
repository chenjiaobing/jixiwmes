package com.base.modules.Hl.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.Hl.entity.Bslchannel;
import com.base.modules.Hl.entity.VHlKqkc;
import com.base.modules.Hl.service.BslchannelService;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseGoodsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Api(tags = "倍速链通道")
@RestController
@RequestMapping("/Hl/bslchannel")
@Slf4j
public class BslchannelController {

    @Autowired
    private BslchannelService bslchannelService;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    /**
     * 分页列表查询
     *
     * @param bslchannel
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "bslchannel-分页列表查询")
    @ApiOperation(value = "bslchannel-分页列表查询", notes = "bslchannel-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(Bslchannel bslchannel,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<Bslchannel> queryWrapper = QueryGenerator.initQueryWrapper(bslchannel, req.getParameterMap());
        Page<Bslchannel> page = new Page<Bslchannel>(pageNo, pageSize);
        IPage<Bslchannel> pageList = bslchannelService.page(page, queryWrapper);
        for (Bslchannel record : pageList.getRecords()) {
            if (StringUtil.isEmpty(record.getProductcode())){
                continue;
            }
            BaseGoods goods = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, record.getProductcode()).one();
            //件数
            BigDecimal bigDecimal = new BigDecimal(StringUtil.isNotEmpty(record.getQuantity()) ? record.getQuantity() : 0);
            //自然件条数
            BigDecimal mtrrateqty = new BigDecimal(StringUtil.isNotEmpty(goods.getMtrrateqty()) ? goods.getMtrrateqty() : "0");
            BigDecimal multiply = bigDecimal.multiply(mtrrateqty);

            //条数(STOCK_NUM)*条支比例(T_SIZE)/件支比例(J_SIZE)=件数
            //条数sc create Redis binPath= "D:\RedisStart\start_redis.bat"
            BigDecimal stockNum = multiply;
            //条支比例
            BigDecimal tSize = new BigDecimal(goods.getTSize());
            //件支比例
            BigDecimal jSize = new BigDecimal(goods.getJSize());
            //万支支比例
            BigDecimal wSize = new BigDecimal(goods.getWSize());

            //条数*条支比例/万支支比例=万支数
            BigDecimal wStockNum = stockNum.multiply(tSize).divide(wSize, 6, RoundingMode.UP);
            record.setWStockNum(wStockNum);
            record.setStockNum(stockNum);
        }
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param bslchannel
     * @return
     */
    @AutoLog(value = "倍速链通道-添加")
    @ApiOperation(value = "倍速链通道-添加", notes = "倍速链通道-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody Bslchannel bslchannel) {
        bslchannelService.saveOrUpdate(bslchannel);
        return Result.OK("添加成功！");
    }


    /**
     * 编辑
     *
     * @param bslchannel
     * @return
     */
    @AutoLog(value = "倍速链通道-编辑")
    @ApiOperation(value = "倍速链通道-编辑", notes = "倍速链通道-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody Bslchannel bslchannel) {
        System.out.println("bslchannel = " + bslchannel);
        bslchannelService.updateById(bslchannel);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "倍速链通道-通过id查询")
    @ApiOperation(value = "倍速链通道-通过id查询", notes = "倍速链通道-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        Bslchannel bslchannel = bslchannelService.getById(id);
        if (bslchannel == null) {
            return Result.error("C011(01):未找到对应数据");
        }
        return Result.OK(bslchannel);
    }


    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "倍速链通道-通过id删除")
    @ApiOperation(value = "倍速链通道-通过id删除", notes = "倍速链通道-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        bslchannelService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "倍速链通道-批量删除")
    @ApiOperation(value = "倍速链通道-批量删除", notes = "倍速链通道-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.bslchannelService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Bslchannel bslchannel) {
        // Step.1 组装查询条件查询数据
        QueryWrapper<Bslchannel> queryWrapper = QueryGenerator.initQueryWrapper(bslchannel, request.getParameterMap());
        //Step.2 获取导出数据
        List<Bslchannel> queryList = bslchannelService.list(queryWrapper);
        for (Bslchannel record : queryList) {
            if (StringUtil.isEmpty(record.getProductcode())){
                continue;
            }
            BaseGoods goods = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, record.getProductcode()).one();
            //件数
            BigDecimal bigDecimal = new BigDecimal(StringUtil.isNotEmpty(record.getQuantity()) ? record.getQuantity() : 0);
            //自然件条数
            BigDecimal mtrrateqty = new BigDecimal(StringUtil.isNotEmpty(goods.getMtrrateqty()) ? goods.getMtrrateqty() : "0");
            BigDecimal multiply = bigDecimal.multiply(mtrrateqty);

            //条数(STOCK_NUM)*条支比例(T_SIZE)/件支比例(J_SIZE)=件数
            //条数sc create Redis binPath= "D:\RedisStart\start_redis.bat"
            BigDecimal stockNum = multiply;
            //条支比例
            BigDecimal tSize = new BigDecimal(goods.getTSize());
            //件支比例
            BigDecimal jSize = new BigDecimal(goods.getJSize());
            //万支支比例
            BigDecimal wSize = new BigDecimal(goods.getWSize());

            //条数*条支比例/万支支比例=万支数
            BigDecimal wStockNum = stockNum.multiply(tSize).divide(wSize);
            record.setWStockNum(wStockNum);
            record.setStockNum(stockNum);
        }
        List<Bslchannel> pageList = queryList;
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "倍速链库存");
        mv.addObject(NormalExcelConstants.CLASS, Bslchannel.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("倍速链库存", "导出人:"+"管理员", "倍速链库存"));
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }
}
