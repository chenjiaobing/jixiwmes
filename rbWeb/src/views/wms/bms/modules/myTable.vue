<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="modalWidth"
    :visible="visible"
    :confirmLoading="confirmLoading"
    switchFullscreen
    wrapClassName="j-popup-modal"
    @ok="handleSubmit"
    @cancel="handleCancel"
    :cancelText="$t('关闭')"
  >
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchByquery">
        <a-row :gutter="24" v-if="showSearchFlag">
          <template v-for="(item, index) in queryInfo">
            <template v-if="item.hidden === '1'">
              <a-col :md="8" :sm="24" :key="'query' + index" v-show="toggleSearchStatus">
                <!-- <online-query-form-item
                  :queryParam="queryParam"
                  :item="item"
                  :dictOptions="dictOptions"
                ></online-query-form-item> -->
                <a-form-model-item :label="item.label" >
                  <a-input v-model="queryParam[item.field]" :placeholder="$t('请输入')" ></a-input>
                </a-form-model-item>
              </a-col>
            </template>
            <template v-else>
              <a-col :md="8" :sm="24" :key="'query' + index">
                <!-- <online-query-form-item
                  :queryParam="queryParam"
                  :item="item"
                  :dictOptions="dictOptions"
                ></online-query-form-item> -->
                <a-form-model-item :label="item.label" >
                  <a-input v-model="queryParam[item.field]" :placeholder="$t('请输入')" ></a-input>
                </a-form-model-item>
              </a-col>
            </template>
          </template>

          <a-col :md="8" :sm="8">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchByquery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{
                $t('重置')
              }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px" v-if="queryInfo.length > 2">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>

    <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
      <i class="anticon anticon-info-circle ant-alert-icon"></i>
      {{ $t('已选择') }}&nbsp; <a style="font-weight: 600">{{ table.selectedRowKeys.length }}</a
      >{{ $t('项') }}&nbsp;&nbsp;
      <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>

      <a v-if="!showSearchFlag" style="margin-left: 24px" @click="onlyReload">{{ $t('刷新') }}</a>
    </div>

    <a-table
      ref="table"
      size="middle"
      bordered
      :rowKey="combineRowKey"
      :columns="table.columns"
      :dataSource="table.dataSource"
      :pagination="table.pagination"
      :loading="table.loading"
      :rowSelection="{
        fixed: true,
        selectedRowKeys: table.selectedRowKeys,
        onChange: handleChangeInTableSelect,
        type: multi ? 'checkbox' : 'radio',
      }"
      @change="handleChangeInTable"
      style="min-height: 300px"
      :scroll="tableScroll"
      :customRow="clickThenCheck"
    ></a-table>
    <template slot="footer">
      <a-button @click="selectAllCus">
        {{ $t('选择全部客户') }}
      </a-button>
      <a-button key="back" @click="handleCancel">
        {{ $t('取消') }}
      </a-button>
      <a-button key="submit" type="primary" @click="handleSubmit">
        {{ $t('确定') }}
      </a-button>
    </template>
  </j-modal>
</template>

<script>
import { getAction } from '@/api/manage'
import { filterObj } from '@/utils/util'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import { httpGroupRequest } from '@/api/GroupRequest.js'

