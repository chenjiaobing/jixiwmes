package com.base.modules.wms.print.service.impl;

import com.aliyun.oss.common.utils.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.common.util.StringUtil;
import com.base.modules.wms.busi.mapper.WmsPdaMapper;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.pdaapi.entity.ApiResultEntity;
import com.base.modules.wms.print.entity.PrintTemp;
import com.base.modules.wms.print.entity.PrintTempDetail;
import com.base.modules.wms.print.mapper.PrintTempDetailMapper;
import com.base.modules.wms.print.mapper.PrintTempMapper;
import com.base.modules.wms.print.service.IPrintTempService;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.*;

/**
 * @Description: print_temp
 * @Author: base-boot
 * @Date: 2022-07-12
 * @Version: V1.0
 */
@Service
public class PrintTempServiceImpl extends ServiceImpl<PrintTempMapper, PrintTemp> implements IPrintTempService {

    @Autowired
    private PrintTempMapper printTempMapper;
    @Autowired
    private PrintTempDetailMapper printTempDetailMapper;
    @Autowired
    private WmsPdaMapper wmsPdaMapper;

    @Override
    @Transactional
    public void saveMain(PrintTemp printTemp, List<PrintTempDetail> printTempDetailList) {
        printTempMapper.insert(printTemp);
        if (printTempDetailList != null && printTempDetailList.size() > 0) {
            for (PrintTempDetail entity : printTempDetailList) {
                //外键设置
                entity.setParentId(printTemp.getId());
                printTempDetailMapper.insert(entity);
            }
        }
    }

    @Override
    @Transactional
    public void updateMain(PrintTemp printTemp, List<PrintTempDetail> printTempDetailList) {
        printTempMapper.updateById(printTemp);

        //1.先删除子表数据
        printTempDetailMapper.deleteByMainId(printTemp.getId());

        //2.子表数据重新插入
        if (printTempDetailList != null && printTempDetailList.size() > 0) {
            for (PrintTempDetail entity : printTempDetailList) {
                //外键设置
                entity.setParentId(printTemp.getId());
                printTempDetailMapper.insert(entity);
            }
        }
    }

