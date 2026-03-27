<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('主机厂编号')">
              <a-input :placeholder="$t('请输入主机厂编号')" v-model="queryParam.zjcNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('主机厂名称')">
              <a-input :placeholder="$t('请输入主机厂名称')" v-model="queryParam.zjcName"></a-input>
            </a-form-item>
          </a-col> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商属性')">
              <j-dict-select-tag
                type="list"
                v-model="queryParam.supplyAttr"
                dictCode="supply_attr"
                :placeholder="$t('请选择供应商属性')"
                :triggerChange="true"
              />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('是否开户')">
              <j-dict-select-tag
                type="list"
                v-model="queryParam.attr2"
                dictCode="supply_attr2"
                :placeholder="$t('请选择是否开户')"
                :triggerChange="true"
              />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.supplyNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商名称')">
              <a-input :placeholder="$t('请输入供应商名称')" v-model="queryParam.supplyZhName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{
                $t('重置')
              }}</a-button>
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
      <a-button type="primary" icon="download" @click="handleExportXls('供应商主表')">{{ $t('导出') }}</a-button>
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
      <!-- <a-button @click="showModalGRKH" type="primary" icon="idcard">{{ $t('个人开户') }}</a-button>
      <a-button @click="showModalQYKH" type="primary" icon="idcard">{{ $t('企业开户') }}</a-button> -->
      <a-button @click="showModalFSYZM" type="primary" v-has="'admin:fsyzm'" icon="issues-close">{{
        $t('发送验证码')
      }}</a-button>
      <a-button @click="showModalHqhz" type="primary" v-has="'admin:hl'" icon="branches">{{ $t('获取货主信息') }}</a-button>
      <!-- <a-button @click="showModalQRYZM" type="primary" icon="check">{{ $t('确认验证码') }}</a-button> -->
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
    </div>

    <!-- 获取货主 -->
    <div class="hqhz">
      <a-modal :form="formhqhz" :visible="visiblehqhz" @ok="handleOkhqhz" @cancel="handleCancelhqhz">
        <p>货主</p>
        <h3>确认获取货主吗？</h3>
      </a-modal>
    </div>

    <!-- 发送验证码 -->
    <div class="fsyzm">
      <a-modal :form="formFSYZM" :visible="visibleFSYZM" @ok="handleOkFSYZM" @cancel="handleCancelFSYZM">
        <p>发送验证码</p>
        <a-form :form="formFSYZM" :label-col="labelCol" :wrapper-col="wrapperCol">
          <a-form-item label="用户ID">
            <a-input v-model="formFSYZM.userId" id="userId" disabled placeholder="请输入用户ID" />
          </a-form-item>
          <a-form-item label="项目编号">
            <a-input v-model="formFSYZM.projectCode" id="projectCode" disabled placeholder="请输入项目编号" />
          </a-form-item>
          <a-form-item label="id" hidden>
            <a-input v-model="formFSYZM.id" placeholder="id" />
          </a-form-item>
        </a-form>
      </a-modal>
    </div>

    <!-- 确认验证码 -->
    <!-- <div class="qryzm">
      <a-modal :visible="visibleQRYZM" @ok="handleOkQRYZM" @cancel="handleCancelQRYZM">
        <p>确认验证码</p>
        <a-form :form="formQRYZM" :label-col="labelCol" :wrapper-col="wrapperCol">
          <a-form-item label="用户ID">
            <a-input v-model="formQRYZM.userId" id="userId" placeholder="请输入用户ID" />
          </a-form-item>
          <a-form-item label="项目编号">
            <a-input v-model="formQRYZM.projectCode" id="projectCode" placeholder="请输入项目编号" />
          </a-form-item>
          <a-form-item label="验证码">
            <a-input v-model="formQRYZM.checkCode" id="checkCode" placeholder="请输入验证码" />
          </a-form-item>
        </a-form>
      </a-modal>
    </div> -->

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
        >{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BaseSupplyList"
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type: 'radio' }"
        :customRow="clickThenSelect"
        @change="handleTableChange"
      >
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无图片') }}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width: 80px; font-size: 12px; font-style: italic"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
          <a v-else @click="downloadFile(text)">{{ $t('下载') }}</a>
        </template>

        <span slot="action" slot-scope="text, record">
          <!-- <a @click="handleEdit(record)" v-has="'BaseSupplyList:Edit'">{{$t('编辑')}}</a>  -->
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>

          <a-divider type="vertical" />
          <!-- <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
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

    <a-tabs defaultActiveKey="1">
      <a-tab-pane :tab="$t('供应商附件')" key="1">
        <BaseSupplyFileList :mainId="selectedMainId" />
      </a-tab-pane>
    </a-tabs>

    <baseSupply-modal ref="modalForm" @ok="modalFormOk"></baseSupply-modal>
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BaseSupplyModal from './modules/BaseSupplyModal'
import { getAction } from '@/api/manage'
import BaseSupplyFileList from './BaseSupplyFileList'
import { initDictOptions, filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import '@/assets/less/TableExpand.less'
import { time } from 'echarts'
import { postAction } from '../../../api/manage'

export default {
  name: 'BaseSupplyList',
  mixins: [JeecgListMixin],
  components: {
    BaseSupplyFileList,
    BaseSupplyModal,
  },
  data() {
    return {
      formFSYZM: {
        projectCode: '001',
        id: '',
      },
      formhqhz: {},
      // formQRYZM:{},
      // formQYKH: {},
      // formGRKH: {},
      // form: {
      //   isSendVoice: 0,
      // },
      labelCol: {
        xs: { span: 28 },
        sm: { span: 5 },
      },
      wrapperCol: {
        xs: { span: 28 },
        sm: { span: 12 },
      },
      visiblehqhz: false,
      visiblehqhz: false,
      visiblehqhz: false,
      visiblehqhz: false,
      visibleGRKH: false,
      visibleQYKH: false,
      visibleFSYZM: false,
      visibleQRYZM: false,
      description: '供应商主表管理页面',
      // 表头
      columns: [
        // {
        //   title: this.$t('主机厂编号'),
        //   align: 'center',
        //   dataIndex: 'zjcNo'
        // },
        // {
        //   title: this.$t('主机厂名称'),
        //   align: 'center',
        //   dataIndex: 'zjcName'
        // },
        // {
        //   title: this.$t('类型'),
        //   align: 'center',
        //   dataIndex: 'nowType'
        // },
        {
          title: this.$t('供应商属性'),
          align: 'center',
          dataIndex: 'supplyAttr_dictText',
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'supplyNo',
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'supplyZhName',
        },

        {
          title: this.$t('合同号'),
          align: 'center',
          dataIndex: 'contractNo',
        },
        {
          title: this.$t('营业执照号码'),
          align: 'center',
          dataIndex: 'zhucehao',
        },
        {
          title: this.$t('营业执照'),
          align: 'center',
          dataIndex: 'yyzz',
          scopedSlots: { customRender: 'fileSlot' },
        },
        {
          title: this.$t('地址'),
          align: 'center',
          dataIndex: 'addr',
        },
        {
          title: this.$t('联系人'),
          align: 'center',
          dataIndex: 'contacts1',
        },
        {
          title: this.$t('手机'),
          align: 'center',
          dataIndex: 'phoneNum1',
        },
        {
          title: this.$t('座机'),
          align: 'center',
          dataIndex: 'landlineNum1',
        },

        {
          title: this.$t('邮箱'),
          align: 'center',
          dataIndex: 'email',
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark',
        },
        {
          title: this.$t('供应商附件'),
          align: 'center',
          dataIndex: 'supplyFileId',
          scopedSlots: { customRender: 'fileSlot' },
        },
        {
          title: this.$t('账单主体'),
          align: 'center',
          dataIndex: 'comfiNo_dictText',
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'action' },
        },
      ],
      url: {
        list: '/base/baseSupply/list',
        delete: '/base/baseSupply/delete',
        deleteBatch: '/base/baseSupply/deleteBatch',
        exportXlsUrl: '/base/baseSupply/exportXls',
        importExcelUrl: 'base/baseSupply/importExcel',
        // cfca3001: '/base/baseSupply/cfca3001',
        // cfca3002: '/base/baseSupply/cfca3002',
        cfca3101: '/base/baseSupply/cfca3101',
        // cfca3102: '/base/baseSupply/cfca3102',
      },
      dictOptions: {
        comfiNo: [],
      },
      /* 分页参数 */
      ipagination: {
        current: 1,
        pageSize: 5,
        pageSizeOptions: ['5', '10', '50'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + this.$t(' 共') + total + this.$t('条')
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0,
      },
      selectedMainId: '',
      superFieldList: [],
    }
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
  },
  methods: {
    showModalHqhz() {
      this.visiblehqhz = true
    },
    handleOkhqhz() {
      // 处理确定按钮点击事件
      var that = this
      let params = this.formhqhz
      postAction(`/cqwz/receive/getOwner`, {
      }).then((res) => {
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
    showModalFSYZM() {
      if (!this.selectedRowKeys || this.selectedRowKeys.length == 0) {
        this.$message.error(this.$t('请选中需要发送验证码的记录'))
        return
      }
      this.visibleFSYZM = true
    },
    handleOkFSYZM() {
      // 处理确定按钮点击事件
      var that = this
      this.formFSYZM.str = this.formFSYZM.id[0]
      if (this.formFSYZM.userId == '' || this.formFSYZM.userId == null) {
        this.$message.error(this.$t('请先完成开户'))
        return
      }
      let params = this.formFSYZM
      getAction(this.url.cfca3101, params)
        .then((res) => {
          if (res.success) {
            that.$message.success(res.message)
            that.$emit('ok')
          } else {
            that.$message.warning(res.message)
          }
        })
        .finally(() => {
          that.visibleFSYZM = false
        })
    },
    handleCancelFSYZM() {
      // 处理取消按钮点击事件
      this.visibleFSYZM = false
    },
    // showModalQYKH() {
    //   this.visibleQYKH = true
    // },
    // handleOkQYKH() {
    //   // 处理确定按钮点击事件
    //   var that = this
    //   var params = this.formQYKH
    //   getAction(this.url.cfca3002, params)
    //     .then((res) => {
    //       if (res.success) {
    //         that.$message.success(res.message)
    //         that.$emit('ok')
    //       } else {
    //         that.$message.warning(res.message)
    //       }
    //     })
    //     .finally(() => {
    //       that.visibleQYKH = false
    //     })
    // },
    // handleCancelQYKH() {
    //   // 处理取消按钮点击事件
    //   this.visibleQYKH = false
    // },
    initDictConfig() {
      initDictOptions('bms_fi_company,comfi_name,comfi_No').then((res) => {
        if (res.success) {
          this.$set(this.dictOptions, 'comfiNo', res.result)
        }
      })
    },
    clickThenSelect(record) {
      return {
        on: {
          click: () => {
            this.onSelectChange(record.id.split(','), [record])
          },
        },
      }
    },
    onClearSelected() {
      this.selectedRowKeys = []
      this.selectionRows = []
      this.selectedMainId = ''
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.formFSYZM.id = selectedRowKeys
      this.formFSYZM.userId = selectionRows[0].attr2
      this.formFSYZM.projectCode = selectionRows[0].attr3
      // this.selectedMainId=selectedRowKeys[0]
      this.selectedRowKeys = selectedRowKeys
      this.selectionRows = selectionRows
      this.selectedMainId = selectionRows[0].supplyNo
    },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      this.onClearSelected()
      var params = this.getQueryParams() //查询条件
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          this.dataSource = res.result.records
          this.ipagination.total = res.result.total
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'supplyAttr', text: '供应商属性', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supplyNo', text: '供应商代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supplyZhName', text: '中文名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'contractNo', text: '合同号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'zhucehao', text: '营业执照号码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'yyzz', text: '营业执照', dictCode: '' })
      fieldList.push({ type: 'string', value: 'addr', text: '地址', dictCode: '' })
      fieldList.push({ type: 'string', value: 'contacts1', text: '联系人', dictCode: '' })
      fieldList.push({ type: 'string', value: 'phoneNum1', text: '手机', dictCode: '' })
      fieldList.push({ type: 'string', value: 'landlineNum1', text: '座机', dictCode: '' })
      fieldList.push({ type: 'string', value: 'email', text: '邮箱', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supplyFileId', text: '供应商附件', dictCode: '' })
      fieldList.push({
        type: 'string',
        value: 'comfiNo',
        text: '账单主体',
        dictCode: 'bms_fi_company,comfi_name,comfi_No',
      })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>