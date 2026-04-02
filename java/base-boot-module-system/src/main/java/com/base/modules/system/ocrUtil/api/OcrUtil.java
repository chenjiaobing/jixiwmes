package com.base.modules.system.ocrUtil.api;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.base.modules.system.ocrUtil.api.entity.BusiIm;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import java.io.File;
import java.nio.file.Files;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class OcrUtil {
    public static Map<String, String> monthmap = null;
    public static final String[][] LOT4_STR = {{"a", "b", "c", "d", "e", "f", "g", "h", "j", "k", "l", "m"},
            {"n", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z"},
            {"A", "B", "C", "D", "E", "F", "G", "H", "J", "K", "L", "M"},
            {"N", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z"}};
    public static final int[] LOT4_START_YEAR = {2015, 2016, 2017, 2018};
    public static final String BIN_COMMON_STR = "(BIN)|BIN)|(BIN|BIN|GROUPING|GROUPIN&|GR0UPIN&|(G)|(G|G)|GROUP|GR0UP";
    public static final String LIKE_STR = "Q|0|O|D|S|8|7|Z";

    /**
     * ocr识别主方法
     *
     * @param picpath
     * @param url     "http://127.0.0.1:5000/xlpr/api/elec_ocr"
     * @return
     */
    public static BusiIm ocrDealPic(String basepath, String picpath, String url, String ocrno) {
        BusiIm ret = null;
        try {
            Long btime = new Date().getTime();
            File file = new File(basepath + "/" + picpath);
            byte[] fileByte = Files.readAllBytes(file.toPath());
            String pic64 = Base64.encodeBase64String(fileByte);
//            System.out.println("data:image/png;base64," + pic64);
            log.info("ocr转换图片为base64耗时：" + (new Date().getTime() - btime));
            btime = new Date().getTime();
            Map<String, Object> params = new HashMap();
            params.put("image", pic64);
            String res = HttpUtils.doPost(url, params);
            log.info("ocr调用pythod返回：" + res);
            JSONObject json = JSON.parseObject(res);
            log.info("ocr调用pythod耗时：" + (new Date().getTime() - btime));
//            JSONArray picarr = json.getJSONArray("lines");
//            JSONArray arr1 = picarr.getJSONArray(0);
//            JSONArray arr2 = arr1.getJSONArray(1);
//            System.out.println(arr2.get(0).toString());
            btime = new Date().getTime();
//            ret = ocrparse(json, ocrno, picpath);
            log.info("ocr解析数据耗时：" + (new Date().getTime() - btime));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ret;
    }
}
//
//    /**
//     * ocr转换并生成标签
//     * @param picobj
//     * @return
//     */
//    private static MomOcrLog ocrparse(JSONObject picobj, String ocrno, String imgurl) throws Exception{
//        String suplyname = (String) picobj.get("template_name");
//        String orgsuply = suplyname;
//        String[] suplys = suplyname.split("_");
//        suplyname = suplys[0];
//        String typecode = suplys.length == 1 ? "" : suplys[1];
//        List<MomOcrConfig> conlist = getocrconfig(suplyname, typecode);
//        if (conlist == null || conlist.size() == 0) {
//            return null;
//        }
//        if (suplys.length > 1) {
//            String suplyindex = suplys[1];
//            //根据识别出来的供应商名字 可以知道对应的识别序号
//            for (int i = 0; i < conlist.size(); i++) {
//                MomOcrConfig con = conlist.get(i);
//                if (!con.getTypeCode().equals(suplyindex)) {
//                    conlist.remove(i);
//                    i--;
//                }
//            }
//        }
//        JSONArray picarr = picobj.getJSONArray("lines");
//        if (picarr == null || picarr.size() == 0) {
//            return null;
//        }
//        String jsonstr = "";
//        List<String> piclist = new ArrayList<>();
//        for (int i = 1; i <= picarr.size(); i++) {
//            String val = getValue(picarr,i+"");
//            jsonstr += i + "：" + val + "\n";
//            val = val.toUpperCase().replace("（","(").replace("）",")").replace(".","")
//                    .replace(" ","").replace("：","").replace(":","").replace(",","");
//            piclist.add(val);
//        }
//        log.info(imgurl + "ocr解析图片路径：" + imgurl);
//        log.info(imgurl + "ocr解析数据-供应商：" + orgsuply);
//        log.info(imgurl + "ocr解析数据-文字数据：\n" + jsonstr);
//        String type = "";
//        List<MomOcrConfig> slist = new ArrayList<>();
//        List<List<MomOcrConfig>> list = new ArrayList<>();
//        //这里可能一个供应商对应多个模板，需要在这里进行区分为多个独立list
//        for (MomOcrConfig config : conlist) {
//            if (type.length() != 0 && !type.equals(config.getTypeCode())) {
//                list.add(slist);
//                slist = new ArrayList<>();
//            }
//            type = config.getTypeCode();
//            slist.add(config);
//        }
//        list.add(slist);
//        //多个模板的时候，需要寻找正确的模板
//        //模板里面配置--》行号：该数据对应ocr识别的第几行数据
//        //数量识别类型：数量是其中一个较为特殊的存在，为纯数字/替换后必须为数字，我们可通过判断此行数字，
//        // 判断得出该行是否是数量，如果符合配置，则模板匹配，否则错误    0-纯数字  1-有替换
//        //数量替换字符：数量替换的字符  多个用|隔开
//        // 数据分类：MPN: 生产商物料码  LOT: 生厂商批次号  CYCLE: 周期-可计算批次号  QTY: 数量
//        String qty = "";
//        List<MomOcrConfig> modellist = null;
//        if (list.size() > 1) {
//            for (List<MomOcrConfig> clist : list) {
//                for (MomOcrConfig config : clist) {
//                    if (!"QTY".equals(config.getDataCode())) {
//                        continue;
//                    }
//                    qty = iscorrectQty(config,picarr);
//                    if (!"-1".equals(qty)) {
//                        modellist = clist;
//                        break;
//                    }
//                }
//            }
//        } else {
//            modellist = list.get(0);
//        }
//        String mpn = "";
//        String lot = "";
//        String cycle = "";
//        String batchtype = "";
//        String mpnmode = "";
//        MomOcrConfig mpnconfig = null;
//        MomOcrConfig lotconfig = null;
//        MomOcrConfig cycleconfig = null;
//        MomOcrConfig qtyconfig = null;
//        MomOcrConfig binconfig = null;
//        if (modellist == null) {
//            throw new Exception(picobj.get("template_name")+"未配置模板，请联系管理员配置");
//        }
//        for (MomOcrConfig config : modellist) {
//            int linenum = Integer.parseInt(config.getLineNo())-1;
//            if ("MPN".equals(config.getDataCode())) {
//                if(linenum < piclist.size()){
//                    mpn = repstr(piclist.get(linenum), config.getQtyRep());
//                }
//                mpnmode = config.getBatchType();
//                mpnconfig = config;
//            } else if ("LOT".equals(config.getDataCode())) {
//                if(linenum < piclist.size()) {
//                    lot = repstr(piclist.get(linenum), config.getQtyRep());
//                }
//                if(StringUtil.isEmpty(batchtype)){
//                    batchtype = config.getBatchType();
//                }
//                lotconfig = config;
//            } else if ("CYCLE".equals(config.getDataCode())) {
//                if(linenum < piclist.size()) {
//                    cycle = repstr(piclist.get(linenum), config.getQtyRep());
//                }
//                if(StringUtil.isEmpty(batchtype)){
//                    batchtype = config.getBatchType();
//                }
//                cycleconfig = config;
//            } else if ("QTY".equals(config.getDataCode())) {
//                if(linenum < piclist.size()) {
//                    qty = repstr(piclist.get(linenum), config.getQtyRep());
//                }
//                qtyconfig = config;
//            }else if ("BIN".equals(config.getDataCode())) {
//                binconfig = config;
//            }
//        }
//        //获取转换编号
//        String batchno = "";
//        List<String> batlist = new ArrayList<>();
//        batlist = getbatch(lotconfig,cycleconfig,lot,cycle,batchtype,piclist);
//        if (batlist != null) {
//            batchno = batlist.get(0);
//            lot = batlist.get(1);
//            cycle = batlist.get(2);
//        }
//        if (StringUtil.isEmpty(batchno)) {
////            return null;
//            batchno = "未识别,请重新拍照";
//        }
//        MwoMaterielInfo mater = getmater(mpnconfig, mpn, mpnmode, piclist, binconfig);
//        //先获取最小包装数，如果没有再去识别
//        if (getInt(mater.getMinPackNum()) <= 0) {
//            qty = getqty(qtyconfig,qty,piclist);
//        } else {
//            qty = mater.getMinPackNum();
//        }
////        if(getInt(qty) <= 0){
////            //数量获取不到，则取物料配置的最小包装数
////            qty = mater.getMinPackNum();
////        }
//        String bin = "";
//        if ("LED".equals(mater.getMmAttr())) {
//            if (binconfig == null) {
//                binconfig = new MomOcrConfig();
//                binconfig.setQtyRep("");
//                binconfig.setSupplierName(cycleconfig.getSupplierName());
//                binconfig.setTypeCode(cycleconfig.getTypeCode());
//            }
//            //led需要识别bin值
//            bin = getledbin(binconfig,mater,piclist);
//        }
//        log.info(imgurl+"ocr最终识别结果：batch:" + batchno + ",mater:" + mater.getMmCode() + ",qty:" + qty);
//        //记录日志
//        MomOcrConfig config = modellist.get(0);
//        IMomOcrLogService momOcrLogService = SpringContextUtils.getApplicationContext().getBean(IMomOcrLogService.class);
//        MomOcrLog log = new MomOcrLog();
//        log.setSupplierName(suplyname);
//        log.setQrCode(jsonstr);   //这一句调试用，把识别出得数据存入这个字段，传给前端，方便查看,后面稳定记得去掉
//        log.setBatchNo(batchno+"01");
//        log.setLotNo(lot);
//        log.setMaterNo(mater.getMmCode());
//        log.setMaterName(mater.getMmName());
//        log.setModeCode(config.getModelNo());
//        log.setMpn(mater.getMpn());
//        log.setPicUrl(imgurl);
//        log.setTypeCode(config.getTypeCode());
//        log.setNum(qty);
//        log.setCycle(cycle);
//        log.setOcrNo(ocrno);
//        log.setStatus("未打印");
//        if ("LED".equals(mater.getMmAttr())) {
//            log.setLed("1");
//            log.setLedbin(bin);
//        } else {
//            log.setLed("0");
//        }
//        momOcrLogService.save(log);
//        return log;
//    }
//
//    private static MwoMaterielInfo getmater(MomOcrConfig config,String mpn,String mpnmode,List<String> piclist,MomOcrConfig binconfig){
//        MwoMaterielInfo mater = null;
//        //第一轮判断，根据行号判断，如果没找到物料，则需要进入第二轮查找
//        log.info("一轮pmn：" + mpn);
//        mater  = getmaterinfo(mpn, mpnmode, binconfig, piclist);
//        if (mater == null) {
//            //第二轮判断：查找与config中一样的替换文字(如有)，如果查找到，先进行替换，会产生两种结果：
//            //1，有剩余字符串，则认为这是物料号，  2，剩余为空，则认为这是前缀，按照顺序获取下一个字符为物料号
//            String mpnlenth = config.getBatchType();
//            int mpnlen = -1;
//            if (StringUtil.isNotEmpty(mpnlenth)) {
//                mpnlen = getInt(mpnlenth);
//            }
//            String retstr = getlikeStr(config.getQtyRep(), piclist);
//            //配置的mpn如果是有属于前缀识别的，需要配置前缀长度，mpn识别需要截取对应长度进行识别
//            if (mpnlen != -1 && retstr.length() > mpnlen) {
//                retstr = retstr.substring(0, mpnlen);
//            }
//            log.info("二轮pmn：" + retstr);
//            if (StringUtils.isNotEmpty(retstr)) {
//                mater  = getmaterinfo(retstr, mpnmode, binconfig, piclist);
//            }
//            if (mater == null) {
//                //第二轮还是查找不正确，则需要进入第三轮查找，遍历数组中，位数在6-20之间的字符串，可以查找出来的物料就是
//                for (String str : piclist) {
//                    if (str.length() >= 6) {
//                        if (mpnlen != -1 && str.length() > mpnlen) {
//                            str = str.substring(0, mpnlen);
//                        }
//                        mater  = getmaterinfo(str.toUpperCase(), mpnmode, binconfig, piclist);
//                        if (mater != null) {
//                            break;
//                        }
//                    }
//                }
//                log.info("三轮pmn：" + retstr);
//            }
//            if (mater == null) {
//                //第四轮查找，前面如果都找不到，可以认为文字识别错误，文字识别一般是 O 0 Q D  | S 8识别混淆，需要替换此类字母后，进行一个匹配
//            }
//        }
//        //全部查找不到，此次查找失败，记录log
//        if (mater == null) {
//            log.error("ocr识别物料号失败:" + config.getSupplierName() + ":" + config.getTypeCode());
//            mater = new MwoMaterielInfo();
//            mater.setMpn(mpn);
//        }
//        return mater;
//    }
//
//    private static List<String> getbatch(MomOcrConfig lotconfig,MomOcrConfig cycleconfig,String lot,String cycle,String batchtype,List<String> piclist){
//        List<String> ret = new ArrayList<>();
//        String retbatch = parseBatch(lot,cycle,batchtype);
//        log.info("一轮批号：" + retbatch);
//        //第一轮判断，根据行号判断，如果批号是空的或者长度不等于8，则需要进入第二轮查找
//        if (StringUtil.isEmpty(retbatch) || retbatch.length() != 8 || getYyyymmdd(retbatch) < 0) {
//            //第二轮判断：查找与config中一样的替换文字(如有)，如果查找到，先进行替换，会产生两种结果：
//            //1，有剩余字符串，则认为这是批次号关键字段，  2，剩余为空，则认为这是前缀，按照顺序获取下一个字符为批次号关键字段
//            String retlot = getlikeStr(lotconfig.getQtyRep(),piclist);
//            String retcycle = getlikeStr(cycleconfig.getQtyRep(),piclist);
//            retbatch = parseBatch(retlot,retcycle,batchtype);
//            log.info("二轮批号："+retbatch);
//            if (StringUtils.isEmpty(retbatch) || retbatch.length() != 8 || getYyyymmdd(retbatch) < 0) {
//                //第二轮还是查找不正确，则需要进入第三轮查找，遍历数组，长度在3-12之间的字符串，进行转换，转换得出来的就认为是
//                for (String str : piclist) {
//                    if (str.length() >= 3 && str.length() <= 25) {
//                        retbatch = parseBatch(str, str, batchtype);
//                        if (StringUtils.isNotEmpty(retbatch) && retbatch.length() == 8 && getYyyymmdd(retbatch) > 0) {
//                            if ("1".equals(batchtype)) {
//                                ret.add(retbatch);
//                                ret.add(str);
//                                ret.add(retcycle);
//                            } else {
//                                ret.add(retbatch);
//                                ret.add(retlot);
//                                ret.add(str);
//                            }
//                            break;
//                        }
//                    }
//                }
//                log.info("三轮批号：" + retbatch);
//            } else {
//                ret.add(retbatch);
//                ret.add(retlot);
//                ret.add(retcycle);
//            }
//        } else {
//            ret.add(retbatch);
//            ret.add(lot);
//            ret.add(cycle);
//        }
//        //全部查找不到，此次查找失败，记录log
//        if (StringUtil.isEmpty(retbatch) || retbatch.length() != 8) {
//            ret = null;
//            log.error("ocr识别批次号失败:" + lotconfig.getSupplierName() + ":" + lotconfig.getTypeCode());
//        }
//        return ret;
//    }
//
//    public static String getqty(MomOcrConfig config,String qty,List<String> piclist){
//        String ret = qty;
//        //第一轮判断，根据行号判断，如果数量非纯数字，则需要进入第二轮查找
//        if (getInt(qty) < 0) {
//            //第二轮判断：查找与config中一样的替换文字(如有)，如果查找到，先进行替换，会产生两种结果：
//            //1，有剩余字符串，则认为这是数量，  2，剩余为空，则认为这是前缀，按照顺序获取下一个字符为数量
//            String retstr = getlikeStr(config.getQtyRep(),piclist);
//            if (getInt(retstr) > 0) {
//                ret = retstr;
//            } else {
//                //第二轮还是查找不正确，则需要进入第三轮查找,遍历所有的字符串，是纯数字且是100倍数的就认为是
//                for (String str : piclist) {
//                    if (getInt(str) > 0) {
//                        if (str.endsWith("00")) {
//                            ret = str;
//                            break;
//                        }
//                    }
//                }
//            }
//        }
//        //全部查找不到，此次查找失败，记录log
//        if (getInt(ret) < 0) {
//            log.error("ocr识别数量失败:" + config.getSupplierName() + ":" + config.getTypeCode());
//        }
//        return ret;
//    }
//
//    /**
//     *
//     * @param mpn
//     * @param mpnmode  1--对比mpn字段  其他-对比mmcode
//     * @return
//     */
//    public static MwoMaterielInfo getmaterinfo(String mpn, String mpnmode, MomOcrConfig binconfig, List<String> piclist) {
//        if (StringUtil.isEmpty(mpn) || mpn.length() < 5) {
//            return null;
//        }
//        RedisUtil redisUtil = SpringContextUtils.getApplicationContext().getBean(RedisUtil.class);
//        if (redisUtil.hasKey(RedisKeyConstant.MATER_INFO_CACHE + mpn)) {
//            return (MwoMaterielInfo) redisUtil.get(RedisKeyConstant.MATER_INFO_CACHE + mpn);
//        }
//        String mpn1 = "";
//        //根据mpn获取物料信息 内部料号 名称 规格
//        MwoMaterielInfoMapper mwoMaterielInfoMapper = SpringContextUtils.getApplicationContext().getBean(MwoMaterielInfoMapper.class);
//        QueryWrapper<MwoMaterielInfo> w1 = new QueryWrapper<>();
//        if ("1".equals(mpnmode)) {
//            //对比料号
//            w1.eq("mm_code", mpn);
//        } else {
//            //对比mpn
//            w1.eq("mpn", mpn);
//        }
//        w1.orderByAsc("mm_code");
//        List<MwoMaterielInfo> materlist = mwoMaterielInfoMapper.selectList(w1);
//        if (!"1".equals(mpnmode) && (materlist == null || materlist.size() == 0)) {
//            //精准mpn查找找不到，进入前缀匹配
//            w1 = new QueryWrapper<>();
//            w1.likeRight("mpn", mpn);
//            w1.orderByAsc("mm_code");
//            materlist = mwoMaterielInfoMapper.selectList(w1);
//        }
//        MwoMaterielInfo mater = null;
//        if (materlist != null && materlist.size() > 0) {
//            //一个mpn对应多个件号，则需要判断是否是led，如果不是则取第一个且放入redis，否则需要根据led-bin判断是哪个件号，且不将结果放入redis
//            if (materlist.size() == 1 || !"LED".equals(materlist.get(0).getMmAttr()) || piclist == null) {
//                mater = materlist.get(0);
//                redisUtil.set(RedisKeyConstant.MATER_INFO_CACHE+mpn,mater);
//                mpn1 = mpn.replaceAll(LIKE_STR,"");
//                if (mpn1.length() != mpn.length()) {
//                    redisUtil.set(RedisKeyConstant.MATER_INFO_CACHE + mpn1, mater);
//                }
//            } else {
//                if (binconfig == null) {
//                    binconfig = new MomOcrConfig();
//                    binconfig.setQtyRep("");
//                }
//                for (MwoMaterielInfo m : materlist) {
//                    //led需要识别bin值
//                    String bin = getledbin(binconfig, mater, piclist);
//                    if (!"BIN识别出错".equals(bin)) {
//                        mater = m;
//                        break;
//                    }
//                }
//                //如果led找不到，则获取第一个
//                if (mater == null) {
//                    mater = materlist.get(0);
//                }
//            }
//        }
//        if (mater == null) {
//            //上述都没找到的话 才需要进行特殊字符的替换，进行查找
//            mpn1 = mpn.replaceAll(LIKE_STR,"");
//            if (!"1".equals(mpnmode) && mpn1.length() != mpn.length()) {
//                if (redisUtil.hasKey(RedisKeyConstant.MATER_INFO_CACHE + mpn1)) {
//                    return (MwoMaterielInfo) redisUtil.get(RedisKeyConstant.MATER_INFO_CACHE + mpn1);
//                }
//            }
//        }
//        return mater;
//    }
//
//    private static String getlikeStr(String repstr, List<String> piclist){
//        String retstr = "";
//        if (StringUtils.isEmpty(repstr)) {
//            return retstr;
//        }
//        String[] reps = repstr.split("\\|");
//        boolean temp = false;
//        for (int i = 0; i < piclist.size(); i++) {
//            String str = piclist.get(i).toUpperCase();
////                str = str.toUpperCase().replace("（","(").replace("）",")").replace(".","").replace(" ","").replace("：","").replace(":","");
//            temp = false;
//            for (String rep : reps) {
//                if (str.indexOf(rep) != -1) {
//                    temp = true;
//                    break;
//                }
//            }
//            if (temp) {
//                for (String rep : reps) {
//                    str = str.replace(rep, "");
//                }
//                if (StringUtils.isEmpty(str)) {
//                    str = piclist.get(i + 1);
//                }
//                retstr = str;
//                break;
//            }
//        }
//        return retstr;
//    }
//
//    private static String getledbin(MomOcrConfig config,MwoMaterielInfo mater,List<String> piclist){
//        String ret = "BIN识别出错";
//        if (StringUtil.isEmpty(mater.getBin())) {
//            log.error("物料没有配置bin值："+mater.getMmCode());
//            return ret;
//        }
//        String rep = config.getQtyRep();
//        if(StringUtil.isEmpty(rep)){
//            rep = BIN_COMMON_STR;
//        }
//        String[] bins = mater.getBin().split(",");
//        for(String str : piclist){
//            for(String bin : bins){
//                String tmp = repstr(str.toUpperCase(),rep);
//                if(Pattern.matches(bin,tmp)){
//                    return tmp;
//                }
//                bin = bin.replace("-","");
//                if(Pattern.matches(bin,tmp)){
//                    return tmp;
//                }
//            }
//        }
//        //全部查找不到，此次查找失败，记录log
//        log.error("ocr识别数量失败:"+config.getSupplierName()+":"+config.getTypeCode());
//        return ret;
//    }
//
//    private static String repstr(String str,String repstr){
//        if(StringUtil.isEmpty(repstr)){
//            return str;
//        }
//        //文字识别中可能会有全角字符和额外空格的情况，需要事先进行替换
////        str = str.toUpperCase().replace("（","(").replace("）",")").replace(".","")
////                .replace(" ","").replace("：","").replace(":","");
//        String[] reps = repstr.split("\\|");
//        for(String rep:reps){
//            str = str.replace(rep.toUpperCase(),"");
//        }
//        return str;
//    }
//
//    public static void batchPrint(List<Map> param,String printType,String qrCodeSize) {
//        MwoPrintModelMapper printModelMapper = SpringContextUtils.getApplicationContext().getBean(MwoPrintModelMapper.class);
//        QueryWrapper<MwoPrintModel> queryWrapper = new QueryWrapper<>();
//        queryWrapper.lambda().eq(MwoPrintModel::getPrintType, printType);
//        List<MwoPrintModel> printModelList = printModelMapper.selectList(queryWrapper);
//        if (printModelList.size() == 0) {
//            throw new JeecgBootException("请先配置打印地址!");
//        }
//        MwoPrintModel printModel = printModelList.get(0);
//        //判断打印服务是否启动
//        String[] urlArray = printModel.getPrintServeaddress().split("/");
//        String healthUrl = urlArray[0]+"//"+urlArray[2]+"/util/health";
//        try {
//            com.base.common.util.HttpUtils.doGet(healthUrl,1000);
//        } catch (Exception e) {
//            throw new JeecgBootException("打印服务未启动！");
//        }
//        //循环打印数据
//        List<conHead> conHeadList = new ArrayList<>();
//        for (Map<?,?> map : param) {
//            //coHead打印的实体类
//            conHead conHead = new conHead();
//            //二维码字段
//            conHead.setConBy1(map.get("qrCode").toString());
//            conHead.setQrCodeSize(qrCodeSize);
//            if (map.containsKey("printname")) {
//                conHead.setPrintserver(map.get("printname").toString());
//            }
//            if (map.containsKey("width") && map.containsKey("height")) {
//                conHead.setContopdfUrl(map.get("width") +","+map.get("height"));
//            }
//            // 获取随机字符串
//            SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmssSSS");
//            int random = RandomUtils.nextInt(90) + 10;
//            String randomNo = format.format(new Date()) + random;
//            //随机字符串，用于文件的命名
//            conHead.setOrderNo(randomNo);
//            conHead.setConNo(randomNo);
//            // contempPath：打印模版的url路径，一般是word文档，存在minio里
//            conHead.setContempPath(printModel.getPrintModel());
//            List<conmap> conmapList = new ArrayList<>();//打印字段
//            //将批号交易类实体转成map,以K,V形式存取
//            System.err.println(map);
//            //遍历Map，取到Key和Value
//            map.forEach((key, value) -> {
//                System.err.println("key=" + key + ",value=" + value);
//                //conmap 打印字段实体类
//                conmap conmap = new conmap();
//                //根据key,将打印模版的{key}转换成value
//                conmap.setConKey(key.toString());
//                conmap.setConValue(value == null ?" ":value.toString());
//                conmapList.add(conmap);
//            });
//            conHead.setConmapList(conmapList);
//            conHeadList.add(conHead);
//        }
//
//        ExecutorService executor = Executors.newCachedThreadPool();
//        executor.execute(() -> {
//            //调用打印功能，printModel.getPrintServeaddress()为调用远程打印的服务器地址
//            mesUtil.genBatchContract(printModel.getPrintServeaddress(), conHeadList);
//        });
//
//    }
//
//    public static String parseBatch(String lot,String cycle,String batchtype){
//        //批号转换类型：D1-yyyymmdd(cycle)  D11-yyyymmdd(lot) D2-yyyymmddhh D3-yyyy-mm-dd D4-mm/dd/yy D5-三位英文月.dd.yyyy D6-yymmdd   D7-YYYY/MM/DD  D8-两位日+三位月+两位年
//        //DS-特殊的日期规则，日期是括号起来的，里面格式为第一位为年最后一位，后接两位月，两位日
//        // M1-yymm
//        // WEEK-yy+两位周数 WEEK1-yy+一位周数（0-9 A-Z a-z） WEEK2-YY+两位周数+一位天数  WEEK3-YY+两位周数+加号+一位天数  WEEK4-yyyy+两位周数
//        // LOT1-判断lot字段，获取前两位，第一位是年（2019对应J，往后推），第二位是月（1-C）  --nichia
//        // LOT2- 第二位年（0-9  十年为一周期） 第三位月（1-9 O N D） 四-五位日  --成都奕宣
//        // LOT3- 第二位年（A-Z 最近A-2014） 第三位月（1-C）  第四位日（1-9 A-Z）  --重庆博登
//        // LOT4- 第一位年月 第二位周 --非常特殊的规则，写死 -- 成都奕宣
//        //LOT5 - 取前两位  第一位为年（0-9 10年为一周期）   第二位为周（0-9 A-Z a-z）
//        //LOT6 - 取前5位，前两位为年，第三位为月(A-L)，4-5位为日
//        //LOT7 - 取第二位-第七位的数字，格式为yymmdd
//        String ret = "";
//        try {
//            switch (batchtype) {
//                case "D1":
//                    ret = cycle;
//                    break;
//                case "D11":
//                    ret = lot;
//                    break;
//                case "D2":
//                    ret = cycle.substring(0, 8);
//                    break;
//                case "D3":
//                    ret = cycle.replace("-", "");
//                    break;
//                case "D4":
//                    ret = "20" + cycle.substring(6, 8)  + cycle.substring(0, 2) + cycle.substring(3, 5);
//                    break;
//                case "D5":
//                    ret = parseEngDate(cycle);
//                    break;
//                case "D6":
//                    ret = "20" + cycle;
//                    break;
//                case "D7":
//                    ret = cycle.replace("/", "");
//                    break;
//                case "D8":
//                    ret = parseEngDate1(cycle);
//                    break;
//                case "DS":
//                    ret = parseSpecialDay(cycle);
//                    break;
//                case "M1":
//                    ret = parseMonth(batchtype, cycle);
//                    break;
//                case "WEEK":
//                case "WEEK1":
//                case "WEEK2":
//                case "WEEK3":
//                case "WEEK4":
//                    ret = parseweek(batchtype, cycle);
//                    break;
//                case "LOT1":
//                    ret = parseLot1(lot);
//                    break;
//                case "LOT2":
//                    ret = parseLot2(lot);
//                    break;
//                case "LOT3":
//                    ret = parseLot3(lot);
//                    break;
//                case "LOT4":
//                    ret = parseLot4(lot);
//                    break;
//                case "LOT5":
//                    ret = parseLot5(lot);
//                    break;
//                case "LOT6":
//                    ret = parseLot6(lot);
//                    break;
//                case "LOT7":
//                    ret = parseLot7(lot);
//                    break;
//            }
//        }catch(Exception e){
////            e.printStackTrace();
//            log.error("批次转换异常"+e.getMessage());
//        }
//        return ret;
//    }
//
//    public static String getCycleYear(String startYear,int cycle,int index){
//        String ret = "";
//        int toyear = Integer.parseInt(DateUtils.formatDate("yyyy"));
//        int syear = Integer.parseInt(startYear) + index;
//        if(syear > toyear){
//            syear = syear - index;
//            return syear+"";
//        }
//        int cyear = 0;
//        //syear为起始的年份，累加周期后，取最大的那个年份为批次年份
//        while(true){
//            if(syear <= toyear){
//                cyear = syear;
//            }else{
//                break;
//            }
//            syear = syear + cycle;
//        }
//        ret = cyear+"";
//        return ret;
//    }
//
//    public static String parseSpecialDay(String month){
//        String ret = "";
//        if(month.indexOf("(")==-1 || month.indexOf(")") == -1){
//            return ret;
//        }
//        String tmp = month.substring(month.indexOf("(")+1,month.indexOf(")"));
//        if(tmp.length()==5 && getInt(tmp) > 0){
//            String toyear = DateUtils.getDate("yyyy");
//            String pre = toyear.substring(0,3);
//            String bqpre = month.substring(0,1);
//            if(getInt(pre+bqpre) > getInt(toyear)){
//                int newpre = getInt(pre) - 1;
//                ret = newpre + month;
//            }else{
//                ret = pre+month;
//            }
//        }
//        return ret;
//    }
//
//    public static String parseZmMonth(String month){
//        String ret = "";
//        month = month.toUpperCase();
//        if("A".equals(month) || "O".equals(month)){
//            ret = "10";
//        }else if("B".equals(month) || "N".equals(month)){
//            ret = "11";
//        }else if("C".equals(month) || "D".equals(month)){
//            ret = "12";
//        }else{
//            int mon = Integer.parseInt(month);
//            ret = "0"+mon;
//        }
//        return ret;
//    }
//
//    public static String parseZmDay(String day){
//        String ret = "";
//        int ascii = (int)day.charAt(0);
//        if(ascii >=65 && ascii <=90){
//            //A-Z
//            ret = (ascii - 55)+"";
//        }else{
//            ret = "0"+day;
//        }
//        return ret;
//    }
//
//    public static String parseLot1(String date){
//        //2010年为A，A的index为0 26年为一周期
//        if(date.indexOf("-") == -1){
//            return "";
//        }
//        String[] tmp = date.split("-");
//        if(tmp[0].length()!=6){
//            return "";
//        }
//        String ret = "";
//        String year = date.substring(0,1);
//        int ascii = (int)year.charAt(0);
//        int index = ascii - 65;
//        String mon = date.substring(1,2);
//        ret = getCycleYear("2010",26,index) + parseZmMonth(mon)+"01";
//        return ret;
//    }
//
//    public static String parseLot5(String date){
//        //2010年为0，0的index为0 10年为一周期
//        if(date.length()!=3 && date.length()!=4 && date.length()!=2){
//            return "";
//        }
//        if(date.length()==4){
//            date = date.substring(1);
//        }
//        String ret = "";
//        String year = date.substring(0,1);
//        int index = Integer.parseInt(year);
//        String week = date.substring(1,2);
//        if("0".equals(week)){
//            week = "O";
//        }else if("1".equals(week)){
//            week = "I";
//        }
//        String pyear = getCycleYear("2010",10,index);
//        int ascii = (int)week.charAt(0) - 64;
//        ascii = ascii*2 - 1;
//        ret = getweekDate(pyear,ascii+"","1");
//        return ret;
//    }
//
//    public static String parseLot7(String date){
//        //取第二位-第七位的数字，格式为yymmdd
//        if(date.length()<7){
//            return "";
//        }
//        String ret = "";
//        ret = "20"+date.substring(1,7);
//        return ret;
//    }
//
//    public static String parseLot6(String date){
//        //2010年为0，0的index为0 10年为一周期
//        String ret = "";
//        String year = date.substring(0,2);
//        String month = date.substring(2,3);
//        String day = date.substring(3,5);
//        int ascii = (int)month.charAt(0) - 64;
//        String pmonth = ascii+"";
//        if(ascii < 10){
//            pmonth = "0"+ascii;
//        }
//        ret = "20"+year+pmonth+day;
//        return ret;
//    }
//
//    public static String parseLot2(String date){
//        //2010年为0，0的index为0 10年为一周期
//        String ret = "";
//        String year = date.substring(1,2);
//        int index = Integer.parseInt(year);
//        String mon = date.substring(2,3);
//        String day = date.substring(3,5);
//        ret = getCycleYear("2010",10,index) + parseZmMonth(mon)+day;
//        return ret;
//    }
//
//    public static String parseLot3(String date){
//        //2014年为A，A的index为0 26年为一周期
//        String ret = "";
//        String year = date.substring(1,2);
//        int ascii = (int)year.charAt(0);
//        int index = ascii - 65;
//        String mon = date.substring(2,3);
//        String day = date.substring(3,4);
//        ret = getCycleYear("2014",26,index) + parseZmMonth(mon)+parseZmDay(day);
//        return ret;
//    }
//
//    public static String parseLot4(String date){
//        if(date.length()<5){
//            return "";
//        }
//        String ret = "";
//        String yearmonth = date.substring(0,1);
//        String week = date.substring(1,2);
//        //index为年份的周期位置
//        int index = 0;
//        int month = 0;
//        for(String[] strs : LOT4_STR){
//            for(int j=0;j< strs.length;j++){
//                String str = strs[j];
//                if(str.equals(yearmonth)){
//                    //根据数组顺序，确定月份
//                    month = j +1;
//                    break;
//                }
//            }
//            if(month > 0){
//                break;
//            }
//            index++;
//        }
//        //获取周期内最近年份为生产年份
//        String year = getCycleYear(LOT4_START_YEAR[0]+"",4,index);
//        //4年的周期还是有可能存在，今年进的是4年前同一周期的物料，所以需要判断月份，如果当前月份大于标记月份，则进行修正，取上一个周期年
//        String tomonth = DateUtils.formatDate("MM");
//        if(Integer.parseInt(tomonth) < month){
//            year = (Integer.parseInt(year)) - 4 +"";
//        }
//        ret = getMonthweekDate(year,month+"",week);
//        return ret;
//    }
//
//    private static String parseMonth(String type, String date) {
//        // M1-yymm
//        String ret = "";
//        String y = "";
//        String m = "";
//        String d = "";
//        switch (type) {
//            case "M1":
//                if (date.length() > 4) {
//                    return ret;
//                }
//                y = "20" + date.substring(0, 2);
//                m = date.substring(2, 4);
//                break;
//        }
//        if (StringUtil.isEmpty(y)) {
//            return ret;
//        }
//        if (StringUtil.isEmpty(d)) {
//            d = "01";
//        }
//        ret = y + m + d;
//        return ret;
//    }
//
//    public static String parseweek(String type,String date){
//        // WEEK-yy+两位周数 WEEK1-yy+一位周数（0-9 A-Z a-z） WEEK2-YY+两位周数+一位天数  WEEK3-YY+两位周数+加号+一位天数  WEEK4-yyyy+两位周数
//        String ret = "";
//        String y = "";
//        String w = "";
//        String d = "";
//        switch (type){
//            case "WEEK":
//                if(date.length()>4){
//                    return ret;
//                }
//                y = "20"+date.substring(0,2);
//                w = date.substring(2,4);
//                break;
//            case "WEEK1":
//                y = "20"+date.substring(0,2);
//                w = parseChar(date.substring(2,3));
//                break;
//            case "WEEK2":
//                y = "20"+date.substring(0,2);
//                w = date.substring(2,4);
//                d = date.substring(4,5);
//                break;
//            case "WEEK3":
//                y = "20"+date.substring(0,2);
//                w = date.substring(2,4);
//                d = date.substring(5,6);
//                break;
//            case "WEEK4":
//                y = date.substring(0,4);
//                w = date.substring(4,6);
//                break;
//        }
//        ret = getweekDate(y,w,d);
//        return ret;
//    }
//
//    public static String parseChar(String str){
//        String ret = "";
//        int ascii = (int)str.charAt(0);
//        //1-9 48 -57
//        if(ascii>48 && ascii<58){
//            ret = "0"+str;
//        }
//        //A-Z 65-90
//        if(ascii>64 && ascii<91){
//            ret = (ascii - 55) +"";
//        }
//        //a-z  97-122
//        if(ascii>96 && ascii<123){
//            ret = (ascii - 61) +"";
//        }
//        return ret;
//    }
//
//    public static String parseEngDate(String indate){
//        String ret = "";
//        String[] ins = indate.split(".");
//        // Jan Feb Mar Apr May Jun Jul Aug Sept Oct Nov Dec
//        ret = ins[2]+getEngmonth(ins[0]) + ins[1];
//        return ret;
//    }
//
//    public static String parseEngDate1(String indate){
//        String ret = "";
//        if(indate.length()!=7){
//            return "";
//        }
//        String day = indate.substring(0,2);
//        String month = indate.substring(2,5);
//        String year = indate.substring(5,7);
//        ret = "20"+year+getEngmonth(month)+day;
//        return ret;
//    }
//
//    public static String getEngmonth(String month){
//        if(monthmap == null){
//            monthmap = new HashMap<>();
//            monthmap.put("JAN","01");
//            monthmap.put("FEB","02");
//            monthmap.put("MAR","03");
//            monthmap.put("APR","04");
//            monthmap.put("MAY","05");
//            monthmap.put("JUN","06");
//            monthmap.put("JUL","07");
//            monthmap.put("AUG","08");
//            monthmap.put("SEPT","09");
//            monthmap.put("OCT","10");
//            monthmap.put("NOV","11");
//            monthmap.put("DEC","12");
//        }
//        month = month.toUpperCase();
//        return monthmap.get(month);
//    }
//
//    public static String getweekDate(String year,String week,String day){
//        String ret = "";
//        if(StringUtil.isEmpty(day)){
//            day = "1";
//        }
//        Integer y = getInt(year);
//        Integer w = getInt(week);
//        Integer d = getInt(day);
//        if(y<1 || w<1 || d<1){
//            return null;
//        }
//        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMdd");
//        Calendar calendar = Calendar.getInstance();
//        calendar.setWeekDate(y, w, d);
//        Date date = calendar.getTime();
//        ret = simpleDateFormat.format(date);
//        return ret;
//    }
//
//    public static String getMonthweekDate(String year,String month,String week){
//        String ret = "";
//        Integer y = getInt(year);
//        Integer m = getInt(month);
//        Integer w = getInt(week);
//        if(y<1 || w<1 || m<1){
//            return null;
//        }
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
//        SimpleDateFormat sdf2 = new SimpleDateFormat("EEE");
//        Calendar calendar = Calendar.getInstance();
//        calendar.set(Calendar.YEAR, y);
//        calendar.set(Calendar.MONTH, m-1);
//        calendar.set(Calendar.DATE, 1);
//        Date date = null;
//        int nowweek = 1;
//        for(int i = 1; i < 32; i++){
//            date = calendar.getTime();
//            if(sdf2.format(date).equals("星期一") && nowweek == w){
//                break;
//            }else{
//                calendar.add(Calendar.DATE, 1);
//            }
//        }
//        ret = sdf.format(date);
//        return ret;
//    }
//
//    /**
//     * 获取paddle识别数据的有用文字部分
//     * @param arr
//     * @param indexstr
//     * @return
//     */
//    public static String getValue(JSONArray arr,String indexstr){
//        int index = getInt(indexstr) -1;
//        JSONArray arr1 = arr.getJSONArray(index);
//        JSONArray arr2 = arr1.getJSONArray(1);
//        String ret = arr2.get(0).toString();
//        return ret;
//    }
//
//    /**
//     * 获取数量
//     * @param config
//     * @param arr
//     * @return
//     */
//    public static String iscorrectQty(MomOcrConfig config, JSONArray arr){
//        String ret = "-1";
//        String qty = getValue(arr,config.getLineNo());
//        String mode = config.getQtyType();
//        //数量字段有需要替换的
//        if("1".equals(mode)){
//            String rep = config.getQtyRep();
//            if(StringUtil.isNotEmpty(rep)){
//                String[] reps = rep.split("\\|");
//                for(String re : reps){
//                    qty = qty.replace(re,"");
//                }
//            }
//        }
//        //判断当前字段是否为纯数字
//        if(getInt(qty) > 0){
//            ret = qty;
//        }
//        return ret;
//    }
//
//    /**
//     * 获取数字
//     * @param linenum
//     * @return
//     */
//    public static int getInt(String linenum){
//        int ret = -1;
//        try{
//            ret = Integer.parseInt(linenum);
//        }catch (Exception e){
//            ret = -1;
//        }
//        return ret;
//    }
//
//
//    public static int getYyyymmdd(String linenum){
//        int ret = getInt(linenum);
//        if(ret>0){
//            //纯数字，判断是否正确年月
//            int month = getInt(linenum.substring(4,6));
//            int day = getInt(linenum.substring(6,8));
//            if(month==0 || month > 12){
//                return -1;
//            }
//            if(day==0 ||day>31){
//                return -1;
//            }
//            //识别到的批次大于当天，则批次是错误的
//            if(ret > Integer.parseInt(DateUtils.getDate("YYYYMMDD"))){
//                return -1;
//            }
//        }
//        return ret;
//    }
//    /**
//     * 是否数字
//     * @param str
//     * @return
//     */
//    public static boolean isNumber(String str){
//        Pattern pattern = Pattern.compile("[0-9]{1,}");
//        Matcher matcher = pattern.matcher((CharSequence)str);
//        boolean result=matcher.matches();
//        return result;
//    }
//
//    /**
//     * 获取ocr配置
//     * @param suplyname
//     * @return
//     */
//    public static List<MomOcrConfig> getocrconfig(String suplyname,String typecode){
//        RedisUtil redisUtil = SpringContextUtils.getApplicationContext().getBean(RedisUtil.class);
//        if(redisUtil.hasKey(RedisKeyConstant.OCR_CONFIG_LIST+suplyname)){
//            return (List<MomOcrConfig>)redisUtil.get(RedisKeyConstant.OCR_CONFIG_LIST+suplyname+typecode);
//        }
//        List<MomOcrConfig> ret = new ArrayList<>();
//        IMomOcrConfigService momOcrConfigService = SpringContextUtils.getApplicationContext().getBean(IMomOcrConfigService.class);
//        QueryWrapper<MomOcrConfig> w1 = new QueryWrapper<>();
//        w1.eq("suply_name",suplyname);
//        if(typecode.length()>0){
//            w1.eq("type_code",typecode);
//        }
//        w1.orderByAsc("type_code");
//        ret = momOcrConfigService.list(w1);
//        if(ret==null || ret.size()==0){
//            return ret;
//        }
//        redisUtil.set(RedisKeyConstant.OCR_CONFIG_LIST+suplyname+typecode,ret);
//        return ret;
//    }
//}
