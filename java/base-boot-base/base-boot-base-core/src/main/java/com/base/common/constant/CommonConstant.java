package com.base.common.constant;

public interface CommonConstant {

    /**
     * 正常状态
     */
    Integer STATUS_NORMAL = 0;

    /**
     * 禁用状态
     */
    Integer STATUS_DISABLE = -1;

    /**
     * 删除标志
     */
    Integer DEL_FLAG_1 = 1;

    /**
     * 未删除
     */
    Integer DEL_FLAG_0 = 0;

    /**
     * 系统日志类型： 登录
     */
    int LOG_TYPE_1 = 1;

    /**
     * 系统日志类型： 操作
     */
    int LOG_TYPE_2 = 2;

    /**
     * 操作日志类型： 查询
     */
    int OPERATE_TYPE_1 = 1;

    /**
     * 操作日志类型： 添加
     */
    int OPERATE_TYPE_2 = 2;

    /**
     * 操作日志类型： 更新
     */
    int OPERATE_TYPE_3 = 3;

    /**
     * 操作日志类型： 删除
     */
    int OPERATE_TYPE_4 = 4;

    /**
     * 操作日志类型： 倒入
     */
    int OPERATE_TYPE_5 = 5;

    /**
     * 操作日志类型： 导出
     */
    int OPERATE_TYPE_6 = 6;


    /** {@code 500 Server Error} (HTTP/1.0 - RFC 1945) */
    Integer SC_INTERNAL_SERVER_ERROR_500 = 500;
    /** {@code 200 OK} (HTTP/1.0 - RFC 1945) */
    Integer SC_OK_200 = 200;

    /**访问权限认证未通过 510*/
    Integer SC_BASE_NO_AUTHZ=510;

    /** 登录用户Shiro权限缓存KEY前缀 */
    String PREFIX_USER_SHIRO_CACHE  = "shiro:cache:com.base.config.shiro.ShiroRealm.authorizationCache:";
    /** 登录用户Token令牌缓存KEY前缀 */
    String PREFIX_USER_TOKEN  = "prefix_user_token_";


    /**
     *  0：一级菜单
     */
    Integer MENU_TYPE_0  = 0;
    /**
     *  1：子菜单
     */
    Integer MENU_TYPE_1  = 1;
    /**
     *  2：按钮权限
     */
    Integer MENU_TYPE_2  = 2;

    /**通告对象类型（USER:指定用户，ALL:全体用户）*/
    String MSG_TYPE_UESR  = "USER";
    String MSG_TYPE_ALL  = "ALL";

    /**发布状态（0未发布，1已发布，2已撤销）*/
    String HAS_SEND  = "1";

    /**阅读状态（0未读，1已读）*/
    String HAS_READ_FLAG  = "1";
    String NO_READ_FLAG  = "0";

    /**优先级（L低，M中，H高）*/
    String PRIORITY_L  = "L";
    String PRIORITY_M  = "M";
    String PRIORITY_H  = "H";

    /**
     * 短信模板方式  0 .登录模板、1.注册模板、2.忘记密码模板
     */
    String SMS_TPL_TYPE_0  = "0";
    String SMS_TPL_TYPE_1  = "1";
    String SMS_TPL_TYPE_2  = "2";

    /**
     * 状态(0无效1有效)
     */
    String STATUS_0 = "0";
    String STATUS_1 = "1";

    /**
     * 同步工作流引擎1同步0不同步
     */
    Integer ACT_SYNC_1 = 1;
    Integer ACT_SYNC_0 = 0;

    /**
     * 消息类型1:通知公告2:系统消息
     */

    String MSG_CATEGORY_2 = "2";

    /**
     * 是否配置菜单的数据权限 1是0否
     */
    Integer RULE_FLAG_0 = 0;
    Integer RULE_FLAG_1 = 1;

    /**
     * 是否用户已被冻结 1正常(解冻) 2冻结
     */
    Integer USER_UNFREEZE = 1;
    Integer USER_FREEZE = 2;

    /**字典翻译文本后缀*/
    String DICT_TEXT_SUFFIX = "_dictText";




    /**
     * 文件上传类型（本地：local，Minio：minio，阿里云：alioss）
     */
    String UPLOAD_TYPE_LOCAL = "local";
    String UPLOAD_TYPE_MINIO = "minio";
    String UPLOAD_TYPE_OSS = "alioss";

    /**
     * 员工身份 （1:普通员工  2:上级）
     */
    Integer USER_IDENTITY_1 = 1;
    Integer USER_IDENTITY_2 = 2;

    /** sys_user 表 username 唯一键索引 */
    String SQL_INDEX_UNIQ_SYS_USER_USERNAME = "uniq_sys_user_username";
    /** sys_user 表 work_no 唯一键索引 */
    String SQL_INDEX_UNIQ_SYS_USER_WORK_NO = "uniq_sys_user_work_no";
    /** sys_user 表 phone 唯一键索引 */
    String SQL_INDEX_UNIQ_SYS_USER_PHONE = "uniq_sys_user_phone";
    /** sys_user 表 email 唯一键索引 */
    String SQL_INDEX_UNIQ_SYS_USER_EMAIL = "uniq_sys_user_email";
    /** sys_quartz_job 表 job_class_name 唯一键索引 */
    String SQL_INDEX_UNIQ_JOB_CLASS_NAME = "uniq_job_class_name";
    /** sys_position 表 code 唯一键索引 */
    String SQL_INDEX_UNIQ_CODE = "uniq_code";
    /** sys_role 表 code 唯一键索引 */
    String SQL_INDEX_UNIQ_SYS_ROLE_CODE = "uniq_sys_role_role_code";
    /** sys_depart 表 code 唯一键索引 */
    String SQL_INDEX_UNIQ_DEPART_ORG_CODE = "uniq_depart_org_code";

    /**
     * WPS存储值类别(1 code文号 2 text（WPS模板还是公文发文模板）)
     */
    String WPS_TYPE_1="1";


