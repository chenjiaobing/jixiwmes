const routes = [{
		path: "/pages/login/login",
		name: 'login',
		meta: {
			title: '登录',
		},
	},
	{
		path: '/pages/index/index',
		name: 'index',
		meta: {
			title: '主页',
		},
	},
	{
		path: "/pages/newPro/exptReport",
		name: 'exptReport',
		meta: {
			title: '异常上报',
		},
	},
	{
		path: "/pages/scan/scanGoodsComm",
		name: 'scanGoodsComm',
		meta: {
			title: '扫描',
		},
	},
	{
		path: "/pages/exptReport/exptReport",
		name: 'exptReport',
		meta: {
			title: '异常上报',
		},
	},
	{
		path: "/pages/print/printPage",
		name: 'printPage',
		meta: {
			title: '打印',
		},
	},
	{
		path: "/pages/newPro/check/checkNum",
		name: 'checkNum',
		meta: {
			title: '无单入库',
		},
	},
	{
		path: "/pages/newPro/check/checkNum_order",
		name: 'checkNum_order',
		meta: {
			title: '到货审核（有单）',
		},
	},


	{
		path: "/pages/newPro/check/checkNum_detail",
		name: 'checkNum_detail',
		meta: {
			title: '到货审核详情',
		},
	},
	{
		path: "/pages/newPro/check/checkNumLineUp",
		name: 'checkNumLineUp',
		meta: {
			title: '到货审核（排队）',
		},
	},
	{
		path: "/pages/newPro/check/checkNumLineUpDetail",
		name: 'checkNumLineUpDetail',
		meta: {
			title: '到货审核详情（排队）',
		},
	},
	{
		path: "/pages/newPro/tally/doubleTally",
		name: 'doubleTally',
		meta: {
			title: '重复理货',
		},
	},
	{
		path: "/pages/newPro/tally/doubleTally_detail",
		name: 'doubleTally_detail',
		meta: {
			title: '重复理货（详情）',
		},
	},
	{
		path: "/pages/newPro/tally/tallyLineUp",
		name: 'tallyLineUp',
		meta: {
			title: '理货（排队）',
		},
	},
	{
		path: "/pages/newPro/tally/tallyLineUpDetail",
		name: 'tallyLineUpDetail',
		meta: {
			title: '理货（排队）',
		},
	},
	{
		path: "/pages/newPro/tally/tally",
		name: 'tally',
		meta: {
			title: '理货',
		},
	},
	{
		path: "/pages/newPro/tally/tally_detail",
		name: 'tally_detail',
		meta: {
			title: '理货详情',
		},
	},
	{
		path: "/pages/newPro/qualityTest/qualityTest",
		name: 'qualityTest',
		meta: {
			title: '质检',
		},
	},
	{
		path: "/pages/newPro/qualityTest/qualityDetail",
		name: 'qualityDetail',
		meta: {
			title: '质检详情',
		},
	},
	{
		path: "/pages/newPro/rising/rising",
		name: 'rising',
		meta: {
			title: '上架',
		},
	},
	{
		path: "/pages/newPro/rising/rising2",
		name: 'rising',
		meta: {
			title: '上架详情',
		},
	},
	{
		path: "/pages/newPro/rising/risingDetail",
		name: 'risingDetail',
		meta: {
			title: '上架托盘详情',
		},
	},
	{
		path: "/pages/newPro/putAway/putAway",
		name: 'putAway',
		meta: {
			title: '下架',
		},
	},
	{
		path: "/pages/newPro/putAway/putAwayDetail",
		name: 'putAwayDetail',
		meta: {
			title: '下架详情',
		},
	},
	{
		path: "/pages/newPro/sorting/sorting",
		name: 'sorting',
		meta: {
			title: '二次分拣',
		},
	},
	{
		path: "/pages/newPro/sorting/sortingDetail",
		name: 'sortingDetail',
		meta: {
			title: '分拣详情',
		},
	},
	{
		path: "/pages/newPro/packing/packing",
		name: 'packing',
		meta: {
			title: '打包-复核',
		},
	},
	{
		path: "/pages/newPro/packing/packingDetail",
		name: 'packingDetail',
		meta: {
			title: '打包详情',
		},
	},
	{
		path: "/pages/newPro/weighting/weighting",
		name: 'weighting',
		meta: {
			title: '称重',
		},
	},
	{
		path: "/pages/newPro/bagging/bagging",
		name: 'bagging',
		meta: {
			title: '装袋',
		},
	},
	{
		path: "/pages/newPro/outing/outing",
		name: 'outing',
		meta: {
			title: '出库',
		},
	},
	{
		path: "/pages/newPro/outing/outingDetail",
		name: 'outingDetail',
		meta: {
			title: '出库详情',
		},
	},
	{
		path: "/pages/newPro/checking/checking",
		name: 'checking',
		meta: {
			title: '盘点',
		},
	},
	{
		path: "/pages/newPro/moving/moving",
		name: 'moving',
		meta: {
			title: '转移-理货',
		},
	},
	{
		path: "/pages/newPro/moving/addMovingTask",
		name: 'addMovingTask',
		meta: {
			title: '新建移库任务',
		},
	},
	{
		path: "/pages/newPro/moving/movingDetail",
		name: 'movingDetail',
		meta: {
			title: '移库详情',
		},
	},
	{
		path: "/pages/newPro/valueAddService/valueAddService",
		name: 'valueAddService',
		meta: {
			title: '增值服务',
		},
	},
	{
		path: "/pages/newPro/valueAddService/valueAdd_detail",
		name: 'valueAdd_detail',
		meta: {
			title: '增值服务详情',
		},
	},
	{
		path: "/pages/newPro/valueAddService/ServiceAdd",
		name: 'ServiceAdd',
		meta: {
			title: '增值服务添加',
		},
	},
	{
		path: "/pages/newPro/valueAddService/ServiceSearch",
		name: 'ServiceSearch',
		meta: {
			title: '选择页面',
		},
	},
	{
		path: "/pages/newPro/stockInquiry/stockInquiry",
		name: 'stockInquiry',
		meta: {
			title: '库存查询',
		},
	},
	{
		path: "/pages/newPro/reportAbnormal/reportAbnormal",
		name: 'reportAbnormal',
		meta: {
			title: '异常上报',
		},
	},
	{
		path: "/pages/newPro/createBox/createBox",
		name: 'createBox',
		meta: {
			title: '组箱',
		},
	},
	{
		path: '/pages/user/people',
		name: 'people',
		meta: {
			title: '个人中心',
		},
	},
	{
		path: '/pages/user/userdetail',
		name: 'userdetail',
		meta: {
			title: '个人详情',
		},
	},
	{
		path: '/pages/taskgroup/my/yikuList',
		name: 'yikuList',
		meta: {
			title: '移库任务(散托)',
		},
	},
	{
		path: '/pages/taskgroup/my/yikuListZT',
		name: 'yikuList',
		meta: {
			title: '移库任务(整托)',
		},
	},
	{
		path: '/pages/taskgroup/abnormalcondition/abnormalcondition',
		name: 'abnormalcondition',
		meta: {
			title: '异常登记',
		},
	},
	{
		path: '/pages/print/myprint1',
		name: 'myprint1',
		meta: {
			title: '打印',
		},
	},
	{
		path: '/pages/print/myprint3',
		name: 'myprint3',
		meta: {
			title: '打印',
		},
	},
	{
		path: '/pages/print/myprint4',
		name: 'myprint3',
		meta: {
			title: '打印',
		},
	},
	{
		path: '/pages/print/bluetoothPrint',
		name: 'bluetoothPrint',
		meta: {
			title: '蓝牙打印',
		},
	},
	{
		path: '/pages/taskgroup/onlinetask/onlinetaskfour1',
		name: 'onlinetaskfour1',
		meta: {
			title: '上线任务详情',
		},
	},
	{
		path: '/pages/user/useredit',
		name: 'useredit',
		meta: {
			title: '个人编辑',
		},
	},
	{
		path: '/pages/user/userexit',
		name: 'userexit',
		meta: {
			title: '退出',
		},
	},
	{
		path: '/pages/common/exit',
		name: 'exit',
		meta: {
			title: '退出',
		},
	},
	{
		path: '/pages/common/success',
		name: 'success',
		meta: {
			title: 'success',
		},
	},
	{
		path: '/pages/annotation/annotationList',
		name: 'annotationList',
		meta: {
			title: '通知公告',
		},
	},
	{
		path: '/pages/annotation/annotationDetail',
		name: 'annotationDetail',
		meta: {
			title: '通知详情',
		},
	},
	{
		path: '/pages/taskgroup/receive/index',
		name: 'index2',
		meta: {
			title: '主页',
		},
	},
	{

		path: "/pages/taskgroup/receive/firstep",
		name: 'firstep',
		meta: {
			title: '收货任务',
		},
	},
	{

		path: "/pages/taskgroup/receive/secstep",
		name: 'secstep',
		meta: {
			title: '收货任务',
		},
	},
	{

		path: "/pages/taskgroup/receive/thirstep",
		name: 'thirstep',
		meta: {
			title: '收货任务',
		},
	},
	{

		path: "/pages/taskgroup/receive/fourstep",
		name: 'fourstep',
		meta: {
			title: '收货任务',
		},
	},
	{

		path: "/pages/taskgroup/receive/receiveabnormal",
		name: 'receiveabnormal',
		meta: {
			title: '异常原因',
		},
	},
	{

		path: "/pages/taskgroup/receivetwo/deliveryfir",
		name: 'deliveryfir',
		meta: {
			title: '归位任务',
		},
	},
	{

		path: "/pages/taskgroup/receivetwo/deliverysec",
		name: 'deliverysec',
		meta: {
			title: '收货任务',
		},
	},
	{

		path: "/pages/taskgroup/receivetwo/receivetwoabnormal",
		name: 'receivetwoabnormal',
		meta: {
			title: '收货任务',
		},
	},
	{

		path: "/pages/taskgroup/checktask/fullcheck",
		name: 'fullcheck',
		meta: {
			title: '检验任务',
		},
	},
	{

		path: "/pages/taskgroup/checktask/allcheck",
		name: 'allcheck',
		meta: {
			title: '检验任务',
		},
	},
	{

		path: "/pages/taskgroup/checktask/allcheckfir",
		name: 'allcheckfir',
		meta: {
			title: '检验任务',
		},
	},
	{

		path: "/pages/taskgroup/checktask/allchecksec",
		name: 'allchecksec',
		meta: {
			title: '检验任务',
		},
	},
	{

		path: "/pages/taskgroup/checktask/spotcheck",
		name: 'spotcheck',
		meta: {
			title: '检验任务',
		},
	},
	{

		path: "/pages/taskgroup/checktask/spotcheckfir",
		name: 'spotchecfir',
		meta: {
			title: '检验任务',
		},
	},
	{

		path: "/pages/taskgroup/checktask/spotchecksec",
		name: 'spotchecsec',
		meta: {
			title: '检验任务',
		},
	},
	{

		path: "/pages/taskgroup/checktask/spotcheckthir",
		name: 'spotchecthir',
		meta: {
			title: '检验任务',
		},
	},
	{

		path: "/pages/taskgroup/checktask/sendcheck",
		name: 'sendcheck',
		meta: {
			title: '检验任务',
		},
	},
	{

		path: "/pages/taskgroup/checktask/sendcheckfir",
		name: 'sendcheckfir',
		meta: {
			title: '检验任务',
		},
	},
	{

		path: "/pages/taskgroup/checktask/sendchecksec",
		name: 'sendchecksec',
		meta: {
			title: '检验任务',
		},
	},
	{

		path: "/pages/taskgroup/checktask/sendcheckthir",
		name: 'sendcheckthir',
		meta: {
			title: '检验任务',
		},
	},
	// 没有用上
	{

		path: "/pages/taskgroup/checktask/checkchoice",
		name: 'checkchoice',
		meta: {
			title: '是否继续检验',
		},
	},
	{

		path: "/pages/taskgroup/shelftask/shelftaskfir",
		name: 'shelftaskfir',
		meta: {
			title: '上架任务',
		},
	},
	{

		path: "/pages/taskgroup/shelftask/shelftasksec",
		name: 'shelftasksec',
		meta: {
			title: '上架任务',
		},
	},
	{
		path: "/pages/taskgroup/shelftask/shelftaskthir",
		name: 'shelftaskthir',
		meta: {
			title: '上架任务',
		},
	},
	{
		path: "/pages/taskgroup/shelftask/shelfabnormal",
		name: 'shelfabnormal',
		meta: {
			title: '上架任务',
		},
	},
	{
		path: "/pages/taskgroup/issuetask/issuetaskfir",
		name: 'issuetaskfir',
		meta: {
			title: '发料任务',
		},
	},
	{
		path: "/pages/taskgroup/issuetask/issuetasksec",
		name: 'issuetasksec',
		meta: {
			title: '发料任务',
		},
	},
	{
		path: "/pages/taskgroup/issuetask/issuetaskthir",
		name: 'issuetaskthir',
		meta: {
			title: '发料任务',
		},
	},
	{
		path: "/pages/taskgroup/issuetask/issuetaskfour",
		name: 'issuetaskfour',
		meta: {
			title: '发料任务',
		},
	},
	{
		path: "/pages/taskgroup/issuetask/issuetaskfif",
		name: 'issuetaskfif',
		meta: {
			title: '发料任务',
		},
	},
	{
		path: "/pages/taskgroup/issuetask/issuetasksix",
		name: 'issuetasksix',
		meta: {
			title: '发料任务',
		},
	},
	{
		path: "/pages/taskgroup/issuetask/issuetaskseven",
		name: 'issuetaskseven',
		meta: {
			title: '发料任务',
		},
	},
	{
		path: "/pages/taskgroup/issuetask/issuetaskeight",
		name: 'issuetaskeight',
		meta: {
			title: '发料任务',
		},
	},
	{
		path: "/pages/taskgroup/issuetask/issuetasknin",
		name: 'issuetasknin',
		meta: {
			title: '发料任务',
		},
	},
	{
		path: "/pages/taskgroup/issuetask/issuetaskten",
		name: 'issuetaskten',
		meta: {
			title: '发料任务',
		},
	},
	{
		path: "/pages/taskgroup/issuetask/issuetaskele",
		name: 'issuetaskele',
		meta: {
			title: '发料任务',
		},
	},
	{
		path: "/pages/taskgroup/issuetask/collecttask",
		name: 'collecttask',
		meta: {
			title: '领用任务',
		},
	},
	{
		path: "/pages/taskgroup/my/binbind",
		name: 'binbind',
		meta: {
			title: '仓位绑定',
		},
	},
	{
		path: "/pages/taskgroup/issuetask/issueabnormal",
		name: 'issueabnormal',
		meta: {
			title: '异常原因',
		},
	},
	{
		path: "/pages/taskgroup/turnpacktask/turnpackfir",
		name: 'turnpackfir',
		meta: {
			title: '翻包任务',
		},
	},
	{
		path: "/pages/taskgroup/turnpacktask/turnpacksec",
		name: 'turnpacksec',
		meta: {
			title: '翻包任务',
		},
	},
	{
		path: "/pages/taskgroup/turnpacktask/turnpackthir",
		name: 'turnpackthir',
		meta: {
			title: '翻包任务',
		},
	},
	{
		path: "/pages/taskgroup/turnpacktask/turnpackfour",
		name: 'turnpackfour',
		meta: {
			title: '翻包任务',
		},
	},
	{
		path: "/pages/taskgroup/turnpacktask/turnpackfif",
		name: 'turnpackfif',
		meta: {
			title: '翻包任务',
		},
	},
	{
		path: "/pages/taskgroup/turnpacktask/turnpacksix",
		name: 'turnpacksix',
		meta: {
			title: '翻包任务',
		},
	},
	{
		path: "/pages/taskgroup/turnpacktask/turnpackseven",
		name: 'turnpackseven',
		meta: {
			title: '翻包任务',
		},
	},
	{
		path: "/pages/taskgroup/turnpacktask/turnabnormal",
		name: 'turnabnormal',
		meta: {
			title: '异常原因',
		},
	},
	{
		path: "/pages/taskgroup/settask/settaskfir",
		name: 'settaskfir',
		meta: {
			title: '集配任务',
		},
	},
	{
		path: "/pages/taskgroup/settask/settasksec",
		name: 'settasksec',
		meta: {
			title: '集配任务',
		},
	},
	{
		path: "/pages/taskgroup/settask/settaskthir",
		name: 'settaskthir',
		meta: {
			title: '集配任务',
		},
	},
	{
		path: "/pages/taskgroup/settask/settaskfour",
		name: 'settaskfour',
		meta: {
			title: '集配任务',
		},
	},
	{
		path: "/pages/taskgroup/settask/settaskfif",
		name: 'settaskfif',
		meta: {
			title: '集配任务',
		},
	},
	{
		path: "/pages/taskgroup/settask/setabnormal",
		name: 'setabnormal',
		meta: {
			title: '异常原因',
		},
	},
	{
		path: "/pages/taskgroup/onlinetask/onlinetaskfir",
		name: 'onlinetaskfir',
		meta: {
			title: '上线任务',
		},
	},
	{
		path: "/pages/taskgroup/onlinetask/onlinetasksec",
		name: 'onlinetasksec',
		meta: {
			title: '上线任务',
		},
	},
	{
		path: "/pages/taskgroup/onlinetask/onlinetaskthir",
		name: 'onlinetaskthir',
		meta: {
			title: '上线任务',
		},
	},
	{
		path: "/pages/taskgroup/onlinetask/onlinetaskfour",
		name: 'onlinetaskfour',
		meta: {
			title: '上线任务',
		},
	},
	{
		path: "/pages/taskgroup/onlinetask/onlinetasktl",
		name: 'onlinetasktl',
		meta: {
			title: 'SPS投料',
		},
	},
	{
		path: "/pages/taskgroup/onlinetask/onlineabnormal",
		name: 'onlineabnormal',
		meta: {
			title: '异常原因',
		},
	},
	{
		path: "/pages/taskgroup/counttask/counttaskfir",
		name: 'counttaskfir',
		meta: {
			title: '盘点任务',
		},
	},
	{
		path: "/pages/taskgroup/my/receiving",
		name: 'receiving',
		meta: {
			title: '交接单',
		},
	},
	{
		path: "/pages/taskgroup/counttask/counttasksec",
		name: 'counttasksec',
		meta: {
			title: '盘点任务',
		},
	},
	{
		path: "/pages/taskgroup/counttask/counttasklisted",
		name: 'counttasklisted',
		meta: {
			title: '盘点任务',
		},
	},
	{
		path: "/pages/taskgroup/counttask/counttaskblinddisk",
		name: 'counttaskblinddisk',
		meta: {
			title: '盘点任务',
		},
	},
	{
		path: "/pages/taskgroup/counttask/counttaskdynamiccheck",
		name: 'counttaskdynamiccheck',
		meta: {
			title: '盘点任务',
		},
	},
	{
		path: "/pages/taskgroup/counttask/counttaskstaticcheck",
		name: 'counttaskstaticcheck',
		meta: {
			title: '盘点任务',
		},
	},
	{
		path: "/pages/taskgroup/counttask/countabnormal",
		name: 'countabnormal',
		meta: {
			title: '异常原因',
		},
	},
	{
		path: "/pages/taskgroup/movetask/movetaskfir",
		name: 'movetaskfir',
		meta: {
			title: '移库任务',
		},
	},
	{
		path: "/pages/taskgroup/movetask/movetasksec",
		name: 'movetasksec',
		meta: {
			title: '移库任务',
		},
	},
	{
		path: "/pages/taskgroup/movetask/movetaskthir",
		name: 'movetaskthir',
		meta: {
			title: '移库任务',
		},
	},
	{
		path: "/pages/taskgroup/movetask/movetaskfour",
		name: 'movetaskfour',
		meta: {
			title: '移库任务',
		},
	},

	{
		path: "/pages/taskgroup/movetask/movetaskfif",
		name: 'movetaskfif',
		meta: {
			title: '移库任务',
		},
	},
	{
		path: "/pages/taskgroup/movetask/movetasksix",
		name: 'movetasksix',
		meta: {
			title: '移库任务',
		},
	},
	{
		path: "/pages/taskgroup/movetask/moveabnormal",
		name: 'moveabnormal',
		meta: {
			title: '异常原因',
		},
	},
	{
		path: "/pages/taskgroup/reversetask/reversetaskfir",
		name: 'reversetaskfir',
		meta: {
			title: '逆向任务',
		},
	},
	{
		path: "/pages/taskgroup/reversetask/reversetasksec",
		name: 'reversetasksec',
		meta: {
			title: '逆向任务',
		},
	},
	{
		path: "/pages/taskgroup/reversetask/reversetaskthir",
		name: 'reversetaskthir',
		meta: {
			title: '逆向任务',
		},
	},
	{
		path: "/pages/taskgroup/reversetask/reversetaskfour",
		name: 'reversetaskfour',
		meta: {
			title: '逆向任务',
		},
	},
	{
		path: "/pages/taskgroup/reversetask/reversetaskfif",
		name: 'reversetaskfif',
		meta: {
			title: '逆向任务',
		},
	},
	{
		path: "/pages/taskgroup/reversetask/reversetasksix",
		name: 'reversetasksix',
		meta: {
			title: '逆向任务',
		},
	},
	{
		path: "/pages/taskgroup/reversetask/reversetaskseven",
		name: 'reversetaskseven',
		meta: {
			title: '逆向任务',
		},
	},
	{
		path: "/pages/taskgroup/reversetask/reverseabnormal",
		name: 'reverseabnormal',
		meta: {
			title: '异常原因',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpacktaskfir",
		name: 'subpacktaskfir',
		meta: {
			title: '分装任务',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpacktasksec",
		name: 'subpacktasksec',
		meta: {
			title: '分装任务',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpacktaskthir",
		name: 'subpacktaskthir',
		meta: {
			title: '分装任务',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpacktaskfour",
		name: 'subpacktaskfour',
		meta: {
			title: '分装任务',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpacktaskfif",
		name: 'subpacktaskfif',
		meta: {
			title: '分装任务',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpacktasksix",
		name: 'subpacktasksix',
		meta: {
			title: '分装任务',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpackofflinefir",
		name: 'subpackofflinefir',
		meta: {
			title: '分装任务',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpackofflinesec",
		name: 'subpackofflinesec',
		meta: {
			title: '分装任务',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpackofflinethir",
		name: 'subpackofflinethir',
		meta: {
			title: '分装任务',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpackofflinefour",
		name: 'subpackofflinefour',
		meta: {
			title: '分装任务',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpackdeliveryfir",
		name: 'subpackdeliveryfir',
		meta: {
			title: '分装任务',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpackdeliverysec",
		name: 'subpackdeliverysec',
		meta: {
			title: '分装任务',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpackdeliverythir",
		name: 'subpackdeliverythir',
		meta: {
			title: '分装任务',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpackdeliveryfour",
		name: 'subpackdeliveryfour',
		meta: {
			title: '分装任务',
		},
	},
	{
		path: "/pages/taskgroup/subpacktask/subpackabnormal",
		name: 'subpackabnormal',
		meta: {
			title: '异常原因',
		},
	},
	{
		path: "/pages/taskgroup/audittask/auditlist",
		name: 'auditlist',
		meta: {
			title: '稽核任务',
		},
	},
	{
		path: "/pages/taskgroup/audittask/auditfir",
		name: 'auditfir',
		meta: {
			title: '稽核任务',
		},
	},
	{
		path: "/pages/taskgroup/audittask/auditsec",
		name: 'auditsec',
		meta: {
			title: '稽核任务',
		},
	},
	{
		path: "/pages/taskgroup/containeremptytask/emptytaskfir",
		name: 'emptytaskfir',
		meta: {
			title: '盛具回空任务',
		},
	},
	{
		path: "/pages/taskgroup/containeremptytask/emptytasksec",
		name: 'emptytasksec',
		meta: {
			title: '盛具回空任务',
		},
	},
	{
		path: "/pages/taskgroup/containeremptytask/emptytaskthir",
		name: 'emptytaskthir',
		meta: {
			title: '盛具回空任务',
		},
	},
	{
		path: "/pages/taskgroup/containeremptytask/emptytaskfour",
		name: 'emptytaskfour',
		meta: {
			title: '盛具回空任务',
		},
	},
	{
		path: "/pages/taskgroup/repairtask/repairlist",
		name: 'repairlist',
		meta: {
			title: '设备维修任务',
		},
	},
	{
		path: "/pages/taskgroup/repairtask/chooseRepair",
		name: 'chooseRepair',
		meta: {
			title: '选择维修设备',
		},
	},
	{
		path: "/pages/taskgroup/repairtask/repairtaskfir",
		name: 'repairtaskfir',
		meta: {
			title: '设备维修任务',
		},
	},
	{
		path: "/pages/taskgroup/repairtask/repairtasksec",
		name: 'repairtasksec',
		meta: {
			title: '设备维修任务',
		},
	},
	{
		path: "/pages/taskgroup/repairtask/repairtaskthir",
		name: 'repairtaskthir',
		meta: {
			title: '设备维修任务',
		},
	},
	{
		path: "/pages/taskgroup/my/center",
		name: 'center',
		meta: {
			title: '我的',
		},
	},
	{
		path: "/pages/taskgroup/my/buildtask1",
		name: 'buildtask1',
		meta: {
			title: '新建领用任务',
		},
	},
	{
		path: "/pages/taskgroup/my/buildtask",
		name: 'buildtask',
		meta: {
			title: '新建领料任务',
		},
	},
	{
		path: "/pages/taskgroup/my/materialInfo",
		name: 'materialInfo',
		meta: {
			title: '新建领用任务',
		},
	},
	{
		path: "/pages/taskgroup/my/materialInfo1",
		name: 'materialInfo1',
		meta: {
			title: '新建领用任务',
		},
	},
	{
		path: "/pages/taskgroup/my/buildtaskfir",
		name: 'buildtaskfir',
		meta: {
			title: '新建领用任务',
		},
	},
	{
		path: "/pages/taskgroup/my/buildtasksec",
		name: 'buildtasksec',
		meta: {
			title: '新建领用任务',
		},
	},
	{
		path: "/pages/taskgroup/my/buildtaskthir",
		name: 'buildtaskthir',
		meta: {
			title: '新建领用任务',
		},
	},
	{
		path: "/pages/taskgroup/my/buildtaskfour",
		name: 'buildtaskfour',
		meta: {
			title: '新建领用任务',
		},
	},
	{
		path: "/pages/taskgroup/my/taskrecord",
		name: 'taskrecord',
		meta: {
			title: '领用任务记录',
		},
	},
	{
		path: "/pages/taskgroup/my/scanLogComm",
		name: 'scanLogComm',
		meta: {
			title: '硬件扫描',
		},
	},
	{
		path: "/pages/taskgroup/my/offlinescan",
		name: 'offlinescan',
		meta: {
			title: '下线扫描',
		},
	},
	{
		path: "/pages/taskgroup/my/offlinescan1",
		name: 'offlinescan',
		meta: {
			title: '分装下线扫描',
		},
	},
	{
		path: "/pages/taskgroup/my/offlinescan3",
		name: 'offlinescan',
		meta: {
			title: '子件扫描页面',
		},
	},
	{
		path: "/pages/taskgroup/my/offlinescan2",
		name: 'offlinescan2',
		meta: {
			title: '绑定VIN',
		},
	},
	{
		path: "/pages/taskgroup/my/offlinescan4",
		name: 'offlinescan4',
		meta: {
			title: 'agv进站',
		},
	},
	// {
	// 	path: "/pages/taskgroup/my/stackcheck",
	// 	name: 'stackcheck',
	// 	meta: {
	// 		title: '库存查询',
	// 	},
	// },
	{
		path: "/pages/taskgroup/my/afterscan",
		name: 'afterscan',
		meta: {
			title: '库存查询',
		},
	},
	{
		path: "/pages/taskgroup/my/sevenrecords",
		name: 'sevenrecords',
		meta: {
			title: '历史记录',
		},
	},

	// {
	// 	path: "/pages/taskgroup/my/scancode",
	// 	name: 'scancode',
	// 	meta: {
	// 		title: '物料查询',
	// 	},
	// },
	{
		path: "/pages/taskgroup/my/materialcodecheck",
		name: 'materialcodecheck',
		meta: {
			title: '物料查询',
		},
	},
	{
		path: "/pages/taskgroup/my/materialcodeabnormal",
		name: 'materialcodeabnormal',
		meta: {
			title: '物料查询',
		},
	},
	{
		path: "/pages/taskgroup/my/dailyperformance",
		name: 'dailyperformance',
		meta: {
			title: '我的绩效',
		},
	},
	{
		path: "/pages/taskgroup/autotransfertask/autotransfersca",
		name: 'autotransfersca',
		meta: {
			title: '自主移库',
		},
	},
	{
		path: "/pages/taskgroup/autotransfertask/transfernumsca",
		name: 'transfernumsca',
		meta: {
			title: '自主移库',
		},
	},
	{
		path: "/pages/taskgroup/autotransfertask/scanpalletsca",
		name: 'scanlopalletsca',
		meta: {
			title: '自主移库',
		},
	},
	{
		path: "/pages/taskgroup/autotransfertask/scanlocationsca",
		name: 'scanlocationsca',
		meta: {
			title: '自主移库',
		},
	},
	{
		path: "/pages/taskgroup/autotransfertask/autotransferwho",
		name: 'autotransferwho',
		meta: {
			title: '自主移库',
		},
	},
	{
		path: "/pages/taskgroup/autotransfertask/autotransferwho1",
		name: 'autotransferwho',
		meta: {
			title: '自主移库',
		},
	},
	{
		path: "/pages/taskgroup/autotransfertask/transfernumwho",
		name: 'transfernumwho',
		meta: {
			title: '自主移库',
		},
	},
	{
		path: "/pages/taskgroup/autotransfertask/scanlocationwho",
		name: 'scanlocationwho',
		meta: {
			title: '自主移库',
		},
	},
	{
		path: "/pages/taskgroup/my/alltaskrecord",
		name: 'completetask',
		meta: {
			title: '已完成任务',
		},
	},
	{
		path: "/pages/taskgroup/my/alltaskrecord",
		name: 'completetask',
		meta: {
			title: '已完成任务',
		},
	},
	{
		path: "/pages/taskgroup/my/macrecordlist",
		name: 'macrecordlist',
		meta: {
			title: '设备点检',
		},
	},
	{
		path: "/pages/taskgroup/my/maccheckfir",
		name: 'maccheckfir',
		meta: {
			title: '设备点检',
		},
	},
	{
		path: "/pages/taskgroup/my/macchecksec",
		name: 'macchecksec',
		meta: {
			title: '设备点检',
		},
	},
	{
		path: "/pages/taskgroup/my/maccheckthir",
		name: 'maccheckthir',
		meta: {
			title: '设备点检',
		},
	},
	{
		path: "/pages/taskgroup/my/containerEmpty",
		name: 'containerEmpty',
		meta: {
			title: '盛具任务',
		},
	},
	{
		path: "/pages/taskgroup/my/busiWorkList",
		name: 'busiWorkList',
		meta: {
			title: '加工任务',
		},
	},
	{
		path: "/pages/taskgroup/my/taskImHis",
		name: 'taskImHis',
		meta: {
			title: '历史任务',
		},
	},
	{
		path: "/pages/newPro/mine/mine",
		name: 'mine',
		meta: {
			title: '我的',
		},
	},
	{
		path: "/pages/newPro/mine/setting",
		name: 'setting',
		meta: {
			title: '设置',
		},
	},
	{
		path: "/pages/newPro/mine/setProperty",
		name: 'setProperty',
		meta: {
			title: '修改信息',
		},
	},
	{
		path: "/pages/newPro/message/message",
		name: 'message',
		meta: {
			title: '消息',
		},
	},
	{
		path: "/pages/newPro/message/mesDet",
		name: 'mesDet',
		meta: {
			title: '消息详情',
		},
	}, {
		path: "/pages/newPro/linkman/linkman",
		name: 'linkman',
		meta: {
			title: '通讯录',
		},
	}, {
		path: "/pages/newPro/linkman/memberDet",
		name: 'memberDet',
		meta: {
			title: '人员详情',
		},
	},
	{
		path: "/pages/newPro/battledore/battledore",
		name: 'battledore',
		meta: {
			title: '2B打板',
		},
	}, {
		path: "/pages/newPro/battledore/battledoreXq",
		name: 'battledoreXq',
		meta: {
			title: '打板详情',
		},
	},
	{
		path: "/pages/lw/freeze/freezing",
		name: 'freezing',
		meta: {
			title: '冻结',
		},
	},
	{
		path: "/pages/lw/freeze/unfreeze",
		name: 'freezing',
		meta: {
			title: '解冻',
		},
	},
	{
		path: "/pages/lw/freeze/generallw",
		name: 'generallw',
		meta: {
			title: '通用',
		},
	},
	{
		path: "/pages/lw/freeze/SelectPrintData",
		name: 'SelectPrintData',
		meta: {
			title: '选择打样数据',
		},
	},
	{
		path: "/pages/lw/freeze/SelectPrintData2",
		name: 'SelectPrintData2',
		meta: {
			title: '选择打样数据',
		},
	},
	{
		path: "/pages/lw/freeze/generallw1",
		name: 'generallw1',
		meta: {
			title: '通用',
		},
	},
	{
		path: "/pages/lw/generallw2",
		name: 'generallw2',
		meta: {
			title: '通用',
		},
	},
	{
		path: "/pages/lw/touliao",
		name: 'touliao',
		meta: {
			title: '投料',
		},
	},
	{
		path: "/pages/lw/generallw3",
		name: 'generallw3',
		meta: {
			title: '下架',
		},
	},
	{
		path: "/pages/lw/freeze/generallw4",
		name: 'generallw4',
		meta: {
			title: '未完成任务查询',
		},
	},
	{
		path: "/pages/lw/generallw5",
		name: 'generallw5',
		meta: {
			title: '桌面拆包',
		},
	},
	{
		path: "/pages/lw/zzpd",
		name: 'zzpd',
		meta: {
			title: '自主盘点',
		},
	},
	{
		path: "/pages/lw/production",
		name: 'production',
		meta: {
			title: '生产',
		},
	},
	{
		path: "/pages/lw/productioncj",
		name: 'productioncj',
		meta: {
			title: ' 拆解',
		},
	},
	{
		path: "/pages/lw/production2",
		name: 'production2',
		meta: {
			title: '便携装箱',
		},
	},
	{
		path: "/pages/lw/reportWorkOrder",
		name: 'reportWorkOrder',
		meta: {
			title: '报工',
		},
	},
	{
		path: "/pages/home/videoPlay",
		name: 'videoPlay',
		meta: {
			title: '播放视频',
		},
	},
	// SXMD菜单
	{
		path: "/pages/SXMD/income/FAincome",
		name: 'FAincome',
		meta: {
			title: 'FA收货',
		},
	},
	{
		path: "/pages/SXMD/income/income",
		name: 'income',
		meta: {
			title: '车载/PWD收货',
		},
	},
	{
		path: "/pages/SXMD/income/putIn",
		name: 'putIn',
		meta: {
			title: '车载/PWD入库',
		},
	},
	{
		path: "/pages/SXMD/putOn/putOn",
		name: 'putOn',
		meta: {
			title: '上架',
		},
	},
	{
		path: "/pages/SXMD/putOff/putOff",
		name: 'putOff',
		meta: {
			title: '下架',
		},
	},
	{
		path: "/pages/SXMD/putOff/putOffDetail",
		name: 'weigh',
		meta: {
			title: '下架详情',
		},
	},
	{
		path: "/pages/SXMD/truckLoading/truckLoading",
		name: 'truckLoading',
		meta: {
			title: '装车',
		},
	},
	{
		path: "/pages/SXMD/truckLoading/truckLoadingDetails",
		name: 'truckLoadingDetails',
		meta: {
			title: '装车详情',
		},
	},
	{
		path: "/pages/SXMD/tallying/tallying",
		name: 'tallying',
		meta: {
			title: '装车详情',
		},
	},
	{
		path: "/pages/SXMD/bale/bale",
		name: 'bale',
		meta: {
			title: '捆包',
		},
	},
	{
		path: "/pages/SXMD/weigh/weigh",
		name: 'weigh',
		meta: {
			title: '称重',
		},
	},
	{
		path: "/pages/SXMD/reverse/CancelTruckLoading",
		name: 'CancelTruckLoading',
		meta: {
			title: '称重',
		},
	},
	{
		path: "/pages/SXMD/reverse/CancelBale",
		name: 'CancelBale',
		meta: {
			title: '捆包解捆',
		},
	},
	{
		path: "/pages/SXMD/reverse/PutOffGoBack",
		name: 'PutOffGoBack',
		meta: {
			title: '下架退回-组托',
		},
	},
	{
		path: "/pages/SXMD/reverse/GoBackPutIn",
		name: 'PutOffGoBack',
		meta: {
			title: '下架退回',
		},
	},
	{
		path: "/pages/SXMD/weigh/transfer",
		name: 'transfer',
		meta: {
			title: '库位属性转移',
		},
	},
	{
		path: "/pages/SXMD/weigh/transfer2",
		name: 'transfer2',
		meta: {
			title: '实物转移',
		},
	},
	{
		path: "/pages/SXMD/weigh/transfer3",
		name: 'transfer3',
		meta: {
			title: '序列号转仓',
		},
	},
	{
		path: "/pages/SXMD/checking/checking",
		name: 'transfer',
		meta: {
			title: '盘点',
		},
	},
	{
		path: "/pages/SXMD/weigh/packingPutIn",
		name: 'packingPutIn',
		meta: {
			title: '包材收货',
		},
	},
	{
		path: "/pages/SXMD/weigh/shippingMark",
		name: 'shippingMark',
		meta: {
			title: '打印唛头',
		},
	},
	{
		path: "/pages/SXMD/weigh/shippingMark2",
		name: 'shippingMark',
		meta: {
			title: '唛头未打印',
		},
	},
	{
		path: "/pages/SXMD/weigh/chabandayin",
		name: 'chabandayin',
		meta: {
			title: '打印叉板',
		},
	},
	{
		path: "/pages/SXMD/income/RKjiekun",
		name: 'RKjiekun',
		meta: {
			title: '入库退回解困',
		},
	},
	{
		path: "/pages/newPro/NBPutOff/NBPutOff",
		name: 'NBPutOff',
		meta: {
			title: 'NB下架',
		},
	},
	{
		path: "/pages/SXMD/SerialNumberPutIn/SerialNumberPutIn",
		name: 'SerialNumberPutIn',
		meta: {
			title: '序列号收货',
		},
	},
	{
		path: "/pages/SXMD/weigh/RCFangdai",
		name: 'RCFangdai',
		meta: {
			title: '日产防呆',
		},
	},
	{
		path: "/pages/SXMD/weigh/xuliehaofenxiang",
		name: 'xuliehaofenxiang',
		meta: {
			title: '序列号分箱',
		},
	},
	{
		path: "/pages/SXMD/weigh/QCKC",
		name: 'QCKC',
		meta: {
			title: '产业期初入库',
		},
	},
	{
		path: "/pages/SXMD/income/putInDetail",
		name: 'putInDetail',
		meta: {
			title: '入库详情',
		},
	},
	{
		path: "/pages/accordCheck/accordCheck",
		name: 'putInDetail',
		meta: {
			title: '自主盘点',
		},
	}
]
export default routes
