package com.base.modules.wms.busi.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.BusiWhNozt;
import com.base.modules.wms.busi.entity.SXBusiStock;
import com.base.modules.wms.busi.service.IBusiWhNoztService;
import com.base.modules.wms.busi.service.ISXBusiStockService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * @Description: SX库存表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "制品仓库出荷状态信息表")
@RestController
@RequestMapping("/busi/BusiWhNozt")
@Slf4j
public class BusiWhNoztController extends BaseController<BusiWhNozt, IBusiWhNoztService> {

    @Autowired
    private IBusiWhNoztService iBusiWhNoztService;

    /**
     * 分页列表查询
     *
     * @param busiWhNozt
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表-分页列表查询")
    @ApiOperation(value = "库存表-分页列表查询", notes = "库存表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(BusiWhNozt busiWhNozt,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<BusiWhNozt> queryWrapper = QueryGenerator.initQueryWrapper(busiWhNozt, req.getParameterMap());
        Page<BusiWhNozt> page = new Page<BusiWhNozt>(pageNo, pageSize);
        IPage<BusiWhNozt> pageList = iBusiWhNoztService.page(page, queryWrapper);
        return Result.OK(pageList);
    }
}
