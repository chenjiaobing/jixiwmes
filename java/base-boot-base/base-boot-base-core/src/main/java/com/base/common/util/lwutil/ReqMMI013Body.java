package com.base.common.util.lwutil;

import lombok.Data;

import java.util.List;

@Data
public class ReqMMI013Body {
    ReqMMI013Head head;
    List<ReqMMI013Item> item;
}
