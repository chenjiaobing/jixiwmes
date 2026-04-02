package com.base.modules.wms.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.common.util.StringUtil;
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.system.service.ISysRoleService;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseSupply;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseSupplyService;
import com.base.modules.wms.base.vo.BaseGoodsPage;
import com.base.modules.wms.base.vo.BaseUserPage;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.vo.BusiImPage;
import com.base.modules.wms.config.entity.ConfMatStorTypeMarked;
import com.base.modules.wms.config.entity.ConfWh;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.config.service.IConfMatStorTypeMarkedService;
import com.base.modules.wms.config.service.IConfWhService;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.base.entity.SysRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Component
public class WmsCheckUtil {
    @Autowired
    private WmsRedisUtil wmsRedisUtil;

    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private IConfWhService confWhService;

    @Autowired
    private IBaseSupplyService baseSupplyService;
    @Autowired
    private ISysRoleService sysRoleService;

    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private IConfMatStorTypeMarkedService confMatStorTypeMarkedService;

    @Autowired
    private IBusiOmService busiOmService;

    @Autowired
    private IBusiDayPlanService busiDayPlanService;
    @Autowired
    private IBusiStockFreezeService busiStockFreezeService;
      //校验拉单
    public void dataInterFaceCheck(String datatype,Object o) {
        //判断员工重要字段校验
        if("YGZLTB".equals(datatype)){
            BaseUserPage  baseUserPage =  (BaseUserPage) o;
            //查询仓库是否存在
            if(StringUtils.isNotEmpty(baseUserPage.getWarehouseCode())){
                LambdaQueryWrapper<ConfWh> qw = new LambdaQueryWrapper<>();
                qw.eq(ConfWh::getWarehouseCode,baseUserPage.getWarehouseCode());
                ConfWh confWh = confWhService.getOne(qw,false);
                if(confWh == null){
                    throw new JeecgBootException("T006(01):仓库不存在");
                }
            }else {
                   throw new JeecgBootException("T006(02):仓库为空");
            }


            String[] split = baseUserPage.getSelectedRole().split(",");
            String a = "";
            for (String s : split) {
                //查询角色
                LambdaQueryWrapper<SysRole> qw2 = new LambdaQueryWrapper<>();
                qw2.eq(SysRole::getId,s);
                SysRole sysRole = sysRoleService.getOne(qw2,false);
                if(sysRole == null){
                    if(StringUtil.isEmpty(a)){
                      a+=s;
                    }else {
                      a+= ","+s;
                    }
                }
            }
            if(StringUtil.isNotEmpty(a)){
                throw new JeecgBootException(String.format("T006(03):角色不存在%s", a));
            }

        }

        // 判断物料资料同步
         else if("SPTB".equals(datatype)){
            BaseGoodsPage  baseGoodsPage =  (BaseGoodsPage) o;
            if(StringUtils.isNotEmpty(baseGoodsPage.getSupplyNo())){
                LambdaQueryWrapper<BaseSupply> baseSupplyPageQw = new LambdaQueryWrapper<>();
                baseSupplyPageQw.eq(BaseSupply::getSupplyNo,baseGoodsPage.getSupplyNo());
                //查询供应商是否存在
                BaseSupply baseSupply = baseSupplyService.getOne(baseSupplyPageQw,false);
                if(baseSupply == null){
                    throw new JeecgBootException(String.format("T006(04):客户不存在%s",baseGoodsPage.getSupplyNo()));
                }
            }else {
                throw new JeecgBootException("T006(05):客户为空");
            }

            //查询物料分类是否存在
            if(StringUtils.isNotEmpty(baseGoodsPage.getSupplyNo())){
                LambdaQueryWrapper<ConfMatStorTypeMarked> ConfMatStorTypeMarkedQw = new LambdaQueryWrapper<>();
                ConfMatStorTypeMarkedQw.eq(ConfMatStorTypeMarked::getMatStorTypeNo,baseGoodsPage.getMaterialType());
                ConfMatStorTypeMarked one = confMatStorTypeMarkedService.getOne(ConfMatStorTypeMarkedQw,false);
                if(one == null){
                    throw new JeecgBootException(String.format("T006(06):%s物料分类不存在",baseGoodsPage.getMaterialType()));
                }
            }else {
                throw new JeecgBootException("T006(07):物料分类为空");
            }

            //查询仓库是否存在
            if(StringUtils.isNotEmpty(baseGoodsPage.getWarehouseCode())){
                LambdaQueryWrapper<ConfWh> qw = new LambdaQueryWrapper<>();
                qw.eq(ConfWh::getWarehouseCode,baseGoodsPage.getWarehouseCode());
                ConfWh confWh = confWhService.getOne(qw,false);
                if(confWh == null){
                    throw new JeecgBootException(String.format("T006(08):%s仓库不存在",baseGoodsPage.getWarehouseCode()));
                }
            }else {
                throw new JeecgBootException("T006(09):仓库为空");
            }


            //判断TO_C订单同步
        }else if("TCDJTB".equals(datatype)){
            BusiDayPlan busiDayPlan =  (BusiDayPlan) o;
             //查询仓库
            if(StringUtils.isNotEmpty(busiDayPlan.getWarehouseCode())){
                LambdaQueryWrapper<ConfWh> qw = new LambdaQueryWrapper<>();
                qw.eq(ConfWh::getWarehouseCode,busiDayPlan.getWarehouseCode());
                ConfWh confWh = confWhService.getOne(qw,false);
                if(confWh == null){
                    throw new JeecgBootException(String.format("T006(10):%s仓库不存在",busiDayPlan.getWarehouseCode()));
                }
            }else {
                throw new JeecgBootException("T006(11):仓库为空");
            }


            //供应商
            if(StringUtils.isNotEmpty(busiDayPlan.getSupCusCode())){
                LambdaQueryWrapper<BaseSupply> baseSupplyPageQw = new LambdaQueryWrapper<>();
                baseSupplyPageQw.eq(BaseSupply::getSupplyNo,busiDayPlan.getSupCusCode());
                //查询供应商是否存在
                BaseSupply baseSupply = baseSupplyService.getOne(baseSupplyPageQw,false);
                if(baseSupply == null){
                    throw new JeecgBootException(String.format("T006(12):%s客户不存在",busiDayPlan.getSupCusCode()));
                }
            }else {
                throw new JeecgBootException("T006(13):客户为空");
            }


            //查询物料
            if(StringUtils.isNotEmpty(busiDayPlan.getPartCode())){
                LambdaQueryWrapper<BaseGoods> basegoodsqw = new LambdaQueryWrapper<>();
                basegoodsqw.eq(BaseGoods::getMaterialCode,busiDayPlan.getPartCode());
                //查询物料
                BaseGoods baseGoods = baseGoodsService.getOne(basegoodsqw,false);
                if(baseGoods == null){

                    throw new JeecgBootException(String.format("T006(14):%s物料不存在",busiDayPlan.getPartCode()));
                }
            }else {
                throw new JeecgBootException("T006(15):物料为空");
            }

        //判断TO_B订单同步入库
        }else if("TBDJTBRK".equals(datatype)){
            BusiImPage busiImPage =  (BusiImPage) o;
            //查询仓库
            if(StringUtils.isNotEmpty(busiImPage.getWarehouseCode())){
                LambdaQueryWrapper<ConfWh> qw = new LambdaQueryWrapper<>();
                qw.eq(ConfWh::getWarehouseCode,busiImPage.getWarehouseCode());
                ConfWh confWh = confWhService.getOne(qw,false);
                if(confWh == null){
                    throw new JeecgBootException(String.format("T006(16):%s仓库不存在",busiImPage.getWarehouseCode()));
                }
            }else {
                throw new JeecgBootException("T006(17):仓库为空");
            }

            //供应商
            if(StringUtils.isNotEmpty(busiImPage.getSupplierCode())){
                LambdaQueryWrapper<BaseSupply> baseSupplyPageQw = new LambdaQueryWrapper<>();
                baseSupplyPageQw.eq(BaseSupply::getSupplyNo,busiImPage.getSupplierCode());
                //查询供应商是否存在
                BaseSupply baseSupply = baseSupplyService.getOne(baseSupplyPageQw,false);
                if(baseSupply != null){
                    throw new JeecgBootException(String.format("T006(18):%s客户不存在",busiImPage.getSupplierCode()));
                }
            }else {
                throw new JeecgBootException("T006(19):客户为空");
            }

            //物料
            List<BusiImInfo> busiImInfoList = busiImPage.getBusiImInfoList();
            for (BusiImInfo busiImInfo : busiImInfoList) {
                if(StringUtils.isNotEmpty(busiImInfo.getMaterialCode())){
                    LambdaQueryWrapper<BaseGoods> basegoodsqw = new LambdaQueryWrapper<>();
                    basegoodsqw.eq(BaseGoods::getMaterialCode,busiImInfo.getMaterialCode());
                    //查询物料
                    BaseGoods baseGoods = baseGoodsService.getOne(basegoodsqw,false);
                    if(baseGoods != null){
                        throw new JeecgBootException(String.format("T006(20):%s物料不存在",busiImInfo.getMaterialCode()));
                    }
                }else {
                    throw new JeecgBootException("T006(21):物料为空");
                }
            }
        }
    }


