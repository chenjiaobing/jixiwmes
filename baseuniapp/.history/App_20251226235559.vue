
y<script>
	import { defineComponent, onLaunch, onShow, onHide } from 'vue'
	import { useStore } from 'vuex'
	import appUpdate from 'common/util/appUpdate.js'
	import { SUBJECT_COLOR } from "@/common/util/constants"
	
	let timer2 = null
	export default defineComponent({
		setup() {
			const store = useStore()
			
			onLaunch(() => {
				uni.getSystemInfo({
					success: function(e) {
						const appContext = getApp()._context
						const globalProperties = appContext.config.globalProperties

						// #ifdef APP-PLUS
						// 检测升级
						appUpdate()
						// #endif
						// #ifndef MP
						globalProperties.StatusBar = e.statusBarHeight
						if (e.platform == 'android') {
							globalProperties.CustomBar = e.statusBarHeight + 50
						} else {
							globalProperties.CustomBar = e.statusBarHeight + 45
						}
						// #endif

						// #ifdef MP-WEIXIN
						globalProperties.StatusBar = e.statusBarHeight
						let custom = wx.getMenuButtonBoundingClientRect()
						globalProperties.Custom = custom
						globalProperties.CustomBar = custom.bottom + custom.top - e.statusBarHeight
						// #endif

						// #ifdef MP-ALIPAY
						globalProperties.StatusBar = e.statusBarHeight
						globalProperties.CustomBar = e.statusBarHeight + e.titleBarHeight
						// #endif
					}
				})
				
				const appContext = getApp()._context
				const globalProperties = appContext.config.globalProperties
				
				// 全局属性
				globalProperties.NavBarColor = 'bg-gradual-blue'
				globalProperties.Radio_Check_Size = 'scale(0.7)'
				globalProperties.bannerList = [
					{id: 1, type: 'image', url: 'https://static.jeecg.com/upload/test/banner0_1595850438042.jpeg', link: ''},
					{id: 2, type: 'image', url: 'https://static.jeecg.com/upload/test/banner2_1595818081327.jpg', link: ''},
					{id: 3, type: 'image', url: 'https://static.jeecg.com/upload/test/oabanner-2_1595648520760.png', link: ''},
					{id: 4, type: 'image', url: 'https://static.jeecg.com/upload/test/banner5_1595818089013.jpeg', link: ''}
				]
				
				globalProperties.ColorList = [
					{ title: '嫣红', name: 'red', color: '#e54d42' },
					{ title: '桔橙', name: 'orange', color: '#f37b1d' },
					{ title: '明黄', name: 'yellow', color: '#fbbd08' },
					{ title: '橄榄', name: 'olive', color: '#8dc63f' },
					{ title: '森绿', name: 'green', color: '#39b54a' },
					{ title: '天青', name: 'cyan', color: '#1cbbb4' },
					{ title: '海蓝', name: 'blue', color: '#0081ff' },
					{ title: '姹紫', name: 'purple', color: '#6739b6' },
					{ title: '木槿', name: 'mauve', color: '#9c26b0' },
					{ title: '桃粉', name: 'pink', color: '#e03997' },
					{ title: '棕褐', name: 'brown', color: '#a5673f' },
					{ title: '玄灰', name: 'grey', color: '#8799a3' },
					{ title: '草灰', name: 'gray', color: '#aaaaaa' },
					{ title: '墨黑', name: 'black', color: '#333333' },
					{ title: '雅白', name: 'white', color: '#ffffff' }
				]
				
				function getdate() {
					if(timer2) {
						clearTimeout(timer2)
						timer2 = null
					}
					timer2 = setTimeout(() => {
						const now = new Date()
						const year = now.getFullYear()
						const month = now.getMonth() + 1
						const day = now.getDate()
						const hour = now.getHours()
						const minute = now.getMinutes()
						const second = now.getSeconds() < 10 ? `0${now.getSeconds()}` : now.getSeconds()
						const time = `${year}/${month}/${day}-${hour}:${minute}:${second}`
						store.commit("set_DATE_timer", time)
						getdate()
					}, 1000)
				}
				
				// 获取WATERMARK配置
				const WATERMARK = globalProperties.WATERMARK
				if(WATERMARK === "YES") {
					getdate()
				}
			})
			
			onShow(() => {
				if(uni.getStorageSync(SUBJECT_COLOR)) {
					const color = uni.getStorageSync(SUBJECT_COLOR).hex
					store.commit("skinPeeler", `--primary-color:${color}`)
				} else {
					const color = {
						hex: '#1890ff',
						rgba: { r: 24, g: 144, b: 255, a: 1 }
					}
					uni.setStorageSync(SUBJECT_COLOR, color)
					store.commit("skinPeeler", `--primary-color:${color.hex}`)
				}
				console.log('App Show')
			})
			
			onHide(() => {
				console.log('App Hide')
				clearTimeout(timer2)
				timer2 = null
			})
		}
	})
</script>

<style lang="scss">
	@import "uview-ui/index.scss";
