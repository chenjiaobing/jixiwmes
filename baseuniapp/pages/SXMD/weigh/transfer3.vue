<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('序列号转仓')"></titleBar>
		<u-form :model="form" ref="uForm" class="Uform">
			<u-form-item label="源仓位" label-width='200' prop="query4">
				<u-input v-model="form.query1" :placeholder="$t('请扫描源仓位')" :focus="FocusObj.Focus1" @confirm="ScanConfirm(1)"/>
			</u-form-item>
			<u-form-item label="序列号" label-width='200' prop="query4">
				<input v-model="query0222" :placeholder="$t('请扫描序列号')" :focus="FocusObj.Focus2" @input="shuruScanCode"/>
			</u-form-item>
			<u-form-item label="目标仓位" label-width='200' prop="query4">
				<u-input v-model="form.query3" :placeholder="$t('请扫描目标仓位')" :focus="FocusObj.Focus3" @confirm="ScanConfirm(3)"/>
			</u-form-item>
			<u-form-item label="目标叉板" label-width='200' prop="query4">
				<u-input v-model="form.query4" :placeholder="$t('请扫描目标叉板')" :focus="FocusObj.Focus4" @confirm="ScanConfirm(4)"/>
			</u-form-item>
			<view class="" style="margin-top: 20rpx;display: flex;">
				<u-button type="primary" @click="print(item)" size="medium">打印叉板</u-button>
				<u-button type="primary" @click="save" size="medium">开始转移</u-button>
			</view>
		</u-form>
		<view class="ominfolistClass" v-if="ominfolist.length != 0">
			<view class="ominfolistClass_title">
				<view class="jiz">机种</view>
				<view class="">数量</view>
			</view>
			<view class="ominfolistClass_boy" v-for="(v,i) in ominfolist" :key="i">
				<view class="jiz">{{v.query01}}</view>
				<view class="">{{v.count}}</view>
			</view>
		</view>
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>	
		<u-popup v-model="popupshow" width="80%" mode="center" border-radius="20" :mask-close-able="false" :closeable="true">
			<view class="popupshow">
				<view class="" style="display: flex;width: 100%;margin-bottom: 20rpx;">
					<view class="">打印机</view>
					<view class="formItemBody2"  :style="{color:value2.label?'#000':'#bbb'}" @click="uInputClick2('SX_DAYIN_JI')">
						{{value2.label?value2.label:$t('请选择')}}
					</view>
				</view>
				<u-button type="primary" @click="print2">完成</u-button>
			</view>
		</u-popup>
		
		<u-select v-model="uSelectShow" mode="single-column" :list="uSelectList"  @selectConfirm="selectConfirm"></u-select>
		<u-toast ref="uToast" />
		<model ref='uniModel'></model>
	</view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				value2:{},
				ominfolist:[],
				uSelectList:[],
				uSelectShow:false,
				selectkey:"",
				popupshow:false,
				data:[],
				data2:[],
				popupshow2:false,
				radioGroupObj:{},
				radioGroupValue:'实物转移',
				radioGrouplist:[{query01:'实物转移',query02:'SWZY'},{query01:'库位属性转移',query02:'KWSXZY'},],
				warehouseCode:"",
				form:{
					query1:"",
					query2:"",
					query3:"",
					query4:"",
					query5:"",
					query6:"",
					query7:"",
				},
				FocusObj:{
					Focus1:true,
					Focus2:false,
					Focus3:false,
					Focus4:false,
					Focus5:false,
					Focus6:false,
					Focus7:false,
					Focus11:false
				},
				query0222:'',
				oldScanEquip:'',
				CYXlhList:[],
				CBList:[]
			}
		},
		onShow(){
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			if(uni.getStorageSync("SX_DAYIN_JI")){
				this.value2 = uni.getStorageSync("SX_DAYIN_JI")
			}
		},
		methods:{
			shuruScanCode(e) {
				setTimeout(() => {
					this.query0222 = "";
					this.resetFocus('Focus2')
				}, 10);
				if ((e.detail.value.length - this.oldScanEquip.length) > 2) {
					let value = e.detail.value
					this.ces(value)
					this.oldScanEquip = ""
				} else {
					this.oldScanEquip = e.detail.value 
				}
			},
			ces(value){
				let obj = utils.decode(value)
				let ifu = -1
				this.data.map(item=>{
					if(item.query01 == obj.query01 && item.query02 == obj.query02){
						ifu = item.query01
					}
				})
				if(ifu != -1){
					this.form["query02"] = ""
					this.music.error()
					this.resetFocus('Focus2')
					uni.showToast({title:"扫描重复，请确认",icon: 'none'})
					return 
				}
				
				// 查询当前扫码的序列号是否存在在当前插板
				let itr = -1
				for (var i = 0; i < this.CYXlhList.length; i++) {
					let item = this.CYXlhList[i]
					if(item.query02 == obj.query01 && item.query03 == obj.query02){
						itr = item
					}
				}
				if(itr == -1){
					this.music.error()
					uni.showToast({title:"当前仓位中找不到" + value,icon: 'none'})
				}else{
					this.music.success()
					this.data.push({...obj,count:1})
					this.jisuan()
				}
			},
			CHAXUN_CANGWEI_XLH(str){
				let data = {
					params: {
						listType: 'CHAXUN_CANGWEI_XLH',
						query02:this.warehouseCode,
						query03: str,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList', data).then(res => {
					if (res.data.success) {
						this.CYXlhList = res.data.result.records
					}else{
						this.form["query01"] = ""
						this.resetFocus('Focus1')
						uni.showToast({title:"此仓位未查询到序列号，请确认",icon: 'none'})
					}
				})
			},
			CHAXUN_HUOWU_CHABAN(str){
				let data = {
					params: {
						listType: 'CHAXUN_HUOWU_CHABAN',
						query02:this.warehouseCode,
						query03: str,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList', data).then(res => {
					if (res.data.success) {
						let arr = []
						res.data.result.records.map(item=>{
							arr.push(item.query01)
						})
						this.CBList = arr
					}
				})
			},
			save(){
				if(this.CBList.length != 0 ){
					if(this.CBList.indexOf(this.form.query4) == -1){
						this.resetFocus("Focus4")
						this.form.query4 = ''
						this.$refs.uToast.show({title: '目标仓位中存在货物,需扫描目标仓位中的叉板',type: 'error',})
					}
				}
				if(!this.form.query1) return this.$refs.uToast.show({title: '请扫描源仓位',type: 'error',})
				if(!this.form.query3) return this.$refs.uToast.show({title: '请扫描目标仓位',type: 'error',})
				if(this.form.query1 == this.form.query3) return this.$refs.uToast.show({title: '目标仓位不可以跟源仓位一样',type: 'error',})
				if(!this.form.query4) return this.$refs.uToast.show({title: '请扫描目标叉板',type: 'error',})
				if(this.data.length ==0) return this.$refs.uToast.show({title: '请扫描序列号',type: 'error',})
				
				let arr = []
				this.data.map(item=>{
					arr.push(item.query02)
				})
				let arr2 = []
				this.ominfolist.map(item=>{
					arr2.push(item.query01)
				})
				let arr3 = []
				this.data2.map(item=>{
					arr3.push(item.query02)
				})
				let data = {
					listType:"SXkucunzhuanyi",// 操作类型
					query02:this.warehouseCode,// 仓库
					query04:this.form.query1,// 源仓位
					query03:arr.join(','), // 序列号
					query05:arr3.join(','),// 源叉板
					query06:this.form.query3,// 目标仓位
					query08:this.form.query4,// 目标叉板
					query11:arr2.join(','),// 物料
					query09:'XLHSWZY' // 转移类型
				}
				uni.showLoading({title: '请稍后',mask: true});
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						this.empty()
					}
				})
			},
			empty(){
				this.form = {}
				this.FocusObj = {
					Focus1:true,
					Focus2:false,
					Focus3:false,
					Focus4:false,
					Focus5:false,
					Focus6:false,
					Focus7:false,
					Focus11:false
				}
				this.data = []
				this.ominfolist = []
			},
			ScanConfirm(e){
				if(!this.form.query1){
					this.form.query1 = ''
					this.resetFocus("Focus1")
					this.$refs.uToast.show({title: '请扫描源仓位',type: 'error',})
					return 
				}
				if(e == 1){
					let data = {
						params:{
							listType:'hangxiangmukucun',
							query02:this.warehouseCode,// 仓库
							query03:this.form.query1,// 仓位
						}
					}
					this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
						if(res.data.success) {
							this.data2 = res.data.result.records
							this.resetFocus("Focus2")
							this.CHAXUN_CANGWEI_XLH(this.form.query1)
						}else{
							this.form["query01"] = ""
							this.resetFocus('Focus1')
							uni.showToast({title:"此仓位未查询到货物，请确认",icon: 'none'})
						}
					})
				}else if(e == 2){
					if(!this.form.query2) return 
					this.ScanConfirm2(this.form.query2)
				}else if(e == 3){
					if(!this.form.query3){
						this.form.query3 = ''
						this.resetFocus("Focus3")
						this.$refs.uToast.show({title: '请扫描目标仓位',type: 'error',})
						return 
					}
					this.CHAXUN_HUOWU_CHABAN(this.form.query3)
					this.resetFocus("Focus4")
				}else if(e == 4){
					if(!this.form.query4){
						this.resetFocus("Focus4")
						this.form.query4 = ''
						this.$refs.uToast.show({title: '请扫描目标叉板',type: 'error',})
						return 
					}
					if(this.CBList.length != 0 ){
						if(this.CBList.indexOf(this.form.query4) == -1){
							this.resetFocus("Focus4")
							this.form.query4 = ''
							this.$refs.uToast.show({title: '目标仓位中存在货物,扫描叉板需扫描目标仓位中的叉板',type: 'error',})
						}
					}
				}
			},
			ScanConfirm2:utils.simpleDebounce(function (e){
				if(!e){
					this.resetFocus("Focus2")
					this.form.query2 = ''
					return 
				}
				let obj = utils.decode(e)
				let arr = []
				this.data2.map(item=>{
					arr.push(item.query01)
				})
				let data = {
					params:{
						listType:'xuliehaozhuancang',
						query02:this.warehouseCode,// 物料编码
						query03:obj.query01,// 物料编码
						query04:obj.query02,// 物料编码
						query05:arr.join(','),
					}
				}
				let ifu = -1
				this.data.map(item=>{
					if(item.query01 == obj.query01 && item.query02 == obj.query02){
						ifu = item.query01
					}
				})
				if(ifu != -1){
					this.form["query02"] = ""
					this.music.error()
					this.resetFocus('Focus2')
					uni.showToast({title:"扫描重复，请确认",icon: 'none'})
					return 
				}
				
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success) {
						this.data.push({...obj,count:1})
						this.jisuan()
						this.music.success()
						this.form.query2 = ''
						this.resetFocus("Focus2")
					}else{
						this.form["query02"] = ""
						this.music.error()
						this.resetFocus('Focus2')
						uni.showToast({title:"查询不到序列号已操作过，请确认",icon: 'none'})
					}
				})
			},50),
			jisuan(){
				let sumMap = this.data.reduce((acc, cur) => {
				  if (!acc[cur.query01]) {
					acc[cur.query01] = { query01: cur.query01, count: cur.count };
				  } else {
					acc[cur.query01].count += cur.count;
				  }
				  return acc;
				}, {});
				
				// 将结果转化为数组并去重
				let resultArr = Array.from(new Set(Object.values(sumMap)));
				console.log(resultArr);
				this.ominfolist = resultArr
			},
			// 输入框光标聚焦
			resetFocus(e){
				for(let key in this.FocusObj){
					this.FocusObj[key] = false
				}
				this.$nextTick(()=>{
					this.FocusObj[e] = true
				})
			},
			// 点击库位属性和打印机选择框
			uInputClick2(e){
				this.selectkey = e
				this.$http.get('/sys/dict/getDictItems/' + e).then(res => {
					if (res.data.result.length > 0) {
						let arr = []
						res.data.result.map((item)=>{
							arr.push({value: item.value, label: item.text })
						})
						console.log(arr,res.data.result);
						this.uSelectList = arr
						this.uSelectShow = true
					}
				})
			},
			selectConfirm(e){
				if(this.selectkey == "SX_DAYIN_JI"){
					uni.setStorageSync('SX_DAYIN_JI', e[0]);
					this.value2 = e[0]
				}
			},
			print(e){
				this.popupshow = true
			},
			print2(){
				if(!this.value2.value) return uni.showToast({title: "请选择打印机" ,icon: 'none'})
				let data = {
					listType:"SXPBDYchabanbiaoq", // 操作类型
					query02:this.warehouseCode,
					query03:"",
					query05:this.value2.value,
					query06:"lihuo",
				}
				uni.showLoading({title: '请稍后',mask: true});
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						this.popupshow = false
					}
				})
			},
			
			
			
			
			
			
			
			
			
			
			
			
		}
	}
