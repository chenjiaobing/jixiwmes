<template>
  <a-card :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="月台编码">
              <a-input placeholder="请输入月台编码" v-model="queryParam.platformCode"></a-input>
            </a-form-item>
          </a-col>-->
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="月台名称">
              <a-input placeholder="请输入月台名称" v-model="queryParam.platform"></a-input>
            </a-form-item>
          </a-col>-->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="排队状态">
              <!-- <a-input placeholder="请输入排队状态" v-model="queryParam.orderStatus"></a-input> -->
              <j-dict-select-tag
                type="list"
                v-model="queryParam.orderStatus"
                dictCode="order_status"
                placeholder="请选择排队状态"
              />
            </a-form-item>
          </a-col>
          <!-- <template v-if="toggleSearchStatus"> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="车牌号">
              <a-input placeholder="请输入车牌号" v-model="queryParam.carNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="预约单号">
              <a-input placeholder="请输入预约单号" v-model="queryParam.linkNo"></a-input>
            </a-form-item>
          </a-col>
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="司机姓名">
                <a-input placeholder="请输入司机姓名" v-model="queryParam.driver"></a-input>
              </a-form-item>
          </a-col>-->
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="司机电话">
                <a-input placeholder="请输入司机电话" v-model="queryParam.driverTel"></a-input>
              </a-form-item>
          </a-col>-->
          <!-- </template> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{ $t('重置') }}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>-->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button> -->
      <a-button type="primary" icon="download" @click="handleExportXls('车辆排队表')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <!-- <a-button type="primary" icon="import">{{$t('导入')}}</a-button> -->
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>-->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BusiCarSeqList"
        ref="table"
        size="middle"

        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange"
      >
        <span slot="linkNo" slot-scope="text, record">
          <a @click="linkIm(record)">{{ record.linkNo }}</a>
        </span>

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width:80px;font-size: 12px;font-style: italic;"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
          <a v-else @click="downloadFile(text)" >{{ $t('下载') }}</a>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
          <a-divider type="vertical" v-if="record.orderStatus == '排队中'" />
          <a-popconfirm title="确定改变状态吗" @confirm="() => changeStatus(record,1)">
            <!-- <a v-if="record.orderStatus == '排队中'">入厂</a> -->
            <a v-if="record.orderStatus == '排队中'">入厂</a>
          </a-popconfirm>
          <!-- <a v-if="record.orderStatus == '排队中'" @click="changeStatus(record,1)">入厂</a> -->
          <a-divider type="vertical" v-if="record.orderStatus == '已入厂'" />
          <a-popconfirm title="确定改变状态吗" @confirm="() => changeStatus(record,0)">
            <a v-if="record.orderStatus == '已入厂'">离厂</a>
          </a-popconfirm>
          <!-- <a v-if="record.orderStatus == '已入厂'" @click="changeStatus(record,0)">离厂</a> -->
          <a-divider type="vertical" v-if="record.orderStatus == '卸货中'" />
          <a-popconfirm title="确定改变状态吗" @confirm="() => changeStatus(record,0)">
            <a v-if="record.orderStatus == '卸货中'">离厂</a>
          </a-popconfirm>
          <a-divider type="vertical" />

          <!-- <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">{{$t('详情')}}</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>-->
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm>
        </span>
      </e-table>
    </div>

    <busi-car-seq-modal ref="modalForm" @ok="modalFormOk"></busi-car-seq-modal>
    <busi-im-modal ref="modalForm1" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiImModal from './modules/BusiImModal'
import BusiCarSeqModal from './modules/BusiCarSeqModal'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'

