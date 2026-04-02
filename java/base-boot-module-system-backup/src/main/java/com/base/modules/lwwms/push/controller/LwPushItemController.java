package com.base.modules.lwwms.push.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoApiLog;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.common.util.UUIDGenerator;
import com.base.common.util.lwutil.ReqSrmParamBO;
import com.base.common.util.lwutil.ReqSrmZhiJianBO;
import com.base.common.util.lwutil.ReqSrmZhiJianListBO;
import com.base.common.util.lwutil.RetDataBO;
import com.base.modules.lwwms.push.entity.LwPushItem;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.busi.entity.BusiStockFreeze;
import com.base.modules.wms.busi.entity.BusiTaskImHis;
import com.base.modules.wms.busi.entity.BusiTaskYikuHis;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.service.IBusiStockFreezeService;
import com.base.modules.wms.busi.service.IBusiTaskImHisService;
import com.base.modules.wms.busi.service.IBusiTaskYikuHisService;
import com.base.modules.wms.busi.webapi.entity.ApiPostPage;
import com.base.modules.wms.di.service.IDiItDsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 数据推送表
 * @Author: base-boot
 * @Date: 2023-05-24
 * @Version: V1.0
 */
@Api(tags = "数据推送表")
@RestController
@RequestMapping("/push/lwPushItem")
@Slf4j
public class LwPushItemController extends BaseController<LwPushItem, ILwPushItemService> {
    @Autowired
    private ILwPushItemService lwPushItemService;
    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IBusiStockFreezeService busiStockFreezeService;
    @Autowired
    private IBusiTaskYikuHisService busiTaskYikuHisService;

    /**
     * 分页列表查询
     *
     * @param lwPushItem
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "数据推送表-分页列表查询")
    @ApiOperation(value = "数据推送表-分页列表查询", notes = "数据推送表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(LwPushItem lwPushItem,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<LwPushItem> queryWrapper = QueryGenerator.initQueryWrapper(lwPushItem, req.getParameterMap());
        Page<LwPushItem> page = new Page<LwPushItem>(pageNo, pageSize);
        IPage<LwPushItem> pageList = lwPushItemService.page(page, queryWrapper);
        return Result.OK(pageList);
    }
    @AutoLog(value = "移库")
    @ApiOperation(value = "移库", notes = "移库")
    @PostMapping(value = "/postdatayk")
    public  Result<?> postdatayk(@RequestBody ApiPostPage apiPostPage, HttpServletRequest req) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userName = "";
        if(sysUser!=null){
            userName = sysUser.getUsername();
        }
        String gongdancangku =  "9999";
        try{
            String gongdancangkutemp = sysDictService.getTextByCode("busiyikuconfig", "gongdancangku");
            if(StringUtil.isNotEmpty(gongdancangkutemp)){
                gongdancangku =  gongdancangkutemp;
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        List<ApiEntity> list01 = apiPostPage.getList01();
        for (ApiEntity apiEntity : list01) {
            BusiTaskYikuHis byId = busiTaskYikuHisService.getById(apiEntity.getId());
            if (gongdancangku.contains( byId.getWarehouseCode()) ||
                    (StringUtil.isNotEmpty(byId.getAttr1()) && gongdancangku.contains( byId.getAttr1()))) {
                lwPushItemService.postData261or262ByOne(byId, userName);
            } else {
                lwPushItemService.postDataYKByOne(byId, userName);
            }
        }
        return Result.OK("推送成功，请刷新页面查看消息");
    }

    @AutoLog(value = "凭证推送到SAP")
    @ApiOperation(value = "凭证推送到SAP", notes = "凭证推送到SAP")
    @PostMapping(value = "/posttosap")
    public  Result<?> postToSAP(@RequestBody ApiPostPage apiPostPage, HttpServletRequest req) {
        String singlepost = sysDictService.queryDictTextByKey("post_data_rule", "allorsingle");//single
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userName = "";
        if(sysUser!=null){
            userName = sysUser.getUsername();
        }
        List<ApiEntity> list01 = apiPostPage.getList01();
        List<BusiTaskImHis> list = new ArrayList<>();
        for (ApiEntity apiEntity : list01) {
            BusiTaskImHis byId = busiTaskImHisService.getById(apiEntity.getId());
            if (StringUtil.isEmpty(byId.getDealStatus())) {
                if("single".equals(singlepost)){
                    String id = byId.getId();
                    String linkNo = byId.getLinkNo();
                    String ruleNokey = byId.getTaskType() + byId.getLinkType();
                    String ruleNo = sysDictService.queryDictTextByKey("ruleNoBytask_typelink_type", ruleNokey);
                    lwPushItemService.postDataToSap(linkNo, ruleNo, id, userName);
                }else{
                    list.add(byId);
                }
            }
        }
        if (!CollectionUtils.isEmpty(list)) {
            Map<String, List<BusiTaskImHis>> hisMap = list.stream().collect(Collectors.groupingBy(item -> item.getLinkNo() + item.getTaskType() + item.getLinkType()));
            for (Map.Entry<String, List<BusiTaskImHis>> mentry : hisMap.entrySet()) {
                List<BusiTaskImHis> tmpList = mentry.getValue();
                BusiTaskImHis task = tmpList.get(0);
                String linkNo = task.getLinkNo();
                String ruleNokey = task.getTaskType() + task.getLinkType();
                String ruleNo = sysDictService.queryDictTextByKey("ruleNoBytask_typelink_type", ruleNokey);
                lwPushItemService.postDataToSap(linkNo, ruleNo, "", userName);
            }
        }
        return Result.OK("推送成功，请刷新页面查看消息");
    }


    @AutoLog(value = "冻结和解冻提交SAP")
    @ApiOperation(value = "冻结和解冻提交SAP", notes = "冻结和解冻提交SAP")
    @PostMapping(value = "/postdata")
    public  Result<?> postdata(@RequestBody ApiPostPage apiPostPage, HttpServletRequest req) {

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userName = "";
        if(sysUser!=null){
            userName = sysUser.getUsername();
        }
        String sourceType = apiPostPage.getSourceType();
        List<ApiEntity> list01 = apiPostPage.getList01();
        List<BusiStockFreeze> djList = new ArrayList<>();
        List<BusiStockFreeze> jdList = new ArrayList<>();
        if (sourceType.equals("djdjdd")) {
            for (ApiEntity apiEntity : list01) {
                BusiStockFreeze byId = busiStockFreezeService.getById(apiEntity.getId());
                if (StringUtil.isEmpty(byId.getAttr5())
                        && CommonConstant.ACT_STATUS_SPTG.equals(byId.getActStatus())
                        && "0".equals(byId.getFreezeStatus())) {
                    djList.add(byId);
                } else if (StringUtil.isNotEmpty(byId.getAttr5())
                        && StringUtil.isEmpty(byId.getAttr6())
                        && CommonConstant.ACT_STATUS_SPTG.equals(byId.getActStatus())
                        && "1".equals(byId.getFreezeStatus())
                        && StringUtil.isNotEmpty(byId.getJdUser())) {
                    jdList.add(byId);
                }
            }
            if (!CollectionUtils.isEmpty(djList)) {//冻结
                lwPushItemService.postDataDJJD(djList, "170", userName);
            }
            if (!CollectionUtils.isEmpty(jdList)) {//解冻
                lwPushItemService.postDataDJJD(jdList, "180", userName);
            }
        }
        return Result.OK("推送成功，请刷新页面查看消息");
    }

    /**
     * 添加
     *
     * @param lwPushItem
     * @return
     */
    @AutoLog(value = "数据推送表-添加")
    @ApiOperation(value = "数据推送表-添加", notes = "数据推送表-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody LwPushItem lwPushItem) {
        lwPushItemService.save(lwPushItem);
        return Result.OK("添加成功！");
    }


