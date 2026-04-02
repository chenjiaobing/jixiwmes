<template>
	<view class="content" :style="$store.state.skin">
		<titleBar title="捆包"></titleBar>
		<u-form :model="form" ref="uForm" class="Uform">
			<u-form-item label="系统柜号" label-width='200' prop="query1">
				<view 
					class="formItemBody" 
					:style="{color:form.query1?'#000':'#bbb'}"  
					@click="uInputClick(1)">
					{{form.query1?form.query1:$t('请选择系统柜号')}}
				</view>
			</u-form-item>
			<u-form-item label="交货单" label-width='200' prop="query2">
				<view
					class="formItemBody" 
					:style="{color:form.query2?'#000':'#bbb'}"  
					@click="uInputClick(2)">
					{{form.query2?form.query2:$t('请选择交货单')}}
				</view>
			</u-form-item>
			<u-form-item label="物流叉板" label-width='200' prop="query3" v-if="list3.length != 0">
				<view
					class="formItemBody" 
					:style="{color:form.query3?'#000':'#bbb'}"  
					@click="uInputClick(3)">
					{{form.query3?form.query3:$t('请选择物流叉板')}}
				</view>
			</u-form-item>
			<u-form-item label="叉板" label-width='200' prop="query3">
				<u-input v-model="form.query4" :placeholder="$t('请输入/扫描叉板')" :focus="FocusObj.Focus4" @confirm="ScanConfirm(4)"/>
			</u-form-item>
			<u-form-item label="包材" label-width='200' prop="query5" @click="uInputClick(5)">
				<view
					class="formItemBody" 
					:style="{color:form.query5.label?'#000':'#bbb'}"  
					@click="uInputClick(5)">
					{{form.query5.label?form.query5.label:$t('请选择包材')}}
				</view>
			</u-form-item>
			<u-form-item label="序列号" label-width='200' prop="query6">
				<input v-model="query0222" :focus="FocusObj.Focus6" :placeholder="$t('请扫描序列号')" @input="shuruScanCode"/>
				<!-- <u-input v-model="form.query6" :placeholder="$t('请扫描序列号')" :focus="FocusObj.Focus6" @confirm="ScanConfirm(6)"/> -->
			</u-form-item>
			<u-form-item label="打印机" label-width='200' prop="query6">
				<view class="" style="display: flex;width: 60%;">
					<view class="formItemBody2"  :style="{color:form.query16.label?'#000':'#bbb'}" @click="uInputClick2('SX_DAYIN_JI')">
						{{form.query16.label?form.query16.label:$t('请选择')}}
					</view>
				</view>
			</u-form-item>
			<u-button type="primary" @click="save">{{$t('捆包完成')}}</u-button>
		</u-form>
			<view class="ominfolistClass" v-if="ominfolist.length != 0">
				<view class="ominfolistClass_title">
					<view class="jiz">机种</view>
					<view class="">数量</view>
					<view class="">已扫</view>
				</view>
				<view class="ominfolistClass_boy" v-for="(v,i) in ominfolist" :key="i">
					<view class="jiz">{{v.query01}}</view>
					<view class="">{{v.query03}}</view>
					<view class="" :style="{color:v.query03 == v.query04?'#F00':'#000'}">{{v.query04}}</view>
				</view>
			</view>
			<view class="" style="flex:1;" v-else>
				<u-empty  mode="list" ></u-empty>
			</view>
		<!-- @confirm="confirm" -->
		<u-modal v-model="modalShow" :content="modalContent" show-cancel-button @confirm="modalConfirm"></u-modal>
		<u-select v-model="uSelectShow" mode="single-column" :list="uSelectList"  @selectConfirm="selectConfirm"></u-select>
		<u-toast ref="uToast" />
		<model ref='uniModel'></model>
	</view>
</template>

