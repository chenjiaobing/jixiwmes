package com.base.modules.feign;

import com.base.modules.feign.LwDocument;
import lombok.Data;

import java.util.List;

@Data
public class LwDocumentExt extends LwDocument {

    private List<LwDocumentItemExt> listExt;

}