    String X_ACCESS_TOKEN = "X-Access-Token";
    String X_SIGN = "X-Sign";
    String X_TIMESTAMP = "X-TIMESTAMP";

    /**
     * 多租户 请求头
     */
    String TENANT_ID = "tenant-id";

    /**
     * 微服务读取配置文件属性 服务地址
     */
    String CLOUD_SERVER_KEY = "spring.cloud.nacos.discovery.server-addr";

    /**
     * 第三方登录 验证密码/创建用户 都需要设置一个操作码 防止被恶意调用
     */
    String THIRD_LOGIN_CODE = "third_login_code";

    /**
     * 第三方APP同步方向：本地 --> 第三方APP
     */
    String THIRD_SYNC_TO_APP = "SYNC_TO_APP";
    /**
     * 第三方APP同步方向：第三方APP --> 本地
     */
    String THIRD_SYNC_TO_LOCAL = "SYNC_TO_LOCAL";

    /** 系统通告消息状态：0=未发布 */
    String ANNOUNCEMENT_SEND_STATUS_0 = "0";
    /** 系统通告消息状态：1=已发布 */
    String ANNOUNCEMENT_SEND_STATUS_1 = "1";
    /** 系统通告消息状态：2=已撤销 */
    String ANNOUNCEMENT_SEND_STATUS_2 = "2";

    /** 任务配置缓存前缀 */
    String PREFIX_TASK_CONF  = "prefix_task_conf_";
    String DATE_UNIT_DD  = "dd";
    String DATE_UNIT_MM  = "mm";
    String DATE_UNIT_SS  = "ss";
    String ONE_HOUR  = 60 * 60 + "";
    String ONE_MINUTE  = 60 + "";
    String ONE_SS  = 60 + "";
    long FIVE_MINUTE  = 5 * 60;
    long TWO_MINUTE  = 2 * 60;

    String PREFIX_REDIS_CONF = "prefix_redis_conf_";
    String PREFIX_REDIS_SPS = "prefix:redis:sps";
    String REDIS_QITAOJISUAN = "qitaojisuan";

    /** 任务类型*/

    String TASK_TYPE_NARU = "naru";

    String TASK_TYPE_RUKU = "ruku";

    String TASK_TYPE_NARU_FULFIL = "naru_fulfil";
    /** 任务类型*/
    String TASK_TYPE_PEISONG = "peisong";
    /** 任务类型*/
    String TASK_TYPE_SHANGJIA = "shangjia";
    String TASK_TYPE_ZZPD = "zzpd";
    String TASK_TYPE_DIANJIAN = "dianjian";
    String TASK_TYPE_WEIXIU = "weixiu";
    String TASK_TYPE_JIHE = "jihe";
    /** 任务类型*/
    String TASK_TYPE_FALIAO = "faliao";
    /** 任务类型*/
    String TASK_TYPE_RECHECH = "JHRW";
    /** 任务类型*/
    String TASK_TYPE_JJDRW = "jjdrw";
    /** 任务状态*/
    String TASK_STATUS_YWC = "ywc";
    /** 任务状态*/
    String TASK_STATUS_WWC = "wwc";
    String TASK_STATUS_YQX = "yqx";
    String TASK_STATUS_YGB = "ygb";
    String TASK_STATUS_WSC = "wsc";
    String TASK_STATUS_YSX = "ysx";
    String TASK_STATUS_BFQX = "bfqx";
    /** 库存类型*/
    String STOCK_STATUS_ZT = "zt";
    /** 库存类型*/
    String STOCK_STATUS_ZW = "zw";
    /** 库存类型*/
    String STOCK_STATUS_LP = "lp";
    String STOCK_STATUS_BLP = "blp";
    /** 库存类型*/
    String STOCK_STATUS_JY = "jy";
    String STOCK_STATUS_SJ = "sj";
    /** 库存类型*/
    String STOCK_API_STATUS_ZY = "zy";  //正在使用
    String STOCK_API_STATUS_YC = "yc";  //正在使用
    /** 库存类型*/
    String STOCK_API_STATUS_WL = "wl";//未来计划需求
    /** 库存类型*/
    String STOCK_API_STATUS_ZK = "zk";//在库库存
    String STOCK_API_STATUS_ZT = "zt";//在途库存



    String CAR_SEQ_STATUS_ZT = "在途";// 车辆状态
    //不使用
    String TASK_TYPE_CHECK = "no";


    /** 资源状态*/
    String RESOURCE_STATUS_OCCUPY = "occupy";
    String TASK_TYPE_JIANYAN = "jianyan";
    String TASK_TYPE_JIANYAN_FULFIL = "jianyan_fulfil";
    String TASK_TYPE_FALIAO_ONE = "faliao_one";


    String TASK_TYPE_FALIAO_FULFIL = "faliao_fulfil";
    String GET_CONF_CODE = "get_conf_code";
    String TABLE_NAME_BUSI_IM = "busi_im";
    String TABLE_NAME_BMS_BILL = "bms_bill";
    String TABLE_NAME_BMS_INVOICE = "bms_invoice";
    String TABLE_NAME_BMS_PAY = "bms_pay";
    String TABLE_NAME_BMS_BILL_STATUS_0 = "0";//已生成
    String TABLE_NAME_BMS_BILL_STATUS_1 = "1";//已审核
    String TABLE_NAME_BMS_BILL_STATUS_2 = "2";//已发送
    String TABLE_NAME_BMS_BILL_STATUS_3 = "3";//已确认
    String TABLE_NAME_BMS_BILL_STATUS_4 = "4";//已完成
    String TABLE_NAME_BMS_BILL_STATUS_5 = "5";//已开票
    String TABLE_NAME_BASE_BOM = "BASE_BOM";
    String TABLE_NAME_BUSI_OM = "busi_om";
    String TABLE_NAME_BUSI_PLAN = "busi_plan";
    String TABLE_NAME_BUSI_WORK = "busi_work";
    String TABLE_NAME_BUSI_QITAO = "busi_qitao";

