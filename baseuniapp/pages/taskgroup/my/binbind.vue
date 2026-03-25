<template>
	<view class="task-wrapper">
		<view class="text-input-box">
			<view class="info-detail">
				储位RFID：
			</view>
			<input :focus="isFocus" @focus="registerBroa" @blur="destroyBroa" type="text" v-model="binBind.binRfid" />
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				储位码：
			</view>
			<input :focus="isFocus1" @focus="registerBroa" type="text" v-model="binBind.binNo" />
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				托盘码：
			</view>
			<input :focus="isFocus2" type="text" v-model="binBind.stackNo" />
		</view>
		<view class="text-input-box">
			<view class="info-detail">
				托盘RFID：
			</view>
			<input :focus="isFocus3" @focus="registerBroa1" @blur="destroyBroa1" type="text" v-model="binBind.stackRfid" />
		</view>
		<view class="border-goods-type1">
			<view @click="goCheck(item)" v-for="(item,index) in rfidList" :key="index" :class="index%2 == 0 ? 'list' : 'list1'">
			{{item}}
			</view>
		</view>
		<view class="border-process">
			<taskmodule :scanProcess="flowList"></taskmodule>
		</view>
		<button @tap="tijiao" class="confirm-btn" :disabled="confirmStatus1" >
			绑定
		</button>
		<scan @getScanId='getScanId'></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import tip from '@/common/util/tip.js';
	import {debounce} from '@/common/util/tools.js';
	import scan from '@/components/scan.vue';
	import api from '@/api/api.js';
	import taskmodule from '../../../components/taskmodule/taskmodule.vue';
	import {
		TASK_TYPE,
		TASK_TYPES
	} from "@/common/util/constants"
	import { defineComponent, ref, reactive, onLoad, onShow, onHide, watch } from 'vue';
	export default defineComponent({
		components: {
			scan,
			taskmodule
		},
		setup() {
			// 响应式数据
			const flowList = ref([]);
			const binBind = reactive({
				binNo: '',
				binRfid: '',
				stackNo: '',
				stackRfid: ''
			});
			const isFocus = ref(false);
			const isFocus1 = ref(false);
			const isFocus2 = ref(false);
			const isFocus3 = ref(false);
			const index = ref(1);
			const rfidList = ref([]);
			const confirmStatus1 = ref(false);
			const objectNo = reactive({});

			// 方法定义
			const registerBroa = () => {
				console.log("获取焦点");
				index.value = 1;
			};

			const registerBroa1 = () => {
				console.log("获取焦点");
				index.value = 2;
			};

			const destroyBroa = () => {
				console.log("失去焦点");
			};

			const destroyBroa1 = () => {
				console.log("失去焦点");
			};

			const changeFocus = debounce((type) => {
				if(type == 1){
					isFocus.value = false;
					isFocus1.value = true;
				} else if(type == 2){
					isFocus1.value = false;
					isFocus2.value = true;
				} else if(type == 3){
					isFocus2.value = false;
					isFocus3.value = true;
				} else if(type == 4){
					isFocus3.value = false;
					isFocus.value = true;
				}
			}, 500);

			const goCheck = (item) => {
				console.log(item, index.value, '我被点击了');
				if(index.value == 1){ // 仓位
					binBind.binRfid = item;
				} else if(index.value == 2){ // 托盘码
					binBind.stackRfid = item;
				}
				if(index.value != 0) setTimeout(caler, 1000);
			};

			const goAbnormal = () => {
				objectNo.linkNo = binBind.binRfid;
				objectNo.linkType = 'chuweibangding';
				objectNo.taskType = 'chuweibangding';
				let item1 = JSON.stringify(objectNo);
				uni.navigateTo({
					url: '/pages/taskgroup/abnormalcondition/abnormalcondition?objectNo=' + item1
				});
			};

			const caler = () => {
				rfidList.value = [];
			};

			const getScanId = (id, newRssi) => {
				if (id) {
					rfidList.value.push(id);
					pickRfid(id);
				}
			};

			const getFlowList = () => {
				let param = {
					params: {
						listType: 'chuweibangding'
					}
				};
				api.getAction(param).then(res => {
					if(res.data.success){
						flowList.value = [];
						let arr = res.data.result.records;
						for(let i = 0; i < arr.length; i++){
							let flow = {};
							flow.status = i == 0 ? 2 : arr[i].query04;
							flow.title = arr[i].query02;
							flow.desc = arr[i].query03;
							flowList.value.push(flow);
						}
					}
				});
			};

			const pickRfid = (id) => {
				let preAll = uni.$store.getters.rfidPre;
				let flag = true;
				outer: for(let name in preAll){
					let arr = name.split(',');
					for(let i = 0; i < arr.length; i++){
						let item = arr[i];
						let pre = id.substring(0, item.length);
						if(item.indexOf(pre) != -1){
							flag = false;
							console.log(pre, 'pre');
							if(preAll[name] == 'TP'){
								index.value = 0;
								binBind.stackRfid = id;
								console.log(item, '托盘码');
								break outer;
							} else if(preAll[name] == 'SJ'){
								binBind.stackRfid = id;
								break outer;
							} else if(preAll[name] == 'KW'){
								binBind.binRfid = id;
								break outer;
							}
						} else {
							console.log(name, item, '前缀');
						}
					}
				}
				if(flag){
					tip.error('编码错误');
				}
			};

			const tijiao = () => {
				uni.$http.post('/busi/busiBinBind/add', binBind).then(res => {
					if(res.data.success){
						// 重置表单
						binBind.binNo = '';
						binBind.binRfid = '';
						binBind.stackNo = '';
						binBind.stackRfid = '';
						changeFocus(4);
						caler();
						tip.alert('保存成功','success');
					} else {
						tip.alert(res.data.message,'error');
					}
				});
			};

			// 生命周期钩子
			onLoad((option) => {
				getFlowList();
			});

			onShow(() => {
				uni.$off('scan');
				uni.$on('scan', function(data) {
					getScanId(data.code);
				});
			});

			onHide(() => {
				uni.$off('scan'); // 页面隐藏时销毁
			});

			// 监听
			watch(() => binBind.binNo, (newVal, oldVal) => {
				if(newVal){
					changeFocus(2);
				}
			});

			watch(() => binBind.binRfid, (newVal, oldVal) => {
				if(newVal){
					changeFocus(1);
				}
			});

			watch(() => binBind.stackNo, (newVal, oldVal) => {
				if(newVal){
					changeFocus(3);
				}
			});

			watch(() => binBind.stackRfid, (newVal, oldVal) => {
				if(newVal){ 
					changeFocus(4);
				}
			});

			const onNavigationBarButtonTap = () => {
				console.log('我被点击了');
				goAbnormal();
			};

			return {
				flowList,
				binBind,
				isFocus,
				isFocus1,
				isFocus2,
				isFocus3,
				index,
				rfidList,
				confirmStatus1,
				objectNo,
				registerBroa,
				registerBroa1,
				destroyBroa,
				destroyBroa1,
				changeFocus,
				goCheck,
				goAbnormal,
				caler,
				getScanId,
				getFlowList,
				pickRfid,
				tijiao,
				onNavigationBarButtonTap
			};
		}
	})
</script>

<style lang="less" scoped>
	.border-goods-type1 {
		width: 695rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
		flex-wrap: wrap;
		height: 350rpx;
		justify-content: space-between;
		overflow: auto;
	}

	.list {
		// border: 1px solid rgba(187, 187, 187, 100);
		line-height: 60rpx;
		font-size: 40rpx;
		background-color: #f7f2ed;
		padding-left: 10px;
	}

	.list1 {
		// border: 1px solid rgba(187, 187, 187, 100);
		line-height: 60rpx;
		font-size: 40rpx;
		background-color: #ffffff;
		padding-left: 10px;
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
