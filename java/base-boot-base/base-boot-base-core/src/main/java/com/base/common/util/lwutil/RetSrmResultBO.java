package com.base.common.util.lwutil;

import lombok.Data;

@Data
public class RetSrmResultBO {
    private String code;
    private String message;
    private String success;
    private String timestamp;
    private RetSrmDataResultBO result;
}
