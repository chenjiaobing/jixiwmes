package com.base.common.util.lwutil;

import lombok.Data;

@Data
public class MMI002Req {

        private String beginMatnr;

        private String endMatnr;

        private String beginDate;

        private String beginTime;

        private String endDate;

        private String endTime;
        private String werks;
        private String ztab3;//是否获取MRP视图
}
