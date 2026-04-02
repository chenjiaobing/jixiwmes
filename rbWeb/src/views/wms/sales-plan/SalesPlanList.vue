<template>
  <a-card :bordered="false">
    <!-- 搜索栏 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" v-if="showSearch">
        <a-row :gutter="48">
          <a-col :md="8" :sm="24">
            <a-form-item label="产品编码">
              <a-input v-model="queryParam.partCode" placeholder="请输入产品编码"/>
            </a-form-item>
          </a-col>
          <a-col :md="8" :sm="24">
            <a-form-item label="产品名称">
              <a-input v-model="queryParam.partName" placeholder="请输入产品名称"/>
            </a-form-item>
          </a-col>
          <a-col :md="8" :sm="24">
            <a-form-item label="状态">
              <a-select v-model="queryParam.status" placeholder="请选择状态" allowClear>
                <a-select-option value="0">未排程</a-select-option>
                <a-select-option value="1">已排程</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :md="8" :sm="24">
            <span class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button style="margin-left: 8px" @click="resetQuery" icon="reload">重置</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>

    <!-- 操作按钮栏 -->
    <div class="table-operator">
      <a-button type="primary" icon="plus" @click="add">新增销售计划</a-button>
      <a-button type="dashed" @click="toggleSearch">{{ showSearch ? '隐藏' : '显示' }}搜索</a-button>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDelete">
            <a-icon type="delete"/>
            删除选中
          </a-menu-item>
        </a-menu>
      </a-dropdown>
    </div>

    <!-- 表格 -->
    <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;" v-if="selectedRowKeys.length > 0">
      <i class="anticon anticon-info-circle ant-alert-icon"></i>
      已选择 <a>{{ selectedRowKeys.length }}</a> 项
      <a style="margin-left: 16px" @click="onClearSelected">清空</a>
    </div>

    <a-table
      ref="table"
      size="middle"
      :scroll="{x:true}"
      :columns="columns"
      :dataSource="dataSource"
      :pagination="ipagination"
      :loading="loading"
      :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
      @change="handleTableChange"
    >
      <!-- 状态列 -->
      <span slot="statusSlotKey" slot-scope="text">
        <a-badge :status="text === '0' ? 'processing' : 'success'" :text="text === '0' ? '未排程' : '已排程'"/>
      </span>

      <!-- 操作列 -->
      <span slot="action" slot-scope="text, record">
        <a @click="handleEdit(record)">编辑</a>
        <a-divider type="vertical"/>
        <a @click="handleGenerateSchedule(record)">生成排程</a>
        <a-divider type="vertical"/>
        <a @click="handleViewProgress(record)">查看进度</a>
        <a-divider type="vertical"/>
        <a-popconfirm title="确定删除吗？" @confirm="handleDelete(record.id)">
          <a>删除</a>
        </a-popconfirm>
      </span>
    </a-table>
  </a-card>
</template>

<script>
  import { JeecgListMixin } from '@/mixins/mixinJeecgList'
  import { getAction } from '@/api/manage'

  export default {
    name: 'SalesPlanList',
    mixins:[JeecgListMixin],
    data () {
      return {
        description: '销售计划管理页面',
        // 表头
        columns: [
          {
            title: '#',
            dataIndex: '',
            key:'rowIndex',
            width:60,
            align:"center",
            customRender:function (t,r,index) {
              return parseInt(index)+1
            }
          },
          {
            title:'产品编码',
            align:"center",
            dataIndex: 'partCode'
          },
          {
            title:'产品名称',
            align:"center",
            dataIndex: 'partName'
          },
          {
            title:'计划数量',
            align:"center",
            dataIndex: 'num'
          },
          {
            title:'交付日期',
            align:"center",
            dataIndex: 'needTime'
          },
          {
            title:'客户代码',
            align:"center",
            dataIndex: 'whCusCode'
          },
          {
            title:'状态',
            align:"center",
            dataIndex: 'status',
            scopedSlots: { customRender: 'statusSlotKey' }
          },
          {
            title:'操作',
            dataIndex:'action',
            align:"center",
            fixed:"right",
            width:300,
            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: "/busi/busiDayPlan/list",
          add: "/busi/busiDayPlan/add",
          edit: "/busi/busiDayPlan/edit",
          delete: "/busi/busiDayPlan/delete",
          deleteBatch: "/busi/busiDayPlan/deleteBatch"
        },
        isSwitch:false
      }
    },
    methods: {
      // 生成排程
      handleGenerateSchedule(record) {
        const salesPlanNo = record.id
        this.$confirm({
          title: '确认操作',
          content: '确定要根据此销售计划生成生产排程吗？',
          onOk: () => {
            this.loading = true
            // 调用后端 API
            getAction('/busi/busiDayPlan/generateSchedule', {
              salesPlanNo: salesPlanNo,
              scheduleType: 'DAILY'
            }).then((res)=>{
              if(res.success){
                this.$message.success('排程生成成功！')
                this.load()
              }else{
                this.$message.error(res.message || '排程生成失败')
              }
            }).catch((e)=>{
              this.$message.error('排程生成失败：' + e.message)
            }).finally(()=>{
              this.loading = false
            })
          }
        })
      },

      // 查看执行进度
      handleViewProgress(record) {
        this.$router.push({
          path: '/wms/schedule/ScheduleList',
          query: { salesPlanNo: record.id }
        })
      },

      // 重写添加方法，设置默认值
      add () {
        this.$refs.modal.add()
        // 设置默认状态为未排程
        setTimeout(() => {
          if(this.$refs.modal.form){
            this.$refs.modal.form.status = '0'
          }
        }, 100)
      }
    },
    computed: {
      importData(){
        return {}
      }
    },
    created() {
      // 初始化查询条件
      this.queryParam.status = '0' // 默认查询未排程的计划
    }
  }
</script>

<style scoped>
  .ant-avatar-lg {
    width: 48px;
    height: 48px;
    line-height: 48px;
  }

  .table-page-search-wrapper .ant-form-inline {
    display: flex;
    flex-wrap: wrap;
  }

  .table-page-search-wrapper .ant-form-item {
    display: flex;
    margin-right: 0;
    margin-bottom: 24px;
  }

  .table-page-search-wrapper .ant-form-item-control-wrapper {
    flex: 1;
    display: inline-block;
    vertical-align: middle;
  }

  .table-page-search-wrapper .ant-form-item-label {
    line-height: 32px;
    padding-right: 8px;
    width: auto;
  }

  .table-operator {
    margin-bottom: 18px;
  }

  .ant-table-tbody .ant-table-row td {
    padding-top: 15px;
    padding-bottom: 15px;
  }
</style>
