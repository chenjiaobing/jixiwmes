<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('捆包解捆')"></titleBar>
		<u-form :model="form" ref="uForm" class="Uform">
			<u-form-item label="叉板铭板" label-width='200' prop="query4">
				<u-input v-model="form.query1" :placeholder="$t('请扫描叉板铭板')" :focus="FocusObj.Focus1" @confirm="ScanConfirm(1)"/>
			</u-form-item>
		</u-form>
		<detailCard v-for="(item,index) in data" :key="index"  :hasBtn="true" :btnTitle="$t('机种解捆')" @click="save(item)">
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
		<!-- <view class="hint">此板剩余机种数量：{{data2.length}}</view> -->
		<!-- <scroll-view scroll-y="true" class="pageList2"  v-if="data2.length != 0">
			<view class="itemText"  v-for="(v,i) in data2" >
				<ArrangeText type="text" :title="$t('机种')"v-model="v.query01" fontSize='14' />
				<ArrangeText type="text" :title="$t('序列号')"v-model="v.query02" fontSize='14' />
			</view>
		</scroll-view>
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view> -->
		<view class="ominfolistClass" v-if="ominfolist.length != 0">
			<view class="ominfolistClass_title">
				<view class="jiz">机种</view>
				<view class="">剩余数量</view>
			</view>
			<view class="ominfolistClass_boy" v-for="(v,i) in ominfolist" :key="i">
				<view class="jiz">{{v.query01}}</view>
				<view class="">{{v.count}}</view>
			</view>
		</view>
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>
		<u-popup v-model="popupshow" mode="center" border-radius="20" :mask-close-able="false" :closeable="true"> 
			<view class="popupshow">
				<ArrangeText type="input" :title="$t('机种铭板')" v-model="dataobj.query01" fontSize='14' @confirm="ArrangeTextConfirm" :inputIndex="inputIndex"
					:item='{index:0}'
					:aa="0"/>
				<ArrangeText type="text" :title="$t('机种')" v-model="dataobj.query02" fontSize='14' />
				<ArrangeText type="text" :title="$t('序列号')" v-model="dataobj.query03" fontSize='14' />
				<u-button type="primary" @click="itemTextEditSave">解捆</u-button>
			</view>
		</u-popup>
		<u-modal
			v-model="show" 
			content="是否整板解捆？" 
			:showCancelButton="true"
			confirm-text="是"
			cancel-text="否"
			cancel-color="#18b566"
			@confirm="modalConfirm"
			@cancel="modalCancel"
		>
		</u-modal>		
		<model ref='uniModel'></model>
		<u-toast ref="uToast" />
	</view>
</template>

<script>
	import { log } from "../../../plugin/uni-simple-router/helpers/warn.js"
