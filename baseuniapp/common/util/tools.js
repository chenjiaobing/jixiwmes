/**
 * 函数节流方法
 * 在高频触发回调函数时，节流操作使回调函数在每隔一段时间定期执行一次，时间间隔内再触发，不会重新执行。
 * 核心在于让一个函数不要执行的太频繁，减少一些过快的操作。
 * @param {*} fn 是我们需要包装的事件回调
 * @param {*} wait 是每次推迟执行的等待时间
 */
export function throttle(fn, wait = 1500){
  let inThrottle, lastFn, lastTime;
  return function() {
    const context = this,
      args = arguments;
    if (!inThrottle) {
      fn.apply(context, args);
      lastTime = Date.now();
      inThrottle = true;
    } else {
      clearTimeout(lastFn);
      lastFn = setTimeout(function() {
        if (Date.now() - lastTime >= wait) {
          fn.apply(context, args);
          lastTime = Date.now();
        }
      }, Math.max(wait - (Date.now() - lastTime), 0));
    }
  };
}

/**
 * 函数防抖方法
 * 在高频触发回调函数时，防抖操作使回调函数在一定时间间隔内，再次触发会清空定时器，并重新计时；计时结束后输出一次结果。
 * 核心在于，在短时间内大量触发同一事件时，只会执行一次回调函数。避免把一次事件误认为多次。
 * @param {*} fn  是我们需要包装的事件回调
 * @param {*} delay 是每次推迟执行的等待时间
 */
export function debounce(fn, delay = 1000){
  // 定时器
  let timer = null;
  // 将debounce处理结果当作函数返回
  return function() {
    // 保留调用时的this上下文
    let context = this;
    // 保留调用时传入的参数
    let args = arguments;
    // 每次事件被触发时，都去清除之前的旧定时器
    if (timer) {
      clearTimeout(timer);
    }
    // 设立新定时器
    timer = setTimeout(function() {
      fn.apply(context, args);
    }, delay);
  };
}


/**
 * 获取页面路由方法
 */
export function getRoute(){
	let routes = getCurrentPages();
	let curRoute = routes[routes.length - 1].route //获取当前页面路由
	console.log(curRoute,'路由')
	return curRoute;
}

/**
 * 组装input组件用的对象
 */
export function getTitleObj(tagCont,title,value1,value2,value3){
	if(!value3){
		value3 = 0
	}
	let item = {
		tagCont:tagCont,
		title: title,
		title1: '物料编号',
		title2: '物料名称',
		title3: '每箱数量',
		title4: '整箱数',
		title5: '散件数',
		value1: value1,
		value2: value2,
		value3: value3,
	}
	return item;
}

/**
 * 刷新主页
 */
export function refreshIndex(){
	let routes = getCurrentPages();
	let pageObj = routes[routes.length - 2] //获取当前页面路由
	
	uni.$off('scan')
	uni.$on('scan', function(data) {
		pageObj.$vm.$refs.receive.getScanId(data.code)
	})
	pageObj.$vm.$refs.ytaskNo = ''
	pageObj.$vm.$refs.receive.getCountTask()
	console.log(pageObj.$vm.$refs.receive,'上一页')
}

/**
 * 日期时间格式化函数
 * date：传入的日期时间，fmt：需要转换的格式
 * */
export function dateFormat(date, fmt = 'YYYY-MM-DD HH:mm:ss') {
	if (!date) {
		return ''
	}
	if (typeof date === 'string') {
		date = new Date(date.replace(/-/g, '/'))
	}
	if (typeof date === 'number') {
		date = new Date(date)
	}
	var o = {
		'M+': date.getMonth() + 1,
		'D+': date.getDate(),
		'h+': date.getHours() % 12 === 0 ? 12 : date.getHours() % 12,
		'H+': date.getHours(),
		'm+': date.getMinutes(),
		's+': date.getSeconds(),
		'q+': Math.floor((date.getMonth() + 3) / 3),
		'S': date.getMilliseconds()
	}
	var week = {
		'0': '\u65e5',
		'1': '\u4e00',
		'2': '\u4e8c',
		'3': '\u4e09',
		'4': '\u56db',
		'5': '\u4e94',
		'6': '\u516d'
	}
	if (/(Y+)/.test(fmt)) {
		fmt = fmt.replace(RegExp.$1, (date.getFullYear() + '').substr(4 - RegExp.$1.length))
	}
	if (/(E+)/.test(fmt)) {
		fmt = fmt.replace(RegExp.$1, ((RegExp.$1.length > 1) ? (RegExp.$1.length > 2 ? '\u661f\u671f' : '\u5468') :
			'') + week[date.getDay() + ''])
	}
	for (var k in o) {
		if (new RegExp('(' + k + ')').test(fmt)) {
			fmt = fmt.replace(RegExp.$1, (RegExp.$1.length === 1) ? (o[k]) : (('00' + o[k]).substr(('' + o[k]).length)))
		}
	}
	return fmt
}

/**
 * 格式化当前日期时间为年月日时分秒格式
 * @returns {string} 返回格式化后的日期时间字符串，如：20260323143025
 */