    /**
     * MMI041  物料凭证冲销接口
     *
     * @return
     */
//	 @AutoLog(value = "数据推送表-添加")
    //箱码查询接口
    @AutoApiLog(value = "物料凭证冲销")
    @ApiOperation(value = "物料凭证冲销接口", notes = "物料凭证冲销接口")
    @PostMapping(value = "/callMIGO")
    public  Result<?> callMIGO(@RequestParam(name = "linkno", required = true) String linkno,
                                           @RequestParam(name = "ruleno", required = false) String ruleno
    ) {
        //获取历史任务
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userName = "";
        if(sysUser!=null){
            userName = sysUser.getUsername();
        }
        LambdaQueryWrapper<BusiTaskImHis> busiTaskImHisLambdaQueryWrapper = new LambdaQueryWrapper<>();
        busiTaskImHisLambdaQueryWrapper.eq(BusiTaskImHis::getLinkNo, linkno);
        busiTaskImHisLambdaQueryWrapper.ne(BusiTaskImHis::getOmsOrderid, "");
        busiTaskImHisLambdaQueryWrapper.isNotNull(BusiTaskImHis::getOmsOrderid);
        List<BusiTaskImHis> busiTaskImHis = busiTaskImHisService.list(busiTaskImHisLambdaQueryWrapper);
        if (CollectionUtils.isEmpty(busiTaskImHis)) {
            return Result.error("C003(01):无需冲销");
        } else {
            String omsid = busiTaskImHis.get(0).getOmsOrderid();
            if (StringUtil.isEmpty(omsid)) {
                return Result.error("C003(02):无需冲销");
            } else {
                String mblnr = omsid.split("/")[0];
                String mjahr = omsid.split("/")[1];
                JSONObject object = new JSONObject();
                object.put("mblnr", mblnr);
                object.put("mjahr", mjahr);
                RetDataBO retDataBO = lwPushItemService.callSapMIGO(object, UUIDGenerator.generate(),userName);
                if ("S".equals(retDataBO.getMsgty())) {
                    for (BusiTaskImHis taskImHis : busiTaskImHis) {
                        taskImHis.setExpressNo(retDataBO.getSapnum());
                        taskImHis.setDealStatus(retDataBO.getMsgtx());
                        busiTaskImHisService.updateById(taskImHis);
                    }
                } else {
                    for (BusiTaskImHis taskImHis : busiTaskImHis) {
                        taskImHis.setOmsOrderid(retDataBO.getMsgtx());
                        busiTaskImHisService.updateById(taskImHis);
                    }
                }
                return Result.OK(retDataBO);
            }
        }
    }

