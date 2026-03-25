<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('员工编号')">
              <a-input v-model="queryParam.userNo" :placeholder="$t('请输入员工编号')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('操作人')">
              <a-input v-model="queryParam.userName" :placeholder="$t('请输入操作人')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('班次')">
              <a-input v-model="queryParam.workClass" :placeholder="$t('请输入班次')" />
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('员工类型')">
                <!-- <a-input v-model="queryParam.userType" :placeholder="$t('请选择员工类型')" /> -->
                <j-dict-select-tag v-model="queryParam.userType" dictCode="staff_type" :placeholder="$t('请选择员工类型')"  />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('联系方式')">
                <a-input v-model="queryParam.phoneNum" :placeholder="$t('请输入联系方式')" />
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">{{ $t('查询') }}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class="table-operator">
      <a-button type="primary" icon="plus" @click="handleAdd">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('人员管理(主)')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete" />
            <span>{{ $t('删除') }}</span>
          </a-menu-item>
        </a-menu>
        <a-button>
          <span>批量操作</span>
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>
    <!-- 操作按钮区域 end -->

    <!-- table区域 begin -->
    <div>
      <a-alert type="info" showIcon style="margin-bottom: 16px;">
        <template slot="message">
          <span>{{ $t('已选择') }}</span>
          <a style="font-weight: 600;padding: 0 4px;">{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <e-table
        headingCode="BaseUserList"
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"

        :loading="loading"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :expandedRowKeys="expandedRowKeys"
        :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
        @expand="handleExpand"
        @change="handleTableChange"
      >
        <!-- 内嵌table区域 begin -->
        <template slot="expandedRowRender" slot-scope="record">
          <a-tabs tabPosition="top">
            <a-tab-pane :tab="$t('人员配置(子)')" key="baseUserConf" forceRender>
              <base-user-conf-sub-table :record="record" />
            </a-tab-pane>
          </a-tabs>
        </template>
        <!-- 内嵌table区域 end -->

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>

        <template slot="imgSlot" slot-scope="text">
          <div style="font-size: 12px;font-style: italic;">
            <span v-if="!text">{{ $t('无图片') }}</span>
            <img v-else :src="getImgView(text)" alt style="max-width:80px;height:25px;" />
          </div>
        </template>

        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
          <a-button
            v-else
            ghost
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
          >
            <span>{{ $t('下载') }}</span>
          </a-button>
        </template>

        <template slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
          <a-divider type="vertical" />
          <!-- <a-dropdown>
            <a class="ant-dropdown-link">
              <span>更多 <a-icon type="down"/></span>
            </a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>-->
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <a-divider type="vertical" />
          <!-- <a @click="menuPush(record)">{{$t('菜单推送')}}</a> -->
          <a-popconfirm :title="$t('确定推送菜单吗?')" @confirm="() => menuPush(record)">
            <a>{{ $t('菜单推送') }}</a>
          </a-popconfirm>
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm>
        </template>
      </e-table>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <base-user-modal ref="modalForm" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BaseUserModal from './modules/BaseUserModal'
import BaseUserConfSubTable from './subTables/BaseUserConfSubTable'
import '@/assets/less/TableExpand.less'
import { getAction } from '@/api/manage'

export default {
  name: 'BaseUserList',
  mixins: [JeecgListMixin],
  components: {
    BaseUserModal,
    BaseUserConfSubTable
  },
  data() {
    return {
      description: '人员管理(主)列表管理页面',
      // 表头
      columns: [
        // {
        //   title: '#',
        //   key: 'rowIndex',
        //   width: 60,
        //   align: 'center',
        //   customRender: (t, r, index) => parseInt(index) + 1
        // },
        {
          title: this.$t('员工编号'),
          align: 'center',
          dataIndex: 'userNo'
        },
        {
          title: this.$t('操作人'),
          align: 'center',
          dataIndex: 'userName'
        },
        {
          title: this.$t('班次'),
          align: 'center',
          dataIndex: 'workClass'
        },
        // {
        //   title: this.$t('技能'),
        //   align: 'center',
        //   dataIndex: 'skill',
        // },
        {
          title: this.$t('联系方式'),
          align: 'center',
          dataIndex: 'phoneNum'
        },
        {
          title: this.$t('标签ID'),
          align: 'center',
          dataIndex: 'rfid'
        },
        {
          title: this.$t('第三方登录ID'),
          align: 'center',
          dataIndex: 'thirdPartyId'
        },
        {
          title: this.$t('接收消息方式'),
          align: 'center',
          dataIndex: 'msgType'
        },
        {
          title: this.$t('员工类型'),
          align: 'center',
          dataIndex: 'userType'
        },
        {
          title: this.$t('图片'),
          align: 'center',
          dataIndex: 'fileId',
          scopedSlots: { customRender: 'imgSlot' }
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          // width: 30,
          fixed: 'right',
          scopedSlots: { customRender: 'action' }
        }
      ],
      // 字典选项
      dictOptions: {},
      // 展开的行test
      expandedRowKeys: [],
      url: {
        list: '/base/baseUser/list',
        delete: '/base/baseUser/delete',
        deleteBatch: '/base/baseUser/deleteBatch',
        exportXlsUrl: '/base/baseUser/exportXls',
        importExcelUrl: '/base/baseUser/importExcel',
        menuPushUrl: '/busi/BdtDatapushController/addbdtpushpermission'
      },
      superFieldList: []
    }
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl() {
      return window._CONFIG.domianURL + this.url.importExcelUrl
    }
  },
  methods: {
    initDictConfig() {},
    menuPush(record) {
      getAction(this.url.menuPushUrl, { username: record.userNo }).then(res => {
          if (res.code === 200) {
            this.$message.success(res.message)
          } else {
            this.$message.error(res.message)
          }
        })
    },
    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({ type: 'string', value: 'userNo', text: '员工编号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'userName', text: '操作人', dictCode: '' })
      fieldList.push({ type: 'string', value: 'workClass', text: '班次', dictCode: '' })
      // fieldList.push({type:'string',value:'skill',text:'技能',dictCode:''})
      fieldList.push({ type: 'string', value: 'fileId', text: '图片', dictCode: '' })
      fieldList.push({ type: 'string', value: 'phoneNum', text: '联系方式', dictCode: '' })
      fieldList.push({ type: 'string', value: 'rfid', text: '标签ID', dictCode: '' })
      fieldList.push({ type: 'string', value: 'thirdPartyId', text: '第三方登录ID', dictCode: '' })
      fieldList.push({ type: 'string', value: 'msgType', text: '接收消息方式', dictCode: '' })
      fieldList.push({ type: 'string', value: 'userType', text: '员工类型', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style lang="less">
@import '~@assets/less/common.less';
</style>
