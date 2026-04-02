<template>
	<view class="content" :style="$store.state.skin">
		<titleBar :title="$t('捆包入库')">
			<template slot="right">
				<view class="" style="font-size: 16px;" @click="titleBarRightClick">{{$t('待入库') + '('+ data22.length + ')'}}</view>
			</template>
		</titleBar>
		<u-form :model="form" ref="uForm" class="Uform">
			<u-form-item label="传票号" label-width='200' prop="query2">
				<u-input v-model="form.query2" :placeholder="$t('请扫描传票号')" :focus="FocusObj.Focus2" @confirm="ScanConfirm(2)" />
			</u-form-item>
			<u-form-item label="序列号" label-width='200' prop="query1" >
				<u-input v-model="form.query1" :placeholder="$t('请扫描序列号')" :focus="FocusObj.Focus1"   @input="(e)=>queryInput(e,1)"/>
			</u-form-item>
			<u-form-item label="GM-A板" label-width='200' prop="query1" v-show="popupshow">
				<u-input v-model="form.query11" :placeholder="$t('请扫描GM-A板')" :focus="FocusObj.Focus11" @input="(e)=>queryInput(e,11)"/>
			</u-form-item>
			<u-form-item label="客户铭板" label-width='200' prop="query1" v-show="ISDfengrichan">
				<u-input v-model="form.query12" :placeholder="$t('请扫描东风日产客户铭板')" :focus="FocusObj.Focus12" @input="(e)=>queryInput(e,12)"/>
			</u-form-item>
			<u-form-item label="包材" label-width='200' prop="query3">
				<view class="formItemBody"  :style="{color:form.query3?'#000':'#bbb',background:form.query3?'rgba(99,99,99,0.1)':''}"  @click="uInputClick3()">
					{{form.query3?form.query3:$t('请选择包材')}}
				</view>
			</u-form-item>
			<u-form-item label="A5标签" label-width='200' prop="query4" v-if="isSaoMiaoA4">	
				<u-input v-model="form.query4" :placeholder="$t('请扫描A5标签')" :focus="FocusObj.Focus4" @confirm="ScanConfirm(4)"/>
			</u-form-item>
			<u-form-item label="重量(KG)" label-width='200' prop="query4">	
				<u-input v-model="form.query5" :placeholder="$t('请输入重量')" :focus="FocusObj.Focus5" @confirm="ScanConfirm(5)"/>
			</u-form-item>
			<u-form-item label="" label-width='200' prop="query4">	
				<view class="" style="display: flex;width: 100%;">
					<view class="" style="display: flex;width: 40%;">
						<view class="">库位属性</view>
						<view class="formItemBody2"  :style="{color:form.query6?'#000':'#bbb'}" @click="uInputClick2('SX_KUWEI_SHUXING')">
							{{form.query6?form.query6:$t('请选择')}}
						</view>
					</view>
					<view class="" style="display: flex;width: 60%;">
						<view class="">打印机</view>
						<view class="formItemBody2"  :style="{color:form.query7.label?'#000':'#bbb'}" @click="uInputClick2('SX_DAYIN_JI')">
							{{form.query7.label?form.query7.label:$t('请选择')}}
						</view>
					</view>
				</view>
			</u-form-item>
			<!-- <u-form-item label="打印机" label-width='200' prop="query4">	
			</u-form-item> -->
			<view class="" style="margin-top: 20rpx;justify-content: fn;">
				<u-button type="primary" @click="save">确认收货</u-button>
			</view>
		</u-form>
		<view class="hint"><text>已扫箱数：{{data.length}}</text>  <text>总数量：{{dataTotality}}</text></view>
		<scroll-view scroll-y="true" class="pageList2"  v-if="data.length != 0">
			<view class="itemText"  v-for="(v,i) in data" >
				<ArrangeText type="text" :title="$t('机种')"v-model="v.query01" fontSize='14' />
				<ArrangeText type="text" :title="$t('序列号')"v-model="v.query02" fontSize='14' />
				<ArrangeText :type="v.query11 == 1?'input':'text'" :title="$t('数量')" v-model="v.query10" fontSize='14' />
				<u-icon name="close" style="position: absolute;right: 10rpx;top: 10rpx;color: red;" @click="itemTextClose(v)"></u-icon>
				<text style="position: absolute;left: 10rpx;top: 5rpx;color: #1890ff;font-size: 12px;" @click="itemTextEdit(i)">编辑数量</text>
			</view>
		</scroll-view>
		<view class="" style="flex:1;" v-else>
			<u-empty text="序列号为空" mode="list" ></u-empty>
		</view>
		<u-select v-model="uSelectShow" z-index="10078" mode="single-column" :list="uSelectList"  @selectConfirm="selectConfirm"></u-select>
		<u-modal v-model="modalShow" :content="modalContent" show-cancel-button @confirm="modalConfirm"></u-modal>
		<model ref='uniModel'></model>
		<u-toast ref="uToast" />
		<!-- <u-popup v-model="popupshow" mode="center" duration="0">
			<search v-model="GMASn" placeholder="请扫描GM-A版" @confirm="GMAConfirm"></search>
		</u-popup> -->
		<u-popup v-model="popupshow2" mode="center" border-radius="20" :mask-close-able="false" :closeable="true"> 
			<view class="popupshow">
				<ArrangeText type="text" :title="$t('机种')" v-model="dataobj.query01" fontSize='14' />
				<ArrangeText type="text" :title="$t('序列号')" v-model="dataobj.query02" fontSize='14' />
				<ArrangeText type="input" :title="$t('数量')"  v-model="dataobj.query10" fontSize='14' />
				<u-button type="primary" @click="itemTextEditSave">完成</u-button>
			</view>
		</u-popup>
		
		<u-popup v-model="popupshow3" mode="center" border-radius="20" :mask-close-able="false" :closeable="true" width="90%" @close="popupshow3Close"> 
			<view class="popupshow">
				<view class="" style="display: flex;width: 100%;height: 100rpx;align-content: center">
					<view class="">叉板</view>
					<view class="formItemBody2"  :style="{color:value16?'#000':'#bbb'}" @click="uInputClick2('SX_CHABAN')">
						{{value16?value16:$t('请选择')}}
					</view>
				</view>
				<u-button type="primary" @click="baoliubaocun">完成</u-button>
			</view>
		</u-popup>
	</view>