<script>
	import utils from "../../../utils/utils.js"
	export default {
		data() {
			return {
				query0222:"",
				ominfolist:[],
				modalShow:false,
				modalID:"",
				modalContent:"",
				warehouseCode:"",
				uSelectIndex:0,
				uSelectShow:false,
				uSelectList:[],
				list1:[],
				list2:[],
				list3:[],
				list5:[],
				params: {
					pageNo: 1,
					pageSize: 10
				},
				form:{
					query5:{},
					query16:{},
				},
				FocusObj:{
					Focus1:true,
					Focus2:false,
					Focus3:false,
					Focus4:false,
					Focus5:false,
					Focus6:false,
				},
				Domlist:[
					{
						text:'传票号',
						key:'query01',
						type:'text',
					},{
						text:'叉板铭板',
						key:'query02',
						type:'text',
					},{
						text:'入库日期',
						key:'query03',
						type:'text',
					},{
						text:'数量',
						key:'query04',
						type:'text',
					},{
						text:'仓位',
						key:'query05',
						type:'input',
					}
				],
				data:[],
				XLHlist:[],
				JHDlist:[],
				WlKunBao:'',
				WUKBlist:[],
				Dqianchaban:"",
				CYXlhList:[],
				oldScanEquip:"",
			};
		},
		onShow() {
			this.warehouseCode = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			if(uni.getStorageSync("SX_DAYIN_JI")){
				this.form.query16 = uni.getStorageSync("SX_DAYIN_JI")
			}
		},
		onUnload(){
			console.log(this,'-------');
			if(this.form.query2){
				this.getjiaohuodan(this.form.query2,"qxrwjs")
			}
		},
		methods: {
			xuanzheqingkong(e){
				if(e){
					if(e == 1){
						this.form = {
							query1:this.form.query1,
							query5:{},
							query16:this.form.query16,
						}
					}else{
						this.form = {
							query1:this.form.query1,
							query2:this.form.query2,
							query5:{},
							query16:this.form.query16,
						}
					}
				}else{
					this.form = {
						query5:{},
						query16:this.form.query16,
					}
				}
				this.query0222 = ""
				this.ominfolist = []
				this.modalShow = false
				this.modalID = ""
				this.modalContent = ""
				this.uSelectIndex = e
				this.uSelectShow = false
				this.uSelectList = []
				this.list1 = []
				this.list2 = []
				this.list3 = []
				this.list5 = []
				this.data = []
				this.XLHlist = []
				this.JHDlist = []
				this.WlKunBao = ''
				this.WUKBlist = []
				this.Dqianchaban = ""
				this.oldScanEquip = ""
			},
			shuruScanCode(e) {
				 setTimeout(() => {
					this.query0222 = "";
					this.resetFocus('Focus6')
				}, 10);
				if ((e.detail.value.length - this.oldScanEquip.length) > 2) { //pda扫描的是多个字符（3个以上），自己输入是一个一个(有可能会有2个)
					let value = e.detail.value
					this.ces(value)
					this.oldScanEquip = ""
				} else {
					this.oldScanEquip = e.detail.value 
				}
			},
			ces(value){
				if(!this.form.query1){
					uni.showToast({title: "请选择系统柜号",icon: 'none'})
					this.music.error()
					return 
				}  
				let obj = utils.decode(value)
				
				let ind = ''
				this.XLHlist.map(item=>{
					if(item.query02 == obj.query02 && item.query01 == obj.query01){
						ind = item.query02
					}
				})
				
				if(ind){
					uni.showToast({title:value + '重复',icon: 'none'})
					this.music.error()
					return 
				}
				
				let io = ""
				let io2= ""
				this.JHDlist.map(item=>{
					if(obj.query01 == item.query01){
						if(Number(item.query10)  == Number(item.query03)){
							io = value
						}
						io2 = obj.query01
					}
				})
				if(!io2){
					uni.showToast({title: "此交货单没有该物料",icon: 'none'})
					this.music.error()
					return 
				}
				if(io){
					uni.showToast({title: "此交货单" + io + '物料已够',icon: 'none'})
					this.music.error()
					return 
				}
				
				
				// 查询当前扫码的序列号是否存在在当前插板
				let itr = -1
				for (var i = 0; i < this.CYXlhList.length; i++) {
					let item = this.CYXlhList[i]
					if(item.query02 == obj.query01 && item.query03 == obj.query02){
						itr = item
					}
				}
				if(itr == -1){
					this.music.error()
					uni.showToast({title:"找不到当前仓位中" + value,icon: 'none'})

				}else{
					this.XLHlist.push({...obj,query03:itr.query04,query04:itr.query05})
					this.music.success()
					this.JHDlist.map(item=>{
						if(item.query01 == obj.query01){
							item.query10 = Number(item.query10) + 1
						}
					})
					this.jisuan()
				}
			}, 
			SX_XIAJIA_XLH(str){
				let ar1 = []
				let data = {
					params: {
						listType: 'SX_XIAJIA_XLH2',
						query02: this.warehouseCode,
						query04: str,
					}
				}
				this.$http.get('/base/lwpdaGapi/getList', data).then(res => {
					if (res.data.success) {
						this.CYXlhList = res.data.result.records
					}
				})
			},
			getWLKB(linkNo){
				let data = {
					params:{
						listType:'SX_PMZ_WULIUKUNBAO',
						query02:linkNo
					}
				}
				this.$http.get("/base/lwpdaGapi/getList",data).then(res => {
					if(res.data.success){
						this.list3 = res.data.result.records
					}
				})
			},
			getWlKunBao(){
				console.log(this.ominfolist)
				this.$http.get("/pda/pdaPost/huoqumaitouliushui").then(res => {
					
				})
			},
			// 点击库位属性和打印机选择框
			uInputClick2(e){
				this.uSelectIndex = e
				if(e == 'SX_CHABAN'){
					let arr = []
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
								this.uSelectList = arr
							}
							this.uSelectShow = true
						}
					})
				}
				
			},
			getjiaohuodan(Ids,type){
				// 交货单解锁锁定
				let data = {
					list01: [{id:Ids}],
					sourceType: type
				}
				this.$http.post('/pda/pdaPost/SxsuodinOmNo', data).then(res1 => {})
			},
			itemTextClose(e){
				this.modalShow = true
				this.modalContent = "确认删除" + e.query02 + "?"
				this.modalID = e.query02
			},
			// 确认删除序列号
			modalConfirm(){
				this.XLHlist.map((item,index)=>{
					if(item.query02 == this.modalID){
						this.XLHlist.splice(index,1)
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
			ScanConfirm(e){
				if(e == 6){

				}else{
					if(e == 4){
						if (!this.form.query1) return uni.showToast({title: "请先选择系统柜号！",icon: 'none'})
						if (!this.form.query2) return uni.showToast({title: "请先选择交货单！",icon: 'none'})
						if (!this.form.query4) return uni.showToast({title: "请先扫描叉板！",icon: 'none'})
						if(this.form['query4'].substring(0,6) != 'PMRZG1'){
							this.form['query4'] = ""
							this.resetFocus('Focus' + (e))
							return uni.showToast({title: "叉板要以PMRZG1开头！" ,icon: 'none'})
						}
						if(this.Dqianchaban){
							if(this.Dqianchaban != this.form.query4){
								this.form['query4'] = ""
								this.resetFocus('Focus' + (e))
								return uni.showToast({title: "上次捆包叉板为" + this.Dqianchaban ,icon: 'none'})
							}
						}
						this.getMTLS(this.form.query2,this.warehouseCode,this.form.query4)
					}
					this.resetFocus('Focus' + (e + 1))
				}
			},
			jisuan(){
				this.ominfolist.map(item=>{
					let ids = 0
					this.XLHlist.map(v=>{
						if(item.query01 == v.query01){
							ids = Number(ids) + Number(v.query04) 
						}
					})
					item.query04 = ids
				})
			},
			selectConfirm(e) {
				let value =  e[0].value
				console.log(value);
				let Jj = "" // 旧交货单
				if(this.form['query' + this.uSelectIndex]){
					Jj = this.form['query' + this.uSelectIndex]
				}
				this.form['query' + this.uSelectIndex] = value
				if(this.uSelectIndex == 1){
					this.form.query3 = ""
					this.list3 = []
					this.XLHlist = []
					this.SX_XIAJIA_XLH(this.form['query' + this.uSelectIndex])
					this.xuanzheqingkong(this.uSelectIndex)
				}else if(this.uSelectIndex == 2){
					this.xuanzheqingkong(this.uSelectIndex)
					if(Jj && Jj != this.form.query2){
						this.getjiaohuodan(Jj,"qxrwjs")
						this.getjiaohuodan(this.form.query2,"suodin")
					}else  if(!Jj){
						this.getjiaohuodan(this.form.query2,"suodin")
					}
					let	data = {
						params:{
							listType:"SXdaikunbaorenw",
							query02:this.warehouseCode,
							query03:this.form.query2,
						}
					}
					this.form.query3 = ""
					this.list3 = []
					this.form.query5 = {}
					this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
						res.data.result.records.map(item=>{
							item.query10 = 0
							item.query04 = 0
						})
						this.XLHlist = []
						let arr = JSON.parse( JSON.stringify(res.data.result.records))
						arr.map(item=>{
							item.query04 = 0
						})
						this.ominfolist = arr
						this.JHDlist = res.data.result.records
						this.JHDlist = res.data.result.records
						this.getWLKB(this.form.query2)
						console.log(this.JHDlist);
					})
				}else if(this.uSelectIndex == 3){
					let arr = []
					console.log(this.JHDlist,'----');
					let	data = {
						params:{
							listType:"SX_chaxun_kunbao",
							query02:this.warehouseCode,
							query03:this.form.query1,
							query06:this.form.query2,
							query05:value,
						}
					}
					this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
						console.log(this.list3,'----');
						this.list3.map(item=>{
							if(value == item.query02.trim()){
								arr.push({
									query01: item.query05,
									query02: "",
									query03: item.query04,
									query04: 0,
									query10: 0,
									query11: item.query03,
								})
							}
						})
						this.form.query5 = {label:arr[0].query11,value:arr[0].query11}
						if(res.data.success){
							let arrr = []
							arr.map(v=>{ // 需要困的
								res.data.result.records.map(item=>{ // 已经困的
									if(item.query08 == v.query01){
										let ituy = Number(v.query03) -  Number(item.query03)
										console.log(ituy,item.query08,v.query01,Number(v.query03),Number(item.query03),'--2932929');
										v.query03 = ituy >= 0?ituy:0
									}
								})
								if(v.query03 > 0){
									arrr.push({...v})
								}
							})
							console.log(res.data.result.records);
							console.log(arr);
							console.log(arrr);
							this.Dqianchaban = res.data.result.records[0].query02
							this.ominfolist = this.jisuan002(arrr)
							this.JHDlist =  this.jisuan002(arrr)
						}else{
							console.log(arr);
							this.ominfolist =  this.jisuan002(arr)
							this.JHDlist =  this.jisuan002(arr)
						}
					})
					// 选择了物流捆包，这时候应该自动获取到当前物流捆包的叉板号
				}else if(this.uSelectIndex == 5){
					this.form['query' + this.uSelectIndex] = e[0]
				}else if(this.uSelectIndex == 'SX_DAYIN_JI'){
					this.form['query16'] = e[0]
					uni.setStorageSync('SX_DAYIN_JI', e[0]);
				}
			},
			
			jisuan002(allData){
				var resultMap = {};
				allData.forEach(function(item) {
				    if (resultMap[item.query01]) {
				        resultMap[item.query01].query03 = (parseFloat(resultMap[item.query01].query03) + parseFloat(item.query03)).toFixed(3);
				    } else {
				        resultMap[item.query01] = {
				            query01: item.query01,
				            query02: item.query02,
				            query03: item.query03,
				            query04: item.query04,
				            query10: item.query10,
				            query11: item.query11
				        };
				    }
				});
				var resultArray = [];
				for (var key in resultMap) {
				    resultArray.push(resultMap[key]);
				}
				console.log(resultArray);
				return resultArray
			},
			uInputClick(e){
				this.uSelectIndex = e
				let data = {}
				if(e == 1){
					data = {
						params:{
							listType:"guihao_jipei_kunbao",
							query02:"jipei",
							query03:this.warehouseCode,
						}
					}
				}else if(e == 2){
					if(!this.form.query1) return this.$refs.uToast.show({title: '请先选择系统柜号',type: 'error',})
					data = {
						params:{
							listType:"kunbao_jiaohuodan",
							query02:this.form.query1,
							query03:this.warehouseCode,
						}
					}
				}else if(e == 3){
					let arr = []
					this.list3.map(item=>{
						arr.push({ value:item.query02.trim(), label:  item.query02.trim()})
					})
					// 使用 Set 对象来存储已经出现的 value
					let seen = new Set();
					// 使用 filter 方法创建一个新数组，其中不包含重复的项
					let uniqueArr = arr.filter(item => {
					    // 如果 Set 中不存在当前项的 value，则将其添加到 Set 中，并返回 true（保留该项）
					    if (!seen.has(item.value)) {
					        seen.add(item.value);
					        return true;
					    }
					    // 如果 Set 中已经存在当前项的 value，则返回 false（过滤掉该项）
					    return false;
					});
					this.uSelectList = uniqueArr
					this.uSelectShow = true
					return
				}else if(e == 5){
					if(this.list3.length != 0){
						return this.$refs.uToast.show({title: '物流捆包，不可更改',type: 'error',})
					}
					this.$http.get('/sys/dict/getDictItems/FABAOCAI').then(res => {
						if(res.data.success) {
							let arr = []
							res.data.result.map(item=>{
								arr.push({ value:item.value, label:  item.text})
							})
							this.uSelectList = arr
							this.uSelectShow = true
						}
					})
					return
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						this.uSelectShow = true
						let arr = []
						if(e == 5){
							res.data.result.records.map(item=>{
								arr.push({ value: item.query03, label:  item.query03 })
							})
						}else{
							res.data.result.records.map(item=>{
								arr.push({ value: item.query01, label:  item.query01 })
							})
						}
						this.uSelectList = arr
						this.uSelectShow = true
					}else{
						this.$refs.uToast.show({title: '查询不到数据',type: 'error',})
					}
				})
			},
		  // 入库事件
		  save(e){
			console.log(this.form);
			if (!this.form.query1) return uni.showToast({title: "请先选择系统柜号！",icon: 'none'})
			if (!this.form.query2) return uni.showToast({title: "请先选择交货单！",icon: 'none'})
			if (!this.form.query4) return uni.showToast({title: "请先扫描叉板！",icon: 'none'})
			if (!this.form.query5.label) return uni.showToast({title: "请先选择包材！",icon: 'none'})
			if (!this.form.query16.label) return uni.showToast({title: "请先选择打印机！",icon: 'none'})
			if (this.XLHlist.length == 0) return uni.showToast({title: "请先扫描序列号！",icon: 'none'})
			if(this.form.query4.substring(0,6) != 'PMRZG1'){
				this.form.query4 = ""
				this.resetFocus('Focus4')
				 return uni.showToast({title: "叉板要以PMRZG1开头！" ,icon: 'none'})
			}
			if(this.Dqianchaban){
				if(this.Dqianchaban != this.form.query4){
					this.form.query4 = ""
					this.resetFocus('Focus4')
					return uni.showToast({title: "上次捆包叉板为" + this.Dqianchaban ,icon: 'none'})
				}
			}
			let arr = []
			let arr2 = []
			this.XLHlist.map(item => {
				arr.push(item.query01 + "-_" + item.query02)
			})
			
			let that = this;
			this.getjiaohuodan(that.form.query2,"qxrwjs");
			this.$refs.uniModel.open({
				title:'提示',
				content:'是否捆包完成',
				success(ev) {
					if(ev.confirm){
						let newList = Array.from(new Set(arr2))
						let data = {
							listType: "SXkunbaobaocun", // 操作类型
							query03:arr.join(), // SN
							query04:that.form.query4, // 新叉板
							query05:that.form.query1, // 柜号
							query06:that.form.query2, // 交货单
							query07:that.form.query5.value, // 包材
							query10:that.form.query16.value, // 打印机
							query08:that.warehouseCode, // 仓库
							query09:newList.join(','), // 物料
							query11:that.form.query3, // 物料
						}
						uni.showLoading({title: '请稍后',mask: true});
						that.$http.post('/base/lwpdaPapi/postdata', data).then(res1 => {
							uni.showToast({title: res1.data.message,icon: 'none', duration: 3000})
							if (res1.data.success) {
								that.SX_XIAJIA_XLH(that.form.query1)
								that.qingkong()
							}
						})
					}
				}
			})
		  },
		  qingkong(){
			  this.form = {
				query1:this.form.query1,
			  	query5:{},
			  	query16:this.form.query16,
			  };
			  this.data = [];
			  this.XLHlist = [];
			  this.JHDlist = [];
			  this.WlKunBao = '';
			  this.WUKBlist = [];
			  this.Dqianchaban = "";
			  this.CYXlhList = [];
			  this.oldScanEquip = "";
			  this.query0222 = "";
			  this.ominfolist = [];
			  this.modalShow = false;
			  this.modalID = "";
			  this.modalContent = "";
			  this.uSelectIndex = 0;
			  this.uSelectShow = false;
		      this.uSelectList = [];
			  this.list1 = [];
			  this.list2 = [];
			  this.list3 = [];
		  }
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
			overflow: auto;
			width: 90%;
			flex: 1;
			margin-top: 10rpx;
			padding-bottom: 20rpx;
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
		.Uform{
			width: 90%;
			.formItemBody{
				width: 100%;
				height: 100%;
			}
		}
		/deep/ .u-form-item{
			padding: 2rpx 0;
		}
		.pageList2{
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
	}
</style>