</script>

<style  scoped  lang="less">
	.content{
		width: 100%;
		height: 100vh;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-direction: column;
		.ominfolistClass{
			width: 90%;
			flex: 1;
			margin-top: 10rpx;
			.ominfolistClass_title{
				width: 100%;
				display: flex;
				align-items: center;
				justify-content: space-around;
				.jiz{
					width: 50%;
				}
				view{
					height: 50rpx;
					width: 50%;
					display: flex;
					align-items: center;
					justify-content: center;
					border-top:1rpx solid #333;
					border-left: 1rpx solid #333;
				}
				border-right: 1rpx solid #333;
			}
			.ominfolistClass_boy{
				width: 100%;
				display: flex;
				align-items: center;
				justify-content: space-around;
				border-right: 1rpx solid #333;
				.jiz{
					width: 50%;
				}
				view{
					border-top:1rpx solid #333;
					border-left: 1rpx solid #333;
					height: 50rpx;
					width: 50%;
					display: flex;
					align-items: center;
					justify-content: center;
				}
				&:last-child{
					border-bottom: 1rpx solid #333;
				}
			}
		}
		/deep/ .u-form-item{
			padding: 2rpx 0;
		}
		.Uform{
			width: 90%;
			.formItemBody{
				width: 100%;
				height: 100%;
			}
			.formItemBody2{
				flex: 1;
				margin-left: 10rpx;
			}
		}
		/deep/ .u-form-item{
			padding: 4rpx 0;
		}		
		/deep/ .u-form-item--left__content__label{
			font-size: 40rpx;
		}
		.hint{
			width: 100%;
			padding-right: 20rpx;
			font-size: 32rpx;
			color:  var(--primary-color);
			text-align: right;
			margin-bottom: 10rpx;
		}
		.pageList2{
			width: 100%;
			flex: 1;
			overflow: hidden;
			margin-top: 20rpx;
			.itemText{
				width: 90%;
				padding: 20rpx 10rpx 10rpx 10rpx;
				border-radius: 20rpx;
				border: 1px solid #42b983;
				background: rgba(66,185,131,0.1);
				margin: 0 auto;
				margin-top: 10rpx;
				position: relative;
			}
		}
		.btn{
			width: 90%;
			bottom: 20rpx;
		}
		.popupshow{
			width: 100%;
			height: 100%;
			padding: 20rpx;
			font-size: 16px;
			.title{
				font-size: 20px;
				text-align: center;
			}
			.body{
				padding: 20rpx;
				font-size: 30rpx;
			}
			.but{
				display: flex;
				align-items: flex-end;
				justify-content: center;
				width: 100%;
				height: 130rpx;
			}
			.formItemBody{
				width: 100%;
				height: 100%;
			}
			.formItemBody2{
				flex: 1;
				font-size: 38rpx;
				margin-left: 10rpx;
			}
		}
	}
</style>