    String TABLE_NAME_BUSI_TASK_IM = "busi_task_im";
    String BUSI_STOCK_FREEZE = "busi_stock_freeze";
    String TASK_TYPE_JIANYAN_ONE = "jianyan_one";

    String TASK_TYPE_FANBAO_STACK_ADD = "fanbao_stackAdd";
    String TASK_TYPE_FANBAO_STACK_FULFIL = "fanbao_fulfil";
    String TASK_TYPE_JIPEI_STACK_FULFIL = "jipei_fulfil";
    String TASK_TYPE_JIPEI_STACK_ONE = "jipei_one";
    String TASK_TYPE_JIPEI = "jipei";
    String TASK_TYPE_SHANGXIAN_STACK_ONE = "shangxian_one";
    String TASK_TYPE_SHANGXIAN_STACK_FULFIL = "shangxian_fulfil";
    //bdt装袋取盛具
    String TASK_TYPE_ZHUANGDAI_STACK_ONE = "zhuangdai_one";
    //bdt装袋
    String TASK_TYPE_ZHUANGDAI_STACK_FULFIL = "zhuangdai_fulfil";

    //bdt二次分拣
    String TASK_TYPE_ECFJ_STACK_ONE = "ecfj_one";
    //bdt装袋
    String TASK_TYPE_ECFJ_STACK_FULFIL = "ecfj_fulfil";

    //bdt出库取盛具
    String TASK_TYPE_CHUKU_STACK_ONE = "chuku_one";
    //bdt出库
    String TASK_TYPE_CHUKU_STACK_FULFIL = "chuku_fulfil";


    String TASK_TYPE_SHANGXIAN = "shangxian";

    String PLAN_TYPE_CANCEL = "cancel";
    String STOCK_STATUS_ZY = "zy";
    String STOCK_STATUS_JGZ = "jgz";
    String TABLE_NAME_OT_LY_SCRAP = "ot_ly_scrap";
    String TABLE_NAME_OT_LY_NG_REASON = "ot_ly_ng_reason";
    String TABLE_NAME_OT_LY_OPER = "ot_ly_oper";
    String TABLE_NAME_OT_LY_RELDEP = "ot_ly_reldep";
    String TABLE_NAME_BUSI_BUSI_TASK_YIKU = "busi_task_yiku";
    String TABLE_NAME_BUSI_TASK_TUILIAO = "busi_task_tuiliao";
    String TABLE_NAME_BUSI_UNNORMAL = "busi_unnormal";
    String TASK_TYPE_YUEKU = "yueku";
    String FALIAO_IS_FULFILL_JH = "整托拣货";

    String TABLE_NAME_BUSI_DAY_PLAN = "busi_day_plan";
    String BASE_STORETYPE_XIANBIAN = "1000";
    String BASE_STORETYPE_JIPEI = "700";
    String BASE_STORETYPE_400 = "400";
    int BASE_STORETYPE_500 = 500;
    int BASE_STORETYPE_600 = 600;
    String BASE_STORETYPE_410 = "410";
    String BASE_DEFAULT_factory_1000 = "1000";
    String TASK_TYPE_CHUKU = "chuku";

    String PANDIAN_TYPE_DONGTAIMINGPAN = "dongtaimingpan";
    String PANDIAN_TYPE_DONGTAIANPAN = "dongtaianpan";
    String ACT_LC_KEY_ZHPD = "zhpd";
    String ACT_LC_KEY_SBWX = "sbwx";
    String ACT_LC_KEY_ZDGL = "zdgl";
    String ACT_LC_KEY_KCDJ = "kcdj";
    String ACT_LC_KEY_YCRW = "ycrw";
    String ACT_LC_KEY_HTGL = "htgl";
    String TABLE_NAME_OT_MAC_TASK = "ot_mac_task";
    String TABLE_NAME_BMS_COST_DETAIL = "bms_cost_detail";
    String TABLE_NAME_BUSI_STOCK_FREEZE = "busi_stock_freeze";
    String TABLE_NAME_CONT_MAIN = "cont_main";
    String TABLE_NAME_BUSI_TASK_PANDIAN = "busi_task_pandian";
    String TASK_TYPE_MINGPAN = "mingpan";
    String TASK_TYPE_ZIZHUPANDIAN = "zizhupandian";
    String TASK_TYPE_XULIEHAOPAN = "xuliehaopan";
    String TASK_TYPE_ANPAN = "anpan";
    String TASK_TYPE_ZIZHUPAN = "zizhupan";
    String USER_CONF_TYPE_DATA_AUTH = "dataAuth";
    String USER_DATA_AUTH_ADMIN = "admin";

