<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <!-- 主表单区域 -->
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="8">
            <a-form-model-item label="订单编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsOrderCode">
              <a-input v-model="model.omsOrderCode" placeholder="请输入订单编号"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="电商平台"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsCommercePlatform"
            >
              <a-input v-model="model.omsCommercePlatform" placeholder="请输入电商平台"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="三方订单号"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsThirdpartyorderCode"
            >
              <a-input v-model="model.omsThirdpartyorderCode" placeholder="请输入三方订单号"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="订单类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsOrderType">
              <a-input v-model="model.omsOrderType" placeholder="请输入订单类型"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="供应商名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsCustomerName">
              <a-input v-model="model.omsCustomerName" placeholder="请输入供应商名称"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="单据备注" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsOrderRemark">
              <a-input v-model="model.omsOrderRemark" placeholder="请输入单据备注"></a-input>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
    <!-- 子表单区域 -->
    <a-row>
      <a-col :span="11">
        <a-table
          :columns="omsOrderSeperTable.columns"
          :dataSource="omsOrderSeperTable.dataSource"
          class="table1"
          ref="table1"
          size="middle"
          :scroll="{ x: true }"
          bordered
          rowKey="id"
          :loading="omsOrderSeperTable.loading"
          :pagination="false"
        />
      </a-col>
      <a-col :span="12" style="margin-left: 10px">
        <div class="btn">
          <a-button @click="DelSonTable" style="margin-right: 10px" v-show="checkedList.length != 0">{{ $t('删除') }}</a-button>
          <a-button
            @click="NumberSingle"
            style="margin-right: 10px"
            v-show="checkedList.length != 0"
          >根据数量拆分</a-button
          >
          <a-button type="primary" @click="addSonTable">添加模块</a-button>
        </div>
        <div class="tableBox" v-for="(item, index) in sonTableNum" :key="index">
          <span>
            <a-checkbox @change="(e) => onChange(e, item)"></a-checkbox>
          </span>
          <div>
            <a-table
              :columns="omsOrderSeperTable.columns"
              :class="['table2', 'table2' + `${item}`]"
              :dataSource="omsOrderSeperTable['dataSource' + item]"
              ref="table2"
              size="middle"
              :scroll="{ x: true }"
              bordered
              rowKey="id"
              :loading="omsOrderSeperTable.loading"
              :pagination="false"
            />
          </div>
        </div>
      </a-col>
    </a-row>
    <a-modal
      title="数量拆分"
      :width="600"
      :visible="visible2"
      :maskClosable="false"
      @ok="handleOk2"
      @cancel="handleCancel2"
    >
      <div class="NumberSingle" v-for="(item, index) in numList" :key="index">
        <p>{{ item.omsGoodsName }}拆分数量:</p>
        <a-input v-model="numObj[item.omsGoodsCode]"></a-input>
      </div>
    </a-modal>
  </a-spin>
</template>

