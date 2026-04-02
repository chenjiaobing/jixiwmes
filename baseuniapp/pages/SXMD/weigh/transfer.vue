<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('库位属性转移')">
		</titleBar>
		<u-form :model="form" ref="uForm" class="Uform">
			<u-form-item label="源仓位" label-width='200' prop="query1">
				<u-input v-model="form.query1" :placeholder="$t('请扫描源仓位')" :focus="FocusObj.Focus1" @confirm="ScanConfirm(1)"/>
			</u-form-item>
			<u-form-item label="叉板" label-width='200' prop="query2">
				<u-input v-model="form.query2" :placeholder="$t('请扫描叉板')" :focus="FocusObj.Focus2" @confirm="ScanConfirm(2)"/>
			</u-form-item>
			<u-form-item label="物料" label-width='200' prop="query3" v-if="warehouseCode == 'PMZ'">
				<u-input v-model="form.query3" :placeholder="$t('请扫描机种序列号')" :focus="FocusObj.Focus3" @confirm="ScanConfirm(3)"/>
			</u-form-item>
			<u-form-item label="源库位" label-width='200' prop="query6" v-if="warehouseCode == 'PMZ'">
				<view class="body"  :style="{color:form.query8?'#000':'#bbb'}" @click="uInputClick2('SX_KUWEI_SHUXING','query8')">
					{{form.query8?form.query8:$t('请选择')}}
				</view>
				<!-- <u-input v-model="form.query6" :placeholder="$t('请输入源库位')" :focus="FocusObj.Focus4" @confirm="ScanConfirm(4)"/> -->
			</u-form-item>
			<u-form-item label="转移数量" label-width='200' prop="query7" v-if="warehouseCode == 'PMZ'">
				<u-input v-model="form.query7" :placeholder="$t('请输入转移数量')" :focus="FocusObj.Focus5" @confirm="ScanConfirm(5)"/>
			</u-form-item>
			
			<view class="" style="margin-top: 20rpx;justify-content: fn;" v-if="data.length != 0">
				<u-button type="primary" @click="save">开始转移</u-button>
			</view>
		</u-form>
		<scroll-view scroll-y="true" class="pageList2"  v-if="data.length != 0">
			<detailCard v-for="(v,index) in data" :key="index">
				<template class="" slot="content">
					<ArrangeText type="text" :title="$t('仓位')" v-model="v.query05" fontSize='14' />
					<ArrangeText type="text" :title="$t('叉板铭板')" v-model="v.query34" fontSize='14' />
					<ArrangeText type="text" :title="$t('入库日期')" v-model="v.query03" fontSize='14' />
					<ArrangeText type="text" :title="$t('数量')" v-model="v.query02" fontSize='14' />
				</template>
			</detailCard>
		</scroll-view>
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>
		<u-popup v-model="popupshow2" mode="center" border-radius="20" :mask-close-able="false" :closeable="true"> 
			<view class="popupshow">
				<view class="title">类型</view>
				<view class="body">
					<u-radio-group v-model="radioGroupValue" @change="radioGroupChange" :wrap="true" size="50" active-color="#42b983">
								<u-radio 
									v-for="(item, index) in radioGrouplist" :key="index" 
									:name="item.query01"
									label-size="40"
								>
									{{item.query01}}
								</u-radio>
							</u-radio-group>
				</view>
				<view class="but">
					<u-button size="medium" @click="cancel">取消</u-button>
					<u-button type="primary"  size="medium" @click="success">确认</u-button>
				</view>
			</view>
		</u-popup>
		
		<u-popup v-model="popupshow3" mode="center" border-radius="20" :mask-close-able="false" :closeable="true"> 
			<view class="popupshow">
				<view class="title">目标库位属性</view>
				<view class="body"  :style="{color:form.query6?'#000':'#bbb'}" @click="uInputClick2('SX_KUWEI_SHUXING','query6')">
					{{form.query6?form.query6:$t('请选择')}}
				</view>
				<view class="but">
					<u-button size="medium" @click="cancel">取消</u-button>
					<u-button type="primary"  size="medium" @click="success2">确认</u-button>
				</view>
			</view>
		</u-popup>
		<u-select v-model="uSelectShow" mode="single-column" :list="uSelectList"  @selectConfirm="selectConfirm"></u-select>
		<u-toast ref="uToast" />
		<model ref='uniModel'></model>
	</view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				uSelectList:[],
				uSelectShow:false,
				popupshow3:false,
				data:[],
				data2:[],
				popupshow2:false,
				radioGroupObj:{},
				radioGroupValue:'库位属性转移',
				radioGrouplist:[{query01:'实物转移',query02:'SWZY'},{query01:'库位属性转移',query02:'KWSXZY'},],
				warehouseCode:"",
				form:{
					query1:"",
					query2:"",
					query3:"",
					query4:"",
					query5:"",
					query6:"",
					query7:"",
				},
				FocusObj:{
					Focus1:true,
					Focus2:false,
					Focus3:false,
					Focus4:false,
					Focus5:false,
					Focus6:false,
					Focus7:false,
					Focus11:false
				},
			}
		},
		onShow(){
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			this.success({query01:'库位属性转移',query02:'KWSXZY'})
		},
		methods:{
			empty(){
				this.uSelectList = []
				this.uSelectShow = false
				this.popupshow3 = false
				this.data = []
				this.data2 = []
				this.popupshow2 = false
				this.radioGroupObj = {}
				this.radioGroupValue = '库位属性转移'
				this.form={
					query1:"",
					query2:"",
					query3:"",
					query4:"",
					query5:"",
					query6:"",
					query7:"",
				}
				this.FocusObj ={
					Focus1:true,
					Focus2:false,
					Focus3:false,
					Focus4:false,
					Focus5:false,
					Focus6:false,
					Focus7:false,
					Focus11:false
				}
				this.success({query01:'库位属性转移',query02:'KWSXZY'})
			},
			save(){
				if(!this.form.query1) return this.$refs.uToast.show({title: '请扫描源仓位',type: 'error'}) 
				if(!this.form.query2) return this.$refs.uToast.show({title: '请扫描叉板',type: 'error'}) 
				this.popupshow3 = true
				this.form.query6 = this.data[0].query04
			},
			success2(){
				uni.showLoading({title: '请稍后',mask: true});
				let arr = []
				// this.data.map((item,index)=>{
				// 	arr.push(item.query02 + "_-" + item.query01 + "_-" + item.query10 + "_-" + item.query04)
				// })
				console.log(this.radioGroupObj);
				this.form.query4 = this.form.query1
				let data = {
					listType:"SXkucunzhuanyi",// 操作类型
					query02:this.warehouseCode,// 仓库
					// query03:arr.join(","),// SN_-SKU_-数量_-单位
					query04:this.form.query1,// 源仓位
					query05:this.form.query2,// 叉板
					query06:this.form.query4,// 目标仓位
					query07:this.form.query6,// 库位属性
					query08:this.form.query7,// 目标叉板
					query09:'KWZY' // 转移类型
				}
				
				if(this.warehouseCode == 'PMZ'){
					data.query10 = this.form.query7
					let obj = utils.decode(this.form.query3)
					data.query11 = obj.query01
					data.query12 = this.form.query8
				}
				
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						this.empty()
					}
				})
			},
			selectConfirm(e){
				if(this.selectkey == 'query6'){
					this.form.query6 = e[0].value
				}else{
					this.form.query8 = e[0].value
					this.getlist(4)
				}
			},
			uInputClick2(e,i){
				this.selectkey = i
				this.$http.get('/sys/dict/getDictItems/' + e).then(res => {
					if (res.data.result.length > 0) {
						let arr = []
						res.data.result.map(item=>{
							if(item.text == this.warehouseCode){
								arr.push({value: item.value, label: item.value })
							}
						})
						this.uSelectList = arr
						this.uSelectShow = true
					}
				})
			},
			ScanConfirm(e){
				if(e == 1){
					if(!this.form.query1) return this.$refs.uToast.show({title: '请扫描源仓位',type: 'error'}) 
					this.resetFocus("Focus2");
				}else if(e == 2){
					if(!this.form.query1) return this.$refs.uToast.show({title: '请扫描源仓位',type: 'error'}) 
					if(!this.form.query2) return this.$refs.uToast.show({title: '请扫描叉板',type: 'error'}) 
					this.getlist(e)
					this.resetFocus("Focus3");
				}else if(e == 3){
					this.resetFocus("Focus4");
					this.getlist(e)
				}else if(e == 4){
					this.resetFocus("Focus5");
					this.getlist(e)
				}
			},
			cancel(){
				this.form.query6 = ""
				this.popupshow2 = false
				this.popupshow3 = false
			},
			getlist(e){
				if(!this.form.query1) return this.$refs.uToast.show({title: '请扫描源仓位',type: 'error'}) 
				if(!this.form.query2) return this.$refs.uToast.show({title: '请扫描叉板',type: 'error'}) 
				let data = {
					params:{
						listType:'SXlpkucun',
						query02:this.warehouseCode,
						query03:this.form.query1,
						query04:this.form.query2,
						query07:this.form.query8,
						query05:'lp'
					}
				}
				
				if(this.form.query3){
					let obj = utils.decode(this.form.query3)
					data.params.query06 = obj.query01
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						res.data.result.records.map(item=>{
							item.query34 = utils.BoardNumberAnalysis(item.query01)
						})
						this.data = res.data.result.records
					}else{
						this.$refs.uToast.show({title: res.data.message,type: 'error'}) 
						if(this.warehouseCode != 'PMZ'){
							this.form.query2 = ""
							this.resetFocus("Focus2");
						}else{
							this.form['query' +e] = ""
							this.resetFocus('query' +e);
						}

					}
					
				})
			},
			// 输入框光标聚焦
			resetFocus(e){
				for(let key in this.FocusObj){
					this.FocusObj[key] = false
				}
				this.$nextTick(()=>{
					this.FocusObj[e] = true
				})
			},
			success(e){
				console.log(e);
				let obj = null
				this.radioGrouplist.map(item=>{
					if(item.query01 == this.radioGroupValue){
						obj = item
					}
				})
				console.log(obj);
				this.radioGroupObj = obj
				this.popupshow2 = false
			},
			radioGroupChange(e){
				this.radioGroupValue = e
			},
		}
	}
</script>

<style  scoped  lang="less">
	.content{
		width: 100%;
		height: 100vh;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-direction: column;
		/deep/ .u-form-item{
			padding: 2rpx 0;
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
		.hint{
			width: 100%;
			padding-right: 20rpx;
			font-size: 32rpx;
			color:  var(--primary-color);
			text-align: right;
			margin-bottom: 10rpx;
		}
		.pageList2{
			width: 100%;
			flex: 1;
			overflow: hidden;
			margin-top: 20rpx;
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
			width: 100%;
			height: 100%;
			padding: 20rpx;
			font-size: 16px;
			.title{
				font-size: 20px;
				text-align: center;
			}
			.body{
				padding: 20rpx;
				font-size: 30rpx;
			}
			.but{
				display: flex;
				align-items: flex-end;
				justify-content: center;
				width: 100%;
				height: 130rpx;
			}
			.formItemBody{
				width: 100%;
				height: 100%;
			}
			.formItemBody2{
				flex: 1;
				font-size: 38rpx;
				margin-left: 10rpx;
			}
		}
	}
</style>