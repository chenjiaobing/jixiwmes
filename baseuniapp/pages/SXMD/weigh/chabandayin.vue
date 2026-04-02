<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="叉板打印"></titleBar>
		<search v-model="value" placeholder="请扫描序列号" @confirm="searchConfirm" :isFocus="FocusObj.Focus1"></search>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower" v-if="data.length != 0">
			<detailCard v-for="(item,index) in data" :key="index"  :hasBtn="true" :btnTitle="$t('打印')" @click="save(item)">
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" 
					:key="v.key" 
					:type="v.type" 
					:title="v.text" 
					v-model="item[v.key]"
					fontSize='14' 
					color='#000'
					@confirm="ArrangeTextConfirm(v)"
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
		<u-toast ref="uToast" />
		<model ref='uniModel'></model>
		
		<u-popup v-model="popupshow" width="80%" mode="center" border-radius="20" :mask-close-able="false" :closeable="true">
			<view class="popupshow">
				<view class="" style="display: flex;width: 100%;margin-bottom: 20rpx;">
					<view class="">打印机</view>
					<view class="formItemBody2"  :style="{color:value2.label?'#000':'#bbb'}" @click="uInputClick2('SX_DAYIN_JI')">
						{{value2.label?value2.label:$t('请选择')}}
					</view>
				</view>
				<u-button type="primary" @click="print2">完成</u-button>
			</view>
		</u-popup>
		
		<u-select v-model="uSelectShow" mode="single-column" :list="uSelectList"  @selectConfirm="selectConfirm"></u-select>
	</view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				uSelectShow:false,
				popupshow:false,
				selectkey:"",
				uSelectList:[],
				item:{},
				inputIndex:-1,
				warehouseCode:"",
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:1, // 总页数
				status: 'more',
				value:'',
				value2:'',
				FocusObj:{
					Focus1:true,
					Focus2:false,
				},
				Domlist:[{
						text:'叉板铭板',
						key:'query34',
						type:'text',
					},{
						text:'入库日期',
						key:'query03',
						type:'text',
					},{
						text:'数量',
						key:'query02',
						type:'text',
					}
				],
				data:[],
			};
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			if(uni.getStorageSync("SX_DAYIN_JI")){
				this.value2 = uni.getStorageSync("SX_DAYIN_JI")
			}
		},
		methods: {
			resetFocus(e){
				for(let key in this.FocusObj){
					this.FocusObj[key] = false
				}
				this.$nextTick(()=>{
					this.FocusObj[e] = true
				})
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
			selectConfirm(e){
				if(this.selectkey == "SX_DAYIN_JI"){
					uni.setStorageSync('SX_DAYIN_JI', e[0]);
					this.value2 = e[0]
				}
			},
			empty(){
				this.data = []
				this.value = ""
				this.item = {}
				this.popupshow = false
				this.uSelectShow = false
				this.resetFocus("Focus1")
			},
			save(e){
				this.item = e
				this.popupshow = true
			},
			print2(){
				if(!this.value2.value) return uni.showToast({title: "请选择打印机" ,icon: 'none'})
				let data = {
					listType:"SXPBDYchabanbiaoq", // 操作类型
					query02:this.warehouseCode,
					query03:this.item.query01,
					query05:this.value2.value,
					query06:"qita",
				}
				uni.showLoading({title: '请稍后',mask: true});
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						this.empty()
						this.popupshow = false
					}
				})
			},
		  // 搜索框回车事件
		  searchConfirm(e) {
		  //   if(this.value.substring(0,2) != '99' && this.value.substring(0,2) != '88' && this.value.substring(0,2) != '00'){
				// this.resetFocus("Focus1")
				// this.value = ''
				// return uni.showToast({title: "请扫描WMS系统板号进行打印" ,icon: 'none'})
		  //   }
			if(!this.value){
				this.resetFocus("Focus1")
				return this.$refs.uToast.show({title: '请扫描叉板',type: 'error'})
			}
			let obj = utils.decode(this.value)
			let data1 = {
				params:{
					listType:'sxchaxunxulioehaoweiyichaban',
					query02:obj.query01, // 物料
					query04:obj.query02, // 序列号
				}
			}
			this.$http.get('/base/lwpdaGapi/getList',data1).then(res => {
				let hb = res.data.result.records[0].query01
				let data2 = {
					params:{
						listType:'sxweiyichakanchaxunhebanma',
						query02:hb,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data2).then(res => {
					let hb2 = res.data.result.records[0].query01
					let data = {
						params:{
							listType:'sxchengzhing',
							query02:this.warehouseCode,
							query04:hb2,
						}
					}
					this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
						if(this.value){
							this.inputIndex = 0
							res.data.result.records.map(item=>{
								item.query34 = utils.BoardNumberAnalysis(item.query01)
							})
						}
						this.data = res.data.result.records
					})
				})
				
			})
			
			
			
			
			
			
			
		  },
		  // 列表卡片中输入框的回车事件
		  ArrangeTextConfirm(e) {},
		  // 上拉加载更多
		  scrollLower() {
		  	if (this.params.pageNo >= this.allNum) {
		  		this.status = "noMore"
		  		return
		  	} else {
		  		this.status = "loading"
		  	}
			setTimeout(()=>{
				this.params.pageNo++
				this.data.push({
					query01:'FA23456',
					query02:'大苹果',
					query03:'2022-09-01',
					query04:'a',
					query05:'4',
					query06:'2',
					query07:'1',
					query08:'个',
				})
			},2000)
		  },
		  }
	}
</script>

<style lang="less" scoped>
.content{
		width: 100%;
		height: 100vh;
		display: flex;
		flex-direction: column;
		.pageList {
			overflow: hidden;
			flex: 1;
			.title{
				font-size: 20px;
				color:var(--primary-color) ;
			}
		}
		
		.popupshow{
			width: 90%;
			background: #fff;
			padding: 30px 20px 10px 20px;
			border-radius: 20rpx;
			overflow: hidden;
			.formItemBody2{
				flex: 1;
				margin-left: 10rpx;
			}
		}
	}
</style>
