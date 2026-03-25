package com.base.modules.lwwms.pdaapi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstantLW;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.*;
import com.base.modules.lwwms.LWWmsUtil;
import com.base.modules.lwwms.pda.entity.BusiLwPda01;
import com.base.modules.lwwms.pda.service.IBusiLwPda01Service;
import com.base.modules.lwwms.pdaapi.LWWmsCheckUtil;
import com.base.modules.lwwms.pdaapi.SqlUtil;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.lwwms.pdaapi.entity.ApiResultEntity;
import com.base.modules.lwwms.pdaapi.mapper.LWWmsPdaMapper;
import com.base.modules.lwwms.pdaapi.service.ILWWmsPdaService;
import com.base.modules.wms.base.entity.BasePdaTaskConf;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.impl.BusiStockWvServiceImpl;
import com.base.modules.wms.print.entity.PrintLog;
import com.base.modules.wms.print.entity.PrintServer;
import com.base.modules.wms.print.entity.PrintTemp;
import com.base.modules.wms.print.service.IPrintLogService;
import com.base.modules.wms.print.service.IPrintServerService;
import com.base.modules.wms.print.service.IPrintTempService;
import com.base.modules.wms.util.WmsCheckUtil;
import com.base.modules.wms.util.WmsUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.net.Socket;
import java.util.*;

@Service
@Slf4j
public class LWWmsPdaServiceImpl implements ILWWmsPdaService {

    @Autowired
    private LWWmsPdaMapper lwWmsPdaMapper;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private LWWmsCheckUtil lwWmsCheckUtil;

    @Autowired
    private IPrintServerService printServerService;

    @Autowired
    private IPrintTempService printTempService;
    @Autowired
    private IPrintLogService printLogService;

    @Autowired
    private IBusiLwPda01Service busiLwPda01Service;

    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private WmsCheckUtil wmsCheckUtil;

