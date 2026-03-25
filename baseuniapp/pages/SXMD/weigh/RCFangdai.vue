<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="日产防呆"></titleBar>
		<u-form :model="form" ref="uForm" class="Uform">
			<u-form-item label="序列号" label-width='200' prop="query2">
				<u-input v-model="form.query1" :placeholder="$t('请扫描序列号')" :focus="FocusObj.Focus1" @confirm="searchConfirm(1)"/>
			</u-form-item>
			<u-form-item label="客户铭板" label-width='200' prop="query2">
				<u-input v-model="form.query2" :placeholder="$t('请扫描客户铭板')" :focus="FocusObj.Focus2" @confirm="searchConfirm(2)"/>
			</u-form-item>
		</u-form>
		<view class="" style="margin-top: 20rpx;justify-content: fn;width: 90%;">
			<u-button type="primary" @click="save">完成</u-button>
		</view>
		<view class="hint"><text>已扫箱数：{{toto}}</text>  <text>总数量：{{data2.length}}</text></view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower" v-if="data2.length != 0">
			<view class="itemText"  v-for="(v,i) in data2" :style="{border:v.query29 == 1?'1px solid #42b983':'1px solid #eee',background:v.query29 == 1?'rgba(66,185,131,0.1)':''}">
				<ArrangeText type="text" :title="v.query01"v-model="v.query02" fontSize='14' />
				<!-- <u-icon v-show="v.query29 == 1" name="close" style="position: absolute;right: 10rpx;top: 10rpx;color: red;" @click="itemTextClose(v,i)"></u-icon> -->
			</view>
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
				whNo:"",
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
				Domlist:[{
						text:'叉板铭板',
						key:'query01',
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
						text:'重量',
						key:'query30',
						type:'input',
						index:0
					}
				],
				data:[],
				data2:[],
				xb:'',
				toto:0
			};
		},
		onShow(){
			this.whNo = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).whNo
		},
		methods: {
			jisuan(){
				let a = 0
				this.data2.map(item=>{
					if(item.query29 == '1'){
						a ++ 
					}
				})
				this.toto = a
			},
			itemTextClose(e,i){
				this.data2[i].query29 = 0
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
			empty(){
				this.resetFocus('Focus1')
				this.data = []
				this.value = ""
				this.data = []
				this.data2 = []
				this.xb = ''
				this.toto = 0
			},
			save(e){
				if(this.data2.length == 0 )  return this.$refs.uToast.show({title: '重量不能为空',type: 'error'})
				if(this.toto != this.data2.length){
					return  this.$refs.uToast.show({title: '存在未校验序列号',type: 'error'})
				}
				uni.showLoading({title: '请稍后',mask: true});
				let arr = []
				let data = {
					listType:"sxRCFangdai",// 操作类型
					query02:this.whNo,// 仓库
					query03:this.xb,// 叉板
				}
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						this.empty()
					}
				})
			},
		  // 搜索框回车事件
		  searchConfirm(e) {
			  if(!this.form.query1){
				  this.form["query1"] = ""
				  this.music.error()
				  this.resetFocus('Focus1')
				  this.$refs.uToast.show({title: '请扫描序列号',type: 'error'})
				  return
			  }  
			  if(e == 1){
				  if(this.data2.length == 0 ){
				  	let obj = utils.decode(this.form.query1)
				  	let data = {
				  		params:{
				  			listType:'SXchazhaoxuliehchaban',
				  			query02:obj.query01,
				  			query03:obj.query02,
				  			query04:'SXDaiZhuangCheQu',
				  		}
				  	}
				  	this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
				  		if(res.data.success){
				  			let item = res.data.result.records[0]
								if(item.query02 == '日产'){
									let data3 = {
										params:{
											listType:'SXchaxunrenwu',
											query02:item.query01,
										}
									}
									this.$http.get('/base/lwpdaGapi/getList',data3).then(res1 => {
										if(res1.data.success){
											let data2 = {
												params:{
													listType:'SXchaxunchabanxulieh',
													query02:item.query01,
												}
											}
											this.xb = item.query01
											this.$http.get('/base/lwpdaGapi/getList',data2).then(res2 => {
												res.data.result.records.map(item=>{
													item.query29 = 0
												})
												this.resetFocus("Focus2")
												this.data2 = res2.data.result.records
											})
										}else{
											this.form["query1"] = ""
											this.music.error()
											this.resetFocus('Focus1')
											this.$refs.uToast.show({title: '当前叉板已被校验',type: 'error',})
											return
										}
									})
								}else{
									this.form["query1"] = ""
									this.music.error()
									this.resetFocus('Focus1')
									this.$refs.uToast.show({title: '物料类型不正确',type: 'error',})
									return
								}
				  		}else{
							this.form["query1"] = ""
							this.music.error()
							this.resetFocus('Focus1')
							this.$refs.uToast.show({title: '查询不到数据',type: 'error',})
							return
						}
				  		
				  	})
				  }else{
				  	this.form["query2"] = ""
					this.resetFocus('Focus2')
				  }
			  }else if(e == 2){
				  	let obj = utils.decode(this.form.query1)
				  	let obj1 = utils.decodeRC(this.form.query2)
					let data = {
						params:{
							listType:'KHGLJZGM-DFRC',
							query03:obj1.query01,// 客户编码
						}
					}
					let int = []
					this.data2.map(item=>{
						if(item.query01 == obj.query01 && item.query31 == obj1.query02){
							int.push(item)
						}
					})
					if(int.length != 0){
						var uniqueArr = this.data2.filter((item, index, self) => 
						  index === self.findIndex((t) => (
						    t.query05 == item.query05
						  ))
						);
						console.log(uniqueArr,"uniqueArr");
						// 按照 qieru01 最大值进行排序
						uniqueArr.sort((a, b) => b.query05 - a.query05);
						let duut = uniqueArr[0].query05
						let iodi = -1
						int.map((item,index)=>{
							if(item.query05 == duut){
								iodi = index
							}
						})
						if(iodi != -1){
							this.form["query2"] = ""
							this.music.error()
							this.resetFocus('Focus2')
							this.$refs.uToast.show({title: '客户铭板重复扫描',type: 'error',})
							return
						}
						console.log(duut,"duut");
						if(Number(obj.query03)  != Number(duut)){
							console.log(int,"int");
							let iod = 0
							int.map(item=>{
								if(item.query31){
									iod += Number(item.query05)
								}
							})
							console.log(iod,"iod",Number(duut));
							if(Number(iod)  > Number(duut)){
								this.form["query2"] = ""
								this.music.error()
								this.resetFocus('Focus2')
								this.$refs.uToast.show({title: '端数板扫描数量出现问题，请确认',type: 'error',})
								return
							}
						}else{
							this.form["query2"] = ""
							this.music.error()
							this.resetFocus('Focus2')
							this.$refs.uToast.show({title: '客户铭板重复扫描',type: 'error',})
							return
						}
					}
					this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
						if(res.data.success) {
							if(obj.query01 == res.data.result.records[0].query02){
								let tiyu = -1
								this.data2.map((item,index)=>{
									if(item.query01 == obj.query01 && item.query02 == obj.query02){
										if(item.query30){
											tiyu = index
										}else{
											item.query29 = 1
											item.query31 = obj1.query02
										}
									}
								})
								if(tiyu != -1){
									this.resetFocus('Focus1')
									this.form["query1"] = ""
									this.form["query2"] = ""
									this.$refs.uToast.show({title: '此序列号已做防呆',type: 'error',})
									return
								}
								this.jisuan()
								this.resetFocus('Focus1')
								this.form["query1"] = ""
								this.form["query2"] = ""
							}else{
								this.form["query2"] = ""
								this.music.error()
								this.resetFocus('Focus2')
								this.$refs.uToast.show({title: '客户铭板和机种铭板信息不匹配',type: 'error',})
								return
							}
						}else{
							this.form["query2"] = ""
							this.music.error()
							this.resetFocus('Focus2')
							this.$refs.uToast.show({title: '客户物料主数据查询不到',type: 'error',})
							return
						}
						
					})
			  }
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
		align-items: center;
		justify-content: center;
		flex-direction: column;
		/deep/ .u-form-item{
			padding: 2rpx 0;
		}
		.pageList {
			overflow: hidden;
			flex: 1;
			.itemText{
				width: 90%;
				padding: 20rpx 10rpx 10rpx 10rpx;
				border-radius: 20rpx;
				border: 1px solid #eee;
				margin: 0 auto;
				margin-top: 10rpx;
				position: relative;
			}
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
			padding:0 20rpx;
			font-size: 32rpx;
			color:  var(--primary-color);
			text-align: right;
			margin-bottom: 10rpx;
			display: flex;
			align-items: center;
			justify-content: space-between;
		}
		
	}
</style>