</template>

<script>
	import { defineComponent, ref, reactive, onLoad, onShow, onReady } from 'vue'
	import utils from "../../../utils/utils.js"
	export default defineComponent({
		name: 'income',
		setup() {
			// 响应式数据
			const dataobj = ref({})
			const dataobjindex = ref(-1)
			const dataTotality = ref(0)
			const SN = ref('')
			const GMASn = ref('')
			const bcOBJ = ref({})
			const warehouseCode = ref('')
			const modalShow = ref(false)
			const uSelectShow = ref(false)
			const popupshow = ref(false)
			const popupshow2 = ref(false)
			const ISDfengrichan = ref(false)
			const popupshow3 = ref(false)
			const modalContent = ref('')
			const data = ref([])
			const value = ref('')
			const value16 = ref('')
			const totality = ref(100)
			const boxNum = ref(1)
			const PWDboxNum = ref(1)
			const uSelectList = ref([])
			const selectkey = ref('')
			const isSaoMiaoA4 = ref(false)
			const data22 = ref([])
			const chabanlist = ref([])
			const timer = ref(null)
			const SXWLBD = ref('')
			const WLGXBDATA = ref([])

			// 表单数据
			const form = reactive({
				query1: "",
				query2: "",
				query3: "",
				query4: "",
				query5: "",
				query6: "",
				query7: {},
			})

			// 焦点对象
			const FocusObj = reactive({
				Focus1: false,
				Focus2: true,
				Focus3: false,
				Focus4: false,
				Focus5: false,
				Focus6: false,
				Focus7: false,
				Focus11: false,
				Focus12: false,
			})

			// 组件引用
			const uForm = ref(null)
			const uniModel = ref(null)
			const uToast = ref(null)

			// 生命周期钩子
		onLoad(() => {
			// onLoad 逻辑
		})

		onShow(() => {
			warehouseCode.value = JSON.parse(uni.getStorageSync("SelectWhNo" + uni.getStorageSync('login_user_info').username)).warehouseCode
			// loadData2(1)
			if(warehouseCode.value == 'PMC'){
				// isSaoMiaoA4.value = true
				form.query6 = 'DL10'
			}else if(warehouseCode.value == 'PMP'){
				// this.$http.get('/sys/dict/getDictItems/A5JIAOYAN').then(res => {
				// 	if(res.data.success) {
				// 		this.isSaoMiaoA4 = res.data.result[0].value == 1?true:false
				// 	}
				// })
				form.query6 = 'PL10'
			}
			if(uni.getStorageSync("SX_DAYIN_JI")){
				form.query7 = uni.getStorageSync("SX_DAYIN_JI")
			}
		})

		onReady(() => {
			// onReady 逻辑
		})

			// 方法定义
			const loadData2 = (type) => {
				// 实现loadData2方法
			}

			// 其他方法将在这里定义

			return {
				// 响应式数据
				dataobj,
				dataobjindex,
				dataTotality,
				SN,
				GMASn,
				bcOBJ,
				warehouseCode,
				modalShow,
				uSelectShow,
				popupshow,
				popupshow2,
				ISDfengrichan,
				popupshow3,
				modalContent,
				data,
				value,
				value16,
				totality,
				boxNum,
				PWDboxNum,
				uSelectList,
				form,
				FocusObj,
				selectkey,
				isSaoMiaoA4,
				data22,
				chabanlist,
				timer,
				SXWLBD,
				WLGXBDATA,

				// 组件引用
				uForm,
				uniModel,
				uToast,

				// 方法
				loadData2
				// 其他方法...
			}
		}
	})
