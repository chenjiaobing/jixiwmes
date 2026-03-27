<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('平台类型')">
              <j-dict-select-tag  v-model="queryParam.omsPlatformType" :placeholder="$t('请选择')" dictCode="shopping_website"/>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('账号')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.omsEcommerceCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('账号类型')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.omsEcommerceType"></a-input>
            </a-form-item>
          </a-col>
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('appkey')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsAppkey"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('appsecret')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsAppsecret"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('到期日')">
                  <j-date :placeholder="$t('请选择')" v-model="queryParam.omsExpireTime"></j-date>
              </a-form-item>
            </a-col> -->
            <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('责任人')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsDuty"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="4" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('联系方式')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsDutyTel"></a-input>
              </a-form-item>
            </a-col> -->
          <a-col :xl="4" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{$t('重置')}}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button>
       <a-button type="primary" icon="download" @click="handleExportXls('oms_ecommerce_account')">{{$t('导出')}}</a-button>
       <a-upload
         name="file"
         :showUploadList="false"
         :multiple="false"
         :headers="tokenHeader"
         :action="importExcelUrl"
         @change="handleImportExcel"
       >
         <a-button type="primary" icon="import">{{$t('导入')}}</a-button>
       </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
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
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected">{{$t('清空')}}</a>
      </div>

      <a-table
        ref="table"
        size="middle"
        :scroll="{x:true}"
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
        <template v-slot:htmlSlot="text" >
          <div v-html="text"></div>
        </template>
        <template v-slot:imgSlot="text" >
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无图片')}}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width:80px;font-size: 12px;font-style: italic;"
          />
        </template>
        <template v-slot:fileSlot="text" >
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无文件')}}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
          >{{$t('下载')}}</a-button>
        </template>

        <template v-slot:action="text, record">
<span  >
          <a @click="handleEdit(record)">{{$t('编辑')}}</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">
              {{$t('更多')}}
              <a-icon type="down" />
            </a>
            <template v-slot:overlay>
<a-menu >
              <a-menu-item>
                <a @click="handleDetail(record)">{{$t('详情')}}</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
</template>
          </a-dropdown>
        </span>
</template>
      </a-table>
    </div>

    <oms-ecommerce-account-modal ref="modalForm" @ok="modalFormOk"></oms-ecommerce-account-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import JDate from '@/components/jeecg/JDate.vue'
import OmsEcommerceAccountModal from './modules/OmsEcommerceAccountModal'

export default {
  name: 'OmsEcommerceAccountList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    OmsEcommerceAccountModal,
    JDate
  },
  data() {
    return {
      description: 'oms_ecommerce_account管理页面',
      // 表头
      columns: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: 'center',
          customRender: function(t, r, index) {
            return parseInt(index) + 1
          }
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "left",
          width: 147,
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('平台类型'),
          align: 'center',
          dataIndex: 'omsPlatformType'
        },
        // {
        //   title: '参数1',
        //   align: 'center',
        //   dataIndex: 'omsQuery1'
        // },
        // {
        //   title: '参数2',
        //   align: 'center',
        //   dataIndex: 'omsQuery2'
        // },
        // {
        //   title: '参数3',
        //   align: 'center',
        //   dataIndex: 'omsQuery3'
        // },
        // {
        //   title: '参数4',
        //   align: 'center',
        //   dataIndex: 'omsQuery4'
        // },
        // {
        //   title: '参数5',
        //   align: 'center',
        //   dataIndex: 'omsQuery5'
        // },
        // {
        //   title: '参数6',
        //   align: 'center',
        //   dataIndex: 'omsQuery6'
        // },
        // {
        //   title: '参数7',
        //   align: 'center',
        //   dataIndex: 'omsQuery7'
        // },
        // {
        //   title: '参数8',
        //   align: 'center',
        //   dataIndex: 'omsQuery8'
        // },
        // {
        //   title: '参数9',
        //   align: 'center',
        //   dataIndex: 'omsQuery9'
        // },
        {
          title: '账号',
          align: 'center',
          dataIndex: 'omsEcommerceCode'
        },
        // {
        //   title: '账号类型',
        //   align: 'center',
        //   dataIndex: 'omsEcommerceType'
        // },
        // {
        //   title: 'appkey',
        //   align: 'center',
        //   dataIndex: 'omsAppkey'
        // },
        // {
        //   title: 'appsecret',
        //   align: 'center',
        //   dataIndex: 'omsAppsecret'
        // },
        {
          title: this.$t('到期日'),
          align: 'center',
          dataIndex: 'omsExpireTime'
        },
        {
          title: this.$t('责任人'),
          align: 'center',
          dataIndex: 'omsDuty'
        },
        {
          title: this.$t('联系方式'),
          align: 'center',
          dataIndex: 'omsDutyTel'
        },
      ],
      url: {
        list: '/jeeoms/omsEcommerceAccount/list',
        delete: '/jeeoms/omsEcommerceAccount/delete',
        deleteBatch: '/jeeoms/omsEcommerceAccount/deleteBatch',
        exportXlsUrl: '/jeeoms/omsEcommerceAccount/exportXls',
        importExcelUrl: 'jeeoms/omsEcommerceAccount/importExcel'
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
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'omsPlatformType', text: '平台类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsEcommerceCode', text: '账号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsEcommerceType', text: '账号类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsAppkey', text: 'appkey', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsAppsecret', text: 'appsecret', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsExpireTime', text: '到期日', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsDuty', text: '责任人', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsDutyTel', text: '联系方式', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