    @Override
    @Transactional
    public void delMain(String id) {
        printTempDetailMapper.deleteByMainId(id);
        printTempMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void delBatchMain(Collection<? extends Serializable> idList) {
        for (Serializable id : idList) {
            printTempDetailMapper.deleteByMainId(id.toString());
            printTempMapper.deleteById(id);
        }
    }


    @Override
    public List<ApiResultEntity> getlist(String tempNo) {
        PrintTemp printTemp = this.lambdaQuery().eq(PrintTemp::getTempNo, tempNo).one();
        //标签1   单据2    文本打印3   命令行4
        //主表参数
        HashMap<String, String> hashMap = new HashMap<>();
        if (StringUtil.isNotEmpty(printTemp.getParam1())) {
            hashMap.put("param1", "'" + printTemp.getParam1() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam2())) {
            hashMap.put("param2", "'" + printTemp.getParam2() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam3())) {
            hashMap.put("param3", "'" + printTemp.getParam3() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam4())) {
            hashMap.put("param4", "'" + printTemp.getParam4() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam5())) {
            hashMap.put("param5", "'" + printTemp.getParam5() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getEndsql())) {
            hashMap.put("endsql", printTemp.getEndsql());
        }
        //子表参数
        if (StringUtil.isNotEmpty(printTemp.getParam6())) {
            hashMap.put("param6", "'" + printTemp.getParam6() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam7())) {
            hashMap.put("param7", "'" + printTemp.getParam7() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam8())) {
            hashMap.put("param8", "'" + printTemp.getParam8() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam9())) {
            hashMap.put("param9", "'" + printTemp.getParam9() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam10())) {
            hashMap.put("param10", "'" + printTemp.getParam10() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getEndsql2())) {
            hashMap.put("endsql2", printTemp.getEndsql2());
        }
        List<ApiResultEntity> list = new ArrayList<>();
        if (printTemp == null) {
            throw new JeecgBootException("S020(01):未找到该打印任务");
        }
        //主表sql
        String dSQL = printTemp.getDataApi();
        //子表sql
        String zSQL = printTemp.getDataApiDetails();

        for (Map.Entry<String, String> entry : hashMap.entrySet()) {
            dSQL = StringUtils.replace(dSQL, entry.getKey(), entry.getValue());
        }
        list = wmsPdaMapper.queryListType02(dSQL);

        if (StringUtil.isNotEmpty(zSQL)) {
            for (Map.Entry<String, String> entry : hashMap.entrySet()) {
                zSQL = StringUtils.replace(zSQL, entry.getKey(), entry.getValue());
            }
            List<ApiEntity> apiEntities = wmsPdaMapper.querydetailListType02(zSQL);
            for (ApiResultEntity apiResultEntity : list) {
                apiResultEntity.setList01(apiEntities);
            }
        }
        return list;
    }
    @Override
    public List<Map<String, Object>> getlistok(PrintTemp printTemp) {

        HashMap<String, String> hashMap = new HashMap<>();

        if (StringUtil.isNotEmpty(printTemp.getParam1())) {
            hashMap.put("param1", "'" + printTemp.getParam1() + "'");
        }

        if (StringUtil.isNotEmpty(printTemp.getParam2())) {
            hashMap.put("param2", "'" + printTemp.getParam2() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam3())) {
            hashMap.put("param3", "'" + printTemp.getParam3() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam4())) {
            hashMap.put("param4", "'" + printTemp.getParam4() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam5())) {
            hashMap.put("param5", "'" + printTemp.getParam5() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getEndsql())) {
            hashMap.put("endsql", printTemp.getEndsql());
        }
        //子表参数
        if (StringUtil.isNotEmpty(printTemp.getParam6())) {
            hashMap.put("param6", "'" + printTemp.getParam6() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam7())) {
            hashMap.put("param7", "'" + printTemp.getParam7() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam8())) {
            hashMap.put("param8", "'" + printTemp.getParam8() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam9())) {
            hashMap.put("param9", "'" + printTemp.getParam9() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam10())) {
            hashMap.put("param10", "'" + printTemp.getParam10() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getEndsql2())) {
            hashMap.put("endsql2", printTemp.getEndsql2());
        }

        List<Map<String, Object>> maps = new ArrayList<>();
        //主表sql
        String dSQL = printTemp.getDataApi();
        //子表sql


        if (StringUtil.isNotEmpty(dSQL)) {
            for (Map.Entry<String, String> entry : hashMap.entrySet()) {
                dSQL = StringUtils.replace(dSQL, entry.getKey(), entry.getValue());
            }
            System.out.println("修改前SQL："+dSQL);
            //Oracle ： TOP 1
            if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
                dSQL = dSQL.replace("(SELECT TOP 1 C.KDMAT FROM LW_CUS_WL_DATA C WHERE C.MATNR = A.material_code)","(SELECT C.KDMAT FROM LW_CUS_WL_DATA C WHERE C.MATNR = A.material_code AND ROWNUM = 1)");
                dSQL = dSQL.replace("(SELECT TOP 1 G.GROES FROM BASE_GOODS G WHERE G.material_code = A.material_code)","(SELECT G.GROES FROM BASE_GOODS G WHERE G.material_code = A.material_code AND ROWNUM = 1)");
            }
            System.out.println("修改后SQL："+dSQL);
            maps = wmsPdaMapper.queryListType03(dSQL);
        }
        return maps;
    }

    @Override
    public List<Map<String, Object>> getlist2(String tempNo, String query01) {
        PrintTemp printTemp = this.lambdaQuery().eq(PrintTemp::getTempNo, tempNo).one();
        //标签1   单据2    文本打印3   命令行4
        //主表参数
        HashMap<String, String> hashMap = new HashMap<>();
        if (StringUtil.isEmpty(query01)) {
            if (StringUtil.isNotEmpty(printTemp.getParam1())) {
                hashMap.put("param1", "'" + printTemp.getParam1() + "'");
            }
        } else {
            hashMap.put("param1", "'" + query01 + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam2())) {
            hashMap.put("param2", "'" + printTemp.getParam2() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam3())) {
            hashMap.put("param3", "'" + printTemp.getParam3() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam4())) {
            hashMap.put("param4", "'" + printTemp.getParam4() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam5())) {
            hashMap.put("param5", "'" + printTemp.getParam5() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getEndsql())) {
            hashMap.put("endsql", printTemp.getEndsql());
        }
        //子表参数
        if (StringUtil.isNotEmpty(printTemp.getParam6())) {
            hashMap.put("param6", "'" + printTemp.getParam6() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam7())) {
            hashMap.put("param7", "'" + printTemp.getParam7() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam8())) {
            hashMap.put("param8", "'" + printTemp.getParam8() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam9())) {
            hashMap.put("param9", "'" + printTemp.getParam9() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam10())) {
            hashMap.put("param10", "'" + printTemp.getParam10() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getEndsql2())) {
            hashMap.put("endsql2", printTemp.getEndsql2());
        }
        List<ApiResultEntity> list = new ArrayList<>();
        if (printTemp == null) {
            throw new JeecgBootException("S020(02):未找到该打印任务");
        }
        List<Map<String, Object>> maps = new ArrayList<>();
        //主表sql
        String dSQL = printTemp.getDataApi();
        //子表sql
        String zSQL = printTemp.getDataApiDetails();


        if (StringUtil.isNotEmpty(dSQL)) {
            for (Map.Entry<String, String> entry : hashMap.entrySet()) {
                dSQL = StringUtils.replace(dSQL, entry.getKey(), entry.getValue());
            }
            System.out.println("修改前SQL："+dSQL);
            //Oracle ： TOP 1
            if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
                dSQL = dSQL.replace("(SELECT TOP 1 C.KDMAT FROM LW_CUS_WL_DATA C WHERE C.MATNR = A.material_code)","(SELECT C.KDMAT FROM LW_CUS_WL_DATA C WHERE C.MATNR = A.material_code AND ROWNUM = 1)");
                dSQL = dSQL.replace("(SELECT TOP 1 G.GROES FROM BASE_GOODS G WHERE G.material_code = A.material_code)","(SELECT G.GROES FROM BASE_GOODS G WHERE G.material_code = A.material_code AND ROWNUM = 1)");
            }
            System.out.println("修改后SQL："+dSQL);
            maps = wmsPdaMapper.queryListType03(dSQL);
        }

