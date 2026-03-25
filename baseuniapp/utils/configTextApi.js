/**
 * 到货审核（有单）一级页面
 */
const checkNumOrder = function (){
	return [
		{
			text:'单号',
			key:'query01',
			type:'text',
		},{
			text:'货主',
			key:'query02',
			type:'text',
		},{
			text:'货主编码',
			key:'query03',
			type:'text',
		},
	]
}

/**
 * 到货审核（有单）二级页面
 */
const checkNumDetail = function (){
	return [
		{
			text:'理货维度',
			key:'query01',
			type:'text'
		},{
			text:'生产日期',
			key:'query02',
			type:'text'
		},{
			text:'批次',
			key:'query03',
			type:'text'
		},{
			text:'数量',
			key:'query04',
			type:'text'
		},{
			text:'商品编码',
			key:'query05',
			type:'text'
		},{
			text:'箱',
			key:'query06',
			type:'text'
		},{
			text:'托',
			key:'query07',
			type:'text'
		},{
			text:'商品名称',
			key:'query08',
			type:'text'
		}
	]
}


/**
 * 理货 一级页面
 */
const tally = function (){
	return [
		{
			text:'单号',
			key:'query07',
			type:'text'
		},{
			text:'商品编码',
			key:'query02',
			type:'text'
		},{
			text:'商品名称',
			key:'query09',
			type:'text'
		},{
			text:'批次',
			key:'query03',
			type:'text'
		},{
			text:'数量',
			key:'query04',
			type:'text'
		},{
			text:'生产日期',
			key:'query01',
			type:'text'
		},{
			text:'箱',
			key:'query05',
			type:'text'
		},{
			text:'托',
			key:'query06',
			type:'text'
		},{
			text:'理货维度',
			key:'query08',
			type:'text'
		}
	]
}

/**
 * 理货 二级页面
 */
const tallyDetail = function (){
	return [
		{
			text:'单号',
			key:'query12',
			type:'text'
		},{
			text:'商品名称',
			key:'query04',
			type:'text'
		},{
			text:'商品编码',
			key:'query14',
			type:'text'
		},{
			text:'批次',
			key:'query02',
			type:'text'
		},{
			text:'生产日期',
			key:'query05',
			type:'text'
		},{
			text:'数量',
			key:'query13',
			type:'text'
		},{
			text:'托盘码',
			key:'query16',
			type:'input'
		}
	]
}

/**
 * 质检 一级页面
 */
const qualityTest = function (){
	return [
		{
			text:'单号',
			key:'query01',
			type:'text'
		},{
			text:'商品编码',
			key:'query02',
			type:'text'
		},{
			text:'商品名称',
			key:'query03',
			type:'text'
		},{
			text:'生产日期',
			key:'query04',
			type:'text'
		},{
			text:'数量',
			key:'query05',
			type:'text'
		},{
			text:'箱',
			key:'query06',
			type:'text'
		},{
			text:'托',
			key:'query07',
			type:'text'
		}
	]
}

/**
 * 到货审核（有单）一级页面
 */
const checkNumOrder = function (){
	return [
		{
			text:'单号',
			key:'query01',
			type:'text',
		},{
			text:'货主',
			key:'query02',
			type:'text',
		},{
			text:'货主编码',
			key:'query03',
			type:'text',
		},
	]
}

export default {}