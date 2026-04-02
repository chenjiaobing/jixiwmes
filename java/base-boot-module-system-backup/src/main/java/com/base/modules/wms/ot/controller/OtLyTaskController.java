package com.base.modules.wms.ot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.ot.entity.OtLyTask;
import com.base.modules.wms.ot.service.IOtLyTaskService;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.util.Assert;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 领用任务表
 * @Author: base-boot
 * @Date: 2022-04-05
 * @Version: V1.0
 */
@Api(tags = "领用任务表")
@RestController
@RequestMapping("/ot/otLyTask")
@Slf4j
public class OtLyTaskController extends BaseController<OtLyTask, IOtLyTaskService> {
    @Autowired
    private IOtLyTaskService otLyTaskService;
    @Autowired
    private WmsGenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBusiPlanService planService;
    @Autowired
    private IBusiTaskYikuService taskYikuService;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBusiDayPlanService dayPlanService;
    @Autowired
    private IBusiOmService omService;
    @Autowired
    private IBusiOmInfoService omInfoService;
    @Autowired
    private IBusiTaskImService taskImService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IBusiWorkService workService;
    @Autowired
    private IBusiWorkInfoService workInfoService;

    /**
     * 分页列表查询
     *
     * @param otLyTask
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "领用任务表-分页列表查询")
    @ApiOperation(value = "领用任务表-分页列表查询", notes = "领用任务表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(OtLyTask otLyTask,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<OtLyTask> queryWrapper = QueryGenerator.initQueryWrapper(otLyTask, req.getParameterMap());
        Page<OtLyTask> page = new Page<OtLyTask>(pageNo, pageSize);
        IPage<OtLyTask> pageList = otLyTaskService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param otLyTask
     * @return
     */
    @AutoLog(value = "领用任务表-添加")
    @ApiOperation(value = "领用任务表-添加", notes = "领用任务表-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody OtLyTask otLyTask) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        otLyTask.setReqUser(login.getWorkNo());
        otLyTask.setTaskType(otLyTask.getLyType());
        otLyTask.setReqUserName(login.getRealname());
        if (StringUtil.isNotEmpty(otLyTask.getReturnBinNo())) {
            BaseBin baseBin = binService.getByBinNoOrRfid(otLyTask.getReturnBinNo());
            if (baseBin == null) {
                return Result.error("C189(01):[ReturnBinNo:%s]仓位不存在",otLyTask.getReturnBinNo());
            }
        }
        try {
            String taskNo = generateCodeUtil.generateCode(TASK_TYPE_LY, BASE_DEFAULT_CODE_TYPE_10);
            otLyTask.setTaskNo(taskNo);
        } catch (Exception e) {
            e.printStackTrace();
        }
        otLyTask.setStatus(TASK_DAYPLAN_STATUS_WWC);
        otLyTaskService.save(otLyTask);
        planService.generatePlanByLy(otLyTask);
        if (TASK_TYPE_LL.equals(otLyTask.getLyType()) && otLyTask.getReturnSum() != null && otLyTask.getReturnSum().compareTo(BigDecimal.ZERO) > 0) {
            BusiTaskYiku yiku =  taskYikuService.generateTaskYiku(otLyTask);
        }
        return Result.OK(otLyTask);
    }

