package com.base.modules.api;

import com.base.common.api.vo.Result;
import com.base.modules.base.entity.BaseMailLog;
import com.base.modules.base.entity.BaseSftpLog;

import java.util.Date;
import java.util.List;

public interface FileApi {

    Result<?> downMailAttach(String group);

    Result<?> downSftpAttach(String group);

    void readFile(List<BaseMailLog> loglist, List<BaseSftpLog> loglist1,String readtype);

    void saveLog(String id, String readtype, boolean success, Date startrime, Date endtime,String remark);
}
