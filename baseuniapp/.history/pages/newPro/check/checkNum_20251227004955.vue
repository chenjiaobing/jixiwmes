<template>
	<view class="content" :style="$store.state.skin">
		<title-bar title="无单入库" :showRight="false"></title-bar>
		<view class="selector">
			<uni-data-select
			  v-model="value"
			  :localdata="range"
			  @change="change"
			></uni-data-select>
			<uni-data-select
			  v-model="value2"
			  :localdata="range2"
			  @change="change2"
			></uni-data-select>
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :key="index">
				<template slot="rightBtn">
					<image src="../../../static/subtract.png" class="pic"></image>
				</template>
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key"  :type="v.type" :title="v.text" v-model="item[v.key]"  fontSize='14' color='#000' :info="v.info"/>
				</template>
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
import { defineComponent, ref, reactive } from 'vue'
	export default defineComponent({
	  setup() {
	    const value = ref(0)
		const value2 = ref(1)
		const status = ref('more')
		const params = reactive({
			pageNo: 1,
			pageSize: 10
		})
		const allNum = ref(2) // 总页数
		const data = reactive([{
			query01:'FA23456',
			query02:'大苹果',
			query03:'2022-09-01',
			query04:'a',
			query05:'4',
			query06:'2',
			query07:'1',
			query08:'个',
		},{
			query01:'FA23456',
			query02:'大苹果',
			query03:'2022-09-01',
			query04:'a',
			query05:'4',
			query06:'2',
			query07:'1',
			query08:'个',
		}])
		const range = [
	          { value: 0, text: "0" },
	          { value: 1, text: "1" },
	          { value: 2, text: "2" },
	        ]
		const range2 = [
	          { value: 0, text: "0" },
	          { value: 1, text: "1" },
	          { value: 2, text: "2" },
	        ]
		const Domlist = [{
			text:'货品编码',
			key:'query01',
			type:'text',
			info: '请输入正确的货品编码'
		},{ {
			text:'货品名称',
			key:'query02',
			type:'text',
			info: '请输入货品名称'
		},{ {
			text:'生产日期',
			key:'query03',
			type:'DatePicker',
			info: '请选择生产日期'
		},{ {
			text:'批次',
			key:'query04',
			type:'input',
			info: '请输入批次信息'
		},{ {
			text:'数量',
			key:'query05',
			type:'input',
			info: '请输入数量'
		},{ {
			text:'箱数',
			key:'query06',
			type:'input',
			info: '请输入箱数'
		},{ {
			text:'托数',
			key:'query07',
			type:'input',
			info: '请输入托数'
		},{ {
			text:'单位',
			key:'query08',
			type:'text',
			info: '请输入单位'
		}]
		
		const change = (e) => {
		  console.log("e:", e);
		}
		const change2 = (e) => {
		  console.log("e:", e);
		}
		const scrollLower = () => {
		  if (params.pageNo >= allNum.value) {
		    status.value = "noMore"
		    return
		  } else {
		    status.value = "loading"
		  }
		setTimeout(()=>{
			params.pageNo++
			data.push({
				query01:'FA23456',
				query02:'大苹果',
				query03:'2022-09-01',
				query04:'a',
				query05:'4',
				query06:'2',
				query07:'1',
				query08:'个',
			})
			status.value = "more"
		},2000)
		}
		
		return {
			value,
			value2,
			status,
			params,
			allNum,
			data,
			range,
			range2,
			Domlist,
			change,
			change2,
			scrollLower
		}
	  }
	})
</script>

<style lang="less">
	.content{
		width: 100%;
		height: 100vh;
		display: flex;
		flex-direction: column;
		
		.pic {
			width: 50rpx;
			height: 50rpx;
		}
		
		.selector {
			padding: 20rpx 40rpx 0;	
			
			.uni-stat__select {
				margin-bottom: 15rpx;
			}
		}
		
		.pageList {
			overflow: hidden;
			flex: 1;
		}
		
	}
	
</style>