</style>
<style lang="less">
	@import "plugin/colorui/main.css";
	@import "plugin/colorui/icon.css";
    @import "plugin/colorui/animation.css";
	@import "plugin/custom/index.css";
	@import url("static/iconfont/iconfont.css");
	Page {
		background-color: #FFFFFF;
	}
	view {
		box-sizing: border-box;
	}
	.nav-list {
		display: flex;
		flex-wrap: wrap;
		padding: 0px 40upx 0px;
		justify-content: space-between;
	}

	.nav-li {
		padding: 30upx;
		border-radius: 12upx;
		width: 45%;
		margin: 0 2.5% 40upx;
		background-image: url(https://cdn.nlark.com/yuque/0/2019/png/280374/1552996358352-assets/web-upload/cc3b1807-c684-4b83-8f80-80e5b8a6b975.png);
		background-size: cover;
		background-position: center;
		position: relative;
		z-index: 1;
	}

	.nav-li::after {
		content: "";
		position: absolute;
		z-index: -1;
		background-color: inherit;
		width: 100%;
		height: 100%;
		left: 0;
		bottom: -10%;
		border-radius: 10upx;
		opacity: 0.2;
		transform: scale(0.9, 0.9);
	}

	.nav-li.cur {
		color: #fff;
		background: rgb(94, 185, 94);
		box-shadow: 4upx 4upx 6upx rgba(94, 185, 94, 0.4);
	}

	.nav-title {
		font-size: 32upx;
		font-weight: 300;
	}

	.nav-title::first-letter {
		font-size: 40upx;
		margin-right: 4upx;
	}

	.nav-name {
		font-size: 28upx;
		text-transform: Capitalize;
		margin-top: 20upx;
		position: relative;
	}

	.nav-name::before {
		content: "";
		position: absolute;
		display: block;
		width: 40upx;
		height: 6upx;
		background: #fff;
		bottom: 0;
		right: 0;
		opacity: 0.5;
	}

	.nav-name::after {
		content: "";
		position: absolute;
		display: block;
		width: 100upx;
		height: 1px;
		background: #fff;
		bottom: 0;
		right: 40upx;
		opacity: 0.3;
	}

	.nav-name::first-letter {
		font-weight: bold;
		font-size: 36upx;
		margin-right: 1px;
	}

	.nav-li text {
		position: absolute;
		right: 30upx;
		top: 30upx;
		font-size: 52upx;
		width: 60upx;
		height: 60upx;
		text-align: center;
		line-height: 60upx;
	}

	.text-light {
		font-weight: 300;
	}

	@keyframes show {
		0% {
			transform: translateY(-50px);
		}

		60% {
			transform: translateY(40upx);
		}

		100% {
			transform: translateY(0px);
		}
	}

	@-webkit-keyframes show {
		0% {
			transform: translateY(-50px);
		}

		60% {
			transform: translateY(40upx);
		}

		100% {
			transform: translateY(0px);
		}
	}
	
	/*每个页面公共css */
	// 页面最外层盒子设置内边距
	.task-wrapper{
		padding: 0 28rpx;
	}
	// 页面上层任务详情外层盒子
	.task-top-info{
		margin-top: 30rpx;
	}
	// 每一行文字样式
	.info-detail{
		margin-top: 30rpx;
		padding: 0 12rpx;
		font-size: 28rpx;
		font-family: PingFangSC-regular;
		text {
				float: right;
			}
			
			input{
					 width: 336rpx;
					 height: 58rpx;
					 border: 1px solid rgba(187, 187, 187, 100);
			}
	}
	
	// 页面上方货物信息文字+扫描框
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
	// 物料类型样式（带边框）
	.border-goods-type{
		width: 695rpx;
		display: flex;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
		flex-wrap: wrap;
		justify-content: space-between;
	}
	//物料类型不带边框
	.no-border{
		width: 690rpx;
		margin: 20rpx 0;
		display: flex;
		flex-wrap: wrap;
		justify-content: space-between;
	}
	// 流程带边框
	.border-process{
		width: 695rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
	}
	// 底部确定按钮
	.confirm-btn {
		margin-top: 30rpx;
		width: 695rpx;
		height: 94rpx;
		color: rgba(255, 255, 255, 100);
		background-color: rgba(40, 138, 247, 100);
		border-radius: 20rpx;
		display: flex;
		justify-content: center;
		align-items: center;
		font-size: 40rpx;
	}
	// 中间位置--去什么地方取东西（大框）
	.task-location{
		width: 695rpx;
		height: 338rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		// line-height: 338rpx;
		justify-content: center;
		text-align: center;
		font-size: 40rpx;
		margin-top: 20rpx;
	}
	.sp-text{
		margin-top: 90rpx;
		font-size: 50rpx;
		line-height: 150rpx;
	}
	// 中间位置---去什么地方取东西（小框）
	.task-min-location{
		width: 695rpx;
		height: 212rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		text-align: center;
		line-height: 212rpx;
		font-size: 52rpx;
		margin-top: 30rpx;
		margin-bottom: 40rpx;
	}
	.sp-min{
		line-height: 100rpx;
		margin-top: 50rpx;
	}
	// 框内的文字+扫描输入框
	.inbox-text-input{
		width: 672rpx;
		height: 278rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
		display: flex;
		font-size: 52rpx;
		align-items: center;
		justify-content: space-around;
		input {
			width: 276rpx;
			height: 72rpx;
			border: 1px solid rgba(187, 187, 187, 100);
		
		}
	}
	// 盘点任务底部剩余任务框
	.footer-text{
		margin-top: 30rpx;
		font-size: 40rpx;
		text{
		  color: #FF0000
		}
	}
	.border-goods-type1{
		width: 695rpx;
		height: 500rpx;
		display: flex;
		border: 1px solid rgba(187, 187, 187, 100);
		margin-top: 30rpx;
		overflow-y: auto;
		flex-wrap: wrap;
		justify-content: space-between;
	}
</style>