import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				inputIndex:-1,
				ominfolist:[],
				iszhengban:"",
				show:false,
				warehouseCode:"",
				popupshow:false,
				uSelectShow:false,
				uSelectList:[],
				data:[],
				data2:[],
				value:'',
				totality:2,
				dataobj:{
					query01:'',
					query02:'',
					query03:'',
				},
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
						key: 'query02',
						type: 'text'
					},
					{
						text: this.$t('交货单'),
						key: 'query09',
						type: 'text'
					},
					{
						text: this.$t('系统柜号'),
						key: 'query04',
						type: 'text'
					},
					{
						text: this.$t('总数量'),
						key: 'query03',
						type: 'text'
					},
				]
			}
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
		},
		onUnload(){
			if(this.data[0].query09){
				this.getjiaohuodan(this.data[0].query09,"jiesuo")
			}
		},
		methods: {
			getjiaohuodan(Ids,type){
				// 交货单解锁锁定
				let data = {
					list01: [{id:Ids}],
					sourceType: type
				}
				this.$http.post('/pda/pdaPost/Sxsuodin', data).then(res1 => {})
			},
			modalConfirm(){
				// 整板
				this.show = false
				this.iszhengban = 2
			},
			modalCancel(){
				// 序列号
				this.show = false
				this.iszhengban = 1
			},
			itemTextEditSave(){
					if(this.data.length == 0) return this.$refs.uToast.show({title: '请先获取叉板信息',type: 'error',})
					if(this.iszhengban == 1){
						if(!this.dataobj.query02) return this.$refs.uToast.show({title: '请扫描机种铭板',type: 'error',})
						if(this.data2.length == 0) return this.$refs.uToast.show({title: '请先获取叉板序列号信息',type: 'error',})
					}
					let data = {
					  listType:"SXkunbaojiekun",// 操作类型
					  query02:this.warehouseCode,
					  query04:this.data[0].query02,
					}
					let that = this
					if(this.iszhengban == 2){
						let arr = []
						this.data2.map(item=>{
							arr.push(item.query01 + '-_' + item.query02)
						})
						data.query03 = arr.join(",")
						this.$refs.uniModel.open({
							title:'提示',
							content:'是否确认整板解捆？',
							success(e) {
								if(e.confirm){
									that.POSTdY(data,1)
								}
							}
						})
					}else{
						data.query03 = this.dataobj.query02 + '-_' + this.dataobj.query03
						that.POSTdY(data)
					}
			},
			POSTdY(data,i){
				uni.showLoading({title: '请稍后',mask: true});
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						if(this.data[0].query09){
							this.getjiaohuodan(this.data[0].query09,"jiesuo")
						}
						if(i){
							this.data = []
							this.data2 = []
							this.dataobj = {}
							this.loadData()
						}else{
							this.dataobj = {}
							this.inputIndex = -1
							this.$nextTick(()=>{
								this.inputIndex = 1
							})
							this.loadData(1)
						}
					}
				})
			},
			ArrangeTextConfirm(e){
				if(!this.dataobj.query01) return this.$refs.uToast.show({title: '请扫描机种铭板',type: 'error',})
				let obj = utils.decode(this.dataobj.query01)
				let ind = -1
				this.data2.map((item,index)=>{
					if(obj.query01 == item.query01 &&  obj.query02 == item.query02){
						ind = index
					}
				})
				console.log(obj,this.data2);
				if(ind == -1){
					this.dataobj.query01 = ""
					return this.$refs.uToast.show({title: '此叉板找不到当前序列号信息',type: 'error'})
				}
				this.dataobj = {
					query01:this.dataobj.query01,
					query02:obj.query01,
					query03:obj.query02,
				}
			},
			save(){
				if(this.iszhengban == 2){
					this.itemTextEditSave()
				}else{
					this.popupshow = true
					this.inputIndex = 0
				}
			},
			ScanConfirm(e){
				if(e == 1){
					if(!this.form.query1){
						this.resetFocus('Focus1')
						return this.$refs.uToast.show({title: '请扫描叉板铭板',type: 'error',})
					}
					this.loadData()
				}else if(e == 2){
					if(!this.form.query2){
						this.resetFocus('Focus2')
						return this.$refs.uToast.show({title: '请输入交货单',type: 'error',})
					}
					this.resetFocus('Focus3')
					this.loadData()
				}else if(e == 3){
					if(!this.form.query2){
						this.resetFocus('Focus2')
						return this.$refs.uToast.show({title: '请输入交货单',type: 'error',})
					}
					if(!this.form.query3){
						this.resetFocus('Focus3')
						return this.$refs.uToast.show({title: '请输入板数',type: 'error',})
					} 
					this.loadData()
				}
			},
			loadData(e){
				let data = {
					params:{
						listType:'SXyiquxiaozhuangche',
						query02:this.warehouseCode,
						query03:this.form.query1, // 板号
						query04:this.form.query2, // 交货单号
						query05:this.form.query3, // 板数
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success) {
						this.data = res.data.result.records
						this.getxlhList(res.data.result.records[0].query10)
						if(!e){
							this.show = true
						}
						if(this.data[0].query09){
							this.getjiaohuodan(this.data[0].query09,"suodin")
						}
					}else{
						this.resetFocus('Focus3')
						this.$refs.uToast.show({title: '查询不到数据',type: 'error',})
						this.data = []
						this.data2 = []
						this.dataobj = {}
						this.show = false
						this.popupshow = false
						this.ominfolist = []
						this.form.query1 = ""
					}
				})
			},
			jisuan(){
				let sumMap = this.data2.reduce((acc, cur) => {
				  if (!acc[cur.query01]) {
				    acc[cur.query01] = { query01: cur.query01, count: cur.count };
				  } else {
				    acc[cur.query01].count += cur.count;
				  }
				  return acc;
				}, {});
				// 将结果转化为数组并去重
				let resultArr = Array.from(new Set(Object.values(sumMap)));
				this.ominfolist = resultArr
			},
			getxlhList(e){
				let data = {
					params:{
						listType:'SXquxiaozhuangchexulieh',
						query02:this.warehouseCode,
						query03:e, // 板号
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success) {
						res.data.result.records.map(item=>{
							item.count = Number(item.query03)
						})
						this.data2 = res.data.result.records
						this.jisuan()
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
			// font-size: 24rpx;
			color:  var(--primary-color);
			margin-bottom: 10rpx;
			margin-left: 10rpx;
		}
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
		.popupshow{
			background: #fff;
			padding: 20px;
			padding-top: 30px;
			border-radius: 20rpx;
			overflow: hidden;
		}
		.hint{
			width: 100%;
			padding-right: 20rpx;
			font-size: 32rpx;
			color:  var(--primary-color);
			text-align: right;
			margin-bottom: 10rpx;
		}.ominfolistClass{
			width: 90%;
			flex: 1;
			margin-top: 10rpx;
			.ominfolistClass_title{
				width: 100%;
				display: flex;
				align-items: center;
				justify-content: space-around;
				.jiz{
					width: 50%;
				}
				view{
					height: 50rpx;
					width: 50%;
					display: flex;
					align-items: center;
					justify-content: center;
					border-top:1rpx solid #333;
					border-left: 1rpx solid #333;
				}
				border-right: 1rpx solid #333;
			}
			.ominfolistClass_boy{
				width: 100%;
				display: flex;
				align-items: center;
				justify-content: space-around;
				border-right: 1rpx solid #333;
				.jiz{
					width: 50%;
				}
				view{
					border-top:1rpx solid #333;
					border-left: 1rpx solid #333;
					height: 50rpx;
					width: 50%;
					display: flex;
					align-items: center;
					justify-content: center;
				}
				&:last-child{
					border-bottom: 1rpx solid #333;
				}
			}
		}
	}
</style>