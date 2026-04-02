<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="title"></titleBar>
		<u-form :model="form" ref="uForm" class="Uform">
			<u-form-item label="叉板" label-width='200' prop="query2" v-if="warehouseCode != 'PMZ'">
				<u-input v-model="form.query2" :placeholder="$t('请扫描叉板')" :focus="FocusObj.Focus2"  @confirm="ScanConfirm(1)"/>
			</u-form-item>
			<u-form-item label="序列号" label-width='200' prop="query2" v-else>
				<input v-model="query0222" :focus="FocusObj.Focus3" :placeholder="$t('请扫描序列号')" @input="shuruScanCode"/>
			</u-form-item>
			<view class="" style="margin-top: 20rpx;justify-content: fn;">
				<u-button type="primary" @click="save">确认下架</u-button>
			</view>
		</u-form>
		<view class="hint" v-if="data.length != 0">{{$t('下架叉板：')+ data[0].query020}}</view>
		<detailCard :hasBtn="warehouseCode == 'PMZ' && isSN && item.query35?false:true" :btnTitle="$t('获取序列号')" @click="getSn(item)" v-for="(item,index) in dataDY"
			:key="index">
			<template class="" slot="content">
				<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text" v-model="item[v.key]"
					fontSize='14' color='#000' @confirm="ArrangeTextConfirm(v,index)" />
				<ArrangeText v-if="warehouseCode == 'PMZ' && isSN"  type="text" :title="$t('已扫')" :value="item.query35" fontSize='14' :color="item.query35 == item.query05?'var(--primary-color)':'red'"/>
			</template>
		</detailCard>
		<scroll-view scroll-y="true" class="pageList2" lower-threshold="30" @scrolltolower="scrollLower"
			v-if="data2.length != 0">
			<view class="itemText" v-for="(v,i) in data2">
				<ArrangeText  type="text" :title="$t('序列号')" :value="v.query01" fontSize='14' />
				<ArrangeText  type="text" :title="$t('批次')" :value="v.query03" fontSize='14' v-if="v.query03 && v.query03 != 'null' && v.query03 != 'undefined'"/>
				<ArrangeText  type="text" :title="$t('数量')" :value="v.query02" fontSize='14' />
				<u-icon name="close" style="position: absolute;right: 20rpx;top: 5rpx;color: red;padding-top: 10rpx;" @click="itemTextClose(v)"></u-icon>
			</view>
		</scroll-view>
		<u-modal v-model="modalShow" :content="modalContent" show-cancel-button @confirm="modalConfirm"></u-modal>
		<u-toast ref="uToast" />
	</view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				query0222:"",
				data2HZ:0,
				modalShow:false,
				modalID:"",
				modalContent:"",
				warehouseCode:"",
				isSN: true,
				form: {},
				title: "",
				uSelectList: [],
				uSelectShow: false,
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum: 1, // 总页数
				status: 'more',
				value: '',
				value1: '',
				value2: '',
				FocusObj: {
					Focus2: true,
					Focus3: false,
					Focus4: false,
				},
				Domlist: [{
						text: '物料编码',
						key: 'query03',
						type: 'text',
					},
					{
						text: '物料名称',
						key: 'query04',
						type: 'text',
					}, 
					{
						text: '库位属性',
						key: 'query13',
						type: 'text',
					},{
						text: '数量',
						key: 'query05',
						type: 'text',
					}
				],
				data: [],
				data2: [],
				dataDY:[],
				oldScanEquip:"",
				CYXlhList:[],
				CW:"",
			};
		},
		onLoad(e) {
			let item = JSON.parse(decodeURIComponent(e.item))
			this.title = "下架(" + item.query10 + ')'
			this.CW = item.query10
			this.value = item.query11
			this.value1 = item.query12
			this.value2 = item.query03
			this.form.query1 = item.query10
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			this.loadData(1)
		},
		onShow() {
			if(this.warehouseCode == 'PMZ'){
				this.getWarehouseCode()
				this.resetFocus('Focus3')
			}else{
				this.resetFocus('Focus2')
			}
		},
		methods: {
			getSn(e){
				if(e.query35) return uni.showToast({title:"物料已有扫描序列号",icon: 'none', duration: 2000})
				let data = {
					params: {
						listType: 'sx_xiajia_get_sn',
						query02: this.CW,
						query03: e.query03,
						query04: this.warehouseCode,
					}
				}
				uni.showLoading({title: '请稍后',mask: true});
				this.$http.get('/base/lwpdaGapi/getList', data).then(res => {
					if (res.data.success) {
						uni.showToast({title:res.data.message,icon: 'none'})
						let turir = 0
						res.data.result.records.map((item,index)=>{
							turir = turir + Number(item.query05) 
						})
						if(turir != e.query05){
							this.music.error()
							uni.showToast({title:"序列号数量"+ turir +","+ '需下架数量：'+e.query05,icon: 'none', duration: 2000})
							return
						}
						res.data.result.records.map((item,index)=>{
							this.data2.push({query01:item.query03,query02:item.query05,query03:item.query04,query04:item.query02})
						})
						this.jiusan()
					}else{
						this.music.error()
						uni.showToast({title:"未查询到序列号",icon: 'none', duration: 2000})
					}
				})
			},
			shuruScanCode(e) {
				setTimeout(() => {
				  this.query0222 = ""
				  this.resetFocus('Focus3')
				}, 10);
				if ((e.detail.value.length - this.oldScanEquip.length) > 2) { //pda扫描的是多个字符（3个以上），自己输入是一个一个(有可能会有2个)
					let value = e.detail.value
					this.ces(value)
					this.oldScanEquip = ""
				} else {
					this.oldScanEquip = e.detail.value 
				}
			},
			ScanConfirm(){
				if (this.form.query2 != this.data[0].query02) return uni.showToast({title: "下架叉板不匹配请确认！",icon: 'none'})
			},
			ces(value){
					console.log(value);
					let obj = utils.decode(value)
					// 查询当前物料中是否有此物料
					let ituy = ''
					this.dataDY.map((item,index)=>{
						if(item.query03 == obj.query01){
							ituy = item.query03
						}
					})
					if(!ituy){
						this.music.error()
						uni.showToast({title: ituy + "找不到任务物料",icon: 'none'})
						return
					}
					// 查询当前扫码的物料是否数量扫够了
					let idjs = -1
					this.dataDY.map((item,index)=>{
						if(item.query03 == obj.query01 && Number(item.query35) == Number(item.query05)){
							idjs = item.query03
						}
					})
					if(idjs != -1){
						this.music.error()
						 uni.showToast({title: idjs + "数量已够！",icon: 'none'})
						 return
					}
					// 查询是否扫码的序列号重复了
					let ind = ''
					this.data2.map(item=>{
						if(item.query01 == obj.query02 && item.query04 == obj.query01){
							ind = item
						}
					})
					if(ind){
						this.music.error()
						uni.showToast({title: value + '重复',icon: 'none'})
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
						// return
					}else{
						this.music.success()
						// itr.query02 物料
						// itr.query03 序列号
						//itr.query04 批次
						// itr.query05 数量
						this.data2.push({query01:itr.query03,query02:itr.query05,query03:itr.query04,query04:itr.query02})
						this.jiusan()
					}
			},
			itemTextClose(e){
				this.modalShow = true
				this.modalContent = "确认删除" + e.query01 + "?"
				this.modalID = e.query01
			},
			// 确认删除序列号
			modalConfirm(){
				this.data2.map((item,index)=>{
					if(item.query01 == this.modalID){
						this.data2.splice(index,1)
					}
				})
				this.jiusan()
			},
			getWarehouseCode(){
				let data = {
					params:{
						warehouseCode: this.warehouseCode
					}
				}
				this.$http.get('/wmsConfig/confWh/list',data).then(res => {
					if(res.data.success) {
						if(res.data.result.records.length > 0){
							this.isSN = res.data.result.records[0].attr3 == 1?true:false
						}
					}
				})
			},
			resetFocus(e) {
				for (let key in this.FocusObj) {
					this.FocusObj[key] = false
				}
				this.$nextTick(() => {
					this.FocusObj[e] = true
				})
				console.log(this.FocusObj);
			},
			jiusan(){
				console.log(this.data2);
				this.dataDY.map((item,index)=>{
					let int = 0
					this.data2.map((v)=>{
						if(item.query03 == v.query04){
							int = Number(int) + Number(v.query02)
						}
					})
					item.query35 = int
				})
				console.log(this.dataDY);
				return true
			},
			loadData(e) {
				if (e == 1) {
					this.data = []
				}
				let data = {
					params: {
						listType: 'sx_xiajiaxiangqing',
						query02: this.value,
						query03: this.value1,
						query05: this.warehouseCode,
						query07: this.warehouseCode == 'PMZ'?this.value2:'',
						...this.params
					}
				}
				this.$http.get('/base/lwpdaGapi/getList', data).then(res => {
					if (res.data.success) {
						res.data.result.records.map((item)=>{
							item.query020 = utils.BoardNumberAnalysis(item.query02)
							item.query35 = 0
						})
						if( this.warehouseCode == 'PMZ'){
							const mergedData = res.data.result.records.reduce((acc, obj) => {
							  const key = `${obj.query02}-${obj.query03}-${obj.query10}-${obj.query11}`;
							  if (!acc[key]) {
							    acc[key] = { ...obj };
							  } else {
							    acc[key].query05 = String(Number(acc[key].query05) + Number(obj.query05));
							    acc[key].query12 += `,${obj.query12}`; // 拼接 query12
							  }
							  return acc;
							}, {});
							const result = Object.values(mergedData);
							this.dataDY = result
							this.SX_XIAJIA_XLH(this.dataDY)
						}else{
							this.dataDY = [...this.data, ...res.data.result.records]
						}
						this.data = [...this.data, ...res.data.result.records]
					}
				})
			},  
			SX_XIAJIA_XLH(arr){
				console.log(arr);
				let ar1 = []
				arr.map(item=>{
					ar1.push(item.query12)
				})
				console.log(ar1);
				let data = {
					params: {
						listType: 'SX_XIAJIA_XLH',
						query02:this.warehouseCode,
						query03: ar1.join(","),
					}
				}
				this.$http.get('/base/lwpdaGapi/getList', data).then(res => {
					if (res.data.success) {
						this.CYXlhList = res.data.result.records
					}
				})
			},
			save(e) {
				if (!this.form.query1) return uni.showToast({title: "请先扫描下架仓位！",icon: 'none'})
				if (this.form.query1 != this.data[0].query10) return uni.showToast({title: "下架仓位不匹配请确认！",icon: 'none'})
				if (this.warehouseCode == 'PMZ') {
					if(this.isSN){
						if (this.data2.length == 0) return uni.showToast({title: "请先扫描序列号！",icon: 'none'})
						let sjif = -1
						this.dataDY.map((item,index)=>{
							if(item.query35 != item.query05){
								sjif = item.query03
							}
						})
						if (sjif != -1) return uni.showToast({title: sjif + "序列号数量和任务数量不匹配！",icon: 'none'})
					}else{
						if (this.form.query4 != this.dataDY[0].query05) return uni.showToast({title: "序列号数量和任务数量不匹配！",icon: 'none'})
					}
				}else{
					if (this.form.query2 != this.data[0].query02) return uni.showToast({title: "下架叉板不匹配请确认！",icon: 'none'})
				}
				
				uni.showLoading({title: '请稍后',mask: true});
				let arr = []
				this.data.map(item => {
					arr.push(item.query12)
				})
				let data = {
					listType: "SXxiajiabaocun", // 操作类型
					query03: arr.join(','), // 箱码
					query05: this.warehouseCode, // 仓库
					query06: this.data[0].query11, // 柜号
					query07: this.form.query4, // 柜号
				}
				if (this.data2.length != 0) {
					let arr = []
					this.data2.map(item=>{
						arr.push(item.query04 + '-_' + item.query01)
					})
					data.query04 = arr.join(',')
				}
				this.$http.post('/base/lwpdaPapi/postdata', data).then(res1 => {
					if (res1.data.success) {
						uni.showToast({title: "成功下架",icon: 'none', duration: 2000})
						this.music.success()
						this.form.query1 = ""
						this.form.query2 = ""
						this.form.query3 = ""
						this.form.query4 = ""
						this.data = []
						this.data2 = []
						this.dataDY = []
						let pages = getCurrentPages(); //获取page
						let prevPage = pages[pages.length - 2]; //上一个页面（父页面）
						let value = prevPage.$vm._data.value
						prevPage.$vm._data.value = value
						uni.navigateBack({ delta: 1 })
					}else{
						uni.showToast({title: res1.data.message,icon: 'none', duration: 2000})
						this.music.error()
					}
				})
			},
		}
	}
</script>

<style lang="less" scoped>
	.content {
		width: 100%;
		height: 100vh;
		display: flex;
		align-items: center;
		flex-direction: column;

		.Uform {
			width: 90%;

			.Uinput {
				::placeholder {
					text-align: right;
				}
			}
		}

		/deep/ .u-form-item{
			padding: 2rpx 0;
		}	
		/deep/ .u-form-item--left__content__label{
			font-size: 40rpx;
		}
		.hint {
			width: 100%;
			padding-right: 20rpx;
			font-size: 32rpx;
			color: var(--primary-color);
			text-align: right;
			margin: 10rpx 0;
		}
		.pageList2 {
			width: 100%;
			flex: 1;
			overflow: hidden;

			.itemText {
				width: 90%;
				padding: 5rpx 10rpx;
				border-radius: 20rpx;
				border: 1px solid #42b983;
				background: rgba(66, 185, 131, 0.1);
				margin: 0 auto;
				margin-top: 10rpx;
				position: relative;
			}
		}
	}
</style>