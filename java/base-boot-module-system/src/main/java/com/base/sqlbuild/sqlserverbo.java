package com.base.sqlbuild;

import lombok.Data;

import java.util.List;

@Data
public class sqlserverbo {
    private String table;
    private String tablename;
    private List<sqlserverListBo> columnlist;
}
