import { pinyin } from './pingyinConst.js'
export default {
    chineseToPinYin: function (l1) {
        var l2 = l1.length
        var I1 = ''
        var reg = new RegExp('[a-zA-Z0-9]')
        for (var i = 0; i < l2; i++) {
            var val = l1.substr(i, 1)
            var name = this.arraySearch(val, pinyin)
            if (reg.test(val)) {
                I1 += val
            } else if (name !== false) {
                I1 += name
            }
        }
        I1 = I1.replace(/ /g, '-')
        while (I1.indexOf('--') > 0) {
            I1 = I1.replace('--', '-')
        }
        return I1
    },
    chineseToPinYinFirst: function (l1) {
        var l2 = l1.length
        var I1 = ''
        var reg = new RegExp('[a-zA-Z0-9]')
        var szmList = ''
        for (var i = 0; i < l2; i++) {
            var val = l1.substr(i, 1)
            var name = this.arraySearch(val, pinyin)
            szmList += name?name.substring(0,1):'#'
            if (reg.test(val)) {
                I1 += val
            } else if (name !== false) {
                I1 += name
            }
        }
        I1 = I1.replace(/ /g, '-')
        while (I1.indexOf('--') > 0) {
            I1 = I1.replace('--', '-')
        }
        // 只返回首字母
        
        return szmList.toString()
    },
    arraySearch: function (l1) {
        for (var name in pinyin) {
            if (pinyin[name].indexOf(l1) !== -1) {
                return this.ucfirst(name)
            }
        }
        return false
    },
    ucfirst: function (l1) {
        if (l1.length > 0) {
            var first = l1.substr(0, 1).toUpperCase()
            var spare = l1.substr(1, l1.length)
            return first + spare
        }
    },
	EARR:[
		{
			title:'A',
			List:[]
		},
		{
			title:'B',
			List:[]
		},
		{
			title:'C',
			List:[]
		},
		{
			title:'D',
			List:[]
		},
		{
			title:'E',
			List:[]
		},
		{
			title:'F',
			List:[]
		},
		{
			title:'G',
			List:[]
		},
		{
			title:'H',
			List:[]
		},
		{
			title:'I',
			List:[]
		},
		{
			title:'J',
			List:[]
		},
		{
			title:'K',
			List:[]
		},
		{
			title:'L',
			List:[]
		},
		{
			title:'M',
			List:[]
		},
		{
			title:'N',
			List:[]
		},
		{
			title:'O',
			List:[]
		},
		{
			title:'P',
			List:[]
		},
		{
			title:'Q',
			List:[]
		},
		{
			title:'R',
			List:[]
		},
		{
			title:'S',
			List:[]
		},
		{
			title:'T',
			List:[]
		},
		{
			title:'U',
			List:[]
		},
		{
			title:'W',
			List:[]
		},
		{
			title:'X',
			List:[]
		},
		{
			title:'Y',
			List:[]
		},
		{
			title:'Z',
			List:[]
		},
		{
			title:'#',
			List:[]
		},
	],
	decode: function (str) {
		let obj = {
			query01:"", // 物料编码
			query02:"", // 序列号
		}
		if(JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode == 'PMP'){
			let strArr = str.split(' ')
			let arr = strArr.filter(item => item !== '')
			obj.query01 = arr[0]
			obj.query02 = arr.slice(2).join(' ')  
			obj.query03 = arr[1] 
		}else if(JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode == 'PMC'){
			let strArr = str.split(' ')
			let arr = strArr.filter(item => item !== '')
			let sx_chaxunwuliao_PMC = JSON.parse(uni.getStorageSync("sx_chaxunwuliao_PMC"))
			let int = -1
			sx_chaxunwuliao_PMC.map((item)=>{
				const index = arr.indexOf(item);
				if (index !== -1) {
				    int = index;
				}
			})
			console.log(int,sx_chaxunwuliao_PMC,obj);
			if(int >= 0){
				obj.query01 = arr[int]
				obj.query02 = arr[int + 1]
			}
		}else{
			if (str.includes("-TT") || str.includes("-T")) {
				let extracted = str.substring(0, 15); // 截取前15个字符
				str = str.substring(15); // 删除前15个字符
				let strArrLi = str.split(' ')
				obj.query01 = extracted.trim()
				obj.query02 = strArrLi[0]
				return obj
			}
			if(str.substring(0,2) != '1:'){
				let strArrLi = str.split(' ')
				strArrLi = strArrLi.filter(item => item !== '')
				let sx_chaxunwuliao_chanye = []
				if(uni.getStorageSync("sx_chaxunwuliao_chanye")){
					sx_chaxunwuliao_chanye = JSON.parse(uni.getStorageSync("sx_chaxunwuliao_chanye"))
				}
				sx_chaxunwuliao_chanye.map((item)=>{
					if(item == strArrLi[2]){
						obj.query01 = strArrLi[2]
					}
				})
				if(obj.query01){
					obj.query02 =  strArrLi[1].substring(0,9)
					console.log(obj,'4');
				}else{
					let strArrLi = str.split('-')
					let BRCQRJIEXI = []
					if(uni.getStorageSync("BRCQRJIEXI")){
						BRCQRJIEXI = JSON.parse(uni.getStorageSync("BRCQRJIEXI"))
					}
					BRCQRJIEXI.map((item)=>{
						if(item.value == ('R911' + strArrLi[0])){
							obj.query01 =  item.text
						}
					})
					if(obj.query01){
						obj.query02 = strArrLi[1]
						console.log(obj,'3');
					}else{
						if(str.indexOf("LENZE") != -1){
							obj.query01 =  'M' + str.substring(5,15)
							obj.query02 = str.substring(15,21)
							console.log(obj,'2');
						}else if(str.length > 60){
							let strArr = str.split(' ')
							let arr = strArr.filter(item => item !== '')
							let wl = arr[arr.length-1]
							console.log(strArr,wl,'---');
							obj.query01 = wl.substring(20,wl.length)
							obj.query02 = arr[1]
							console.log(obj,'1');
						}else{
							let strArr = str.split(' ')
							let arr = strArr.filter(item => item !== '')
							obj.query01 = arr[0]
							obj.query02 = arr[1]
						}
					}
				}
			}else{
				// 提取3:到4:之间的数据 机种
				let startIndex1 = str.indexOf('3:') + 2;
				let endIndex1 = str.indexOf('4:');
				if (startIndex1 !== -1 && endIndex1 !== -1) {
				  obj.query01 = str.substring(startIndex1, endIndex1);
				}
				// 提取9:到最后的数据 序列号
				let startIndex2 = str.indexOf('9:') + 2;
				if (startIndex2 !== -1) {
				  obj.query02 = str.substring(startIndex2);
				}
				// 提取7:到8:之间的数据 数量
				let startIndex3 = str.indexOf('7:') + 2;
				let endIndex3 = str.indexOf('8:');
				if (startIndex3 !== -1 && endIndex3 !== -1) {
				  obj.query03 = str.substring(startIndex3, endIndex3);
				}
				// 提取8:到9:之间的数据 批次
				let startIndex4 = str.indexOf('8:') + 2;
				let endIndex4 = str.indexOf('9:');
				if (startIndex4 !== -1 && endIndex4 !== -1) {
				  obj.query04 = str.substring(startIndex4, endIndex4);
				}
				return obj
			}
			if(uni.getStorageSync("sx_PMZ_wu_liao_guan_xi")){
				let sx_PMZ_wu_liao_guan_xi = JSON.parse(uni.getStorageSync("sx_PMZ_wu_liao_guan_xi"))
				let wl = ""
				sx_PMZ_wu_liao_guan_xi.map((item)=>{
					if(obj.query01 == item.query01){
						wl = item.query02
					}
				})
				if(wl){
					obj.query01 = wl
				}
			}
		}
		console.log(obj);
		return obj
	},
	decodeGm: function (str) {
		let obj = {
			query01:"",	// 机种对应客户物料号
			query02:"",	// 数量
			query03:"",	// 供应商编号
			query04:"",	// 铭板序号
			query05:"",	// 外箱序列号
			query06:"",	// 材料编号
			query07:"",	// 生产日期
		}
	   obj.query01 = str.substring(8).substring(0,8) // 机种对应客户物料号
	   obj.query02 = str.substring(18).substring(0,3) // 数量
	   obj.query03 = str.substring(26).substring(0,9) // 供应商编号
	   obj.query04 = str.substring(35).substring(0,2) // 铭板序号
	   obj.query05 = str.substring(37).substring(0,7) // 外箱序列号
	   obj.query06 = str.substring(48).substring(0,7) // 材料编号
	   obj.query07 = str.substring(82).substring(0,8) // 生产日期
	   return obj
	},
	decodeGmB: function (str) {
		let obj = {
			query01:"",	// 机种对应客户物料号
			query02:"",	// 数量
			query03:"",	// 供应商编号
			query04:"",	// 铭板序号
			query05:"",	// 叉板序列号
			query06:"",	// 材料编号
			query07:"",	// 工厂编号
			query08:"",	// 合同编号
			query09:"",	// 生产日期
		}
	   obj.query01 = str.substring(8).substring(0,8) // 机种对应客户物料号
	   obj.query02 = str.substring(19).substring(0,3) // 数量
	   obj.query03 = str.substring(29).substring(0,9) // 供应商编号
	   obj.query04 = str.substring(38).substring(0,1) // 铭板序号
	   obj.query05 = str.substring(39).substring(0,8) // 外箱序列号
	   obj.query06 = str.substring(51).substring(0,6) // 材料编号
	   obj.query07 = str.substring(62).substring(0,6) // 工厂编号
	   // obj.query08 = str.substring(82).substring(0,8) // 合同编号
	   obj.query09 = str.substring(85).substring(0,8) // 生产日期
	   return obj
	},
	decodeRC: function (str) {
		let obj = {
			query01:"",	// 机种对应客户物料号
			query02:"",	// 客户箱号
		}
	   let strArr = str.split(' ')
	   let arr = strArr.filter(item => item !== '')
	   console.log(strArr);
	   obj.query01 = arr[0].substring(1) // 机种对应客户物料号
	   obj.query02 = arr[1] // 数量
	   return obj
	},
	BoardNumberAnalysis: function (str) {
		let bi = ""
		if(str.startsWith("00") || str.startsWith("99")){
			bi = str.substring(10,14);
		}else{
			bi = str.substring(10,16);
		}
		return Number(bi)
	},
	simpleDebounce(fn, delay = 100) {
	  let timer = null
	  return function () {
	    let args = arguments
	    if (timer) {
	      clearTimeout(timer)
	    }
	    timer = setTimeout(() => {
	      fn.apply(this, args)
	    }, delay)
	  }
	},
}