<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('设置')" :showRight="false"></titleBar>
		<view class="unerlist_s">
			<view class="unerlist" v-for="(item,index) in list" @click="unerClick(item)">
				<view class="left">
					<view class="">{{item.title}}</view>
				</view>
				<view class="right">
					<image v-if="item.type == 'img'" class="unerIMG" :src="userList[item.key]" mode=""></image>
					<view  v-else-if="item.type == 'text'" class="">{{userList[item.key]}}</view>
					<view  v-else class="">{{userList[item.key]== 1?'男':'女'}}</view>
					<text v-if="item.click" :class="['iconfont','icon-xiangyoujiantou','jiantou']"/>
				</view>
			</view>
		</view>
		<view class="unerlist2" @click="subjectColor">
			<view class="left">
				<view class="">{{$t('主题色')}}</view>
			</view>
			<view class="right">
				<view class="color" :style="{background: color}"></view>
				<text :class="['iconfont','icon-xiangyoujiantou','jiantou']"/>
			</view>
		</view>

		<view class="unerlist2" @click="changePassword">
			<view class="left">
				<view class="">{{$t('修改密码')}}</view>
			</view>
			<view class="right">
				<text :class="['iconfont','icon-xiangyoujiantou','jiantou']"/>
			</view>
		</view>
		<uni-popup type='center' animation :mask-click="false" ref="popup">
			<view class="popup">
				<view class="title">{{$t('修改密码')}}</view>
				<view class="input">
					<view class="">{{$t('旧密码')}}</view>
					<input type="password" v-model="pass.oldpassword" :placeholder="$t('请输入旧密码')" placeholder-class="pcs">
				</view>
				<view class="input">
					<view class="">{{$t('新密码')}}</view>
					<input type="password" v-model="pass.password" :placeholder="$t('请输入新密码')" placeholder-class="pcs">
				</view>
				<view class="input">
					<view class="">{{$t('确认密码')}}</view>
					<input type="password"  v-model="pass.confirmpassword" :placeholder="$t('请输入确认密码')" placeholder-class="pcs">
				</view>
				<view class="but_t">
					<view class="Close" @click="isClose">{{$t('取消')}}</view>
					<view class="" @click="passConfirm">{{$t('确认')}}</view>
				</view>
			</view>
		</uni-popup>
		<tColorPicker ref="colorPicker" :color="colorRgba" :confirm="confirm"></tColorPicker>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import {
		USER_INFO,
		SUBJECT_COLOR
	} from "@/common/util/constants"
	import tip from '@/common/util/tip.js'
	import tColorPicker from '@/components/t-color-picker/t-color-picker.vue'
	export default {
		data() {
			return {
				userList: {},
				colorRgba: {
					r: 255,
					g: 0,
					b: 0,
					a: 0.6
				},
				color: '',
				pass:{},
				list:[
					{
						title:this.$t('头像'),
						key:'avatar',
						type:'img',
						click:false
					},
					{
						title:this.$t('账号'),
						key:'username',
						type:'text',
						click:false
					},
					{
						title:this.$t('姓名'),
						key:'realname',
						type:'text',
						click:false
					},
					{
						title:this.$t('生日'),
						key:'birthday',
						type:'text',
						click:false
					},
					{
						title:this.$t('性别'),
						key:'sex',
						type:'sex',
						click:false
					},
					{
						title:this.$t('邮箱'),
						key:'email',
						type:'text',
						click:false
					},
					{
						title:this.$t('手机号'),
						key:'phone',
						type:'text',
						click:false
					},
				]
			}
		},
		components: {
			tColorPicker,
		},
		onShow() {
			this.userList = uni.getStorageSync(USER_INFO)
			this.colorRgba = uni.getStorageSync(SUBJECT_COLOR).rgba
			this.color = uni.getStorageSync(SUBJECT_COLOR).hex
		},
		methods: {
			unerClick(item){
				if(!item.click) return 
				uni.navigateTo({
					url:`/pages/newPro/mine/setProperty?item=${JSON.stringify(item)}`
				})
			},
			subjectColor() {
				this.$refs.colorPicker.open()
			},
			confirm(e) {
				uni.setStorageSync(SUBJECT_COLOR, e)
				this.colorRgba = e.rgba
				this.color = e.hex
				this.$store.commit("skinPeeler",`--primary-color:${this.color}`)
			},
			passConfirm(){
				if(!this.pass.oldpassword) return tip.toast(this.$t('请输入旧密码'))
				if(!this.pass.password) return tip.toast(this.$t('请输入新密码'))
				if(!this.pass.confirmpassword) return tip.toast(this.$t('请输入确认密码'))
				if(this.pass.password.length < 6) return tip.toast(this.$t('密码长度不能低于6为字符'))
				if(this.pass.password != this.pass.confirmpassword) return tip.toast(this.$t('新密码与确认密码不一致请确认'))
				let params = {
					...this.pass,
					username: this.userList.username
				}
				this.$http.put('sys/user/updatePassword',params).then((res)=>{
					tip.toast(res.data.message)
					this.isClose()
				})
			},
			isClose() {
				this.pass = {}
				this.$refs.popup.close()
			},
			changePassword(){
				this.$refs.popup.open()
			}
		}
	}
