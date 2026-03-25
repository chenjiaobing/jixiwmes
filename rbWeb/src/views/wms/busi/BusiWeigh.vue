<template>
  <a-row :gutter="24">
    <a-spin :spinning="loading">
      <a-col :xl="12" :lg="7" :md="8" :sm="24">
        <a-card :bordered="false" >
          <a-form :label-col="{ span: 7 }" :wrapper-col="{ span: 14 }">
            <a-form-item :label="$t('快递单号/载具码/仓储单号')">
              <a-input :placeholder="$t('请输扫描单号/载具码/仓储单号')" ref="aInput1" v-model="value1" @keyup.enter.native="searchQuery"></a-input>
            </a-form-item>
            <!-- <a-form-item :label="$t('仓储单号')">
            <a-input :placeholder="$t('请输扫仓储单号')" ref="aInput3" v-model="warehouseCode"  @keyup.enter.native="searchQuery1"></a-input>
          </a-form-item> -->
            <a-form-item :label="$t('重量')" v-if="this.dictItem.text == '是'">
              <a-input :placeholder="$t('重量')" ref="aInput2" v-model="value2" @keyup.enter.native="save"></a-input>
            </a-form-item>
            <a-form-item :label="$t('重量')" v-else>
              <a-input :placeholder="$t('重量')" ref="aInput2" v-model="value2" @change="save" @keyup.enter.native="save"></a-input>
            </a-form-item>
            <a-form-item label="">
              <a-radio-group v-model="radioValue" name="radioGroup">
                <a-radio value="1">{{ $t('出库') }}</a-radio>
                <a-radio value="2">{{ $t('秒杀') }}</a-radio>
              </a-radio-group>
            </a-form-item>
          </a-form>
        </a-card>
      </a-col>
      <a-col :xl="12" :lg="7" :md="8" :sm="24">
        <a-card :bordered="false">
          <a-table
            headingCode=""
            ref="table"
            size="middle"
            :scroll="{ x: true }"
            bordered
            rowKey="id"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :loading="loading"
            class="j-table-force-nowrap"
            @change="handleTableChange"
          />
        </a-card>
      </a-col>
    </a-spin>
  </a-row>
</template>
<script>
import { ajaxGetDictItems } from '@/api/api'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { getAction, postAction } from '@/api/manage'
import { simpleDebounce, changeUnit } from '@/utils/util'
export default {
  name: 'BusiWeigh',
  components: {},
  mixins: [JeecgListMixin, mixinDevice],
  data() {
    return {
      radioValue: '1',
      dictItem: {},
      unitItem: [],
      loading: false,
      value1: '',
      value2: '',
      warehouseCode: '',
      scanArr: [],
      dataSource: [],
      requestList: [],
      columns: [
        {
          title: this.$t('快递单号'),
          align: 'center',
          dataIndex: 'expressNo'
        },
        {
          title: this.$t('仓储单号'),
          align: 'center',
          dataIndex: 'warehouseCode'
        },
        {
          title: this.$t('包材编码/载具码'),
          align: 'center',
          dataIndex: 'stackNo'
        },
        {
          title: this.$t('物料数量'),
          align: 'center',
          dataIndex: 'taskNum'
        },
        {
          title: this.$t('预估重量'),
          align: 'center',
          dataIndex: 'sumztnw',
          customRender: (t, r, index) => {
            return changeUnit(t, 'KG', this.$store.state.app.weightUnit)
          }
        }
      ],
      disableMixinCreated: true,
      url: {
        orderList: '/busi/busiOm/getTaskImexpressno'
      }
    }
  },
  mounted() {
    this.loadData()
    this.GetDictItem('is_def_weight')
    this.focus(1)
  },
  methods: {
    GetDictItem(dictCode) {
      ajaxGetDictItems(dictCode, null).then((res) => {
        if (res.success && res.result) {
          this.dictItem = res.result[0] || {}
        }
      })
    },
    Reset() {
      this.value1 = ''
      this.value2 = ''
      this.focus(1)
    },
    save: simpleDebounce(function () {
      if (!this.value1) return this.$message.error('请扫描面单单号')
      if (!this.value2) return this.$message.error('重量为空')
      const a = /^[1-9]\d*\.?\d*|0\.\d*[1-9]\d*$/
      if (!a.test(this.value2)) {
        return this.$message.error('重量有误,请确认')
      }
      const data = {
        listType: 'chengzhong',
        query18: this.value1,
        query19: this.value1,
        query20: this.value2
      }
      if (this.radioValue == '2') {
        data.query27 = '秒杀'
      } else {
        if (this.dataSource[0].expressNo) {
          data.query19 = this.dataSource[0].expressNo
          data.query21 = this.dataSource[0].stackNo
        } else {
          return this.$message.error('面单号为空，不能称重')
        }
      }
      this.loading = true
      postAction('/base/pdaPapi/postdata2', data).then(res => {
        this.loading = false
        if (res.success) {
          this.Reset()
          this.loadData()
          this.$message.success(res.message)
        } else {
          this.$message.error(res.message)
        }
      })
    }, 300),
    searchQuery() {
      if (this.value1) {
        this.focus(2)
        // if(this.dictItem.text == '是'){
          this.queryParam.expressNo = this.value1
          this.loadData()
        // }
      } else {
        this.$message.error('请扫描面单单号')
      }
    },
    // searchQuery1() {
    //   if(this.warehouseCode){
    //     this.focus(3)
    //     // if(this.dictItem.text == '是'){
    //       this.queryParam.warehouseCode = this.warehouseCode
    //       this.loadData()
    //     // }
    //   }else{
    //     this.$message.error('请扫描仓储单号')
    //   }
    // },
    loadData() {
      if (this.value) {
        this.ipagination.current = 1
      }
      this.queryParam = {
        pageNo: this.ipagination.current,
        pageSize: this.ipagination.pageSize,
        expressNo: this.value1,
        // warehouseCode:this.warehouseCode,
        taskType: 'jipei'
      }
      this.loading = true
       getAction(this.url.orderList, this.queryParam).then((res) => {
        this.loading = false
        this.dataSource = res.result.records || res.result
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
        if (this.dictItem.text == '是' && this.value1 && res.result[0]) {
          const SWeight = Number(res.result[0].sumztnw) || 0
          const weightUnit = this.$store.state.app.weightUnit
          this.value2 = changeUnit(SWeight, 'KG', weightUnit)
          // changeUnit(SWeight,this.unitItem).then((res) => {
          //   this.value2 = res
          // })
          // this.value2 = res.result[0].sumztnw || ''
        }
      })
    },
    focus(flag) {
      this.$nextTick(() => {
        this.$refs[`aInput${flag}`].focus()
      })
    }

  }
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';
.colbott {
  margin-top: 10px;
}
.SortOutSpan {
  float: right;
  color: #f00;
}
::v-deep.changeBg {
  color: #fff;
  background-color: #3da8ff !important;
}
</style>
