<template>
	<view class="fatherBox" :style="$store.state.skin">
		<title-bar :title="title"></title-bar>
		<!-- <search v-model="value" placeholder="请输入/扫描货品名称" :isFocus="focus" @confirm="loadData(1)" @close="clear" ></search> -->
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard :class="{detailCard: isChange}" :data="item" v-for="(item,index) in data" :key="index" :isChanged="isChange" >
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key"  :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14'/>
				</template>
			</detailCard>
			<uni-load-more  :status="status"></uni-load-more>
		</scroll-view>
		<model ref='uniModel'></model>
		<view class="btn">
			<myButton :title="$t('完成')" width="100%" @click="save"></myButton>
		</view>
		
		<uni-popup type='center' animation maskClick ref="popup">
				<view class="show-box-bg wx-login-box">
				    <view class="conten">
						<view class="titl">
						    {{ textmsg.title }}
						</view>
						<view class="text" style="margin-bottom: 50rpx;" v-if="NumShow == 0">
							<ArrangeText type="inputNumber" :title="$t('完成数')" v-model="wcnum" fontSize='14'></ArrangeText>
						</view>
				        <view class="text">
							<view class="">
								 <uploadFile @change='uploadFileChange'/>
								 <ArrangeText  type="textArea" :title="$t('备注')" v-model="attr1"  titleSize='14'/>
							</view>
				        </view>
						<view class="text" style="margin-bottom: 50rpx;">
						    {{ textmsg.contentTwo || '' }}
						</view>
				        <view class="btn-box">
				            <view class="cancel" @tap="cancel()">
				                {{ textmsg.cancelText }}
				            </view>
				            <view class="confirm" @tap="success()">
				                {{ textmsg.confirmText }}
				            </view>
				        </view>
				    </view>
				</view>
		</uni-popup>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				textmsg:{
					title:this.$t('上传图片/视频'),
					content:'',
					cancelText:this.$t('取消'),
					confirmText:this.$t('确定'),
					success:(res)=>{},
					cancel:(res)=>{},
				},
				wcnum:'',
				NumShow:'',
				focus: true,
				isShow: false,
				isChange: false,
				title: '',
				value: '',
				ceshiData:[],
				attr1:'',
				params: {
					pageNo: 1,
					pageSize:10
				},
				allNum:1, // 总页数
				status: 'more',
				data:[],
				checkedData: [],
				Domlist:[
					{
						text:this.$t('单号'),
						key:'query01',
						type:'text'
					},
					{
						text:this.$t('货品编号'),
						key:'query02',
						type:'text'
					},
					// {
					// 	text:this.$t('货品名称'),
					// 	key:'query03',
					// 	type:'text'
					// },
					{
						text:this.$t('操作类型'),
						key:'query06',
						type:'text'
					},{
						text:this.$t('操作类型描述'),
						key:'query07',
						type:'text'
					},{
						text:this.$t('客户编号'),
						key:'query08',
						type:'text'
					},{
						text:this.$t('客户名称'),
						key:'query09',
						type:'text'
					},{
						text:this.$t('数量'),
						key:'query10',
						type:'text'
					},
					{
						text:this.$t('单位'),
						key:'query11',
						type:'text'
					},
					{
						text:this.$t('日期'),
						key:'query12',
						type:'text'
					},
				],
			}
		},
		onLoad:function(options){
			this.title = this.$t('增值服务详情')
			this.allNum = this.data.length
			this.loadData(1)
		},
		methods:{
			uploadFileChange(e){
				this.ceshiData = e
			},
			confirmNoError(e) {
				let that = this
				this.$refs.uniModel.open({
					title:this.$t('提示'),
					content:this.$t('是否确认无误？'),
					success(e) {
						if(e.confirm){
							that.isChange = true
							that.checkedData.push(e)
						}
					}
				})
			},
			loadData(e,type) {
				if(e == 1){this.params.pageNo=1; this.data = [] }
				// 调接口 
				let data = {
					params:{
						listType: 'jflyxq', 
						query02: this.value,
						...this.params
					}
				}
				this.$http.get('/base/pdaGapi/getList',data).then(res => {
					if(res.data.success) {
						this.status = "noMore"
						this.allNum = res.data.result.total
						this.data = [...this.data, ...res.data.result.records]
						let NumShow = 0
						this.data.map(item=>{
							NumShow+=item.query10
						})
						this.NumShow = NumShow
						if(type && res.data.result.records.length == 0){
							uni.navigateBack({delta: 1})
						}
					}
				})
			},
			cancel(){ // 取消
				this.$refs.popup.close()
			},
			success(){ // 确定
				// this.isShow = false
				let that = this
				let idsArr = []
				let ids = ''
				let fileurl = ''
				let num = 0
				this.data.forEach((item,index) => {
					idsArr.push(item.id)
					num+=item.query10
				})
				if(num == 0){
					if(!this.wcnum) return  uni.showToast({title:this.$t('请输入完成数量'),icon:'none'})
				}
				ids = idsArr.join(',')
				fileurl = this.ceshiData.join(',')
				if(!fileurl) return  uni.showToast({title:this.$t('请上传凭证文件'),icon:'none'})
				let data = {id: ids, attr4: fileurl, attr1: this.attr1,costSoSum:this.wcnum}
				this.$http.post('/bms/bmsCostSource/queryByIdpl', data).then(res => {
					uni.showToast({title:res.data.message,icon:'none'})
					if(res.data.success) {
						this.$refs.popup.close()
						that.loadData(1,true)
					}
				})
				// this.textmsg.success({confirm:true})
			},
			clear(e) {
				this.value = e
				this.loadData(1)
			},
			save(item) {
				// if(this.checkedData.length == this.data.length) {
					this.$refs.popup.open()
				// } else {
				// 	uni.showToast({ title: '未处理完毕，请继续确认！', icon: 'none' })
				// }
				
			},
			scrollLower() {
				if (this.params.pageNo >= this.allNum) {
					this.status = "noMore"
					return
				} else {
					this.status = "loading"
				}
				this.params.pageNo++
				this.loadData()
			},
			
		}

	}
	// /sys/common/upload
