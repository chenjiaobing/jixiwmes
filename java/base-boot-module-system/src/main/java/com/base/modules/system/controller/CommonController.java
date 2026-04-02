package com.base.modules.system.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.util.*;
import com.base.modules.feign.CfcaFeign;
import com.base.modules.system.ocrUtil.api.HttpUtils;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.modules.wms.base.entity.BaseSupply;
import com.base.modules.wms.base.mapper.BaseGoodsSupplyMapper;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseSupplyService;
import com.base.modules.wms.busi.entity.BusiImInfo;
import com.base.modules.wms.busi.vo.BusiImPage;
import com.base.modules.wms.util.WmsGoodsUtil;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.ModelAndView;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * <p>
 * 用户表 前端控制器
 * </p>
 *
 * @Author base-boot
 * @since 2018-12-20
 */
@Slf4j
@RestController
@RequestMapping("/sys/common")
public class CommonController {

    @Autowired
    private ISysBaseAPI sysBaseAPI;

    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private CfcaFeign cfcaFeign;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private IBaseSupplyService baseSupplyService;
    @Value(value = "${base.path.upload}")
    private String uploadpath;
    @Autowired
    private BaseGoodsSupplyMapper baseGoodsSupplyMapper;
    /**
     * 本地：local minio：minio 阿里：alioss
     */
    @Value(value = "${base.uploadType}")
    private String uploadType;

    @Value(value = "${base.minio.minio_url}")
    private String uploadpath2;


    @GetMapping("/403")
    public Result<?> noauth() {
        return Result.error("C028(01):没有权限，请联系管理员授权");
    }

