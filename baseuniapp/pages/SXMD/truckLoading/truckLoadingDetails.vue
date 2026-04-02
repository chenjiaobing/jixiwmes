<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="装车详情"></titleBar>
		<u-form :model="form" ref="uForm" class="Uform">
			<u-form-item label="系统柜号" label-width='200' prop="query2">
				<u-input v-model="form.query1" :placeholder="$t('请输入系统柜号')" :focus="FocusObj.Focus1" @confirm="searchConfirm"/>
			</u-form-item>
			<u-form-item label="车牌/货柜" label-width='200' prop="query2">
				<u-input v-model="form.query2" :placeholder="$t('请输入车牌/货柜')" :focus="FocusObj.Focus2" @confirm="searchConfirm"/>
			</u-form-item>
			<u-form-item label="叉板铭板" label-width='200' prop="query3">
				<u-input v-model="form.query3" :placeholder="$t('请扫描叉板铭板')" :focus="FocusObj.Focus3" @confirm="searchConfirm"/>
			</u-form-item>
			<view class="hint">总板数：{{data.length}}</view>
		</u-form>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower" v-if="data.length != 0">
			
			<detailCard v-for="(item,index) in data" :key="index">
				<template slot="title">
					<view class="title">{{$t('叉板铭板：')+ item.query02}}</view>
				</template>								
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
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
		<view class="" style="flex:1;" v-else>
			<u-empty  mode="list" ></u-empty>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				warehouseCode:"",
				form:{},
				params: {
					pageNo: 1,
					pageSize: 10
				},
				allNum:1, // 总页数
				status: 'more',
				value:'',
				FocusObj:{
					Focus1:true,
					Focus2:false,
				},
				Domlist:[
					{
						text:'车牌',
						key:'query07',
						type:'text',
					},{
						text:'装车人',
						key:'query05',
						type:'text',
					},{
						text:'装车时间',
						key:'query06',
						type:'text',
					},{
						text:'数量',
						key:'query03',
						type:'text',
					}
				],
				data:[],
			};
		},
		onLoad(e) {
			this.form = {
				...e
			}
			this.postData()
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
		},
		methods: {
			postData(){
				if(!this.form.query1) return
				let data = {
					params:{
						listType:'SXyizhuangguishuju',
						query02:this.warehouseCode,
						query03:this.form.query1,
						query04:this.form.query3,
						query05:this.form.query2,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success) {
						this.data = res.data.result.records
					}
				})
			},
		  // 搜索框回车事件
		  searchConfirm(e) {
			  this.postData()
		  },
		  // 列表卡片中输入框的回车事件
		  ArrangeTextConfirm(e) {},
		  // 入库事件
		  save(e){
			console.log(e);
		  },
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
		align-items: center;
		justify-content: center;
		flex-direction: column;
		.pageList {
			overflow: hidden;
			flex: 1;
			.title{
				font-size: 20px;
				color:var(--primary-color) ;
			}
		}
		
		/deep/ .u-form-item{
			padding: 2rpx 0;
		}	
		/deep/ .u-form-item--left__content__label{
			font-size: 40rpx;
		}
		.Uform{
			width: 90%;
			.Uinput{
				::placeholder{
					text-align: right;
				}
			}
		}
		.hint{
			width: 100%;
			padding-right: 20rpx;
			font-size: 32rpx;
			color:  var(--primary-color);
			text-align: right;
			margin-bottom: 10rpx;
		}
	}
</style>