    String ACT_LC_KEY_HTYJ = "htyj";
    String ACT_LC_KEY_SQRGL = "sqrgl";
    String TABLE_NAME_BASE_AUTH_MANA = "base_auth_mana";
    String ACT_LC_KEY_GYSFJ = "gysfj";
    String TABLE_NAME_BASE_SUPPLY_FILE = "base_supply_file";
    String PREFIX_BOX_XH = "XH";
    String PREFIX_STACK_AA = "AA";
    String ACT_LC_KEY_JDKC = "jdkc";
    String STOCK_STATUS_TH = "th";
    String TASK_STATUS_YRC = "yrc";
    String TASK_STATUS_DSX = "dsx";
    String TASK_TYPE_OM = "om";
    String TABLE_NAME_BUSI_TASK_SHENGJU = "busi_task_shengju";
    String TASK_TYPE_HUIKONG = "huikong";
    String TASK_TYPE_HUIKONG_FULFIL = "huikong_fulfil";
    String RESOURCE_STATUS_RELEASE = "release";
    String IM_TYPE_FXCK = "fxck";
    String IM_TYPE_GYSTH = "gysth";
    String TABLE_NAME_BUSI_STOCK_TRIM_LOG = "busi_stock_trim_log";
    String ACT_LC_KEY_TZSP = "tzsp";
    String UNNORMAL_NAME = "帐实不符";
    String TASK_TYPE_FANBAO = "fanbao";
    String TASK_STATUS_DCL = "dcl";
    String STOCK_STATUS_QL = "ql";
    String UNNORMAL_TYPE_MXSLBF = "每箱数量不符"; // 每箱数量不符
    String STOCK_USE_TYPE_LCJ = "lcj";
    String UNNORMAL_NAME_SBGZ = "设备故障";
    String TABLE_NAME_TONGYONG = "tongyong";
    String TASK_TYPE_JIAGONG = "jiagong";
    String TASK_TYPE_GONGYI = "gongyi";
    String XX_SCAN_TYPE_FZXX = "fzxx";
    String XX_SCAN_TYPE_FZZJSM = "fzzjsm";
    String PLAN_TYPE_YHJH = "yhjh";
    String TASK_TYPE_STYIKU = "styiku";
    String TASK_TYPE_ZTYIKU = "ztyiku";
    String TASK_TYPE_ZDXQ = "zdxq";
    String TASK_DAYPLAN_STATUS_WWC = "未完成";
    String TASK_DAYPLAN_STATUS_YWC = "已完成";
    String TASK_DAYPLAN_STATUS_YZJ = "已质检";
    String TASK_DAYPLAN_STATUS_YJS = "已拒收";
    String TASK_DAYPLAN_STATUS_WSC = "未生成";
    String TASK_DAYPLAN_STATUS_YQX = "已取消";
    String TASK_DAYPLAN_STATUS_YGB = "已关闭";
    String TASK_BUSIOM_NEED_ZZ = "总装";
    String TASK_BUSIOM_NEED_ZJC = "主机厂";
    String TASK_BUSIOM_NEED_ZYK="自有库";
    String TASK_BUSIOM_NEED_CGF="采购方";
    String BUSI_IM_TYPE_DSF = "dsf";
    String BUSI_DEFAULT_CREATE_BY = "admin";
    String BUSI_DEFAULT_STATUS_0 = "0";
    String BUSI_OM_TYPE_1 = "1";
    String BUSI_OM_TYPE_2BCK = "2BCK";
    String BUSI_OM_TYPE_MSCK = "msck";
    String BUSI_OM_TYPE_CHECK_STOCK = "check_stock";
    String BUSI_OM_TYPE_GENERATE_FALIAO = "generateFaliao";
    String BUSI_DEFAULT_STATUS_1 = "1";
    String BUSI_OM_TYPE_BCCK = "bcck";
    String BUSI_OM_TYPE_WAVEO = "waveo";
    String BUSI_OM_TYPE_WAVEM = "wavem";
    String BUSI_OM_TYPE_WAVE_CK = "ck";
    String BUSI_XIAXIAN_GONGWEI_D01 = "D01";
    String BUSI_XIAXIAN_GONGWEI_D02 = "D02";
    int BUSI_GONGWEI_SUM = 72;
    //货运代理
    String BUSI_HYPROXY_C016 = "C016";
    //SAP 日计划
    String BUSI_SAP_PLANTYPE_D = "D";
    //SAP 月计划
    String BUSI_SAP_PLANTYPE_M = "M";
    //SAP 周计划
    String BUSI_SAP_PLANTYPE_W = "W";
    //默认仓库编号
    String BUSI_DEFAULT_warehouseCode_100 = "100";
    String ACT_STATUS_SPTG = "审批通过";
    String ACT_STATUS_BH = "驳回";
    //默认编码类型
    String BASE_DEFAULT_CODE_TYPE_10 = "10";
    String BASE_DEFAULT_LINE_ITEM_START_10 = "10";

    String TASK_TYPE_LY = "ly_task";
    String TASK_TYPE_LL = "领料";
    String OT_LY_TYPE_LY = "领用";
    String OT_LY_TYPE_GF = "工废";
    //最高任务优先级
    String TASK_PRIPORTY_100 = "100";
    String BUSI_DONGJIE_PDDJ = "盘点冻结";

    String TASK_RESOUCE_PLAN_STATUS_JHZ = "计划中";
    String TASK_RESOUCE_PLAN_STATUS_YWC = "已完成";
    String TASK_QTSTATUS_WJJ = "未计算";
    String TASK_QTSTATUS_QT = "齐套";
    String TASK_QTSTATUS_BQT = "不齐套";
    String TASK_QTTYPE_KC = "库存";


    String TASK_LINK_TYPE_RJH = "rjh";
    String BUSI_SCAN_TYPE_DICT_LJLX = "ljlx";
    String GOODS_JIANYAN_TYPE_MIANJIAN = "mianjian";
    String GOODS_JIANYAN_TYPE_CHOUJIAN = "choujian";
    String GOODS_JIANYAN_TYPE_QUANJIAN = "quanjian";
    Object RETURN_MESSAGE_BAOJIAN = "报检";
    Object RETURN_MESSAGE_SONGJIAN = "送检";
    Object RETURN_MESSAGE_YUEKU = "越库";
    String GET_IM_TYPE = "imType";
    String GET_IM_NUM = "imNum";
    String GET_STACK_IMG_PATH = "imgPath";
    String BUSI_SCAN_TYPE_DEFAULT_PATH = "/index";
    String BUSI_SCAN_TYPE_DEFAULT = "index";
    String BUSI_COMT_TYPE_CODE = "托盘";
    String BUSI_COMT_TYPE_SUP_CODE = "123456";
    String BUSI_COMT_TYPE_SUP_NAME = "供应商1";
    String BUSI_SCAN_TYPE_SJBD = "盛具绑定";
    String STACK_NO_BLP_Q = "Q";
    String RESOURCE_TYPE_SJ = "sj";
    String RESOURCE_TYPE_GS = "gs";
    String RESOURCE_TYPE_CW = "cw";
    String SAP_GD_SCAN_TYPE_SCAN = "scan";
    String SAP_GD_SCAN_DICT = "sap_gd_scan";
    String SAP_GD_SCAN_DICT_KEY_SCAN_TYPE = "scanType";
    String BUSI_SCAN_TYPE_RBGD = "rbgd";
    String BASE_DICT_CONTAINER_LB = "container_lb";
    long REDIS_TIME_SECONDS_20 = 20*60*60; // 秒20小时
    String GENERATE_CODE_TYPE_DEFAULT = "10";
    CharSequence METHOD_NAME_INSERT = "insert";
    CharSequence METHOD_NAME_UPDATE = "updateById";
    CharSequence METHOD_NAME_DELETE = "delete";
    String BASE_STORETYPE_ZAITU = "100";
    String BASE_STORETYPE_SPSFJQ = "1300";
    String REDIS_MULTILING_ALL = "multiling_all";
    String PRIORITY_0 = "0";
    String DICT_CODE_LOGO = "logo_name";
    String DICT_TEXT_DEFAULT = "rbwl";
    String LOGO_NAME = "运营管理平台";
    String ORDER_COVERAGE="0";
    String TABLE_NAME_BMS_COST_RULEH = "bms_cost_ruleh";
    String TABLE_NAME_BMS_COST_SOURCE = "bms_cost_source";

