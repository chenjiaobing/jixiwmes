<template>
	<view class="task-wrapper">
		<view class="abnor-type">
			<button @tap="addAbnormalcondition(item)" :disabled="disabledFlag" class="abnor-item1" v-for="item in abnormalconditionList">
				{{item.unnormalName}}
			</button>
		</view>

		<unipoPup ref="popup" type="center">
			<view class="check-tip-box">
				<view class="image-container">
					<view class="info-detail">
						<input type="text"  placeholder="扫描/翻包仓位"
							style="text-align: center;margin-left: 30rpx; " v-model="binNo" />
					</view>
				</view>
				<view class="check-text">
					请输入异常数量
				</view>
				<view class="btn-container">
					<button type="default" class="no" @click="goCollect(0)">取消</button>
					<button type="default" class="yes" @click="goCollect(1)">确认</button>
				</view>
			</view>
		</unipoPup>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import api from '@/api/api.js';
	import tip from '@/common/util/tip.js';
	import unipoPup from '../../../components/uni-popup/uni-popup.vue'
	import {
		UPLOADPATH,ACCESS_TOKEN
	} from "@/common/util/constants"
	import { defineComponent, ref, reactive, onLoad } from 'vue';
	export default defineComponent({
		components: {
			unipoPup
		},
		setup() {
			const popup = ref(null);
			const objectNo = ref({});
			const abnormalconditionList = ref([]);
			const objListL = ref([]);
			const imageList = ref([]);
			const unnormal = ref({});
			const binNo = ref('');
			const baseIp = uni.getStorageSync('baseIp');
			const disabledFlag = ref(false);

			const getAbnormalcondition = () => {
				api.getAbnormalcondition(objectNo.value.taskType).then(res => {
					if(res.data.success){
						abnormalconditionList.value = res.data.result.records
					}
				})
			};

			const addAbnormalcondition = (item) => {
				disabledFlag.value = true
				console.log(objectNo.value,'我是单号')
				// 点击的时候添加一条选择异常原因
				let item1 = {
					linkNo: objectNo.value.linkNo,
					linkType: objectNo.value.linkType,
					linkLineItemNo: objectNo.value.lineItemNo,
					unnarmalType: item.taskType,
					unnarmalDesc: item.unnormalName
				}
				api.postAddAbnormalcondition(item1).then(res => {
					if(res.data.success){
						// tip.success('保存成功')
						console.log(res.data.result,'异常信息')

						if(objectNo.value.flag){
							uni.$store.commit('SET_SHFLAG',false)
						}

						let item = res.data.result
						onGetImgClick(item)
					}else{
						tip.error(res.data.message)
					}
				})
			};

			const openPopup = (item) => {
				unnormal.value = item
				if(item.unnormalName == '帐实不符'){
					popup.value.open()
				}else{
					addAbnormalcondition()
				}
			};

			const goCollect = (type) => {
				if (type == 0) {
					popup.value.close()
				} else {
					addAbnormalcondition()
					popup.value.close()
				}
			};

			const onGetImgClick = (item) => {
				uni.chooseImage({
				  sizeType: ['original'], //original 原图，compressed 压缩图，默认二者都有
				  sourceType: ['camera'], //album 从相册选图，camera 使用相机，默认二者都有。如需直接开相机或直接选相册，请只使用一个选项
				  success: res => {
					disabledFlag.value = false
					imageList.value = res.tempFilePaths[0]
					console.log('res',res)
					// console.log(this)
					uni.uploadFile({
					  url: `${baseIp}/sys/common/upload`, //接口

					  filePath: res.tempFilePaths[0],
					  formData: {
						linkNo:item.unnarmalNo,
						linkType:item.unnarmalType,
						biz: UPLOADPATH
					  },
					  name: 'file',
					  header:{
						'X-Access-Token':uni.getStorageSync(ACCESS_TOKEN)
					  },
					  file:res.tempFiles[0],
					  success: res => {
						// this.objList = JSON.parse(.data)
						tip.success('上传成功')
						setTimeout(function(){
							uni.navigateBack(1)
						},1500)
						if(objectNo.value.flag){
							uni.$store.commit('SET_SHFLAG',false)
						}
					  },
					  fail: err => {
						tip.error('上传失败')
					  }
					})
				  }
				})
			};

			onLoad((option) => {
				objectNo.value = JSON.parse(option.objectNo);
				getAbnormalcondition()
			});

			return {
				popup,
				objectNo,
				abnormalconditionList,
				objListL,
				imageList,
				unnormal,
				binNo,
				baseIp,
				disabledFlag,
				openPopup,
				goCollect,
				addAbnormalcondition,
				getAbnormalcondition,
				onGetImgClick
			};
		}
	})
</script>

<style lang="less" scoped>
	.abnor-con{
		font-size: 32rpx;
		color: rgba(16, 16, 16, 100);
		margin-top: 30rpx;
	}
	.abnor-type{
		margin-top: 30rpx;
		width: 690rpx;
		height: 374rpx;
		display: flex;
		flex-wrap: wrap;
		align-items: center;
		button {
			width: 318rpx;
			height: 104rpx;
			border-radius: 20rpx;
			color: rgba(255, 255, 255, 100);
			margin: 10rpx 13rpx;
			line-height: 104rpx;
		}
	}
	.abnor-item1,.abnor-item3,.abnor-item4{
		background-color: rgba(0, 93, 195, 100);
	}
	.abnor-item2,{
		background-color: rgba(240, 128, 75, 100);
	}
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


		input {
			font-size: 28rpx;
			width: 230rpx;
			height: 74rpx;
			border: 1px solid rgba(187, 187, 187, 100);
		}
	}

	.btn-container {
		display: flex;

		button {
			width: 202rpx;
			height: 94rpx;
			color: #FFFFFF;
			font-size: 40rpx;
		}
	}

	.check-text {
		font-size: 36rpx;
		text-align: center;
		margin-bottom: 40rpx;
	}

	.no {
		background-color: rgba(255, 0, 0, 100);

	}

	.yes {
		background-color: rgba(40, 138, 247, 100);
	}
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
