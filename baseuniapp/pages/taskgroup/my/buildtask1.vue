<template>
	<view class="task-wrapper">
		<view class="goodsCard">
			<view class="info-detail">供应商编码：{{buildColTask.supplierCode}}</view>
			<view class="info-detail">供应商名称：{{buildColTask.supplierName}}</view>
			<view class="info-detail">物料件号：{{buildColTask.materialCode}}</view>
			<view class="info-detail">物料名称：{{buildColTask.materialName}}</view>
			<view class="info-detail">每箱数量：{{buildColTask.eachDBoxNum}}</view>
			<view class="goodsCardBut" @tap="chooseMat()">选择物料</view>
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				领料单：
			</view>
			<view class="choose-material1" @tap="paizhao1()">{{buildColTask.linkNo ? '已上传': '拍照'}}</view>
		</view>
		
		<view class="text-input-box">
			<view class="info-detail">
				来料类型：
			</view>
			<view>
				<picker mode="selector" @change="changeImGoodsType($event)" :range-key="'text'" :range="range">
					<input type="text" placeholder="请选择"
						style="text-align: center;" v-model="imGoodstType"/>
				</picker>
			</view>
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				数量：
			</view>
			<input type="number" pattern="\d*"
			:focus="handleFocus" 
			@focus="registerBroa" 
			@blur="destroyBroa(0)"
			v-model="buildColTask.ngNum"/>
		</view>
		<view class="border-goods-type">
			<view v-if="!materialType || materialType.length == 0">
				<view class="con-title info-detail">
					领用备注:
				</view>
				<input class="con-text" v-model="buildColTask.ngOperDesc">
				</input>
			</view>
			<goodstype v-for="(item,index) in materialType" :key="index" v-bind="item" @goCheck='goCheck(item,flag)'>
			</goodstype>
		</view>
		<button class="confirm-btn" :disabled="butFlag" @tap="Complete" v-if="!materialType || materialType.length == 0 || lyType" >
			完成
		</button>
		<view class="border-process">
			<taskmodule :scanProcess="flowListCollect"></taskmodule>
		</view>
		<unipoPup ref="popup" type="center">
			<returnNum @change="changeNum"  v-bind="getTitleObj"></returnNum>
		</unipoPup>
		<scan></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import returnNum from '@/components/returnNum/returnNum.vue'
	import unipoPup from '@/components/uni-popup/uni-popup.vue'
	import tip from '@/common/util/tip.js';
	import api from '@/api/api.js';
	import scan from '@/components/scan.vue';
	import { getTitleObj } from '@/common/util/tools.js';
	import {
		SYS_ALL_DICT_ITEMS,
		UPLOADPATH,
	} from "@/common/util/constants";
	import { defineComponent, ref, reactive, onLoad, onShow, onHide } from 'vue';
	export default defineComponent({
		components: {
			scan,
			returnNum,
			unipoPup
		},
		setup() {
			// 响应式数据
			const buildColTask = reactive({
				materialCode: '',
				materialName: '',
				ngOperDesc:'',
				supplierCode:'',
				supplierName:'',
				eachDBoxNum: 0, // 每箱数量
				ngNum: 0,
				attr1: '',
				warehouseCode:'100',
				unit:'个',
				lyType:'领用'
			});
			const handleFocus = ref(false);
			const range = ref(uni.getStorageSync(SYS_ALL_DICT_ITEMS).im_Goods_Type);
			const lyType = ref(false);
			const value = ref(0);
			const status = ref('1');
			const index = ref(0);
			const butFlag = ref(false);
			const materialType = ref([]);
			const imGoodstType = ref('');
			const flowListCollect = ref([{
					status: 2,
					title: '点击选择物料，带出物料编号、物料名称、单位和批次',
				},
				{
					status: 3,
					title: '选择领用原因',
				},
				{
					status: 3,
					title: '输入领用备注，非必填,完成后提交并拍照',
				},
			]);
			const flag = ref(0);
			const getTitleObj = ref({});
			const popup = ref(null);
			const rfidList = ref([]);

			// 方法定义
			const changeImGoodsType = (e) => {
				imGoodstType.value = range.value[e.detail.value].text;
				buildColTask.attr1 = range.value[e.detail.value].value;
			};

			const registerBroa = (index) => {
				console.log("获取焦点");
				getTitleObj.value = getTitleObj('供应商编码', buildColTask.supplierCode, buildColTask.materialCode, buildColTask.materialName, buildColTask.eachDBoxNum);
				popup.value.open();
			};

			const destroyBroa = (index) => {
				console.log("失去焦点");
				if(index == 0){
					handleFocus.value = false;
				}
			};

			const changeNum = (num) => {
				buildColTask.ngNum = num;
				popup.value.close();
			};

			const getScrapList = () => {
				uni.$http.get('/ot/otLyNgreason/list',{
					params:{
						attr5: buildColTask.lyType
					}
				}).then(res => {
					if (res.data.success) {
						flag.value++;
						materialType.value = [];
						let arr = res.data.result.records;
						for (let i = 0; i < arr.length; i++) {
							let item = {
								num: '',
								unit: '',
								name: arr[i].ngDesc
							};
							item.str = arr[i];
							materialType.value.push(item);
						}
					} else {
						tip.alert('操作失败', 'error');
					}
				});
			};

			const getScanId = (id, newRssi) => {
				if (id) {
					rfidList.value.push(id);
				}
			};

			const chooseMat = () => {
				console.log('我是选择物料');
				uni.navigateTo({
					url:'/pages/taskgroup/my/materialInfo1?lyType='+buildColTask.lyType
				});
			};

			const goCheck = (item, flagVal) => {
				// console.log('我再次被点击了')
				let HandleAdvice = item.str;
				buildColTask.operDesc = HandleAdvice.operDesc;
				buildColTask.operNo = HandleAdvice.operNo;
				console.log(buildColTask,'处理建议添加');
				materialType.value = [];
			};

			const Complete = () => {
				if(!buildColTask.ngNum){
					tip.error('请填写数量！');
					return;
				}
				if(!buildColTask.materialCode){
					tip.error('请选择物料！');
					return;
				}
				butFlag.value = true;
				uni.$http.post('/ot/otLyTask/add',buildColTask).then(res => {
					if(res.data.success){
						// this.paizhao(res.data.result)
						uni.showToast({
							title: '操作成功',
							icon: 'none'
						});
						setTimeout(function(){
							uni.navigateBack(1);
						},1500);
					}else{
						butFlag.value = false;
						tip.alert(res.data.message,'error');
					}
				});
			};

			const paizhao1 = () => {
				let imgUrl;
				let baseUrl = uni.getStorageSync('baseIp');
				uni.chooseImage({
					  count: 5,
					  sizeType: ['original', 'compressed'],
					  sourceType: ['camera','album'], //这要注意，camera打开拍照，album是打开手机相册
					  success: (res)=> {
						  uni.showLoading({
								title: "上传中...",
								mask: true
						  });
						  uni.uploadFile({
								url: baseUrl + '/sys/common/upload',
								filePath: res.tempFilePaths[0],
								name: 'file',
								formData: {
									linkLineItemNo: '10',
									biz: UPLOADPATH
								},
								success: (uploadFileRes) => {
									uni.hideLoading();
									let temp = JSON.parse(uploadFileRes.data);
									if (temp.success) {
										uni.showToast({
											title: '上传成功~',
											icon: 'none'
										});
										console.log("图片上传成功",temp);
										buildColTask.linkNo = temp.message;
										handleFocus.value = true;
									} else {
										uni.showToast({
											title: '上传失败~',
											icon: 'none'
										});
									}
								}
						  });
					  
					  }
				});
				return imgUrl;
			};

			const paizhao = (item) => {
				let baseUrl = uni.getStorageSync('baseIp');
				uni.chooseImage({
					  count: 5,
					  sizeType: ['original', 'compressed'],
					  sourceType: ['camera','album'], //这要注意，camera打开拍照，album是打开手机相册
					  success: (res)=> {
						  uni.showLoading({
								title: "上传中...",
								mask: true
						  });
						  uni.uploadFile({
								url: baseUrl + '/sys/common/upload',
								filePath: res.tempFilePaths[0],
								name: 'file',
								formData: {
									linkNo: item.taskNo,
									linkType: item.taskType,
									linkLineItemNo: '10',
									biz: UPLOADPATH
								},
								success: (uploadFileRes) => {
									uni.hideLoading();
									butFlag.value = false;
									let temp = JSON.parse(uploadFileRes.data);
									if (temp.success) {
										uni.showToast({
											title: '上传成功~',
											icon: 'none'
										});
										setTimeout(function(){
											uni.navigateBack(1);
										},1500);
									} else {
										uni.showToast({
											title: '上传失败~',
											icon: 'none'
										});
									}
								}
						  });
					  
					  }
				});
			};

			// 生命周期钩子
			onLoad(() => {
				getScrapList();
			});

			onShow(() => {
			});

			onHide(() => {
				uni.$off('scan'); // 页面隐藏时销毁
			});

			return {
				buildColTask,
				handleFocus,
				range,
				lyType,
				value,
				status,
				index,
				butFlag,
				materialType,
				imGoodstType,
				flowListCollect,
				flag,
				getTitleObj,
				popup,
				rfidList,
				changeImGoodsType,
				registerBroa,
				destroyBroa,
				changeNum,
				getScrapList,
				getScanId,
				chooseMat,
				goCheck,
				Complete,
				paizhao1,
				paizhao
			};
		}
	})
