package com.base.modules.wms.busi.webapi.service;

import com.base.common.api.vo.Result;
import com.base.modules.lwwms.document.entity.LwDocument;
import com.base.modules.lwwms.document.entity.LwDocumentItem;

import java.util.List;

public interface IlwWebService {

    String genImData(LwDocument document, List<LwDocumentItem> lwDocumentItems);

    String genOmData(LwDocument document, List<LwDocumentItem> lwDocumentItems);


    Result<?> generateInOut(LwDocument document);
    Result<?> generateInOut(String orderCode);

}
