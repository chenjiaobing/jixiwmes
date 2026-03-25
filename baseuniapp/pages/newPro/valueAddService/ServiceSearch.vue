<template>
	<view class="box" :style="$store.state.skin">
		<title-bar :title="$t('选择')"></title-bar>
		<view class="searcher" v-if="this.obj.key == 'costSNo'">
			<search v-model="params.costSNo" @confirm="getChecked(1)" :placeholder="$t('请输入来源类型编号')" @close="clear"></search>
			<search v-model="params.costSName" @confirm="getChecked(1)" :placeholder="$t('请输入来源类型名称')" @close="clear"></search>
		</view>
		<view class="searcher" v-if="this.obj.key == 'costObjNo'">
			<search v-model="params.supplyNo" @confirm="getChecked(1)" :placeholder="$t('请输入计费对象编号')" @close="clear"></search>
			<search v-model="params.supplyZhName" @confirm="getChecked(1)" :placeholder="$t('请输入计费对象名称')" @close="clear">
			</search>
		</view>
		<view class="searcher" v-if="this.obj.key == 'costSoUnit'">
			<search v-model="params.unit" @confirm="getChecked(1)" :placeholder="$t('请输入单位')" @close="clear"></search>
		</view>
		<scroll-view scroll-y="true" class="pageList" lower-threshold="30" @scrolltolower="scrollLower">
			<detailCard v-for="(item,index) in data" :data="item" :hasRadio="true" :key="index" @checkChange="checkChange">
				<template slot="title">
					<view class="title">{{item.unit}}</view>
				</template>
				<template class="" slot="content">
					<ArrangeText v-for="(v,i) in Domlist" :key="v.key" :type="v.type" :title="v.text"
						v-model="item[v.key]" />
				</template>
			</detailCard>
			<uni-load-more :status="status"></uni-load-more>
		</scroll-view>
	<Ywatermark></Ywatermark> </view>
</template>

<script>
	export default {
		data() {
			return {
				allNum: 0, // 总页数
				status: 'more',
				checkedArr: [],
				params: {
					pageNo: 1,
					pageSize: 10
				},
				data: [],
				Domlist: [],
				url: {
					costSNo: '/bms/bmsCsType/list',
					costObjNo: '/base/baseSupply/list',
					costSoUnit: '/base/baseUnit/list',
				},
				obj: {}
			};
		},
		onLoad(e) {
			this.obj = JSON.parse(e.item)
			console.log(this.obj);
		},
		onShow() {
			this.loadData(1)
		},
		methods: {
			getChecked() {
				this.loadData(1)
			},
			checkChange(e) {
				let pages = getCurrentPages(); //获取page
				let prevPage = pages[pages.length - 2]; //上一个页面（父页面）
				console.log("上一页参数", )
				let obj = {
					...prevPage.$vm._data.obj,
				}
				if (this.obj.key == 'costSNo') {
					obj.costSNo = e.item.costSNo
					obj.costSName = e.item.costSName
					obj.costSDesc = e.item.costSDesc
				} else if (this.obj.key == 'costObjNo') {
					obj.costObjNo = e.item.supplyNo
					obj.costObjName = e.item.supplyZhName
				} else if (this.obj.key == 'costSoUnit') {
					obj.costSoUnit = e.item.unit
				}
				prevPage.$vm._data.obj = obj
				uni.navigateBack({  
					delta: 1
				});
				console.log(e.item)
			},
			// 单位
			loadData(e) {
				if (e == 1) {
					this.params.pageNo = 1;
					this.data = []
				}
				let data = {
					params: this.params
				}
				if (this.obj.key == 'costSNo') {
					this.Domlist = [
						{
							text: this.$t('来源类型编号'),
							key: 'costSNo',
							type: 'text',
						}, {
							text: this.$t('来源类型名称'),
							key: 'costSName',
							type: 'text',
						}, {
							text: this.$t('来源类型描述'),
							key: 'costSDesc',
							type: 'text',
						},
					]
				} else if (this.obj.key == 'costObjNo') {
					// data.params['supplyAttr'] = 'sup'
					this.Domlist = [
						{
							text: this.$t('计费对象编号'),
							key: 'supplyNo',
							type: 'text',
						}, {
							text: this.$t('计费对象名称'),
							key: 'supplyZhName',
							type: 'text',
						}
					]
				} else if (this.obj.key == 'costSoUnit') {
					this.Domlist = [{
						text: this.$t('计量单位'),
						key: 'unit',
						type: 'text',
					}, {
						text: this.$t('对外名称'),
						key: 'outName',
						type: 'text',
					}, {
						text: this.$t('对内名称'),
						key: 'inName',
						type: 'text',
					}, {
						text: this.$t('计量单位描述'),
						key: 'unitDesc',
					}]
				}
				this.$http.get(this.url[this.obj.key], data).then(res => {
					if (res.data.success) {
						this.allNum = res.data.result.total
						this.data = [...this.data, ...res.data.result.records]
						this.status = "noMore"
					}
				})
			},
			scrollLower() {
				if (this.params.pageNo >= this.allNum) {
					this.status = "noMore"
					return
				} else {
					this.status = "loading"
				}
				this.params.pageNo++
				this.loadData()
			},
		}
	}
</script>

<style lang="less" scoped>
	.box {
		width: 100%;
		height: 100vh;
		padding: 20rpx 30rpx;
		display: flex;
		flex-direction: column;

		.ArrangeText_t {
			width: 100%;
		}

		.itrme {
			margin: 10rpx 0;
			display: flex;
			align-items: center;
			border-bottom: 2rpx solid #eee;
		}

		.but_t {
			background-color: var(--primary-color);
			color: #fff;
			margin-top: 150rpx;
			width: 90%;
		}

	}

	.box {
		width: 100%;
		height: 100vh;
		display: flex;
		flex-direction: column;

		.pageList {
			overflow: hidden;
			flex: 1;

			.title {
				width: 100%;
				height: 80rpx;
				text-align: center;
				font-size: 40rpx;
				// background-color: pink;
			}

			.foot {
				width: 100%;
				// background-color: pink;
				text-align: center;
				color: #0793ff;
			}
		}
	}
</style>