</script>

<style lang="less" scoped>
	.fatherBox {
		width: 100%;
		height:100vh;
		display: flex;
		flex-direction: column;
		
		.detailCard {
			height: 220rpx;
			overflow: hidden;
			transition: all ease-in-out 0.5s;
		}
		
		.title {
			width: 100%;
			height: 50rpx;
			font-size: 35rpx;
			text-align: center;
			margin-bottom: 20rpx;
			// background-color: pink;
		}
		
		.pageList {
			overflow: hidden;
			flex: 1;
			margin-top: 20rpx;
		}
		
		.btn {
			padding: 0 50rpx;
			padding-bottom: 50rpx;
			
		}
		
		.wx-login-box {
		    width: 100%;
		    position: fixed;
		    top: 0;
		    left: 0;
		    height: 100%;
		    background-color: rgba(0, 0, 0, 0.6);
		    z-index: 1000;
		    .conten {
		        width: 78%;
		        // height: 400upx;
		        background-color:#fff;
		        z-index: 1;
		        position: absolute;
		        top: 50%;
		        left: 50%;
		        transform: translate(-50%,-50%);
		        border-radius: 14upx;
		        overflow: hidden;
		        .titl {
		            width: 100%;
		            height: 110rpx;
		            font-size: 35rpx;
		            padding: 0 5%;
		            color: black;
		            text-align: center;
		            line-height: 110rpx;
		        }
		        .text {
		            width: 100%;
		            font-size: 32rpx;
		            color: black ;
		            padding: 0 5%;
		        }
		        .btn-box {
		            width: 100%;
		            height: 90rpx;
		            display: flex;
		            border-top: 2rpx solid #d5d5d6;
		            .cancel {
		                width: 50%;
		                height: 100%;
		                font-size: 40rpx;
		                color: #999;
		                text-align: center;
		                line-height: 89rpx;
		                border-right: 2rpx solid #d5d5d6;
		            }
		            .confirm {
		                width: 50%;
		                height: 100%;
		                font-size: 40rpx;
		                color: var(--primary-color);
		                text-align: center;
		                line-height: 99rpx;
		            }
		        }
		    }
		    
		}
	}
</style>
