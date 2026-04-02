package com.base;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.util.StringUtil;
import com.base.modules.app.entity.WmsAppFunction;
import com.base.modules.app.entity.WmsAppRole;
import com.base.modules.app.entity.WmsAppUser;
import com.base.modules.lwwms.data.entity.LwCusWlData;
import com.base.modules.lwwms.document.entity.LwDocument;
import com.base.modules.lwwms.document.entity.LwDocumentBomItem;
import com.base.modules.lwwms.document.entity.LwDocumentItem;
import com.base.modules.lwwms.pda.entity.BusiLwPda01;
import com.base.modules.lwwms.pda.entity.BusiLwPda01His;
import com.base.modules.lwwms.push.entity.LwPushItem;
import com.base.modules.system.entity.*;
import com.base.modules.wms.aps.entity.BusiQitaoItem1;
import com.base.modules.wms.aps.entity.BusiQitaoItem2;
import com.base.modules.wms.aps.entity.BusiQitaoMain;
import com.base.modules.wms.aps.entity.BusiQtResourcePlan;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.bms.entity.*;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.comconf.entity.*;
import com.base.modules.wms.config.entity.*;
import com.base.modules.wms.cont.entity.ContMain;
import com.base.modules.wms.cont.entity.ContRelType;
import com.base.modules.wms.cont.entity.ContType;
import com.base.modules.wms.cont.entity.ContYjRule;
import com.base.modules.wms.di.entity.DiItDs;
import com.base.modules.wms.di.entity.DiItMethod;
import com.base.modules.wms.di.entity.DiItRule;
import com.base.modules.wms.ot.entity.*;
import com.base.modules.wms.print.entity.PrintLog;
import com.base.modules.wms.print.entity.PrintServer;
import com.base.modules.wms.print.entity.PrintTemp;
import com.base.modules.wms.print.entity.PrintTempDetail;
import com.base.modules.wms.pz.entity.PzFlow;
import com.base.modules.wms.pz.entity.PzFlowTask;
import com.base.modules.wms.sps.entity.SpsAgvAddr;
import com.base.modules.wms.sps.entity.SpsBindingAgv;
import com.base.modules.wms.sps.entity.SpsDevice;
import com.base.modules.wms.sps.entity.SpsMessage;
import io.swagger.annotations.ApiModelProperty;
import org.jeecg.modules.jmreport.desreport.entity.JimuReport;
import org.jeecg.modules.jmreport.desreport.entity.JimuReportLink;
import org.jeecg.modules.jmreport.desreport.entity.JimuReportShare;
import org.jeecg.modules.online.auth.entity.OnlAuthData;
import org.jeecg.modules.online.auth.entity.OnlAuthPage;
import org.jeecg.modules.online.auth.entity.OnlAuthRelation;
import org.jeecg.modules.online.cgform.entity.*;
import org.jeecg.modules.online.cgreport.entity.OnlCgreportHead;
import org.jeecg.modules.online.cgreport.entity.OnlCgreportItem;
import org.jeecg.modules.online.cgreport.entity.OnlCgreportParam;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class DBTableTest {

    // 连接数据库的相关信息
    private static final String url = "jdbc:sqlserver://8.134.145.122:1433;databaseName=lwwms";
    private static final String username = "sa";
    private static final String password = "Zzerp123";


    private static final String biao = "jimu_report_share,busi_resourse_use,base_unit,joa_demo,oms_busi_im,busi_rfid_ini,base_unnormal,wms_app_function,busi_unnaomal_deal,base_bom,busi_lw_pda01,busi_scan_goods,wms_app_role,busi_scan_log,base_bom_children,wms_app_user,busi_unnormal,busi_shouhuo_confirm,base_user_conf,sys_category,oms_busi_im_info,busi_work,sys_check_rule,busi_stock,base_work_time,base_car,busi_lw_pda01_his,base_check_desc,base_yuku_conf,busi_work_info,base_checkitem,busi_stock_freeze,bill_seq,busi_im_box_copy,busi_xx_scan_log,bms_bill_h,oms_order_deal,base_container,oms_order_deal_detail,ces_field_kongj,busi_stock_his,bms_bill_i,ces_order_customer,base_container_type,ces_order_goods,bms_cost,ces_order_main,ces_shop_goods,bms_cost_detail,base_customer,ces_shop_type,busi_stock_his_total,comconf_cal,bms_cost_rule_h,base_data,comconf_modfun,comconf_modfun_as,busi_stock_seq,bms_cost_rule_i,comconf_module,busi_stock_trim_log,bms_cost_source,comconf_shift,bms_cost_type,busi_task_faliao,oss_file,lw_push_item,comconf_wf,sys_data_source,bms_cs_type,busi_om_info_20230702,ot_cont_task,sys_depart,conf_bin_formed,sys_depart_permission,bms_fi_company,ot_cont_task_oper,busi_task_faliao_his,sys_depart_role,sys_depart_role_permission,bms_invoice,ot_insp_record,conf_bin_type,sys_depart_role_user,sys_dict,bms_payment,ot_insp_record_son,conf_chk_unit,busi_task_fanbao,sys_dict_item,txt_log,sys_fill_rule,busi_attch,mom_data_collect_mes,ot_insp_rule,sys_gateway_route,ot_insp_rule_son,sys_permission,busi_bin_bind,ot_ly_ngreason,busi_task_fanbao_his,sys_permission_data_rule,sys_position,busi_car_seq,ot_ly_oper,sys_quartz_job,sys_role,ot_ly_reldep,busi_task_guiwei,sys_role_permission,lw_document_bom_item,sys_sms,busi_check_info,ot_ly_scrap,sys_sms_template,conf_door,sys_tenant,busi_check_log,ot_ly_task,busi_task_guiwei_his,sys_third_account,lw_document,conf_factory,sys_user,busi_day_plan,ot_mac_area,sys_user_agent,conf_mat_stor_type_marked,sys_user_depart,ot_mac_ngreason,sys_data_log,busi_task_his_total,sys_user_role,lw_document_item,conf_mat_stor_unit_marked,sys_log,sysdiagrams,busi_door_scan_log,ot_mac_oper_item,sys_announcement_send,test_demo,conf_pick_up,sys_announcement,busi_task_im,test_enhance_select,busi_gd_scan_log,ot_mac_task,test_note,conf_stor_area,test_online_link,ot_mac_task_oper,test_order_main,conf_stor_type,test_order_product,busi_im,ot_recheck_item,busi_task_im_his,test_person,lw_cus_wl_data,test_shoptype_tree,ot_recheck_task,tmp_report_data_1,tmp_report_data_income,print_log,wl_browsing_record,onl_auth_data,busi_task_jiagong,wl_cus,onl_auth_page,wl_production,print_server,onl_auth_relation,wl_quotatefee_detail,busi_im_box,onl_cgform_button,wl_quotation,onl_cgform_enhance_java,busi_task_jiagong_his,wl_quotation_detail,busi_im_info,print_temp,onl_cgform_enhance_js,wl_quotation_difference,onl_cgform_enhance_sql,print_temp_detail,onl_cgform_field,pz_data_trans,onl_cgform_head,busi_task_jihe,pz_flow,onl_cgform_index,onl_cgreport_head,conf_strategy_bin_type,pz_flow_task,onl_cgreport_item,onl_cgreport_param,conf_strategy_gi_order_by,busi_task_jihe_his,conf_code,pz_syscode,conf_strategy_gr_order_by,base_device,pz_syscode_seq,busi_im_om_log,pz_task,conf_strategy_stor_area,busi_task_jipei,pz_unnormal,busi_lading_order,qrtz_blob_triggers,conf_strategy_stor_unit,busi_mes_join_epc,base_goods,qrtz_calendars,qrtz_cron_triggers,conf_strategy_wh,busi_task_jipei_his,qrtz_fired_triggers,act_evt_log,busi_om,qrtz_job_details,conf_wave,qrtz_locks,act_ge_bytearray,qrtz_paused_trigger_grps,conf_wh,busi_task_log,act_ge_property,qrtz_scheduler_state,act_hi_actinst,qrtz_simple_triggers,conf_wh_addr,qrtz_simprop_triggers,busi_task_pandian,act_hi_attachment,busi_om_info,qrtz_triggers,conf_wh_control,act_hi_comment,rep_demo_dxtj,act_hi_detail,rep_demo_employee,conf_wh_pick,act_hi_identitylink,rep_demo_gongsi,act_hi_procinst,rep_demo_jianpiao,cont_main,base_goods_change_log,sps_agv_addr,act_hi_taskinst,busi_pandian_cmpre,cont_rel_type,base_goods_change_unit,busi_im_box_copy1,sps_binding_agv,busi_task_pandian_his,act_hi_varinst,cont_type,act_id_group,base_goods_stor,sps_device,act_id_info,oms_orderdownload_config_detail,cont_yj_rule,act_id_membership,base_goods_supply,oms_orderdownload_config,sps_message,act_id_user,busi_plan,demo,busi_task_shangxian,act_procdef_info,demo_field_def_val_main,act_re_deployment,demo_field_def_val_sub,base_goods_transport_stor,di_it_ds,act_re_model,busi_task_shangxian_his,di_it_log,act_re_procdef,di_it_method,act_ru_event_subscr,busi_task_shengju,busi_plan_info,di_it_rule,act_ru_execution,jeecg_monthly_growth_analysis,act_ru_identitylink,base_multilingual,jeecg_order_customer,busi_task_shengju_his,act_ru_job,busi_po_h,base_pda_task_conf,jeecg_order_main,jeecg_order_ticket,act_ru_task,busi_po_i,base_pda_task_conf_son,jeecg_project_nature_income,jimu_dict,busi_task_yiku,act_ru_variable,busi_qitao_item1,base_schedule_info,jimu_dict_item,act_z_business,base_sup_bin,jimu_report,busi_qitao_item2,jimu_report_data_source,base_sup_bin_item,jimu_report_db,busi_qitao_main,jimu_report_db_field,act_z_node,base_supply,base_auth_mana,jimu_report_db_param,busi_task_yiku_his,busi_qt_resource_plan,jimu_report_link,base_user,act_z_process,busi_resource_plan,base_supply_file,base_bin,jimu_report_map";
    private static final String biao2 = "JimuReportShare.class,BusiResourseUse,BaseUnit,JoaDemo,OmsBusiIm,BusiRfidIni,BaseUnnormal,WmsAppFunction,BusiUnnaomalDeal,BaseBom,BusiLwPda01,BusiScanGoods,WmsAppRole,BusiScanLog,BaseBomChildren,WmsAppUser,BusiUnnormal,BusiShouhuoConfirm,BaseUserConf,SysCategory,OmsBusiImInfo,BusiWork,SysCheckRule,BusiStock,BaseWorkTime,BaseCar,BusiLwPda01His,BaseCheckDesc,BaseYukuConf,BusiWorkInfo,BaseCheckitem,BusiStockFreeze,BillSeq,BusiImBoxCopy,BusiXxScanLog,BmsBillH,OmsOrderDeal,BaseContainer,OmsOrderDealDetail,CesFieldKongj,BusiStockHis,BmsBillI,CesOrderCustomer,BaseContainerType,CesOrderGoods,BmsCost,CesOrderMain,CesShopGoods,BmsCostDetail,BaseCustomer,CesShopType,BusiStockHisTotal,ComconfCal,BmsCostRuleH,BaseData,ComconfModfun,ComconfModfunAs,BusiStockSeq,BmsCostRuleI,ComconfModule,BusiStockTrimLog,BmsCostSource,ComconfShift,BmsCostType,BusiTaskFaliao,OssFile,LwPushItem,ComconfWf,SysDataSource,BmsCsType,BusiOmInfo20230702,OtContTask,SysDepart,ConfBinFormed,SysDepartPermission,BmsFiCompany,OtContTaskOper,BusiTaskFaliaoHis,SysDepartRole,SysDepartRolePermission,BmsInvoice,OtInspRecord,ConfBinType,SysDepartRoleUser,SysDict,BmsPayment,OtInspRecordSon,ConfChkUnit,BusiTaskFanbao,SysDictItem,TxtLog,SysFillRule,BusiAttch,MomDataCollectMes,OtInspRule,SysGatewayRoute,OtInspRuleSon,SysPermission,BusiBinBind,OtLyNgreason,BusiTaskFanbaoHis,SysPermissionDataRule,SysPosition,BusiCarSeq,OtLyOper,SysQuartzJob,SysRole,OtLyReldep,BusiTaskGuiwei,SysRolePermission,LwDocumentBomItem,SysSms,BusiCheckInfo,OtLyScrap,SysSmsTemplate,ConfDoor,SysTenant,BusiCheckLog,OtLyTask,BusiTaskGuiweiHis,SysThirdAccount,LwDocument,ConfFactory,SysUser,BusiDayPlan,OtMacArea,SysUserAgent,ConfMatStorTypeMarked,SysUserDepart,OtMacNgreason,SysDataLog,BusiTaskHisTotal,SysUserRole,LwDocumentItem,ConfMatStorUnitMarked,SysLog,Sysdiagrams,BusiDoorScanLog,OtMacOperItem,SysAnnouncementSend,TestDemo,ConfPickUp,SysAnnouncement,BusiTaskIm,TestEnhanceSelect,BusiGdScanLog,OtMacTask,TestNote,ConfStorArea,TestOnlineLink,OtMacTaskOper,TestOrderMain,ConfStorType,TestOrderProduct,BusiIm,OtRecheckItem,BusiTaskImHis,TestPerson,LwCusWlData,TestShoptypeTree,OtRecheckTask,TmpReportData1,TmpReportDataIncome,PrintLog,WlBrowsingRecord,OnlAuthData,BusiTaskJiagong,WlCus,OnlAuthPage,WlProduction,PrintServer,OnlAuthRelation,WlQuotatefeeDetail,BusiImBox,OnlCgformButton,WlQuotation,OnlCgformEnhanceJava,BusiTaskJiagongHis,WlQuotationDetail,BusiImInfo,PrintTemp,OnlCgformEnhanceJs,WlQuotationDifference,OnlCgformEnhanceSql,PrintTempDetail,OnlCgformField,PzDataTrans,OnlCgformHead,BusiTaskJihe,PzFlow,OnlCgformIndex,OnlCgreportHead,ConfStrategyBinType,PzFlowTask,OnlCgreportItem,OnlCgreportParam,ConfStrategyGiOrderBy,BusiTaskJiheHis,ConfCode,PzSyscode,ConfStrategyGrOrderBy,BaseDevice,PzSyscodeSeq,BusiImOmLog,PzTask,ConfStrategyStorArea,BusiTaskJipei,PzUnnormal,BusiLadingOrder,QrtzBlobTriggers,ConfStrategyStorUnit,BusiMesJoinEpc,BaseGoods,QrtzCalendars,QrtzCronTriggers,ConfStrategyWh,BusiTaskJipeiHis,QrtzFiredTriggers,ActEvtLog,BusiOm,QrtzJobDetails,ConfWave,QrtzLocks,ActGeBytearray,QrtzPausedTriggerGrps,ConfWh,BusiTaskLog,ActGeProperty,QrtzSchedulerState,ActHiActinst,QrtzSimpleTriggers,ConfWhAddr,QrtzSimpropTriggers,BusiTaskPandian,ActHiAttachment,BusiOmInfo,QrtzTriggers,ConfWhControl,ActHiComment,RepDemoDxtj,ActHiDetail,RepDemoEmployee,ConfWhPick,ActHiIdentitylink,RepDemoGongsi,ActHiProcinst,RepDemoJianpiao,ContMain,BaseGoodsChangeLog,SpsAgvAddr,ActHiTaskinst,BusiPandianCmpre,ContRelType,BaseGoodsChangeUnit,BusiImBoxCopy1,SpsBindingAgv,BusiTaskPandianHis,ActHiVarinst,ContType,ActIdGroup,BaseGoodsStor,SpsDevice,ActIdInfo,OmsOrderdownloadConfigDetail,ContYjRule,ActIdMembership,BaseGoodsSupply,OmsOrderdownloadConfig,SpsMessage,ActIdUser,BusiPlan,Demo,BusiTaskShangxian,ActProcdefInfo,DemoFieldDefValMain,ActReDeployment,DemoFieldDefValSub,BaseGoodsTransportStor,DiItDs,ActReModel,BusiTaskShangxianHis,DiItLog,ActReProcdef,DiItMethod,ActRuEventSubscr,BusiTaskShengju,BusiPlanInfo,DiItRule,ActRuExecution,JeecgMonthlyGrowthAnalysis,ActRuIdentitylink,BaseMultilingual,JeecgOrderCustomer,BusiTaskShengjuHis,ActRuJob,BusiPoH,BasePdaTaskConf,JeecgOrderMain,JeecgOrderTicket,ActRuTask,BusiPoI,BasePdaTaskConfSon,JeecgProjectNatureIncome,JimuDict,BusiTaskYiku,ActRuVariable,BusiQitaoItem1,BaseScheduleInfo,JimuDictItem,ActZBusiness,BaseSupBin,JimuReport,BusiQitaoItem2,JimuReportDataSource,BaseSupBinItem,JimuReportDb,BusiQitaoMain,JimuReportDbField,ActZNode,BaseSupply,BaseAuthMana,JimuReportDbParam,BusiTaskYikuHis,BusiQtResourcePlan,JimuReportLink,BaseUser,ActZProcess,BusiResourcePlan,BaseSupplyFile,BaseBin,JimuReportMap";


    public static void main(String[] args) {
        List<BusiTaskPandianHis> list = new ArrayList<>();
        BusiTaskPandianHis busiTaskPandianHis1 = new BusiTaskPandianHis();
        busiTaskPandianHis1.setMaterialCode("a");
        busiTaskPandianHis1.setImBatchNo("a");
        busiTaskPandianHis1.setCreateTime(new Date(20240304));
        list.add(busiTaskPandianHis1);
        BusiTaskPandianHis busiTaskPandianHis2 = new BusiTaskPandianHis();
        busiTaskPandianHis2.setMaterialCode("a");
        busiTaskPandianHis2.setImBatchNo("a");
        busiTaskPandianHis2.setCreateTime(new Date(20240305));
        list.add(busiTaskPandianHis2);
        BusiTaskPandianHis busiTaskPandianHis3 = new BusiTaskPandianHis();
        busiTaskPandianHis3.setMaterialCode("a");
        busiTaskPandianHis3.setImBatchNo("a");
        busiTaskPandianHis3.setCreateTime(new Date(20240306));
        list.add(busiTaskPandianHis3);
        BusiTaskPandianHis busiTaskPandianHis4 = new BusiTaskPandianHis();
        busiTaskPandianHis4.setMaterialCode("b");
        busiTaskPandianHis4.setImBatchNo("b");
        busiTaskPandianHis4.setCreateTime(new Date(20240306));
        list.add(busiTaskPandianHis4);
        BusiTaskPandianHis busiTaskPandianHis5 = new BusiTaskPandianHis();
        busiTaskPandianHis5.setMaterialCode("c");
        busiTaskPandianHis5.setImBatchNo("c");
        busiTaskPandianHis5.setCreateTime(new Date(20240306));
        list.add(busiTaskPandianHis5);


        List<BusiTaskPandianHis> busiScanLogWvs = new ArrayList<>(list.subList(0, 2 ));
        list.subList(0, 2).clear();
            List<String> markNoList = busiScanLogWvs.stream()
                    .map(BusiTaskPandianHis::getMaterialCode)
                    .collect(Collectors.toList());
        System.out.println(JSON.toJSONString(markNoList));
//        String[] split = biao.split(",");
//
//        Map<String, String> fieldDescriptions = getFieldDescriptions(BusiIm.class);
//        syncDescriptionsToDatabase(fieldDescriptions, "busi_im");
//        Map<String, String> fieldDescriptions1 = getFieldDescriptions(JimuReportShare.class);
//        syncDescriptionsToDatabase(fieldDescriptions1, "jimu_report_share");
//        Map<String, String> fieldDescriptions2 = getFieldDescriptions(BusiResourseUse.class);
//        syncDescriptionsToDatabase(fieldDescriptions2, "busi_resourse_use");
//        Map<String, String> fieldDescriptions3 = getFieldDescriptions(BaseUnit.class);
//        syncDescriptionsToDatabase(fieldDescriptions3, "base_unit");
////        Map<String, String> fieldDescriptions4 = getFieldDescriptions(JoaDemo.class);
////        syncDescriptionsToDatabase(fieldDescriptions4, "joa_demo");
////        Map<String, String> fieldDescriptions5 = getFieldDescriptions(OmsBusiIm.class);
////        syncDescriptionsToDatabase(fieldDescriptions5, "oms_busi_im");
//        Map<String, String> fieldDescriptions6 = getFieldDescriptions(BusiRfidIni.class);
//        syncDescriptionsToDatabase(fieldDescriptions6, "busi_rfid_ini");
//        Map<String, String> fieldDescriptions7 = getFieldDescriptions(BaseUnnormal.class);
//        syncDescriptionsToDatabase(fieldDescriptions7, "base_unnormal");
//        Map<String, String> fieldDescriptions8 = getFieldDescriptions(WmsAppFunction.class);
//        syncDescriptionsToDatabase(fieldDescriptions8, "wms_app_function");
//        Map<String, String> fieldDescriptions9 = getFieldDescriptions(BusiUnnaomalDeal.class);
//        syncDescriptionsToDatabase(fieldDescriptions9, "busi_unnaomal_deal");
//        Map<String, String> fieldDescriptions10 = getFieldDescriptions(BaseBom.class);
//        syncDescriptionsToDatabase(fieldDescriptions10, "base_bom");
//        Map<String, String> fieldDescriptions11 = getFieldDescriptions(BusiLwPda01.class);
//        syncDescriptionsToDatabase(fieldDescriptions11, "busi_lw_pda01");
//        Map<String, String> fieldDescriptions12 = getFieldDescriptions(BusiScanGoods.class);
//        syncDescriptionsToDatabase(fieldDescriptions12, "busi_scan_goods");
//        Map<String, String> fieldDescriptions13 = getFieldDescriptions(WmsAppRole.class);
//        syncDescriptionsToDatabase(fieldDescriptions13, "wms_app_role");
//        Map<String, String> fieldDescriptions14 = getFieldDescriptions(BusiScanLog.class);
//        syncDescriptionsToDatabase(fieldDescriptions14, "busi_scan_log");
//        Map<String, String> fieldDescriptions15 = getFieldDescriptions(BaseBomChildren.class);
//        syncDescriptionsToDatabase(fieldDescriptions15, "base_bom_children");
//        Map<String, String> fieldDescriptions16 = getFieldDescriptions(WmsAppUser.class);
//        syncDescriptionsToDatabase(fieldDescriptions16, "wms_app_user");
//        Map<String, String> fieldDescriptions17 = getFieldDescriptions(BusiUnnormal.class);
//        syncDescriptionsToDatabase(fieldDescriptions17, "busi_unnormal");
//        Map<String, String> fieldDescriptions18 = getFieldDescriptions(BusiShouhuoConfirm.class);
//        syncDescriptionsToDatabase(fieldDescriptions18, "busi_shouhuo_confirm");
//        Map<String, String> fieldDescriptions19 = getFieldDescriptions(BaseUserConf.class);
//        syncDescriptionsToDatabase(fieldDescriptions19, "base_user_conf");
//        Map<String, String> fieldDescriptions20 = getFieldDescriptions(SysCategory.class);
//        syncDescriptionsToDatabase(fieldDescriptions20, "sys_category");
////        Map<String, String> fieldDescriptions21 = getFieldDescriptions(OmsBusiImInfo.class);
////        syncDescriptionsToDatabase(fieldDescriptions21, "oms_busi_im_info");
//        Map<String, String> fieldDescriptions22 = getFieldDescriptions(BusiWork.class);
//        syncDescriptionsToDatabase(fieldDescriptions22, "busi_work");
//        Map<String, String> fieldDescriptions23 = getFieldDescriptions(SysCheckRule.class);
//        syncDescriptionsToDatabase(fieldDescriptions23, "sys_check_rule");
//        Map<String, String> fieldDescriptions24 = getFieldDescriptions(BusiStock.class);
//        syncDescriptionsToDatabase(fieldDescriptions24, "busi_stock");
//        Map<String, String> fieldDescriptions25 = getFieldDescriptions(BaseWorkTime.class);
//        syncDescriptionsToDatabase(fieldDescriptions25, "base_work_time");
//        Map<String, String> fieldDescriptions26 = getFieldDescriptions(BaseCar.class);
//        syncDescriptionsToDatabase(fieldDescriptions26, "base_car");
//        Map<String, String> fieldDescriptions27 = getFieldDescriptions(BusiLwPda01His.class);
//        syncDescriptionsToDatabase(fieldDescriptions27, "busi_lw_pda01_his");
//        Map<String, String> fieldDescriptions28 = getFieldDescriptions(BaseCheckDesc.class);
//        syncDescriptionsToDatabase(fieldDescriptions28, "base_check_desc");
//        Map<String, String> fieldDescriptions29 = getFieldDescriptions(BaseYukuConf.class);
//        syncDescriptionsToDatabase(fieldDescriptions29, "base_yuku_conf");
//        Map<String, String> fieldDescriptions30 = getFieldDescriptions(BusiWorkInfo.class);
//        syncDescriptionsToDatabase(fieldDescriptions30, "busi_work_info");
//        Map<String, String> fieldDescriptions31 = getFieldDescriptions(BaseCheckitem.class);
//        syncDescriptionsToDatabase(fieldDescriptions31, "base_checkitem");
//        Map<String, String> fieldDescriptions32 = getFieldDescriptions(BusiStockFreeze.class);
//        syncDescriptionsToDatabase(fieldDescriptions32, "busi_stock_freeze");
//        Map<String, String> fieldDescriptions33 = getFieldDescriptions(BillSeq.class);
//        syncDescriptionsToDatabase(fieldDescriptions33, "bill_seq");
////        Map<String, String> fieldDescriptions34 = getFieldDescriptions(BusiImBoxCopy.class);
////        syncDescriptionsToDatabase(fieldDescriptions34, "busi_im_box_copy");
//        Map<String, String> fieldDescriptions35 = getFieldDescriptions(BusiXxScanLog.class);
//        syncDescriptionsToDatabase(fieldDescriptions35, "busi_xx_scan_log");
//        Map<String, String> fieldDescriptions36 = getFieldDescriptions(BmsBillH.class);
//        syncDescriptionsToDatabase(fieldDescriptions36, "bms_bill_h");
////        Map<String, String> fieldDescriptions37 = getFieldDescriptions(OmsOrderDeal.class);
////        syncDescriptionsToDatabase(fieldDescriptions37, "oms_order_deal");
//        Map<String, String> fieldDescriptions38 = getFieldDescriptions(BaseContainer.class);
//        syncDescriptionsToDatabase(fieldDescriptions38, "base_container");
////        Map<String, String> fieldDescriptions39 = getFieldDescriptions(OmsOrderDealDetail.class);
////        syncDescriptionsToDatabase(fieldDescriptions39, "oms_order_deal_detail");
////        Map<String, String> fieldDescriptions40 = getFieldDescriptions(CesFieldKongj.class);
////        syncDescriptionsToDatabase(fieldDescriptions40, "ces_field_kongj");
//        Map<String, String> fieldDescriptions41 = getFieldDescriptions(BusiStockHis.class);
//        syncDescriptionsToDatabase(fieldDescriptions41, "busi_stock_his");
//        Map<String, String> fieldDescriptions42 = getFieldDescriptions(BmsBillI.class);
//        syncDescriptionsToDatabase(fieldDescriptions42, "bms_bill_i");
////        Map<String, String> fieldDescriptions43 = getFieldDescriptions(CesOrderCustomer.class);
////        syncDescriptionsToDatabase(fieldDescriptions43, "ces_order_customer");
//        Map<String, String> fieldDescriptions44 = getFieldDescriptions(BaseContainerType.class);
//        syncDescriptionsToDatabase(fieldDescriptions44, "base_container_type");
////        Map<String, String> fieldDescriptions45 = getFieldDescriptions(CesOrderGoods.class);
////        syncDescriptionsToDatabase(fieldDescriptions45, "ces_order_goods");
//        Map<String, String> fieldDescriptions46 = getFieldDescriptions(BmsCost.class);
//        syncDescriptionsToDatabase(fieldDescriptions46, "bms_cost");
////        Map<String, String> fieldDescriptions47 = getFieldDescriptions(CesOrderMain.class);
////        syncDescriptionsToDatabase(fieldDescriptions47, "ces_order_main");
////        Map<String, String> fieldDescriptions48 = getFieldDescriptions(CesShopGoods.class);
////        syncDescriptionsToDatabase(fieldDescriptions48, "ces_shop_goods");
//        Map<String, String> fieldDescriptions49 = getFieldDescriptions(BmsCostDetail.class);
//        syncDescriptionsToDatabase(fieldDescriptions49, "bms_cost_detail");
//        Map<String, String> fieldDescriptions50 = getFieldDescriptions(BaseCustomer.class);
//        syncDescriptionsToDatabase(fieldDescriptions50, "base_customer");
////        Map<String, String> fieldDescriptions51 = getFieldDescriptions(CesShopType.class);
////        syncDescriptionsToDatabase(fieldDescriptions51, "ces_shop_type");
////        Map<String, String> fieldDescriptions52 = getFieldDescriptions(BusiStockHisTotal.class);
////        syncDescriptionsToDatabase(fieldDescriptions52, "busi_stock_his_total");
//        Map<String, String> fieldDescriptions53 = getFieldDescriptions(ComconfCal.class);
//        syncDescriptionsToDatabase(fieldDescriptions53, "comconf_cal");
//        Map<String, String> fieldDescriptions54 = getFieldDescriptions(BmsCostRuleH.class);
//        syncDescriptionsToDatabase(fieldDescriptions54, "bms_cost_rule_h");
//        Map<String, String> fieldDescriptions55 = getFieldDescriptions(BaseData.class);
//        syncDescriptionsToDatabase(fieldDescriptions55, "base_data");
//        Map<String, String> fieldDescriptions56 = getFieldDescriptions(ComconfModfun.class);
//        syncDescriptionsToDatabase(fieldDescriptions56, "comconf_modfun");
//        Map<String, String> fieldDescriptions57 = getFieldDescriptions(ComconfModfunAs.class);
//        syncDescriptionsToDatabase(fieldDescriptions57, "comconf_modfun_as");
//        Map<String, String> fieldDescriptions58 = getFieldDescriptions(BusiStockSeq.class);
//        syncDescriptionsToDatabase(fieldDescriptions58, "busi_stock_seq");
//        Map<String, String> fieldDescriptions59 = getFieldDescriptions(BmsCostRuleI.class);
//        syncDescriptionsToDatabase(fieldDescriptions59, "bms_cost_rule_i");
//        Map<String, String> fieldDescriptions60 = getFieldDescriptions(ComconfModule.class);
//        syncDescriptionsToDatabase(fieldDescriptions60, "comconf_module");
//        Map<String, String> fieldDescriptions61 = getFieldDescriptions(BusiStockTrimLog.class);
//        syncDescriptionsToDatabase(fieldDescriptions61, "busi_stock_trim_log");
//        Map<String, String> fieldDescriptions62 = getFieldDescriptions(BmsCostSource.class);
//        syncDescriptionsToDatabase(fieldDescriptions62, "bms_cost_source");
//        Map<String, String> fieldDescriptions63 = getFieldDescriptions(ComconfShift.class);
//        syncDescriptionsToDatabase(fieldDescriptions63, "comconf_shift");
//        Map<String, String> fieldDescriptions64 = getFieldDescriptions(BmsCostType.class);
//        syncDescriptionsToDatabase(fieldDescriptions64, "bms_cost_type");
//        Map<String, String> fieldDescriptions65 = getFieldDescriptions(BusiTaskFaliao.class);
//        syncDescriptionsToDatabase(fieldDescriptions65, "busi_task_faliao");
////        Map<String, String> fieldDescriptions66 = getFieldDescriptions(OssFile.class);
////        syncDescriptionsToDatabase(fieldDescriptions66, "oss_file");
//        Map<String, String> fieldDescriptions67 = getFieldDescriptions(LwPushItem.class);
//        syncDescriptionsToDatabase(fieldDescriptions67, "lw_push_item");
//        Map<String, String> fieldDescriptions68 = getFieldDescriptions(ComconfWf.class);
//        syncDescriptionsToDatabase(fieldDescriptions68, "comconf_wf");
//        Map<String, String> fieldDescriptions69 = getFieldDescriptions(SysDataSource.class);
//        syncDescriptionsToDatabase(fieldDescriptions69, "sys_data_source");
//        Map<String, String> fieldDescriptions70 = getFieldDescriptions(BmsCsType.class);
//        syncDescriptionsToDatabase(fieldDescriptions70, "bms_cs_type");
////        Map<String, String> fieldDescriptions71 = getFieldDescriptions(BusiOmInfo20230702.class);
////        syncDescriptionsToDatabase(fieldDescriptions71, "busi_om_info_20230702");
//        Map<String, String> fieldDescriptions72 = getFieldDescriptions(OtContTask.class);
//        syncDescriptionsToDatabase(fieldDescriptions72, "ot_cont_task");
//        Map<String, String> fieldDescriptions73 = getFieldDescriptions(SysDepart.class);
//        syncDescriptionsToDatabase(fieldDescriptions73, "sys_depart");
//        Map<String, String> fieldDescriptions74 = getFieldDescriptions(ConfBinFormed.class);
//        syncDescriptionsToDatabase(fieldDescriptions74, "conf_bin_formed");
//        Map<String, String> fieldDescriptions75 = getFieldDescriptions(SysDepartPermission.class);
//        syncDescriptionsToDatabase(fieldDescriptions75, "sys_depart_permission");
//        Map<String, String> fieldDescriptions76 = getFieldDescriptions(BmsFiCompany.class);
//        syncDescriptionsToDatabase(fieldDescriptions76, "bms_fi_company");
//        Map<String, String> fieldDescriptions77 = getFieldDescriptions(OtContTaskOper.class);
//        syncDescriptionsToDatabase(fieldDescriptions77, "ot_cont_task_oper");
//        Map<String, String> fieldDescriptions78 = getFieldDescriptions(BusiTaskFaliaoHis.class);
//        syncDescriptionsToDatabase(fieldDescriptions78, "busi_task_faliao_his");
//        Map<String, String> fieldDescriptions79 = getFieldDescriptions(SysDepartRole.class);
//        syncDescriptionsToDatabase(fieldDescriptions79, "sys_depart_role");
//        Map<String, String> fieldDescriptions80 = getFieldDescriptions(SysDepartRolePermission.class);
//        syncDescriptionsToDatabase(fieldDescriptions80, "sys_depart_role_permission");
//        Map<String, String> fieldDescriptions81 = getFieldDescriptions(BmsInvoice.class);
//        syncDescriptionsToDatabase(fieldDescriptions81, "bms_invoice");
//        Map<String, String> fieldDescriptions82 = getFieldDescriptions(OtInspRecord.class);
//        syncDescriptionsToDatabase(fieldDescriptions82, "ot_insp_record");
//        Map<String, String> fieldDescriptions83 = getFieldDescriptions(ConfBinType.class);
//        syncDescriptionsToDatabase(fieldDescriptions83, "conf_bin_type");
//        Map<String, String> fieldDescriptions84 = getFieldDescriptions(SysDepartRoleUser.class);
//        syncDescriptionsToDatabase(fieldDescriptions84, "sys_depart_role_user");
//        Map<String, String> fieldDescriptions85 = getFieldDescriptions(SysDict.class);
//        syncDescriptionsToDatabase(fieldDescriptions85, "sys_dict");
//        Map<String, String> fieldDescriptions86 = getFieldDescriptions(BmsPayment.class);
//        syncDescriptionsToDatabase(fieldDescriptions86, "bms_payment");
//        Map<String, String> fieldDescriptions87 = getFieldDescriptions(OtInspRecordSon.class);
//        syncDescriptionsToDatabase(fieldDescriptions87, "ot_insp_record_son");
//        Map<String, String> fieldDescriptions88 = getFieldDescriptions(ConfChkUnit.class);
//        syncDescriptionsToDatabase(fieldDescriptions88, "conf_chk_unit");
//        Map<String, String> fieldDescriptions89 = getFieldDescriptions(BusiTaskFanbao.class);
//        syncDescriptionsToDatabase(fieldDescriptions89, "busi_task_fanbao");
//        Map<String, String> fieldDescriptions90 = getFieldDescriptions(SysDictItem.class);
//        syncDescriptionsToDatabase(fieldDescriptions90, "sys_dict_item");
////        Map<String, String> fieldDescriptions91 = getFieldDescriptions(TxtLog.class);
////        syncDescriptionsToDatabase(fieldDescriptions91, "txt_log");
//        Map<String, String> fieldDescriptions92 = getFieldDescriptions(SysFillRule.class);
//        syncDescriptionsToDatabase(fieldDescriptions92, "sys_fill_rule");
//        Map<String, String> fieldDescriptions93 = getFieldDescriptions(BusiAttch.class);
//        syncDescriptionsToDatabase(fieldDescriptions93, "busi_attch");
////        Map<String, String> fieldDescriptions94 = getFieldDescriptions(MomDataCollectMes.class);
////        syncDescriptionsToDatabase(fieldDescriptions94, "mom_data_collect_mes");
//        Map<String, String> fieldDescriptions95 = getFieldDescriptions(OtInspRule.class);
//        syncDescriptionsToDatabase(fieldDescriptions95, "ot_insp_rule");
//        Map<String, String> fieldDescriptions96 = getFieldDescriptions(SysGatewayRoute.class);
//        syncDescriptionsToDatabase(fieldDescriptions96, "sys_gateway_route");
//        Map<String, String> fieldDescriptions97 = getFieldDescriptions(OtInspRuleSon.class);
//        syncDescriptionsToDatabase(fieldDescriptions97, "ot_insp_rule_son");
//        Map<String, String> fieldDescriptions98 = getFieldDescriptions(SysPermission.class);
//        syncDescriptionsToDatabase(fieldDescriptions98, "sys_permission");
//        Map<String, String> fieldDescriptions99 = getFieldDescriptions(BusiBinBind.class);
//        syncDescriptionsToDatabase(fieldDescriptions99, "busi_bin_bind");
//        Map<String, String> fieldDescriptions100 = getFieldDescriptions(OtLyNgreason.class);
//        syncDescriptionsToDatabase(fieldDescriptions100, "ot_ly_ngreason");
//        Map<String, String> fieldDescriptions101 = getFieldDescriptions(BusiTaskFanbaoHis.class);
//        syncDescriptionsToDatabase(fieldDescriptions101, "busi_task_fanbao_his");
//        Map<String, String> fieldDescriptions102 = getFieldDescriptions(SysPermissionDataRule.class);
//        syncDescriptionsToDatabase(fieldDescriptions102, "sys_permission_data_rule");
//        Map<String, String> fieldDescriptions103 = getFieldDescriptions(SysPosition.class);
//        syncDescriptionsToDatabase(fieldDescriptions103, "sys_position");
//        Map<String, String> fieldDescriptions104 = getFieldDescriptions(BusiCarSeq.class);
//        syncDescriptionsToDatabase(fieldDescriptions104, "busi_car_seq");
//        Map<String, String> fieldDescriptions105 = getFieldDescriptions(OtLyOper.class);
//        syncDescriptionsToDatabase(fieldDescriptions105, "ot_ly_oper");
////        Map<String, String> fieldDescriptions106 = getFieldDescriptions(SysQuartzJob.class);
////        syncDescriptionsToDatabase(fieldDescriptions106, "sys_quartz_job");
//        Map<String, String> fieldDescriptions107 = getFieldDescriptions(SysRole.class);
//        syncDescriptionsToDatabase(fieldDescriptions107, "sys_role");
//        Map<String, String> fieldDescriptions108 = getFieldDescriptions(OtLyReldep.class);
//        syncDescriptionsToDatabase(fieldDescriptions108, "ot_ly_reldep");
//        Map<String, String> fieldDescriptions109 = getFieldDescriptions(BusiTaskGuiwei.class);
//        syncDescriptionsToDatabase(fieldDescriptions109, "busi_task_guiwei");
//        Map<String, String> fieldDescriptions110 = getFieldDescriptions(SysRolePermission.class);
//        syncDescriptionsToDatabase(fieldDescriptions110, "sys_role_permission");
//        Map<String, String> fieldDescriptions111 = getFieldDescriptions(LwDocumentBomItem.class);
//        syncDescriptionsToDatabase(fieldDescriptions111, "lw_document_bom_item");
////        Map<String, String> fieldDescriptions112 = getFieldDescriptions(SysSms.class);
////        syncDescriptionsToDatabase(fieldDescriptions112, "sys_sms");
//        Map<String, String> fieldDescriptions113 = getFieldDescriptions(BusiCheckInfo.class);
//        syncDescriptionsToDatabase(fieldDescriptions113, "busi_check_info");
//        Map<String, String> fieldDescriptions114 = getFieldDescriptions(OtLyScrap.class);
//        syncDescriptionsToDatabase(fieldDescriptions114, "ot_ly_scrap");
////        Map<String, String> fieldDescriptions115 = getFieldDescriptions(SysSmsTemplate.class);
////        syncDescriptionsToDatabase(fieldDescriptions115, "sys_sms_template");
//        Map<String, String> fieldDescriptions116 = getFieldDescriptions(ConfDoor.class);
//        syncDescriptionsToDatabase(fieldDescriptions116, "conf_door");
//        Map<String, String> fieldDescriptions117 = getFieldDescriptions(SysTenant.class);
//        syncDescriptionsToDatabase(fieldDescriptions117, "sys_tenant");
//        Map<String, String> fieldDescriptions118 = getFieldDescriptions(BusiCheckLog.class);
//        syncDescriptionsToDatabase(fieldDescriptions118, "busi_check_log");
//        Map<String, String> fieldDescriptions119 = getFieldDescriptions(OtLyTask.class);
//        syncDescriptionsToDatabase(fieldDescriptions119, "ot_ly_task");
//        Map<String, String> fieldDescriptions120 = getFieldDescriptions(BusiTaskGuiweiHis.class);
//        syncDescriptionsToDatabase(fieldDescriptions120, "busi_task_guiwei_his");
//        Map<String, String> fieldDescriptions121 = getFieldDescriptions(SysThirdAccount.class);
//        syncDescriptionsToDatabase(fieldDescriptions121, "sys_third_account");
//        Map<String, String> fieldDescriptions122 = getFieldDescriptions(LwDocument.class);
//        syncDescriptionsToDatabase(fieldDescriptions122, "lw_document");
//        Map<String, String> fieldDescriptions123 = getFieldDescriptions(ConfFactory.class);
//        syncDescriptionsToDatabase(fieldDescriptions123, "conf_factory");
//        Map<String, String> fieldDescriptions124 = getFieldDescriptions(SysUser.class);
//        syncDescriptionsToDatabase(fieldDescriptions124, "sys_user");
//        Map<String, String> fieldDescriptions125 = getFieldDescriptions(BusiDayPlan.class);
//        syncDescriptionsToDatabase(fieldDescriptions125, "busi_day_plan");
//        Map<String, String> fieldDescriptions126 = getFieldDescriptions(OtMacArea.class);
//        syncDescriptionsToDatabase(fieldDescriptions126, "ot_mac_area");
//        Map<String, String> fieldDescriptions127 = getFieldDescriptions(SysUserAgent.class);
//        syncDescriptionsToDatabase(fieldDescriptions127, "sys_user_agent");
//        Map<String, String> fieldDescriptions128 = getFieldDescriptions(ConfMatStorTypeMarked.class);
//        syncDescriptionsToDatabase(fieldDescriptions128, "conf_mat_stor_type_marked");
//        Map<String, String> fieldDescriptions129 = getFieldDescriptions(SysUserDepart.class);
//        syncDescriptionsToDatabase(fieldDescriptions129, "sys_user_depart");
//        Map<String, String> fieldDescriptions130 = getFieldDescriptions(OtMacNgreason.class);
//        syncDescriptionsToDatabase(fieldDescriptions130, "ot_mac_ngreason");
//        Map<String, String> fieldDescriptions131 = getFieldDescriptions(SysDataLog.class);
//        syncDescriptionsToDatabase(fieldDescriptions131, "sys_data_log");
////        Map<String, String> fieldDescriptions132 = getFieldDescriptions(BusiTaskHisTotal.class);
////        syncDescriptionsToDatabase(fieldDescriptions132, "busi_task_his_total");
//        Map<String, String> fieldDescriptions133 = getFieldDescriptions(SysUserRole.class);
//        syncDescriptionsToDatabase(fieldDescriptions133, "sys_user_role");
//        Map<String, String> fieldDescriptions134 = getFieldDescriptions(LwDocumentItem.class);
//        syncDescriptionsToDatabase(fieldDescriptions134, "lw_document_item");
//        Map<String, String> fieldDescriptions135 = getFieldDescriptions(ConfMatStorUnitMarked.class);
//        syncDescriptionsToDatabase(fieldDescriptions135, "conf_mat_stor_unit_marked");
//        Map<String, String> fieldDescriptions136 = getFieldDescriptions(SysLog.class);
//        syncDescriptionsToDatabase(fieldDescriptions136, "sys_log");
////        Map<String, String> fieldDescriptions137 = getFieldDescriptions(Sysdiagrams.class);
////        syncDescriptionsToDatabase(fieldDescriptions137, "sysdiagrams");
////        Map<String, String> fieldDescriptions138 = getFieldDescriptions(BusiDoorScanLog.class);
////        syncDescriptionsToDatabase(fieldDescriptions138, "busi_door_scan_log");
//        Map<String, String> fieldDescriptions139 = getFieldDescriptions(OtMacOperItem.class);
//        syncDescriptionsToDatabase(fieldDescriptions139, "ot_mac_oper_item");
//        Map<String, String> fieldDescriptions140 = getFieldDescriptions(SysAnnouncementSend.class);
//        syncDescriptionsToDatabase(fieldDescriptions140, "sys_announcement_send");
////        Map<String, String> fieldDescriptions141 = getFieldDescriptions(TestDemo.class);
////        syncDescriptionsToDatabase(fieldDescriptions141, "test_demo");
//        Map<String, String> fieldDescriptions142 = getFieldDescriptions(ConfPickUp.class);
//        syncDescriptionsToDatabase(fieldDescriptions142, "conf_pick_up");
//        Map<String, String> fieldDescriptions143 = getFieldDescriptions(SysAnnouncement.class);
//        syncDescriptionsToDatabase(fieldDescriptions143, "sys_announcement");
//        Map<String, String> fieldDescriptions144 = getFieldDescriptions(BusiTaskIm.class);
//        syncDescriptionsToDatabase(fieldDescriptions144, "busi_task_im");
////        Map<String, String> fieldDescriptions145 = getFieldDescriptions(TestEnhanceSelect.class);
////        syncDescriptionsToDatabase(fieldDescriptions145, "test_enhance_select");
//        Map<String, String> fieldDescriptions146 = getFieldDescriptions(BusiGdScanLog.class);
//        syncDescriptionsToDatabase(fieldDescriptions146, "busi_gd_scan_log");
//        Map<String, String> fieldDescriptions147 = getFieldDescriptions(OtMacTask.class);
//        syncDescriptionsToDatabase(fieldDescriptions147, "ot_mac_task");
////        Map<String, String> fieldDescriptions148 = getFieldDescriptions(TestNote.class);
////        syncDescriptionsToDatabase(fieldDescriptions148, "test_note");
//        Map<String, String> fieldDescriptions149 = getFieldDescriptions(ConfStorArea.class);
//        syncDescriptionsToDatabase(fieldDescriptions149, "conf_stor_area");
////        Map<String, String> fieldDescriptions150 = getFieldDescriptions(TestOnlineLink.class);
////        syncDescriptionsToDatabase(fieldDescriptions150, "test_online_link");
//        Map<String, String> fieldDescriptions151 = getFieldDescriptions(OtMacTaskOper.class);
//        syncDescriptionsToDatabase(fieldDescriptions151, "ot_mac_task_oper");
////        Map<String, String> fieldDescriptions152 = getFieldDescriptions(TestOrderMain.class);
////        syncDescriptionsToDatabase(fieldDescriptions152, "test_order_main");
//        Map<String, String> fieldDescriptions153 = getFieldDescriptions(ConfStorType.class);
//        syncDescriptionsToDatabase(fieldDescriptions153, "conf_stor_type");
////        Map<String, String> fieldDescriptions154 = getFieldDescriptions(TestOrderProduct.class);
////        syncDescriptionsToDatabase(fieldDescriptions154, "test_order_product");
//        Map<String, String> fieldDescriptions155 = getFieldDescriptions(BusiIm.class);
//        syncDescriptionsToDatabase(fieldDescriptions155, "busi_im");
//        Map<String, String> fieldDescriptions156 = getFieldDescriptions(OtRecheckItem.class);
//        syncDescriptionsToDatabase(fieldDescriptions156, "ot_recheck_item");
//        Map<String, String> fieldDescriptions157 = getFieldDescriptions(BusiTaskImHis.class);
//        syncDescriptionsToDatabase(fieldDescriptions157, "busi_task_im_his");
////        Map<String, String> fieldDescriptions158 = getFieldDescriptions(TestPerson.class);
////        syncDescriptionsToDatabase(fieldDescriptions158, "test_person");
//        Map<String, String> fieldDescriptions159 = getFieldDescriptions(LwCusWlData.class);
//        syncDescriptionsToDatabase(fieldDescriptions159, "lw_cus_wl_data");
////        Map<String, String> fieldDescriptions160 = getFieldDescriptions(TestShoptypeTree.class);
////        syncDescriptionsToDatabase(fieldDescriptions160, "test_shoptype_tree");
//        Map<String, String> fieldDescriptions161 = getFieldDescriptions(OtRecheckTask.class);
//        syncDescriptionsToDatabase(fieldDescriptions161, "ot_recheck_task");
////        Map<String, String> fieldDescriptions162 = getFieldDescriptions(TmpReportData1.class);
////        syncDescriptionsToDatabase(fieldDescriptions162, "tmp_report_data_1");
////        Map<String, String> fieldDescriptions163 = getFieldDescriptions(TmpReportDataIncome.class);
////        syncDescriptionsToDatabase(fieldDescriptions163, "tmp_report_data_income");
//        Map<String, String> fieldDescriptions164 = getFieldDescriptions(PrintLog.class);
//        syncDescriptionsToDatabase(fieldDescriptions164, "print_log");
////        Map<String, String> fieldDescriptions165 = getFieldDescriptions(WlBrowsingRecord.class);
////        syncDescriptionsToDatabase(fieldDescriptions165, "wl_browsing_record");
//        Map<String, String> fieldDescriptions166 = getFieldDescriptions(OnlAuthData.class);
//        syncDescriptionsToDatabase(fieldDescriptions166, "onl_auth_data");
//        Map<String, String> fieldDescriptions167 = getFieldDescriptions(BusiTaskJiagong.class);
//        syncDescriptionsToDatabase(fieldDescriptions167, "busi_task_jiagong");
////        Map<String, String> fieldDescriptions168 = getFieldDescriptions(WlCus.class);
////        syncDescriptionsToDatabase(fieldDescriptions168, "wl_cus");
//        Map<String, String> fieldDescriptions169 = getFieldDescriptions(OnlAuthPage.class);
//        syncDescriptionsToDatabase(fieldDescriptions169, "onl_auth_page");
////        Map<String, String> fieldDescriptions170 = getFieldDescriptions(WlProduction.class);
////        syncDescriptionsToDatabase(fieldDescriptions170, "wl_production");
//        Map<String, String> fieldDescriptions171 = getFieldDescriptions(PrintServer.class);
//        syncDescriptionsToDatabase(fieldDescriptions171, "print_server");
//        Map<String, String> fieldDescriptions172 = getFieldDescriptions(OnlAuthRelation.class);
//        syncDescriptionsToDatabase(fieldDescriptions172, "onl_auth_relation");
////        Map<String, String> fieldDescriptions173 = getFieldDescriptions(WlQuotatefeeDetail.class);
////        syncDescriptionsToDatabase(fieldDescriptions173, "wl_quotatefee_detail");
//        Map<String, String> fieldDescriptions174 = getFieldDescriptions(BusiImBox.class);
//        syncDescriptionsToDatabase(fieldDescriptions174, "busi_im_box");
//        Map<String, String> fieldDescriptions175 = getFieldDescriptions(OnlCgformButton.class);
//        syncDescriptionsToDatabase(fieldDescriptions175, "onl_cgform_button");
////        Map<String, String> fieldDescriptions176 = getFieldDescriptions(WlQuotation.class);
////        syncDescriptionsToDatabase(fieldDescriptions176, "wl_quotation");
//        Map<String, String> fieldDescriptions177 = getFieldDescriptions(OnlCgformEnhanceJava.class);
//        syncDescriptionsToDatabase(fieldDescriptions177, "onl_cgform_enhance_java");
//        Map<String, String> fieldDescriptions178 = getFieldDescriptions(BusiTaskJiagongHis.class);
//        syncDescriptionsToDatabase(fieldDescriptions178, "busi_task_jiagong_his");
////        Map<String, String> fieldDescriptions179 = getFieldDescriptions(WlQuotationDetail.class);
////        syncDescriptionsToDatabase(fieldDescriptions179, "wl_quotation_detail");
//        Map<String, String> fieldDescriptions180 = getFieldDescriptions(BusiImInfo.class);
//        syncDescriptionsToDatabase(fieldDescriptions180, "busi_im_info");
//        Map<String, String> fieldDescriptions181 = getFieldDescriptions(PrintTemp.class);
//        syncDescriptionsToDatabase(fieldDescriptions181, "print_temp");
//        Map<String, String> fieldDescriptions182 = getFieldDescriptions(OnlCgformEnhanceJs.class);
//        syncDescriptionsToDatabase(fieldDescriptions182, "onl_cgform_enhance_js");
////        Map<String, String> fieldDescriptions183 = getFieldDescriptions(WlQuotationDifference.class);
////        syncDescriptionsToDatabase(fieldDescriptions183, "wl_quotation_difference");
//        Map<String, String> fieldDescriptions184 = getFieldDescriptions(OnlCgformEnhanceSql.class);
//        syncDescriptionsToDatabase(fieldDescriptions184, "onl_cgform_enhance_sql");
//        Map<String, String> fieldDescriptions185 = getFieldDescriptions(PrintTempDetail.class);
//        syncDescriptionsToDatabase(fieldDescriptions185, "print_temp_detail");
//        Map<String, String> fieldDescriptions186 = getFieldDescriptions(OnlCgformField.class);
//        syncDescriptionsToDatabase(fieldDescriptions186, "onl_cgform_field");
////        Map<String, String> fieldDescriptions187 = getFieldDescriptions(PzDataTrans.class);
////        syncDescriptionsToDatabase(fieldDescriptions187, "pz_data_trans");
//        Map<String, String> fieldDescriptions188 = getFieldDescriptions(OnlCgformHead.class);
//        syncDescriptionsToDatabase(fieldDescriptions188, "onl_cgform_head");
//        Map<String, String> fieldDescriptions189 = getFieldDescriptions(BusiTaskJihe.class);
//        syncDescriptionsToDatabase(fieldDescriptions189, "busi_task_jihe");
//        Map<String, String> fieldDescriptions190 = getFieldDescriptions(PzFlow.class);
//        syncDescriptionsToDatabase(fieldDescriptions190, "pz_flow");
//        Map<String, String> fieldDescriptions191 = getFieldDescriptions(OnlCgformIndex.class);
//        syncDescriptionsToDatabase(fieldDescriptions191, "onl_cgform_index");
//        Map<String, String> fieldDescriptions192 = getFieldDescriptions(OnlCgreportHead.class);
//        syncDescriptionsToDatabase(fieldDescriptions192, "onl_cgreport_head");
//        Map<String, String> fieldDescriptions193 = getFieldDescriptions(ConfStrategyBinType.class);
//        syncDescriptionsToDatabase(fieldDescriptions193, "conf_strategy_bin_type");
//        Map<String, String> fieldDescriptions194 = getFieldDescriptions(PzFlowTask.class);
//        syncDescriptionsToDatabase(fieldDescriptions194, "pz_flow_task");
//        Map<String, String> fieldDescriptions195 = getFieldDescriptions(OnlCgreportItem.class);
//        syncDescriptionsToDatabase(fieldDescriptions195, "onl_cgreport_item");
//        Map<String, String> fieldDescriptions196 = getFieldDescriptions(OnlCgreportParam.class);
//        syncDescriptionsToDatabase(fieldDescriptions196, "onl_cgreport_param");
//        Map<String, String> fieldDescriptions197 = getFieldDescriptions(ConfStrategyGiOrderBy.class);
//        syncDescriptionsToDatabase(fieldDescriptions197, "conf_strategy_gi_order_by");
//        Map<String, String> fieldDescriptions198 = getFieldDescriptions(BusiTaskJiheHis.class);
//        syncDescriptionsToDatabase(fieldDescriptions198, "busi_task_jihe_his");
//        Map<String, String> fieldDescriptions199 = getFieldDescriptions(ConfCode.class);
//        syncDescriptionsToDatabase(fieldDescriptions199, "conf_code");
////        Map<String, String> fieldDescriptions200 = getFieldDescriptions(PzSyscode.class);
////        syncDescriptionsToDatabase(fieldDescriptions200, "pz_syscode");
//        Map<String, String> fieldDescriptions201 = getFieldDescriptions(ConfStrategyGrOrderBy.class);
//        syncDescriptionsToDatabase(fieldDescriptions201, "conf_strategy_gr_order_by");
//        Map<String, String> fieldDescriptions202 = getFieldDescriptions(BaseDevice.class);
//        syncDescriptionsToDatabase(fieldDescriptions202, "base_device");
////        Map<String, String> fieldDescriptions203 = getFieldDescriptions(PzSyscodeSeq.class);
////        syncDescriptionsToDatabase(fieldDescriptions203, "pz_syscode_seq");
//        Map<String, String> fieldDescriptions204 = getFieldDescriptions(BusiImOmLog.class);
//        syncDescriptionsToDatabase(fieldDescriptions204, "busi_im_om_log");
////        Map<String, String> fieldDescriptions205 = getFieldDescriptions(PzTask.class);
////        syncDescriptionsToDatabase(fieldDescriptions205, "pz_task");
//        Map<String, String> fieldDescriptions206 = getFieldDescriptions(ConfStrategyStorArea.class);
//        syncDescriptionsToDatabase(fieldDescriptions206, "conf_strategy_stor_area");
//        Map<String, String> fieldDescriptions207 = getFieldDescriptions(BusiTaskJipei.class);
//        syncDescriptionsToDatabase(fieldDescriptions207, "busi_task_jipei");
////        Map<String, String> fieldDescriptions208 = getFieldDescriptions(PzUnnormal.class);
////        syncDescriptionsToDatabase(fieldDescriptions208, "pz_unnormal");
//        Map<String, String> fieldDescriptions209 = getFieldDescriptions(BusiLadingOrder.class);
//        syncDescriptionsToDatabase(fieldDescriptions209, "busi_lading_order");
////        Map<String, String> fieldDescriptions210 = getFieldDescriptions(QrtzBlobTriggers.class);
////        syncDescriptionsToDatabase(fieldDescriptions210, "qrtz_blob_triggers");
//        Map<String, String> fieldDescriptions211 = getFieldDescriptions(ConfStrategyStorUnit.class);
//        syncDescriptionsToDatabase(fieldDescriptions211, "conf_strategy_stor_unit");
//        Map<String, String> fieldDescriptions212 = getFieldDescriptions(BusiMesJoinEpc.class);
//        syncDescriptionsToDatabase(fieldDescriptions212, "busi_mes_join_epc");
//        Map<String, String> fieldDescriptions213 = getFieldDescriptions(BaseGoods.class);
//        syncDescriptionsToDatabase(fieldDescriptions213, "base_goods");
////        Map<String, String> fieldDescriptions214 = getFieldDescriptions(QrtzCalendars.class);
////        syncDescriptionsToDatabase(fieldDescriptions214, "qrtz_calendars");
////        Map<String, String> fieldDescriptions215 = getFieldDescriptions(QrtzCronTriggers.class);
////        syncDescriptionsToDatabase(fieldDescriptions215, "qrtz_cron_triggers");
//        Map<String, String> fieldDescriptions216 = getFieldDescriptions(ConfStrategyWh.class);
//        syncDescriptionsToDatabase(fieldDescriptions216, "conf_strategy_wh");
//        Map<String, String> fieldDescriptions217 = getFieldDescriptions(BusiTaskJipeiHis.class);
//        syncDescriptionsToDatabase(fieldDescriptions217, "busi_task_jipei_his");
////        Map<String, String> fieldDescriptions218 = getFieldDescriptions(QrtzFiredTriggers.class);
////        syncDescriptionsToDatabase(fieldDescriptions218, "qrtz_fired_triggers");
////        Map<String, String> fieldDescriptions219 = getFieldDescriptions(ActEvtLog.class);
////        syncDescriptionsToDatabase(fieldDescriptions219, "act_evt_log");
//        Map<String, String> fieldDescriptions220 = getFieldDescriptions(BusiOm.class);
//        syncDescriptionsToDatabase(fieldDescriptions220, "busi_om");
////        Map<String, String> fieldDescriptions221 = getFieldDescriptions(QrtzJobDetails.class);
////        syncDescriptionsToDatabase(fieldDescriptions221, "qrtz_job_details");
//        Map<String, String> fieldDescriptions222 = getFieldDescriptions(ConfWave.class);
//        syncDescriptionsToDatabase(fieldDescriptions222, "conf_wave");
////        Map<String, String> fieldDescriptions223 = getFieldDescriptions(QrtzLocks.class);
////        syncDescriptionsToDatabase(fieldDescriptions223, "qrtz_locks");
////        Map<String, String> fieldDescriptions224 = getFieldDescriptions(ActGeBytearray.class);
////        syncDescriptionsToDatabase(fieldDescriptions224, "act_ge_bytearray");
////        Map<String, String> fieldDescriptions225 = getFieldDescriptions(QrtzPausedTriggerGrps.class);
////        syncDescriptionsToDatabase(fieldDescriptions225, "qrtz_paused_trigger_grps");
//        Map<String, String> fieldDescriptions226 = getFieldDescriptions(ConfWh.class);
//        syncDescriptionsToDatabase(fieldDescriptions226, "conf_wh");
//        Map<String, String> fieldDescriptions227 = getFieldDescriptions(BusiTaskLog.class);
//        syncDescriptionsToDatabase(fieldDescriptions227, "busi_task_log");
////        Map<String, String> fieldDescriptions228 = getFieldDescriptions(ActGeProperty.class);
////        syncDescriptionsToDatabase(fieldDescriptions228, "act_ge_property");
////        Map<String, String> fieldDescriptions229 = getFieldDescriptions(QrtzSchedulerState.class);
////        syncDescriptionsToDatabase(fieldDescriptions229, "qrtz_scheduler_state");
////        Map<String, String> fieldDescriptions230 = getFieldDescriptions(ActHiActinst.class);
////        syncDescriptionsToDatabase(fieldDescriptions230, "act_hi_actinst");
////        Map<String, String> fieldDescriptions231 = getFieldDescriptions(QrtzSimpleTriggers.class);
////        syncDescriptionsToDatabase(fieldDescriptions231, "qrtz_simple_triggers");
//        Map<String, String> fieldDescriptions232 = getFieldDescriptions(ConfWhAddr.class);
//        syncDescriptionsToDatabase(fieldDescriptions232, "conf_wh_addr");
////        Map<String, String> fieldDescriptions233 = getFieldDescriptions(QrtzSimpropTriggers.class);
////        syncDescriptionsToDatabase(fieldDescriptions233, "qrtz_simprop_triggers");
//        Map<String, String> fieldDescriptions234 = getFieldDescriptions(BusiTaskPandian.class);
//        syncDescriptionsToDatabase(fieldDescriptions234, "busi_task_pandian");
////        Map<String, String> fieldDescriptions235 = getFieldDescriptions(ActHiAttachment.class);
////        syncDescriptionsToDatabase(fieldDescriptions235, "act_hi_attachment");
//        Map<String, String> fieldDescriptions236 = getFieldDescriptions(BusiOmInfo.class);
//        syncDescriptionsToDatabase(fieldDescriptions236, "busi_om_info");
////        Map<String, String> fieldDescriptions237 = getFieldDescriptions(QrtzTriggers.class);
////        syncDescriptionsToDatabase(fieldDescriptions237, "qrtz_triggers");
//        Map<String, String> fieldDescriptions238 = getFieldDescriptions(ConfWhControl.class);
//        syncDescriptionsToDatabase(fieldDescriptions238, "conf_wh_control");
////        Map<String, String> fieldDescriptions239 = getFieldDescriptions(ActHiComment.class);
////        syncDescriptionsToDatabase(fieldDescriptions239, "act_hi_comment");
////        Map<String, String> fieldDescriptions240 = getFieldDescriptions(RepDemoDxtj.class);
////        syncDescriptionsToDatabase(fieldDescriptions240, "rep_demo_dxtj");
////        Map<String, String> fieldDescriptions241 = getFieldDescriptions(ActHiDetail.class);
////        syncDescriptionsToDatabase(fieldDescriptions241, "act_hi_detail");
////        Map<String, String> fieldDescriptions242 = getFieldDescriptions(RepDemoEmployee.class);
////        syncDescriptionsToDatabase(fieldDescriptions242, "rep_demo_employee");
//        Map<String, String> fieldDescriptions243 = getFieldDescriptions(ConfWhPick.class);
//        syncDescriptionsToDatabase(fieldDescriptions243, "conf_wh_pick");
////        Map<String, String> fieldDescriptions244 = getFieldDescriptions(ActHiIdentitylink.class);
////        syncDescriptionsToDatabase(fieldDescriptions244, "act_hi_identitylink");
////        Map<String, String> fieldDescriptions245 = getFieldDescriptions(RepDemoGongsi.class);
////        syncDescriptionsToDatabase(fieldDescriptions245, "rep_demo_gongsi");
////        Map<String, String> fieldDescriptions246 = getFieldDescriptions(ActHiProcinst.class);
////        syncDescriptionsToDatabase(fieldDescriptions246, "act_hi_procinst");
////        Map<String, String> fieldDescriptions247 = getFieldDescriptions(RepDemoJianpiao.class);
////        syncDescriptionsToDatabase(fieldDescriptions247, "rep_demo_jianpiao");
//        Map<String, String> fieldDescriptions248 = getFieldDescriptions(ContMain.class);
//        syncDescriptionsToDatabase(fieldDescriptions248, "cont_main");
//        Map<String, String> fieldDescriptions249 = getFieldDescriptions(BaseGoodsChangeLog.class);
//        syncDescriptionsToDatabase(fieldDescriptions249, "base_goods_change_log");
//        Map<String, String> fieldDescriptions250 = getFieldDescriptions(SpsAgvAddr.class);
//        syncDescriptionsToDatabase(fieldDescriptions250, "sps_agv_addr");
////        Map<String, String> fieldDescriptions251 = getFieldDescriptions(ActHiTaskinst.class);
////        syncDescriptionsToDatabase(fieldDescriptions251, "act_hi_taskinst");
//        Map<String, String> fieldDescriptions252 = getFieldDescriptions(BusiPandianCmpre.class);
//        syncDescriptionsToDatabase(fieldDescriptions252, "busi_pandian_cmpre");
//        Map<String, String> fieldDescriptions253 = getFieldDescriptions(ContRelType.class);
//        syncDescriptionsToDatabase(fieldDescriptions253, "cont_rel_type");
//        Map<String, String> fieldDescriptions254 = getFieldDescriptions(BaseGoodsChangeUnit.class);
//        syncDescriptionsToDatabase(fieldDescriptions254, "base_goods_change_unit");
////        Map<String, String> fieldDescriptions255 = getFieldDescriptions(BusiImBoxCopy1.class);
////        syncDescriptionsToDatabase(fieldDescriptions255, "busi_im_box_copy1");
//        Map<String, String> fieldDescriptions256 = getFieldDescriptions(SpsBindingAgv.class);
//        syncDescriptionsToDatabase(fieldDescriptions256, "sps_binding_agv");
//        Map<String, String> fieldDescriptions257 = getFieldDescriptions(BusiTaskPandianHis.class);
//        syncDescriptionsToDatabase(fieldDescriptions257, "busi_task_pandian_his");
////        Map<String, String> fieldDescriptions258 = getFieldDescriptions(ActHiVarinst.class);
////        syncDescriptionsToDatabase(fieldDescriptions258, "act_hi_varinst");
//        Map<String, String> fieldDescriptions259 = getFieldDescriptions(ContType.class);
//        syncDescriptionsToDatabase(fieldDescriptions259, "cont_type");
////        Map<String, String> fieldDescriptions260 = getFieldDescriptions(ActIdGroup.class);
////        syncDescriptionsToDatabase(fieldDescriptions260, "act_id_group");
//        Map<String, String> fieldDescriptions261 = getFieldDescriptions(BaseGoodsStor.class);
//        syncDescriptionsToDatabase(fieldDescriptions261, "base_goods_stor");
//        Map<String, String> fieldDescriptions262 = getFieldDescriptions(SpsDevice.class);
//        syncDescriptionsToDatabase(fieldDescriptions262, "sps_device");
////        Map<String, String> fieldDescriptions263 = getFieldDescriptions(ActIdInfo.class);
////        syncDescriptionsToDatabase(fieldDescriptions263, "act_id_info");
//        Map<String, String> fieldDescriptions264 = getFieldDescriptions(OmsOrderdownloadConfigDetail.class);
//        syncDescriptionsToDatabase(fieldDescriptions264, "oms_orderdownload_config_de");
//        Map<String, String> fieldDescriptions265 = getFieldDescriptions(ContYjRule.class);
//        syncDescriptionsToDatabase(fieldDescriptions265, "cont_yj_rule");
////        Map<String, String> fieldDescriptions266 = getFieldDescriptions(ActIdMembership.class);
////        syncDescriptionsToDatabase(fieldDescriptions266, "act_id_membership");
//        Map<String, String> fieldDescriptions267 = getFieldDescriptions(BaseGoodsSupply.class);
//        syncDescriptionsToDatabase(fieldDescriptions267, "base_goods_supply");
//        Map<String, String> fieldDescriptions268 = getFieldDescriptions(OmsOrderdownloadConfig.class);
//        syncDescriptionsToDatabase(fieldDescriptions268, "oms_orderdownload_config");
//        Map<String, String> fieldDescriptions269 = getFieldDescriptions(SpsMessage.class);
//        syncDescriptionsToDatabase(fieldDescriptions269, "sps_message");
////        Map<String, String> fieldDescriptions270 = getFieldDescriptions(ActIdUser.class);
////        syncDescriptionsToDatabase(fieldDescriptions270, "act_id_user");
//        Map<String, String> fieldDescriptions271 = getFieldDescriptions(BusiPlan.class);
//        syncDescriptionsToDatabase(fieldDescriptions271, "busi_plan");
////        Map<String, String> fieldDescriptions272 = getFieldDescriptions(Demo.class);
////        syncDescriptionsToDatabase(fieldDescriptions272, "demo");
//        Map<String, String> fieldDescriptions273 = getFieldDescriptions(BusiTaskShangxian.class);
//        syncDescriptionsToDatabase(fieldDescriptions273, "busi_task_shangxian");
////        Map<String, String> fieldDescriptions274 = getFieldDescriptions(ActProcdefInfo.class);
////        syncDescriptionsToDatabase(fieldDescriptions274, "act_procdef_info");
////        Map<String, String> fieldDescriptions275 = getFieldDescriptions(DemoFieldDefValMain.class);
////        syncDescriptionsToDatabase(fieldDescriptions275, "demo_field_def_val_main");
////        Map<String, String> fieldDescriptions276 = getFieldDescriptions(ActReDeployment.class);
////        syncDescriptionsToDatabase(fieldDescriptions276, "act_re_deployment");
////        Map<String, String> fieldDescriptions277 = getFieldDescriptions(DemoFieldDefValSub.class);
////        syncDescriptionsToDatabase(fieldDescriptions277, "demo_field_def_val_sub");
//        Map<String, String> fieldDescriptions278 = getFieldDescriptions(BaseGoodsTransportStor.class);
//        syncDescriptionsToDatabase(fieldDescriptions278, "base_goods_transport_stor");
//        Map<String, String> fieldDescriptions279 = getFieldDescriptions(DiItDs.class);
//        syncDescriptionsToDatabase(fieldDescriptions279, "di_it_ds");
////        Map<String, String> fieldDescriptions280 = getFieldDescriptions(ActReModel.class);
////        syncDescriptionsToDatabase(fieldDescriptions280, "act_re_model");
//        Map<String, String> fieldDescriptions281 = getFieldDescriptions(BusiTaskShangxianHis.class);
//        syncDescriptionsToDatabase(fieldDescriptions281, "busi_task_shangxian_his");
////        Map<String, String> fieldDescriptions282 = getFieldDescriptions(DiItLog.class);
////        syncDescriptionsToDatabase(fieldDescriptions282, "di_it_log");
////        Map<String, String> fieldDescriptions283 = getFieldDescriptions(ActReProcdef.class);
////        syncDescriptionsToDatabase(fieldDescriptions283, "act_re_procdef");
//        Map<String, String> fieldDescriptions284 = getFieldDescriptions(DiItMethod.class);
//        syncDescriptionsToDatabase(fieldDescriptions284, "di_it_method");
////        Map<String, String> fieldDescriptions285 = getFieldDescriptions(ActRuEventSubscr.class);
////        syncDescriptionsToDatabase(fieldDescriptions285, "act_ru_event_subscr");
//        Map<String, String> fieldDescriptions286 = getFieldDescriptions(BusiTaskShengju.class);
//        syncDescriptionsToDatabase(fieldDescriptions286, "busi_task_shengju");
//        Map<String, String> fieldDescriptions287 = getFieldDescriptions(BusiPlanInfo.class);
//        syncDescriptionsToDatabase(fieldDescriptions287, "busi_plan_info");
//        Map<String, String> fieldDescriptions288 = getFieldDescriptions(DiItRule.class);
//        syncDescriptionsToDatabase(fieldDescriptions288, "di_it_rule");
////        Map<String, String> fieldDescriptions289 = getFieldDescriptions(ActRuExecution.class);
////        syncDescriptionsToDatabase(fieldDescriptions289, "act_ru_execution");
////        Map<String, String> fieldDescriptions290 = getFieldDescriptions(JeecgMonthlyGrowthAnalysis.class);
////        syncDescriptionsToDatabase(fieldDescriptions290, "jeecg_monthly_growth_analys");
////        Map<String, String> fieldDescriptions291 = getFieldDescriptions(ActRuIdentitylink.class);
////        syncDescriptionsToDatabase(fieldDescriptions291, "act_ru_identitylink");
//        Map<String, String> fieldDescriptions292 = getFieldDescriptions(BaseMultilingual.class);
//        syncDescriptionsToDatabase(fieldDescriptions292, "base_multilingual");
////        Map<String, String> fieldDescriptions293 = getFieldDescriptions(JeecgOrderCustomer.class);
////        syncDescriptionsToDatabase(fieldDescriptions293, "jeecg_order_customer");
//        Map<String, String> fieldDescriptions294 = getFieldDescriptions(BusiTaskShengjuHis.class);
//        syncDescriptionsToDatabase(fieldDescriptions294, "busi_task_shengju_his");
////        Map<String, String> fieldDescriptions295 = getFieldDescriptions(ActRuJob.class);
////        syncDescriptionsToDatabase(fieldDescriptions295, "act_ru_job");
//        Map<String, String> fieldDescriptions296 = getFieldDescriptions(BusiPoH.class);
//        syncDescriptionsToDatabase(fieldDescriptions296, "busi_po_h");
//        Map<String, String> fieldDescriptions297 = getFieldDescriptions(BasePdaTaskConf.class);
//        syncDescriptionsToDatabase(fieldDescriptions297, "base_pda_task_conf");
////        Map<String, String> fieldDescriptions298 = getFieldDescriptions(JeecgOrderMain.class);
////        syncDescriptionsToDatabase(fieldDescriptions298, "jeecg_order_main");
////        Map<String, String> fieldDescriptions299 = getFieldDescriptions(JeecgOrderTicket.class);
////        syncDescriptionsToDatabase(fieldDescriptions299, "jeecg_order_ticket");
////        Map<String, String> fieldDescriptions300 = getFieldDescriptions(ActRuTask.class);
////        syncDescriptionsToDatabase(fieldDescriptions300, "act_ru_task");
//        Map<String, String> fieldDescriptions301 = getFieldDescriptions(BusiPoI.class);
//        syncDescriptionsToDatabase(fieldDescriptions301, "busi_po_i");
//        Map<String, String> fieldDescriptions302 = getFieldDescriptions(BasePdaTaskConfSon.class);
//        syncDescriptionsToDatabase(fieldDescriptions302, "base_pda_task_conf_son");
////        Map<String, String> fieldDescriptions303 = getFieldDescriptions(JeecgProjectNatureIncome.class);
////        syncDescriptionsToDatabase(fieldDescriptions303, "jeecg_project_nature_income");
////        Map<String, String> fieldDescriptions304 = getFieldDescriptions(JimuDict.class);
////        syncDescriptionsToDatabase(fieldDescriptions304, "jimu_dict");
//        Map<String, String> fieldDescriptions305 = getFieldDescriptions(BusiTaskYiku.class);
//        syncDescriptionsToDatabase(fieldDescriptions305, "busi_task_yiku");
////        Map<String, String> fieldDescriptions306 = getFieldDescriptions(ActRuVariable.class);
////        syncDescriptionsToDatabase(fieldDescriptions306, "act_ru_variable");
//        Map<String, String> fieldDescriptions307 = getFieldDescriptions(BusiQitaoItem1.class);
//        syncDescriptionsToDatabase(fieldDescriptions307, "busi_qitao_item1");
//        Map<String, String> fieldDescriptions308 = getFieldDescriptions(BaseScheduleInfo.class);
//        syncDescriptionsToDatabase(fieldDescriptions308, "base_schedule_info");
////        Map<String, String> fieldDescriptions309 = getFieldDescriptions(JimuDictItem.class);
////        syncDescriptionsToDatabase(fieldDescriptions309, "jimu_dict_item");
////        Map<String, String> fieldDescriptions310 = getFieldDescriptions(ActZBusiness.class);
////        syncDescriptionsToDatabase(fieldDescriptions310, "act_z_business");
//        Map<String, String> fieldDescriptions311 = getFieldDescriptions(BaseSupBin.class);
//        syncDescriptionsToDatabase(fieldDescriptions311, "base_sup_bin");
//        Map<String, String> fieldDescriptions312 = getFieldDescriptions(JimuReport.class);
//        syncDescriptionsToDatabase(fieldDescriptions312, "jimu_report");
//        Map<String, String> fieldDescriptions313 = getFieldDescriptions(BusiQitaoItem2.class);
//        syncDescriptionsToDatabase(fieldDescriptions313, "busi_qitao_item2");
////        Map<String, String> fieldDescriptions314 = getFieldDescriptions(JimuReportDataSource.class);
////        syncDescriptionsToDatabase(fieldDescriptions314, "jimu_report_data_source");
//        Map<String, String> fieldDescriptions315 = getFieldDescriptions(BaseSupBinItem.class);
//        syncDescriptionsToDatabase(fieldDescriptions315, "base_sup_bin_item");
////        Map<String, String> fieldDescriptions316 = getFieldDescriptions(JimuReportDb.class);
////        syncDescriptionsToDatabase(fieldDescriptions316, "jimu_report_db");
//        Map<String, String> fieldDescriptions317 = getFieldDescriptions(BusiQitaoMain.class);
//        syncDescriptionsToDatabase(fieldDescriptions317, "busi_qitao_main");
////        Map<String, String> fieldDescriptions318 = getFieldDescriptions(JimuReportDbField.class);
////        syncDescriptionsToDatabase(fieldDescriptions318, "jimu_report_db_field");
////        Map<String, String> fieldDescriptions319 = getFieldDescriptions(ActZNode.class);
////        syncDescriptionsToDatabase(fieldDescriptions319, "act_z_node");
//        Map<String, String> fieldDescriptions320 = getFieldDescriptions(BaseSupply.class);
//        syncDescriptionsToDatabase(fieldDescriptions320, "base_supply");
//        Map<String, String> fieldDescriptions321 = getFieldDescriptions(BaseAuthMana.class);
//        syncDescriptionsToDatabase(fieldDescriptions321, "base_auth_mana");
////        Map<String, String> fieldDescriptions322 = getFieldDescriptions(JimuReportDbParam.class);
////        syncDescriptionsToDatabase(fieldDescriptions322, "jimu_report_db_param");
//        Map<String, String> fieldDescriptions323 = getFieldDescriptions(BusiTaskYikuHis.class);
//        syncDescriptionsToDatabase(fieldDescriptions323, "busi_task_yiku_his");
//        Map<String, String> fieldDescriptions324 = getFieldDescriptions(BusiQtResourcePlan.class);
//        syncDescriptionsToDatabase(fieldDescriptions324, "busi_qt_resource_plan");
//        Map<String, String> fieldDescriptions325 = getFieldDescriptions(JimuReportLink.class);
//        syncDescriptionsToDatabase(fieldDescriptions325, "jimu_report_link");
//        Map<String, String> fieldDescriptions326 = getFieldDescriptions(BaseUser.class);
//        syncDescriptionsToDatabase(fieldDescriptions326, "base_user");
////        Map<String, String> fieldDescriptions327 = getFieldDescriptions(ActZProcess.class);
////        syncDescriptionsToDatabase(fieldDescriptions327, "act_z_process");
//        Map<String, String> fieldDescriptions328 = getFieldDescriptions(BusiResourcePlan.class);
//        syncDescriptionsToDatabase(fieldDescriptions328, "busi_resource_plan");
//        Map<String, String> fieldDescriptions329 = getFieldDescriptions(BaseSupplyFile.class);
//        syncDescriptionsToDatabase(fieldDescriptions329, "base_supply_file");
//        Map<String, String> fieldDescriptions330 = getFieldDescriptions(BaseBin.class);
//        syncDescriptionsToDatabase(fieldDescriptions330, "base_bin");
////        Map<String, String> fieldDescriptions331 = getFieldDescriptions(JimuReportMap.class);
////        syncDescriptionsToDatabase(fieldDescriptions331, "jimu_report_map");
    }

    private static Map<String, String> getFieldDescriptions(Class<?> clazz) {
        Map<String, String> fieldDescriptions = new HashMap<>();

        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            ApiModelProperty annotation = field.getAnnotation(ApiModelProperty.class);
            if (annotation != null) {
                String fieldName = field.getName();
                String description = annotation.value();
                fieldDescriptions.put(fieldName, description);
            }
        }

        return fieldDescriptions;
    }

    public static String convertCamelCaseToUnderscore(String input) {
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (Character.isUpperCase(c)) {
                output.append("_").append(Character.toLowerCase(c));
            } else {
                output.append(c);
            }
        }
        return output.toString();
    }

    private static void syncDescriptionsToDatabase(Map<String, String> fieldDescriptions, String tableName) {
        Connection connection = null;
        try {
            // 建立数据库连接
            connection = DriverManager.getConnection(url, username, password);

            for (Map.Entry<String, String> entry : fieldDescriptions.entrySet()) {
                String fieldName = entry.getKey();
                String description = entry.getValue();

                String convertedFieldName = convertCamelCaseToUnderscore(fieldName);

                // 使用 ALTER TABLE 语句更新表字段的注释
                // 使用 sp_addextendedproperty 存储过程添加表字段的注释
                String sql_add = "EXEC sys.sp_addextendedproperty " +
                        "@name = N'MS_Description', " +
                        "@value = '" + description + "', " +
                        "@level0type = N'SCHEMA', " +
                        "@level0name = N'dbo', " +
                        "@level1type = N'TABLE', " +
                        "@level1name = N'" + tableName + "', " +
                        "@level2type = N'COLUMN', " +
                        "@level2name = N'" + convertedFieldName + "';";

// 使用 sp_updateextendedproperty 存储过程修改表字段的注释
                String sql_update = "EXEC sys.sp_updateextendedproperty " +
                        "@name = N'MS_Description', " +
                        "@value = '" + description + "', " +
                        "@level0type = N'SCHEMA', " +
                        "@level0name = N'dbo', " +
                        "@level1type = N'TABLE', " +
                        "@level1name = N'" + tableName + "', " +
                        "@level2type = N'COLUMN', " +
                        "@level2name = N'" + convertedFieldName + "';";

// 首先尝试使用 sp_updateextendedproperty 存储过程修改注释
// 如果返回值为 0，表示注释不存在，则尝试使用 sp_addextendedproperty 存储过程添加注释
                String sql = "IF(EXISTS(SELECT * FROM sys.extended_properties WHERE major_id = OBJECT_ID('" + tableName + "') " +
                        "AND minor_id = COLUMNPROPERTY(OBJECT_ID('" + tableName + "'), '" + convertedFieldName + "', 'ColumnId') " +
                        "AND name = 'MS_Description')) " +
                        "BEGIN " +
                        sql_update +
                        "END ELSE BEGIN " +
                        sql_add +
                        "END;";

// 执行 SQL 语句
                executeSql(connection, sql);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            // 关闭数据库连接
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // 执行 SQL 语句
    private static void executeSql(Connection connection, String sql) throws SQLException {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.executeUpdate();
        } finally {
            if (preparedStatement != null) {
                preparedStatement.close();
            }
        }
    }

    public static void main2(String[] args) {

    }

}