const MODAL_WIDTH = 1200
export default {
  name: 'JPopupOnlReport',
  props: ['multi', 'code', 'groupId', 'param', 'showText', 'costObjName'],
  components: {},
  data() {
    return {
      visible: false,
      title: '',
      confirmLoading: false,
      queryInfo: [],
      toggleSearchStatus: false,
      queryParam: {},
      dictOptions: {},
      url: {
        getColumns: '/online/cgreport/api/getRpColumns/',
        getData: '/online/cgreport/api/getData/',
        getQueryInfo: '/online/cgreport/api/getQueryInfo/'
      },
      table: {
        loading: true,
        // 表头
        columns: [],
        // 数据集
        dataSource: [],
        // 选择器
        selectedRowKeys: [],
        selectionRows: [],
        // 分页参数
        pagination: {
          current: 1,
          pageSize: 5,
          pageSizeOptions: ['5', '10', '20', '30'],
          showTotal: (total, range) => {
            return range[0] + '-' + range[1] + this.$t(' 共') + total + this.$t('条')
          },
          showQuickJumper: true,
          showSizeChanger: true,
          total: 0
        }
      },
      cgRpConfigId: '',
      modalWidth: MODAL_WIDTH,
      tableScroll: { x: MODAL_WIDTH - 100 },
      dynamicParam: {}
    }
  },
  mounted() {
    // this.loadColumnsInfo()
  },
  watch: {
    code() {
      this.loadColumnsInfo()
    },
    visible() {
      if (this.showText) {
        const arr = this.showText.split(',')
        this.table.selectedRowKeys = arr
        if (this.costObjName) {
            const arr2 = this.costObjName.split(',')
            const arr3 = []
            arr.map((item, index) => {
                arr3.push({
                    supply_no: item,
                    supply_zh_name: arr2[index]
                })
            })
            this.table.selectionRows = arr3
        }
      } else {
        this.onClearSelected()
      }
        console.log('0-0-0-0-0-0-', this.table.selectionRows)
    },
    param: {
      deep: true,
      handler() {
        this.dynamicParamHandler()
        this.loadData()
      }
    }
  },
  computed: {
    showSearchFlag() {
      return this.queryInfo && this.queryInfo.length > 0
    }
  },
  methods: {
    selectAllCus() {
      getAction('/base/baseSupply/list', { pageSize: 9999 }).then(res => {
        const clientList = res.result.records
        const arr = []
        clientList.map((v) => {
          arr.push({
            id: v.id,
            supply_no: v.supplyNo,
            supply_zh_name: v.supplyZhName
          })
        })
        // console.log(arr,'909090909');
        this.$emit('ok', arr)
        this.visible = false
          // this.modelDefault.supplyName = res.result.records[0].supplyZhName
          // this.edit(this.modelDefault);
      })
    },
    loadColumnsInfo() {
      const url = `${this.url.getColumns}${this.code}`
      // 缓存key
      let groupIdKey
      if (this.groupId) {
        groupIdKey = this.groupId + url
      }
      httpGroupRequest(() => getAction(url), groupIdKey).then((res) => {
        if (res.success) {
          this.initDictOptionData(res.result.dictOptions)
          this.cgRpConfigId = res.result.cgRpConfigId
          this.title = this.$t(res.result.cgRpConfigName) // 弹窗标题翻译
          const currColumns = res.result.columns
          for (let a = 0; a < currColumns.length; a++) {
            console.log(currColumns[a].title)
            currColumns[a].title = this.$t(currColumns[a].title) // 弹窗表格字段翻译
            if (currColumns[a].customRender) {
              const dictCode = currColumns[a].customRender
              currColumns[a].customRender = (text) => {
                return filterMultiDictText(this.dictOptions[dictCode], text + '')
              }
            }
          }
          this.table.columns = [...currColumns]
          this.initQueryInfo()
        }
      })
    },
    initQueryInfo() {
      const url = `${this.url.getQueryInfo}${this.cgRpConfigId}`
      // 缓存key
      let groupIdKey
      if (this.groupId) {
        groupIdKey = this.groupId + url
      }
      httpGroupRequest(() => getAction(url), groupIdKey).then((res) => {
        // console.log("获取查询条件", res);
        if (res.success) {
          this.dynamicParamHandler(res.result)
          res.result.map((item, index) => {
            item.label = this.$t(item.label) // 弹窗查询字段翻译
          })
          this.queryInfo = res.result
          // 查询条件加载后再请求数据
          this.loadData(1)
        } else {
          this.$message.warning(res.message)
        }
      })
    },
    // 处理动态参数
    dynamicParamHandler(arr) {
      if (arr && arr.length > 0) {
        // 第一次加载查询条件前 初始化queryParam为空对象
        const queryTemp = {}
        for (const item of arr) {
          if (item.mode === 'single') {
            queryTemp[item.field] = ''
          }
        }
        this.queryParam = { ...queryTemp }
      }
      const dynamicTemp = {}
      if (this.param) {
        Object.keys(this.param).map((key) => {
          let str = this.param[key]
          if (key in this.queryParam) {
            if (str && str.startsWith("'") && str.endsWith("'")) {
              str = str.substring(1, str.length - 1)
            }
            // 如果查询条件包含参数 设置值
            this.queryParam[key] = str
          }
          dynamicTemp[key] = this.param[key]
        })
      }
      this.dynamicParam = { ...dynamicTemp }
    },
    loadData(arg) {
      if (arg == 1) {
        this.table.pagination.current = 1
      }
      const params = this.getQueryParams() // 查询条件
      this.table.loading = true

      if (!this.cgRpConfigId) {
        console.log('参数为空001')
        return
      }

      const url = `${this.url.getData}${this.cgRpConfigId}`
      // 缓存key
      let groupIdKey
      if (this.groupId) {
        groupIdKey = this.groupId + url + JSON.stringify(params)
      }
      httpGroupRequest(() => getAction(url, params), groupIdKey).then((res) => {
        this.table.loading = false
        // console.log("daa",res)
        const data = res.result
        if (data) {
          this.table.pagination.total = Number(data.total)
          this.table.dataSource = data.records
        } else {
          this.table.pagination.total = 0
          this.table.dataSource = []
        }
      })
    },
    getQueryParams() {
      const paramTarget = {}
      if (this.dynamicParam) {
        // 处理自定义参数
        Object.keys(this.dynamicParam).map((key) => {
          paramTarget['self_' + key] = this.dynamicParam[key]
        })
      }
      const param = Object.assign(paramTarget, this.queryParam, this.sorter)
      param.pageNo = this.table.pagination.current
      param.pageSize = this.table.pagination.pageSize
      return filterObj(param)
    },
    handleChangeInTableSelect(selectedRowKeys, selectionRows) {
      // update-begin-author:taoyan date:2020902 for:【issue】开源online的几个问题 LOWCOD-844
      if (!selectedRowKeys || selectedRowKeys.length == 0) {
        this.table.selectionRows = []
      } else if (selectedRowKeys.length == selectionRows.length) {
        this.table.selectionRows = selectionRows
      } else {
        // 当两者长度不一的时候 需要判断
        const keys = this.table.selectedRowKeys
        const rows = this.table.selectionRows
        // 这个循环 添加新的记录
        for (let i = 0; i < selectionRows.length; i++) {
          const combineKey = this.combineRowKey(selectionRows[i])
          if (keys.indexOf(combineKey) < 0) {
            // 如果 原来的key 不包含当前记录 push
            rows.push(selectionRows[i])
          }
        }
        // 这个循环 移除取消选中的数据
        this.table.selectionRows = rows.filter((item) => {
          const combineKey = this.combineRowKey(item)
          return selectedRowKeys.indexOf(combineKey) >= 0
        })
      }
      // update-end-author:taoyan date:2020902 for:【issue】开源online的几个问题 LOWCOD-844
      this.table.selectedRowKeys = selectedRowKeys
      console.log(this.table.selectedRowKeys, '---------')
    },
    handleChangeInTable(pagination, filters, sorter) {
      // 分页、排序、筛选变化时触发
      if (Object.keys(sorter).length > 0) {
        this.sorter.column = sorter.field
        this.sorter.order = sorter.order == 'ascend' ? 'asc' : 'desc'
      }
      this.table.pagination = pagination
      this.loadData()
    },
    handleCancel() {
      this.close()
    },
    handleSubmit() {
      if (!this.multi) {
        if (this.table.selectionRows && this.table.selectionRows.length > 1) {
          this.$message.warning('请选择一条记录')
          return false
        }
      }
      if (!this.table.selectionRows || this.table.selectionRows.length == 0) {
        this.$message.warning('请选择一条记录')
        return false
      }
      console.log(this.table.selectionRows, '====')
      this.$emit('ok', this.table.selectionRows)
      this.close()
    },
    close() {
      this.$emit('close')
      this.visible = false
      this.onClearSelected()
    },
    show() {
      this.visible = true
      this.loadColumnsInfo()
    },
    handleToggleSearch() {
      this.toggleSearchStatus = !this.toggleSearchStatus
    },
    searchByquery() {
      this.loadData(1)
    },
    onlyReload() {
      this.loadData()
    },
    searchReset() {
      Object.keys(this.queryParam).forEach((key) => {
        this.queryParam[key] = ''
      })
      this.loadData(1)
    },
    onClearSelected() {
      this.table.selectedRowKeys = []
      this.table.selectionRows = []
    },
    combineRowKey(record) {
      // console.log(record,'pp');
      const res = record.supply_no
      //   Object.keys(record).forEach(key => {
      //     res += record[key]
      //   })
      //   if (res.length > 50) {
      //     res = res.substring(0, 50)
      //   }
      return res
    },

    clickThenCheck(record) {
      return {
        on: {
          click: () => {
            // console.log(record, '-----')
            const rowKey = this.combineRowKey(record)
            if (!this.table.selectedRowKeys || this.table.selectedRowKeys.length == 0) {
              const arr1 = []
                const arr2 = []
              arr1.push(record)
              arr2.push(rowKey)
              this.table.selectedRowKeys = arr2
              this.table.selectionRows = arr1
            } else {
              if (this.multi) {
                if (this.table.selectedRowKeys.indexOf(rowKey) < 0) {
                  this.table.selectedRowKeys.push(rowKey)
                  this.table.selectionRows.push(record)
                } else {
                  const rowKey_index = this.table.selectedRowKeys.indexOf(rowKey)
                  this.table.selectedRowKeys.splice(rowKey_index, 1)
                  this.table.selectionRows.splice(rowKey_index, 1)
                }
              } else {
                if (this.table.selectedRowKeys.indexOf(rowKey) < 0) {
                  this.table.selectedRowKeys = [rowKey]
                  this.table.selectionRows = [record]
                } else {
                  const rowKey_index = this.table.selectedRowKeys.indexOf(rowKey)
                  this.table.selectedRowKeys.splice(rowKey_index, 1)
                  this.table.selectionRows.splice(rowKey_index, 1)
                }
              }
            }
          }
        }
      }
    },
    // 防止字典中有垃圾数据
    initDictOptionData(dictOptions) {
      const obj = {}
      Object.keys(dictOptions).map((k) => {
        obj[k] = dictOptions[k].filter((item) => {
          return item != null
        })
      })
      this.dictOptions = obj
    }
  }
}
</script>

<style scoped>
</style>
