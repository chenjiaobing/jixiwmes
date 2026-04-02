<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('装车')">
			<template slot="right">
				<view class="" style="font-size: 12px;" @click="titleBarRightClick">{{$t('装车详情')}}</view>
			</template>
		</titleBar>
		<u-form :model="form" ref="uForm" class="Uform">
			<u-form-item label="系统柜号" label-width='200' prop="query1">
				<view 
					class="formItemBody" 
					:style="{color:form.query1?'#000':'#bbb'}"  
					@click="uInputClick(1)">
					{{form.query1?form.query1:$t('请选择系统柜号')}}
				</view>
			</u-form-item>
			<u-form-item label="车牌/货柜" label-width='200' prop="query2">
				<view class="CP_GH">
					<view @click="showKeyboard('xmKeyboard')" class="tet_CP_GH" v-show="CP_GH == 'CP'" style="margin-left: 20rpx;" :style="{color:form.query2?'#000':'#bbb'}">{{form.query2?form.query2:$t('请选择')}}</view>
					<u-input class="tet_CP_GH"   v-show="CP_GH == 'GH'" v-model="form.query2" :placeholder="$t('请输入车牌/货柜')" :focus="FocusObj.Focus2" @confirm="ScanConfirm(2)"/>
					<u-radio-group v-model="CP_GH" @change="radioGroupChange">
						<u-radio name="CP">车牌</u-radio>
						<u-radio name="GH">柜号</u-radio>
					</u-radio-group>
				</view>
			</u-form-item>
			<u-form-item label="叉板铭板" label-width='200' prop="query3">
				<u-input v-model="form.query3" :placeholder="$t('请扫描叉板铭板')" :focus="FocusObj.Focus3" @confirm="ScanConfirm(3)"/>
			</u-form-item>
			<u-form-item label="" label-width='200'>
				<view class="" style="display: flex;width: 100%;">
					<view class="hint" style="display: flex;width: 50%;">
						<view class="">总板数</view>
						<view style="margin-left: 20rpx;">
							{{form.query4?form.query4:0}}
						</view>
					</view>
					<view  class="hint" style="display: flex;width: 50%;">
						<view class="">已装车</view>
						<view style="margin-left: 20rpx;">
							{{form.query5?form.query5:0}}
						</view>
					</view>
				</view>
			</u-form-item>
		</u-form>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower" v-if="data.length != 0">
			<detailCard v-for="(item,index) in data" :key="index"  :hasBtn="false" :btnTitle="$t('装车')" @click="checkByStackNo(item)">
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" 
					:key="v.key" 
					:type="v.type" 
					:title="v.text" 
					v-model="item[v.key]"
					fontSize='14' 
					color='#000'
					@confirm="ArrangeTextConfirm(item,index,v)"
					:inputIndex="inputIndex"
					:item='v'
					:aa="index"
				/>
				</template>
			</detailCard>
		</scroll-view>
		
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>
		
		<uni-popup type='center' animation maskClick ref="popup2">
			<view class="show-box-bg2 wx-login-box">
				<view class="conten3 ">
					<view class="titl">
						{{$t('上传凭证')}}
					</view>
					<uploadFile @change="uploadFileChange" :FileUrl="FileUrl" />
					<view class="btn-box2">
						<view class="cancel"  style="color: blue;">
							<text @tap="cancel2()">{{$t('取消')}}</text>
						</view>
						<view class="confirm"  style="color: blue;">
							<text @tap="uploadsave()">{{$t('保存')}}</text>
						</view>
					</view>
				</view>
			</view>
		</uni-popup>
		
		<xm-keyboard-v2 ref="xmKeyboard" @xmKeyboardConfirm="xmKeyboardConfirm"></xm-keyboard-v2>
		<u-toast ref="uToast" />
		<u-select v-model="uSelectShow" mode="single-column" :list="uSelectList"  @selectConfirm="selectConfirm"></u-select>
	</view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				warehouseCode:"",
				value: '京A11223',
				inputIndex:-1,
				CP_GH:'CP',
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
					query5:"",
				},
				rules: {
					query1:[{  required: true,  message: '系统柜号不能为空', }],
					query2:[{  required: true,  message: '车牌/货柜不能为空', }],
					query3:[{  required: true,  message: '叉板铭板不能为空', }],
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
						text: this.$t('C/NO'),
						key: 'query06',
						type: 'text'
					},
					{
						text: this.$t('数量'),
						key: 'query03',
						type: 'text'
					},
					{
						text: this.$t('唛头'),
						key: 'query30',
						type: 'input',
						index:0
					},
					{
						text: this.$t('是否拍照'),
						key: 'isRadio',
						type: 'radio',
						list:[
							{
								text:'是',
								value:'1'
							},
							{
								text:'否',
								value:'0'
							}
						]
					},
				],
				FileUrl:[],
				ArrangeTextitem:{},
			}
		},
		onLoad() {
		},
		
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
		},
		methods: {
			radioGroupChange(){
				this.form.query2 = ""
			},
			xmKeyboardConfirm(e){
				this.form.query2 = e
			},
			showKeyboard(ref){
                this.$refs[ref].toShow(this.value)
            },
			uInputClick(){
				let data = {
					params:{
						listType:'guihao_jipei',
						query02:"jipei",
						query03:this.warehouseCode,
						query04:"SXDaiKunBaoQu",
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						this.uSelectShow = true
						let arr = []
						res.data.result.records.map(item=>{
							arr.push({ value: item.query01, label:  item.query01 })
						})
						this.uSelectList = arr
					}else{
						return uni.showToast({title: "查询不到数据" ,icon: 'none'})
					}
				})	
			},
			ScanConfirm(e){
				if(e == 3){
					this.$refs.uForm.validate(valid => {
						if (valid) {
							this.loadData(1)
						}
					})
				}else{
					this.resetFocus('Focus' +(e+1))
				}
			},
			selectConfirm(e){
				let value =  e[0].value
				this.form['query1'] = value
				this.form['query2'] = ""
				this.getTotality()
				this.getalreadyAccomplish()
				this.queryCarNo(value)
			},
			queryCarNo(e){
				if(e){
					let data = {
						params:{
							listType:'queryCarNo',
							query02:e,
						}
					}
					this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
						console.log("queryCarNo  ",res);
						if(res.data.success){
							this.form.query2 = res.data.result.records[0].query01
						}
					})
				}
			},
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
						this.form.query4 = res.data.result.records.length
					}else{
						this.form.query4 = 0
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
						this.form.query5 = res.data.result.records.length
					}else{
						this.form.query5 = 0
					}
				})
			},
			// 文件回传
			uploadFileChange(e,index) {
				console.log(e);
				this.FileUrl = e
			},
			uploadsave(){
				let dataImBatchNoStatus = {
					params:{
						imBatchNo : this.form.query3,
					}
				}
				console.log(this.form.query3);
				this.$http.get('/busi/busiStockFreeze/checkImBatchNoStatus',dataImBatchNoStatus).then(res => {
					if(res.data.success){
						console.log("裝車凍結---",res);
						if(res.data.result.length > 0){
							return uni.showToast({title: "该机种已冻结" ,icon: 'none'})
						}else{
							if(this.ArrangeTextitem.query30 != this.ArrangeTextitem.query05 + " " +this.ArrangeTextitem.query06){
								this.music.error()
								return uni.showToast({title: "唛头校验不通过请确认！" ,icon: 'none'})
							}else{
								this.save(this.ArrangeTextitem)
							}
						}
					}else{
						return uni.showToast({title: "查询失败" ,icon: 'none'})
					}
				})
			},
			cancel2(){
				this.FileUrl = []
				this.ArrangeTextitem = ""
				this.$refs.popup2.close()
			},
			ArrangeTextConfirm(e,index,v){
				if(!this.form.query1) return this.$refs.uToast.show({title: '请选择系统柜号',type: 'error',})
				if(!this.form.query3) return this.$refs.uToast.show({title: '板号不能为空',type: 'error',})
				if(v.key == 'query28'){
					if(!e.query28) return this.$refs.uToast.show({title: '请扫描GM-B-1板',type: 'error',})
					let obj1 = utils.decodeGmB(e.query28)
					if(!obj1.query01){
						this.data[index].query28 = ""
						this.inputIndex = 1
						this.$nextTick(()=>{
							this.inputIndex = 0
						})
						this.music.error()
						 return this.$refs.uToast.show({title: 'GM-B-1板错误',type: 'error',})
					}
					if(obj1.query04 != 1){
						this.data[index].query28 = ""
						this.inputIndex = 1
						this.$nextTick(()=>{
							this.inputIndex = 0
						})
						this.music.error()
						return this.$refs.uToast.show({title: '请确认是否为GM-B-1板',type: 'error',})
					} 
					let data = {
						params:{
							listType:'KHGLJZGMA',
							query03:obj1.query01,// 客户编码
						}
					}
					this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
						if(res.data.success) {
							if(e.query08 == res.data.result.records[0].query02){
								this.inputIndex = 1
							}else{
								this.data[index].query28 = ""
								this.inputIndex = 0
								this.music.error()
								this.$refs.uToast.show({title: 'GM-A板和机种铭板信息不匹配',type: 'error',})

							}
						}else{
							this.form["query11"] = ""
							this.music.error()
							this.resetFocus('Focus11')
							this.$refs.uToast.show({title: 'GM-A板客户物料主数据查询不到',type: 'error',})

						}
					})
				}else if(v.key == 'query29'){
						if(!e.query28) return this.$refs.uToast.show({title: '请扫描GM-B-1板',type: 'error',})
						if(!e.query29) return this.$refs.uToast.show({title: '请扫描GM-B-2板',type: 'error',})
						let obj1 = utils.decodeGmB(e.query29)
						if(!obj1.query01){
							this.data[index].query29 = ""
							this.inputIndex = 0
							this.$nextTick(()=>{
								this.inputIndex = 1
							})
							this.music.error()
							 return this.$refs.uToast.show({title: 'GM-B-2板错误',type: 'error',})
						}
						if(obj1.query04 != 2){
							this.data[index].query29 = ""
							this.inputIndex = 0
							this.$nextTick(()=>{
								this.inputIndex = 1
							})
							this.music.error()
							return this.$refs.uToast.show({title: '请确认是否为GM-B-2板',type: 'error',})
						} 
						let data = {
							params:{
								listType:'KHGLJZGMA',
								query03:obj1.query01,// 客户编码
							}
						}
						this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
							if(res.data.success) {
								if(e.query08 == res.data.result.records[0].query02){
									this.inputIndex = 2
								}else{
									this.data[index].query29 = ""
									this.inputIndex = 1
									this.music.error()
									this.$refs.uToast.show({title: 'GM-A板和机种铭板信息不匹配',type: 'error',})

								}
							}else{
								this.form["query11"] = ""
								this.music.error()
								this.resetFocus('Focus11')
								this.$refs.uToast.show({title: 'GM-A板客户物料主数据查询不到',type: 'error',})

							}
						})
				}else if(v.key == 'query30'){
					if(!this.form.query2) return this.$refs.uToast.show({title: '车牌/货柜号不能为空',type: 'error',})
					if(e.query07 == '出口GM'){
						if(!e.query28) return this.$refs.uToast.show({title: '请扫描GM-B-1板',type: 'error',})
						if(!e.query29) return this.$refs.uToast.show({title: '请扫描GM-B-2板',type: 'error',})
					}
					if(!e.query30) return this.$refs.uToast.show({title: '请扫描唛头',type: 'error',})
					this.ArrangeTextitem = e
					if(e.isRadio == 1){
						this.$refs.popup2.open()
					}else{
						this.uploadsave()
					}
				} 
			},
			loadData(e){
				if(e == 1){
					this.data = []
				}
				if(!this.form.query1 || !this.form.query3) return 
				let data = {
					params:{
						listType:'SX_zhuangche_jipei',
						query02:this.warehouseCode,
						query03:this.form.query1,
						query04:this.form.query3,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						res.data.result.records.map((item)=>{
							if(item.query02.substring(0,2) == '99' || item.query02.substring(0,2) == '00'){
								item.query020 = utils.BoardNumberAnalysis(item.query02)
							}else{
								item.query020 = item.query02
							}
						})
						if(this.form.query1 && this.form.query3){
							this.inputIndex = 0
						}
						
						res.data.result.records.map(item=>{
							item.isRadio = '0'
						})
						this.data = [...this.data,...res.data.result.records]
						if(res.data.result.records[0].query07 == '出口GM'){
							this.Domlist =  [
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
								{
									text: this.$t('GM-B-1板'),
									key: 'query28',
									type: 'input',
									index:0
								},
								{
									text: this.$t('GM-B-2板'),
									key: 'query29',
									type: 'input',
									index:1
								},
								{
									text: this.$t('唛头'),
									key: 'query30',
									type: 'input',
									index:2
								},
							]
						}
					}else{
						let dataImBatchNoStatus = {
							params:{
								imBatchNo : this.form.query3,
							}
						}
						console.log(this.form.query3);
						this.$http.get('/busi/busiStockFreeze/checkImBatchNoStatus',dataImBatchNoStatus).then(res => {
							if(res.data.success){
								console.log("裝車凍結---",res);
								if(res.data.result.length > 0){
									return uni.showToast({title: "该机种已冻结" ,icon: 'none'})
								}else{
									return uni.showToast({title: "查询不到数据" ,icon: 'none'})
								}
							}else{
								return uni.showToast({title: "查询失败" ,icon: 'none'})
							}
						})
					}
				})
			},
			save(e){
				uni.showLoading({title: '请稍后',mask: true});
				let data = {
					  listType:"SXzhuangchebaocun",// 操作类型
					  query06:e.query02,
					  query07:this.warehouseCode,
					  query08:this.form.query2,
					  query03:this.FileUrl.join(","),
				}
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						this.music.success()
						this.form.query3 = ''
						this.inputIndex = -1
						this.data = []
						this.getTotality()
						this.resetFocus("Focus3") 
						this.cancel2()
						this.getalreadyAccomplish()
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
			titleBarRightClick(){
					let str = `?query1=${this.form.query1}&query2=${this.form.query2}`
					uni.navigateTo({
						url:"/pages/SXMD/truckLoading/truckLoadingDetails" + str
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
			font-size: 32rpx;
			color:  var(--primary-color);
			text-align: right;
			margin-bottom: 10rpx;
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
		.CP_GH{
			width: 100%;
			display: flex;
			.tet_CP_GH{
				flex: 1;
			}
		}
		
		.show-box-bg2{
			.conten2 {
				padding: 10rpx;
				padding-bottom: 100rpx;
			}
		}
		
		
		.wx-login-box {
			width: 100%;
			position: fixed;
			top: 0;
			left: 0;
			height: 100%;
			background-color: rgba(0, 0, 0, 0.6);
			z-index: 1000;
			
			.conten2 {
				width: 90%;
				background-color: #fff;
				z-index: 1;
				display: flex;
				flex-direction: column;
				position: absolute;
				top: 50%;
				left: 50%;
				transf orm: translate(-50%, -50%);
				border-radius: 14upx;
				height: 900rpx;
				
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
					color: black;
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
			.conten3{
				width: 90%;
				background-color: #fff;
				z-index: 1;
				display: flex;
				flex-direction: column;
				position: absolute;
				top: 50%;
				left: 50%;
				transf orm: translate(-50%, -50%);
				border-radius: 14upx;
				min-height: 400rpx;
				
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
					color: black;
					padding: 0 5%;
				}
				
				.btn-box2 {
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
			
			.btn-box2{
				position: absolute;
				bottom: 0;
				width: 100%;
				height: 50rpx;
				text-align: center;
			}
			table{
				width: 100%;
				tr{
					height: 50rpx;
				}
			}
		}
	}
</style>
