<template>
	<view class="box" :style="$store.state.skin">
		<titleBar :title="$t('质检详情')"></titleBar>
		<detailCard v-for="">
			<template slot="content">
				<ArrangeText 
				v-for="(v,i) in Domlist"  
				:type="v.type" 
				:title="v.text" 
				v-model="obj[v.key]"  
				fontSize='14'  
				:color="v.key=='query01'? '#0793ff':'#000'" 
				:previewData="v.key"></ArrangeText>
			</template>
		</detailCard>
		<view class="submitForm">
			<ArrangeText v-for="(v,i) in Domlist2" :key="obj[v.key]" :type="v.type" :title="v.text" v-model="value"  fontSize='14'  :color="v.key=='query06'? '#0793ff':'#000'"></ArrangeText>
			<!-- <ArrangeText type="file" title="上传凭据" v-model="value2"></ArrangeText> -->
			<view class="btn">
				<myButton :title="$t('确认')" width="100%" @click="save"></myButton>
			</view>
		</view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {		
		data() {
			return {
				value:'',
				value2:'',
				obj: {},
				ngData:['外观破损','卡壳'],
				submitFrom:{},
				Domlist:[{
					text:this.$t('检验类型'),
					key:'query06',
					type:'text'
				},{
					text:this.$t('单号'),
					key:'query01',
					type:'text'
				},{
					text:this.$t('货品名称'),
					key:'query02',
					type:'text'
				},{
					text:this.$t('货品编码'),
					key:'query03',
					type:'text'
				},{
					text:this.$t('批次'),
					key:'query04',
					type:'text'
				},{
					text:this.$t('数量'),
					key:'query05',
					type:'text'
				},{
					text:this.$t('检验方式文件'),
					key:'query11',
					type:'checkFile'
				}],
				Domlist2:[{
					text:this.$t('不良品数量'),
					key:'query08',
					type:'inputNumber'
				}]
			}
		},
		
		onLoad:function(options){
			this.obj = JSON.parse(options.obj) 
		},
		methods:{
			save() {
				// 调保存接口
				let data = {
					listType: 'zhijian',
					...this.obj,
					query01:this.obj.query01,
					query02:this.value?this.value:0,
					userNo:'',
				}
				uni.showLoading({title: this.$t('请稍后'),mask: true});
				this.$http.post('/base/pdaPapi/postdata2',data).then(v=>{
					uni.showToast({ title: v.data.message, icon: 'none'})
					if(v.data.success){
						uni.navigateBack({
							delta: 1
						})
					}
				})
			},
		}
	}
</script>

<style lang="less">
	
	.box {
		padding-top: 30rpx;
		
		.submitForm {
			padding: 0 50rpx;
			padding-bottom: 50rpx;
			.btn {
				margin: 0 auto;
				margin-top: 100rpx;
			}
			
		}
		.NG{
			view{
				width: 30%;
				height: 50rpx;
				border-radius: 20rpx;
				background-color: #fff;
				border: 2rpx solid #e3e3e3;
				text-align: center;
			}
		}
	}
	
	
</style>