    /**
     * 文件上传统一方法
     *
     * @param request
     * @param response
     * @return
     */
    @PostMapping(value = "/upload")
    public Result<?> upload(HttpServletRequest request, HttpServletResponse response) {
        Result<?> result = new Result<>();
        String savePath = "";
        String bizPath = request.getParameter("biz");
        String linkNo = request.getParameter("linkNo");
        String linkType = request.getParameter("linkType");
        String fileName = request.getParameter("fileName");
        String linkLineItemNo = request.getParameter("linkLineItemNo");
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        MultipartFile file = multipartRequest.getFile("file");// 获取上传文件对象
        //TODO 合同
        if (StringUtils.isNotEmpty(linkType) && linkType.equals("HT") && StringUtils.isNotEmpty(linkNo)) {
            String originalFileName = file.getOriginalFilename();
            String fileSavePath = uploadpath + File.separator ;

            // 检查保存目录是否存在，如果不存在则创建
            File saveDirectory = new File(fileSavePath);
            String path = "";
            if (!saveDirectory.exists()) {
                saveDirectory.mkdirs();
            }

            try {
                // 将文件保存到指定路径
                String savedFilePath = fileSavePath + org.springframework.util.StringUtils.cleanPath(originalFileName);
                File savedFile = new File(savedFilePath);
                file.transferTo(savedFile);

                // 返回保存后的文件路径
                path = savedFile.getAbsolutePath();
                cfcaFeign.cfca3203(path,linkNo,null,null);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        if (StringUtils.isBlank(bizPath)) {
            bizPath = "temp";
        }
        if (oConvertUtils.isEmpty(bizPath)) {
            if (CommonConstant.UPLOAD_TYPE_OSS.equals(uploadType)) {
                //未指定目录，则用阿里云默认目录 upload
                bizPath = "upload";

                //result.setMessage("使用阿里云文件上传时，必须添加目录！");
                //result.setSuccess(false);
                //return result;
            } else {
                bizPath = "";
            }
        }

        if (CommonConstant.UPLOAD_TYPE_LOCAL.equals(uploadType)) {
            //update-begin-author:lvdandan date:20200928 for:修改JEditor编辑器本地上传
            savePath = this.uploadLocal(file, bizPath, linkNo, linkType, fileName, linkLineItemNo);

            //update-begin-author:lvdandan date:20200928 for:修改JEditor编辑器本地上传
            /**  富文本编辑器及markdown本地上传时，采用返回链接方式
             //针对jeditor编辑器如何使 lcaol模式，采用 base64格式存储
             String jeditor = request.getParameter("jeditor");
             if(oConvertUtils.isNotEmpty(jeditor)){
             result.setMessage(CommonConstant.UPLOAD_TYPE_LOCAL);
             result.setSuccess(true);
             return result;
             }else{
             savePath = this.uploadLocal(file,bizPath);
             }
             */
        } else {
            //update-begin-author:taoyan date:20200814 for:文件上传改造
//            savePath = CommonUtils.upload(file, bizPath, uploadType);
            savePath = sysBaseAPI.upload(file, bizPath, uploadType, linkNo, linkType, fileName, linkLineItemNo);

            //update-end-author:taoyan date:20200814 for:文件上传改造
        }
        if (oConvertUtils.isNotEmpty(savePath)) {
            result.setMessage(savePath);
            result.setSuccess(true);
        } else {
            result.setMessage("上传失败！");
            result.setSuccess(false);
        }

        String res = null;
        if (bizPath.equals("ocr")) {
            try {
                Long btime = new Date().getTime();
                File ocrfile = new File(uploadpath +File.separator + savePath);
//                byte[] fileByte = Files.readAllBytes(ocrfile.toPath());
//                String pic64 = Base64.encodeBase64String(fileByte);
//                log.info("ocr转换图片为base64耗时：" + (new Date().getTime() - btime));
//                btime = new Date().getTime();
//                Map<String, Object> params = new HashMap();
//                params.put("image", pic64);
//                log.info("pic的base64：" + params);
//                res = HttpUtils.doPost("http://127.0.0.1:8090/ocr", params);
                String textByCode = sysDictService.getTextByCode("ocr_server", "ip");
                String supcodezz = sysDictService.getTextByCode("ocr_server", "supCode");




                BusiImPage busiImPage = new BusiImPage();
                List<BusiImInfo> list = new ArrayList<>();
                res = HttpUtils.sendPost(textByCode, ocrfile);
//                log.info("ocr调用pythod返回：" + res);
                System.out.println('\n');

                // TODO: 2023/7/29 正则匹配出供应商
                String supCode = "";
                Pattern pattern = Pattern.compile(supcodezz); // 创建正则表达式的模式对象
                Matcher matcher = pattern.matcher(res); // 创建匹配器对象

                if (matcher.find()) { // 查找匹配的部分
                    supCode = matcher.group(1); // 获取第一个捕获组的值
                    System.out.println("供应商代码为：" + supCode + '\n');
                } else {
                    System.out.println("未找到匹配的供应商代码");
                }

//        // TODO: 2023/7/29 正则匹配出零部件号
//        String pattern2 = "\\b\\d+[A-Z]*[A-Z]\\w*\\b";
//
//        // 创建 Pattern 对象
//        Pattern r = Pattern.compile(pattern2);
//
//        // 创建 Matcher 对象
//        Matcher m = r.matcher(input);
//
//        // 零部件计数器
//        int partNumberCount = 1;
//
//        // 循环匹配并提取零部件号
//        while (m.find()) {
//            System.out.println("零部件号" + partNumberCount++ + ": " + m.group());
//        }

//                String componencodetzz = sysDictService.getTextByCode("ocr_server", supCode);
                String componencodetzz = sysDictService.getTextByCode("ocr_server", "componentCode");

                // TODO: 2023/7/29 正则匹配出零部件号，总数，批次，备注
                String pattern3 = componencodetzz;
                Pattern r3 = Pattern.compile(pattern3);

                String partNumber="";
                String total="";
                String batch="";
                String remark="";

                String[] lines = res.split("\n");

                int partNumberCount1 = 1;

                for (String line : lines) {
                    Matcher m3 = r3.matcher(line);
                    BusiImInfo busiImInfo =  new BusiImInfo();
                    if (m3.find()) {
                        partNumber = m3.group(2);
                        total = m3.group(6);
                        batch = m3.group(7);
                        remark = m3.group(8);

                        if (partNumber == null) {
                            partNumber = "";
                        }
                        if (batch == null) {
                            batch = "";
                        }
                        if (remark == null) {
                            remark = "";
                        }

                        System.out.println("件号" + partNumberCount1 + ": " + partNumber);
                        busiImInfo.setMaterialCode(partNumber);
                        try{
                            System.out.println("件号" + partNumberCount1 + "总数: " + total);
                            busiImInfo.setPlanNum(new BigDecimal(total));
                        }catch (Exception e){
                            e.printStackTrace();
                        }


                        System.out.println("件号" + partNumberCount1 + "批次: " + batch);
                        busiImInfo.setBatchNo(batch);

                        System.out.println("件号" + partNumberCount1 + "备注: " + remark);
                        busiImInfo.setRemark(remark);

                        System.out.println();
                        list.add(busiImInfo);
                        partNumberCount1++;
                    }
                }


                busiImPage.setSupplierCode(supCode);
                if(StringUtil.isNotEmpty(supCode)){
                    LambdaQueryWrapper<BaseSupply> qwSup = new LambdaQueryWrapper<>();
                    qwSup.eq(BaseSupply::getSupplyNo, supCode);
                    BaseSupply supply = baseSupplyService.getOne(qwSup, false);
                    if(supply!=null){
                        busiImPage.setSupplierName(supply.getSupplyZhName());
                    }
                }

                for (BusiImInfo busiImInfo : list) {
                    if(StringUtil.isNotEmpty(busiImInfo.getMaterialCode())){
                        BaseGoods goods = wmsGoodsUtil.getGoods(busiImInfo.getMaterialCode());
                        if(goods!=null){
                            busiImInfo.setMaterialName(goods.getMaterialName());
                            busiImInfo.setUnit(goods.getBasicUnit());

                            QueryWrapper<BaseGoodsSupply> qw = new QueryWrapper<BaseGoodsSupply>();
                            qw.eq("material_code", busiImInfo.getMaterialCode());
                            if(StringUtil.isNotEmpty(supCode)){
                                qw.eq("supply_no", supCode);
                            }
                            List<BaseGoodsSupply> baseGoodsSupplies = baseGoodsSupplyMapper.selectList(qw);
                            for (BaseGoodsSupply baseGoodsSupply : baseGoodsSupplies) {
                                busiImInfo.setMianjianType(baseGoodsSupply.getMianjianType());
                            }
                        }
                    }
                }
//                busiImPage.setStockNum(total);
//                busiImPage.setRemark(remark);
//                busiImPage.setAttr1(batch);
                busiImPage.setBusiImInfoList(list);
//                log.info("ocr调用pythod返回：" + res);
//                JSONObject json = JSON.parseObject(supCode);

//                result.setRes(json.toString());
//                result.setRes(res);
                log.info("ocr调用pythod耗时：" + (new Date().getTime() - btime));
                return Result.OK(busiImPage);
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
        return result;
    }


    /**
     * 文件上传统一方法
     *
     * @param request
     * @param response
     * @return
     */
    @PostMapping(value = "/upload1")
    public Result<?> upload1(HttpServletRequest request, HttpServletResponse response) {
        Result<?> result = new Result<>();
        String savePath = "";
        String bizPath = request.getParameter("biz");
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        MultipartFile file = multipartRequest.getFile("file");// 获取上传文件对象
        if (oConvertUtils.isEmpty(bizPath)) {
            if (CommonConstant.UPLOAD_TYPE_OSS.equals(uploadType)) {
                //未指定目录，则用阿里云默认目录 upload
                bizPath = "upload";
                //result.setMessage("使用阿里云文件上传时，必须添加目录！");
                //result.setSuccess(false);
                //return result;
            } else {
                bizPath = "";
            }
        }
        if (CommonConstant.UPLOAD_TYPE_LOCAL.equals(uploadType)) {
            //update-begin-author:lvdandan date:20200928 for:修改JEditor编辑器本地上传
            savePath = this.uploadLocal1(file, bizPath);
            //update-begin-author:lvdandan date:20200928 for:修改JEditor编辑器本地上传
            /**  富文本编辑器及markdown本地上传时，采用返回链接方式
             //针对jeditor编辑器如何使 lcaol模式，采用 base64格式存储
             String jeditor = request.getParameter("jeditor");
             if(oConvertUtils.isNotEmpty(jeditor)){
             result.setMessage(CommonConstant.UPLOAD_TYPE_LOCAL);
             result.setSuccess(true);
             return result;
             }else{
             savePath = this.uploadLocal(file,bizPath);
             }
             */
        } else {
            //update-begin-author:taoyan date:20200814 for:文件上传改造
            savePath = CommonUtils.upload(file, bizPath, uploadType);
            //update-end-author:taoyan date:20200814 for:文件上传改造
        }
        if (oConvertUtils.isNotEmpty(savePath)) {
            result.setMessage(savePath);
            result.setSuccess(true);
        } else {
            result.setMessage("上传失败！");
            result.setSuccess(false);
        }
        return result;
    }

    /**
     * 本地文件上传
     *
     * @param mf      文件
     * @param bizPath 自定义路径
     * @return
     */
    private String uploadLocal(MultipartFile mf, String bizPath, String linkNo, String linkType, String fileName, String linkLineItemNo) {
        try {
            String ctxPath = uploadpath;
            File file = new File(ctxPath + File.separator + bizPath + File.separator);
            if (!file.exists()) {
                file.mkdirs();// 创建文件根目录
            }
            String orgName = mf.getOriginalFilename();// 获取文件名
            orgName = CommonUtils.getFileName(orgName);
            if (orgName.indexOf(".") != -1) {
                fileName = orgName.substring(0, orgName.lastIndexOf(".")) + "_" + System.currentTimeMillis() + orgName.substring(orgName.lastIndexOf("."));
            } else {
                fileName = orgName + "_" + System.currentTimeMillis();
            }
            String savePath = file.getPath() + File.separator + fileName;
            File savefile = new File(savePath);
            FileCopyUtils.copy(mf.getBytes(), savefile);
            String dbpath = null;
            if (oConvertUtils.isNotEmpty(bizPath)) {
                dbpath = bizPath + File.separator + fileName;
            } else {
                dbpath = fileName;
            }
            if (dbpath.contains("\\")) {
                dbpath = dbpath.replace("\\", "/");
            }
            sysBaseAPI.savefiletodatabase(dbpath, linkNo, linkType, fileName, linkLineItemNo);
            return dbpath;
        } catch (IOException e) {
            log.error(e.getMessage(), e);
        }
        return "";
    }

    private String uploadLocal1(MultipartFile mf, String bizPath) {
        try {
            String ctxPath = uploadpath;
            bizPath = "temp";
            String fileName = null;
            File file = new File(ctxPath + File.separator + bizPath + File.separator);
            if (!file.exists()) {
                file.mkdirs();// 创建文件根目录
            }
            String orgName = mf.getOriginalFilename();// 获取文件名
            orgName = CommonUtils.getFileName(orgName);
            if (orgName.indexOf(".") != -1) {
                fileName = orgName.substring(0, orgName.lastIndexOf(".")) + "_" + System.currentTimeMillis() + orgName.substring(orgName.indexOf("."));
            } else {
                fileName = orgName + "_" + System.currentTimeMillis();
            }
            String savePath = file.getPath() + File.separator + fileName;
            File savefile = new File(savePath);
            FileCopyUtils.copy(mf.getBytes(), savefile);
            //上传图片大于1M时压缩
            if (savefile.length() > 1048576) {
                try {
                    int[] results = getImgWidthHeight(savefile);
                    int widthdist = 1024;
                    int heightdist = 1024;
                    // 开始读取文件并进行压缩
                    Image src = ImageIO.read(savefile);
                    // 构造一个类型为预定义图像类型之一的 BufferedImage
                    BufferedImage tag = new BufferedImage(widthdist, heightdist, BufferedImage.TYPE_INT_RGB);
                    // 这边是压缩的模式设置
                    tag.getGraphics().drawImage(src.getScaledInstance(widthdist, heightdist, Image.SCALE_SMOOTH), 0, 0, null);
                    //创建文件输出流
                    FileOutputStream out = new FileOutputStream(savePath);
                    ImageIO.write(tag, "JPEG", out);
                    //关闭文件输出流
                    out.close();
                } catch (IOException e) {
                    throw new IllegalStateException("压缩图片过程中出错，请及时联系管理员！", e);
                }
            }

            String dbpath = null;
            if (org.jeecg.common.util.oConvertUtils.isNotEmpty(bizPath)) {
                dbpath = uploadpath2 + File.separator + fileName;
            } else {
                dbpath = fileName;
            }
            if (dbpath.contains("\\")) {
                dbpath = dbpath.replace("\\", "/");
            }
            return dbpath;
        } catch (IOException e) {
            log.error(e.getMessage(), e);
        }
        return "";
    }

    /**
     * 获取图片宽度和高度
     *
     * @param file 图片路径
     * @return 返回图片的宽度
     */
    public static int[] getImgWidthHeight(File file) {
        InputStream is = null;
        BufferedImage src = null;
        int[] result = {0, 0};
        try {
            // 获得文件输入流
            is = new FileInputStream(file);
            // 从流里将图片写入缓冲图片区
            src = ImageIO.read(is);
            // 得到源图片宽
            result[0] = src.getWidth(null);
            // 得到源图片高
            result[1] = src.getHeight(null);
            is.close();  //关闭输入流
        } catch (Exception ef) {
            ef.printStackTrace();
        }

        return result;
    }


    /**
     * 预览图片&下载文件
     * 请求地址：http://localhost:8080/common/static/{user/20190119/e1fe9925bc315c60addea1b98eb1cb1349547719_1547866868179.jpg}
     *
     * @param request
     * @param response
     */
    @GetMapping(value = "/static/**")
    public void view(HttpServletRequest request, HttpServletResponse response) {
        // ISO-8859-1 ==> UTF-8 进行编码转换
        String imgPath = extractPathFromPattern(request);
        if (oConvertUtils.isEmpty(imgPath) || imgPath == "null") {
            return;
        }
        // 其余处理略
        InputStream inputStream = null;
        OutputStream outputStream = null;
        try {
            imgPath = imgPath.replace("..", "").replace("../", "");
            if (imgPath.endsWith(",")) {
                imgPath = imgPath.substring(0, imgPath.length() - 1);
            }
            String filePath = uploadpath + File.separator + imgPath;
            File file = new File(filePath);
            if (!file.exists()) {
                response.setStatus(404);
                throw new RuntimeException("文件[" + imgPath + "]不存在..");
            }
            DownloadLogUtil.savelog(filePath,"downfile");
            response.setContentType("application/force-download");// 设置强制下载不打开
            response.addHeader("Content-Disposition", "attachment;fileName=" + new String(file.getName().getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1));
            inputStream = new BufferedInputStream(new FileInputStream(filePath));
            outputStream = response.getOutputStream();
            byte[] buf = new byte[1024];
            int len;
            while ((len = inputStream.read(buf)) > 0) {
                outputStream.write(buf, 0, len);
            }
            response.flushBuffer();
        } catch (IOException e) {
            log.error("预览文件失败" + e.getMessage());
            response.setStatus(404);
            e.printStackTrace();
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    log.error(e.getMessage(), e);
                }
            }
            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (IOException e) {
                    log.error(e.getMessage(), e);
                }
            }
        }
    }

//	/**
//	 * 下载文件
//	 * 请求地址：http://localhost:8080/common/download/{user/20190119/e1fe9925bc315c60addea1b98eb1cb1349547719_1547866868179.jpg}
//	 *
//	 * @param request
//	 * @param response
//	 * @throws Exception
//	 */
//	@GetMapping(value = "/download/**")
//	public void download(HttpServletRequest request, HttpServletResponse response) throws Exception {
//		// ISO-8859-1 ==> UTF-8 进行编码转换
//		String filePath = extractPathFromPattern(request);
//		// 其余处理略
//		InputStream inputStream = null;
//		OutputStream outputStream = null;
//		try {
//			filePath = filePath.replace("..", "");
//			if (filePath.endsWith(",")) {
//				filePath = filePath.substring(0, filePath.length() - 1);
//			}
//			String localPath = uploadpath;
//			String downloadFilePath = localPath + File.separator + filePath;
//			File file = new File(downloadFilePath);
//	         if (file.exists()) {
//	         	response.setContentType("application/force-download");// 设置强制下载不打开            
//	 			response.addHeader("Content-Disposition", "attachment;fileName=" + new String(file.getName().getBytes("UTF-8"),"iso-8859-1"));
//	 			inputStream = new BufferedInputStream(new FileInputStream(file));
//	 			outputStream = response.getOutputStream();
//	 			byte[] buf = new byte[1024];
//	 			int len;
//	 			while ((len = inputStream.read(buf)) > 0) {
//	 				outputStream.write(buf, 0, len);
//	 			}
//	 			response.flushBuffer();
//	         }
//
//		} catch (Exception e) {
//			log.info("文件下载失败" + e.getMessage());
//			// e.printStackTrace();
//		} finally {
//			if (inputStream != null) {
//				try {
//					inputStream.close();
//				} catch (IOException e) {
//					e.printStackTrace();
//				}
//			}
//			if (outputStream != null) {
//				try {
//					outputStream.close();
//				} catch (IOException e) {
//					e.printStackTrace();
//				}
//			}
//		}
//
//	}

    /**
     * @param modelAndView
     * @return
     * @功能：pdf预览Iframe
     */
    @RequestMapping("/pdf/pdfPreviewIframe")
    public ModelAndView pdfPreviewIframe(ModelAndView modelAndView) {
        modelAndView.setViewName("pdfPreviewIframe");
        return modelAndView;
    }

    /**
     * 获取首页图片logo
     *
     * @return
     */
    @ApiOperation("获取首页图片logo")
    @GetMapping("/loginLogo")
    public Result<?> loginLogo(HttpServletRequest req) {
        Map<String, String> map = new HashMap<>();
        String orgCode = CommonConstant.DICT_TEXT_DEFAULT;
        String orgCodeImg = CommonConstant.DICT_TEXT_DEFAULT + CommonConstant.DICT_TEXT_DEFAULT_LOGIN_IMG;
        String logoIcoK = CommonConstant.DICT_TEXT_DEFAULT_LOGO_ICO;
        String logoName = sysDictService.queryDictTextByKey(CommonConstant.DICT_CODE_LOGO, orgCode);
        if (StringUtils.isBlank(logoName)) {
            logoName = CommonConstant.LOGO_NAME;
        }
        String loginLogoImg = sysDictService.queryDictTextByKey(CommonConstant.DICT_CODE_LOGO, orgCodeImg);
        if (StringUtils.isBlank(loginLogoImg)) {
            loginLogoImg = CommonConstant.LOGIN_LOGO_IMG;
        }
        String logoIco = sysDictService.queryDictTextByKey(CommonConstant.DICT_CODE_LOGO, logoIcoK);
        if (StringUtils.isBlank(logoIco)) {
            logoIco = CommonConstant.LOGIN_LOGO_ICO;
        }
        map.put("logoName", logoName);
        map.put("loginLogoImg", loginLogoImg);
        map.put("logoIco", logoIco);
        return Result.OK(map);
    }

    /**
     * 把指定URL后的字符串全部截断当成参数
     * 这么做是为了防止URL中包含中文或者特殊字符（/等）时，匹配不了的问题
     *
     * @param request
     * @return
     */
    private static String extractPathFromPattern(final HttpServletRequest request) {
        String path = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        String bestMatchPattern = (String) request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        return new AntPathMatcher().extractPathWithinPattern(bestMatchPattern, path);
    }

    /**
     * 中转HTTP请求，解决跨域问题
     *
     * @param url 必填：请求地址
     * @return
     */
    @RequestMapping("/transitRESTful")
    public Result transitRESTful(@RequestParam("url") String url, HttpServletRequest request) {
        try {
            ServletServerHttpRequest httpRequest = new ServletServerHttpRequest(request);
            // 中转请求method、body
            HttpMethod method = httpRequest.getMethod();
            JSONObject params;
            try {
                params = JSON.parseObject(JSON.toJSONString(httpRequest.getBody()));
            } catch (Exception e) {
                params = new JSONObject();
            }
            // 中转请求问号参数
            JSONObject variables = JSON.parseObject(JSON.toJSONString(request.getParameterMap()));
            variables.remove("url");
            // 在 headers 里传递Token
            String token = TokenUtils.getTokenByRequest(request);
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Access-Token", token);
            // 发送请求
            String httpURL = URLDecoder.decode(url, "UTF-8");
            ResponseEntity<String> response = RestUtil.request(httpURL, method, headers, variables, params, String.class);
            // 封装返回结果
            Result<Object> result = new Result<>();
            int statusCode = response.getStatusCodeValue();
            result.setCode(statusCode);
            result.setSuccess(statusCode == 200);
            String responseBody = response.getBody();
            try {
                // 尝试将返回结果转为JSON
                Object json = JSON.parse(responseBody);
                result.setResult(json);
            } catch (Exception e) {
                // 转成JSON失败，直接返回原始数据
                result.setResult(responseBody);
            }
            return result;
        } catch (Exception e) {
            log.debug("中转HTTP请求失败", e);
            return Result.error("C028(02):中转HTTP请求失败:%s",e.getMessage());
        }
    }

}