<script>
import { postAction } from '@/api/manage'
import { FormTypes, getRefPromise, VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
import { validateDuplicateValue } from '@/utils/util'
import sortable from 'sortablejs'

export default {
  name: 'OmsSaleOrdersForm',
  mixins: [JEditableTableModelMixin],
  components: {},
  data() {
    return {
      numObj: {},
      numList: [],
      visible2: false,
      sonTableNum: [],
      labelCol: {
        xs: { span: 24 },
        sm: { span: 6 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      labelCol2: {
        xs: { span: 24 },
        sm: { span: 3 }
      },
      wrapperCol2: {
        xs: { span: 24 },
        sm: { span: 20 }
      },
      model: {},
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      validatorRules: {},
      refKeys: ['omsSaleOrdersDetail'],
      tableKeys: ['omsSaleOrdersDetail'],
      activeKey: 'omsSaleOrdersDetail',
      // oms_sale_orders_detail
      omsOrderSeperTable: {
        loading: false,
        dataSource: [],
        data: [],
        columns: [
          {
            title: '#',
            dataIndex: '',
            key: 'rowIndex',
            width: '60px',
            align: 'center',
            customRender: function (t, r, index) {
              return parseInt(index)
            }
          },
          {
            title: '物料编码',
            dataIndex: 'omsGoodsCode',
            align: 'center',
            width: 150
          },
          {
            title: '物料名称',
            dataIndex: 'omsGoodsName',
            align: 'center',
            width: 150
          },
          // {
          //   title: '物料分类',
          //   dataIndex: 'omsGoodsType',
          //   align: 'center',
          //   width: 150
          // },
          {
            title: '下单数量',
            dataIndex: 'omsBuyorderNumber',
            align: 'center',
            width: 150
          }
          // {
          //   title: '计划需求数量',
          //   dataIndex: 'omsShipmentsNumber',
          //   align: 'center',
          //   width: 150
          // },
          // {
          //   title: '退货数量',
          //   dataIndex: 'omsSalesreturnNumber',
          //   align: 'center',
          //   width: 150
          // },
          // {
          //   title: '物料规格',
          //   dataIndex: 'omsGoodsSpecification',
          //   align: 'center',
          //   width: 150
          // },
          // {
          //   title: '是否赠品',
          //   dataIndex: 'omsWhetherGift',
          //   align: 'center',
          //   width: 150
          // },
          // {
          //   title: '物料包装',
          //   dataIndex: 'omsGoodsPackage',
          //   align: 'center',
          //   width: 150
          // },
          // {
          //   title: '包装体积',
          //   dataIndex: 'omsPackageVolume',
          //   align: 'center',
          //   width: 150
          // },
          // {
          //   title: '物料重量',
          //   dataIndex: 'omsGoodsWeight',
          //   align: 'center',
          //   width: 150
          // }
        ]
      },
      url: {
        add: '/jeeoms/omsSaleOrders/add',
        edit: '/jeeoms/omsSaleOrders/edit',
        queryById: '/jeeoms/omsSaleOrders/queryById',
        omsSaleOrdersDetail: {
          list: '/jeeoms/omsSaleOrders/queryOmsSaleOrdersDetailByMainId'
        }
      },
      pullindex: '', // 原数组拖拽元素的下标
      checkedList: []
    }
  },
  props: {
    // 表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    }
  },
  created() {},
  mounted() {
    this.initsortable()
  },
  methods: {
    handleCancel2() {
      this.visible2 = false
      this.numList = []
      this.numObj = {}
    },
    handleOk2() {
      const data = JSON.parse(JSON.stringify(this.omsOrderSeperTable['dataSource' + this.checkedList[0]]))
      const arr = []
      const obj = {}
      this.omsOrderSeperTable['dataSource' + this.checkedList[0]].map((item, index) => {
        const num = Number(item.omsBuyorderNumber) % Number(this.numObj[item.omsGoodsCode])
        obj[item.omsGoodsCode] = num
        const num2 = (Number(item.omsBuyorderNumber) - num) / Number(this.numObj[item.omsGoodsCode])
        arr.push(num2)
        item.omsBuyorderNumber = this.numObj[item.omsGoodsCode]
      })

      this.checkedList.map((item, index) => {
        this.sonTableNum.map((v, i) => {
          if (v == item) {
            this.sonTableNum.splice(i, 1)
            this.checkedList = []
          }
        })
      })

      const min = Math.min.apply(null, arr)
      for (let i = 0; i < min; i++) {
        const data2 = []
        data.map((item, index) => {
          data2.push({ ...item, omsBuyorderNumber: this.numObj[item.omsGoodsCode] })
        })
        let timestamp = new Date().getTime()
        timestamp += i
        this.omsOrderSeperTable['dataSource' + timestamp] = data2
        this.sonTableNum.push(timestamp)
      }

      const data3 = []
      data.map((item, index) => {
        const n = Number(item.omsBuyorderNumber) - Number(this.numObj[item.omsGoodsCode]) * min
        console.log(item.omsGoodsName, n)
        if (n > 0) {
          data3.push({ ...item, omsBuyorderNumber: n })
        }
      })
      if (data3.length > 0) {
        let timestamp2 = new Date().getTime()
        timestamp2 = timestamp2 * 2
        this.omsOrderSeperTable['dataSource' + timestamp2] = data3
        this.sonTableNum.push(timestamp2)
      }

      this.handleCancel2()
    },
    NumberSingle() {
      if (this.checkedList.length != 1) {
        return this.$message.warning('请选择一条')
      }
      if (!this.omsOrderSeperTable['dataSource' + this.checkedList[0]][0]) {
        return this.$message.warning('当前表格为空')
      }
      this.numList = this.omsOrderSeperTable['dataSource' + this.checkedList[0]]
      this.visible2 = true
    },
    DelSonTable() {
      let i3 = -1
      this.checkedList.map((item, index) => {
        this.sonTableNum.map((v, i) => {
          if (v == item) {
            if (this.omsOrderSeperTable['dataSource' + item].length == 0) {
              this.sonTableNum.splice(i, 1)
              this.checkedList = []
            } else {
              i3 = v
            }
          }
        })
      })
      if (i3 != -1) {
        this.$message.error('请清空表格后再删除')
      }
    },
    close() {
      this.omsOrderSeperTable.loading = false
      this.omsOrderSeperTable.dataSource = []
      this.omsOrderSeperTable.data = []
      this.unmatchedlist = []
      this.datalist = []
      this.pullindex = ''
      this.checkedList = []
      this.sonTableNum = []
    },
    onChange(e, index) {
      if (e.target.checked) {
        this.checkedList.push(index)
      } else {
        const i = this.checkedList.indexOf(index)
        if (i > -1) {
          this.checkedList.splice(i, 1)
        }
      }
      console.log(this.checkedList, e.target.checked)
    },
    // 初始化 sortable 实现拖动
    initsortable() {
      const that = this
      const el = document.querySelector('.table1 .ant-table-tbody')
      el.classList.add('tbody_Z')
      const dataList = []
      sortable.create(el, {
        handle: '.table1 .ant-table-row',
        animation: 150,
        group: { name: 'name', pull: true, put: true },
        onUpdate: function (evt) {},
        onStart: function (evt) {
          that.pullindex = evt.oldIndex
        },
        onAdd: function (evt) {
          const from = evt.from.className.split('_')[1]
          that.data.push(that.omsOrderSeperTable['dataSource' + from][evt.oldIndex])
          that.omsOrderSeperTable.dataSource.push(that.omsOrderSeperTable['dataSource' + from][evt.oldIndex])
          that.omsOrderSeperTable['dataSource' + from].splice(evt.oldIndex, 1)
          that.checkedList = [0]
          that.$nextTick(() => {
            that.checkedList = []
          })
        },
        onEnd: function (evt) {
          const to = evt.to.className.split('_')[1]
          const from = evt.from.className.split('_')[1]
          if (from != to) {
            evt.item.remove()
          }
        },
        onRemove: function (evt) {
          that.omsOrderSeperTable.dataSource.splice(evt.oldIndex, 1)
        }
      })
    },

    /** 确定按钮点击事件 */
    handleOk() {
      const obj = {}
      if (this.data.length != 0) {
        obj['query' + this.sonTableNum.length] = { ...this.model, omsOrderDealDetailList: this.data }
      }
      this.sonTableNum.map((item, index) => {
        const len = this.omsOrderSeperTable['dataSource' + item].length
        if (len != 0) {
          obj['query' + index] = {
            ...this.model,
            omsOrderDealDetailList: this.omsOrderSeperTable['dataSource' + item]
          }
        }
      })
      console.log(obj)
      postAction('/jeeoms/omsSaleOrders/splitOrder', obj).then((res) => {
        if (res.code == 200) {
          this.$message.success(res.message)
          this.$emit('ok')
          this.close()
        } else {
          this.$message.error(res.message)
        }
        console.log(res)
      })
    },
    addSonTable() {
      const that = this
      const timestamp = new Date().getTime()
      that.omsOrderSeperTable['dataSource' + timestamp] = []
      that.sonTableNum.push(timestamp)
      for (let i = 0; i < this.sonTableNum.length; i++) {
        setTimeout(function () {
          const el2 = document.querySelector(`.table2${that.sonTableNum[i]} .ant-table-tbody`)
          el2.classList.add(`tbody_${that.sonTableNum[i]}`)
          sortable.create(el2, {
            handle: `.table2${that.sonTableNum[i]} .ant-table-row`,
            animation: 150,
            group: { name: 'name', pull: true, put: true },
            onUpdate: function (evt) {},
            // 开始拖拽的时候
            onStart: function (evt) {},
            onEnd: function (evt) {
              const to = evt.to.className.split('_')[1]
              const from = evt.from.className.split('_')[1]
              if (from != to) {
                if (from != 'Z' && to != 'Z') {
                  evt.item.remove()
                }
              }
            },
            onAdd: function (evt) {
              const to = evt.to.className.split('_')[1]
              const from = evt.from.className.split('_')[1]
              if (from == 'Z') {
                that.omsOrderSeperTable['dataSource' + to].push(that.data[evt.oldIndex])
                that.data.splice(evt.oldIndex, 1)
              } else {
                that.omsOrderSeperTable['dataSource' + to].push(
                  that.omsOrderSeperTable['dataSource' + from][evt.oldIndex]
                )
                that.omsOrderSeperTable['dataSource' + from].splice(evt.oldIndex, 1)
              }
              that.checkedList = [0]
              that.$nextTick(() => {
                that.checkedList = []
              })
            },
            onRemove: function (evt) {}
          })
        }, 0)
      }
    },

    // 添加
    addTable() {
      this.omsOrderSeperTable.dataSource.push({ dictOptions: [{ text: '' }] })
      this.getTableNum()
    },
    addTable2() {
      this.omsOrderSeperTable.dataSource2.push({ dictOptions: [{ text: '' }] })
      this.getTableNum()
    },
    getTableNum() {
      this.omsOrderSeperTable.dataSource.map((item, index) => {
        item.num = index
      })
    },
    // 删除
    handDelete(num) {
      this.omsOrderSeperTable.dataSource.map((item, index) => {
        if (item.num == num) {
          this.omsOrderSeperTable.dataSource.splice(index, 1)
        }
      })
      this.getTableNum()
    },

    addBefore() {
      this.omsOrderSeperTable.dataSource = []
    },
    getAllTable() {
      const values = this.tableKeys.map((key) => getRefPromise(this, key))
      return Promise.all(values)
    },

    /** 调用完edit()方法之后会自动调用此方法 */
    editAfter() {
      this.$nextTick(() => {})
      // 加载子表数据
      if (this.model.id) {
        const params = { id: this.model.id }
        this.requestSubTableData(this.url.omsSaleOrdersDetail.list, params, this.omsOrderSeperTable, this.successOk)
      }
    },
    successOk(res) {
      this.data = JSON.parse(JSON.stringify(this.omsOrderSeperTable.dataSource))
    },
    // 校验所有一对一子表表单
    validateSubForm(allValues) {
      return new Promise((resolve, reject) => {
        Promise.all([])
          .then(() => {
            resolve(allValues)
          })
          .catch((e) => {
            if (e.error === VALIDATE_NO_PASSED) {
              // 如果有未通过表单验证的子表，就自动跳转到它所在的tab
              this.activeKey = e.index == null ? this.activeKey : this.refKeys[e.index]
            } else {
            }
          })
      })
    },
    /** 整理成formData */
    classifyIntoFormData(allValues) {
      const main = Object.assign(this.model, allValues.formValue)
      return {
        ...main, // 展开
        omsSaleOrdersDetailList: allValues.tablesValue[0].values
      }
    },
    validateError(msg) {
      this.$message.error(msg)
    }
  }
}
</script>

<style scoped lang="less">
.table1 {
  border-right: 1px solid #e3e3e3;
  margin-top: 42px;
}
.btn {
  display: flex;
  align-items: center;
  justify-content: flex-end;
}
.tableBox {
  margin-top: 10px;
  margin-left: 40px;
  position: relative;
  span {
    position: absolute;
    left: -25px;
    top: 10px;
  }
  ::v-deep.table2 {
    border-right: 1px solid #e3e3e3;
    .ant-table-placeholder {
      display: none;
    }
  }
}
.NumberSingle {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 10px;
  p {
    margin: 0;
    color: rgba(0, 0, 0, 0.85);
    margin-right: 10px;
  }
  input {
    flex: 1;
  }
}
</style>
