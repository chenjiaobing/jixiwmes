package com.base.boot.basecloud.wms.basic.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.boot.basecloud.wms.basic.entity.BaseGoodsTransportStor;
import com.base.common.util.DateUtils;
import com.base.common.util.HttpUtils;
import com.base.common.util.StringUtil;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.print.entity.PrintLog;
import com.base.modules.wms.print.entity.PrintServer;
import com.base.modules.wms.print.entity.PrintTemp;
import com.base.modules.wms.print.service.IPrintLogService;
import com.base.modules.wms.print.service.IPrintServerService;
import com.base.modules.wms.print.service.IPrintTempService;
import com.base.boot.basecloud.wms.basic.service.IBaseGoodsTransportStorService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.OutputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.base.entity.BaseGoodsTransportStor;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.print.entity.PrintLog;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.print.entity.PrintServer;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.print.entity.PrintTemp;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.print.service.IPrintLogService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.print.service.IPrintServerService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.print.service.IPrintTempService;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Component
@Slf4j
public class WmsPrintUtil {

    ExecutorService executor = Executors.newFixedThreadPool(100);


     private IPrintServerService printServerService;
     private IPrintTempService printTempService;

     private IPrintLogService printLogService;
    
    // TODO: WmsGoodsUtil 已暂时移除，待重构为 Feign Client 版本
    
    @Autowired
    private IBaseGoodsTransportStorService goodsTransportStorService;

