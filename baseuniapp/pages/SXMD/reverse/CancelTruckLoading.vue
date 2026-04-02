<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('取消装车')"></titleBar>
		<u-form :model="form" ref="uForm" class="Uform">
			<u-form-item label="系统柜号" label-width='200' prop="query1">
				<u-input v-model="form.query1" :placeholder="$t('请输入系统柜号')" :focus="FocusObj.Focus1" @confirm="ScanConfirm(1)"/>
			</u-form-item>
			<u-form-item label="叉板铭板" label-width='200' prop="query4">
				<u-input v-model="form.query2" :placeholder="$t('请扫描叉板铭板')" :focus="FocusObj.Focus2" @confirm="ScanConfirm(2)"/>
			</u-form-item>
			<u-form-item label="" label-width='200' prop="query1">
				<view class="" style="display: flex;width: 100%;">
					<view class="hint" style="display: flex;width: 50%;">
						<view class="">总板数</view>
						<view style="margin-left: 20rpx;">
							{{form.query3?form.query3:0}}
						</view>
					</view>
					<view  class="hint" style="display: flex;width: 50%;">
						<view class="">已装车</view>
						<view style="margin-left: 20rpx;">
							{{form.query4?form.query4:0}}
						</view>
					</view>
				</view>
			</u-form-item>
		</u-form>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower" v-if="data.length != 0">
			<detailCard v-for="(item,index) in data" :key="index"  :hasBtn="true" :btnTitle="$t('取消装车')" @click="save(item)">
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" 
					:key="v.key" 
					:type="v.type" 
					:title="v.text" 
					v-model="item[v.key]"
					fontSize='14' 
					color='#000'
				/>
				</template>
			</detailCard>
		</scroll-view>
		
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>
		
		<model ref='uniModel'></model>
		<u-toast ref="uToast" />
	</view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				warehouseCode:"",
				uSelectShow:false,
				uSelectList:[],
				data:[],
				data2:[],
				value:'',
				totality:2,
				form:{
					query1:"",
					query2:"",
					query3:"",
					query4:"",
				},
				FocusObj:{
					Focus1:true,
					Focus2:false,
					Focus3:false,
					Focus4:false
				},
				Domlist: [
					{
						text: this.$t('叉板铭板'),
						key: 'query020',
						type: 'text'
					},
					{
						text: this.$t('数量'),
						key: 'query03',
						type: 'text'
					},
				]
			}
		},
		onLoad() {
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
		},
		methods: {
			// 查询总板数
			getTotality(){
				let data = {
					params:{
						listType:'SXyigongxuyaozhuanggui',
						query02:this.warehouseCode,
						query03:this.form.query1,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						this.form.query3 = res.data.result.records.length
					}else{
						this.form.query3 = 0
					}
				})
			},
			// 查询已装柜
			getalreadyAccomplish(){
				let data = {
					params:{
						listType:'SXyizhuangguishuju',
						query02:this.warehouseCode,
						query03:this.form.query1,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						this.form.query4 = res.data.result.records.length
					}else{
						this.form.query4 = 0
					}
				})
			},
			loadData(e){
				let data = {
					params:{
						listType:'SXyizhuangguishuju',
						query02:this.warehouseCode,
						query03:this.form.query1,
						query04:this.form.query2,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success) {
						if(e == 1){
							res.data.result.records.map((item)=>{
								item.query020 = utils.BoardNumberAnalysis(item.query02)
							})
							this.data = res.data.result.records
						}else{
							this.form.query4 = res.data.result.records.length
						}
					}
				})
			},
			save(e){
				let data = {
				  listType:"SXquxiaozhuangche",// 操作类型
				  query02:this.warehouseCode,
				  query03:this.form.query1,
				  query04:e.query02,
				}
				let that = this
				this.$refs.uniModel.open({
					title:'提示',
					content:'是否取消装车',
					success(e) {
						if(e.confirm){
							 uni.showLoading({title: '请稍后',mask: true});
							that.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
								uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
								if(res1.data.success) {
									that.music.success()
									that.form.query2 = ''
									that.data = []
									that.loadData()
									that.getTotality()
									that.getalreadyAccomplish()
								}
							})
						}
					}
				})
				
			},
			resetFocus(e){
				for(let key in this.FocusObj){
					this.FocusObj[key] = false
				}
				this.$nextTick(()=>{
					this.FocusObj[e] = true
				})
			},
			ScanConfirm(e){
				if(e == 1){
					if(this.form.query1){
						this.resetFocus("Focus2")
						this.getTotality()
						this.getalreadyAccomplish()
					}else{
						return this.$refs.uToast.show({title: '请输入系统柜号',type: 'error'})
					}
				}else{
					if(!this.form.query1)  return this.$refs.uToast.show({title: '请输入系统柜号',type: 'error'})
					if(!this.form.query2)  return this.$refs.uToast.show({title: '请扫描叉板',type: 'error'})
					this.loadData(1)
				}
			},
		}
	}
</script>

<style lang="less" scoped>
	.content{
		width: 100%;
		height: 100vh;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-direction: column;
		.Uform{
			width: 90%;
			.Uinput{
				::placeholder{
					text-align: right;
				}
			}
		}
		/deep/ .u-form-item{
			padding: 2rpx 0;
		}	
		/deep/ .u-form-item--left__content__label{
			font-size: 40rpx;
		}
		.hint{
			width: 100%;
			padding-right: 20rpx;
			font-size: 32rpx;
			color:  var(--primary-color);
			margin-bottom: 10rpx;
			margin-left: 10rpx;
		}
		.pageList{
			width: 100%;
			flex: 1;
			overflow: hidden;
			.itemText{
				width: 90%;
				padding: 5rpx 10rpx;
				border-radius: 20rpx;
				border: 1px solid #42b983;
				background: rgba(66,185,131,0.1);
				margin: 0 auto;
				margin-top: 10rpx;
			}
		}
		.btn{
			width: 90%;
			bottom: 20rpx;
		}
	}
</style>
