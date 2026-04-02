<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="入库解捆退回"></titleBar>
		<u-form ref="uForm" class="Uform">
			<u-form-item label="叉板" label-width='200' prop="query2">
				<u-input v-model="value" :placeholder="$t('请扫描叉板')"  @confirm="searchConfirm"/>
			</u-form-item>
			<u-form-item label="解捆类型" label-width='200' prop="query4">
			<!-- <u-radio-group v-model="value2">
				<u-radio name="BBL">不保留板号</u-radio>
				<u-radio name="BL" >保留板号</u-radio>
			</u-radio-group> -->
			<u-radio-group v-model="value2" v-if="warehouseCode !== 'PMZ'">
			    <u-radio name="BBL">不保留板号</u-radio>
			    <u-radio name="BL">保留板号</u-radio>
			  </u-radio-group>
			  <u-radio-group v-model="value2" v-else>
			    <u-radio name="BBL">不保留板号</u-radio>
			  </u-radio-group>
			</u-form-item>
		</u-form>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower" v-if="data.length != 0">
			<detailCard v-for="(item,index) in data" :key="index"  :hasBtn="true" :btnTitle="$t('入库解捆')" @click="save(item)">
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
	</view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				inputIndex:-1,
				warehouseCode:"",
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:1, // 总页数
				status: 'more',
				value:'',
				value2:"BBL",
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
					},{
						text:'库位属性',
						key:'query04',
						type:'text',
					},{
						text:'仓位',
						key:'query05',
						type:'text',
					},{
						text:'抬头文本',
						key:'query10',
						type:'input',
					}
				],
				data:[],
			};
		},
		onShow(){
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
		},
		methods: {
			empty(){
				this.data = []
				this.value = ""
				this.value2 = "BBL"
			},
			save(ev){
				let that = this
				this.$refs.uniModel.open({
					title:'提示',
					content:'当前解捆类型为：' + (that.value2 == 'BBL'?'不保留板号':'保留板号') + '， 请确认是否解捆！',
					success(e) {
						if(e.confirm){
							uni.showLoading({title: '请稍后',mask: true});
							let arr = []
							let data = {
								listType:"SXRKjiekun",// 操作类型
								query02:that.warehouseCode,// 仓库
								query03:ev.query01,// 叉板
								query04:that.value2,// 解捆类型
								query10:ev.query10, //抬头文本
							}
							that.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
								uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
								if(res1.data.success) {
									that.empty()
								}
							})
						}
					}
				})
				
			},
		  // 搜索框回车事件
		  searchConfirm(e) {
			if(!this.value) return this.$refs.uToast.show({title: '请扫描源仓位',type: 'error'})
			let data = {
				params:{
					listType:'RKjiekun',
					query02:this.warehouseCode,
					query03:this.value,
				}
			}
			this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
				if(this.value){
					this.inputIndex = 0
				}
				if(res.data.success){
						res.data.result.records.map(item=>{
							item.query34 = utils.BoardNumberAnalysis(item.query01)
						})
					this.data = res.data.result.records
				}
				// uni.showToast({title: res.data.message ,icon: 'none', duration: 3000})
			})
		  },
		  // 列表卡片中输入框的回车事件
		  ArrangeTextConfirm(e) {},
		  // 上拉加载更多
		  scrollLower() {
		  	if (this.params.pageNo >= this.allNum) {
		  		this.status = "noMore"

		  	} else {
		  		this.status = "loading"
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
		.pageList {
			overflow: hidden;
			flex: 1;
			.title{
				font-size: 20px;
				color:var(--primary-color) ;
			}
		}
		
	}
</style>
