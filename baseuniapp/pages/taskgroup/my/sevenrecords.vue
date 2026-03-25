<template>
	<view class="task-wrapper">
				<view class="his-box" v-for="(re,index) in historyRecords" :key="index" 
				:class="re.data03Expand=='是'?'border-red':'border-black'">
					<view class="info-detail">
						原库存：<text>{{re.data01Show}}</text>
					</view>
					<view class="info-detail">
						本次出库：<text>{{re.data02Show}}</text>
					</view>
					<view class="info-detail">
						单号：<text>{{re.data03Show}}</text>
					</view>
					<view class="info-detail">
						类型：<text>{{re.data04Show}}</text>
					</view>
					<view  v-if="flag ==  index">
						<view class="info-detail">
							操作人：<text>{{re.data01Expand}}</text>
						</view>
						<view class="info-detail">
							操作时间：<text>{{re.data02Expand}}</text>
						</view>
						<view class="info-detail">
							是否异常：<text>{{re.data03Expand}}</text>
						</view>
						<view class="pic-wrapper">
							<view class="pic-box" v-if="re.data04Expand"
							 v-for="(imgUrl) in re.data04Expand ? re.data04Expand.split(',') : []">
									<image :src="imgUrl" mode=""></image>
							</view>
						</view>
					</view>
					<view class="footer-open" :class="re.data03Expand =='是'? 'footer-red' :'footer-blue'" 
					@tap="openMore(index)">
						{{flag ==  index ? "收起" : "展开"}}
					</view>
				</view>
	    <Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';

	export default {
		data() {
			return {
                    flag:-1,
					historyRecords:[],
					
			}
		},
		onLoad(option){
			this.historyRecords = JSON.parse(option.checkList)
		},
		computed:{
		},
		methods: {
			openMore(index){
				if (this.flag == index) {
					this.flag = -1
				} else {
					this.flag = index
				}
			},
			
		}
	}
</script>

<style lang="less" scoped>

	.his-box{
		width: 682rpx;
		font-size: 32rpx;
		padding: 0 15rpx;
		margin-top:30rpx;
		margin-bottom: 30rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		text{
			float: right;
			}
		}
		.border-black{
			   border: 1px solid rgba(187, 187, 187, 100);
		}
		.border-red{
			  border: 1px solid rgba(255, 0, 0, 100);
		}
		.footer-open{
			   text-align: center;
			   margin: 20rpx 0;
		}
		.footer-blue{
			   color: rgba(40, 138, 247, 100);
		}
		.footer-red{
			   color: rgba(255, 0, 0, 100);
		} 
		
		.pic-wrapper{
			display: flex;
		}
		.pic-box{
			 margin-top: 20rpx;
			 margin-left: 20rpx;
			 margin-bottom: 30rpx;
			 border: 1px solid rgba(187, 187, 187, 100);
			 width: 202rpx;
			 height: 184rpx;
			 image{
				 width: 100%;
				 height: 100%;
			 }
		}
</style>
