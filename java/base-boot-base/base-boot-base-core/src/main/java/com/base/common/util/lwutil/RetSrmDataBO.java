package com.base.common.util.lwutil;

import lombok.Data;

@Data
public class RetSrmDataBO {
    private String code;
    private String message;
    private String success;
    private String timestamp;
    private RetSrmResultBO result;

}