        if (StringUtil.isNotEmpty(zSQL)) {
            for (Map.Entry<String, String> entry : hashMap.entrySet()) {
                zSQL = StringUtils.replace(zSQL, entry.getKey(), entry.getValue());
            }
            maps = wmsPdaMapper.querydetailListType03(zSQL);
        }
        return maps;
    }



    @Override
    public List<ApiResultEntity> getlist3(String tempNo,String query01,String query06) {
        PrintTemp printTemp = this.lambdaQuery().eq(PrintTemp::getTempNo, tempNo).one();
        //标签1   单据2    文本打印3   命令行4
        //主表参数
        HashMap<String, String> hashMap = new HashMap<>();
        if (StringUtil.isEmpty(query01)) {
            if (StringUtil.isNotEmpty(printTemp.getParam1())) {
                hashMap.put("param1", "'" + printTemp.getParam1() + "'");
            }
        } else {
            hashMap.put("param1", "'" + query01 + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam2())) {
            hashMap.put("param2", "'" + printTemp.getParam2() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam3())) {
            hashMap.put("param3", "'" + printTemp.getParam3() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam4())) {
            hashMap.put("param4", "'" + printTemp.getParam4() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam5())) {
            hashMap.put("param5", "'" + printTemp.getParam5() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getEndsql())) {
            hashMap.put("endsql", printTemp.getEndsql());
        }

        //子表参数
        if (StringUtil.isEmpty(query06)) {
            if (StringUtil.isNotEmpty(printTemp.getParam6())) {
                hashMap.put("param6", "'" + printTemp.getParam6() + "'");
            }
        }else {
            hashMap.put("param6", "'" + query06 + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam7())) {
            hashMap.put("param7", "'" + printTemp.getParam7() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam8())) {
            hashMap.put("param8", "'" + printTemp.getParam8() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam9())) {
            hashMap.put("param9", "'" + printTemp.getParam9() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getParam10())) {
            hashMap.put("param10", "'" + printTemp.getParam10() + "'");
        }
        if (StringUtil.isNotEmpty(printTemp.getEndsql2())) {
            hashMap.put("endsql2", printTemp.getEndsql2());
        }
        List<ApiResultEntity> list = new ArrayList<>();
        if (printTemp == null) {
            throw new JeecgBootException("S020(03):未找到该打印任务");
        }
        //主表sql
        String dSQL = printTemp.getDataApi();
        //子表sql
        String zSQL = printTemp.getDataApiDetails();

        for (Map.Entry<String, String> entry : hashMap.entrySet()) {
            dSQL = StringUtils.replace(dSQL, entry.getKey(), entry.getValue());
        }
        list = wmsPdaMapper.queryListType02(dSQL);

        if (StringUtil.isNotEmpty(zSQL)) {
            for (Map.Entry<String, String> entry : hashMap.entrySet()) {
                zSQL = StringUtils.replace(zSQL, entry.getKey(), entry.getValue());
            }

            List<ApiEntity> apiEntities = wmsPdaMapper.querydetailListType02(zSQL);
            for (ApiResultEntity apiResultEntity : list) {
                apiResultEntity.setList01(apiEntities);
            }
        }
        return list;
    }


}
