package org.jeecg.modules.bi.bidata.biapi;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.jeecg.modules.bi.baseUtil.FxjoutputEntity;
import org.jeecg.modules.bi.baseUtil.StringUtil;
 import org.jeecg.modules.bi.baseUtil.otherutil;
import org.jeecg.modules.bi.bi.entity.zdOnlCgreportHead;
import org.jeecg.modules.bi.bi.service.IzdOnlCgreportHeadService;
import org.jeecg.modules.bi.bidata.bientity.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;


@Api(value = "basebiRest", description = "bi", tags = "basebiRest")
@RestController
@RequestMapping(value = "/basebi")
public class BasebiController {

    @Autowired
    private IzdOnlCgreportHeadService onlCgreportHeadService;



    @ApiOperation(value = "getbiotherdate", produces = "application/json", httpMethod = "GET")
    @RequestMapping(value = "/getbi/{id}", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<?> getbiother(@ApiParam(required = true, name = "id", value = "id") @PathVariable("id") String id,
                                        @RequestParam(name = "bitype", required = true) String bitype,
                                        @RequestParam(name = "label", required = true) String label ,
                                        @RequestParam(name = "query01",defaultValue = "" ,required = false) String query01 ,
                                        @RequestParam(name = "query02",defaultValue = "", required = false) String query02 ,
                                        @RequestParam(name = "pageNo", defaultValue = "1") String pageNo,
                                        @RequestParam(name = "pageSize", defaultValue = "10") String pageSize,
                                        @RequestParam(name = "order", defaultValue = "asc") String order,
                                        HttpServletRequest request) {
        String bicode = id;
        zdOnlCgreportHead head = onlCgreportHeadService.getById(id);
        labelEntity labelEntity = new labelEntity();
        dataEntity dataEntity = new dataEntity();
        barEntity barEntity = new barEntity();//柱状图

        FpqEntity fpqEntity = new FpqEntity();//数字
        zztEntity zztEntity = new zztEntity();//柱状图
        szztEntity szztEntity = new szztEntity();//柱状图
        zxtEntity zxtEntity = new zxtEntity();//折线图
        ybpEntity ybpEntity = new ybpEntity();//仪表盘
        hxtEntity hxtEntity = new hxtEntity();//环形图
        bgEntity bgEntity = new bgEntity();//表格
        jdtEntity jdtEntity = new jdtEntity();//进度条
        zflEntity zflEntity = new zflEntity();//
        bnzflEntity bnzflEntity = new bnzflEntity();
        dyflEntity dyflEntity = new dyflEntity();
        dtflEntity dtflEntity = new dtflEntity();


        pieDate pieDate = new pieDate();
        perEntity perEntity = new perEntity();
        listEntity listEntity = new listEntity();
        otherutil other = new otherutil();
        List<FxjoutputEntity> list = other.getbilist(bicode,pageNo,pageSize,order,query01,query02);

        if (StringUtil.strPos(bitype, "szzt")) {//双柱状图
            org.jeecg.modules.bi.bidata.bientity.szztEntity.DBean dataBean = new szztEntity.DBean();
            List<String> categories = new ArrayList<>();
            List<String> series1 = new ArrayList<>();
            List<String> series2 = new ArrayList<>();
            List<String> series3 = new ArrayList<>();
            List<String> series4= new ArrayList<>();
            for (FxjoutputEntity t: list) {
                categories.add(t.getQuery01());
                series1.add(t.getQuery02());
                series2.add(t.getQuery03());
                series3.add(t.getQuery04());
                series4.add(t.getQuery05());
            }
            dataBean.setCategories(categories);
            List<org.jeecg.modules.bi.bidata.bientity.szztEntity.DBean.SeriesBan> series = new ArrayList<>();

            org.jeecg.modules.bi.bidata.bientity.szztEntity.DBean.SeriesBan seriesBean2 = new org.jeecg.modules.bi.bidata.bientity.szztEntity.DBean.SeriesBan();
            seriesBean2.setData(series2);
            seriesBean2.setName("通过");
            series.add(seriesBean2);
            dataBean.setSeries(series);

            org.jeecg.modules.bi.bidata.bientity.szztEntity.DBean.SeriesBan seriesBean3 = new org.jeecg.modules.bi.bidata.bientity.szztEntity.DBean.SeriesBan();
            seriesBean3.setData(series4);
            seriesBean3.setName("拒绝");
            series.add(seriesBean3);
            dataBean.setSeries(series);
            return new ResponseEntity(dataBean, HttpStatus.OK);

        }else if (StringUtil.strPos(bitype, "zzt")) {//柱状图
            org.jeecg.modules.bi.bidata.bientity.zztEntity.DBean dataBean = new zztEntity.DBean();
            List<String> categories = new ArrayList<>();
            List<String> series1 = new ArrayList<>();
            List<String> series2 = new ArrayList<>();
            for (FxjoutputEntity t : list) {
                categories.add(t.getQuery01());
                series1.add(t.getQuery02());
                series2.add(t.getQuery03());
            }
            dataBean.setCategories(categories);
            List<org.jeecg.modules.bi.bidata.bientity.zztEntity.DBean.SeriesBan> series = new ArrayList<>();
            org.jeecg.modules.bi.bidata.bientity.zztEntity.DBean.SeriesBan seriesBean1 = new org.jeecg.modules.bi.bidata.bientity.zztEntity.DBean.SeriesBan();
            seriesBean1.setData(series1);
            seriesBean1.setName("数量");
            series.add(seriesBean1);
//            org.jeecg.modules.bi.bidata.bientity.zztEntity.DBean.SeriesBan seriesBean2 = new org.jeecg.modules.bi.bidata.bientity.zztEntity.DBean.SeriesBan();
//            seriesBean2.setData(series2);
//            seriesBean2.setName("通过");
//            series.add(seriesBean2);
            dataBean.setSeries(series);
            return new ResponseEntity(dataBean, HttpStatus.OK);

        }else if (StringUtil.strPos(bitype, "zxt")) {//折线图
            org.jeecg.modules.bi.bidata.bientity.zxtEntity.Bean dataBean = new zxtEntity.Bean();
            List<String> categories = new ArrayList<>();
            List<Long> series1 = new ArrayList<>();
            List<Long> series2 = new ArrayList<>();
            for (FxjoutputEntity t : list) {
                categories.add(t.getQuery01());
                series1.add(Long.parseLong(t.getQuery02()));
                //series2.add(Long.parseLong(t.getQuery03()));
            }
            dataBean.setCategories(categories);
            List<org.jeecg.modules.bi.bidata.bientity.zxtEntity.Bean.SeriesB> series = new ArrayList<>();
            org.jeecg.modules.bi.bidata.bientity.zxtEntity.Bean.SeriesB seriesBean3 = new org.jeecg.modules.bi.bidata.bientity.zxtEntity.Bean.SeriesB();
            seriesBean3.setData(series1);
            seriesBean3.setName("年龄");
            series.add(seriesBean3);
//            org.jeecg.modules.bi.bidata.bientity.zxtEntity.Bean.SeriesB seriesBean4 = new org.jeecg.modules.bi.bidata.bientity.zxtEntity.Bean.SeriesB();
//            seriesBean4.setData(series2);
//            seriesBean4.setName("下架");
//            series.add(seriesBean4);
            dataBean.setSeries(series);
            return new ResponseEntity(dataBean, HttpStatus.OK);

        } else if (StringUtil.strPos(bitype, "fpq")) {
            String outstring = "0";
            outstring = other.getBione(bicode);
            if (StringUtil.isEmpty(outstring)) {
                outstring = "0";
            }
            try {
                fpqEntity.setValue(Double.parseDouble(outstring));
            } catch (Exception e) {

            }
            return new ResponseEntity(fpqEntity, HttpStatus.OK);

        } else if (StringUtil.strPos(bitype, "zfl")) {
            String outstring = "0";
            outstring = other.getBione(bicode);
            if (StringUtil.isEmpty(outstring)) {
                outstring = "0";
            }
            try {
                zflEntity.setValue(Long.parseLong(outstring));
            } catch (Exception e) {

            }
            return new ResponseEntity(zflEntity, HttpStatus.OK);
        } else if (StringUtil.strPos(bitype, "bnz")) {
            String outstring = "0";
            outstring = other.getBione(bicode);
            if (StringUtil.isEmpty(outstring)) {
                outstring = "0";
            }
            try {
                bnzflEntity.setValue(Long.parseLong(outstring));
            } catch (Exception e) {

            }
            return new ResponseEntity(bnzflEntity, HttpStatus.OK);

        } else if (StringUtil.strPos(bitype, "dtfl")) {
            String outstring = "0";
            outstring = other.getBione(bicode);
            if (StringUtil.isEmpty(outstring)) {
                outstring = "0";
            }
            try {
                dtflEntity.setValue(Long.parseLong(outstring));
            } catch (Exception e) {

            }
            return new ResponseEntity(dtflEntity, HttpStatus.OK);

        } else if (StringUtil.strPos(bitype, "dyfl")) {
            String outstring = "0";
            outstring = other.getBione(bicode);
            try {
                dyflEntity.setValue(Long.parseLong(outstring));
            } catch (Exception e) {

            }
            return new ResponseEntity(dyflEntity, HttpStatus.OK);

        } else if (StringUtil.strPos(bitype, "bg")) {
            List<org.jeecg.modules.bi.bidata.bientity.bgEntity.DataBean> ll = new ArrayList<org.jeecg.modules.bi.bidata.bientity.bgEntity.DataBean>();
            try {
                for (FxjoutputEntity f : list) {
                    org.jeecg.modules.bi.bidata.bientity.bgEntity.DataBean bean = new bgEntity.DataBean();
                    bean.setType1(f.getQuery01());
                    bean.setType2(f.getQuery02());
                    bean.setType3(f.getQuery03());
                    ll.add(bean);
                }
            } catch (Exception e) {

            }
            return new ResponseEntity(ll, HttpStatus.OK);
        } else if (StringUtil.strPos(bitype, "hxt")) {//环形图
            hxtEntity.DataBean dataBean = new hxtEntity.DataBean();
            dataBean.setLabel(label);
            dataBean.setData(list.get(0).getQuery02());
            dataBean.setValue(list.get(0).getQuery01());
            hxtEntity.setData(dataBean);
            return new ResponseEntity(dataBean, HttpStatus.OK);


        } else if (StringUtil.strPos(bitype, "label")) {
            labelEntity.DataBean dataBean = new labelEntity.DataBean();
            dataBean.setLabel(label);
            dataBean.setData(list.get(0).getQuery02());
            dataBean.setValue(list.get(0).getQuery01());
            labelEntity.setData(dataBean);

            return new ResponseEntity(labelEntity, HttpStatus.OK);

        } else if (StringUtil.strPos(bitype, "ybp")) {//仪表盘
            ybpEntity.DBean dBean = new ybpEntity.DBean();
            dBean.setMax(100);
            dBean.setMin(1);
            dBean.setUnit("%");
            dBean.setLabel("空余储位");
            String ybp = other.getBione(bicode);
            if (StringUtil.isEmpty(ybp)) {
                ybp = "0";
            }
            dBean.setValue(Integer.parseInt(ybp));
            return new ResponseEntity(dBean, HttpStatus.OK);


        } else if (StringUtil.strPos(bitype, "list")) {
            return new ResponseEntity(list, HttpStatus.OK);
        } else if (StringUtil.strPos(bitype, "per")) {
            perEntity.DataBean dataBean = new perEntity.DataBean();
            dataBean.setMax(100);
            dataBean.setMin(0);
            dataBean.setUnit("%");
            dataBean.setName(label);
            String per = other.getBione(bicode);
            if (StringUtil.isEmpty(per)) {
                per = "0";
            }
            dataBean.setValue(Integer.parseInt(per));
            perEntity.setData(dataBean);
            return new ResponseEntity(perEntity, HttpStatus.OK);

        } else {
            return new ResponseEntity("无数据", HttpStatus.OK);
        }

    }


}
