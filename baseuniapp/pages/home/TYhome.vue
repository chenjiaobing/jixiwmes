<template>
	<view class="TYhome">
		<!-- 头部 -->
		<view class="title">
			<image src="../../static/icon-login.png" mode="" @click="loginClick"></image>
			<view class=""> WMS </view>
			<text :class="['iconfont','icon-xiaoxi-tianchong',$store.state.newsCount != 0?'after':'']" @click="xiaoxiClick"/>
		</view>
		<scroll-view scroll-y="true" class="TYhome_body">
			<!-- banner轮播图 -->
			<view class="banner">
				<swiper class="swiper" :interval="3000" :duration="500" indicator-dots indicator-color="#ffffff"
					indicator-active-color="#5A71FF">
					<swiper-item v-for="(item, index) in bannerList" :key="index">
						<image :src="itemImg(item.wfUrl)" alt="" />
					</swiper-item>
				</swiper>
			</view>
			<!-- 消息 -->
			<view class="message">
				<text :class="['iconfont','icon-laba','']" />
				<view class="msg_text">{{$store.state.newsStr}}</view>
			</view>
			<!-- 预警 -->
			<view class="warning">
				<view class="warning_title">
					预警
				</view>
				<view class="warning_body">
					<swiper class="warning_body_swiper" indicator-dots indicator-color="#99A2D8"
						indicator-active-color="#5A71FF">
						<swiper-item v-for="(item, index) in warningList" :key="index">
							<view class="warning_body_item" v-for="v in item"
								:class="['hong_back']">
								<view class="warning_body_item_p">{{v.query05}}</view>
								<view class="warning_body_item_p1">{{v.query06}}</view>
								<view class="warning_body_item_p2">{{v.query07}}</view>
								<view class="warning_body_item_p3">{{v.query08}}</view>
							</view>
						</swiper-item>
					</swiper>
				</view>
			</view>
			<!-- 占位块 -->
			<view class="zw_div"></view>
			<!-- 快捷按钮 -->
			<view class="Shortcut">
				<swiper class="Shortcut_swiper">
					<swiper-item v-for="(item, index) in ShortcutButtonList" :key="index">
						<view class="Shortcut_item" v-for="v in item" :key="v.appmodelName" @click="goPage(v)">
							<image :src="itemImg(v.picture)" mode=""></image>
							<view class="">{{v.appmodelName}}</view>
						</view>
					</swiper-item>
				</swiper>
			</view>
			<!-- 占位块 -->
			<view class="zw_div"></view>
			<!-- 提示 -->
			<view class="hint">
				<swiper class="hint_swiper" indicator-dots indicator-color="#99A2D8" indicator-active-color="#5A71FF">
					<swiper-item v-for="(item, index) in hintList" :key="index">
						<view class="hint_item">
							<image :src="itemImg(item.wfUrl)" mode=""></image>
							<view class="hint_item_right">
								<view class="">{{item.moduleName}}</view>
								<view class="hint_item_right_text">{{item.remark}}</view>
							</view>
						</view>
					</swiper-item>
				</swiper>
			</view>
			<!-- 占位块 -->
			<view class="zw_div"></view>
			<!-- 视频教学 -->
			<view class="warning">
				<view class="warning_title">
					视频教学
				</view>
				<view class="warning_body">
					<swiper class="warning_body_swiper">
						<swiper-item v-for="(item, index) in SPList" :key="index">
							<view class="warning_body_item warning_body_item2" v-for="(v,i) in item" style="position: relative;" @click="videoClick(v,index,i)">
								<text :class="['iconfont','icon-player-fill','icon-bofang2']"/>
								<view>{{v.moduleName}}</view>
							</view>
						</swiper-item>
					</swiper>
					<!-- <swiper class="warning_body_swiper"  v-if="videoCoverPath.length == 0">
						<swiper-item v-for="(item, index) in SPList" :key="index">
							<view class="warning_body_item" v-for="(v,i) in item" style="position: relative;">
								<video :ref="'video'+index+i" class="video" :src="itemImg(v.wfUrl)"
									:enable-progress-gesture="false" :show-play-btn="false" :controls="false"
									muted></video>
								<view style="width: 100%;height: 100%;position: absolute;top: 0;left: 0;z-index: 1; display: flex;align-items: center;justify-content: center;"
									@click="videoClick(v,index,i)">
									<text :class="['iconfont','icon-bofang','']" style="font-size: 30rpx;"/>
								</view>
							</view>
						</swiper-item>
					</swiper>
					<swiper class="warning_body_swiper"  v-else>
						<swiper-item v-for="(item, index) in videoCoverPath" :key="index">
							<view class="warning_body_item" v-for="(v,i) in item" style="position: relative;">
								<image :src="v" mode="" class="video"></image>
								<view style="width: 100%;height: 100%;position: absolute;top: 0;left: 0;z-index: 1; display: flex;align-items: center;justify-content: center;"
									@click="videoClick(v,index,i)">
									<text :class="['iconfont','icon-bofang','']" style="font-size: 90rpx;color: #fff;" />
								</view>
							</view>
						</swiper-item>
					</swiper> -->
				</view>
			</view>
			<!-- 占位块 -->
			<view class="zw_div"></view>
			<!-- 入库出库 -->
			<view class="DATA">
				<view class="title">
					<view :class="DATAIndex == 2?'active':''" @click="DATAIndex = 1">入库</view>
					<view :class="DATAIndex == 1?'active':''" @click="DATAIndex = 2">出库</view>
				</view>
				<view class="DATA_body" v-show="DATAIndex == 1">
					<view class="DATA_title">
						<view class="orderNo">入库单号</view>
						<view class="">计划数量</view>
						<view class="">完成/未完成</view>
					</view>
				</view>
				<scroll-view v-show="DATAIndex == 1" scroll-y="true" class="DATA_body_content">
					<view class="DATA_body_content_item" v-for="item in RKlist">
						<view class="orderNo"><text>{{item.query05}}</text><view>({{item.query06}})</view></view>
						<view class="">{{item.query07}}</view>
						<view class="num">
							<view class="">{{item.query08}}/{{item.query09}}</view>
						</view>
					</view>
				</scroll-view>

				<view class="DATA_body" v-show="DATAIndex == 2">
					<view class="DATA_title">
						<view class="orderNo">出库单号</view>
						<view class="">计划数量</view>
						<view class="">完成/未完成</view>
					</view>
				</view>
				<scroll-view v-show="DATAIndex == 2" scroll-y="true" class="DATA_body_content">
					<view class="DATA_body_content_item" v-for="item in CKlist">
						<view class="orderNo"><text>{{item.query05}}</text><view>({{item.query06}})</view></view>
						<view class="">{{item.query07}}</view>
						<view class="num">
							<view class="">{{item.query08}}/{{item.query09}}</view>
						</view>
					</view>
				</scroll-view>
			</view>
			<!-- 占位块 -->
			<view class="zw_div"></view>
		</scroll-view>
	</view>
