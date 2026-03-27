<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter="searchQuery">
        <a-row :gutter="24">
          <a-col :md="6" :sm="8">
            <a-form-item :label="$t('消息标题')">
              <a-input :placeholder="$t('请输入消息标题')" v-model="queryParam.esTitle"></a-input>
            </a-form-item>
          </a-col>
          <a-col :md="6" :sm="8">
            <a-form-item :label="$t('发送内容')">
              <a-input :placeholder="$t('请输入发送内容')" v-model="queryParam.esContent"></a-input>
            </a-form-item>
          </a-col>
          <!-- <template v-if="toggleSearchStatus"> -->
          <a-col :md="6" :sm="8">
            <a-form-item :label="$t('接收人')">
              <a-input :placeholder="$t('请输入接收人')" v-model="queryParam.esReceiver"></a-input>
            </a-form-item>
          </a-col>
          <!-- </template> -->
          <a-col :md="6" :sm="8">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{$t('重置')}}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? this.$t('收起') : this.$t('展开' )}}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>-->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" v-show="show" type="primary" icon="plus">{{$t('新增')}}</a-button>
      <a-button type="primary" v-show="show" icon="download" @click="handleExportXls('消息')">{{$t('导出')}}</a-button>
      <a-upload
        v-show="show"
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{$t('导入')}}</a-button>
      </a-upload>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <template v-slot:overlay>
<a-menu >
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete" />{{$t('删除')}}
          </a-menu-item>
        </a-menu>
</template>
        <a-button style="margin-left: 8px">
          {{$t('批量操作')}}
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}}
        <a style="font-weight: 600">
          {{ selectedRowKeys.length }}
        </a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected">{{$t('清空')}}</a>
      </div>

      <a-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        @change="handleTableChange"
      >
        <!-- 字符串超长截取省略号显示-->
        <template v-slot:esContent="text">
<span  >
          <j-ellipsis :value="text" :length="10" />
        </span>
</template>

        <template v-slot:action="text, record">
<span  >
          <a href="javascript:" @click="handleDetail(record)">{{$t('详情')}}</a>
          <a-divider type="vertical" />
          <!-- <a-dropdown>
            <a class="ant-dropdown-link">更多<a-icon type="down"/></a>
            <a-menu slot="overlay">
               <a-menu-item v-show="show">
                <a  @click="handleEdit(record)">{{$t('编辑')}}</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>-->
          <a  @click="handleEdit(record)" v-show="show">{{$t('编辑')}}</a>
          <a-divider type="vertical" v-show="show" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{$t('删除')}}</a>
          </a-popconfirm>
        </span>
</template>
      </a-table>
    </div>
    <!-- table区域-end -->

    <!-- 表单区域 -->
    <sysMessage-modal ref="modalForm" @ok="modalFormOk"></sysMessage-modal>
  </a-card>
</template>

<script>
import SysMessageModal from './modules/SysMessageModal'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import JEllipsis from '@/components/jeecg/JEllipsis'

export default {
  name: 'SysMessageList',
  mixins: [JeecgListMixin],
  components: {
    JEllipsis,
    SysMessageModal
  },
  data() {
    return {
      description: '消息管理页面',
      // 新增修改按钮是否显示
      show: true,
      // 表头
      columns: [
        // {
        //   title: '#',
        //   dataIndex: '',
        //   key: 'rowIndex',
        //   width: 60,
        //   align: "center",
        //   customRender: function (t, r, index) {
        //     return parseInt(index) + 1;
        //   }
        // },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "left",
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('消息标题'),
          align: 'center',
          dataIndex: 'esTitle'
        },
        {
          title: this.$t('发送内容'),
          align: 'center',
          dataIndex: 'esContent',
          scopedSlots: { customRender: 'esContent' }
        },
        {
          title: this.$t('接收人'),
          align: 'center',
          dataIndex: 'esReceiver'
        },
        {
          title: this.$t('发送次数'),
          align: 'center',
          dataIndex: 'esSendNum'
        },
        {
          title: this.$t('发送状态'),
          align: 'center',
          dataIndex: 'esSendStatus_dictText'
        },
        {
          title: this.$t('发送时间'),
          align: 'center',
          dataIndex: 'esSendTime'
        },
        {
          title: this.$t('发送方式'),
          align: 'center',
          dataIndex: 'esType_dictText'
        }
      ],
      url: {
        list: '/sys/message/sysMessage/list',
        delete: '/sys/message/sysMessage/delete',
        deleteBatch: '/sys/message/sysMessage/deleteBatch',
        exportXlsUrl: 'sys/message/sysMessage/exportXls',
        importExcelUrl: 'sys/message/sysMessage/importExcel'
      }
    }
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {}
}
</script>
<style lang="less" scoped>
/** Button按钮间距 */
.ant-btn {
  margin-left: 3px;
}

.ant-card-body .table-operator {
  margin-bottom: 18px;
}

.ant-table-tbody .ant-table-row td {
  padding-top: 15px;
  padding-bottom: 15px;
}

.anty-row-operator button {
  margin: 0 5px;
}

.ant-btn-danger {
  background-color: #ffffff;
}

.ant-modal-cust-warp {
  height: 100%;
}

.ant-modal-cust-warp .ant-modal-body {
  height: calc(100% - 110px) !important;
  overflow-y: auto;
}

.ant-modal-cust-warp .ant-modal-content {
  height: 90% !important;
  overflow-y: hidden;
}
</style>
