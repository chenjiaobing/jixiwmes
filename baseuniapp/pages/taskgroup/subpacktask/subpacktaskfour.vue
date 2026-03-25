<template>
	<view  class="task-wrapper">
		<view class="task-top-info">
			<view class="info-detail">
				分装单号：<text>123456</text>
			</view>
			<view class="info-detail">
				存储位：<text>集配区1</text>
			</view>
		</view>
         <view class="border-goods-type" @click="falseNum()">
         	<goodstype v-for="(item,index) in subNumFour" :key="index" v-bind="item"></goodstype>
         </view>
		<view class="border-process">
			<taskmodule :scanProcess="subpackFour"></taskmodule>	
		</view>
		<view class="confirm-btn" @click="goSecLo()">
			完成复核
		</view>
		<view class="pop-box">
			<view class="confirm-btn" @click="spPic()">
				特殊物料
			</view>
			<unipoPup ref="popup" type="center">
				<view class="check-tip-box">
					<view class="image-container">
						<image src="../../../static/popimages/warning.png" mode=""></image>
					</view>
						<view class="take-box">
							投放的物料需要拍照
						</view>
						<button type="default" class="take-pic">拍照</button>
				</view>
			</unipoPup>
		</view>
		<view class="confirm-btn" @click="offlinePick()">
			下线取盛具
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import unipoPup from '../../../components/uni-popup/uni-popup.vue'
	export default {
		components: {
			unipoPup
		},
		data() {
			return {
				subNumFour: [{
						name: "物料1",
						num: '20',
						unit: '个',
					},
					{
						name: "物料2",
						num: "10",
						unit: '箱'
					},
					{
						name: "物料3",
						num: "20",
						unit: '箱'
					},
					{
						name: "物料4",
						num: "10",
						unit: '箱'
					},
					{
						name: "物料5",
						num: "20",
						unit: '箱'
					},
					{
						name: "物料6",
						num: "10",
						unit: '箱'
					},
				],
				subpackFour:[
					{
						status:"1",
						title:"RFID感应储位是否正确",
					},
					{
						status:"1",
						title:"配送到指定的分装区域",
					},
					{
						status:"1",
						title:"RFID感应配送线边是否正确",
					},
					{
						status:"2",
						title:"复核数量",
					},
					
				]
			}
		},
		methods: {
			goSecLo(){
				uni.navigateTo({
					url:'/pages/taskgroup/subpacktask/subpacktasksix'
				})
			},
			falseNum(){
				uni.navigateTo({
					url:'/pages/taskgroup/subpacktask/subpacktaskfif'
				})
			},
			spPic() {
				this.$refs.popup.open();
			},
			offlinePick(){
				uni.navigateTo({
					url:'/pages/taskgroup/subpacktask/subpackofflinefir'
				})
			}
		}
	}
</script>

<style lang="less" scoped>
	.check-tip-box {
			width: 574rpx;
			height: 448rpx;
			background-color: #FFFFFF;
			padding-top: 20rpx;
		}
	
		.image-container {
			width: 198rpx;
			height: 198rpx;
			margin-left: 180rpx;
			margin-bottom: 30rpx;
	
			image {
				width: 100%;
				height: 100%;
			}
		}
	
	.take-box{
		  font-size: 36rpx;
		  margin-left: 120rpx;
		  margin-bottom: 30rpx;
	}
	.take-pic{
		  width: 400rpx;
	    line-height: 114rpx;
		  background-color: rgba(40, 138, 247, 100);
		  color: rgba(255, 255, 255, 100);
		  font-size: 40rpx;
	}
</style>
