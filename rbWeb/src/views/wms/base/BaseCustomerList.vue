<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('客户属性')">
              <a-input :placeholder="$t('请输入客户属性')" v-model="queryParam.cusAttr"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('客户编码')">
              <a-input :placeholder="$t('请输入客户编码')" v-model="queryParam.cusNo"></a-input>
            </a-form-item>
          </a-col>
          <template>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input :placeholder="$t('请输入供应商名称')" v-model="queryParam.cusZhName"></a-input>
              </a-form-item>
            </a-col>
          </template>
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
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('客户信息')">{{ $t('导出') }}</a-button>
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
      <a-button @click="showModalHqhz" type="primary" v-has="'admin:hl'" icon="branches">{{ $t('获取零售户信息') }}</a-button>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete" />{{ $t('删除') }}
          </a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px">
          {{ $t('批量操作') }}
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>

    <!-- 零售户信息 -->
    <div class="hqhz">
      <a-modal :form="formhqhz" :visible="visiblehqhz" @ok="handleOkhqhz" @cancel="handleCancelhqhz">
        <p>零售户信息</p>
        <a-form :form="formhqhz" :label-col="labelCol" :wrapper-col="wrapperCol">
          <a-form-item label="公司编码">
            <a-input v-model="formhqhz.COM_ID" id="COM_ID" placeholder="请输入公司编码" />
          </a-form-item>
          <a-form-item label="物流中心编码">
            <a-input v-model="formhqhz.DIST_CT_ID" id="DIST_CT_ID" placeholder="请输入物流中心编码" />
          </a-form-item>
        </a-form>
      </a-modal>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BaseCustomerList"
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

    <base-customer-modal ref="modalForm" @ok="modalFormOk"></base-customer-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BaseCustomerModal from './modules/BaseCustomerModal'
import { postAction } from '../../../api/manage'

export default {
  name: 'BaseCustomerList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BaseCustomerModal
  },
  data() {
    return {
      description: '客户信息管理页面',
      formhqhz: {},
      visiblehqhz: false,
      visiblehqhz: false,
      visiblehqhz: false,
      visiblehqhz: false,
      labelCol: {
        xs: { span: 28 },
        sm: { span: 5 }
      },
      wrapperCol: {
        xs: { span: 28 },
        sm: { span: 12 }
      },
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
          title: this.$t('客户属性'),
          align: 'center',
          dataIndex: 'cusAttr'
        },
        {
          title: this.$t('客户编码'),
          align: 'center',
          dataIndex: 'cusNo'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'cusZhName'
        },
        {
          title: this.$t('合同号'),
          align: 'center',
          dataIndex: 'contractNo'
        },

        {
          title: this.$t('地址'),
          align: 'center',
          dataIndex: 'addr'
        },
        {
          title: this.$t('邮箱'),
          align: 'center',
          dataIndex: 'email'
        },
        {
          title: this.$t('联系人1'),
          align: 'center',
          dataIndex: 'contacts1'
        },
        {
          title: this.$t('手机1'),
          align: 'center',
          dataIndex: 'phoneNum1'
        },
        {
          title: this.$t('座机1'),
          align: 'center',
          dataIndex: 'landlineNum1'
        },
        {
          title: this.$t('联系人2'),
          align: 'center',
          dataIndex: 'contacts2'
        },
        {
          title: this.$t('手机2'),
          align: 'center',
          dataIndex: 'phoneNum2'
        },
        {
          title: this.$t('座机2'),
          align: 'center',
          dataIndex: 'landlineNum2'
        },

        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark'
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'action' }
        }
      ],
      url: {
        list: '/base/baseCustomer/list',
        delete: '/base/baseCustomer/delete',
        deleteBatch: '/base/baseCustomer/deleteBatch',
        exportXlsUrl: '/base/baseCustomer/exportXls',
        importExcelUrl: 'base/baseCustomer/importExcel'
      },
      dictOptions: {},
      superFieldList: []
    }
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    showModalHqhz() {
      this.visiblehqhz = true
    },
    handleOkhqhz() {
      // 处理确定按钮点击事件
      const that = this
      const params = this.formhqhz
      postAction('/cqwz/receive/getCust', params).then((res) => {
        if (res.success) {
           that.$message.success(res.message)
          that.visiblehqhz = false
        } else {
          that.$message.error(res.message)
        }
      })
    },
    handleCancelhqhz() {
      // 处理取消按钮点击事件
      this.visiblehqhz = false
    },
    initDictConfig() {},
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({ type: 'string', value: 'cusAttr', text: '客户属性', dictCode: '' })
      fieldList.push({ type: 'string', value: 'cusNo', text: '客户编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'cusZhName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'contractNo', text: '合同号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'yyzz', text: '营业执照', dictCode: '' })
      fieldList.push({ type: 'string', value: 'addr', text: '地址', dictCode: '' })
      fieldList.push({ type: 'string', value: 'contacts1', text: '联系人1', dictCode: '' })
      fieldList.push({ type: 'string', value: 'phoneNum1', text: '手机1', dictCode: '' })
      fieldList.push({ type: 'string', value: 'landlineNum1', text: '座机1', dictCode: '' })
      fieldList.push({ type: 'string', value: 'contacts2', text: '联系人2', dictCode: '' })
      fieldList.push({ type: 'string', value: 'phoneNum2', text: '手机2', dictCode: '' })
      fieldList.push({ type: 'string', value: 'landlineNum2', text: '座机2', dictCode: '' })
      fieldList.push({ type: 'string', value: 'email', text: '邮箱', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supplyFileId', text: '客户附件', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