    @Override
    public Page<ApiResultEntity> queryListType01(Page<ApiResultEntity> page, HashMap<String, String> querymap, String listType,int pageNo,int pageSize) {
        Object obj = redisUtil.get(CommonConstant.PREFIX_TASK_CONF + listType);
        if (obj instanceof BasePdaTaskConf){

            BasePdaTaskConf basePdaTaskConf = (BasePdaTaskConf) obj;

            String querySql = WmsUtil.replaceParam(querymap,basePdaTaskConf);

            String isPage = basePdaTaskConf.getQuery10();
            String field = basePdaTaskConf.getQuery08();
            String seq = basePdaTaskConf.getQuery09();

            querySql = querySql.replaceAll("\\n", " ");

            querySql = querySql.replaceAll("\\t", " ");
            if(CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER)||
                    CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
            ){
                if ("1".equals(isPage)){
//                    String countSql = SqlUtil.getCountSql(querySql, null);
//                    List<ApiResultEntity> list = lwWmsPdaMapper.queryListTypelw02(countSql);
                    page.setTotal(1);
                    // 手工分页
                    // 计算需要跳过的条数
//                    long current = page.getCurrent();
//                    long size = page.getSize();
//                    long pageNo = (current-1) * size;
//                    String pageSql = " offset "+pageNo+" rows fetch next "+size+" rows only";
//                    querySql+=pageSql;
                    querySql = SqlUtil.CreatePageSql(SqlUtil.DATABSE_TYPE_SQLSERVER,querySql,null,pageNo,pageSize);

                }
                List<ApiResultEntity> list = lwWmsPdaMapper.queryListTypelw02(querySql);


                try {
                    list = LWWmsUtil.orderBySlg(list,field,seq);
                } catch (Exception e) {
                    log.info("排序方法执行错误");
                    e.printStackTrace();
                }
                page.setRecords(list);
                return page;
            }else if(CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
                Page<ApiResultEntity> apiResultEntityPage = lwWmsPdaMapper.queryListTypelw02(page, querySql);
                return apiResultEntityPage;
            }else if(CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)) {
                System.out.println("修改前--："+ querySql);
                //到货审核：CONVERT(VARCHAR(20),a.EXPECT_TIME,20)
                querySql = querySql.replace("CONVERT(VARCHAR(20),a.EXPECT_TIME,20)","TO_CHAR(a.EXPECT_TIME, 'YYYY-MM-DD HH24:MI:SS')");
                if (wmsCheckUtil.getProdHL()){
                    querySql = querySql.replace("AND A.TASK_STATUS = 'wwc'","AND A.TASK_STATUS in ('wwc','zxz')");
                }
                //下架：ISNULL
                querySql = querySql.replace("ISNULL","NVL");
                //汇总库存查询：AS
                querySql = querySql.replace(" as "," ");
                //汇总库存查询：<> ''
                querySql = querySql.replace("<> ''","IS NOT NULL");
                //综合功能 ： != ''
                querySql = querySql.replace("!= ''","IS NOT NULL");
                //综合功能 ： ZY LP
                querySql = querySql.replace("'ZY'","'zy'");
                querySql = querySql.replace("'LP'","'lp'");
                System.out.println("修改后--："+ querySql);
                Page<ApiResultEntity> apiResultEntityPage = lwWmsPdaMapper.queryListTypelw02(page, querySql);
                return apiResultEntityPage;
            }
        }
        return page;
    }
    @Override
    public Result<?> updaeTaskType01(ApiEntity apiEntity) throws Exception {
        Result<T> res = new Result<>();
        long start5 = System.currentTimeMillis();
        long start1 = System.currentTimeMillis();
        lwWmsCheckUtil.beforeSavecheck(apiEntity);
        long end1 = System.currentTimeMillis();
        log.info("任务完成检查接口操作类型耗时:"+apiEntity.getListType()+"耗时:"+(end1-start1)+"关联单号:"+apiEntity.getQuery01());
        long end5 = System.currentTimeMillis();
        log.info("移库检查耗时:"+(end5-start5));
        BusiLwPda01 busiLwPda01 = new BusiLwPda01();
        busiLwPda01.setQuery29(apiEntity.getListType());//操作类型
        busiLwPda01.setQuery01 (apiEntity.getQuery01());
        busiLwPda01.setQuery02(apiEntity.getQuery02());
        busiLwPda01.setQuery03(apiEntity.getQuery03());
        busiLwPda01.setQuery04(apiEntity.getQuery04());
        busiLwPda01.setQuery05(apiEntity.getQuery05());
        busiLwPda01.setQuery06(apiEntity.getQuery06());
        busiLwPda01.setQuery07(apiEntity.getQuery07());
        busiLwPda01.setQuery08(apiEntity.getQuery08());
        busiLwPda01.setQuery09(apiEntity.getQuery09());
        busiLwPda01.setQuery10(apiEntity.getQuery10());
        busiLwPda01.setQuery11(apiEntity.getQuery11());
        busiLwPda01.setQuery12(apiEntity.getQuery12());
        busiLwPda01.setQuery13(apiEntity.getQuery13());
        busiLwPda01.setQuery14(apiEntity.getQuery14());
        busiLwPda01.setQuery15(apiEntity.getQuery15());
        busiLwPda01.setQuery16(apiEntity.getQuery16());
        busiLwPda01.setQuery17(apiEntity.getQuery17());
        busiLwPda01.setQuery18(apiEntity.getQuery18());
        busiLwPda01.setQuery19(apiEntity.getQuery19());
        busiLwPda01.setQuery20(apiEntity.getQuery20());
        busiLwPda01.setQuery21(apiEntity.getQuery21());
        busiLwPda01.setQuery22(apiEntity.getQuery22());
        busiLwPda01.setQuery23(apiEntity.getQuery23());
        busiLwPda01.setQuery24(apiEntity.getQuery24());
        busiLwPda01.setQuery25(apiEntity.getQuery25());
        busiLwPda01.setQuery26(apiEntity.getQuery26());
        busiLwPda01.setQuery27(apiEntity.getQuery27());
        busiLwPda01.setQuery28(apiEntity.getQuery28());
        busiLwPda01.setQuery30(apiEntity.getQuery30());
        busiLwPda01Service.save(busiLwPda01);
        long start = System.currentTimeMillis();
        log.info("任务完成接口操作类型:"+apiEntity.getListType()+"关联单号:"+apiEntity.getQuery01()+" 开始时间:"+start);
        String isPrint = lwWmsCheckUtil.afterSave(apiEntity);
        long end = System.currentTimeMillis();
        log.info("任务完成接口操作类型耗时:"+apiEntity.getListType()+"耗时:"+(end-start)+"关联单号:"+apiEntity.getQuery01()+" 开始时间:"+start);
        if (StringUtils.isBlank(isPrint)) {
            return Result.OK("OK","操作成功");
        }else{
            res = (Result<T>) this.pdaPrint(apiEntity,isPrint);
        }
        return res;
    }
    @Override
    public Result<?> pdaPrint(ApiEntity apiEntity, String printQuery) throws InvocationTargetException, IllegalAccessException {
        //根据打印类型查询打印服务配置
        LambdaQueryWrapper<PrintServer> qwps = new LambdaQueryWrapper<>();
        qwps.eq(PrintServer::getPrintUser, apiEntity.getUserNO());
        qwps.eq(PrintServer::getFunModule, apiEntity.getListType());
        PrintServer printServer = printServerService.getOne(qwps, false);
        if (printServer == null) {
            return Result.error("S001(001):请配置打印服务");
        }
        //查询打印模板
        LambdaQueryWrapper<PrintTemp> qwpt = new LambdaQueryWrapper<>();
        qwpt.eq(PrintTemp::getTempNo, printServer.getTempNo());
        PrintTemp printTemp = printTempService.getOne(qwpt, false);
        if (printTemp == null) {
            return Result.error("S001(002):请配置打印模板");
        }
        String param1 = printTemp.getParam1();
        String param2 = printTemp.getParam2();
        String param3 = printTemp.getParam3();
        List<String> pringTemp = new ArrayList<>();
        List<String> list = new ArrayList<>();
        //组装打印数据
        String[] ss = printQuery.split(",");
        for (String s : ss) {
            list.add(s);
            String printdatacontent = printTemp.getTempData();
            try {
                if (StringUtils.isNotBlank(param1)) {
                    printTemp.setParam1(param1);
                }
                if (StringUtils.isNotBlank(param2)) {
                    printTemp.setParam2(param2);
                }
                if (StringUtils.isNotBlank(param3)) {
                    printTemp.setParam3(param3);
                }
                if(StringUtil.isNotEmpty(printTemp.getParam1())){
                    printTemp.setParam1(StringUtils.replace(printTemp.getParam1(), "{query01}", s));
                }
                if(StringUtil.isNotEmpty(printTemp.getParam2())){
                    printTemp.setParam2(StringUtils.replace(printTemp.getParam2(), "{query02}", apiEntity.getUserNO()));
                }
                if(StringUtil.isNotEmpty(printTemp.getParam3())){
                    printTemp.setParam3(StringUtils.replace(printTemp.getParam3(), "{query03}", apiEntity.getListType()));
                }
                 List<Map<String, Object>> maps = printTempService.getlistok(printTemp);
                for (Map<String, Object> map : maps) {
                    for (Map.Entry<String, Object> entry : map.entrySet()) {
                        String value = entry.getValue() != null ? entry.getValue().toString() : "";
                        printdatacontent = com.aliyun.oss.common.utils.StringUtils.replace(printdatacontent, "{" + entry.getKey().toLowerCase() + "}", value);
                    }
                }
                pringTemp.add(printdatacontent);
            } catch (Exception e) {
                log.info("打印命令错误",e);
            }
        }
        //打印
        String printRes = "";
        if (StringUtil.isNotEmpty(printServer.getPrtintUrl())) {
            for (String s : pringTemp) {
                if (printServer.getPrtintUrl().startsWith("http")) {
                    printRes = HttpUtils.doPost(printServer.getPrtintUrl(),s);
                } else  {
                    String printIp = printServer.getPrtintUrl().split(":")[0];
                    String printPort = printServer.getPrtintUrl().split(":")[1];
                    printRes = sendDataByTcp(printIp, printPort, s);
                }
                try{
                    //保存打印日志
                    PrintLog printLog = new PrintLog();
                    printLog.setPrintUser(apiEntity.getUserNO());
                    printLog.setTempNo(printTemp.getTempNo());
                    printLog.setPrtintUrl(printServer.getPrtintUrl());
                    printLog.setPrintCopy(1);
                    printLog.setPrintTime(DateUtils.getDate());
                    printLog.setPrintStatus(printRes);
                    printLog.setPrintData(s);
                    printLog.setPrintCopyFlag("1");
                    printLogService.save(printLog);
                } catch (Exception e) {

                }
            }
            return Result.OK("ok","后台打印成功");
        } else {
            try{
                //保存打印日志
                PrintLog printLog = new PrintLog();
                printLog.setPrintUser(apiEntity.getUserNO());
                printLog.setTempNo(printTemp.getTempNo());
                printLog.setPrtintUrl(printServer.getPrtintUrl());
                printLog.setPrintCopy(pringTemp.size());
                printLog.setPrintTime(DateUtils.getDate());
                printLog.setPrintStatus(printRes);
                printLog.setPrintData(pringTemp.toString());
                printLog.setPrintCopyFlag("1");
                printLogService.save(printLog);
            } catch (Exception e) {

            }
            return Result.OK("print", pringTemp);
        }
    }

    @Override
    public Result<?> pdaPrint2(ApiEntity apiEntity, String printQuery) throws InvocationTargetException, IllegalAccessException {
        //根据打印类型查询打印服务配置
        LambdaQueryWrapper<PrintServer> qwps = new LambdaQueryWrapper<>();
        qwps.eq(PrintServer::getPrintUser, apiEntity.getUserNO());
        qwps.eq(PrintServer::getFunModule, apiEntity.getListType());
        PrintServer printServer = printServerService.getOne(qwps, false);
        if (printServer == null) {
            return Result.error("S001(003):请配置打印服务");
        }
        //查询打印模板
        LambdaQueryWrapper<PrintTemp> qwpt = new LambdaQueryWrapper<>();
        qwpt.eq(PrintTemp::getTempNo, printServer.getTempNo());
        PrintTemp printTemp = printTempService.getOne(qwpt, false);
        if (printTemp == null) {
            return Result.error("S001(004):请配置打印模板");
        }
        List<String> pringTemp = new ArrayList<>();
        List<String> list = new ArrayList<>();
        //组装打印数据
        String[] ss = printQuery.split(",");
        for (String s : ss) {
            list.add(s);
            String printdatacontent = printTemp.getTempData();
            try {
                String sql = com.aliyun.oss.common.utils.StringUtils.replace(printTemp.getParam1(), "{query01}", s);
                List<Map<String, Object>> maps = printTempService.getlist2(printTemp.getTempNo(), sql);
                for (Map<String, Object> map : maps) {
                    for (Map.Entry<String, Object> entry : map.entrySet()) {
                        printdatacontent = com.aliyun.oss.common.utils.StringUtils.replace(printdatacontent, "{" + entry.getKey() + "}", entry.getValue() != null ? entry.getValue().toString() : "");
                    }
                }
                pringTemp.add(printdatacontent);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        //打印
        String printRes = "";
        if (StringUtil.isNotEmpty(printServer.getPrtintUrl())) {
            for (String s : pringTemp) {
                if (printServer.getPrtintUrl().startsWith("http")) {
                    printRes = HttpUtils.doPost(printServer.getPrtintUrl(),s);
                } else  {
                    String printIp = printServer.getPrtintUrl().split(":")[0];
                    String printPort = printServer.getPrtintUrl().split(":")[1];
                    printRes = sendDataByTcp(printIp, printPort, s);
                }
                try{
                    //保存打印日志
                    PrintLog printLog = new PrintLog();
                    printLog.setPrintUser(apiEntity.getUserNO());
                    printLog.setTempNo(printTemp.getTempNo());
                    printLog.setPrtintUrl(printServer.getPrtintUrl());
                    printLog.setPrintCopy(1);
                    printLog.setPrintTime(DateUtils.getDate());
                    printLog.setPrintStatus(printRes);
                    printLog.setPrintData(s);
                    printLog.setPrintCopyFlag("1");
                    printLogService.save(printLog);
                } catch (Exception e) {

                }
            }
            return Result.OK("ok","后台打印成功");
        } else {
            try{
                //保存打印日志
                PrintLog printLog = new PrintLog();
                printLog.setPrintUser(apiEntity.getUserNO());
                printLog.setTempNo(printTemp.getTempNo());
                printLog.setPrtintUrl(printServer.getPrtintUrl());
                printLog.setPrintCopy(1);
                printLog.setPrintTime(DateUtils.getDate());
                printLog.setPrintStatus(printRes);
                printLog.setPrintData(pringTemp.toString());
                printLog.setPrintCopyFlag("1");
                printLogService.save(printLog);
            } catch (Exception e) {

            }
            return Result.OK("print", pringTemp);
        }
    }


    public String sendDataByTcp(String printIp, String PrintPort, String printData) {
        try (   //创建客户端的Socket对象
                Socket socket = new Socket(printIp, Integer.parseInt(PrintPort));
                //获取输出流，写数据
                OutputStream outputStream = socket.getOutputStream()
        ){
            String zhiling = printData;
            outputStream.write(zhiling.getBytes());
            return "打印成功";
        } catch (Exception e) {
            return e.getMessage();
        }
    }
}
