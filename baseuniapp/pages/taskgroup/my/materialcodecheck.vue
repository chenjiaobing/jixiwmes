<template>
	<view class="task-wrapper	">
		<view class="top-input">
			<input type="text"  placeholder="请扫描物料件号查询" placeholder-style="padding-left:20rpx"
			  @focus="registerBroa"
			  @blur="destroyBroa"
			   class="in-pd" v-model="matCode"/>
		</view>
		<view class="task-top-info" v-for="(itemFirst,index) in materialList" :key="index">
			<view class="info-detail">
				物料件号：<text>{{itemFirst.data01Show}}</text>
			</view>
			<view class="info-detail">
				物料名称：<text>{{itemFirst.data02Show}}</text>
			</view>
			<view class="info-detail">
				正在使用：<text>{{itemFirst.data03Show}}</text>
			</view>
			<view class="info-detail">
				未来计划需求：<text>{{itemFirst.data04Show}}</text>
			</view>
			<view class="info-detail">
				在库库存：<text> {{itemFirst.data05Show}}</text>
			</view>
			<view class="info-detail">
				在途库存：<text>{{itemFirst.data06Show}}</text>
			</view>
			<view class="footer-container">
				<view class="info-detail1">
					异常信息
				</view>
				 <view  class="footer-info-box" v-for="(ab,index1) in itemFirst.detail01" :key="index1">
					<view class="deta-info">
						{{ab.data01Show}}<text>({{ab.data02Show}})</text>
					</view>
					<view class="detail" @click="goAbDetail(ab,index1,'ycxx')">
						详情
					</view>
				</view>
			</view>
			<view class="footer-container">
				<view class="info-detail1">
					作业过程
				</view>
				 <view  class="footer-info-box" v-for="(al,index2) in itemFirst.detail02" :key="index2">
					<view class="deta-info">
						{{al.data01Show}}<text>({{al.data02Show}})</text>
					</view>
					<view class="detail" @click="goAbDetail(al,index2,'zygc')">
						详情
					</view>
					<unipoPup :ref="`popup${index2}`" type="center">
						<view class="image-container" v-for="(imgObj,index3) in al.detail01" :key="index3" >
							<image :src="imgObj.data01Show" mode=""></image>
						</view>
					</unipoPup>
				</view>
			</view>
		</view>
	<scan></scan>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	import {
		debounce
	} from '@/common/util/tools.js';
	import scan from '@/components/scan.vue';
	import unipoPup from '../../../components/uni-popup/uni-popup.vue'
	export default {
		components:{
			unipoPup,
			scan
		},
		data() {
			return {
				materialList:[],
				rfidList:[],
				matCode:'',
				tar:1,
				abDetail:[],
				sopDetail:[]
			}
		},
		watch: {
			matCode: {
				handler(val) {
					this.changeMatCode(val)
				}
			},
			},
		onLoad(){
			this.changeMatCode()
		},
		onShow(){
			uni.$off('scan')
			let that = this
			uni.$on('scan', function(data) {
				that.getScanId(data.code)
			})
		},
		onHide() {
			uni.$off('scan') // 页面隐藏时销毁
		},
		methods:{
			registerBroa() { // 仓位
					console.log("获取焦点")
					this.tar = 1
				},
			destroyBroa(){
				console.log("失去焦点")
			},
			getScanId(id, newRssi) {
				if (id) {
					this.matCode = id;
				}
			},
			changeMatCode: debounce(function(val) {
				this.$http.get('/base/report/query', {
					params: {
						reportType: 'WLCX',
						query01: this.matCode,
					}
				}).then(res => {
					if (res.data.success) {
						this.materialList = []
						// console.log(res, '我是扫描物料码的数据')
						this.materialList = res.data.result
					}
				})
			}, 1000),
			goAbDetail(ab,index1,type){
			console.log(ab,index1,'4567890')
				this.abDetail = ab.detail01
				uni.navigateTo({
					url:'/pages/taskgroup/my/materialcodeabnormal?abDetail='+ JSON.stringify(this.abDetail)+'&type='+type
				})
			},
			goImg(al,index2){
				this.$refs[`popup${index2}`][0].open()
			},
		}
	}
</script>

<style lang="less" scoped>
	.in-pd {
		text-indent: 20rpx;
	}
	.top-input{
		width: 695rpx;
		height: 76rpx;
		margin-top: 30rpx;
		border: 1px solid rgba(187, 187, 187, 100);
		input{
			margin-top: 18rpx;
			margin-left: 10rpx;
		}
	}
   .footer-container{
	  margin-top: 30rpx;
	  border: 1px solid rgba(187, 187, 187, 100);
	  padding: 0 10rpx;
   }
    .deta-info{
		padding: 15rpx;
	}
   .detail{
	   color: rgba(40, 138, 247, 100);
	   float: right;
	   margin-top: -50rpx;
   }
	// 每一行文字样式
	.info-detail1{
		margin-top: 30rpx;
		padding: 0 12rpx;
		font-size: 28rpx;
		font-family: PingFangSC-regular;
		color: #FF0000;
		text {
				float: right;
			}
			
			input{
					 width: 336rpx;
					 height: 58rpx;
					 border: 1px solid rgba(187, 187, 187, 100);
			}
	}
</style>