    String STOCK_STATUS_XX = "xx";
    String DICT_CODE_PC_FALIAO_GOODS_TYPE = "pc_faliao_goods_type";
    String DICT_CODE_GONGWEI = "gongweigongduan";
    String DICT_PC_TEXT_DEFAULT = "pcTextDefault";
    String DICT_PC_TEXT_FZ = "pcTextFz";
    String DICT_CODE_RFID_SCAN = "rfid_scan";
    String DICT_RFID_SCAN_ACTION = "rfidScanAction";
    String DICT_RFID_SCAN_TAG = "rfidScanTag";
    String RFID_SCAN_ACTION_DEFAULT = "com.ubx.scan.rfid";
    String RFID_SCAN_TAG_DEFAULT = "rfid_data";

    String BUSI_POST_CHECK_ZUTUO = "不能组托";
    String LOGO_IMG = "https://tjjr.oss-cn-beijing.aliyuncs.com/upload/2022-11-12/3478d6d2-8f0d-48c2-aa03-aa6935dad251_1668248145704.png";
    String DICT_TEXT_DEFAULT_IMG = "Img";
    String DICT_TEXT_DEFAULT_LOGIN_IMG = "LoginImg";
    String LOGIN_LOGO_IMG = "https://tjjr.oss-cn-beijing.aliyuncs.com/upload/2022-11-12/8b8a1866-2259-4fee-bb95-1cff1579b337_1668257490609.png";
    String DICT_TEXT_DEFAULT_LOGO_ICO = "logoIco";
    String LOGIN_LOGO_ICO = "https://tjjr.oss-cn-beijing.aliyuncs.com/upload/2022-11-12/a19a9d47-dc81-47ef-a9d4-7338863418d4_1668261995049.png";
    String UNNORMAL_TYPE_FHSLBF = "fhslbf";
    String UNNORMAL_TYPE_SCRQYCJXQ = "scrqycjxq";
    String UNNORMAL_DESC_FHSLBF = "复核数量不符";
    String UNNORMAL_DESC_XBTHSLBF = "线边退货数量不符";
    String UNNORMAL_DESC_YKRWSLBF = "移库任务数量不符";
    String UNNORMAL_DESC_SCRQYCJXQ = "生产日期已超近效期";
    String UNNORMAL_DESC_PCDG = "批次倒挂";
    String UNNORMAL_TYPE_PCDG = "pcdg";
    String UNNORMAL_STATUS_YCL = "已处理";
    String TABLE_COLUMN_supplier_code = "suply_code";
    String TABLE_NAME_CONF_WAVE = "conf_wave";
    String CONF_WAVE_BC_TYPE = "bc_type";
    String DEFAULT_PLAN_ID = "001";
    String TABLE_NAME_CONF_STORE_TYPE = "conf_store_type";
    String DICT_TASK_TYPE_CHECK = "task_type_check";
    String DICT_TASK_TYPE_CHECK_KEY = "taskTypeCheck";
    String PREFIX_REDIS_GI = "GI_";
    String PREFIX_REDIS_GR = "GR_";
    String BUSI_SCAN_GOODS_CF = "可重复";
    String BUSI_SCAN_GOODS_COUNT_STATUS_YTJ = "已统计";
    String BUSI_SCAN_GOODS_COUNT_STATUS_WTJ = "未统计";
    String DICT_CODE_IMPORT = "import_column";
    String BUSI_IM_SHPLACE_GYS = "gys";


    String PRINT_TASK_TYPE_ALL = "print_naru,print_peisong,print_jianyan,print_shangjia,print_faliao,print_fanbao,print_jipei,print_shangxian";
    String PREFIX_PRINT = "print_";
    String DEFAULT_GOODS_UNIT = "个";
    String PRINT_TYPE_COMM_RFID = "commPrint";
    String BUSI_XIANBIAN_FIRST_BIN = "firstBin";
    String BUSI_XIANBIAN_LAST_BIN = "lastBin";
    String BUSI_XIANBIAN_BIN_ONE = "T01";
    String BUSI_XIANBIAN_BIN_LAST = "F15";
    String DICT_XIANBIAN_BIN = "xianbianBinNo";
    String JM_REPORT_NAME_SFCZB = "shoufacunzongbiao";
    String JM_REPORT_NAME_NXBB = "nixiang";
    String JM_REPORT_NAME_SONGJIAN = "songjian";
    String JM_REPORT_NAME_PANDIAN = "pandian";
    String JM_SHUJU_REPORT_ALL = "nixiang,songjian,pandian,shangxian,naru";

