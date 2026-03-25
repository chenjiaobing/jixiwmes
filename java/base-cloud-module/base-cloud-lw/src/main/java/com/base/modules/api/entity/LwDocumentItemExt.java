package com.base.modules.api.entity;


import com.base.modules.lwwms.document.entity.LwDocumentItem;
import lombok.Data;

import java.util.List;

@Data
public class LwDocumentItemExt extends LwDocumentItem {

   private List<LwDocumentBomItemExt> bomListExt;
}
