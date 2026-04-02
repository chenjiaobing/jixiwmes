<template>
	<view class="task-wrapper">
		<view class="task-top-info">
				<view class="info-detail">
					物料件号：<text>{{taskYiku.materialCode}}</text>
				</view>
				<view class="info-detail">
					物料名称：<text>{{taskYiku.materialName}}</text>
				</view>
				<view class="info-detail">
					生产日期:<text>{{taskYiku.imBatchNo}}</text>
				</view>
				<view class="info-detail">
					供应商名称：<text>{{taskYiku.supplierName}}</text>
				</view>
				<view class="info-detail">
					移库数量：<text>{{taskYiku.completeNum}}</text>
				</view>
				<view class="info-detail">
					库位：<text>{{taskYiku.sourceStorage}}</text>
				</view>
				<view class="info-detail">
					单位：<text>{{taskYiku.taskUnit}}</text>
				</view>
			</view>
			
			<view class="border-goods-type">
				<view class="task-min-location1">
					扫描目标库位
					<view v-if="tjkw">{{ tjkw ? `推荐仓位:${tjkw}` : "" }}</view>
				</view>
			</view>
			<view class="border-process">
				<taskmodule :scanProcess="scanLocationWho"></taskmodule>
			</view>
			<view class="input-RFID">
				<input type="text" @focus="registerBroa" @blur="destroyBroa" placeholder="扫描/输入库位码"
					style="text-align: center;margin-left: 30rpx; "  v-model="binNo" />
			</view>
			<scan :rfidType="rfidType"></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import scan from '@/components/scan.vue';
	import tip from '@/common/util/tip.js';
	import {
		SYS_ALL_DICT_ITEMS,
		UPLOADPATH,
		ACCESS_TOKEN
	} from "@/common/util/constants";
	import {
		debounce
	} from '@/common/util/tools.js';
	export default {
		components: {
			scan
		},
		data() {
			return {
				scanLocationWho: [
					{
						status: 1,
						title: ' 请扫描托盘/库位',
					},
					{
						status: 1,
						title: '输入移库数量，选择移库原因，拍照',
					},
					{
						status: 2,
						title: '扫描目标库位',
					}
				],
				taskYiku:{},
				binNo:'',
				tjkw:'',
				rfidType:'KW',
				objectNo:{}
			}
		},
		onLoad() {
			
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		onShow(){
			this.$store.commit("SET_RFID_TYPE",this.rfidType)
			uni.$off('scan')
			console.log("获取焦点")
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId(data.code)
			})
			this.getTaskYikuList()
		},
		watch: {
			binNo: {
				handler(val) {
					this.fulfilYiku()
				},
			},
		},
		onNavigationBarButtonTap(){
			this.objectNo.linkNo = this.taskYiku.taskNo
			this.objectNo.linkType = this.taskYiku.taskType
			this.objectNo.taskType = this.taskYiku.taskType
			console.log(this.objectNo,"我被点击了")
			this.goAbnormal()
		},
		methods: {
			// 输入框获取焦点时注册监听广播事件
			registerBroa() {
			},
			// 输入框失去焦点时注册监听广播事件
			destroyBroa() {
			},
			getScanId(id, newRssi) {
				if (id) {
					console.log(id, '监听事件')
					this.binNo = id
				}
			},
			goAbnormal(){
				let item1 = JSON.stringify(this.objectNo)
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				})
			},
			getTaskYikuList() {
			  this.$http.get('/busi/busiTaskYiku/getWwcList1', {
			 }).then(res => {
			 	if (res.data.success) {
			 		console.log(res.data.result, '数据')
			 		let arr = res.data.result
					if(arr && arr.length > 0){
						this.taskYiku = arr[0]
						this.getTjkw()
					}else{
						tip.success('移库任务已完成')
						setTimeout(function(){
							uni.navigateBack(2)
						},1500)
					}
			 	} else {
			 		tip.alert('操作失败', 'error')
			 	}
			 })
			},
			getTjkw(){
				let param = {
					params: {
						stackNo:this.taskYiku.stackNo,
						tarStackNo: this.taskYiku.tarStackNo,
						operUser: this.taskYiku.operUser,
						warehouseCode:this.taskYiku.warehouseCode,
						materialCode: this.taskYiku.materialCode,
						supplierCode: this.taskYiku.supplierCode,
						storageType: this.taskYiku.attr1,
					}
				}
				this.$http.get('/busi/busiTaskYiku/getTjkw',param).then(res => {
					if(res.data.success){
						this.tjkw = res.data.result
					}
				})
			},
			fulfilYiku: debounce(function() {
				let that = this
				if(!this.binNo){
					return
				}
				this.taskYiku.tarStorage = this.binNo
				this.$http.post('/busi/busiTaskYiku/fulfilYiku',this.taskYiku).then(res => {
					if(res.data.success){
						tip.success('保存成功')
						setTimeout(function(){
							that.getTaskYikuList()
						},1500)
					}else{
						this.binNo = ''
						tip.error(res.data.message)
					}
				})
			},1000),	
		}
	}
</script>

<style lang="less" scoped>
 .color-blue{
 	color: #007AFF
 }
	.input-RFID {
		margin-top: 30rpx;
		display: flex;

		input {
			font-size: 28rpx;
			width: 230rpx;
			height: 74rpx;
			border: 1px solid rgba(187, 187, 187, 100);
		}

		button {
			width: 240rpx;
			line-height: 74rpx;
			color: rgba(255, 255, 255, 100);
			background-color: rgba(40, 138, 247, 100);
			margin-left: 30rpx;
		}
	}
	.task-min-location1{
		width: 695rpx;
		// height: 112rpx;
		// border: 1px solid rgba(187, 187, 187, 100);
		text-align: center;
		line-height: 52rpx;
		font-size: 42rpx;
		margin-top: 30rpx;
		margin-bottom: 40rpx;
	}
</style>