export function formatDateTime() {
	try {
		const now = new Date();
		const year = now.getFullYear();
		const month = String(now.getMonth() + 1).padStart(2, '0');
		const day = String(now.getDate()).padStart(2, '0');
		const hours = String(now.getHours()).padStart(2, '0');
		const minutes = String(now.getMinutes()).padStart(2, '0');
		const seconds = String(now.getSeconds()).padStart(2, '0');
		return `${year}${month}${day}${hours}${minutes}${seconds}`;
	} catch (error) {
		console.error('格式化日期时间失败:', error);
		throw new Error('格式化日期时间失败');
	}
}

let sequenceLock = false;

/**
 * 获取指定日期的流水号
 * @param {string} dateStr 日期字符串，格式为YYYYMMDD
 * @returns {number} 返回流水号，如果不存在则返回1，存在则递增
 */
export function getSequenceNumber(dateStr) {
	try {
		if (!dateStr) {
			throw new Error('日期字符串不能为空');
		}

		const datePattern = /^\d{8}$/;
		if (!datePattern.test(dateStr)) {
			throw new Error('日期字符串格式不正确，应为YYYYMMDD格式');
		}

		const storageKey = 'pallet_sequence_number';
		
		while (sequenceLock) {
			const now = Date.now();
			while (Date.now() - now < 10) {
			}
		}
		
		sequenceLock = true;
		
		try {
			let sequenceData = uni.getStorageSync(storageKey);

			if (!sequenceData) {
				sequenceData = {};
			}

			if (sequenceData[dateStr]) {
				sequenceData[dateStr] = sequenceData[dateStr] + 1;
			} else {
				sequenceData[dateStr] = 1;
			}

			uni.setStorageSync(storageKey, sequenceData);

			return sequenceData[dateStr];
		} finally {
			sequenceLock = false;
		}
	} catch (error) {
		console.error('获取流水号失败:', error);
		throw new Error('获取流水号失败');
	}
}

/**
 * 生成托盘码
 * 托盘码格式：日期时间（年月日时分秒）+ 4位流水号
 * 示例：202603231430250001
 * @returns {string} 返回生成的托盘码
 */
export function generatePalletCode() {
	try {
		const dateTimeStr = formatDateTime();
		const dateStr = dateTimeStr.substring(0, 8);
		const sequenceNumber = getSequenceNumber(dateStr);
		const sequenceStr = String(sequenceNumber).padStart(4, '0');

		return `${dateTimeStr}${sequenceStr}`;
	} catch (error) {
		console.error('生成托盘码失败:', error);
		throw new Error('生成托盘码失败');
	}
}

/**
 * 生成托盘码标签的打印命令
 * @param {Object} params 打印参数对象
 * @param {string} params.query01 物料编号（material_code）
 * @param {string} params.query02 物料名称（material_name）
 * @param {string} params.query03 创建时间（CREATE_TIME）
 * @param {string} params.query04 盛具
 * @param {string} params.query05 供应商
 * @param {string} params.query06 需求数量
 * @param {string} params.query07 计划要求
 * @param {string} params.query08 拆包地址
 * @param {string} params.query09 集配地址
 * @param {string} params.query10 线边工位
 * @param {string} params.query11 备货员
 * @param {string} params.query12 配置
 * @param {string} params.stackno 托盘码（用于条码）
 * @returns {string} 返回生成的打印命令字符串
 * @throws {Error} 当参数缺失或生成失败时抛出错误
 */
export function generatePalletLabelPrintCommand(params) {
	try {
		const {
			query01,
			query02,
			query03,
			query04,
			query05,
			query06,
			query07,
			query08,
			query09,
			query10,
			query11,
			query12,
			stackno
		} = params;

		if (!stackno) {
			throw new Error('托盘码（stackno）不能为空');
		}

		const printCommand = `! 15 200 200 700 1 
BARCODE QR 370 20 M 1 U 4 
MA,${stackno} 
ENDQR 
SETMAG 0 2 
SETBOLD 2 
TEXT 8 0 20 30 供应商：${query05 || ''} 
TEXT 8 0 20 70 件号：${query02 || ''} 
TEXT 8 0 20 120 名称：${query03 || ''} 
SETBOLD 2 
SETMAG 0 2 
SETMAG 0 1 
SETBOLD 2 
TEXT 8 0 20 155 计划要求：${query07 || ''} 
TEXT 8 0 20 190 以下为拆包员确认信息 
TEXT 8 0 20 230 盛具：${query04 || ''} 
TEXT 8 0 20 265 需求数量：${query06 || ''} 
TEXT 8 0 20 300 备货员：${query11 || ''} 
TEXT 8 0 20 335 拆包地址：${query08 || ''} 
TEXT 8 0 20 370 集配地址：${query09 || ''} 
TEXT 8 0 20 405 以下为配送工确认信息 
TEXT 8 0 20 440 线边工位：${query10 || ''} 
TEXT 8 0 20 490 配置：${query12 || ''} 
SETBOLD 2 
SETMAG 0 1 
PRINT`;

		return printCommand;
	} catch (error) {
		console.error('生成托盘码标签打印命令失败:', error);
		throw new Error('生成托盘码标签打印命令失败');
	}
}
