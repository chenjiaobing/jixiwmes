<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('收货') +' (' +  data2.length + ') '"></titleBar>
		<!-- <search v-model="value" placeholder="请扫描叉板" @confirm="searchConfirm" :isFocus="FocusObj.Focus1"></search> -->
		<u-form ref="uForm" class="Uform">
			<u-form-item label="叉板" label-width='200' prop="query1" >
				<u-input v-model="value" :placeholder="$t('请扫描叉板')" :focus="FocusObj.Focus1"  @confirm="searchConfirm"/>
			</u-form-item>
			
			<u-form-item label="" label-width='200' prop="query4">	
			<view class="" style="display: flex;width: 100%;">
				<view class="">库位属性</view>
				<!-- @click="uInputClick2('SX_KUWEI_SHUXING')" -->
				<view class="formItemBody2"  :style="{color:form.query1?'#000':'#bbb'}" >
					{{form.query1?form.query1:$t('请选择')}}
				</view>
			</view>
			<!-- <view class="" style="display: flex;width: 100%;"> -->
				
				<!-- <view class="" style="display: flex;width: 60%;">
					<view class="">打印机</view>
					<view class="formItemBody2"  :style="{color:form.query2?'#000':'#bbb'}" @click="uInputClick2('SX_DAYIN_JI')">
						{{form.query2?form.query2:$t('请选择')}}
					</view>
				</view> -->
			<!-- </view> -->
				
			</u-form-item>
		</u-form>
		<scroll-view scroll-y="true" class="pageList2" lower-threshold="30" @scrolltolower="scrollLower" v-if="data2.length != 0">
			<detailCard v-for="(item,index) in data2" :key="index"  :hasRadio="true"  @checkChange="checkChange" :data="item" >
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" 
					:key="v.key" 
					:type="v.type" 
					:title="v.text" 
					v-model="item[v.key]"
					fontSize='14' 
					color='#000'
					@confirm="ArrangeTextConfirm(v)"
				/>
				</template>
			</detailCard>
		</scroll-view>
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>
		<view class="" style="margin: 20rpx 0 ;justify-content: fn;width: 90%;" >
			<u-button type="primary" @click="FAsave">确认收货</u-button>
		</view>
		<model ref='uniModel'></model>
		<u-select v-model="uSelectShow" mode="single-column" :list="uSelectList"  @selectConfirm="selectConfirm"></u-select>
		<u-toast ref="uToast" />
	</view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				value222:"",
				warehouseCode:"",
				data:[],
				data2:[],
				value:'',
				FocusObj:{
					Focus1:true,
					Focus2:false,
					Focus3:false,
					Focus4:false,
					Focus5:false,
				},
				uSelectShow:false,
				uSelectList:[],
				Domlist: [
					{
						text: this.$t('机种'),
						key: 'query03',
						type: 'text'
					},
					{
						text: this.$t('数量'),
						key: 'count',
						type: 'text'
					},
				],
				checkedArr:[],
				form:{},
			}
		},
	
		onLoad() {
			this.form.query1 = 'L100'
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
		},
		onReady() {
		},
		methods: {
			setVALUE(){
				let a = this.value.split("|");
				let b = a[1].split("->");
				return b[0]
			},
			// 下拉框选择后赋值
			selectConfirm(e) {
				if(this.selectkey == "SX_KUWEI_SHUXING"){
					this.form.query1 = e[0].value
				}else if(this.selectkey == "SX_DAYIN_JI"){
					uni.setStorageSync('SX_DAYIN_JI', e[0].value);
					this.form.query2 = e[0].value
				}
				console.log(this.selectkey);
			},
			// 点击库位属性和打印机选择框
			uInputClick2(e){
				this.selectkey = e
				this.$http.get('/sys/dict/getDictItems/' + e).then(res => {
					if (res.data.result.length > 0) {
						if(e == 'SX_KUWEI_SHUXING'){
							let arr = []
							res.data.result.map(item=>{
								if(item.text == this.warehouseCode){
									arr.push({value: item.value, label: item.value })
								}
							})
							this.uSelectList = arr
						}else{
							let arr = []
							res.data.result.map(item=>{
								arr.push({value: item.value, label: item.text })
							})
							console.log(arr);
							this.uSelectList = arr
						}
						this.uSelectShow = true
					}
				})
			},
			checkChange(e){
				if(e.status) {
					this.checkedArr.push(e.item)
				}else{
					this.checkedArr.map((item,index)=>{
						if(item.query03 == e.item.query03){
							this.checkedArr.splice(index,1)
						}
					})
				}
			},
			searchConfirm(e){
				if(!this.value) return  this.$refs.uToast.show({title: '请扫描叉板！',type: 'error',})
				let data = {
					params:{
						query02:this.setVALUE(),
						query03:this.warehouseCode,
					},
				}
				this.$http.get('/pda/pdaPost/sxCyMesXuLieHao',data).then(res => {
					if(res.data.success){
						if(res.data.result.length == 0 && e != 1){
							 this.value = ""
							 this.resetFocus('Focus1')
							 this.$refs.uToast.show({title: '请确认是否收货完成或叉板扫描错误',type: 'error',})
							 return
						}
						this.form.query1 = res.data.result[0].query15
						this.data =  res.data.result
						this.data2 = this.countAndRemoveDuplicates(this.data,'query03')
					}else{
						this.$refs.uToast.show({title: res.data.message,type: 'error',})
					}
				})
			},
			countAndRemoveDuplicates(arr, prop) {
			  const counts = arr.reduce((acc, val) => {
			    const key = val[prop];
			    acc[key] = (acc[key] || 0) + 1;
			    return acc;
			  }, {});
			  return Object.entries(counts).map(([key, value]) => ({ [prop]: key, count: value }));
			},
			FAsave(){
				let that = this
				if(this.checkedArr.length == 0) return this.$refs.uToast.show({title: '请选择收货机种！',type: 'error',})
				if(!this.form.query1) return this.$refs.uToast.show({title: '请选择库位类型！',type: 'error',})
				// if(!this.form.query2) return this.$refs.uToast.show({title: '请选择打印机！',type: 'error',})''
				
				this.$refs.uniModel.open({
					title:'提示',
					content:'是否确认收货数量一致?',
					success(e) {
						if(e.confirm){
							that.FApostdata()
						}
					}
				})
			},
			FApostdata(){
				uni.showLoading({title: '请稍后',mask: true});
				let arr = []
				this.checkedArr.map((item,index)=>{
					this.data.map((v,i)=>{
						if(v.query03 == item.query03){
							arr.push(v.query05+"-_"+item.query03+"-_"+v.query04+"-_1" + "-_"+v.query06)
						}
					})
				})
				let data = {
					listType:"SNFASaoMiaoBaoCun",// 操作类型
					query02:this.warehouseCode,// 仓库
					query03:arr.join(","),// SN
					query08:this.setVALUE(),// 板号
					query09:this.form.query1,// 库位属性
					query10:this.form.query2,// 打印机
				}
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						this.searchConfirm(1)
						this.empty()
					}
				})
			},
			empty(){
				this.data = []
				this.data2 = []
				this.value = ""
				this.resetFocus('Focus1')
				this.checkedArr = []
			},
			resetFocus(e){
				for(let key in this.FocusObj){
					this.FocusObj[key] = false
				}
				this.$nextTick(()=>{
					this.FocusObj[e] = true
				})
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
		.pageList2{
			width: 100%;
			flex: 1;
			overflow: hidden;
			.itemText{
				width: 90%;
				padding: 20rpx 10rpx 10rpx 10rpx;
				border-radius: 20rpx;
				border: 1px solid #42b983;
				background: rgba(66,185,131,0.1);
				margin: 0 auto;
				margin-top: 10rpx;
				position: relative;
			}
		}
		.btn{
			width: 90%;
			bottom: 20rpx;
		}
		.Uform{
			width: 90%;
			.formItemBody{
				width: 100%;
				height: 100%;
			}
			.formItemBody2{
				flex: 1;
				margin-left: 10rpx;
			}
		}
		/deep/ .u-form-item{
			padding: 4rpx 0;
		}	
		
		/deep/ .u-form-item--left__content__label{
			font-size: 40rpx;
		}
	}
</style>
