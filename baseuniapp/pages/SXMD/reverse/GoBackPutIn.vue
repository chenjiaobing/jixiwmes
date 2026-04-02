<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('下架退回-上架')">
		</titleBar>
		<u-form :model="form" ref="uForm" class="Uform">
			<u-form-item label="叉板" label-width='200' prop="query4">
				<u-input v-model="form.query1" :placeholder="$t('请扫描机种铭板')" :focus="FocusObj.Focus1" @confirm="ScanConfirm(1)"/>
			</u-form-item>
			<u-form-item label="仓位" label-width='200' prop="query4">
				<u-input v-model="form.query2" :placeholder="$t('请扫描仓位')" :focus="FocusObj.Focus2" @confirm="ScanConfirm(2)"/>
			</u-form-item>
			<view class="" style="margin-top: 20rpx;justify-content: fn;" v-if="data.length != 0">
				<u-button type="primary" @click="save">退回上架</u-button>
			</view>
		</u-form>
		<scroll-view scroll-y="true" class="pageList2"  v-if="data.length != 0">
			<detailCard v-for="(v,index) in data" :key="index">
				<template class="" slot="content">
					<ArrangeText type="text" :title="$t('叉板铭板')" v-model="v.query34" fontSize='14' />
					<ArrangeText type="text" :title="$t('物料')" v-model="v.query02" fontSize='14' />
					<ArrangeText type="text" :title="$t('数量')" v-model="v.query03" fontSize='14' />
				</template>
			</detailCard>
		</scroll-view>
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>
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
				warehouseCode:"",
				dataobj:{},
				uSelectList:[],
				uSelectShow:false,
				data:[],
				form:{
					query1:'',
					query2:'',
					query3:'',
					query4:'',
					query5:'',
					query6:'',
				},
				FocusObj:{
					Focus1:true,
					Focus2:false,
					Focus3:false,
					Focus4:false
				},
			}
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
		},
		methods:{
			postData(imBatchNo){
				let arr = []
				let that = this
				that.data.map(item=>{
					arr.push(item.query04)
				})
				let data = {
				  listType:"SXchongxinshangjia",// 操作类型
				  query02:that.warehouseCode,
				  query03:arr.join(','),
				  query04:that.form.query2,
				}
				if(imBatchNo){
					data.query05 = imBatchNo
				}
				uni.showLoading({title: '请稍后',mask: true});
				that.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						that.data = []
						that.form = {
							query1:'',
							query2:'',
							query3:'',
							query4:'',
							query5:'',
							query6:'',
						}
						that.resetFocus("Focus1")
					}
				})
			},
			save(){
				if(!this.form.query1) return  this.$refs.uToast.show({title: '请先扫描叉板',type: 'error',})
				if(!this.form.query2) return  this.$refs.uToast.show({title: '请先扫描仓位',type: 'error',})
				if(!this.data) return  this.$refs.uToast.show({title: '获取不到叉板机种信息',type: 'error',})
				
				let that = this
				this.$refs.uniModel.open({
					title:'提示',
					content:'是否进行退回上架',
					success(e) {
						if(e.confirm){
							let data = {
								params:{
									listType:'SXlpkucun2',
									query02:that.warehouseCode,
									query03:that.form.query2,
								}
							}
							that.$http.get('/base/lwpdaGapi/getList',data).then(res1 => {
								if(!res1.data.success){
									that.postData()
								}else{
									if(!that.warehouseCode == 'PMZ'){
										that.$refs.uniModel.open({
											title:'提示',
											content:"当前仓位已存放货物，请确认是否合板?",
											success(e) {
												if(e.confirm){
													that.postData(res1.data.result.records[0].query01)
												}
											}
										})
									}else{
										return that.$refs.uToast.show({title: '该仓位已有叉板，请重新扫描！',type: 'error'}) 
									}
								}
							})
						}
					}
				})
				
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
			ScanConfirm(e){
				if(e == 1){
					if(!this.form.query1) return  this.$refs.uToast.show({title: '请先扫描叉板',type: 'error',})
					this.getList()
					this.resetFocus('Focus2')
				}
			},
			getList(){
				let data = {
					params:{
						listType:'SXchongxinshangjia',
						query02:this.warehouseCode,
						query03:this.form.query1, // 叉板号
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					res.data.result.records.map(item=>{
						item.query34 = utils.BoardNumberAnalysis(item.query01)
					})
					this.data =  res.data.result.records
				})
				
			}
		}
	}
</script>


<style lang="less" scoped>
	.content{
		width: 100%;
		height: 100vh;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-direction: column;
		.Uform{
			width: 90%;
			.Uinput{
				::placeholder{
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
		.hint{
			width: 100%;
			padding-right: 20rpx;
			// font-size: 24rpx;
			color:  var(--primary-color);
			margin-bottom: 10rpx;
			margin-left: 10rpx;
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
			background: #fff;
			padding: 20px;
			padding-top: 30px;
			border-radius: 20rpx;
			overflow: hidden;
		}
		.hint{
			width: 100%;
			padding-right: 20rpx;
			font-size: 24rpx;
			color:  var(--primary-color);
			text-align: right;
			margin-bottom: 10rpx;
		}
	}
</style>