    //查询字典方法
    public Boolean getZdjy(){
        boolean a = false;
        List<SysDictItem> list = new ArrayList<>();
        LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
        query.eq(SysDict::getDictCode,"projectdistinction");
        SysDict sysDict = sysDictService.getOne(query,false);
        if(sysDict != null){
           a = true;
        }
        return a;
    }
    /**
     *
     * @return true 瞭望项目
     */
    public Boolean getProdLw(){
        String prod = sysDictService.queryDictTextByKey(DICT_CODE_LW_PROD, BASE_PROD_LW);
        return StringUtils.isNotBlank(prod);
    }
    /**
     *
     * @return true 瞭望发料
     */
    public Boolean getProdLwFaliao(){
        String prod = sysDictService.queryDictTextByKey(DICT_CODE_LW_PROD, "LWFALIAO");
        return StringUtils.isNotBlank(prod);
    }

    /**
     *
     * @return true 慧联项目
     */
    public Boolean getProdHL(){
        String prod = sysDictService.queryDictTextByKey(DICT_CODE_HL_PROD, BASE_PROD_HL);
        return StringUtils.isNotBlank(prod);
    }

    /**
     *
     * @return true 松下项目
     */
    public Boolean getProdSXMD(){
        String prod = sysDictService.queryDictTextByKey(DICT_CODE_HL_PROD, BASE_PROD_HL);
        return StringUtils.isNotBlank(prod);
    }