</script>
			queryInput:utils.simpleDebounce(function (e,i){
				if(!e){
					return 
				}
				if(this.data.length == 0){
					let obj = utils.decode(e)
					if(!obj.query01){
						this.music.error()
						this.$refs.uToast.show({title: this.form["query1"] + "序列号解析失败",type: 'error',})
						this.form["query1"] = ""
						this.resetFocus('Focus1')
						return 
					}
					let data = {
						params:{
							listType:'WLGXB',
							query03:obj.query01,
						}
					}
					this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
						if(res.data.success){
							let arr = []
							let arr3 = []
							res.data.result.records.map(item=>{
								let str = (item.query02 != "" && item.query02 != null?item.query02:"")
								arr3.push(item.query01 + str)
								arr.push({value: item.query01 + str, label: item.query01+ str})
							})
							if(res.data.result.records.length > 1){
								this.uSelectList = arr
								this.WLGXBDATA = arr3
								this.selectkey = 'SXWLBD,' + i
								this.uSelectShow = true
							}else{
								this.ScanConfirm(i)
							}
						}else{
							this.ScanConfirm(i)
						}
					})
				}else{
					this.ScanConfirm(i)
				}
			},100),
			popupshow3Close(e){
				this.value16 = ""
			},
			loadData2(e){
				if(e == 1){
					this.data22 = []
				}
				let data = {
					params:{
						listType:'SXruku',
						query02:this.warehouseCode,
						pageNo: 1,
						pageSize: 1000000
					}
				}
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success){
						this.data22 = [...this.data22,...res.data.result.records]
					}
				})
			},
			// 下拉框选择后赋值
			selectConfirm(e) {
				if(this.selectkey == "SXkunbaobaocai"){
					this.SXkunbaobaocai.map(item=>{
						if(item.query03 ==  e[0].value){
							this.bcOBJ = item
							this.totality = item.query05
							this.boxNum = item.query04	
							this.form.query3 = item.query06
						}
					})
					this.data.map(item=>{
						item.query10 = this.warehouseCode != 'PMP'?this.boxNum:this.PWDboxNum
					})
				}else if(this.selectkey == "SX_KUWEI_SHUXING"){
					this.form.query6 = e[0].value
				}else if(this.selectkey == "SX_DAYIN_JI"){
					uni.setStorageSync('SX_DAYIN_JI', e[0]);
					this.form.query7 = e[0]
				}else if(this.selectkey == 'SX_CHABAN'){
					this.value16 = e[0].value
				}else if(this.selectkey.indexOf('SXWLBD') != -1 ){
					console.log(this.selectkey,'--');
					this.SXWLBD = e[0].value
					let ar = this.selectkey.split(",")
					this.ScanConfirm(ar[1])
				}
				console.log(this.selectkey);
			},
			uInputClick3(){
				if(this.form.query3) return this.$refs.uToast.show({title: '包材已固定，如要修改请退出',type: 'error'})
				if(this.uSelectList.length == 0) return this.$refs.uToast.show({title: '请扫描机种',type: 'error'})
				this.uSelectShow = true
			},
			// 点击包材选择框
			uInputClick(e){
				if(!e){
					if(this.data.length == 0 ) return this.$refs.uToast.show({title: '请扫描序列号',type: 'error',})
				}
				this.selectkey = "SXkunbaobaocai"
				let data = {
					params:{
						listType:'SXkunbaobaocai',
						query02:this.warehouseCode, // 仓库
						query03:e?e:this.data[0].query01,// 物料编码
					}
				}
				return new Promise((resolve, reject) => {
					this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
						if(res.data.success) {
							let arr = []
							res.data.result.records.map(item=>{
								arr.push({value: item.query03, label: item.query06 })
							})
							if(res.data.result.records.length > 1){
								this.uSelectList = arr
								this.SXkunbaobaocai = res.data.result.records
								resolve(1)
							}else{
								if(!this.form.query3){
									this.totality = res.data.result.records[0].query05
									this.boxNum = res.data.result.records[0].query04
									this.form.query3 = res.data.result.records[0].query06
									this.bcOBJ = res.data.result.records[0]
								}
								this.uSelectList = arr
								this.SXkunbaobaocai = res.data.result.records
								resolve(2)
							}
							if(!e){
								this.uSelectShow = true
							}else{
								this.data.map(item=>{
									item.query10 = this.warehouseCode != 'PMP'?this.boxNum:this.PWDboxNum
								})	
								if(this.data.length > 0){
									this.dataCountMethod(1)
								}
							}
						}else{
							this.$refs.uToast.show({title: '查询不到当前物料可用包材',type: 'error',})
							reject(false) 
						}
					})
				})
				
			},
			// 点击库位属性和打印机选择框
			uInputClick2(e){
				this.selectkey = e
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
			// 确认删除序列号
			modalConfirm(){
				this.data.map((item,index)=>{
					if(item.query02 == this.modalID){
						this.data.splice(index,1)
					}
				})
				this.dataCountMethod(1)
			},
			// 完成编辑序列号数量
			itemTextEditSave(){
				let bud = this.warehouseCode != 'PMP'?this.boxNum:this.PWDboxNum
				if(Number(this.dataobj.query10)  > Number(bud)) return this.$refs.uToast.show({title: '数量不可以大于包材装箱数量',type: 'error'}) 
				this.data.slice(this.dataobjindex,1,this.dataobj)
				this.popupshow2 = false
				this.dataobjindex = -1
				this.dataobj = {}
				this.dataCountMethod(1)
			},
			// 点击进行编辑序列号数量
			itemTextEdit(i){
				this.dataobj = this.data[i]
				this.dataobjindex = i
				this.popupshow2 = true
			},
			// 点击删除序列号
			itemTextClose(e){
				this.modalShow = true
				this.modalContent = "确认删除" + e.query02 + "?"
				this.modalID = e.query02
			},
			baoliubaocun(){
				this.postdata()
			},
			// 调用完成收货接口
			postdata(e){
				uni.showLoading({title: '请稍后',mask: true});
				let arr = []
				this.data.map((item,index)=>{
					arr.push(item.query02 + "_-" + item.query01 + "_-" + item.query10 + "_-" + item.query04)
				})
				let str = ""
				if(this.data[0].query11){
					let arr = []
					this.data.map((item,index)=>{
						let itemStr = item.query11.split(',')
						arr.push({query01: item.query11,queyr02:itemStr[6]})
					})
					arr.sort(function(a,b){
					　　return a.queyr02 - b.queyr02
					})
					str = arr[0].query01
				}
				
				let data = {
					listType:"SNSaoMiaoBaoCun",// 操作类型
					query01:"SNSaoMiaoBaoCun", // 操作类型
					query02:this.warehouseCode,// 仓库
					query03:arr.join(","),// SN_-SKU_-数量_-单位_-GM-A板信息
					query04:this.form.query2,// 传票
					query05:this.bcOBJ.query03,// 包材
					query06:this.form.query5,// 重量
					query07:this.form.query6,// 库位属性
					query08:this.form.query7.value,// 打印机IP+ "_-" + item.query11
					query10:str,// GM-A板信息
					query11:this.ismanban,// 是否满板
					query13:this.value16,// 是否使用保留板号
				}
				this.$http.post('/base/lwpdaPapi/postdata',data).then(res1 => {
					uni.showToast({title: res1.data.message ,icon: 'none', duration: 3000})
					if(res1.data.success) {
						this.empty()
						this.loadData2(1)
						this.music.success()
					}else{
						this.music.error()
					}
				})
			},
			getIsBLbanhao(e){
				let data = {
					params:{
						listType:'SXtuihuibaoliubanhao',
						query03:this.data[0].query01,// 物料编码
					}
				}
				this.ismanban = e
				this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
					if(res.data.success) {
						let that = this
						this.$refs.uniModel.open({
							title:'提示',
							content:'当前物料存在保留板号是否选择',
							success(e) {
								if(e.confirm){
									that.popupshow3 = true
									that.chabanlist =  res.data.result.records
								}
							},
							cancel(e){
								that.postdata()
							}
						})
					}else{
						this.postdata()
					}
				})
			},
			// 完成收货
			save(){
				if(!this.form.query2) return this.$refs.uToast.show({title: '请扫描传票号',type: 'error'}) 
				if(!this.bcOBJ.query03) return this.$refs.uToast.show({title: '请选择包材',type: 'error'}) 
				if(this.isSaoMiaoA4){
					if(!this.form.query4) return this.$refs.uToast.show({title: '请输入A5标签',type: 'error'})
					if(this.form.query4 !=  this.A4biaoqian){
						this.resetFocus('Focus4')
						this.form.query4 = ""
						return  this.$refs.uToast.show({title: 'A5标签跟当前物料不符',type: 'error',})
					}
				}
				if(!this.form.query5) return this.$refs.uToast.show({title: '请输入重量',type: 'error'}) 
				let exp = /^[+-]?\d*(\.\d*)?(e[+-]?\d+)?$/;
				if(!exp.test(this.form.query5)){
					 return this.$refs.uToast.show({title: '重量格式有误',type: 'error'}) 
				}
				if(!this.form.query6) return this.$refs.uToast.show({title: '请选择库位属性',type: 'error'}) 
				if(!this.form.query7.value) return this.$refs.uToast.show({title: '请选择打印机',type: 'error'}) 
				
				if(this.dataTotality == this.totality){
					this.getIsBLbanhao("Y")
				}else{
					let that = this
					this.$refs.uniModel.open({
						title:'提示',
						content:'当前未满板，是否保存？',
						success(e) {
							if(e.confirm){
								that.getIsBLbanhao("N")
							}
						}
					})
				}
			},
			// 页面清空
			empty(){
				this.dataobj = {}
				this.dataobjindex = -1
				this.dataTotality = 0
				this.SN = ''
				this.GMASn = ""
				this.modalShow = false
				this.uSelectShow = false
				this.popupshow = false
				this.popupshow2 = false
				this.popupshow3 = false
				this.modalContent = ""
				this.data = []
				this.value16 = ''
				this.value = ''
				this.boxNum = 1
				this.uSelectList = []
				this.form = {
					query1:"",
					query2:"",
					query3:"",
					query4:"",
					query5:"",
					query6:this.form.query6,
					query7:this.form.query7,
				}
				this.FocusObj = {
					Focus1:false,
					Focus2:true,
					Focus3:false,
					Focus4:false,
					Focus5:false,
					Focus6:false,
					Focus7:false,
					Focus11:false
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
			quchong(){
				var arr2 =JSON.parse(JSON.stringify(this.data))
				var temp = [];
				 arr2.forEach(function(a) {
					var check = temp.every(function(b) {
						return a.query02 != b.query02;
					})
					check ? temp.push(a) : ''
				})
				return temp;
			},
			// 扫描序列号，传票，A4标签，重量
			 ScanConfirm(e,y,obj1){
				 console.log(123123123213);
				if(e == 1){
					// 序列号解码
					let obj = utils.decode(this.form["query" + e])
					if(!obj.query01 || !obj.query02){
						this.music.error()
						this.$refs.uToast.show({title: this.form["query1"] + "序列号解析失败",type: 'error',})
						this.form["query1"] = ""
						this.resetFocus('Focus1')
						return 
					}
					if(this.SXWLBD){
						if(this.WLGXBDATA.indexOf(obj.query01) == -1){
							this.music.error()
							this.$refs.uToast.show({title: '扫描机种错误，请扫描关联机种' + this.SXWLBD,type: 'error',})
							this.form["query1"] = ""
							this.resetFocus('Focus1')
							return 
						}
						obj.query01 = this.SXWLBD
					}
					if(this.warehouseCode == 'PMP'){
						this.PWDboxNum = obj.query03
					}
					let data = { 
						params:{
							listType:'SXsaoMiaoSN2',
							query02:obj.query02,// 物料编码
							query03:obj.query01,// 物料编码
						}
					}
					let int = ""
					this.data.map(item=>{
						if(item.query01 == obj.query01 && item.query02 == obj.query02 ){
							int = obj.query01
						}
					})
					// 判断是否重复扫描机种
					if(int){
						this.music.error()
						this.$refs.uToast.show({title: this.form["query1"] + "重复扫描",type: 'error',})
						this.form["query1"] = ""
						this.resetFocus('Focus1')
						return 
					}
					// 判断后续扫描的机种是否跟第一次扫描的一致
					if(this.data.length != 0 && obj.query01 != this.data[0].query01){
						this.music.error()
						this.$refs.uToast.show({title: this.form["query1"] + "物料不一致",type: 'error',})
						this.form["query1"] = ""
						this.resetFocus('Focus1')
						return 
					}
					// 查询物料是否存在
				 	this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
						if(res.data.success) {
							let item = res.data.result.records[0]
							if(item.query05){
								this.A4biaoqian = item.query05// 记录物料A5标签
								this.isSaoMiaoA4 = true
							}
							this.SN = this.form["query1"]
							if(this.data.length == 0){
								this.uInputClick(item.query01).then((evi)=>{
									// 判断是否多个包材，多个包材需要先选择一个再扫描
									if(evi == 1 && !this.form.query3){
										this.music.error()
										this.$refs.uToast.show({title: "请选择包材",type: 'error',})
										this.form["query1"] = ""
										return 
									}
									if(!y && this.warehouseCode == 'PMP' && item.query06 == '出口GM'){
										this.popupshow = true
										this.resetFocus('Focus11')
										return
									}
									
									// if(!y && this.warehouseCode == 'PMP' && item.query06 == '日产'){
									// 	this.ISDfengrichan = true
									// 	this.resetFocus('Focus12')
									// 	return
									// }
									// 判断是否满板
									if(Number(this.dataTotality)  >=  Number(this.totality)){
										this.music.error()
										this.$refs.uToast.show({title: "已扫满",type: 'error',})
										this.form["query1"] = ""
										this.resetFocus('Focus3')
										return 
									}
									this.music.success()
									let query11 = obj1?obj1.query01+','+obj1.query02+','+obj1.query03+','+obj1.query04+','+obj1.query05+','+obj1.query06+','+obj1.query07:''
									this.data.push({ 
										...obj, 
										query03:item.query02, 
										query04:item.query03, 
										query20:this.form["query1"], 
										query10:this.warehouseCode != 'PMP'?this.boxNum:this.PWDboxNum,
										query11})
									this.dataCountMethod()
								}).catch((err)=>{
									this.music.error()
									this.form["query1"] = ""
									this.resetFocus('Focus1')
								})
							}else{
								if(!y && this.warehouseCode == 'PMP' && item.query06 == '出口GM'){
									this.popupshow = true
									this.resetFocus('Focus11')
									return
								}
								// 判断是否满板
								if(Number(this.dataTotality)  >= Number(this.totality)){
									this.music.error()
									this.$refs.uToast.show({title: "已扫满",type: 'error',})
									this.form["query1"] = ""
									this.resetFocus('Focus4')
									return 
								}
								this.music.success()
								this.data.push({
									...obj,
									query03:item.query02,
									query04:item.query03,
									query20:this.form["query1"],
									query10:this.warehouseCode != 'PMP'?this.boxNum:this.PWDboxNum,
									query11:obj1?obj1.query01+','+obj1.query02+','+obj1.query03+','+obj1.query04+','+obj1.query05+','+obj1.query06+','+obj1.query07:'',
								})
								this.dataCountMethod()
							}
						}else{
							this.form["query1"] = ""
							this.music.error()
							this.resetFocus('Focus1')
							uni.showToast({title:"查询不到物料或序列号已操作过，请确认",icon: 'none'})
						}
					})
				}else if(e == 2){
					this.resetFocus('Focus1')
				}else if(e == 4){
					if(this.form.query4 !=  this.A4biaoqian){
						this.$refs.uToast.show({title: 'A5标签跟当前物料不符',type: 'error',})
						this.resetFocus('Focus4')
						this.form.query4 = ""
						return  
					}else{
						this.resetFocus('Focus5')
					}
				}else if(e == 5){
					
				}else if(e == 11){
					let obj = utils.decode(this.SN)
					let obj1 = utils.decodeGm(this.form["query11"])
					let iy = ""
					this.data.map(item=>{
						if(item.query11){
							let arr = item.query11.split(',')
							if(obj1.query05 == arr[4]){
								iy = obj1.query05
							}
						}
					})
					if(iy) {
						this.form["query11"] = ""
						this.music.error()
						this.resetFocus('Focus11')
						this.$refs.uToast.show({title: 'GM-A板重复扫描',type: 'error',})
						return
					} 
					
					let data = {
						params:{
							listType:'KHGLJZGMA',
							query03:obj1.query01,// 客户编码
						}
					}
					this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
						if(res.data.success) {
							if(obj.query01 == res.data.result.records[0].query02){
								let arr = []
								this.data.map(item=>{
									let rq = item.query11.split(",")
									let y = rq[6].substring(0).substring(0,4)
									let m = rq[6].substring(4).substring(0,2)
									let d = rq[6].substring(6).substring(0,2)
									arr.push(y+"-" + m + '-' + d)
								})
								let y1 =obj1.query07.substring(0).substring(0,4)
								let m2 = obj1.query07.substring(4).substring(0,2)
								let d3 = obj1.query07.substring(6).substring(0,2)
								const query07 = y1+"-" + m2 + '-' + d3
								const sortedDates = arr.sort((a, b) => new Date(a) - new Date(b));
								// 获取最小日期
								const minDate = sortedDates[0];
								if(arr.length > 0 ){
									const date1 = minDate;
									const date2 = query07;
									const dateObj1 = new Date(date1);
									const dateObj2 = new Date(date2);
									const timeDiff = Math.abs(dateObj2 - dateObj1);
									const daysDiff = Math.ceil(timeDiff / (1000 * 60 * 60 * 24));
									console.log(query07,minDate,daysDiff,'---------');
									if (daysDiff > 30) {
									  this.form["query11"] = ""
									  this.music.error()
									  this.resetFocus('Focus11')
									  this.$refs.uToast.show({title: 'GM-A板日期大于或小于当前扫描最小日期',type: 'error',})
									  return
									}
								}
								this.ScanConfirm(1,1,obj1)
								this.form["query11"] = ""
								// this.popupshow = false
							}else{
								this.form["query11"] = ""
								this.music.error()
								this.resetFocus('Focus11')
								this.$refs.uToast.show({title: 'GM-A板和机种铭板信息不匹配',type: 'error',})
								return
							}
						}else{
							this.form["query11"] = ""
							this.music.error()
							this.resetFocus('Focus11')
							this.$refs.uToast.show({title: 'GM-A板客户物料主数据查询不到',type: 'error',})
							return
						}
						
					})
					
				}else if(e == 12){
					let obj = utils.decode(this.SN)
					let obj1 = utils.decodeRC(this.form["query12"])
					let data = {
						params:{
							listType:'KHGLJZGM-DFRC',
							query03:obj1.query01,// 客户编码
						}
					}
					this.$http.get('/base/lwpdaGapi/getList',data).then(res => {
						if(res.data.success) {
							if(obj.query01 == res.data.result.records[0].query02){
								this.ScanConfirm(1,1)
								this.form["query12"] = ""
								// this.popupshow = false
							}else{
								this.form["query12"] = ""
								this.music.error()
								this.resetFocus('Focus12')
								this.$refs.uToast.show({title: '客户铭板和机种铭板信息不匹配',type: 'error',})
								return
							}
						}else{
							this.form["query12"] = ""
							this.music.error()
							this.resetFocus('Focus12')
							this.$refs.uToast.show({title: '客户物料主数据查询不到',type: 'error',})
							return
						}
						
					})
				}
			},
			// 计算当前一共扫描了多少马达
			dataCountMethod:utils.simpleDebounce(function (e){
				let arr = this.quchong()
				let index = 0
				arr.map(item=>{
					index = Number(index) + Number(item.query10)
				})
				this.data = arr
				this.dataTotality = index
				if(!e){
					if(Number(this.dataTotality) == Number(this.totality)){
						this.resetFocus('Focus4')
					}else{
						this.resetFocus('Focus1')
					}
					this.form["query1"] = ""
					this.ISDfengrichan = false
				}
			},100),
			// 跳转入库
			titleBarRightClick(e){
				uni.navigateTo({
					url:"/pages/SXMD/income/putIn"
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
		/deep/ .u-form-item{
			padding: 4rpx 0;
		}
		/deep/ .u-form-item--left__content__label{
			font-size: 40rpx;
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
		.popupshow{
			background: #fff;
			padding: 20px;
			border-radius: 20rpx;
			overflow: hidden;
			
			.formItemBody2{
				flex: 1;
				margin-left: 10rpx;
			}
		}
	}
</style>
