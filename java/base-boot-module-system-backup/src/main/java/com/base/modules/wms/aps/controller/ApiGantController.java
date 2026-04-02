package com.base.modules.wms.aps.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.modules.wms.aps.entity.gantEntity;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.IBaseUserService;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiResourcePlanService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 对设备提供的接口
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="APS排程展示")
@RestController
@RequestMapping("/aps")
@Slf4j
public class ApiGantController {


    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private IBaseUserService baseUserService;
    @Autowired
    private IBusiResourcePlanService busiResourcePlanService;
    /**
     * 设备调用，扫描通知
     * @return
     */
    @AutoLog(value = "甘特图")
    @ApiOperation(value="甘特图", notes="甘特图")
    @GetMapping(value = "/getgantdata")
    public Result<?> getgantdata(@RequestParam("gantType") String gantType,
                             @RequestParam(value = "query01",required = false) String query01,
                             @RequestParam(value = "query02",required = false) String query02,
                             @RequestParam(value = "query03",required = false) String query03,
                             @RequestParam(value = "query04",required = false) String query04,
                             @RequestParam(value = "query05",required = false) String query05,
                             @RequestParam(value = "query06",required = false) String query06,
                             @RequestParam(value = "query07",required = false) String query07,
                             @RequestParam(value = "query08",required = false) String query08,
                             HttpServletRequest req){

        List<gantEntity> ganlist = new ArrayList<>();
        //人员占用情况
        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
        qwTask.eq(BusiTaskIm::getTaskStatus, CommonConstant.TASK_STATUS_WWC);
        qwTask.orderByAsc(BusiTaskIm::getOperTime);
        List<BusiTaskIm> taskIms = busiTaskImService.list(qwTask);
        Map<String, List<BusiTaskIm>> groupBusitaskInByuser = taskIms.stream().collect(Collectors.groupingBy(BusiTaskIm::getOperUser, Collectors.toList()));

        for (Map.Entry<String, List<BusiTaskIm>> entry : groupBusitaskInByuser.entrySet()) {

            List<BusiTaskIm> listson = entry.getValue();

            BaseUser user = getUser(entry.getKey());
            gantEntity par =  new gantEntity();
            String  parid = user.getUserNo();
            String  partext =  user.getUserName();
            String toolTipsTxt = "";
            String  parstart_date =  DateUtils.date2Str(listson.get(0).getOperTime(),DateUtils.datetimeFormat.get()) ;
            Date startoperTime = listson.get(0).getOperTime();
            if(startoperTime==null){
                continue;
            }
            Calendar cal = Calendar.getInstance();
            cal.setTime(startoperTime);
            Date endoperTime = listson.get(listson.size()-1).getOperTime();
            if(endoperTime==null){
                continue;
            }
            Calendar cals = Calendar.getInstance();
            cals.setTime(endoperTime);
            int dur = 0;
            dur =   DateUtils.dateDiff('m',cal,cals);
            String  parduration ="3";
            try{
                if(listson.size()==1){
                    parduration =listson.get(0).getStandardHour().toString();
                }else{
                    parduration   = listson.get(listson.size()-1).getStandardHour().
                            add(new BigDecimal(dur)).toString();
                }
            }catch (Exception e){
                e.printStackTrace();
            }

            String  paropen = "true";
            String  parparent = "";
            String  partype ="1";
            toolTipsTxt = partext;
            par.setId(parid);
            par.setText(partext);
            par.setStart_date(parstart_date);
            par.setDuration(parduration);
            par.setOpen(paropen);
            par.setParent(parparent);
            par.setType(partype);
            par.setToolTipsTxt(toolTipsTxt);
            ganlist.add(par);

            Map<String, List<BusiTaskIm>> collect = listson.stream().collect(Collectors.groupingBy(item -> {
                StringBuilder sb = new StringBuilder(DateUtils.date2Str(item.getOperTime(),DateUtils.short_time_sdf.get()) );
                    sb.append("_").append(item.getPriority());
                    sb.append("_").append(item.getMaterialCode());
                    sb.append("_").append(item.getMaterialName());
                log.info("最终合并条件：{}",sb);
                return sb.toString();
            }));


            for (Map.Entry<String, List<BusiTaskIm>> sonentry : collect.entrySet()) {

                gantEntity son =  new gantEntity();
                String  sonid = sonentry.getKey();
                String  sontext =  sonentry.getKey();
                String  sontoolTipsTxt = "";
                List<BusiTaskIm> listsons = sonentry.getValue();
                BigDecimal sondur = new BigDecimal("0");
                BigDecimal tasknum = new BigDecimal("0");
                for (BusiTaskIm busiTaskIm : listsons) {
                    try{
                        sondur = sondur.add(busiTaskIm.getStandardHour());
                        tasknum =tasknum.add(busiTaskIm.getTaskNum());
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                }

                String  sonstart_date = DateUtils.date2Str(listsons.get(0).getOperTime(),DateUtils.datetimeFormat.get());
                //计算两个时间相差分钟数
                String  sonduration = sondur.toString() ;
                //计算结束
                String  sonopen = "true";
                String  sonparent = parid;
                sontoolTipsTxt = sontext+"-"+ tasknum;
                String  sontype = Long.toString(gettype());
                son.setId(sonid);
                son.setText(sontext);
                son.setStart_date(sonstart_date);
                son.setDuration(sonduration);
                son.setOpen(sonopen);
                son.setParent(sonparent);
                son.setType(sontype);
                son.setToolTipsTxt(sontoolTipsTxt);
                ganlist.add(son);
            }
        }
        return Result.OK(ganlist);
    }
    int gettype(){
        java.util.Random random= new  java.util.Random(); // 定义随机类
        int  result=random.nextInt( 4 ); // 返回[0,10)集合中的整数，注意不包括10
        return result+1;
    }

    public BaseUser getUser(String workNo){
        LambdaQueryWrapper<BaseUser> qwUser = new LambdaQueryWrapper<>();
        qwUser.eq(BaseUser::getUserNo,workNo);
        BaseUser baseUser = baseUserService.getOne(qwUser);
        return baseUser;
    }
}
