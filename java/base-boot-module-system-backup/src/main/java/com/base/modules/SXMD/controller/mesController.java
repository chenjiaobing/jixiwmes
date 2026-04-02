package com.base.modules.SXMD.controller;


import com.alibaba.fastjson.JSON;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.util.lwutil.ReqParamsBO;
import com.base.modules.lwwms.document.entity.LwDocumentItem;
import com.base.modules.lwwms.document.service.impl.LwDocumentItemServiceImpl;
import com.base.modules.wms.di.service.IDiItDsService;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import java.io.*;
import javax.servlet.http.HttpServletRequest;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Validated
@RequestMapping("/busi/mesApi")
@Controller
@Slf4j
public class mesController {

    @Autowired
    private IDiItDsService diItDsService;

    @Autowired
    private LwDocumentItemServiceImpl lwDocumentItemService;


    /**
     * 机种入库确认数据    大马
     * @return
     */
    @RequestMapping("/jzrk")
    @ResponseBody
    @AutoLog(value = "机种入库确认数据")
    public Result<?> jzrk( @RequestParam("palletId") String palletId,
                           @RequestParam("mscburl") String mscburl,
                                        HttpServletRequest req  ) {
         try {
            // SOAP请求的URL
//            String mesurl = "http://200.1.0.16/PMRZ_WebService/PMRZ_Interface_WebService.asmx";
            String mesurl = mscburl;
            ReqParamsBO mesrk = diItDsService.selectBydiDsType("mesrk");
            if(mesrk!=null){
                mesurl = mesrk.getUrl();
            }
            URL url = new URL(mesurl);

            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            // 设置HTTP请求头
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
            connection.setDoOutput(true);
            // 构建SOAP请求体
            String soapRequest = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<soap:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" " +
                    "xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" " +
                    "xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">\n" +
                    "  <soap:Body>\n" +
                    "    <getPalletProductSno xmlns=\"http://tempuri.org/\">\n" +
                    "      <PALLET_ID>" + palletId + "</PALLET_ID>\n" +
                    "    </getPalletProductSno>\n" +
                    "  </soap:Body>\n" +
                    "</soap:Envelope>";

            // 发送SOAP请求
            OutputStream outputStream = connection.getOutputStream();
            byte[] soapBytes = soapRequest.getBytes(StandardCharsets.UTF_8);
            outputStream.write(soapBytes, 0, soapBytes.length);
            outputStream.close();

            // 解析SOAP响应
            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder responseBuilder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    responseBuilder.append(line);
                }
                reader.close();
                String soapResponse = responseBuilder.toString();
                try {
                    SAXReader reader2 = new SAXReader();
                    String filestr = soapResponse;
                    ByteArrayInputStream inputStream = new ByteArrayInputStream(filestr.getBytes(StandardCharsets.UTF_8));
                    Document document = reader2.read(inputStream);
                    // 获取根节点元素对象
                    Element root = document.getRootElement();
                    // 获取<PRODUCT_SNO_TABLE>元素列表
                    List<Element> productSnoTables = root
                            .element("Body")
                            .element("getPalletProductSnoResponse")
                            .element("getPalletProductSnoResult")
                            .elements("PRODUCT_SNO_TABLE");

                    // 遍历<PRODUCT_SNO_TABLE>元素列表
                    List<Map<String, String>> list2 = new ArrayList<>();
                    for (Element productSnoTable : productSnoTables) {
                        //获取xml数据进行数据解析转成JSON
                        Map<String, String> resultMap = new HashMap<>();
                        // 获取属性值
                        String productSno = productSnoTable.elementText("PRODUCT_SNO");
                        String fCode = productSnoTable.elementText("F_CODE");
                        String lineId = productSnoTable.elementText("LINE_ID");
                        String location = productSnoTable.elementText("LOCATION");
                        String DISPATCHNO = productSnoTable.elementText("DISPATCH_NO");
                        resultMap.put("productSno", productSno);
                        resultMap.put("fCode", fCode);
                        resultMap.put("lineId", lineId);
                        resultMap.put("location", location);
                        resultMap.put("DISPATCHNO", DISPATCHNO);
                        list2.add(resultMap);
//                        LwDocumentItem lwDocumentItem = new LwDocumentItem();
//                        lwDocumentItem.setLifnr(productSnoTable.elementText("PRODUCT_SNO"));
//                        lwDocumentItem.setLifnrname(productSnoTable.elementText("F_CODE"));
//                        lwDocumentItem.setAsscode(productSnoTable.elementText("LINE_ID"));
//                        lwDocumentItem.setAssline(productSnoTable.elementText("LOCATION"));
//                        lwDocumentItem.setProcharg(palletId);
//                        boolean isSuccess = lwDocumentItemService.save(lwDocumentItem);
//                        if (isSuccess){
//                            Result.OK("接收成功");
//                        }else {
//                            Result.error("接收失败");
//                        }
                    }
                    String jsonResult = JSON.toJSONString(list2);
                    return Result.OK(jsonResult);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                connection.disconnect();
                return Result.OK("S");
            } else {
                // 处理HTTP错误
                connection.disconnect();

                return Result.error("C025(01):HTTP请求失败: %s",connection.getResponseCode() + " " + connection.getResponseMessage());
              }
         } catch (Exception e) {
             return Result.error("C025(02):捕捉异常：%s",e.getMessage());
        }

     }






    /**
     * 叉板二维码机种数据
     * @return
     */
    @RequestMapping("/cbewm")
    @ResponseBody
    @AutoLog(value = "叉板二维码机种数据")
    public Result<?> cbewm(@RequestParam("palletId") String palletId,
                           @RequestParam("fCode") String fCode,
                           @RequestParam("mesurls") String mesurls,
                                       HttpServletRequest req ) {
         try {
            // SOAP请求的URL
            String mesurl = mesurls;
            ReqParamsBO mesrk = diItDsService.selectBydiDsType("mesjz");
            if(mesrk!=null){
                mesurl = mesrk.getUrl();
            }
            URL url = new URL(mesurl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            // 设置HTTP请求头
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
            connection.setDoOutput(true);
            // 构建SOAP请求体
            String soapRequest = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<soap:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" " +
                    "xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" " +
                    "xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">\n" +
                    "  <soap:Body>\n" +
                    "    <PalletOutStock_NEW xmlns=\"http://tempuri.org/\">\n" +
                    "      <lstFcode>\n"+
                    "      <FCODE_TABLE>\n"+
                    "      <PALLET_ID>" + palletId + "</PALLET_ID>\n" +
                    "      <FCODE>" + fCode + "</FCODE>\n" + // 修改此行，传递正确的参数
                    "      </FCODE_TABLE>\n"+
                    "      </lstFcode>\n"+
                    "    </PalletOutStock_NEW>\n" +
                    "  </soap:Body>\n" +
                    "</soap:Envelope>";

            // 发送SOAP请求
            OutputStream outputStream = connection.getOutputStream();
            byte[] soapBytes = soapRequest.getBytes(StandardCharsets.UTF_8);
            outputStream.write(soapBytes, 0, soapBytes.length);
            outputStream.close();

            // 解析SOAP响应
            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder responseBuilder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    responseBuilder.append(line);
                }
                reader.close();
                String soapResponse = responseBuilder.toString();

                // 将SOAP响应结果解析为Java对象
                Gson gson = new Gson();
                MesModelResponse[] responseArray = gson.fromJson(soapResponse, MesModelResponse[].class);
                List<MesModelResponse> responseList = Arrays.asList(responseArray);
                connection.disconnect();

                return Result.OK(responseList);
             } else {
                // 处理HTTP错误
                connection.disconnect();

                return Result.error("C025(03):HTTP请求失败: %s", connection.getResponseCode() + " " + connection.getResponseMessage());
             }
        } catch (Exception e) {
             return Result.error("C025(04):捕捉异常：%s",e.getMessage());
         }

     }





}