    String JM_BUSI_IM_TASK_HIS = "imTaskHis";
    String JM_BUSI_IM_TASK = "imTask";
    String TASK_DAYPLAN_STATUS_BFQX = "部分取消";
    String JM_BUSI_IM_INFO = "imInfo";
    String JM_BUSI_OM_INFO = "omInfo";
    String JM_BUSI_TASK_YIKU = "taskYiku";
    String JM_BUSI_TASK_PANDIAN = "taskPandian";
    String JM_BUSI_STOCK = "stock";
    String JM_BUSI_DAY_PLAN = "dayPlan";
    String JM_STOCK_TRIM_LOG = "stockTrimLog";
    String JM_OT_LY_TASK = "otLyTask";
    String TASK_TYPE_ECFJ = "ecfj";
    String JM_ZUOYE_REPORT_ALL = "shouhuo,shangjia,faliao,fanbao,jipei,zy_shangxian,jihua";
    String DICT_CODE_NOTIFY_ROLE = "notify_role";
    String DICT_TEXT_ROLE = "role";
    String BUSI_HYPROXY_NAME = "十堰睿博物流有限公司";
    String BUSI_LSBC_FLAG = "lsbcFlag";
    String BUSI_DEFAULT_LSBC_FLAG = "false";
    String GOODS_SPS_PROP = "sps";
    String PLAN_TYPE_SPSCK = "spsck";
    String TASK_TYPE_SPSTL = "spstl";
    String CODE_TYPE_PLANID = "planId";
    String PLAN_STATUS_YSX = "已上线";
    String PLAN_STATUS_WSX = "未上线";
    String PLAN_TYPE_SPSSX = "spssx";
    String STOCK_STATUS_DFJ = "dfj";
    String TABLE_NAME_BUSI_TASK_FANBAO = "busi_task_fanbao";
    String TASK_TYPE_SPSFJ = "spsfj";
    String BUSI_PLAN_STATUS_WSC = "wsc";
    /**SPS设备类型*/
    String SPS_DEVICE_TYPE_MSP = "msp";
    /**SPS设备类型*/
    String SPS_DEVICE_TYPE_GATEWAY = "gateway";
    String SPS_OM_STATUS_FJZ = "fjz";
    String SPS_OM_STATUS_DDZ = "ddz";
    /**
     * 投料终点
     */
    String STATION_TYPE_TLZD = "tlzd";
    /**
     * 下料车
     */
    String SPS_AGV_TASK_TYPE_PUT = "put";
    /**
     * 起点
     */
    String SPS_AGV_TASK_TYPE_ORIGIN = "origin";


    /**墨水屏命令*/
    String SPS_MSP_ML_31 = "31";

    /**内容*/
    String SPS_MSP_ML_35 = "35";
    /**灭灯*/
    String SPS_MSP_ML_MD = "0600000320012C";
    /**清屏*/
    String SPS_MSP_ML_QP = "08";
    /**重启*/
    String SPS_MSP_ML_CQ = "09";
    /**前缀 这个前缀是配置在网关程序中的*/
    String SPS_MSP_ML_IN = "IN";
    /**MSP状态前缀 这个前缀是配置在网关程序中的*/
    String SPS_MSP_ML_MSP_STATUS = "MSP_STATUS";

    String SPS_DEVICE_TYPE_AGV = "agv";
    String SPS_CONTAINER_TYPE_SPS1 = "ns1lc";
    String SPS_CONTAINER_TYPE_SPS2 = "ns2lc";
    String BUSI_IM_ORDER_TYPE_DSFRK = "dsf";

    /**显示类型*/
    String SPS_MSP_ML_XS_TYPE01 = "01";
    /**Y 坐标（8 的整数倍）*/
    String SPS_MSP_ML_YZB = "0008";
    /**中文阳文*/
    String SPS_MSP_ML_ZZFF = "01FF0000";
    /**ASC阳文*/
    String SPS_MSP_ML_ENFF08 = "08FF0000";
    /**ASC阳文*/
    String SPS_MSP_ML_ENFF06 = "06FF0000";
    /**中文字符间隔 15*16*/
    int SPS_MSP_ML_ZZJG = 15;
    /**英文字符间隔 15*16*/
    int SPS_MSP_ML_ENJG = 30;
    /**发射功率*/
    String SPS_MSP_ML_XS_TYPE09 = "09";
    /**查询二级节点*/
    String SPS_MSP_ML_CX_01 = "01";
    /**查询一级节点*/
    String SPS_MSP_ML_CX_00 = "00";
    /**成功状态*/
    String SPS_MSP_STATUS_00 = "00";

    String DICT_RULENO_CONFIG = "ruleno_config";

    /** 异常任务类型对应不同的处理逻辑 */
    String DICT_UNNORMAL_TYPE = "logic_unnormal_type";

    /** 异常的时候生成审批同时挂起任务 */
    String UNNORMAL_LOGIC_ACT = "act";

    /** 异常的时候生成调账 */
    String UNNORMAL_LOGIC_CKTZ = "cktz";

    /**配置各种任务完成时分配下一操作人需要增加的时间*/
    String DICT_CODE_TASK_ADD_TIME = "task_add_time";

    /**线边用临时库存*/
    String STOCK_STATUS_TEMP = "temp";
    /**线边用临时库存下线*/
    String STOCK_STATUS_TEMPXX = "tempxx";
    String BASE_YKLX_XBTK = "线边退库";
    String BASE_YKLX_BLPTK = "不良品退库";
    String BUSI_OM_TYPE_GFLL = "gfll";
    String BUSI_OM_TYPE_LFLL = "lfll";
    String DICT_CODE_OM_TYPE = "order_types";
    String BASE_GOODS_PROPERTY_TYPE = "tswl";
    String BUSI_DEFAULT_STATUS_2 = "2";
    String BASE_GOODS_PROPERTY_TYPE_ZTFH = "ztfh";
    String DICT_ORDER_TYPE_ALL = "order_type_all";

