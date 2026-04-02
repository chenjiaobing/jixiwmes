<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    :disabled="true"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel"
    :cancelText="$t('关闭')"
  >
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('员工编号')">
              <a-input :placeholder="$t('请输入员工编号')" v-model="queryParam.userNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('操作人')">
              <a-input :placeholder="$t('请输入操作人')" v-model="queryParam.userName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" icon="search" @click="searchQuery">{{$t('查询')}}</a-button>
              <a-button
                type="primary"
                icon="reload"
                @click="searchReset"
                style="margin-left: 8px"
              >{{$t('重置')}}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- <print-multi-modal ref="printForm" @ok="modalFormOk" /> -->

    <a-table
      ref="table"
      size="middle"
      :scroll="{x:true}"
      bordered
      rowKey="id"
      :columns="columns"
      :dataSource="dataSource"
      :pagination="ipagination"
      :expandedRowKeys="expandedRowKeys"
      @expand="handleExpand"
      :loading="loading"
      :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type:'radio'}"
      class="j-table-force-nowrap"
      :customRow="clickThenSelect"
      @change="handleTableChange"
    >
      <template slot="editSlot" slot-scope="text, record">
        <div style="font-size: 12px;font-style: italic;">
          <input v-model="record.cwqplanNum" alt style="max-width:80px;height:25px;" />
        </div>
      </template>
    </a-table>
  </j-modal>
</template>

<script>
import pick from 'lodash.pick'
import { validateDuplicateValue } from '@/utils/util'
import JDate from '@/components/jeecg/JDate'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction, postAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'ReconciledRecordModal',
  components: {
    JDate
  },
  mixins: [JeecgListMixin],
  props: {
    taskIds: {
      required: false,
      default: ''
    },
    pickTaskUrl: {
      required: false,
      default: ''
    }
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      form: this.$form.createForm(this),
      title: this.$t('库存表'),
      width: 1080,
      visible: false,
      model: {},
      isAddPoint: false,
      pdTypee: '',
      disableSubmit: false,
      // ipagination:{
      //   current: 1,
      //   pageSize: 10,
      //   pageSizeOptions: ['10', '30', '50', '100'],
      //   showTotal: (total, range) => {
      //     return range[0] + "-" + range[1] + " 共" + total + "条"
      //   },
      //   showQuickJumper: true,
      //   showSizeChanger: true,
      //   total: 0
      // },
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      confirmLoading: false,
      columns: [
        {
          title: this.$t('操作人'),
          align: 'center',
          dataIndex: 'userName'
        },
        {
          title: this.$t('员工编号'),
          align: 'center',
          dataIndex: 'userNo'
        },
        {
          title: this.$t('人员技能'),
          align: 'center',
          dataIndex: 'skill'
        }
      ],
      expandedRowKeys: [],
      dictOptions: {},
      // listData: [
      //   {
      //     goodsNo:'',
      //     goodsName:'',
      //     suplyCode: '',
      //     suplyName: '',
      //     createBy:'',
      //     createTime:'',
      //     imNo:'',
      //     imBatchNo:'',
      //     produceBatchNo: '',
      //     storageCode: '',
      //     storageType:'',
      //     stackNo: '',
      //     storTypeName: '',
      //     storTypeNo:'',
      //     stockNum:'',
      //     useType:'',
      //     useableNum:'',
      //     unit:'',
      //     isXuni:'',
      //     freezeStatus:'',
      //   }
      // ],
      url: {
        list: '/base/baseUser/list'
      },
      /* 排序参数 */
      isorter: {
        column: 'createTime,id',
        order: 'desc,desc'
      }
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_TASK_MODULES_BUSIPICKUSERMODAL')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\task\modules\BusiPickUserModal.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {},

  methods: {
    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    list(a) {
      this.queryParam.sysOrgCode = this.$store.getters.userInfo.orgCode + '*'

      this.loadData()
      this.visible = true
      // console.log(a,'我接收到参数了')
      // this.pdTypee = a
      // console.log(a,'赋值了')
      // getAction(`/base/webGapi/listkc`).then(res =>{
      //   if(res.success){
      //     this.dataSource = res.result.records
      //     console.log(this.dataSource,'8888888')
      //   }
      // })
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.selectedRowKeys = selectedRowKeys
      this.selectionRows = selectionRows
      console.log(this.selectedRowKeys, this.selectionRows, '我是数据')
    },
    pickTask() {
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn(this.$t('请选择用户'))
        return
      }
      let userId = this.selectedRowKeys[0]
      var that = this
      getAction(this.pickTaskUrl, {
        taskIds: that.taskIds,
        userId: userId
      }).then(res => {
        if (res.success) {
          that.selectedRowKeys = []
          that.selectionRows = []
          that.visible = false
          this.close()
          return that.$message.success(this.$t('操作成功'))
        } else {
          that.$message.error(res.message)
        }
      })
    },
    handleTableChange(pagination, filters, sorter) {
      //分页、排序、筛选变化时触发
      //TODO 筛选
      if (Object.keys(sorter).length > 0) {
        this.isorter.column = sorter.field
        this.isorter.order = 'ascend' == sorter.order ? 'asc' : 'desc'
      }
      this.ipagination = pagination
      this.loadData()
      this.selectedRowKeys = []
      this.selectionRows = []
    },
    clickThenSelect(record) {
      return {
        on: {
          click: () => {
            let data = []
            data.push(record.id)
            this.onSelectChange(data, [record])
          }
        }
      }
    },
    close() {
      this.$emit('close')
      this.selectedRowKeys = []
      this.loadData(1)
      this.visible = false
      this.queryParam = {}
    },
    handleCancel() {
      this.close()
    },
    handleOk() {
      this.pickTask()
    }
  }
}
</script>
<style  lang="less" scoped>
.print-button {
  margin-left: 1090px;
  margin-bottom: 20px;
  color: #fff;
}
.ant-card1 {
  padding: 0;
}
.ant-alert1 {
  color: rgba(0, 0, 0, 0.65);
  border-radius: 4px;
  width: 1150px;
  padding: 4px 15px 4px 37px;
}
.ant-alert-info1 {
  border: 1px solid color(~`colorPalette('@{primary-color}', 3) `);
  background-color: color(~`colorPalette('@{primary-color}', 1) `);
}
::v-deep {
  .ant-card-body {
    //  background-color: red;
    padding: 20px 0;
  }
}
.print-ul {
  display: none;
  width: 100%;
  list-style: none;
  border: 1px solid #e8e8e8;
}
</style>