    /**
     * 添加
     *
     * @return
     */
    @AutoLog(value = "数据推送表vl02n-添加")
    @ApiOperation(value = "数据推送表vl02n-添加", notes = "数据推送表vl02n-添加")
    @GetMapping(value = "/vl02n")
    public  Result<?> vl02n(@RequestParam(name = "linkno", required = true) String linkno,
                                        @RequestParam(name = "ruleno", required = false) String ruleno,
                                        @RequestParam(name = "chongxiao", required = false) String chongxiao) {
        //获取历史任务
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userName = "";
        if(sysUser!=null){
            userName = sysUser.getUsername();
        }
        lwPushItemService.vl02n(linkno, ruleno, chongxiao,userName);
        return Result.OK("操作成功");

    }

//    /**
//     * 添加
//     *
//     * @return
//     */
//    @AutoLog(value = "数据推送表-添加")
//    @ApiOperation(value = "数据推送表-添加", notes = "数据推送表-添加")
//    @GetMapping(value = "/zk")
//    public synchronized void zk(@RequestParam(name = "linkno", required = false) String linkno,
//                                @RequestParam(name = "ruleno", required = true) String ruleno) {
//        lwPushItemService.zk(linkno, ruleno);
//    }


    /**
     * 添加
     *
     * @return
     */
    @AutoLog(value = "数据推送表-添加")
    @ApiOperation(value = "数据推送表-添加", notes = "数据推送表-添加")
    @GetMapping(value = "/migo")
    public  Result<?> migo(@RequestParam(name = "linkno", required = false) String linkno,
                                       @RequestParam(name = "ruleno", required = true) String ruleno) {

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String username = "";
        if(sysUser!=null){
            username = sysUser.getUsername();
        }
        lwPushItemService.postDataToSap(linkno, ruleno, "", username);
        return Result.OK("操作成功");
    }

    /**
     * 添加
     *
     * @return
     */
    @AutoLog(value = "数据推送表-添加")
    @ApiOperation(value = "数据推送表-添加", notes = "数据推送表-添加")
    @GetMapping(value = "/srmtest")
    public  Result<?> srmdh(@RequestParam(name = "dn", required = false) String dn) {
        List<ReqSrmZhiJianBO> list2 = new ArrayList<>();
        ReqSrmZhiJianBO bo = new ReqSrmZhiJianBO();
        ReqSrmZhiJianListBO reqSrmZhiJianListBO = new ReqSrmZhiJianListBO();
        bo.setSupplierCode("1000132");//供应商编码
        bo.setSupplierName("南宁燎旺");//供应商名称
        bo.setCompany("南宁燎旺公司");//公司名称
        bo.setCheckStartDate("2023-09-23-16:22");
        bo.setCheckEndDate("2023-09-23-16:22");
        reqSrmZhiJianListBO.setCheckType("全检");
        reqSrmZhiJianListBO.setBadReasons("外观不良");
        list2.add(bo);
        List<ReqSrmZhiJianListBO> itemList = new ArrayList<>();
        itemList.add(reqSrmZhiJianListBO);
        bo.setItemList(itemList);
        list2.add(bo);
        String s2 = lwPushItemService.callSrmArrivalZhiJian(list2);
        return Result.OK("推送质检成功！");
    }

    /**
     * 编辑
     *
     * @param lwPushItem
     * @return
     */
    @AutoLog(value = "数据推送表-编辑")
    @ApiOperation(value = "数据推送表-编辑", notes = "数据推送表-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody LwPushItem lwPushItem) {
        lwPushItemService.updateById(lwPushItem);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "数据推送表-通过id删除")
    @ApiOperation(value = "数据推送表-通过id删除", notes = "数据推送表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        lwPushItemService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "数据推送表-批量删除")
    @ApiOperation(value = "数据推送表-批量删除", notes = "数据推送表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.lwPushItemService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "数据推送表-通过id查询")
    @ApiOperation(value = "数据推送表-通过id查询", notes = "数据推送表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        LwPushItem lwPushItem = lwPushItemService.getById(id);
        if (lwPushItem == null) {
            return Result.error("C003(03):未找到对应数据");

        }
        return Result.OK(lwPushItem);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param lwPushItem
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LwPushItem lwPushItem) {
        return super.exportXls(request, lwPushItem, LwPushItem.class, "数据推送表");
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
        return super.importExcel(request, response, LwPushItem.class);
    }

}
