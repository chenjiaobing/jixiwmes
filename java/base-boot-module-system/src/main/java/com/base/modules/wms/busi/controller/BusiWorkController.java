package com.base.modules.wms.busi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.feign.LwDocumentExt;
import com.base.modules.feign.LwDocumentExtpage;
import com.base.modules.feign.LwDocumentItem;
import com.base.modules.lwwms.pdaapi.LWWmsCheckUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseGoodsSupplyService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.BusiImBoxMapper;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.vo.BusiWorkPage;
import com.base.modules.wms.busi.vo.BusiWorkkouliaoPage;
import com.base.modules.wms.busi.webapi.entity.ApiPostPage;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.service.IConfWhPickService;
import com.base.modules.wms.importpage.BusiWorkVo;
import com.base.modules.wms.util.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Synchronized;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;
import static com.base.common.util.lwutil.constant.ReqTypeConstant.REQ_TYPE_PLD;
import static com.base.common.util.lwutil.constant.ReqTypeConstant.REQ_TYPE_SGTLD;

/**
 * @Description: 加工主表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "加工主表")
@RestController
@RequestMapping("/busi/busiWork")
@Slf4j
public class BusiWorkController {
    @Autowired
    private ISysDictService dictService;
    @Autowired
    private IBusiWorkService busiWorkService;
    @Autowired
    private IBusiWorkInfoService busiWorkInfoService;
    @Autowired
    private IBusiProcessInfoService busiProcessInfoService;
    @Autowired
    private IBusiWorkLogInfoService BusiWorkLogInfoService;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;

    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IBusiXxScanLogService busiXxScanLogService;
    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private IBaseBinService baseBinService;
    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private WmsBusiboxUtil wmsBusiboxUtil;
    @Autowired
    private IBaseGoodsSupplyService baseGoodsSupplyService;
    @Autowired
    private IConfWhPickService confWhPickService;
    @Autowired
    private BusiImBoxMapper busiImBoxMapper;

    @Autowired
    private IBusiWorkLogInfoService busiWorkLogInfoService;

    @Autowired
    private IBusiStockWvService busiStockWvService;
    @Autowired
    private WmsContainerUtil wmsContainerUtil;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private com.base.modules.feign.lwFeign lwFeign;
    @Autowired
    private LWWmsCheckUtil lwWmsCheckUtil;

    /**
     * 分页列表查询
     *
     * @param busiWork
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "加工主表-分页列表查询")
    @ApiOperation(value = "加工主表-分页列表查询", notes = "加工主表-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "wms/busi/BusiWorkList")
    public Result<?> queryPageList(BusiWork busiWork,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {

        String workNo = busiWork.getWorkNo();
        busiWork.setWorkNo("");
        QueryWrapper<BusiWork> queryWrapper = QueryGenerator.initQueryWrapper(busiWork, req.getParameterMap());
        Page<BusiWork> page = new Page<BusiWork>(pageNo, pageSize);
        if (StringUtils.isNotEmpty(workNo)) {
            workNo = workNo.replace("*", "");
            if (workNo.contains(",")) {
                String[] split = workNo.split(",");
                queryWrapper.in("work_no", split);
            } else {
                queryWrapper.eq("work_no", workNo);
            }
        }
        IPage<BusiWork> pageList = busiWorkService.page(page, queryWrapper);
        List<BusiWork> records = pageList.getRecords();
        for (BusiWork record : records) {
            if ("已全部生成配料单".equals(record.getBcNo())) {
                record.setClearNum(BigDecimal.ZERO);
            } else {
                if (record.getClearNum() == null || record.getClearNum().equals(BigDecimal.ZERO)) {
                    record.setClearNum(record.getPlanNum());
                }
            }
        }
        return Result.OK(pageList);
    }


    /**
     * 分页列表查询
     *
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "加工主表-分页列表查询")
    @ApiOperation(value = "加工主表-分页列表查询", notes = "加工主表-分页列表查询")
    @GetMapping(value = "/list1")
    public Result<?> queryPageList1(@RequestParam(name = "condition", required = false) String condition,
                                    @RequestParam(name = "workStatus") String workStatus,
                                    @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                    @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                    HttpServletRequest req) {
        QueryWrapper<BusiWork> qwWork = new QueryWrapper<>();
        qwWork.in("status", Arrays.asList(workStatus.split(",")));
        if (StringUtils.isNotBlank(condition)) {
            qwWork.and(q -> {
                q.like("work_no", condition)
                        .or().like("material_code", condition)
                        .or().like("material_name", condition);
            });
        }
        qwWork.apply("plan_num > isnull(conplete_num,0)");

        Page<BusiWork> page = new Page<BusiWork>(pageNo, pageSize);
        IPage<BusiWork> pageList = busiWorkService.page(page, qwWork);
        return Result.OK(pageList);
    }

    /**
     * 分装任务 wms
     *
     * @return
     */
    @AutoLog(value = "分装任务-统计")
    @ApiOperation(value = "分装任务-统计", notes = "分装任务-统计")
    @GetMapping(value = "/getStatusTotal")
    @PermissionData(pageComponent = "wms/busi/BusiWorkList")
    public Result<?> getStatusTotal() {
        String auth = QueryGenerator.installAuthJdbc();
        System.out.println("auth***" + auth);
        Map<String, String> map = busiWorkService.getStatusTotal(auth);
        if (map == null) {
            map = new HashMap<>();
            map.put(TASK_STATUS_YWC, "0");
            map.put(TASK_STATUS_WWC, "0");
            map.put(TASK_STATUS_YQX, "0");
        }
        return Result.OK(map);
    }


    /**
     * 添加
     *
     * @param busiWorkPage
     * @return
     */
    @AutoLog(value = "加工主表-添加")
    @ApiOperation(value = "加工主表-添加", notes = "加工主表-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody BusiWorkPage busiWorkPage) {
        BusiWork busiWork = new BusiWork();
        String s = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_WORK, CommonConstant.BASE_DEFAULT_CODE_TYPE_10);
        BeanUtils.copyProperties(busiWorkPage, busiWork);
        busiWork.setWorkNo(s);
        busiWorkService.saveMain(busiWork, busiWorkPage.getBusiWorkInfoList());
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param busiWorkPage
     * @return
     */
    @AutoLog(value = "加工主表-编辑")
    @ApiOperation(value = "加工主表-编辑", notes = "加工主表-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody BusiWorkPage busiWorkPage) {
        BusiWork busiWork = new BusiWork();
        BeanUtils.copyProperties(busiWorkPage, busiWork);
        BusiWork busiWorkEntity = busiWorkService.getById(busiWork.getId());
        if (busiWorkEntity == null) {
            return Result.error("C136(01):加工主表-编辑,[id:%s]未找到对应数据",busiWork.getId());
        }
        busiWorkService.updateMain(busiWork, busiWorkPage.getBusiWorkInfoList());
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "加工主表-通过id删除")
    @ApiOperation(value = "加工主表-通过id删除", notes = "加工主表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        busiWorkService.delMain(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "加工主表-批量删除")
    @ApiOperation(value = "加工主表-批量删除", notes = "加工主表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.busiWorkService.delBatchMain(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 批量删除
     *
     * @param apiPostPage
     * @return
     */
    @AutoLog(value = "加工主表-推送SAP")
    @ApiOperation(value = "加工主表-推送SAP", notes = "加工主表-推送SAP")
    @PostMapping(value = "/BatchSAP")
    public Result<?> BatchSAP(@RequestBody ApiPostPage apiPostPage,
                              HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String username = "SGFL";
        if (loginUser != null) {
            username = loginUser.getUsername();
        }
        for (ApiEntity apiEntity : apiPostPage.getList01()) {
            busiWorkService.batchSAP(apiEntity.getId(), username);
        }
        return Result.OK("批量推送！");
    }

    /**
     * 批量删除
     *
     * @param apiPostPage
     * @return
     */
    @AutoLog(value = "加工主表-生成出库")
    @ApiOperation(value = "加工主表-生成出库", notes = "加工主表-生成出库")
    @PostMapping(value = "/BatchOm")
    public Result<?> BatchOm(@RequestBody ApiPostPage apiPostPage,
                             HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String username = "SGFL";
        if (loginUser != null) {
            username = loginUser.getUsername();
        }
        for (ApiEntity apiEntity : apiPostPage.getList01()) {
            busiWorkService.batchOm(apiEntity.getId(), username);
        }
        return Result.OK("批量生成发料！");
    }

    /**
     * 批量删除
     *
     * @param apiPostPage
     * @return
     */
    @AutoLog(value = "加工主表-生成配料单")
    @ApiOperation(value = "加工主表-生成配料单", notes = "加工主表-生成配料单")
    @PostMapping(value = "/BatchPld")
    @Synchronized
    public Result<?> BatchPld(@RequestBody ApiPostPage apiPostPage,
                              HttpServletRequest req) throws Exception {
        String isnousesgtld = dictService.getTextByCode("busiworkconfig", "isnousesgtld");

        List<BusiWorkInfo> busiWorkInfoListall = new ArrayList<>();
        for (ApiEntity apiEntity : apiPostPage.getList01()) {
            BusiWork byId = busiWorkService.getById(apiEntity.getId());
            String planbcNum = apiEntity.getQuery01();//配料数量
            String clearNum = apiEntity.getQuery02();//未配料数量
            BigDecimal planbcNumbg = new BigDecimal(clearNum);
            if (StringUtil.isNotEmpty(planbcNum)) {
                planbcNumbg = new BigDecimal(planbcNum);
            }
            BigDecimal plshuliang = new BigDecimal(planbcNum);
            BigDecimal wplshuliang = new BigDecimal(clearNum);
            if (plshuliang.compareTo(wplshuliang) > 0) {
                return Result.error("C136(02):加工主表-生成配料单,[workNo:%s]配料数量大于未配料数量！",byId.getWorkNo());
            }
            if ("已全部生成配料单".equals(byId.getBcNo())) {
                return Result.error("C136(03):加工主表-生成配料单,已全部生成配料单！");
            }
            String workFarm = byId.getWorkFarm();
            if (StringUtil.isEmpty(workFarm)) {
                return Result.error("C136(04):加工车间为空！");
            }
            //根据加工车间查找收货仓库
            String shlgort = dictService.getTextByCode("BusigetlgortbyworkFarm", workFarm);
            if (StringUtil.isEmpty(shlgort)) {
                return Result.error("C136(05):[workFarm:%s]根据加工车间找不到收货仓库！配置BusigetlgortbyworkFarm",workFarm);
            }
            String workNo = byId.getWorkNo();
            List<BusiWorkInfo> busiWorkInfoList = busiWorkInfoService.selectByMainId(workNo);
            for (BusiWorkInfo busiWorkInfo : busiWorkInfoList) {
                busiWorkInfo.setShlgort(shlgort);
                busiWorkInfo.setLcbinNo("B");
                BaseGoods goods = wmsGoodsUtil.getGoods(busiWorkInfo.getMaterialCode());
                if (!"Y".equals(isnousesgtld)) {
                    if ("A".equals(goods.getLcBinNo())) {
                        busiWorkInfo.setLcbinNo(byId.getWorkNo());
                    } else {
                        busiWorkInfo.setLcbinNo(goods.getLcBinNo());
                    }
                    if (StringUtil.isEmpty(busiWorkInfo.getLcbinNo())) {
                        busiWorkInfo.setLcbinNo("B");
                    }
                    if ("D".equals(busiWorkInfo.getLcbinNo())) {
                        continue;
                    }
                }
                BigDecimal xuqiuNum = planbcNumbg.divide(byId.getPlanNum(), 6, RoundingMode.HALF_UP).multiply(busiWorkInfo.getPlanNum());

                int unitScale = 3;
                if (goods != null) {
                    unitScale = wmsGoodsUtil.getUnitScale(goods.getBasicUnit());
                }
                busiWorkInfo.setPlanNum(xuqiuNum.setScale(unitScale, RoundingMode.HALF_UP));
                busiWorkInfo.setCompleteNum(planbcNumbg);
                busiWorkInfoListall.add(busiWorkInfo);
            }
        }
        if (!CollectionUtils.isEmpty(busiWorkInfoListall)) {
            Map<String, List<BusiWorkInfo>> collect = null;
            LwDocumentExtpage docus = new LwDocumentExtpage();
            List<LwDocumentExt> list = new ArrayList<>();
            collect = busiWorkInfoListall.stream().collect(Collectors.groupingBy(item -> item.getFactory() + item.getLgort() + item.getShlgort() + item.getLcbinNo()));
            for (Map.Entry<String, List<BusiWorkInfo>> mentry : collect.entrySet()) {
                LwDocumentExt dou = new LwDocumentExt();
                List<LwDocumentItem> listitem = new ArrayList<>();
                List<BusiWorkInfo> value1 = mentry.getValue();
                BusiWorkInfo info = value1.get(0);
                dou.setType(REQ_TYPE_PLD);
                if (!"B".equals(info.getLcbinNo()) && !"C".equals(info.getLcbinNo()) && !"D".equals(info.getLcbinNo())) {
                    dou.setType(REQ_TYPE_SGTLD);
                }
                for (BusiWorkInfo busiWorkInfo : value1) {
                    //                String s = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_WORK, dou.getType())+"-"+info.getWorkNo()+"-"+sysUser.getUsername();//单号配置表配置busi_work   PLD，SSTLD
                    if (StringUtil.isNotEmpty(dou.getProcode())) {
                        if (!dou.getProcode().contains(busiWorkInfo.getWorkNo())) {
                            dou.setProcode(dou.getProcode() + "," + busiWorkInfo.getWorkNo() + ":" + busiWorkInfo.getCompleteNum());
                        }
                    } else {
                        dou.setProcode(busiWorkInfo.getWorkNo() + ":" + busiWorkInfo.getCompleteNum());
                    }

                }
//                String s = dou.getType()+"-"+dou.getProcode()+"-"+info.getFactory()+"-"+info.getLgort()+"-"+info.getShlgort()+"-"+ StringUtil.currentTimeMillis();
//                if(dou.getType().equals(REQ_TYPE_PLD)){
//                    s = dou.getType()+ "-"+info.getFactory()+"-"+info.getLgort()+"-"+info.getShlgort()+"-"+ StringUtil.currentTimeMillis();
//
//                }
                String s = generateCodeUtil.generateCode(TABLE_NAME_BUSI_OM, dou.getType());
                dou.setOrdercode(s);

                Map<String, List<BusiWorkInfo>> collectmatnr = value1.stream().collect(Collectors.groupingBy(item -> item.getMaterialCode()));
                for (Map.Entry<String, List<BusiWorkInfo>> mentrymatnr : collectmatnr.entrySet()) {
                    List<BusiWorkInfo> valuematnr = mentrymatnr.getValue();
                    BusiWorkInfo infomatnr = valuematnr.get(0);
                    BigDecimal sum = valuematnr.stream().map(item -> item.getPlanNum()).reduce(BigDecimal.ZERO, BigDecimal::add);
                    int unitScale = 3;

                    unitScale = wmsGoodsUtil.getUnitScale(infomatnr.getUnit());
                    sum = sum.setScale(unitScale, RoundingMode.HALF_UP);
                    LwDocumentItem lwDocumentItem = new LwDocumentItem();
                    lwDocumentItem.setMatnr(infomatnr.getMaterialCode());
                    lwDocumentItem.setMaktx(infomatnr.getMaterialName());
                    lwDocumentItem.setLmein(infomatnr.getUnit());
                    lwDocumentItem.setFactory(infomatnr.getFactory());
                    lwDocumentItem.setLgort(infomatnr.getLgort());
                    lwDocumentItem.setEkorg(infomatnr.getShlgort());
                    lwDocumentItem.setMenge(sum.toString());
                    BusiWork byIdtemp = busiWorkService.getByWorkNo(infomatnr.getWorkNo());
                    lwDocumentItem.setQuery01(byIdtemp.getAttr4());
                    lwDocumentItem.setQuery02(infomatnr.getAttr2());
                    lwDocumentItem.setProcode(infomatnr.getWorkNo());
                    listitem.add(lwDocumentItem);
                }
                dou.setList(listitem);
                list.add(dou);
//            字段赋值
            }
            //远程调用生成PLD；
            docus.setList(list);
            Result<?> result = lwFeign.doucumentApi(docus);
            if (200 == result.getCode()) {
                for (ApiEntity apiEntity : apiPostPage.getList01()) {
                    BusiWork byId = busiWorkService.getById(apiEntity.getId());
                    String query02 = apiEntity.getQuery02();
                    String query01 = apiEntity.getQuery01();
                    BigDecimal query1 = new BigDecimal(query01);
                    BigDecimal query2 = new BigDecimal(query02);
                    if (query1.compareTo(query2) >= 0) {
                        byId.setBcNo("已全部生成配料单");
                        byId.setClearNum(BigDecimal.ZERO);
                    } else {
                        byId.setBcNo("部分生成配料单");
                        byId.setClearNum(query2.subtract(query1).setScale(3, RoundingMode.HALF_UP));
                    }
                    busiWorkService.updateById(byId);
                }
            } else {
                return Result.error(result.getMessage());
            }
//            成功后更新
        }

        return Result.OK("批量生成配料单！");
    }


    /**
     * 批量删除
     *
     * @param apiPostPage
     * @return
     */
    @AutoLog(value = "加工主表-下架")
    @ApiOperation(value = "加工主表-下架", notes = "加工主表-下架")
    @PostMapping(value = "/Batchxiajia")
    public Result<?> Batchxiajia(@RequestBody ApiPostPage apiPostPage,
                                 HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String username = "SGFL";
        if (loginUser != null) {
            username = loginUser.getUsername();
        }
        for (ApiEntity apiEntity : apiPostPage.getList01()) {
            BusiWork byId = busiWorkService.getById(apiEntity.getId());
            String code = byId.getWorkNo();
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.like(BusiTaskIm::getLinkNo, code);
            qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
            if (!CollectionUtils.isEmpty(list)) {
                Map<String, List<BusiTaskIm>> collect = list.stream().collect(Collectors.groupingBy(item -> item.getLinkNo()));
                for (Map.Entry<String, List<BusiTaskIm>> mentry : collect.entrySet()) {
                    BusiTaskIm busiTaskIm = mentry.getValue().get(0);
                    busiTaskImService.BatchOpTaskType(busiTaskIm.getLinkNo(), username, TASK_TYPE_FALIAO);
                }
            }
        }
        return Result.OK("批量下架成功！");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "加工主表-通过id查询")
    @ApiOperation(value = "加工主表-通过id查询", notes = "加工主表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = false) String id,
                               @RequestParam(name = "workNo", required = false) String workNo) {
        BusiWork busiWork = null;
        if (StringUtil.isNotEmpty(id)) {
            busiWork = busiWorkService.getById(id);
        }
        if (StringUtil.isNotEmpty(workNo)) {
            LambdaQueryWrapper<BusiWork> qwWork = new LambdaQueryWrapper<>();
            qwWork.eq(BusiWork::getWorkNo, workNo);
            busiWork = busiWorkService.getOne(qwWork);
        }
        if (busiWork == null) {
            return Result.error("C136(06):加工主表-通过id查询,[workNo:%s]未找到对应数据",workNo);
        }

        // TODO: 2023/8/8
        //工厂  根据attr2  读取  工厂库存地点分配表
        String factory = "test";
        String lgort = "test";
        ConfWhPick one = confWhPickService.lambdaQuery().like(ConfWhPick::getWarehouseCode, busiWork.getAttr2()).one();
        if (one != null) {
            factory = one.getFactory();
            lgort = one.getAddrNo();
        }
        busiWork.setWqImNum(busiWork.getPlanNum());
        //本次收货数量  等于未清收货数量
        busiWork.setImNum(busiWork.getPlanNum());
        busiWork.setFactory(factory);
        //库存地点 根据attr2  读取  工厂库存地点分配表
        busiWork.setLgort(lgort);
        //未清收货数量  订单数量减去-箱码表中procode=workNO type=ruku的合计boxNum
        QueryWrapper<BusiImBox> qw = new QueryWrapper<BusiImBox>();
        qw.select("sum(pd_num) as pd_num");
        qw.lambda().eq(BusiImBox::getType, "ruku");
        qw.lambda().eq(BusiImBox::getProcode, busiWork.getWorkNo());
        BusiImBox box = busiImBoxMapper.selectOne(qw);
        if (box != null) {

            QueryWrapper<BusiImBox> qwtuiku = new QueryWrapper<BusiImBox>();
            qwtuiku.select("sum(pd_num) as pd_num");
            qwtuiku.lambda().eq(BusiImBox::getType, "tuiku");
            qwtuiku.lambda().eq(BusiImBox::getProcode, busiWork.getWorkNo());
            BusiImBox boxtuiku = busiImBoxMapper.selectOne(qwtuiku);

            BigDecimal tuikunum = BigDecimal.ZERO;
            if (boxtuiku != null) {
                tuikunum = boxtuiku.getPdNum();
            }

            BigDecimal subtract = busiWork.getPlanNum().subtract(box.getPdNum()).add(tuikunum);

            busiWork.setWqImNum(subtract);
            //本次收货数量  等于未清收货数量
            busiWork.setImNum(subtract);
        }
        //生产日期当前日期格式为yyyyMMDD-工厂
        LocalDateTime now = LocalDateTime.now();
        String format = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        busiWork.setImBatchNo(format + "-" + busiWork.getFactory());
        //生产批次 当前日期格式为yyyy-MM-DD
        LocalDateTime now1 = LocalDateTime.now();
        String format1 = now1.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        busiWork.setProBatchNo(format1);

        //每箱数量 根据仓库,物料读取base_goods_sup
        LambdaQueryWrapper<BaseGoodsSupply> supplyLambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotEmpty(busiWork.getWorkGoodsNo())) {
            supplyLambdaQueryWrapper.eq(BaseGoodsSupply::getMaterialCode, busiWork.getWorkGoodsNo());
        }
        if (StringUtils.isNotEmpty(busiWork.getAttr2())) {
            supplyLambdaQueryWrapper.eq(BaseGoodsSupply::getWarehouseCode, busiWork.getAttr2());
        }
        BaseGoodsSupply onesup = baseGoodsSupplyService.getOne(supplyLambdaQueryWrapper);
        if (Objects.nonNull(onesup) && StringUtils.isNotEmpty(onesup.getEachDBoxNum())) {
            busiWork.setEveryBoxNum(new BigDecimal(onesup.getEachDBoxNum()));
        } else {
            busiWork.setEveryBoxNum(new BigDecimal("0"));
        }
        try {
            //箱数    本次收货数量 除以 每箱数量  向上取整
            int zxtotalBox = busiWork.getImNum().divide(busiWork.getEveryBoxNum(), 6, RoundingMode.DOWN).intValue();
            busiWork.setBoxNum(new BigDecimal(zxtotalBox));
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Result.OK(busiWork);
    }

    /**
     * 编辑
     *
     * @param busiWorkPage
     * @return
     */
    @AutoLog(value = "加工主表-箱码收货")
    @ApiOperation(value = "加工主表-箱码收货", notes = "加工主表-箱码收货")
    @PostMapping(value = "/busiimbox")
    public Result<?> busiimbox(@RequestBody BusiWork busiWorkPage) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String username = "admin";
        if (loginUser != null) {
            username = loginUser.getUsername();
        }
        BusiWork busiWorkEntity = busiWorkService.getById(busiWorkPage.getId());
        if (busiWorkEntity == null) {
            return Result.error("C136(07):[id:%s]未找到对应数据",busiWorkPage.getId());
        }
        if ("已完成".equals(busiWorkEntity.getStatus())) {
            return Result.error("C136(08):[id:%s]已完成订单不能装箱",busiWorkPage.getId());

        }
        if (StringUtil.isEmpty(busiWorkPage.getFactory())) {
            return Result.error("C136(09):[id:%s]工厂不能为空",busiWorkPage.getId());
        }
        if (StringUtil.isEmpty(busiWorkPage.getLgort())) {
            return Result.error("C136(10):[id:%s]库存地点不能为空",busiWorkPage.getId());
        }
        ConfWhPick one1 = confWhPickService.lambdaQuery().eq(ConfWhPick::getFactory, busiWorkPage.getFactory()).eq(ConfWhPick::getAddrNo, busiWorkPage.getLgort()).one();
        if (one1 == null) {
            return Result.error("C136(11):根据工厂和库存地点找不到仓库");
        } else {
            String s = lwWmsCheckUtil.checkwarehouseCodeauth(one1.getWarehouseCode(), loginUser, "");
            if (StringUtil.isNotEmpty(s)) {
                return Result.error(s);
            }
        }
        if (busiWorkPage.getEveryBoxNum().compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("C136(12):每箱数量必须大于0！");
        }
        if (busiWorkPage.getImNum().compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("C136(13):收货数量必须大于0！");
        }
        if (busiWorkPage.getImNum().compareTo(busiWorkPage.getWqImNum()) > 0) {
            return Result.error("C136(14):当前收货数量:%s剩余未收货数量:%s",busiWorkPage.getImNum().toString(),busiWorkPage.getWqImNum().toString());
        }
        if (StringUtil.isNotEmpty(busiWorkPage.getAttr1())) {
            String[] split = busiWorkPage.getAttr1().split(",");
            for (String s : split) {
                BaseContainerType containerType = wmsContainerUtil.getByStackNo(s);
                if (containerType == null) {
                    return Result.error("C136(15):[%s]盛具不存在，请联系管理员维护到WMS系统",s);
                }
                try {
                    BigDecimal stackNum = busiStockService.getSumStockNumByStackNo(null, null, s);
                    if (stackNum.compareTo(BigDecimal.ZERO) > 0) {
                        return Result.error("C136(16):[%s]盛具不为空",s);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        List<BusiImBox> list = new ArrayList<>();
        int seq = 1;
        String boxNo2 = String.format("%s-%s-%04d", PREFIX_BOX_XH + System.currentTimeMillis(), busiWorkPage.getWorkNo(), seq);
//        String boxNo = WmsUtil.getStrNum(PREFIX_BOX_XH + System.currentTimeMillis(), 0, busiWorkEntity.getWorkNo());
        BusiImBox busiImBox = new BusiImBox();
        busiImBox.setLinkNo(busiWorkEntity.getWorkNo() + "-" + username + "-" + DateUtils.getDate("yyyyMMdd"));
        busiImBox.setBoxNo(boxNo2);
        busiImBox.setWarehouseCode(one1.getWarehouseCode());
        busiImBox.setProcode(busiWorkEntity.getWorkNo());
        busiImBox.setFactory(busiWorkPage.getFactory());
        busiImBox.setLgort(busiWorkPage.getLgort());
        busiImBox.setCharg(busiWorkPage.getImBatchNo());
        busiImBox.setProcharg(busiWorkPage.getProBatchNo());
        busiImBox.setPdNum(busiWorkPage.getImNum());
        busiImBox.setBoxNum(busiWorkPage.getEveryBoxNum());
        busiImBox.setMaterialCode(busiWorkEntity.getWorkGoodsNo());
        busiImBox.setMaterialName(busiWorkEntity.getMaterialName());
        busiImBox.setUnit(busiWorkEntity.getUnit());
        busiImBox.setType("ruku");
        busiImBox.setSupplierName(busiWorkEntity.getWorkFarm() + "-" + loginUser.getUsername());
        busiImBox.setDrbs(busiWorkEntity.getWorkNo() + "-" + System.currentTimeMillis());
        busiImBox.setRkrq(DateUtils.getDate("yyyy-MM-dd"));
        list.add(busiImBox);
        // TODO: 2024/5/27  齐套校验
        String isfupan = sysDictService.getTextByCode("Lwscdd", "istl");
        if ("S".equals(isfupan)) {
            LambdaQueryWrapper<BusiWorkInfo> busiWorkInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
            busiWorkInfoLambdaQueryWrapper.eq(BusiWorkInfo::getWorkNo,busiWorkEntity.getWorkNo());
            List<BusiWorkInfo> list1 = busiWorkInfoService.list(busiWorkInfoLambdaQueryWrapper);
            List<String> collect = list1.stream().map(BusiWorkInfo::getMaterialCode).collect(Collectors.toList());
            String str = null;
            if (collect.size() >0){
                String join = String.join(",", collect);
                LambdaQueryWrapper<BaseGoods> baseGoodsLambdaQueryWrapper = new LambdaQueryWrapper<>();
                baseGoodsLambdaQueryWrapper.in(BaseGoods::getMaterialCode,Arrays.asList(join.split(",")));
                List<BaseGoods> list2 = baseGoodsService.list(baseGoodsLambdaQueryWrapper);
                List<BaseGoods> a = list2.stream().filter(item ->StringUtil.isNotEmpty(item.getAttr1()) && item.getAttr1().equals("QT")).collect(Collectors.toList());
                List<BaseGoods> collect1 = list2.stream().filter(item ->StringUtil.isEmpty(item.getAttr1())).collect(Collectors.toList());
//                if (CollectionUtils.isEmpty(a)){
//                    return Result.error(busiWorkEntity.getWorkNo()+"请检查该加工工单中有没有物料需要不进行齐套校验,请检查之后在进行装箱!"+"物料名:"+busiWorkEntity.getMaterialName());
//                }
                for (BaseGoods baseGoods : collect1) {
                    LambdaQueryWrapper<BusiWorkLogInfo> busiWorkLogInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    busiWorkLogInfoLambdaQueryWrapper.eq(BusiWorkLogInfo::getWorkNo,busiWorkEntity.getWorkNo());
                    List<BusiWorkLogInfo> list3 = busiWorkLogInfoService.list(busiWorkLogInfoLambdaQueryWrapper);
                    if (CollectionUtils.isEmpty(list3)){
                        return Result.error(busiWorkEntity.getWorkNo()+"请检查加工机台储位是否为空");
                    }
                    BusiWorkLogInfo busiWorkLogInfo = list3.get(0);
                    LambdaQueryWrapper<BaseBin> baseBinLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    baseBinLambdaQueryWrapper.eq(BaseBin::getBinBarCode,busiWorkLogInfo.getMacBin());
                    baseBinLambdaQueryWrapper.eq(BaseBin::getStopUsing,"0"); //是否启动检查
                    BaseBin one = baseBinService.getOne(baseBinLambdaQueryWrapper,false);
                    if (one==null){
                        return Result.error(busiWorkEntity.getWorkNo()+"请检查该加工储位是否在或是否启用");
                    }
                    LambdaQueryWrapper<BusiStockWv> busiStockWvLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    busiStockWvLambdaQueryWrapper.eq(BusiStockWv::getMaterialCode,baseGoods.getMaterialCode());
                    busiStockWvLambdaQueryWrapper.eq(BusiStockWv::getStorageCode,one.getBinNo());
                    busiStockWvLambdaQueryWrapper.gt(BusiStockWv::getStockNum,"0");
                    busiStockWvLambdaQueryWrapper.eq(BusiStockWv::getStorageType,"lp");
                    List<BusiStockWv> list4 = busiStockWvService.list(busiStockWvLambdaQueryWrapper);
                    if (CollectionUtils.isEmpty(list4)){
                        return Result.error(busiWorkEntity.getWorkNo()+"该加工单" +baseGoods.getMaterialCode()+
                                "该物料" +one.getBinNo()+
                                "该储位无库存"+"物料名:"+baseGoods.getMaterialName());
                    }
                    List<BusiWorkInfo> collect2 = list1.stream().filter(item -> item.getMaterialCode().equals(baseGoods.getMaterialCode())).collect(Collectors.toList());
                    if (CollectionUtils.isEmpty(collect2)){
                        return Result.error(busiWorkEntity.getWorkNo()+"该加工单" +baseGoods.getMaterialCode()+
                                "该物料不存在"+"物料名:"+baseGoods.getMaterialName());
                    }
                    BigDecimal planNum = collect2.get(0).getPlanNum();
                    BigDecimal reduce = list4.stream().map(BusiStockWv::getStockNum).reduce(BigDecimal.ZERO, BigDecimal::add);
                    if (planNum.compareTo(reduce) > 0){
                        str = str + ",该机台中该物料库存不足"+baseGoods.getMaterialCode()+"物料名:"+baseGoods.getMaterialName();
                    }

                }
            }

            if (StringUtil.isNotEmpty(str)){
                throw new JeecgBootException(str);
            }
        }
        try {
            LambdaUpdateWrapper<BaseGoodsSupply> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(BaseGoodsSupply::getMaterialCode, busiWorkPage.getWorkGoodsNo()).eq(BaseGoodsSupply::getWarehouseCode, one1.getWarehouseCode())
                    .set(BaseGoodsSupply::getEachDBoxNum, busiWorkPage.getEveryBoxNum());
            boolean update = baseGoodsSupplyService.update(updateWrapper);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return wmsBusiboxUtil.importBox(list, busiWorkPage.getAttr1(), "");
    }


    /**
     * 通过id或workNo查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "加工主表拆解订单-通过id查询")
    @ApiOperation(value = "加工主表拆解订单-通过id查询", notes = "加工主表-通过id查询")
    @GetMapping(value = "/queryByIdcj")
    public Result<?> queryByIdcj(@RequestParam(name = "id", required = false) String id,
                                 @RequestParam(name = "workNo", required = false) String workNo) {
        List<BusiWork> busiWorkret = new ArrayList<>();
        BusiWork busiWorkmain = null;
        if (StringUtil.isNotEmpty(id)) {
            busiWorkmain = busiWorkService.getById(id);
        }
        if (StringUtil.isNotEmpty(workNo)) {
            LambdaQueryWrapper<BusiWork> qwWork = new LambdaQueryWrapper<>();
            qwWork.eq(BusiWork::getWorkNo, workNo);
            busiWorkmain = busiWorkService.getOne(qwWork);
        }
        if (busiWorkmain == null) {
            return Result.error("C136(17):[id:%s,workNo:%s]未找到对应数据",id,workNo);
        }
        if (!"ZP04".equals(busiWorkmain.getWorkType())) {
            return Result.error("C136(18):[id:%s,workNo:%s]订单不是拆解订单",id,workNo);
        }

        // TODO: 2023/8/8

        List<BusiWorkInfo> busiWorkInfos = busiWorkInfoService.selectByMainId(busiWorkmain.getWorkNo());
        for (BusiWorkInfo busiWorkInfo : busiWorkInfos) {
            BusiWork busiWorktemp = new BusiWork();
            busiWorktemp.setWqImNum(busiWorkInfo.getPlanNum());
            //本次收货数量  等于未清收货数量
            busiWorktemp.setImNum(busiWorkInfo.getPlanNum());
            busiWorktemp.setPlanNum(busiWorkInfo.getPlanNum());
            busiWorktemp.setFactory(busiWorkInfo.getFactory());
            //库存地点 根据attr2  读取  工厂库存地点分配表
            busiWorktemp.setLgort(busiWorkInfo.getLgort());
            busiWorktemp.setWorkNo(busiWorkInfo.getWorkNo());
            busiWorktemp.setMaterialName(busiWorkInfo.getMaterialName());
            busiWorktemp.setWorkGoodsNo(busiWorkInfo.getMaterialCode());
            busiWorktemp.setId(busiWorkmain.getId());
            busiWorktemp.setUnit(busiWorkInfo.getUnit());

            //未清收货数量  订单数量减去-箱码表中procode=workNO type=ruku的合计boxNum
            QueryWrapper<BusiImBox> qw = new QueryWrapper<BusiImBox>();
            qw.select("sum(pd_num) as pd_num");
            qw.lambda().eq(BusiImBox::getType, "cjruku");
            qw.lambda().eq(BusiImBox::getProcode, busiWorktemp.getWorkNo());
            qw.lambda().eq(BusiImBox::getMaterialCode, busiWorkInfo.getMaterialCode());
            BusiImBox box = busiImBoxMapper.selectOne(qw);
            if (box != null) {
                QueryWrapper<BusiImBox> qwtuiku = new QueryWrapper<BusiImBox>();
                qwtuiku.select("sum(pd_num) as pd_num");
                qwtuiku.lambda().eq(BusiImBox::getType, "cjtuiku");
                qwtuiku.lambda().eq(BusiImBox::getProcode, busiWorktemp.getWorkNo());
                qwtuiku.lambda().eq(BusiImBox::getMaterialCode, busiWorkInfo.getMaterialCode());

                BusiImBox boxtuiku = busiImBoxMapper.selectOne(qwtuiku);

                BigDecimal tuikunum = BigDecimal.ZERO;
                if (boxtuiku != null) {
                    tuikunum = boxtuiku.getPdNum();
                }
                BigDecimal subtract = busiWorktemp.getPlanNum().subtract(box.getPdNum()).add(tuikunum);

                busiWorktemp.setWqImNum(subtract);
                //本次收货数量  等于未清收货数量
                busiWorktemp.setImNum(subtract);
            }
            //生产日期当前日期格式为yyyyMMDD-工厂
            LocalDateTime now = LocalDateTime.now();
            String format = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            busiWorktemp.setImBatchNo(format + "-" + busiWorktemp.getFactory());
            //生产批次 当前日期格式为yyyy-MM-DD
            LocalDateTime now1 = LocalDateTime.now();
            String format1 = now1.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            busiWorktemp.setProBatchNo(format1);

            //每箱数量 根据仓库,物料读取base_goods_sup
            LambdaQueryWrapper<BaseGoodsSupply> supplyLambdaQueryWrapper = new LambdaQueryWrapper<>();
            if (StringUtils.isNotEmpty(busiWorktemp.getWorkGoodsNo())) {
                supplyLambdaQueryWrapper.eq(BaseGoodsSupply::getMaterialCode, busiWorktemp.getWorkGoodsNo());
            }
            ConfWhPick one1 = confWhPickService.lambdaQuery().eq(ConfWhPick::getFactory, busiWorktemp.getFactory()).eq(ConfWhPick::getAddrNo, busiWorktemp.getLgort()).one();
            if (one1 != null) {
                supplyLambdaQueryWrapper.eq(BaseGoodsSupply::getWarehouseCode, one1.getWarehouseCode());

            }
            BaseGoodsSupply onesup = baseGoodsSupplyService.getOne(supplyLambdaQueryWrapper);
            if (Objects.nonNull(onesup) && StringUtils.isNotEmpty(onesup.getEachDBoxNum())) {
                busiWorktemp.setEveryBoxNum(new BigDecimal(onesup.getEachDBoxNum()));
            } else {
                busiWorktemp.setEveryBoxNum(new BigDecimal("0"));
            }
            try {
                //箱数    本次收货数量 除以 每箱数量  向上取整
                int zxtotalBox = busiWorktemp.getImNum().divide(busiWorktemp.getEveryBoxNum(), 6, RoundingMode.DOWN).intValue();
                busiWorktemp.setBoxNum(new BigDecimal(zxtotalBox));
            } catch (Exception e) {
                e.printStackTrace();
            }
            busiWorkret.add(busiWorktemp);
        }
        return Result.OK(busiWorkret);
    }

    /**
     * 编辑
     *
     * @param busiWorkPage
     * @return
     */
    @AutoLog(value = "加工主表拆解订单-箱码收货")
    @ApiOperation(value = "加工主表拆解订单-箱码收货", notes = "加工主表-箱码收货")
    @PostMapping(value = "/busiimboxcj")
    public Result<?> busiimboxcj(@RequestBody BusiWork busiWorkPage) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String username = "admin";
        if (loginUser != null) {
            username = loginUser.getUsername();
        }
        BusiWork busiWorkEntity = busiWorkService.getById(busiWorkPage.getId());
        if (busiWorkEntity == null) {
            return Result.error("C136(19):[id:%s]未找到对应数据",busiWorkPage.getId());
        }
        if ("已完成".equals(busiWorkEntity.getStatus())) {
            return Result.error("C136(20):[id:%s]已完成订单不能装箱",busiWorkPage.getId());

        }
        if (StringUtil.isEmpty(busiWorkPage.getFactory())) {
            return Result.error("C136(21):[id:%s]工厂不能为空",busiWorkPage.getId());
        }
        if (StringUtil.isEmpty(busiWorkPage.getLgort())) {
            return Result.error("C136(22):[id:%s]库存地点不能为空",busiWorkPage.getId());
        }
        ConfWhPick one1 = confWhPickService.lambdaQuery().eq(ConfWhPick::getFactory, busiWorkPage.getFactory()).eq(ConfWhPick::getAddrNo, busiWorkPage.getLgort()).one();
        if (one1 == null) {
            return Result.error("C136(23):根据工厂和库存地点找不到仓库",busiWorkPage.getId());
        } else {
            String s = lwWmsCheckUtil.checkwarehouseCodeauth(one1.getWarehouseCode(), loginUser, "");
            if (StringUtil.isNotEmpty(s)) {
                return Result.error(s);
            }
        }
        if (busiWorkPage.getEveryBoxNum().compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("C136(24):每箱数量必须大于0！");
        }
        if (busiWorkPage.getImNum().compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("C136(25):收货数量必须大于0！");
        }
        if (busiWorkPage.getImNum().compareTo(busiWorkPage.getWqImNum()) > 0) {
            return Result.error("C136(26):当前收货数量:%s 剩余未收货数量:%s" ,busiWorkPage.getImNum().toString(),busiWorkPage.getWqImNum().toString());
        }
        if (StringUtil.isNotEmpty(busiWorkPage.getAttr1())) {
            String[] split = busiWorkPage.getAttr1().split(",");
            for (String s : split) {
                BaseContainerType containerType = wmsContainerUtil.getByStackNo(s);
                if (containerType == null) {
                    return Result.error("C136(27):[%s]盛具不存在，请联系管理员维护到WMS系统",s);
                }
                try {
                    BigDecimal stackNum = busiStockService.getSumStockNumByStackNo(null, null, s);
                    if (stackNum.compareTo(BigDecimal.ZERO) > 0) {
                        return Result.error("C136(28):[%s]盛具不为空",s);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        List<BusiImBox> list = new ArrayList<>();
        int seq = 1;
        String boxNo2 = String.format("%s-%s-%04d", PREFIX_BOX_XH + System.currentTimeMillis(), busiWorkPage.getWorkNo(), seq);
//        String boxNo = WmsUtil.getStrNum(PREFIX_BOX_XH + System.currentTimeMillis(), 0, busiWorkEntity.getWorkNo());
        BusiImBox busiImBox = new BusiImBox();
        busiImBox.setLinkNo(busiWorkEntity.getWorkNo() + "-" + username + "-" + DateUtils.getDate("yyyyMMdd"));
        busiImBox.setBoxNo(boxNo2);
        busiImBox.setWarehouseCode(one1.getWarehouseCode());
        busiImBox.setProcode(busiWorkEntity.getWorkNo());
        busiImBox.setFactory(busiWorkPage.getFactory());
        busiImBox.setLgort(busiWorkPage.getLgort());
        busiImBox.setCharg(busiWorkPage.getImBatchNo());
        busiImBox.setProcharg(busiWorkPage.getProBatchNo());
        busiImBox.setPdNum(busiWorkPage.getImNum());
        busiImBox.setBoxNum(busiWorkPage.getEveryBoxNum());
        busiImBox.setMaterialCode(busiWorkPage.getWorkGoodsNo());
        busiImBox.setMaterialName(busiWorkPage.getMaterialName());
        busiImBox.setUnit(busiWorkPage.getUnit());
        busiImBox.setType("cjruku");
        busiImBox.setSupplierName(busiWorkEntity.getWorkFarm() + "-" + loginUser.getUsername());
        busiImBox.setDrbs(busiWorkEntity.getWorkNo() + "-" + System.currentTimeMillis());
        busiImBox.setRkrq(DateUtils.getDate("yyyy-MM-dd"));
        list.add(busiImBox);
        try {
            LambdaUpdateWrapper<BaseGoodsSupply> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(BaseGoodsSupply::getMaterialCode, busiWorkPage.getWorkGoodsNo()).eq(BaseGoodsSupply::getWarehouseCode, one1.getWarehouseCode())
                    .set(BaseGoodsSupply::getEachDBoxNum, busiWorkPage.getEveryBoxNum());
            boolean update = baseGoodsSupplyService.update(updateWrapper);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return wmsBusiboxUtil.importBox(list, busiWorkPage.getAttr1(), "");
    }


    /**
     * 通过workNo查询
     *
     * @param workNo
     * @return
     */
    @AutoLog(value = "加工主表-通过workNo查询")
    @ApiOperation(value = "加工主表-通过workNo查询", notes = "加工主表-通过workNo查询")
    @GetMapping(value = "/queryByWorkNo")
    public Result<?> queryByWorkNo(@RequestParam(name = "workNo", required = true) String workNo) {
        LambdaQueryWrapper<BusiWork> qwWork = new LambdaQueryWrapper<>();
        qwWork.eq(BusiWork::getWorkNo, workNo);
        BusiWork busiWork = busiWorkService.getOne(qwWork, false);
        if (busiWork == null) {
            return Result.error("C136(29):[workNo:%s]未找到对应数据",workNo);
        }
        BusiWorkPage workPage = new BusiWorkPage();
        BeanUtils.copyProperties(busiWork, workPage);
        List<BusiWorkInfo> busiWorkInfoList = busiWorkInfoService.selectByMainId(workNo);

        List<String> materialCodes = busiWorkInfoList.stream().map(BusiWorkInfo::getMaterialCode).collect(Collectors.toList());
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.in(BusiStockWv::getMaterialCode, materialCodes);
        qwStockWv.in(BusiStockWv::getStorageType, STOCK_STATUS_JGZ);
        qwStockWv.eq(BusiStockWv::getStackNo, workNo);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        List<BusiStockWv> list = stockWvService.list(qwStockWv);
        if (list != null && list.size() > 0) {
            Map<String, List<BusiStockWv>> map = list.stream().collect(Collectors.groupingBy(BusiStockWv::getMaterialCode, Collectors.toList()));
            for (BusiWorkInfo workInfo : busiWorkInfoList) {
                List<BusiStockWv> stockWvs = map.get(workInfo.getMaterialCode());
                BigDecimal big = BigDecimal.ZERO;
                if (stockWvs != null && stockWvs.size() > 0) {
                    for (BusiStockWv stockWv : stockWvs) {
                        big = big.add(stockWv.getStockNum());
                    }
                }
                workInfo.setAttr2(big.intValue() + "");
            }
        }
        workPage.setBusiWorkInfoList(busiWorkInfoList);
        if (workPage.getConpleteNum() == null) {
            workPage.setConpleteNum(BigDecimal.ZERO);
        }
        BaseGoodsTransportStor trn = wmsGoodsUtil.getGoodsTrans(workPage.getWarehouseCode(),
                workPage.getWorkGoodsNo(),
                workPage.getSupplierCode(),
                "900");
        if (trn != null) {
            String transportNum1 = trn.getTransportNum1();
            workPage.setAttr5(transportNum1);
        }
        return Result.OK(workPage);
    }

    /**
     * 加工-通过托盘查询子件库存
     *
     * @param stackNo
     * @return
     */
    @AutoLog(value = "加工-通过托盘查询子件库存")
    @ApiOperation(value = "加工-通过托盘查询子件库存", notes = "加工-通过托盘查询子件库存")
    @GetMapping(value = "/getSonGoodsNoNum")
    public Result<?> getSonGoodsNoNum(@RequestParam(name = "workNo", required = true) String workNo,
                                      @RequestParam(name = "stackNo", required = true) String stackNo) {
        BusiWork work = busiWorkService.getByWorkNo(workNo);
        if (work == null) {
            return Result.error("C136(30):[workNo:%s]未找到加工单",workNo);
        }
        List<BusiWorkInfo> workInfos = busiWorkInfoService.selectByMainId(workNo);
        if (workInfos == null || workInfos.size() == 0) {
            return Result.error("C136(31):[workNo:%s]未找到加工单",workNo);
        }
        LambdaQueryWrapper<BusiStockWv> qwStockWv1 = new LambdaQueryWrapper<>();
        qwStockWv1.eq(BusiStockWv::getStackNo, stackNo);
        qwStockWv1.gt(BusiStockWv::getStockNum, 0);
        qwStockWv1.eq(BusiStockWv::getStorTypeNo, BASE_STORETYPE_FZQ);
        int count1 = stockWvService.count(qwStockWv1);
        if (count1 == 0) {
            return Result.error("C136(32):[stackNo:%s]未找到子件库存",stackNo);
        }
        List<String> materialCodes = workInfos.stream().map(BusiWorkInfo::getMaterialCode).collect(Collectors.toList());
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.in(BusiStockWv::getMaterialCode, materialCodes);
        qwStockWv.eq(BusiStockWv::getStackNo, stackNo);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.eq(BusiStockWv::getStorTypeNo, BASE_STORETYPE_FZQ);
        List<BusiStockWv> list = stockWvService.list(qwStockWv);
        if (list == null || list.size() == 0) {
            return Result.error("C136(33):[stackNo:%s,materialCodes:%s]子件错误",stackNo, String.valueOf(materialCodes));
        }
        if (StringUtils.isBlank(work.getAttr1())) {
            work.setAttr1("1");
            busiWorkService.updateById(work);
        }
        Map<String, List<BusiWorkInfo>> workMap = workInfos.stream().collect(Collectors.groupingBy(BusiWorkInfo::getMaterialCode, Collectors.toList()));
        Map<String, List<BusiStockWv>> stockMap = list.stream().collect(Collectors.groupingBy(BusiStockWv::getMaterialCode, Collectors.toList()));
        List<BusiStockWv> stockWvs = new ArrayList<>();
        for (Map.Entry<String, List<BusiStockWv>> entry : stockMap.entrySet()) {
            List<BusiStockWv> value = entry.getValue();
            BusiStockWv stockWv2 = value.get(0);
            BigDecimal zy = BigDecimal.ZERO;
            BigDecimal lp = BigDecimal.ZERO;
            BigDecimal sy = BigDecimal.ZERO;
            for (BusiStockWv stockWv : value) {
                if (STOCK_STATUS_LP.equals(stockWv.getStorageType())) {
                    lp = lp.add(stockWv.getStockNum());
                } else if (STOCK_STATUS_ZY.equals(stockWv.getStorageType())) {
                    zy = zy.add(stockWv.getStockNum());
                    // 修改托盘码
                    List<BusiWorkInfo> workInfos1 = workMap.get(stockWv.getMaterialCode());
                    BusiWorkInfo workInfo = workInfos1.get(0);
                    BigDecimal planNum = workInfo.getPlanNum();
                    BigDecimal completeNum = workInfo.getCompleteNum() != null ? workInfo.getCompleteNum() : BigDecimal.ZERO;
                    if (planNum.compareTo(completeNum) > 0) {
                        BigDecimal stockNum = stockWv.getStockNum();
                        BigDecimal big = planNum.subtract(completeNum);
                        BigDecimal big1 = BigDecimal.ZERO;
                        if (big.compareTo(stockNum) >= 0) {
                            completeNum = completeNum.add(stockNum);
                            workInfo.setCompleteNum(completeNum);
                            busiWorkInfoService.updateById(workInfo);
                            busiStockService.saveFkc(stockWv.getUniqueNo(), stockNum, workNo);
                            stockWv.setStackNo(workNo);
                            busiStockService.saveStock(stockWv, stockNum, stockNum, STOCK_STATUS_JGZ);
                        } else {
                            big1 = stockNum.subtract(big);
                            sy = sy.add(big1);
                            completeNum = completeNum.add(big);
                            workInfo.setCompleteNum(completeNum);
                            busiWorkInfoService.updateById(workInfo);
                            busiStockService.saveFkc(stockWv.getUniqueNo(), big, workNo);
                            stockWv.setStackNo(workNo);
                            busiStockService.saveStock(stockWv, big, big, STOCK_STATUS_JGZ);
                        }
                    }
                }
            }
            stockWv2.setStockNum(zy);
            stockWv2.setUseableNum(lp);
            stockWv2.setZeroBoxNum(lp.add(sy).intValue() + "");
            stockWv2.setStackNo(stackNo);
            stockWvs.add(stockWv2);
        }
        BusiXxScanLog busiXxScanLog = new BusiXxScanLog();
        busiXxScanLog.setWorkNo(workNo);
        busiXxScanLog.setStackNo(stackNo);
        busiXxScanLog.setScanType(XX_SCAN_TYPE_FZZJSM);
        busiXxScanLogService.save(busiXxScanLog);
        return Result.OK(stockWvs);
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "加工用料详细-通过主表ID查询")
    @ApiOperation(value = "加工用料详细-通过主表ID查询", notes = "加工用料详细-通过主表ID查询")
    @GetMapping(value = "/queryBusiWorkInfoByMainId")
    public Result<?> queryBusiWorkInfoListByMainId(@RequestParam(name = "id", required = true) String id) {
        List<BusiWorkInfo> busiWorkInfoList = busiWorkInfoService.selectByMainId(id);
        IPage<BusiWorkInfo> page = new Page<>();
        page.setRecords(busiWorkInfoList);
        page.setTotal(busiWorkInfoList.size());
        return Result.OK(page);
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "工艺详细-通过主表ID查询")
    @ApiOperation(value = "工艺详细-通过主表ID查询", notes = "工艺详细-通过主表ID查询")
    @GetMapping(value = "/queryBusiProcessInfoByMainId")
    public Result<?> queryBusiProcessInfoByMainId(@RequestParam(name = "id", required = true) String id) {
        List<BusiProcessInfo> busiProcessInfoList = busiProcessInfoService.selectByMainId(id);
        IPage<BusiProcessInfo> page = new Page<>();
        page.setRecords(busiProcessInfoList);
        page.setTotal(busiProcessInfoList.size());
        return Result.OK(page);
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "工单操作详细-通过主表ID查询")
    @ApiOperation(value = "工单操作详细-通过主表ID查询", notes = "工单操作详细-通过主表ID查询")
    @GetMapping(value = "/queryBusiWorkLogInfoByMainId")
    public Result<?> queryBusiWorkLogInfoByMainId(@RequestParam(name = "id", required = true) String id) {
        List<BusiWorkLogInfo> busiWorkLogInfoList = BusiWorkLogInfoService.selectByMainId(id);
        IPage<BusiWorkLogInfo> page = new Page<>();
        page.setRecords(busiWorkLogInfoList);
        page.setTotal(busiWorkLogInfoList.size());
        return Result.OK(page);
    }

    /**
     * 编辑
     *
     * @return
     */
    @AutoLog(value = "加工记录-保存")
    @ApiOperation(value = "加工记录-保存", notes = "加工记录-保存")
    @PostMapping(value = "/saveworklog")
    public Result<?> saveworklog(@RequestBody com.base.modules.lwwms.pdaapi.entity.ApiEntity apiEntity,
                                 HttpServletRequest req) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        apiEntity.setUserNO(loginUser.getWorkNo());
        String rediskey = loginUser.getWorkNo() + "postdata" + apiEntity.getId();
        synchronized (this) {
            if (redisUtil.hasKey(rediskey)) {
                return Result.error("C136(34):[workNo:%s,id:%s]请勿重复提交！",loginUser.getWorkNo(),apiEntity.getId());
            } else {
                redisUtil.set(rediskey, rediskey, 5);
            }
        }
        Result<?> result = Result.OK();
        try {
            log.info(apiEntity.toString());
            if ("开工".equals(apiEntity.getQuery12()) || "继续".equals(apiEntity.getQuery12())) {
                BusiWorkLogInfo busiWorkLogInfo = new BusiWorkLogInfo();
                //工单编号
                busiWorkLogInfo.setWorkNo(apiEntity.getQuery05());
                //工序二维码
                busiWorkLogInfo.setWorkSeq(apiEntity.getQuery13());
                //件号名称
                busiWorkLogInfo.setMaterialName(apiEntity.getQuery08());
                //工序名称
                busiWorkLogInfo.setWorkSeqName(apiEntity.getQuery06());
                //员工编号
                busiWorkLogInfo.setWorkUserName(apiEntity.getQuery10());
                //设备编号
                busiWorkLogInfo.setMacNo(apiEntity.getQuery11());
                //机台储位
                busiWorkLogInfo.setMacBin(apiEntity.getQuery15());
                //开始类型
                busiWorkLogInfo.setWorkBeginType(apiEntity.getQuery12());
                busiWorkLogInfo.setQuery15(apiEntity.getQuery10());
                busiWorkLogInfo.setQuery11(apiEntity.getQuery11());
                busiWorkLogInfo.setQuery12(apiEntity.getQuery12());
                busiWorkLogInfo.setQuery19(apiEntity.getQuery09());
                busiWorkLogInfo.setQuery20(apiEntity.getQuery20());
                //开始时间
                busiWorkLogInfo.setWorkBeginTime(DateUtil.getCurrentDate("yyyy-MM-dd HH:mm:ss"));
                BusiWorkLogInfoService.save(busiWorkLogInfo);
            } else {
                BusiWorkLogInfo byId = BusiWorkLogInfoService.getById(apiEntity.getQuery14());
                byId.setQuery15(apiEntity.getQuery10());
                byId.setQuery11(apiEntity.getQuery11());
                byId.setQuery12(apiEntity.getQuery12());
                byId.setWorkEndType(apiEntity.getQuery12());
                byId.setWorkEndTime(DateUtil.getCurrentDate("yyyy-MM-dd HH:mm:ss"));
                //员工编号
                byId.setWorkUserName(apiEntity.getQuery10());
                //设备编号
                byId.setMacNo(apiEntity.getQuery11());
                byId.setQuery19(apiEntity.getQuery09());
                byId.setQuery20(apiEntity.getQuery20());
                BusiWorkLogInfoService.updateById(byId);
            }
        } catch (Exception e) {
            throw new JeecgBootException(e);
        } finally {
            redisUtil.del(rediskey);
        }
        return result;
    }

    /**
     * 导出excel
     *
     * @param request
     * @param busiWork
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiWork busiWork) {
        // Step.1 组装查询条件查询数据
        String workNo = busiWork.getWorkNo();
        busiWork.setWorkNo("");
        QueryWrapper<BusiWork> queryWrapper = QueryGenerator.initQueryWrapper(busiWork, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtils.isNotEmpty(workNo)) {
            workNo = workNo.replace("*", "");
            if (workNo.contains(",")) {
                String[] split = workNo.split(",");
                queryWrapper.in("work_no", split);
            } else {
                queryWrapper.eq("work_no", workNo);
            }
        }
        //Step.2 获取导出数据
        List<BusiWork> busiWorkList = new ArrayList<BusiWork>();
        List<BusiWork> queryList = busiWorkService.list(queryWrapper);
        // 过滤选中数据
        String selections = request.getParameter("selections");
        if (oConvertUtils.isEmpty(selections)) {
            busiWorkList = queryList;
        } else {
            List<String> selectionList = Arrays.asList(selections.split(","));
            busiWorkList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
        }
        List<BusiWorkPage> busiWorkPageList = new ArrayList<>();
        for (BusiWork work : busiWorkList) {
            BusiWorkPage busiWorkPage = new BusiWorkPage();
            try {
                MyBeanUtils.copyBeanNotNull2Bean(work, busiWorkPage);
            } catch (Exception e) {
            }
            List<BusiWorkInfo> busiWorkInfoList = busiWorkInfoService.selectByMainId(work.getWorkNo());
            busiWorkPage.setBusiWorkInfoList(busiWorkInfoList);
            busiWorkPageList.add(busiWorkPage);

        }
        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "加工列表");
        mv.addObject(NormalExcelConstants.CLASS, BusiWorkPage.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("加工数据", "导出人:" + sysUser.getRealname(), "加工数据"));
        mv.addObject(NormalExcelConstants.DATA_LIST, busiWorkPageList);
        return mv;
    }

    /**
     * 通过excel导入数据
     *
     * @return
     */
    @RequestMapping(value = "/apiimport", method = RequestMethod.POST)
    public Result<?> apiimport(@RequestBody BusiWorkVo busiWorkVo) {
        try {
            Map<String, String> repeatMap = new HashMap<>();
            List<BusiWorkPage> list = busiWorkVo.getBusiWorkList();
            Integer index = 0;
            for (BusiWorkPage work : list) {
                index++;
                if (StringUtil.isEmpty(work.getPlanNo())) {
                    return Result.error("C136(35):[index:%s]此行计划编号为空",index);
                }
                if (StringUtil.isEmpty(work.getWorkNo())) {
                    return Result.error("C136(36):[index:%s]此行加工编号为空",index);
                }
                if (StringUtil.isEmpty(work.getWorkFarm())) {
                    return Result.error("C136(37):[index:%s]此行生产车间为空",index);
                }
                //根据加工车间查找收货仓库
                String shlgort = dictService.getTextByCode("BusigetlgortbyworkFarm", work.getWorkFarm());
                if (StringUtil.isEmpty(shlgort)) {
                    return Result.error("C136(38):根据加工车间找不到收货仓库！配置BusigetlgortbyworkFarm[workFarm:%s]" , work.getWorkFarm());
                }
                work.setWarehouseCode(shlgort);
                if (repeatMap.get(work.getPlanNo()) != null) {
                    return Result.error("C136(39):[index:%s]此行计划编号重复",index);
                }
                repeatMap.put(work.getPlanNo(), "1");
                if (StringUtil.isEmpty(work.getWorkGoodsNo())) {
                    return Result.error("C136(40):[workNo:%s]此行物料编号为空",work.getWorkNo());
                }
                if (CollectionUtils.isEmpty(work.getBusiWorkInfoList()) && "未完成".equals(work.getStatus())) {
                    return Result.error("C136(41):[index:%s]此行组件项目为空",work.getWorkNo());
                }
                List<BusiWorkInfo> busiWorkInfoList = work.getBusiWorkInfoList();
                if (!CollectionUtils.isEmpty(busiWorkInfoList)) {
                    for (BusiWorkInfo busiWorkInfo : busiWorkInfoList) {
                        if (StringUtil.isEmpty(busiWorkInfo.getFactory())) {
                            return Result.error("C136(42):[index:%s]此行组件工厂为空,订单号为:%s,组件为:%s" ,index,work.getWorkNo(),busiWorkInfo.getMaterialCode());
                        }
                        if (StringUtil.isEmpty(busiWorkInfo.getLgort())) {
                            return Result.error("C136(43):[index:%s]此行组件库存地点为空,订单号为:%s,组件为:%s",index,work.getWorkNo(),busiWorkInfo.getMaterialCode());
                        }
                    }
                }
                List<BusiWork> works = busiWorkService.lambdaQuery().eq(BusiWork::getWorkNo, work.getWorkNo()).list();
                for (BusiWork busiWork : works) {
                    if ("已生成配料单".equals(busiWork.getBcNo())) {
                        return Result.error("C136(44):[index:%s]已生成配料单",index);

                    }
                }
            }
            index = 0;
            for (BusiWorkPage work : list) {
                index++;
                List<BusiWork> works = busiWorkService.lambdaQuery().eq(BusiWork::getWorkNo, work.getWorkNo()).list();
                for (BusiWork busiWork : works) {
                    if (CollectionUtils.isEmpty(work.getBusiWorkInfoList())) {
                        busiWorkService.removeById(busiWork.getId());
                    } else {
                        busiWorkService.delMain(busiWork.getId());
                    }
                }
            }
            for (BusiWorkPage work : list) {
                BusiWork busiWork = new BusiWork();
                com.base.common.system.util.BeanUtils.copyBeanNotNull2Bean(work, busiWork);
                busiWorkService.saveMainall(busiWork, work.getBusiWorkInfoList(), work.getBusiProcessInfosList());
                int status = 0;
                if ("已完成".equals(work.getStatus())) {
                    status = 1;
                }
                wmsGoodsUtil.savebin("9999", busiWork.getWorkNo(), "300", status);
            }
            return Result.OK("数据导入成功！数据行数:" + list.size());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return Result.error("C136(45):文件导入失败:%s" , e.getMessage());
        }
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
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            MultipartFile file = entity.getValue();// 获取上传文件对象
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);
            try {
                Integer index = 0;
                Map<String, String> repeatMap = new HashMap<>();
                List<BusiWorkPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiWorkPage.class, params);
                for (BusiWorkPage work : list) {
                    index++;
                    if (StringUtil.isEmpty(work.getPlanNo())) {
                        return Result.error("C136(46):[index:%s]此行计划编号为空",index);
                    }
                    if (repeatMap.get(work.getPlanNo()) != null) {
                        return Result.error("C136(47):[index:%s]此行计划编号重复",index);
                    }
                    repeatMap.put(work.getPlanNo(), "1");
                    if (StringUtil.isEmpty(work.getWorkGoodsNo())) {
                        return Result.error("C136(48):[index:%s]此行物料编号为空",index);
                    }
                }
                index = 0;
                for (BusiWorkPage work : list) {
                    index++;
                    List<BusiWork> works = busiWorkService.lambdaQuery().eq(BusiWork::getWorkNo, work.getWorkNo()).list();
                    if (!CollectionUtils.isEmpty(works)) {
                        for (BusiWork busiWork : works) {
                            busiWorkService.delMain(busiWork.getId());
                        }
                    }
                }
                for (BusiWorkPage work : list) {
                    BusiWork busiWork = new BusiWork();
                    com.base.common.system.util.BeanUtils.copyBeanNotNull2Bean(work, busiWork);
                    busiWorkService.saveMain(busiWork, work.getBusiWorkInfoList());
                    int status = 0;
                    if ("已完成".equals(work.getStatus())) {
                        status = 1;
                    }
                    wmsGoodsUtil.savebin("9999", busiWork.getPlanNo(), "300", status);
                }
                return Result.OK("文件导入成功！数据行数:" + list.size());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.error("C136(49):文件导入失败:%s" , e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.error("C136(50):文件导入失败！");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/importExcelkouliao", method = RequestMethod.POST)
    public Result<?> importExcelkouliao(HttpServletRequest request, HttpServletResponse response) {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            MultipartFile file = entity.getValue();// 获取上传文件对象
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);
            try {
                Integer index = 0;
                Map<String, String> repeatMap = new HashMap<>();
                List<BusiWorkkouliaoPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiWorkkouliaoPage.class, params);
                for (BusiWorkkouliaoPage work : list) {
                    index++;
                    if (StringUtil.isEmpty(work.getWorkNo())) {
                        return Result.error( "C136(51):[index:%s]此行加工编号为空",index);
                    }
                    if (StringUtil.isEmpty(work.getLinkNo())) {
                        return Result.error("C136(52):[index:%s]此行关联编号为空",index);
                    }
                    if (repeatMap.get(work.getLinkNo()) != null) {
                        return Result.error("C136(53):[index:%s]此行关联编号重复",index);
                    }
                    repeatMap.put(work.getLinkNo(), "1");
                    List<BusiWork> works = busiWorkService.lambdaQuery().eq(BusiWork::getWorkNo, work.getWorkNo()).list();
                    if (CollectionUtils.isEmpty(works)) {
                        return Result.error("C136(54):[index:%s]此行加工编号不存在",index);
                    }
                    List<BusiWork> works1 = busiWorkService.lambdaQuery().eq(BusiWork::getLinkNo, work.getLinkNo()).list();
                    if (!CollectionUtils.isEmpty(works1)) {
                        return Result.error("C136(55):[index:%s]此行关联编号已存在",index);
                    }
                    String procode = work.getWorkNo();
                    QueryWrapper<BusiImBox> qw = new QueryWrapper<BusiImBox>();
                    qw.select("sum(pd_num) as pd_num");
                    qw.lambda().eq(BusiImBox::getType, "ruku");
                    qw.lambda().eq(BusiImBox::getProcode, procode);
                    BusiImBox box = busiImBoxMapper.selectOne(qw);
                    if (box != null) {
                        QueryWrapper<BusiImBox> qwtuiku = new QueryWrapper<BusiImBox>();
                        qwtuiku.select("sum(pd_num) as pd_num");
                        qwtuiku.lambda().eq(BusiImBox::getType, "tuiku");
                        qwtuiku.lambda().eq(BusiImBox::getProcode, procode);
                        BusiImBox boxtuiku = busiImBoxMapper.selectOne(qwtuiku);
                        BigDecimal tuikunum = BigDecimal.ZERO;
                        if (boxtuiku != null) {
                            tuikunum = boxtuiku.getPdNum();
                        }
                        BigDecimal koulnum = BigDecimal.ZERO;
                        List<BusiWork> workskoul = busiWorkService.lambdaQuery().eq(BusiWork::getPlanNo, procode).eq(BusiWork::getWorkLine, "扣料工单").list();
                        for (BusiWork busiWork : workskoul) {
                            koulnum = koulnum.add(busiWork.getPlanNum());
                        }
                        if (box.getPdNum().subtract(tuikunum).compareTo(work.getPlanNum().add(koulnum)) < 0) {
                            return com.base.common.api.vo.Result.error("C136(56):生产订单对应的箱码数量小于扣料数量:%s" , procode);
                        }
                    } else {
                        return Result.error("C136(57):[index:%s]此行没有入库箱码不能扣料",index);
                    }
                }
                index = 0;
                for (BusiWorkkouliaoPage work : list) {
                    busiWorkService.copyMain(work.getWorkNo(), work.getPlanNum(), "", "扣料工单", work.getLinkNo());
                }
                return Result.OK("文件导入成功！数据行数:" + list.size());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                    return Result.error("C136(58):文件导入失败:%s" , e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.error("C136(59):文件导入失败！");
    }
}
