package com.base.modules.api.entity;

import com.base.modules.lwwms.document.entity.LwDocument;
import lombok.Data;

import java.util.List;

@Data
public class LwDocumentExtpage {

    private List<LwDocumentExt> list;

}