    /**
     * 编辑
     *
     * @param otLyTask
     * @return
     */
    @AutoLog(value = "领用任务表-编辑")
    @ApiOperation(value = "领用任务表-编辑", notes = "领用任务表-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody OtLyTask otLyTask) {
        otLyTaskService.updateById(otLyTask);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "领用任务表-通过id删除")
    @ApiOperation(value = "领用任务表-通过id删除", notes = "领用任务表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
//		otLyTaskService.removeById(id);
        OtLyTask otLyTask = otLyTaskService.getById(id);
        if (otLyTask == null) {
            return Result.error("C189(02):领用任务表,[id:%s]未找到对应数据",id);
        }
        String taskNo = otLyTask.getTaskNo();
        LambdaQueryWrapper<BusiDayPlan> qwDay = new LambdaQueryWrapper<>();
        qwDay.eq(BusiDayPlan::getPlanId,taskNo);
        BusiDayPlan dayPlan = dayPlanService.getOne(qwDay, false);
        Assert.notNull(dayPlan,"日计划信息不存在");
        LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
        qwOm.eq(BusiOm::getPlanId,taskNo);
        List<BusiOm> oms = omService.list(qwOm);
        Assert.notNull(oms,"出库信息不存在");
        List<BusiOmInfo> omInfos = new ArrayList<>();
        for (BusiOm om : oms) {
            String omNo = om.getOmNo();
            List<BusiOmInfo> list = omInfoService.selectByMainId(omNo);
            omInfos.addAll(list);
        }
        if (CollectionUtils.isEmpty(omInfos)){
            return Result.error("C189(03):领用任务表,出库详情不存在!");
        }
        List<String> omInfoLineItemNo = omInfos.stream().map(BusiOmInfo::getLineItemNo).collect(Collectors.toList());
        List<String> omNos = oms.stream().map(BusiOm::getOmNo).collect(Collectors.toList());
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.in(BusiTaskIm::getLinkNo,omNos);
        qwTaskIm.in(BusiTaskIm::getLinkLineItemNo,omInfoLineItemNo);
        qwTaskIm.gt(BusiTaskIm::getCompleteNum,0);
        int count = taskImService.count(qwTaskIm);
        if (count > 0) {
            // 发料任务已经执行过了，不允许取消
            return Result.error("C189(04):领用任务表,发料任务已执行不能取消!");
        }
        otLyTask.setStatus(TASK_DAYPLAN_STATUS_YQX);
        otLyTaskService.updateById(otLyTask);
        // 取消日计划；
        dayPlan.setStatus(TASK_DAYPLAN_STATUS_YQX);
        dayPlan.setClearNum(dayPlan.getNum());
        dayPlanService.updateById(dayPlan);
        LambdaUpdateWrapper<BusiOm> upOm = new LambdaUpdateWrapper<>();
        upOm.in(BusiOm::getOmNo,omNos);
        upOm.set(BusiOm::getStatus,TASK_DAYPLAN_STATUS_YQX);
        omService.update(upOm);
        for (BusiOmInfo omInfo : omInfos) {
            omInfo.setStatus(TASK_DAYPLAN_STATUS_YQX);
            omInfo.setClearNum(omInfo.getPlanNum());
            omInfoService.updateById(omInfo);
        }
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm1 = new LambdaQueryWrapper<>();
        qwTaskIm1.in(BusiTaskIm::getLinkNo,omNos);
        qwTaskIm1.in(BusiTaskIm::getLinkLineItemNo,omInfoLineItemNo);
        List<BusiTaskIm> list = taskImService.list(qwTaskIm1);
        // 取消发料任务
        LambdaUpdateWrapper<BusiTaskIm> uwTaskIm = new LambdaUpdateWrapper<>();
        uwTaskIm.in(BusiTaskIm::getLinkNo,omNos);
        uwTaskIm.in(BusiTaskIm::getLinkLineItemNo,omInfoLineItemNo);
        uwTaskIm.set(BusiTaskIm::getTaskStatus,TASK_STATUS_YWC);
        uwTaskIm.set(BusiTaskIm::getTaskNum,BigDecimal.ZERO);
        taskImService.update(uwTaskIm);
        for (BusiTaskIm taskIm : list) {
            // 取消占用库存
            if (StringUtils.isNotBlank(taskIm.getAttr4())) {
                stockService.cancelZyKu(taskIm.getAttr4());
            }
        }
        LambdaQueryWrapper<BusiWork> qwWork = new LambdaQueryWrapper<>();
        qwWork.eq(BusiWork::getLinkNo,taskNo);
        BusiWork work = workService.getOne(qwWork, false);
        if (work != null) {
            work.setStatus(TASK_DAYPLAN_STATUS_YQX);
            workService.updateById(work);
            String workNo = work.getWorkNo();
            List<BusiWorkInfo> workInfos = workInfoService.selectByMainId(workNo);
            for (BusiWorkInfo workInfo : workInfos) {
                workInfo.setClearNum(workInfo.getPlanNum());
                workInfoService.updateById(workInfo);
            }
        }
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "领用任务表-批量删除")
    @ApiOperation(value = "领用任务表-批量删除", notes = "领用任务表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.otLyTaskService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "领用任务表-通过id查询")
    @ApiOperation(value = "领用任务表-通过id查询", notes = "领用任务表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        OtLyTask otLyTask = otLyTaskService.getById(id);
        if (otLyTask == null) {
            return Result.error("C189(05):领用任务表,[id:%s]未找到对应数据",id);
        }
        return Result.OK(otLyTask);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param otLyTask
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OtLyTask otLyTask) {
        return super.exportXls(request, otLyTask, OtLyTask.class, "领用任务表");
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
        return super.importExcel(request, response, OtLyTask.class);
    }

}
