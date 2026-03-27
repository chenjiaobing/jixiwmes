package com.base.modules.ws.service;

import com.base.modules.api.entity.SapGoodsItem;
import com.base.modules.api.entity.SapGoodsResponse;
import org.springframework.stereotype.Service;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;
import java.util.List;

@Service
@WebService(name = "WmsService",
        targetNamespace = "http://service.wms.com")
public interface SapGoodsService {

    @WebMethod
    List<SapGoodsResponse> SapGoods_001(@WebParam(name = "SapGoodsItemList", targetNamespace = "http://service.wms.com") List<SapGoodsItem> sapGoodsItemList);

    @WebMethod
    List<SapGoodsResponse> SapIssue_0015(@WebParam(name = "SapIssueItemList", targetNamespace = "http://service.wms.com") List<SapGoodsItem> Tblips);

    @WebMethod
    List<SapGoodsResponse> SapShipping_0017(@WebParam(name = "SapShippingItemList", targetNamespace = "http://service.wms.com") List<SapGoodsItem> SapShippingItemList);

    @WebMethod
    List<SapGoodsResponse> SapMachineSt_0014(@WebParam(name = "SapMachineStItemList", targetNamespace = "http://service.wms.com") List<SapGoodsItem> SapMachineStItemList);

    @WebMethod
    List<SapGoodsResponse> SapFinancial_0012(@WebParam(name = "SapFinancialItemList", targetNamespace = "http://service.wms.com") List<SapGoodsItem> SapFinancialItemList);

    @WebMethod
    List<SapGoodsResponse> SapDelivery_006(@WebParam(name = "TbLips", targetNamespace = "http://service.wms.com") List<SapGoodsItem> TbLips,
                                           @WebParam(name = "TbPacking",targetNamespace = "http://service.wms.com")List<SapGoodsItem>TbPacking);

    @WebMethod
    List<SapGoodsResponse> Sapjiaohuo_0010(@WebParam(name = "tbheader", targetNamespace = "http://service.wms.com") List<SapGoodsItem> tbheader,
                                           @WebParam(name = "tbitem",targetNamespace = "http://service.wms.com") List<SapGoodsItem> tbitem);

    @WebMethod
    List<SapGoodsResponse> SapFinancial_0019(@WebParam(name = "SapFSNno", targetNamespace = "http://service.wms.com") List<SapGoodsItem> SapFSNno);
}