</script>

<style lang="less" scoped>
	.content {
		width: 100%;
		height: 100vh;
		background-color: rgba(247, 247, 247, 100);
		.unerlist_s {
			background-color: #fff;
			padding-left: 30rpx;
		}

		.unerlist {
			width: 100%;
			display: flex;
			min-height: 80rpx;
			justify-content: space-between;
			align-items: center;
			background-color: #fff;
			font-size: 28rpx;
			padding: 10rpx 30rpx 10rpx 0rpx;
			border-bottom: 2rpx solid #e3e3e3;

			&:last-child {
				border-bottom: 0
			}

			.left {
				display: flex;
				justify-content: center;
				align-items: center;
				font-size: 28rpx;
			}

			.right {
				display: flex;
				align-items: center;
				justify-content: center;
				color: #333;

				view {
					margin-right: 20rpx;
				}

				.unerIMG {
					width: 80rpx;
					height: 80rpx;
					margin: 0 20rpx;
					border-radius: 10rpx;
					border: 2rpx solid #e3e3e3;
				}

				.jiantou {
					width: 20rpx;
					height: 30rpx;
				}
			}
		}

		.unerlist2 {
			width: 100%;
			display: flex;
			min-height: 80rpx;
			justify-content: space-between;
			align-items: center;
			background-color: #fff;
			font-size: 28rpx;
			padding: 10rpx 30rpx;
			margin-top: 20rpx;

			.color {
				width: 30rpx;
				height: 30rpx;
				border-radius: 5rpx;
			}

			.left {
				display: flex;
				justify-content: center;
				align-items: center;
				font-size: 28rpx;
			}

			.right {
				display: flex;
				align-items: center;
				justify-content: center;
				color: #333333;

				view {
					margin-right: 20rpx;
				}

				.unerIMG {
					width: 80rpx;
					height: 80rpx;
					margin: 0 20rpx;
					border-radius: 10rpx;
					border: 2rpx solid #e3e3e3;
				}

				.jiantou {
					width: 20rpx;
					height: 30rpx;
				}
			}
		}
		.popup {
			background-color: #fff;
			width: 600rpx;
			padding: 20rpx;
			border-radius: 20rpx;
			font-size: 28rpx;
			.title {
				height: 70rpx;
				line-height: 70rpx;
				text-align: center;
				font-size: 36rpx;
			}
			.input{
				width: 100%;
				height: 60rpx;
				display: flex;
				align-items: center;
				font-size: 30rpx;
				justify-content: space-between;
				margin-top: 20rpx;
				view{
					width: 40%;
				}
				input{
					padding-right: 6rpx;
					text-align: right;
					height: 100%;
					border: 2rpx solid #e3e3e3;
					border-radius: 10rpx;
				}
				.pcs{
					font-size: 24rpx;
				}
			}
			.but_t{
				display: flex;
				align-items: center;
				justify-content: space-around;
				margin-top: 80rpx;
				view{
					text-align: center;
					width: 40%;
					height: 70rpx;
					line-height: 70rpx;
					color: #fff;
					border-radius: 20rpx;
					background-color: var(--primary-color);
				}
				.Close{
					color: #000;
					background-color: rgba(247, 247, 247, 100);
				}
			}
		}
	}
</style>