    public PrintTemp printZpl(String username, String moduleName) {
        PrintTemp printTemp = null;
        //根据法印服务器获取打印的服务器
        LambdaQueryWrapper<PrintServer> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(username)) {
            queryWrapper.eq(PrintServer::getPrintUser, username);
        }
        queryWrapper.eq(PrintServer::getFunModule, moduleName);
        PrintServer one = printServerService.getOne(queryWrapper);
        if (one != null) {
            LambdaQueryWrapper<PrintTemp> pt = new LambdaQueryWrapper<>();
            pt.eq(PrintTemp::getTempNo, one.getTempNo());
            printTemp = printTempService.getOne(pt);
        }
        return printTemp;

    }

    public void printByHttpOrTcp(String username, String moduleName, String dataId) {
        //根据用户
        if (StringUtil.isNotEmpty(username)) {
            LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            username = user.getUsername();
        }
        //获取打印服务
        LambdaQueryWrapper<PrintServer> queryWrapper = new LambdaQueryWrapper<>();
//        queryWrapper.eq(PrintServer::getPrintUser, username);  // 配置用户太麻烦 直接取消权限控制
        queryWrapper.eq(PrintServer::getFunModule, moduleName);
        PrintServer printServer = printServerService.getOne(queryWrapper, false);
        //获取打印模板
        LambdaQueryWrapper<PrintTemp> pt = new LambdaQueryWrapper<>();
        pt.eq(PrintTemp::getTempNo, printServer.getTempNo());
        PrintTemp printTemp = printTempService.getOne(pt);
        //组装打印数据
        String printdatacontent = printTemp.getTempData();
        try {
            String sql = com.aliyun.oss.common.utils.StringUtils.replace(printTemp.getParam1(), "{query01}", dataId);
            List<Map<String, Object>> maps = printTempService.getlist2(printTemp.getTempNo(), sql);
            for (Map<String, Object> map : maps) {
                for (Map.Entry<String, Object> entry : map.entrySet()) {
                    printdatacontent = com.aliyun.oss.common.utils.StringUtils.replace(printdatacontent, "{" + entry.getKey() + "}", entry.getValue() != null ? entry.getValue().toString() : "");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        //打印
        String printRes = "";
        if (StringUtil.isNotEmpty(printServer.getPrtintUrl())) {
            if (printServer.getPrtintUrl().startsWith("http")) {
                printRes = HttpUtils.doPost(printServer.getPrtintUrl(),printdatacontent);
            } else {
                String printIp = printServer.getPrtintUrl().split(":")[0];
                String printPort = printServer.getPrtintUrl().split(":")[1];
                printRes = sendDataByTcp(printIp, printPort, printdatacontent);
            }
        }
        //保存打印日志
        PrintLog printLog = new PrintLog();
        printLog.setPrintUser(username);
        printLog.setTempNo(printTemp.getTempNo());
        printLog.setPrtintUrl(printServer.getPrtintUrl());
        printLog.setPrintCopy(1);
        printLog.setPrintTime(DateUtils.getDate());
        printLog.setPrintStatus(printRes);
        printLog.setPrintData(printdatacontent);
        printLog.setPrintCopyFlag("1");
        printLogService.save(printLog);
    }

    public String sendDataByTcp(String printIp, String PrintPort, String printData) {
        try (   //创建客户端的Socket对象
                Socket socket = new Socket(printIp, Integer.parseInt(PrintPort));
                //获取输出流，写数据
                OutputStream outputStream = socket.getOutputStream()

        ){

            outputStream.write(printData.getBytes());

            return "打印成功";
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public BigDecimal countTpsum(String whno, String tarType, String materialCode, String supplyNo, BigDecimal planNum) {
        // TODO: WmsGoodsUtil 已暂时移除，改用 goodsTransportStorService
        // BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTrans(whno, materialCode, supplyNo, tarType);
        BaseGoodsTransportStor transportStor = goodsTransportStorService.getOne(new LambdaQueryWrapper<BaseGoodsTransportStor>()
            .eq(BaseGoodsTransportStor::getWarehouseCode, whno)
            .eq(BaseGoodsTransportStor::getMaterialCode, materialCode)
            .eq(BaseGoodsTransportStor::getSupplyNo, supplyNo)
            .eq(BaseGoodsTransportStor::getStorTypeNo, tarType));
        
        if (transportStor == null) {
            log.warn("未找到物料装运信息：whno={}, materialCode={}, supplyNo={}, tarType={}", whno, materialCode, supplyNo, tarType);
            return planNum; // 返回原值
        }
        
        BigDecimal transportNum1 = new BigDecimal(transportStor.getTransportNum1());
        log.info("生成盛具计划数据开始==>>物料对应装运信息：{}", transportStor);

        return planNum.divide(transportNum1, BigDecimal.ROUND_UP, RoundingMode.UP);
    }



    public void SXprintHttpOrTcp(ApiEntity apiEntity) {
        String query30 = apiEntity.getQuery30(); // 打印地址
        String query29 = apiEntity.getQuery29(); // 打印数据
        String printdatacontent = "";
        if(query29 == null){
            //获取打印模板
            LambdaQueryWrapper<PrintTemp> pt = new LambdaQueryWrapper<>();
            pt.eq(PrintTemp::getTempNo, apiEntity.getListType());
            PrintTemp printTemp = printTempService.getOne(pt);
            //组装打印数据
            printdatacontent = printTemp.getTempData();
            try {
                Field[] objFields = apiEntity.getClass().getDeclaredFields();//字段信息集合
                Field.setAccessible(objFields, true);
                for (int i = 0; i < objFields.length; i++) {
                    String objName = objFields[i].getName();//字段名称
                    String promptValue =(String) objFields[i].get(apiEntity);//字段值
                    if(StringUtil.isNotEmpty(promptValue)){
                        printdatacontent = com.aliyun.oss.common.utils.StringUtils.replace(printdatacontent, "{" + objName + "}", promptValue != null ? promptValue : "");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }else {
            printdatacontent = query29;
        }
        String finalPrintdatacontent = printdatacontent;
        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                     SXprint(query30, finalPrintdatacontent,apiEntity.getListType());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

    }

    public void SXprint(String query30,String printdatacontent,String listType) {
        //打印
        String printRes = "";
        if (StringUtil.isNotEmpty(query30)) {
            System.out.println("SX打印命令"+printdatacontent);
            if (query30.startsWith("http")) {
                printRes = HttpUtils.doPost(query30,printdatacontent);
            } else {
                String printIp = query30.split(":")[0];
                String printPort = query30.split(":")[1];
                printRes = sendDataByTcp(printIp, printPort, printdatacontent);
            }
        }
        //保存打印日志
        PrintLog printLog = new PrintLog();
        printLog.setPrintUser("");
        printLog.setTempNo(listType);
        printLog.setPrtintUrl(query30);
        printLog.setPrintCopy(1);
        printLog.setPrintTime(DateUtils.getDate());
        printLog.setPrintStatus(printRes);
        printLog.setPrintData(printdatacontent);
        printLog.setPrintCopyFlag("1");
        printLogService.save(printLog);
    }

}
