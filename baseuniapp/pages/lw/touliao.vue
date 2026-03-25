<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="投料"></titleBar>
		<search v-model="value1" placeholder="请扫描工单" @confirm="searchConfirm(1)" :isFocus="FocusObj.Focus1"></search>
		<search v-model="value2" placeholder="请扫描箱码" @confirm="searchConfirm(2)" :isFocus="FocusObj.Focus2"></search>
		<!-- 工单 -->
		<detailCard v-for="(item,index) in data" :key="index">
			<template class="" slot="content">
				<ArrangeText v-model="item['query01']"  type="text"  title="物料号"  fontSize='14'  color='#000'/>
				<ArrangeText v-model="item['query02']" type="text"  title="物料描述"  fontSize='14'  color='#000'/>
				<ArrangeText v-model="item['query03']" type="text"  title="数量"  fontSize='14'  color='#000'/>
			</template>
		</detailCard>
		<view class="hint"><text>箱数：{{data2.length}}</text><text>已选箱数：{{checkedArr.length}}</text>  </view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30"  v-if="data2.length != 0">
			<detailCard v-for="(item,index) in data2" :key="index" :hasRadio="true"  @checkChange="checkChange" :data='item'>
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
		<view class="" style="width: 94%;margin:20rpx auto;justify-content: fn;">
			<u-button type="primary" @click="save">投料</u-button>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				value1:"",
				value2:'',
				FocusObj:{
					Focus1:true,
					Focus2:false,
				},
				data:[],
				data2:[],
				Domlist:[
					{
						text:'箱号',
						key:'query08',
						type:'text',
					},
					{
						text:'物料',
						key:'query01',
						type:'text',
					},{
						text:'物料名称',
						key:'query02',
						type:'text',
					},{
						text:'单位',
						key:'query03',
						type:'text',
					},{
						text:'生产批次',
						key:'query04',
						type:'text',
					},{
						text:'入库批次',
						key:'query05',
						type:'text',
					},{
						text:'数量',
						key:'query06',
						type:'text',
					},{
						text:'投料数量',
						key:'query020',
						type:'input',
					},{
						text:'仓库',
						key:'query07',
						type:'text',
					}
				],
				checkedArr:[],
			};
		},
		methods: {
			async	save(e) {
			  if (!this.data.length || !this.checkedArr.length) {
			    return uni.showToast({ title: '工单数据或投料信息不能为空', icon: 'none' });
			  }
			  let ij = null;
			  for (const item of this.checkedArr) {
			    if (Number(item.query020) > Number(item.query06)) {
			      ij = item.query08;
			      break; 
			    }
			  }
			  if (ij) {
			    return uni.showToast({ title: `${ij}数量不能大于库存数量`, icon: 'none' });
			  }
			  uni.showLoading({title: '请稍后',mask: true});
			  for (let index = 0; index < this.checkedArr.length; index++) {
			    const item = this.checkedArr[index];
			    let data = {
			      listType: "touliao",
			      query01: this.value1,
			      query02: item.query08,
			      query06: item.query020,
			    };
			    try {
			      const res1 = await this.$http.post('/base/lwpdaPapi/postdata', data);
				  if(this.checkedArr.length == 1){
					  uni.showToast({ title: res1.data.message, icon: 'none' });
				  }
			      if (res1.data.success) {
			        this.checkedArr.splice(index, 1);
			        this.data2.forEach((item2, index2) => {
			          if (item2.query08 === item.query08) {
			            this.data2.splice(index2, 1);
			          }
			        });
			        index--;
			      }
			    } catch (error) {
			      console.error('接口调用失败:', error);
			    }
			  }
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
			checkChange(e) {
				if(e.status) {
					this.checkedArr.push(e.item)
				}else{
					this.checkedArr.map((item,index)=>{
						if(item.id == e.item.id){
							this.checkedArr.splice(index,1)
						}
					})
				}
				console.log(this.checkedArr);
			},
			searchConfirm(e){
				if(e == 1){
					this.getGongDan()
				}else{
					
					this.getXiangHao()
				}
			},
			getGongDan(){
				if(!this.value1) return uni.showToast({title:'请扫描工单',icon: 'none'})
				let data = {
					params:{
						listType:'touliao',
						query02:this.value1,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						this.data = res.data.result.records	  
						this.resetFocus('Focus2')
					}else{
						this.data = []
						this.resetFocus('Focus1')
					}
					uni.showToast({title:res.data.message ,icon: 'none'})
				})
			},
			getXiangHao(){
				if(!this.value1) return uni.showToast({title:'请扫描工单',icon: 'none'})
				if(!this.value2) return uni.showToast({title:'请扫描箱码',icon: 'none'})
				let ij = -1
				this.data2.map((item,index)=>{
					if(item.query08 == this.value2){
						ij = index
					}
				})
				if(ij != -1 ){
					this.value2 = ''
					this.resetFocus('Focus2')
					return uni.showToast({title:'箱码重复了',icon: 'none'})
				}
				let data = {
					params:{
						listType:'tlxmcx',
						query02:this.value2,
					}
				}
				let that = this;
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					this.value2 = ''
					this.resetFocus('Focus2')
					if(res.data.success){
						// // 提取第二个数组中的 query01 字段值
						// const query01ValuesArray2 = res.data.result.records.map(item => item.query01);
						// // 检查第一个数组中是否包含第二个数组中的 query01 值
						// const isQuery01InArray1 = that.data.some(item => query01ValuesArray2.includes(item.query01));
						// console.log("1:",res.data.result.records);
						// console.log("12:",that.data);
						// if (!isQuery01InArray1) {
						//   console.log('第一个数组中不包含第二个数组中的某个 query01 值');
						//   return uni.showToast({title:'扫描箱码与工单物料不符' ,icon: 'none'})
						// }
						res.data.result.records.map(item =>{
							item.check = true
							item.query020 = item.query06
							this.checkedArr.push(item)
						})
						this.data2 = [...this.data2,...res.data.result.records]
					}
					uni.showToast({title:res.data.message ,icon: 'none'})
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
		flex-direction: column;
		/deep/ .u-form-item{
			padding: 2rpx 0;
		}	
		/deep/ .u-form-item--left__content__label{
			font-size: 40rpx;
		}
		.pageList {
			overflow: hidden;
			padding: 20rpx 0;
			flex: 1;
			.itemText{
				width: 90%;
				padding: 5rpx 10rpx;
				border-radius: 20rpx;
				border: 1px solid #42b983;
				background: rgba(66,185,131,0.1);
				margin: 0 auto;
				margin-top: 10rpx;
			}
			.title{
				font-size: 20px;
				color:var(--primary-color) ;
			}
			.btn{
				width: 100%;
				display: flex;
				align-items: center;
				justify-content: space-around;
			}
		}
		.hint{
					width: 100%;
					padding:0 20rpx;
					font-size: 30rpx;
					color:  var(--primary-color);
					text-align: right;
					margin-bottom: 10rpx;
					display: flex;
					align-items: center;
					justify-content: space-between;
		}
		
	}
</style>