</script>

<style lang="less" scoped>
    .choose-material{
		width: 144rpx;
		margin-top: 10rpx;
		line-height: 64rpx;
		margin-left: 550rpx;
		font-size:28rpx;
		background-color: rgba(40, 138, 247, 100);
		color: rgba(255, 255, 255, 100);
		border-radius: 20px;
		text-align: center;
	}
	.con-title{
		font-size: 28rpx;
		margin-left: 20rpx;
		margin-top: 15rpx;
	}
	.con-text{
		border: 1px solid rgba(187, 187, 187, 100);
		height: 210rpx;
		width: 634rpx;
		margin: 15rpx 15rpx 20rpx 26rpx;
	}
	.goodsCard{
		position: relative;
		margin: 10rpx 10rpx;
		padding: 10rpx 10rpx;
		line-height: 50rpx;
		border: 1px solid #c3c6c7;
	}
	.goodsCardBut{
		position:absolute;
		right:20rpx;
		bottom: 10rpx;
		width: 144rpx;
		// margin-top: 10rpx;
		line-height: 64rpx;
		// margin-left: 550rpx;
		font-size:28rpx;
		background-color: rgba(40, 138, 247, 100);
		color: rgba(255, 255, 255, 100);
		border-radius: 20px;
		text-align: center;
	}
	.goodsCardNum{
		position:absolute;
		right:0rpx;
		top: 10rpx;
		// width: 144rpx;
		// margin-top: 10rpx;
		line-height: 64rpx;
		// margin-left: 550rpx;
		font-size:48rpx;
		// background-color: rgba(40, 138, 247, 100);
		color: #771cff;
		border-radius: 20px;
		text-align: center;
	}
    .choose-material1{
		width: 144rpx;
		// margin-top: 10rpx;
		line-height: 64rpx;
		// margin-left: 550rpx;
		font-size:28rpx;
		background-color: rgba(40, 138, 247, 100);
		color: rgba(255, 255, 255, 100);
		border-radius: 20px;
		text-align: center;
	}
	// 为每个字段添加操作提示样式
	.info-detail {
		position: relative;
		margin: 10rpx 0;
		padding-right: 30rpx;
		
		&::after {
			content: "i";
			position: absolute;
			right: 0;
			top: 50%;
			transform: translateY(-50%);
			width: 24rpx;
			height: 24rpx;
			background-color: #409EFF;
			color: white;
			border-radius: 50%;
			font-size: 16rpx;
			text-align: center;
			line-height: 24rpx;
			cursor: help;
		}
	}
</style>