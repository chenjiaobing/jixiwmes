<template>
	<view class="color-ba">
		<view class="top-detail">
			<view class="task-types">
				{{tagCont}}
			</view>
			<view class="pandian-task">
				{{title}}
			</view>
			<!-- <view class="right-reporto1" @tap="abnormalReport(item)" v-if="taskStatus == 'wwc'">
				异常上报
			</view> -->
		</view>
		<view class="mid-info">
			<view class="info-detail">
				{{title1}}:<text>{{value1}}</text>
			</view>
			<view class="info-detail">
				{{title2}}：<text>{{value2}}</text>
			</view>
			<view >
				<view class="text-input-box">
					总数量：
					<input type="number" pattern="\d*" value="" v-model="completeNum" disabled="true" 
					style="background-color: #D8D8D8;"/>
				</view>
				<view class="text-input-box">
					{{title3}}：
					<input type="number" pattern="\d*" value=""  
					@focus="registerBroa" @blur="destroyBroa" 
					v-model="boxNum"/>
					<!-- style="background-color: #D8D8D8;" disabled="true" -->
				</view>
				<view class="text-input-box">
					{{title4}}：
					<input type="number" pattern="\d*" value="" 
					@focus="registerBroa1" @blur="destroyBroa1"
					v-model="value4" />
				</view>
				<view class="text-input-box">
					{{title5}}：
					<input type="number" pattern="\d*" value=""  
					@focus="registerBroa2" @blur="destroyBroa2"
					v-model="value5"/>
				</view>
				<view class="confirm-button" @tap="goComplete()" >
					确定
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		components: {
		},
		props:{
			tagCont:String,
			title: String,
			title1: String,
			title2: String,
			title3: String,
			title4: String,
			title5: String,
			value1: String,
			value2: String,
			value3: Number,
			
		},
		data() {
			return {
				completeNum:0,
				countNum:0,
				boxNum: this.value3,
				value4: 0,
				value5: 0,
			}
		},
		
		methods: {
			registerBroa() { // 仓位
				console.log("获取焦点")
			},
			destroyBroa() {
				if(this.boxNum){
					this.completeNum = this.value4 * this.boxNum + this.value5 * 1
					this.countNum = this.completeNum
				}
			},
			registerBroa1() { // 仓位
				console.log("获取焦点")
			},
			destroyBroa1() {
				if(this.boxNum){
					this.completeNum = this.value4 * this.boxNum + this.value5 * 1
					this.countNum = this.completeNum
				}
			},
			registerBroa2() { // 仓位
				console.log("获取焦点")
			},
			destroyBroa2() {
				if(this.boxNum){
					this.completeNum = this.value4 * this.boxNum + this.value5 * 1
					this.countNum = this.completeNum
				}
			},
			goComplete(){
				this.$emit('change',this.completeNum)
			}
		}
	}
</script>

<style lang="less" scoped>

		.detail-info-boxs{
			background-color: #FFFFFF;
			position: relative;
			width: 710rpx;
			padding-top: 20rpx;
			padding-left: 20rpx;
			padding-bottom: 20rpx;
			border-radius: 20rpx;
			margin-bottom: 20rpx;
		}
		.top-detail{
			display: flex;
			padding-left: 9rpx;
			font-size: 28rpx;
			font-weight: bold;
			position: relative;
		}
		.task-types{
			width: 105rpx;
			height: 47rpx;
			border-style: solid;
			border-width: 1px;
			text-align: center;
			border-radius: 10rpx;
			color: #FFFFFF;
			margin-right: 10rpx;
			background-color: #00A7F6;
		}
		.pandian-task{
			padding-top: 2px;
			margin-right: 200rpx;
		}
		.right-reporto1{
			padding-top: 2px;
			color: #FF0000;
			position: absolute;
			right: 15rpx;
			font-weight: bold;
		}
		.text-input-box{
			display: flex;
			justify-content: space-between;
			align-items: center;
			margin-top: 20rpx;
			text-align: end;
			font-size: 28rpx;
			padding: 0 12rpx;
			font-family: PingFangSC-regular;
		
			input {
				font-size: 30rpx;
				width: 300rpx;
				height: 74rpx;
				border: 1px solid rgba(187, 187, 187, 100);
			}
		}
		.phc {
			text-align: center;
		}
		.confirm-button{
			margin-top: 30rpx;
			width: 650rpx;
			height: 94rpx;
			margin-left: 10rpx;
			color: rgba(255, 255, 255, 100);
			background-color: rgba(40, 138, 247, 100);
			border-radius: 20rpx;
			display: flex;
			justify-content: center;
			align-items: center;
			font-size: 40rpx;
		}
		.color-ba{
			background-color: #FFFFFF;
			border-radius: 20rpx;
			padding: 20rpx;
		}
</style>
