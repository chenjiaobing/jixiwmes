<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('序列号收货') +' (' +  data2.length + ') '"></titleBar>
		<u-form ref="uForm" class="Uform">
			<u-form-item label="收货单号" label-width='200' prop="query1" >
				<u-input v-model="form.query01" :placeholder="$t('请扫描收货单号')" :focus="FocusObj.Focus1"  @confirm="searchConfirm(1)"/>
			</u-form-item>
			<!-- <u-form-item label="叉板" label-width='200' prop="query2" >
				<u-input v-model="form.query02" :placeholder="$t('请扫描叉板')" :focus="FocusObj.Focus2"  @confirm="searchConfirm(2)"/>
			</u-form-item> -->
			<u-form-item label="序列号" label-width='200' prop="query3" >
				<u-input v-model="form.query03" :placeholder="$t('请扫描序列号')" :focus="FocusObj.Focus3"  @confirm="searchConfirm(3)"/>
			</u-form-item>
			<u-form-item label="" label-width='200' prop="query4">
				<view class="" style="display: flex;width: 100%;">
					<view class="" style="display: flex;width: 40%;">
						<view class="">库位属性</view>
						<view class="formItemBody2"  :style="{color:form.query04?'#000':'#bbb'}" @click="uInputClick2('SX_KUWEI_SHUXING')">
							{{form.query04?form.query04:$t('请选择')}}
						</view>
					</view>
					<view class="" style="display: flex;width: 60%;">
						<view class="">打印机</view>
						<view class="formItemBody2"  :style="{color:form.query7?'#000':'#bbb'}" @click="uInputClick2('SX_DAYIN_JI')">
							{{form.query7?form.query7:$t('请选择')}}
						</view>
					</view>
				</view>
			</u-form-item>
		</u-form>
		
		<view class="ominfolistClass" v-if="data.length != 0">
			<view class="ominfolistClass_title">
				<view class="jiz">机种</view>
				<view class="">数量</view>
				<view class="">已扫</view>
			</view>
			<view class="ominfolistClass_boy" v-for="(v,i) in data" :key="i">
				<view class="jiz">{{v.query01}}</view>
				<view class="">{{v.query04}}</view>
				<view class="">{{v.query10}}</view>
			</view>
		</view>
		
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>
		<!-- <detailCard v-for="(item,index) in data" :key="index" >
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
		</detailCard> -->
		
		<!-- <scroll-view scroll-y="true" class="pageList2" lower-threshold="30" @scrolltolower="scrollLower">
			<view class="itemText"  v-for="(item,index) in data2" :key="index" >
				<ArrangeText type="text" title="机种" v-model="item.query01" fontSize='14' />
				<ArrangeText type="text" title="序列号"v-model="item.query02" fontSize='14' />
				<ArrangeText type="text" title="数量"v-model="item.query04" fontSize='14' />
			</view>
		</scroll-view> -->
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
				warehouseCode:"",
				data:[],
				data2:[],
				value:'',
				form:{},
				FocusObj:{
					Focus1:true,
					Focus2:false,
					Focus3:false,
					Focus4:false
				},
				uSelectShow:false,
				uSelectList:[],
				Domlist: [
					{
						text: this.$t('机种'),
						key: 'query01',
						type: 'text'
					},
					{
						text: this.$t('数量'),
						key: 'query04',
						type: 'text'
					},
					{
						text: this.$t('已扫数量'),
						key: 'query10',
						type: 'text'
					},
				],
				Domlist2: [
					{
						text: this.$t('机种'),
						key: 'query03',
						type: 'text'
					},
					{
						text: this.$t('序列号'),
						key: 'count',
						type: 'text'
					},
				],
				checkedArr:[],
				form:{},
			}
		},
	
		onLoad() {
			this.form.query04 = 'L100'
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
		},
		onReady() {
		},
		methods: {
			searchConfirm(e){
				if(!this.form.query01) return this.$refs.uToast.show({title: '请扫描收货单',type: 'error',})
				if(e == 1){
					this.loadData(1) // 获取收货单数据
				}else if(e == 2){
					// 校验板号是否重复使用
					this.resetFocus('Focus3')
				}else if(e == 3){
					// 扫描序列号
					let obj = utils.decode(this.form.query03)
					// 判断是否扫够
					let int1 = ""
					let int2 = ""
					console.log(12321);
					this.data.map((item)=>{
						if(item.query01 == obj.query01 && Number(item.query04) == Number(item.query10) ){
							int1 = 1
						}
						if(item.query01 == obj.query01){
							int2 = 1
						}
					})
					console.log(123211111);
					if(!int2){
						this.music.error()
						this.$refs.uToast.show({title:"任务中不存在"+obj.query01,type: 'error',})
						this.form["query03"] = ""
						this.resetFocus('Focus3')
						return 
					}
					
					if(int1){
						this.music.error()
						this.$refs.uToast.show({title:obj.query01 + "数量已够",type: 'error',})
						this.form["query03"] = ""
						this.resetFocus('Focus3')
						return 
					}
					console.log(123222221);
					// 判断是否重复扫描机种
					let int = ""
					this.data2.map((item)=>{
						if(item.query01 == obj.query01 && item.query02 == obj.query02 ){
							int = obj.query01
						}
					})
					if(int){
						this.music.error()
						this.$refs.uToast.show({title: this.form["query03"] + "重复扫描",type: 'error',})
						this.form["query03"] = ""
						this.resetFocus('Focus3')
						return 
					}
					
					
					let data = {
						params:{
							listType:'SXsaoMiaoSN2',
							query02:obj.query02,// 物料编码
							query03:obj.query01,// 物料编码
						}
					}
					this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
						if(res.data.success) {
							let item = res.data.result.records[0]
							this.data2.push({...obj,query03:item.query02,query04:obj.query03?obj.query03:1,query05:item.query03,query06:obj.query04})
							this.data.map(item=>{
								if(item.query01 == obj.query01){
									item.query10 = Number(item.query10) + (obj.query03?Number(obj.query03):1)
								}
							})
							this.form["query03"] = ""
							this.resetFocus('Focus3')
						}else{
							this.music.error()
							this.$refs.uToast.show({title: "查询不到序列号物料信息/序列号已入库",type: 'error',})
							this.form["query03"] = ""
							this.resetFocus('Focus3')

						}
					})
				}
			},
			loadData(e){
				if(e == 1){
					this.data = []
				}
				let data = {
					params:{
						listType:'sx_xuliehaoruku',
						query02:this.form.query01,
						pageNo: 1,
						pageSize: 1000000
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						res.data.result.records.map(item=>{
							item.query10 = 0
						})
						this.data = [...this.data,...res.data.result.records]
						this.resetFocus('Focus3')
					}else{
						this.form.query01 = ""
						this.resetFocus('Focus1')
						this.$refs.uToast.show({title: "查询不到任务信息",type: 'error',})
					}
				})
			},
			FAsave(){
				let that = this
				if(this.data2.length == 0) return this.$refs.uToast.show({title: '请选择扫描序列号！',type: 'error',})
				if(!this.form.query01) return this.$refs.uToast.show({title: '请扫描收货单！',type: 'error',})
				if(!this.form.query7) return this.$refs.uToast.show({title: '请选择打印机！',type: 'error',})
				if(!this.form.query04) return this.$refs.uToast.show({title: '请选择库位属性',type: 'error',})
				this.$refs.uniModel.open({
					title:'提示',
					content:'是否确认收货',
					success(e) {
						if(e.confirm){
							that.FApostdata()
						}
					}
				})
			},
			FApostdata(){
				let arr = []
				this.data2.map((v,i)=>{
					arr.push(v.query02+"-_"+v.query01+"-_"+v.query03+"-_"+Number(v.query04) +"-_"+v.query05 +"-_"+v.query06)
				})
				let data = {
					listType:"SNFASaoMiaoBaoCun",// 操作类型
					query02:this.warehouseCode,// 仓库
					query03:arr.join(","),// SN
					// query08:this.form.query02,// 板号
					query09:this.form.query04,// 库位属性
					query10:this.form.query7,// 打印机
					query11:this.form.query01,// 单号
					query18:this.form.query01,// 收货单号
				}
				uni.showLoading({title: '请稍后',mask: true});
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						this.empty()
					}
				})
			},
			
			// 下拉框选择后赋值
			selectConfirm(e) {
				if(this.selectkey == "SX_KUWEI_SHUXING"){
					this.form.query04 = e[0].value
				}else{
					this.form.query7 = e[0].value
				}
				console.log(this.selectkey);
			},
			// 点击库位属性和打印机选择框
			uInputClick2(e){
				this.selectkey = e
				if(e == 'SX_CHABAN'){
					let arr = []
					console.log(this.chabanlist);
					this.chabanlist.map(item=>{
						arr.push({value: item.query01, label: item.query01 })
					})
					this.uSelectList = arr
					this.uSelectShow = true
				}else{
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
				}
				
			},
			empty(){
				this.data = []
				this.data2 = []
				this.form.query02 = ''
				this.form.query03 = ''
				this.value = ""
				this.resetFocus('Focus1')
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
		.ominfolistClass{
			width: 90%;
			margin-top: 10rpx;
			flex: 1;
			.ominfolistClass_title{
				width: 100%;
				display: flex;
				align-items: center;
				justify-content: space-around;
				.jiz{
					width: 40%;
				}
				view{
					height: 50rpx;
					width: 30%;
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
					width: 40%;
				}
				view{
					border-top:1rpx solid #333;
					border-left: 1rpx solid #333;
					height: 50rpx;
					width: 30%;
					display: flex;
					align-items: center;
					justify-content: center;
				}
				&:last-child{
					border-bottom: 1rpx solid #333;
				}
			}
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