    //二次分拣篮子号
    public List<BusiDayPlan> getxgecfj(String linkNo){
        List<BusiDayPlan> result = new ArrayList<>();
        HashMap<String,String> map = new HashMap();
        //查询出库主表
        LambdaQueryWrapper<BusiOm> qw2 = new LambdaQueryWrapper<>();
        qw2.eq(BusiOm::getOmNo,linkNo);
        BusiOm busiOm = busiOmService.getOne(qw2,false);
        List<BusiDayPlan> taskList = new ArrayList<>();
        //查询仓库是否开启了状态审批
        ConfWhControl confWhControl = (ConfWhControl)wmsRedisUtil.queryConfTableType("conf_wh_control", busiOm.getWarehouseCode(), null, null, null, null, null, null, null, null, null);
        if(confWhControl != null) {
            if (StringUtils.isNotEmpty(confWhControl.getTallyType()) && "1".equals(confWhControl.getTallyType())) {
                LambdaQueryWrapper<BusiDayPlan> qwBusiDayPlan = new LambdaQueryWrapper<>();
                qwBusiDayPlan.eq(BusiDayPlan::getBcNo,linkNo);
                qwBusiDayPlan.and(wq -> wq
                        .eq(BusiDayPlan::getCustomsStatus,"清关完成").or().isNull(BusiDayPlan::getCustomsStatus));
                qwBusiDayPlan.and(wq -> wq
                        .eq(BusiDayPlan::getOrderIntercept,"订单拦截取消").or().isNull(BusiDayPlan::getOrderIntercept));
                taskList = busiDayPlanService.list(qwBusiDayPlan);
            }else {
                LambdaQueryWrapper<BusiDayPlan> qwBusiDayPlan = new LambdaQueryWrapper<>();
                qwBusiDayPlan.eq(BusiDayPlan::getBcNo,linkNo);
                taskList = busiDayPlanService.list(qwBusiDayPlan);
            }
        }else {
            LambdaQueryWrapper<BusiDayPlan> qwBusiDayPlan = new LambdaQueryWrapper<>();
            qwBusiDayPlan.eq(BusiDayPlan::getBcNo,linkNo);
            taskList = busiDayPlanService.list(qwBusiDayPlan);
        }
        int nextStack = 1;
        LambdaQueryWrapper<BusiTaskIm> qwTaskImstack = new LambdaQueryWrapper<>();
        qwTaskImstack.eq(BusiTaskIm::getLinkNo, linkNo);
        qwTaskImstack.eq(BusiTaskIm::getTaskType, "fanbao");
        List<BusiTaskIm> liststack = busiTaskImService.list(qwTaskImstack);
        List<BusiDayPlan> liststackres = new ArrayList<>();
        for (BusiTaskIm taskIm : liststack) {
            map.put(taskIm.getExpressNo(),taskIm.getStackNo());
        }
        nextStack = map.size()+1;
        for (BusiDayPlan busiDayPlan : taskList) {
            busiDayPlan.setStaCode("");

            String expressNo = busiDayPlan.getExpressNo();
            try{
                String StackNo = map.get(expressNo);
                if(StringUtil.isNotEmpty(StackNo)){
                    busiDayPlan.setStaCode(StackNo);
                }
            }catch (Exception e){
                e.printStackTrace();
            }

            liststackres.add(busiDayPlan);
        }

        for (BusiDayPlan liststackre : liststackres) {
            if(StringUtil.isEmpty(liststackre.getBasketNo())){
                String expressNo = liststackre.getExpressNo();
                try{
                    String StackNo = map.get(expressNo);
                    if(StringUtil.isNotEmpty(StackNo)){
                        liststackre.setBasketNo(StackNo);
                    }else{
                        //String stackno = "AA"+StringUtil.leftPad(nextStack,4,'0');
                        String stackno = StringUtil.leftPad(nextStack,2,'0');
                        nextStack = nextStack +1;
                        map.put(expressNo,stackno);
                        liststackre.setBasketNo(stackno);
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
            result.add(liststackre);
        }
        return result;
    }


    /**
     * 分割字符串
     * @param info  报文
     * @param begin  替换开始值
     * @param end    替换结束值
     * @return
     */
    public List<String> getChildMsgByParent(String info,String begin,String end){
        //通过起始字符拆分成数组
        String[] split = info.split(begin);
        List<String> list = new ArrayList<>();
        //遍历，从第二个元素开始取值（第一个元素为无效元素）
        for (int i = 1; i < split.length; i++) {
            String str = split[i].substring(0,split[i].lastIndexOf(end)+end.length());
            if (str.length() > end.length()) {
                list.add(str.substring(0, str.length() - 1));
            }
        }
        return list;
    }


    /**
     *
     * @param type
     * @return true 不排除
     */
    public boolean getIsGenTaskByType(String type) {
        String s = null;
        try {
            s = sysDictService.queryDictTextByKey(CommonConstantLW.DICT_PC_GEN_JIPEI, type);
        } catch (Exception e) {
        }
        return StringUtils.isBlank(s);
    }
    /**
     *
     * @param type
     * @return true 不排除
     */
    public boolean getIsPrintChaiXiangBox(String type) {
        String s = null;
        try {
            s = sysDictService.queryDictTextByKey(CommonConstantLW.DICT_PC_PRINT_BOX, type);
        } catch (Exception e) {
        }
        return StringUtils.isBlank(s);
    }

    public boolean checkStockFreeze(String stackNo) {
        return busiStockFreezeService.checkStockFreeze(stackNo);
    }

    public boolean getIsFaliaoNewBoxNo(String type) {
        String s = null;
        try {
            s = sysDictService.queryDictTextByKey(CommonConstantLW.DICT_PC_GEN_FALIAO_NEW_BOX_NO, type);
        } catch (Exception e) {
        }
        return StringUtils.isNotBlank(s);
    }
}