    String BASE_STORETYPE_FZQ = "900";
    String STACK_NO_FZQ001 = "FZ001";
    String UNNORMAL_LOGIC_CKPFD = "ckpfd";
    String TABLE_NAME_BASE_UNNORMAL = "base_unnormal";
    String BUSI_STATUS_ZERO = "0";
    String BUSI_STATUS_ONE = "1";
    String BASE_SYMBOL_DOT = ",";
    String BUSI_CAR_STATUS_PDZ = "排队中";
    String BUSI_CAR_STATUS_YRC = "已入厂";
    String BUSI_CAR_STATUS_YLC = "已离厂";
    String BUSI_BC_DAYTIME = "dayTime";
    String BUSI_BC_NIGHT = "night";
    String BUSI_OUTOM = "outOm";
    String BUSI_REPORT_SHOUHUO = "shouhuo";
    String BUSI_REPORT_ZY_SHANGXIAN = "zy_shangxian";
    String BUSI_REPORT_JIHUA = "jihua";
    String BUSI_REPORT_NARULPDESC = "naruLpDesc";
    String BUSI_REPORT_STOCKHIS = "stockhis";
    String BUSI_REPORT_STOCKHISLW = "stockhislw";
     String TASK_TYPE_NARU_LIST = "naru_list";
    String TASK_TYPE_OM_LIST = "om_list";
    String TASK_TYPE_FZ = "fz";
    String TASK_TYPE_FZ_LIST = "fz_list";
    String DICT_CK_OM_TYPE_STOR_TYPE_NO = "ck_om_type_stor_type_no";
    String DICT_OM_TYPE_TASK_TYPE = "omTypeTaskType";
    String DEFAULT_SUPPLY_E9998 = "E9998";
    String BUSI_STATUS_WCL = "未处理";
    /**
     * 入库调整
     */
    String UNNORMAL_LOGIC_RKTZ = "rktz";
    String BASE_BIN_DSFA001 = "DSFA001";
    String CONF_STORE_TYPE_500 = "A002500";
    String CONF_STORE_TYPE_DSFC = "供应商第三方仓";
    String BASE_PROD_LW = "LW";
    String DICT_CODE_LW_PROD = "LW_PROD";
    String BASE_PROD_HL = "HL";
    String DICT_CODE_HL_PROD = "HL_PROD";
    String BUSI_STORE_TYPE_100 = "100";
    String PLAN_VIN_TYPE_ADD = "新增";
    String PLAN_VIN_TYPE_ZY = "转移";
    String PLAN_VIN_TYPE_STOP = "停止";
    String PLAN_VIN_TYPE_START = "执行";
    String PLAN_VIN_TYPE_TX = "调序";
    String PLAN_VIN_TYPE_DEL = "删除";
    String ACT_STATUS_SPZ = "审批中";
    String TASK_STATUS_STOP = "stop";
    String SPS_REDIS_KEY_NUM = "sps_redis_key_num";
    String BUSI_PLAN_STATUS_YSC = "ysc";
    String TASK_TYPE_GENERATE = "generate_task";
    String PLAN_VIN_TYPE_CONFIRM = "物料确认";
    String IS_ACT_BIN_FREEZE = "IS_ACT_BIN_FREEZE";
    String IS_ACT_BIN_FREEZE_ACTIVE = "ACTIVE";
    String IS_ACT_FREEZE_SPREAD = "SPREAD";
    String SPS_ADDR_26 = "26";
    String SPS_ADDR_5 = "5";
    String SPS_MSP_ML_LD = "0600FF0320012C";
    String UNNARMAL_TYPE_KXDQ = "开箱短缺";
    String YBZXM = "YBZXM";
    String BASE_YBZ = "原包装";
    String SPS_BIND_SEQ = "SPS_BIND_SEQ";
    String DICT_BUSI_IM_TYPE = "BUSI_IM_TYPE";
    String TABLE_NAME_BUSI_CHECK_LOG = "BUSI_CHECK_LOG";
    String EQUIPMENT_EQ_OK = "EQ_OK";

    String EQUIPMENT_EQ_Error = "EQ_Error";
    String BASE_STORE_TYPE_300 = "300";
    String REDIS_TOPIC_WMSGENERATE = "WMSGENERATE";
    String REDIS_WMS_XIAJIA_TWO = "WMS:XIAJIA:TWO:";
    String REDIS_WMS_ZHONGHEGONGNENG = "WMS:ZHONGHEGONGNENG:";
    String REDIS_WMS_STACKNO = "WMS:STACKNO:";
    String REDIS_WMS_ORDERNO = "WMS:ORDERNO:";
    String TABLE_NAME_BUSI_IM_BOX = "busi_im_box";
    String UNNORMAL_LOGIC_STYK = "YCSTYK";
    String UNNARMAL_TYPE_CWFG = "仓位覆盖";
    String TASK_TYPE_JHQXFK = "jhqxfk";
    String UNNORMAL_LOGIC_WKSJ = "YCWKSJ";
    String TASK_TYPE_PRINT_PC = "PRINTPC";
    String TASK_OP_YCWKSJ = "YCWKSJ";
    String TASK_TYPE_PRINT_YBZCK = "ybzck";
    String UNNARMAL_TYPE_LF = "料废";
    String UNNORMAL_TYPE_WKSJ = "无空盛具";
    String PANDIAN_TYPE_FPRW = "fprw";
    String UNNORMAL_DESC_JJDQRSLBF = "交接单确认数量不符";
    String REDIS_WMS_GENFALIAO = "WMS:GENFALIAO:";
    String DICT_JIANYAN_BIAOSHI = "JIANYAN_BIAOSHI";
    String DICT_JIANYAN_BIAOSHI_SHOW = "JIANYANBIAOSHISHOW";
    String DICT_SXSEQ_TYPE = "SXSEQ_TYPE";
    String SX_IS_DONGJIE = "SX_IS_DONGJIE";
    String DICT_PANDIAN_ZMS = "PANDIAN_ZMS";
    String DICT_PANDIAN_ZMS_UPDATE = "PAZMSUPDATE";
    String REDIS_WMS_YUEKU = "WMS:YUEKU:";
    String REDIS_WMS_GEN_DAY_PLAN = "WMS:GEN:HBSCRCK";
    //理货详情
    String TASK_TYPE_LIHUO = "lihuo";

