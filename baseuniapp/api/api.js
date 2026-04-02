import {
	http
} from '@/common/service/service.js'
import configService from '@/common/service/config.service.js';
const apiService = {

	/**
	 * 登录
	 */
	login(params) {
		return http.post('/sys/mLogin', params)
	},
	/**
	 * 手机号码登录
	 */
	phoneNoLogin(params) {
		return http.post('/sys/phoneLogin', params);
	},
	/**
	 * 退出
	 */
	logout(params) {
		return http.post('/sys/logout', params);
	},
	/**
	 * getAction
	 */
	getAction(params) {
		return http.get('/base/pdaGapi/getList', params);
	},
	getTaskByStackNo(params) {
		return http.get('/base/pdaGapi/getTaskImByStackNo', params);
	},
	checkByStackNo(params) {
		return http.get('/base/pdaGapi/checkByStackNo', params);
	},
	
	checkByStackNoOrSave(params) {
		return http.get('/base/pdaGapi/checkByStackNoOrSave', params);
	},
	checkByStackNoRepetition(params) {
		return http.get('/base/pdaGapi/checkByStackNoRepetition', params);
	},
	checkByTarbinNo(params) {
		return http.get('/base/pdaGapi/checkByTarbinNo', params);
	},
	
	checkByBinNo(params) {
		return http.get('/base/pdaGapi/checkByBinNo', params);
	},
	checkSupplierTrayCode(params) {
		return http.get('/base/pdaGapi/checkSupplierTrayCode', params);
	},
	getAbnormalcondition(taskType) {
		let param = {
			params: {
				taskType: taskType,
				pageSize:999
			},
		}
		return http.get('/base/baseUnnormal/list1', param);
	},
	getFbNumByTaskNo(item){
		let param = {
			params: item
		}
		return http.get('/base/pdaGapi/getFbNumByTaskNo', param);
	},
	/**
	 * getAction
	 */
	getCountAction(params) {
		return http.get('/base/pdaGapi/getCensus', params);
	},
	/**
	 * postAction
	 */
	postAction(params) {
		return http.post('/base/pdaPapi/postdata', params);
	},
	/**
	 * postAction
	 */
	postAddAbnormalcondition(params) {
		return http.post('/busi/busiUnnormal/add', params);
	},
	/**
	 * 获取文件访问路径
	 * @param avatar
	 * @param subStr
	 * @returns {*}
	 */
	getFileAccessHttpUrl(avatar, subStr) {
		if (!subStr) subStr = 'http'
		if (avatar && avatar.startsWith(subStr)) {
			return avatar;
		} else {
			return configService.staticDomainURL + "/" + avatar;
		}
	},


	getFlowList(params) {
		let param = {
			params: params
		}
		let flowList = []
		return this.getAction(param).then(res => {
			if (res.data.success) {
				let arr = res.data.result.records
				for (let i = 0; i < arr.length; i++) {
					let flow = {}
					flow.status = i == 0 ? 2 : arr[i].query04
					flow.title = arr[i].query02
					flow.desc = arr[i].query03
					flowList.push(flow)
				}
				return flowList;
			}
		})
	},
	/**
	 * 查询标签数据并返回完整的标签信息
	 * @param {Object} params - 查询参数
	 * @param {String} params.param5 - 查询条件（act_day <= param5）
	 * @returns {Promise} 返回处理后的标签数据，包含以下字段：
	 *   - supplierCode: 供应商编码
	 *   - supplierName: 供应商名称
	 *   - materialCode: 物料编码
	 *   - materialName: 物料名称
	 *   - quantity: 本托收货数量
	 *   - batchNo: 原厂批次
	 *   - imBatchNo: 生产日期
	 *   - currentDate: 收货日期（YYYY-MM-DD格式）
	 *   - operator: 收货人员
	 */
	getLabelData(params) {
		let param = {
			params: params
		}
		
		return http.get('/base/pdaGapi/getLabelData', param).then(res => {
			if (res.data.success && res.data.result) {
				const records = res.data.result.records || res.data.result;
				
				const processedData = records.map(item => {
					return {
						supplierCode: item.query01 || item.supplierCode || '',
						supplierName: item.query02 || item.supplierName || '',
						materialCode: item.query03 || item.materialCode || '',
						materialName: item.query04 || item.materialName || '',
						quantity: item.query05 || item.quantity || 0,
						batchNo: item.query06 || item.batchNo || '',
						imBatchNo: item.query07 || item.imBatchNo || '',
						currentDate: this.formatDate(item.query08 || item.currentDate || new Date()),
						operator: item.query09 || item.operator || ''
					};
				});
				
				return {
					...res.data,
					result: {
						...res.data.result,
						records: processedData
					}
				};
			}
			return res;
		}).catch(error => {
			console.error('获取标签数据失败:', error);
			throw error;
		});
	},
	
	/**
	 * 格式化日期为 YYYY-MM-DD 格式
	 * @param {Date|String} date - 日期对象或日期字符串
	 * @returns {String} 格式化后的日期字符串
	 */
	formatDate(date) {
		if (!date) return '';
		
		let dateObj;
		if (typeof date === 'string') {
			dateObj = new Date(date);
		} else if (date instanceof Date) {
			dateObj = date;
		} else {
			return '';
		}
		
		if (isNaN(dateObj.getTime())) return '';
		
		const year = dateObj.getFullYear();
		const month = String(dateObj.getMonth() + 1).padStart(2, '0');
		const day = String(dateObj.getDate()).padStart(2, '0');
		
		return `${year}-${month}-${day}`;
	},
};

export default apiService;