export default {
  name: 'BusiCarSeqList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BusiCarSeqModal,
    OperateGuidance,
    BusiImModal
  },
  data() {
    return {
      carOrder: '',
      description: '车辆排队表管理页面',
      imgUrl: '',
      // 表头
      columns: [
        // {
        //   title: '#',
        //   dataIndex: '',
        //   key:'rowIndex',
        //   width:60,
        //   align:"center",
        //   customRender:function (t,r,index) {
        //     return parseInt(index)+1;
        //   }
        // },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'left',
          scopedSlots: { customRender: 'action' }
        },
        {
          title: '车牌号',
          align: 'center',
          dataIndex: 'carNo'
        },
        {
          title: '司机姓名',
          align: 'center',
          dataIndex: 'driver'
        },
        {
          title: '司机电话',
          align: 'center',
          dataIndex: 'driverTel'
        },
        {
          title: '预约单号',
          align: 'center',
          dataIndex: 'linkNo',
          scopedSlots: { customRender: 'linkNo' }
        },
        // {
        //   title:'是否加急',
        //   align:"center",
        //   dataIndex: 'isUrgent'
        // },
        {
          title: '审批人',
          align: 'center',
          dataIndex: 'approUser'
        },
        {
          title: '审批时间',
          align: 'center',
          dataIndex: 'approTime',
          customRender: function(text) {
            return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          }
        },
        {
          title: '月台编码',
          align: 'center',
          dataIndex: 'platformCode'
        },
        {
          title: '月台名称',
          align: 'center',
          dataIndex: 'platform'
        },
        // {
        //   title:'登记人',
        //   align:"center",
        //   dataIndex: 'checkUser'
        // },
        {
          title: '登记时间',
          align: 'center',
          dataIndex: 'checkTime',
          customRender: function(text) {
            return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          }
        },
        {
          title: '登记入口',
          align: 'center',
          dataIndex: 'checkIn'
        },
        {
          title: '是否预约',
          align: 'center',
          dataIndex: 'isYuyue'
        },
        {
          title: '预约到达时间',
          align: 'center',
          dataIndex: 'planTime',
          customRender: function(text) {
            return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          }
        },
        {
          title: '预约结束时间',
          align: 'center',
          dataIndex: 'planLeaveTime',
          customRender: function(text) {
            return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          }
        },
        {
          title: '实际开始时间',
          align: 'center',
          dataIndex: 'actTime',
          customRender: function(text) {
            return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          }
        },
        {
          title: '实际结束时间',
          align: 'center',
          dataIndex: 'actLeaveTime',
          customRender: function(text) {
            return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          }
        },
        {
          title: '排队状态',
          align: 'center',
          dataIndex: 'orderStatus'
        },
        {
          title: '优先级',
          align: 'center',
          dataIndex: 'priority'
        },
        {
          title: '附件',
          align: 'center',
          dataIndex: 'macFileId',
          scopedSlots: { customRender: 'fileSlot' }
        },
        {
          title: '备注',
          align: 'center',
          dataIndex: 'remark'
        }
        // {
        //   title:'状态',
        //   align:"center",
        //   dataIndex: 'status'
        // },
      ],
      url: {
        list: '/busi/busiCarSeq/list',
        delete: '/busi/busiCarSeq/delete',
        deleteBatch: '/busi/busiCarSeq/deleteBatch',
        exportXlsUrl: '/busi/busiCarSeq/exportXls',
        importExcelUrl: 'busi/busiCarSeq/importExcel',
        edit: '/busi/busiCarSeq/edit'
      },
      dictOptions: {},
      superFieldList: [],
      carStatus: true
    }
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiCarSeqList').then(res => {
      // console.log(res,'aoaoaoaoao')
      this.imgUrl = res
    })
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    linkIm(record) {
      getAction('/busi/busiIm/queryById', {
        id: record.linkNo
      }).then(res => {
        if (res.success) {
          // this.$message.success('生成成功了')
          // console.log(record.linkNo,'000900')
          this.$refs.modalForm1.edit(res.result)
          this.$refs.modalForm1.title = '详情'
          this.$refs.modalForm1.disableSubmit = true
        } else {
          this.$message.error(res.message)
        }
      })
    },
    changeStatus(item, type) {
      if (type == 0) {
        item.orderStatus = '已离厂'
      } else {
        item.orderStatus = '已入厂'
      }
      putAction(this.url.edit, item).then(res => {
        if (res.success) {
          this.$message.warning(res.message)
        }
      })
    },
    initDictConfig() {},
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({ type: 'string', value: 'platformCode', text: '月台编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'platform', text: '月台名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'carNo', text: '车牌号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'driver', text: '司机姓名', dictCode: '' })
      fieldList.push({ type: 'string', value: 'driverTel', text: '司机电话', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkNo', text: '预约单号', dictCode: '' })
      // fieldList.push({type:'int',value:'isUrgent',text:'是否加急',dictCode:''})
      fieldList.push({ type: 'string', value: 'approUser', text: '审批人', dictCode: '' })
      fieldList.push({ type: 'date', value: 'approTime', text: '审批时间' })
      // fieldList.push({type:'string',value:'checkUser',text:'登记人',dictCode:''})
      fieldList.push({ type: 'date', value: 'checkTime', text: '登记时间' })
      fieldList.push({ type: 'string', value: 'checkIn', text: '登记入口', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isYuyue', text: '是否预约', dictCode: '' })
      fieldList.push({ type: 'date', value: 'planTime', text: '预约到达时间' })
      fieldList.push({ type: 'date', value: 'planLeaveTime', text: '预约结束时间' })
      fieldList.push({ type: 'date', value: 'actTime', text: '实际开始时间' })
      fieldList.push({ type: 'date', value: 'actLeaveTime', text: '实际结束时间' })
      fieldList.push({ type: 'string', value: 'orderStatus', text: '排队状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'priority', text: '优先级', dictCode: '' })
      fieldList.push({ type: 'string', value: 'macFileId', text: '附件', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
      // fieldList.push({type:'string',value:'status',text:'状态',dictCode:''})
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