    //下架
    String TASK_TYPE_XIAJIA = "xiajia";

    //质检
    String TASK_TYPE_ZHIJIANDSF = "jianyandsf";
    String TASK_TYPE_ZHIJIA = "jianyan";

    String TASK_JIANYAN_SHOUHUO = "收货";
    String TASK_TYPE_SXNARU = "sxnaru";
    String TASK_JIANYAN_JUSHOU = "拒收";
    String BUSI_STATUS_0 = "0";
    String BUSI_STATUS_1 = "1";
    String TASK_TYPE_ACTNARU = "actNaru";
    String TASK_JIANYAN_QRSH = "确认到货";
    String TASK_JIANYAN_QR = "确认";
    String TASK_TYPE_QICHUPANDIAN = "qichupandian";
    String TASK_TYPE_TUILIAO = "tuiliao";
    String TASK_TYPE_TOULIAO = "touliao";
    String TASK_TYPE_TUIKU = "tuiku";
    String TASK_TYPE_TUOPANBANGDIN = "tuopanbangdin";
    String TASK_STATUS_YWC_EN = "ywc";
    String BUSI_STOCK_TYPE_JY = "jy";
    String BUSI_STOCK_TYPE_LP = "lp";
    String BUSI_STOCK_TYPE_ZY = "zy";
    String TASK_STATUS_WWC_EN = "wwc";
    String BASE_warehouse_code_A001 = "A001";
    String TASK_TYPE_CHAIBAO = "chaibao";
    String TASK_TYPE_XTZH = "xtzh";
    String TASK_TYPE_CHAIBAO_ZH = "拆包";
    String TASK_TYPE_YIKU_ZH = "移库";
    String DICT_PC_GEN_JIPEI = "PC_GEN_JIPEI";
    String DICT_PC_PRINT_BOX = "PC_PRINT_BOX";
    String TASK_TYPE_KUCUNCHAXUN="kucunchaxun";
    String ER_CI_FEN_JIAN="ercifenjian";
    // SX常量
    String SX_SAO_MIAO_SN="SXsaoMiaoSN";
    String SN_SAO_MIAO_BAO_CUN="SNSaoMiaoBaoCun";
    String SN_FA_SAO_MIAO_BAO_CUN="SNFASaoMiaoBaoCun";
    String SX_SHOU_HUO_FU_HE="SXshouHuoFuHe";
    String SX_SHANG_JIA="SXsahngjia";
    String SX_LI_HUO_SHENG_CHENG_CB="SXliHuoShengChengCB";
    String SX_LI_HUO_BAO_CUN="SXliHuoBaoCun";
    String SX_XIA_JIA_BAO_CUN="SXxiajiabaocun";
    String SX_KUN_BAO_BAO_CUN="SXkunbaobaocun";
    String SX_RC_FANG_DAI="sxRCFangdai";
    String SX_ZHUANG_CHE_BAO_CUN="SXzhuangchebaocun";
    String SX_PBDY_MAI_TOU="SXPBDYmaitou";
    String SX_PBDY_CHA_BAN_BIAOQ="SXPBDYchabanbiaoq";
    String SX_RK_JIE_KUN="SXRKjiekun";
    String SX_XU_LIE_HAO_FEN_XIANG="sxxuliehaofenxiang";
    String SX_RK_JIE_KUN_BL="SXRKjiekunBL";
    String SX_BAO_CAI_KOU_CHU="SXbaocaikouchu"; // 包材扣除
    String SX_QU_XIAO_ZHUANG_CHE="SXquxiaozhuangche"; // 取消装车
    String SX_KUN_BAO_JIE_KUN="SXkunbaojiekun"; //捆包解捆
    String SX_XIA_JIA_TUI_HUI="SXxiajiatuihui"; // 下架回退
    String SX_CHONG_XIN_SHANG_JIA="SXchongxinshangjia"; // 下架回退-上架
    String SX_KU_CUN_ZHUAN_YI="SXkucunzhuanyi"; // 库存转移
    String SX_CHENG_ZHONG="SXchengzhong"; // 称重
    String SX_BAO_CAI_RU_KU="SXbaocairuku"; // 包材入库
    String SX_DAI_RU_KU_QU = "SXDaiRuKuQu"; // 待入库区
    String SX_SHANG_JIA_QU = "SXDaiShangJiaQu"; // 待上架区
    String SX_GAO_JIA_QU = "SXGaoJiaQu"; // 高架区
    String SX_DAI_KUN_BAO_QU ="SXDaiKunBaoQu"; // 待捆包区
    String SX_DAI_ZHUANG_CHE_QU ="SXDaiZhuangCheQu"; // 待装车区
    String SX_YI_ZHUANG_CHE_QU ="SXYiZhuangCheQu"; // 已装车区
    // SX常量end
    String TASK_TYPE_JSZFXZ = "jszfxz";
    String TASK_TYPE_FXZZJS = "fxzzjs";
    String TASK_TYPE_JSZFXZ_ZH = "寄售转非限制";
    String TASK_TYPE_FXZZJS_ZH = "非限制转寄售";
    String TASK_TYPE_YIKU = "yiku";
    String TASK_TYPE_YIKUGONGDANZHITOU = "yikugongdanzhitou";
    String TASK_TYPE_YIKUGONGDANZHITUI = "yikugongdanzhitui";
    String TASK_WWCRW="wwcrw";
    String TASK_TYPE_GDZT="gdzt";

    String TASK_TYPE_ZMCHAIBAO = "zmchaibao";
    String DICT_PC_GEN_FALIAO_NEW_BOX_NO = "FALIAO_NEW_BOX_NO";
    Object SX_ZHI_LIANG_JIAN_YAN =  "SXZhiLiangJianYan";
}