</template>

<script>
	import { USER_INFO } from "@/common/util/constants"
	import { defineComponent, ref, computed, onShow, onMounted, getCurrentInstance, useStore } from 'vue'
	import api from '@/api/api.js'
	// #ifdef APP-PLUS
	const VideoCover = uni.requireNativePlugin('GT-VideoCover_Picture');
	// #endif
	export default defineComponent({
		name: "TYhome",
		setup() {
			const store = useStore()
			const instance = getCurrentInstance()
			const globalProperties = instance.appContext.config.globalProperties
			
			// 响应式数据
			const DATAIndex = ref(1)
			const coverList = ref([])
			const userInfo = ref(uni.getStorageSync(USER_INFO))
			const bannerList = ref([])
			const ShortcutButtonList = ref([])
			const hintList = ref([])
			const videoCoverPath = ref([])
			const warningList = ref([])
			const SPList = ref([])
			const RKlist = ref([])
			const CKlist = ref([])
			
			// 计算属性
			const itemImg = computed(() => {
				return (a) => {
					return api.getFileAccessHttpUrl(a)
				}
			})
			
			// 方法
			const uInputClick2 = () => {
				globalProperties.$http.get('/sys/dict/getDictItems/BRCQRJIEXI').then(res => {
					if (res.data.result.length > 0) {
						uni.setStorageSync('BRCQRJIEXI', JSON.stringify(res.data.result));
					}
				})
				let data = {
					params:{listType:'sx_chaxunwuliao_chanye',query02:'PMZ'}
				}
				globalProperties.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						let a = []
						res.data.result.records.map(item=>{
							a.push(item.query01)
						})
						uni.setStorageSync('sx_chaxunwuliao_chanye', JSON.stringify(a));
					}
				})
				let data2 = {
					params:{listType:'sx_chaxunwuliao_chanye',query02:'PMC'}
				}
				globalProperties.$http.get('/base/lwpdaGapi/getList',data2).then(res => {
					if(res.data.success){
						let a = []
						res.data.result.records.map(item=>{
							a.push(item.query01)
						})
						uni.setStorageSync('sx_chaxunwuliao_PMC', JSON.stringify(a));
					}
				})
				let data3 = {
					params:{
						listType:'sx_PMZ_wu_liao_guan_xi',
						query02:'PMC',
					}
				}
				globalProperties.$http.get('/base/lwpdaGapi/getList',data3).then(res => {
					if(res.data.success){
						let a = []
						res.data.result.records.map(item=>{
							a.push({query01:item.query01,query02:item.query02})
						})
						uni.setStorageSync('sx_PMZ_wu_liao_guan_xi', JSON.stringify(a));
					}
				})
			}
			
			const loginClick = () => {
				uni.navigateTo({
					url: '/pages/newPro/mine/mine?type=TY'
				});
			}
			
			const xiaoxiClick = () => {
				uni.navigateTo({
					url: '/pages/newPro/message/message?type=TY'
				});
			}
			
			const getMessage = (e) => {
				globalProperties.$http.get('/sys/sysAnnouncementSend/getMyAnnouncementSend').then(res => {
					if (res.data.success && res.data.result.records.length != 0) {
						store.commit("SET_NEWS_STR", res.data.result.records[0].msgAbstract)
					}
				})
			}
			
			// 点击跳转页面
			const goPage = (e) => {
				uni.navigateTo({
					url: e.route
				})
			}
			
			// 获取入库数据
			const getRKList = () => {
				let data = {
					params:{
						listType:"PDASYRK",
						query02:'PDASYRK',
						query03:'PDASYRK',
					}
				}
				globalProperties.$http.get('/base/lwpdaGapi/getList',data).then(res => {
							if(res.data.success) {
								RKlist.value = res.data.result.records
								getdistCode()
							}
					})
			}
			
			// 获取预警数据
			const getWarningList = () => {
				let data = {
					params:{
						listType:"PDASYWARNING",
						query02:'PDASYWARNING',
						query03:'PDASYWARNING',
					}
				}
				globalProperties.$http.get('/base/lwpdaGapi/getList',data).then(res => {
							if(res.data.success) {
								warningList.value = convertTo2DArray(res.data.result.records, 3)
							}
					})
			}
			
			// 获取出库数据
			const getCKList = () => {
				let data = {
					params:{
						listType:"PDASYCK",
						query02:'PDASYCK',
						query03:'PDASYCK',
					}
				}
				globalProperties.$http.get('/base/lwpdaGapi/getList',data).then(res => {
							if(res.data.success) {
								CKlist.value = res.data.result.records
								getdistCode2()
							}
					})
			}
			
			// 获取入库数据字典
			const getdistCode = () => {
				globalProperties.$http.get('/sys/dict/getDictItems/order_type').then(res => {
					if (res.data.result.length > 0) {
						RKlist.value.map((item,index)=>{
							res.data.result.map((v,i)=>{
								if(item.query06 == v.value){
									item.query06 = v.title
								}
							})
						})
				}
			})
			}
			
			// 获取出库数据字典
			const getdistCode2 = () => {
				globalProperties.$http.get('/sys/dict/getDictItems/order_types').then(res => {
					if (res.data.result.length > 0) {
						CKlist.value.map((item,index)=>{
							res.data.result.map((v,i)=>{
								if(item.query06 == v.value){
									item.query06 = v.title
								}
							})
						})
				}
			})
			}
			
			// 获取操作按钮
			const getShortcutButton = () => {
				let data = {
					params:{type:'BDT'},
				}
				globalProperties.$http.get('/wmsapi/wmsapp/appfunctionList',data).then(res => {
					if (res.data.success) {
						ShortcutButtonList.value = convertTo2DArray(res.data.result, 8)
						// this.getTaskNum()
					}
				})
			}
			
			// 点击视频
			const videoClick = (e, index, i) => {
				console.log(e, index, i);
				let item = SPList.value[index][i]
				console.log(item);
				uni.navigateTo({
					url: '/pages/home/videoPlay?item=' + JSON.stringify(item) 
				});
			}
			
			// 获取操作视频
			const fetchVideoData = () => {
				if (!userInfo.value.sysRoles) return
				let data = {
					type: 'CZSP',
					pageNo: 1,
					pageSize: 100
					// role: this.userInfo.sysRoles[0].roleCode
				}
				globalProperties.$http.get('/wmsConfig/comconfWf/list', {data}).then(res => {
					if (res.data.success) {
						// #ifdef APP-PLUS
						res.data.result.records.map((item,index)=>{
							let vi = itemImg.value(item.wfUrl)
							VideoCover.handleLocalVideo({
								videoPath: vi,  //视频路径
								imagePath: 'VideoCover',  //图片保存文件夹名称
								imageName: 'test'+(new Date()).getTime()+'.jpg', //图片保存名称
								coverTime: '2',//截取视频当前时间的图片作为封面，单位：秒
							},(ret)=>{
								if (ret && ret.code == 200) {
									videoCoverPath.value.push(ret.coverPath);
								}
								if(index == (res.data.result.records.length-1)){
									videoCoverPath.value = convertTo2DArray(videoCoverPath.value, 3)
									console.log(videoCoverPath.value);
								}
							})
						})
						// #endif
						SPList.value = convertTo2DArray(res.data.result.records, 3)
					}
				})
			}
			
			// 获取Banner轮播图
			const fetchBannerData = () => {
				if (!userInfo.value.sysRoles) return
				let data = {
					type: 'banner',
					pageNo: 1,
					pageSize: 100
					// role: this.userInfo.sysRoles[0].roleCode
				}
				globalProperties.$http.get('/wmsConfig/comconfWf/list', {data}).then(res => {
					if (res.data.success) {
						bannerList.value = res.data.result.records
					}
				})
			}
			
			// 获取提示
			const fetchHintData = () => {
				if (!userInfo.value.sysRoles) return
				let data = {
					type: 'TISI',
					pageNo: 1,
					pageSize: 100
					// role: this.userInfo.sysRoles[0].roleCode
				}
				globalProperties.$http.get('/wmsConfig/comconfWf/list', {data}).then(res => {
					if (res.data.success) {
						hintList.value = res.data.result.records
					}
				})
			}
			
			// 把一维数组改成二维数组
			const convertTo2DArray = (arr, size) => {
				const result = [];
				for (let i = 0; i < arr.length; i += size) {
					result.push(arr.slice(i, i + size));
				}
				return result;
			}
			
			// 生命周期钩子
			onShow(() => {
				// onShow 逻辑
			})
			
			onMounted(() => {
				uInputClick2()
				fetchVideoData();
				fetchBannerData();
				fetchHintData()
				getShortcutButton();
				getMessage()
				getRKList()
				getCKList()
				getWarningList()
			})
			
			return {
				DATAIndex,
				coverList,
				userInfo,
				bannerList,
				ShortcutButtonList,
				hintList,
				videoCoverPath,
				warningList,
				SPList,
				RKlist,
				CKlist,
				itemImg,
				loginClick,
				xiaoxiClick,
				goPage,
				videoClick
			}
		}
	})
</script>

<style scoped lang="less">
	@import url('./Tyhome.less'); 
</style>
