package com.base.modules.system.ocrUtil.api;

import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.system.ocrUtil.api.entity.BusiIm;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

@Api(tags="OCR-api")
@RestController
@RequestMapping("/ocr/api")
@Slf4j
public class OcrApi {
    @Autowired
    private RedisUtil redisUtil;


//    @Autowired
//    private GenerateCodeUtil generateCodeUtil;
//    @Autowired
//    private BusiImServiceImpl BusiImService;
//    @Autowired
//    private MomOcrConfigServiceImpl momOcrConfigService;
//    @Autowired
//    private MwoMaterielInfoMapper mwoMaterielInfoMapper;
//    @Autowired
//    private MomMmQrcodeInfoMapper momMmQrcodeInfoMapper;

//    @Value("${base.ocr.ocrurl}")
    private String ocrurl;
//    @Value("${base.ocr.printurl}")
//    private String printUrl;
//    @Value("${base.path.upload}")
    private String ocrpath;
    private final String OCR_PIC_RECRNT = "ocr_pic_recent:";


    @AutoLog(value = "OCR-api-根据照片获取识别数据")
    @ApiOperation(value="OCR-api-根据照片获取识别数据", notes="OCR-api-根据照片获取识别数据")
    @PostMapping(value = "/getOcrData")
    public Result<BusiIm> getOcrData(@RequestParam(name="imgpath",required = true) String imgpath,
                                        @RequestParam(name="ocrno",required = true) String ocrno,
                                        @RequestParam(name="num",required = false) String num,
                                        @RequestParam(name="isauto",required = false) String isauto) {
        Long btime = new Date().getTime();
        BusiIm ocrlog  = OcrUtil.ocrDealPic(this.ocrpath ,imgpath,this.ocrurl,ocrno);
        log.info("ocr图片识别耗时："+(new Date().getTime()-btime));
        if (ocrlog == null) {
            ocrlog = new BusiIm();
        }
        String msg = checkBusiIm(ocrlog, isauto, num);
//        if (StringUtils.isNotEmpty(ocrlog.getSupplierName()) && "世强先进（深圳）科技股份有限公司".equals(ocrlog.getSupplierName())) {
//            ocrlog.setSupplierName("世强先进（成都）科技股份有限公司");
//        }
        return Result.OK(msg, ocrlog);
    }

    private String checkBusiIm(BusiIm ocrlog, String isauto, String num) {
        if (ocrlog == null || StringUtil.isEmpty(ocrlog.getId())) {
            return "识别失败，请重试";
        }
        if ("1".equals(isauto) && StringUtil.isNotEmpty(num) && !"0".equals(num)) {
            // 自动打印且数量不为0
            if (StringUtil.isEmpty(ocrlog.getWarehouseCode())) {
                return "识别失败：仓库号为空！";
            }
            if (StringUtil.isEmpty(ocrlog.getOrderType())) {
                return "识别失败：订单类型为空！";
            }
//            if (ocrlog.getBatchNo().length() != 10) {
//                return "识别失败，批次号格式有误！";
//            }
//            Result ret = this.ocrPrint(ocrlog, num);
//            if (!ret.isSuccess()) {
//                return ret.getMessage();
//            }
        }
        return "OK";
    }
}
