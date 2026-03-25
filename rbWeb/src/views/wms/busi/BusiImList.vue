<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('收货单号')">
              <a-input v-model="queryParam.imNo" :placeholder="$t('请输入收货计划单号')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('订单类型')">
             <a-input v-model="queryParam.orderType" :placeholder="$t('请输入')"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input v-model="queryParam.suplyCode" :placeholder="$t('请输入供应商代码')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商名称')">
             <a-input v-model="queryParam.suplyName" :placeholder="$t('请输入')"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('备注')">
              <a-input v-model="queryParam.cusNo" :placeholder="$t('请输入备注')" />
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('状态')">
                <a-input v-model="queryParam.remark" :placeholder="$t('请输入状态')" />
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">{{ $t('查询') }}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class="table-operator">
      <a-button type="primary" v-has="'admin:rukuAdd'" icon="plus" @click="handleAdd">{{ $t('新增') }}</a-button>
      <a-button type="primary" v-has="'admin:rukuExp'" icon="download" @click="handleExportXls1('入库模板')">{{
        $t('导出模板')
      }}</a-button>
      <a-upload name="file" :show-upload-list="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" v-has="'admin:rukuImp'" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <a-button type="primary" icon="check-circle" @click="enableAutoInbound">{{ $t('启用自动入库') }}</a-button>
      <a-button type="link" icon="setting" @click="gotoInboundConfig">{{ $t('入库规则配置') }}</a-button>
      <a-button type="primary" icon @click="getBuyOrder" v-has="'admin:rukuCgo'">{{ $t('采购订单') }}</a-button>
      <a-button type="primary" icon @click="getYuekuTask" v-has="'admin:YuekuTask'">{{ $t('越库信息') }}</a-button>
      <a-button type="primary" icon @click="getWorkInfo" v-has="'admin:rukuJg'">{{ $t('加工信息') }}</a-button>
      <a-button type="primary" icon @click="returnRepair('2')" v-has="'admin:rukuLpFxRk'">{{ $t('良品返修入库') }}</a-button>
      <a-button type="primary" icon @click="returnRepair('4')" v-has="'admin:rukuBlpFxRk'">{{ $t('不良品返修入库')
        }}</a-button>
      <a-button type="primary" icon @click="returnRepair('9')" v-has="'admin:rukuLpThRk'">{{ $t('良品退货入库') }}</a-button>
      <a-button type="primary" icon @click="returnRepair('blpthck')" v-has="'admin:rukuBlpThRk'">{{ $t('不良品退货入库')
        }}</a-button>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
    </div>
    <!-- 操作按钮区域 end -->

    <!-- table区域 begin -->
    <div>
      <a-alert type="info" show-icon style="margin-bottom: 16px">
        <template #message>
          <span>{{ $t('已选择') }}</span>
          <a style="font-weight: 600; padding: 0 4px">{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:rukuClear'">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <a-tabs @change="tabChange" default-active-key="未完成">
        <a-tab-pane :tab="$t('未完成') + '(' + statusTotal1.wwc + ')'" key="未完成">
          <e-table headingCode="BusiImList" ref="table" size="middle" bordered rowKey="id" class="j-table-force-nowrap"
            :loading="loading" :columns="columns" :data-source="dataSource" :pagination="ipagination"
            :expanded-row-keys="expandedRowKeys" :row-selection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand" @change="handleTableChange">
            <!-- 内嵌table区域 begin    -->
            <!--  -->
            <template #expanded-row-render="{ record }">
              <a-tabs tab-position="top">
                <a-tab-pane :tab="$t('入库详细表')" key="busiImInfo" force-render>
                  <busi-im-info-sub-table :record="record" @load-ok="searchQuery" />
                </a-tab-pane>
                <a-tab-pane :tab="$t('箱标')" key="busiImBox" force-render>
                  <busi-im-box-sub-table :record="record" />
                </a-tab-pane>
              </a-tabs>
            </template>
            <!-- 内嵌table区域 end -->

            <template #htmlSlot="{ text }">
              <div v-html="text"></div>
            </template>

            <template #imgSlot="{ text }">
              <div style="font-size: 12px; font-style: italic">
                <span v-if="!text">{{ $t('无图片') }}</span>
                <img v-else :src="getImgView(text)" alt style="max-width: 80px; height: 25px" />
              </div>
            </template>

            <template #fileSlot="{ text }">
              <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
              <a-button v-else ghost type="primary" icon="download" size="small" @click="downloadFile(text)">
                <span v-has="'admin:rukuDwLoad'">{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template #action="{ record }">
              <template v-if="record.status == '已入厂' || record.status == '在途' || record.status == '未完成'">
                <a @click="apply(record)" v-has="'admin:rukuCoRe'">{{ $t('完成收货') }}</a>
                <a-divider type="vertical" v-has="'admin:rukuCoRe'" />
              </template>
              <a-dropdown>
                <a class="ant-dropdown-link" v-has="'admin:rukuPr'">
                  {{ $t('打印') }}
                  <a-icon type="down" v-has="'admin:rukuPr'" />
                </a>
                <template #overlay>
                  <a-menu>
                    <a-menu-item>
                      <a @click="printIm(record)" v-has="'admin:rukuPrRko'">{{ $t('打印入库单') }}</a>
                    </a-menu-item>
                    <a-menu-item v-has="'admin:rukuPrRko1'">
                      <a @click="printIm1(record)">{{ $t('自定义入库单') }}</a>
                    </a-menu-item>
                    <a-menu-item v-has="'admin:rukuPrRko2'">
                      <a @click="printIm2(record)">{{ $t('自定义回执') }}</a>
                    </a-menu-item>
                    <a-menu-item>
                      <a @click="printImBack(record)" v-has="'admin:rukuPrHz'">{{ $t('打印回执') }}</a>
                    </a-menu-item>
                    <a-menu-item>
                      <a @click="openList1(record, 'xh')" v-has="'admin:rukuPrXb'">{{ $t('打印箱标') }}</a>
                    </a-menu-item>
                    <a-menu-item>
                      <a @click="openList1(record, 'tp')" v-has="'admin:rukuPrTpb'">{{ $t('打印托盘标') }}</a>
                    </a-menu-item>
                  </a-menu>
                </template>
              </a-dropdown>
              <a-divider type="vertical" v-has="'admin:rukuPr'" />
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <template v-if="record.status !== '已入厂' && record.status !== '已离厂' && record.status !== '已完成'">
                <a-divider type="vertical" v-has="'admin:rukuCyy'" />
                <a-popconfirm title="确定取消预约吗?" @confirm="quxiaoyuyue(record.imNo)">
                  <a v-has="'admin:rukuCyy'">{{ $t('取消预约') }}</a>
                </a-popconfirm>
              </template>
            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已完成') + '(' + statusTotal1.ywc + ')'" key="已完成">
          <e-table headingCode="BusiImList" ref="table" size="middle" bordered rowKey="id" class="j-table-force-nowrap"
            :loading="loading" :columns="columns" :dataSource="dataSource" :pagination="ipagination"
            :expanded-row-keys="expandedRowKeys" :row-selection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand" @change="handleTableChange">
            <!-- 内嵌table区域 begin    -->
            <!--  -->
            <template #expanded-row-render="{ record }">
              <a-tabs tab-position="top" class="infoTabsTable">
                <a-tab-pane :tab="$t('入库详细表')" key="busiImInfo" force-render>
                  <busi-im-info-sub-table :record="record" />
                </a-tab-pane>
                <a-tab-pane :tab="$t('箱标')" key="busiImBox" force-render>
                  <busi-im-box-sub-table :record="record" />
                </a-tab-pane>
              </a-tabs>
            </template>
            <!-- 内嵌table区域 end -->

            <template #imgSlot="{ text }">
              <div style="font-size: 12px; font-style: italic">
                <span v-if="!text">{{ $t('无图片') }}</span>
                <img v-else :src="getImgView(text)" alt style="max-width: 80px; height: 25px" />
              </div>
            </template>

            <template #fileSlot="{ text }">
              <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
              <a-button v-else ghost type="primary" icon="download" size="small" @click="downloadFile(text)">
                <span v-has="'admin:rukuDwLoad'">{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template #action="{ record }">
              <a-dropdown v-has="'admin:rukuPr'">
                <a class="ant-dropdown-link"> 打印 <a-icon type="down" /> </a>
                <template #overlay>
                  <a-menu>
                    <a-menu-item v-has="'admin:rukuPrRko'">
                      <a @click="printIm(record)">{{ $t('打印入库单') }}</a>
                    </a-menu-item>
                    <a-menu-item v-has="'admin:rukuPrRko1'">
                      <a @click="printIm1(record)">{{ $t('自定义入库单') }}</a>
                    </a-menu-item>
                    <a-menu-item v-has="'admin:rukuPrRko2'">
                      <a @click="printIm2(record)">{{ $t('自定义回执') }}</a>
                    </a-menu-item>
                    <a-menu-item v-has="'admin:rukuPrHz'">
                      <a @click="printImBack(record)">{{ $t('打印回执') }}</a>
                    </a-menu-item>
                    <a-menu-item v-has="'admin:rukuPrXb'">
                      <a @click="openList1(record, 'xh')">{{ $t('打印箱标') }}</a>
                    </a-menu-item>
                    <a-menu-item v-has="'admin:rukuPrTpb'">
                      <a @click="openList1(record, 'tp')">{{ $t('打印托盘标') }}</a>
                    </a-menu-item>
                  </a-menu>
                </template>
              </a-dropdown>
              <a-divider type="vertical" />
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <template v-if="record.status == '已完成' && !record.qrr">
                <a-divider type="vertical" v-has="'admin:querenshouhuo'" />
                <a-popconfirm title="确认收货吗?" @confirm="querenshouhuo(record.imNo)">
                  <a v-has="'admin:querenshouhuo'">{{ $t('确认收货') }}</a>
                </a-popconfirm>
              </template>
            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已取消') + '(' + statusTotal1.yqx + ')'" key="已取消">
          <e-table headingCode="BusiImList" ref="table" size="middle" bordered rowKey="id" class="j-table-force-nowrap"
            :loading="loading" :columns="columns" :dataSource="dataSource" :pagination="ipagination"
            :expanded-row-keys="expandedRowKeys" :row-selection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand" @change="handleTableChange">
            <!-- 内嵌table区域 begin    -->
            <!--  -->
            <template #expanded-row-render="{ record }">
              <a-tabs tab-position="top">
                <a-tab-pane :tab="$t('入库详细表')" key="busiImInfo" force-render>
                  <busi-im-info-sub-table :record="record" />
                </a-tab-pane>
                <a-tab-pane :tab="$t('箱标')" key="busiImBox" force-render>
                  <busi-im-box-sub-table :record="record" />
                </a-tab-pane>
              </a-tabs>
            </template>
            <!-- 内嵌table区域 end -->

            <template #htmlSlot="{ text }">
              <div v-html="text"></div>
            </template>

            <template #imgSlot="{ text }">
              <div style="font-size: 12px; font-style: italic">
                <span v-if="!text">{{ $t('无图片') }}</span>
                <img v-else :src="getImgView(text)" alt style="max-width: 80px; height: 25px" />
              </div>
            </template>

            <template #fileSlot="{ text }">
              <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
              <a-button v-else ghost type="primary" icon="download" size="small" @click="downloadFile(text)">
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template #action="{ record }">
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            </template>
          </e-table>
        </a-tab-pane>
      </a-tabs>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <BusiImGysForm ref="modalForm" @close="close()" @ok="modalFormOk" />
    <DataComparison ref="DataComparison" />
    <busi-im-modal1 ref="modalForm1" @close="close()" @ok="modalFormOk" />
    <busi-im-po-modal ref="modalForm2" @close="close()" @ok="modalFormOk" />
    <busi-im-yueku-modal ref="modalForm6" @close="close()" @ok="modalFormOk" />
    <busi-im-repair-modal ref="modalForm5" @close="close()" @ok="modalFormOk" />
    <busi-im-work-modal ref="modalForm3" @close="close()" @ok="modalFormOk" />
    <busi-im-modal4 ref="modalForm4" @close="close()" @ok="modalFormOk" />
    <print ref="print" />

    <!--提交申请表单-->
    <a-modal :title="$t('提交申请')" v-model:open="modalVisible" :mask-closable="false" :width="500" :footer="null">
      <div v-if="modalVisible">
        <a-form-item :label="$t('下一环节')" v-show="showAssign">
          <a-input v-model:value="form.title" disabled="disabled" />
        </a-form-item>
        <a-form-item :label="$t('选择审批人')" v-show="showAssign">
          <a-select style="width: 100%" v-model:value="form.assignees" mode="multiple" :placeholder="$t('请选择')"
            :allow-clear="true">
            <a-select-option v-for="(item, i) in assigneeList" :key="i" :value="item.username">
              {{ item.realname }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item :label="$t('下一审批人')" v-show="isGateway">
          <a-alert type="info" show-icon message="分支网关处不支持自定义选择下一审批人，将自动下发给所有可审批人。">,{{ $t('将发送给下一节点所有人') }}</a-alert>
        </a-form-item>
        <a-form-item :label="$t('优先级')" prop="priority">
          <a-select v-model:value="form.priority" :placeholder="$t('请选择')" :allow-clear="true" style="width: 100%">
            <a-select-option :value="0">{{ $t('普通') }}</a-select-option>
            <a-select-option :value="1">{{ $t('重要') }}</a-select-option>
            <a-select-option :value="2">{{ $t('紧急') }}</a-select-option>
          </a-select>
        </a-form-item>
        <div style="text-align: right">
          <a-button type="text" @click="modalVisible = false">{{ $t('取消') }}</a-button>
          <div style="display: inline-block; width: 20px"></div>
          <a-button type="primary" :disabled="submitLoading" @click="applySubmit">{{ $t('提交') }}</a-button>
        </div>
      </div>
    </a-modal>
    <!--提交申请表单-->
  </a-card>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import { ACCESS_TOKEN } from "@/store/mutation-types"
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiImGysForm from './modules/BusiImGysModal'
import DataComparison from './modules/DataComparison' // 数据比较弹窗
import BusiImModal1 from './modules/BusiImModal1'
import BusiImModal4 from './modules/BusiImModal4'
import BusiImPoModal from './modules/BusiImPoModal'
import BusiImYuekuModal from './modules/BusiImYuekuModal'
import BusiImWorkModal from './modules/BusiImWorkModal'
import BusiImRepairModal from './modules/BusiImRepairModal'
import BusiImInfoSubTable from './subTables/BusiImInfoSubTable'
import BusiImBoxSubTable from './subTables/BusiImBoxSubTable'
import print from '@/components/print/print'
import { getAction, postAction, getOperateList } from '@/api/manage'
import { filterObj } from '@/utils/util'

// 国际化
const { t } = useI18n()

// 路由
const route = useRoute()

// 组件引用
const modalForm = ref(null)
const DataComparison = ref(null)
const modalForm1 = ref(null)
const modalForm2 = ref(null)
const modalForm3 = ref(null)
const modalForm4 = ref(null)
const modalForm5 = ref(null)
const modalForm6 = ref(null)
const printRef = ref(null)
const superQueryModal = ref(null)
const table = ref(null)

// 响应式数据
const imgUrl = ref('')
const total5 = ref('0')
const total4 = ref('0')
const total6 = ref('0')
const queryParam = reactive({
  imNo: '',
  orderType: '',
  suplyCode: '',
  suplyName: '',
  cusNo: '',
  remark: ''
})

const dataSource = ref([])
const loading = ref(false)
const ipagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showTotal: (total) => `共 ${total} 条记录`,
  showSizeChanger: true,
  pageSizeOptions: ['10', '20', '30', '40', '50']
})

const isorter = reactive({})
const toggleSearchStatus = ref(false)
const selectedRowKeys = ref([])
const selectionRows = ref([])
const expandedRowKeys = ref([])
const superFieldList = ref([])
const processData = ref({})
const showAssign = ref(false)
const isGateway = ref(false)
const error = ref('')
const assigneeList = ref([])
const modalVisible = ref(false)
const submitLoading = ref(false)
const selectedMainId = ref('')
const imNo = ref('')
const lckey = ref('nrwc')
const imStatus = ref('未完成')
const statusTotal1 = reactive({})
const form = reactive({
  title: '',
  assignees: [],
  priority: 0,
  sendMessage: false,
  sendSms: false,
  sendEmail: false
})

// API地址
const url = {
  list: '/busi/busiIm/list',
  delete: '/busi/busiIm/delete',
  getStatusTotal: '/busi/busiIm/getStatusTotal',
  deleteBatch: '/busi/busiIm/deleteBatch',
  exportXlsUrl: '/busi/busiIm/exportXls',
  importExcelUrl: '/busi/busiIm/importExcel',
  getProcessDataList: '/activiti_process/listData',
  getFirstNode: '/actProcessIns/getFirstNodeTob',
  applyBusinessTob: '/actProcessIns/applyTob',
  getBusinessByTableIdAndName: '/actBusiness/getBusinessByTableIdAndName',
}

// 计算属性
const importExcelUrl = computed(() => {
  return `${window._CONFIG['domianURL']}${url.importExcelUrl}`
})

const tokenHeader = computed(() => {
  return {
    'X-Access-Token': localStorage.getItem(ACCESS_TOKEN)
  }
})

// 表头
const columns = [
  {
    title: '$t(操作)',
    dataIndex: 'action',
    fixed: 'left',
    slots: { customRender: 'action' },
  },
  {
    title: '预约单号',
    align: 'center',
    dataIndex: 'imNo',
  },
  {
    title: '预约类型',
    align: 'center',
    dataIndex: 'orderType_dictText',
  },
  {
    title: '$t(货物来源)',
    align: 'center',
    dataIndex: 'shPlace_dictText',
  },
  {
    title: '$t(供应商名称)',
    align: 'center',
    dataIndex: 'suplyName',
  },
  {
    title: '$t(供应商代码)',
    align: 'center',
    dataIndex: 'suplyCode',
  },
  {
    title: '$t(预计到货时间)',
    align: 'center',
    dataIndex: 'expectTime',
  },
  {
    title: '$t(实际到货时间)',
    align: 'center',
    dataIndex: 'actTime',
  },
  {
    title: '到货状态',
    align: 'center',
    dataIndex: 'status',
  },
  {
    title: '$t(优先级)',
    align: 'center',
    dataIndex: 'priority_dictText',
  },
  {
    title: '送货人姓名',
    align: 'center',
    dataIndex: 'driver',
  },
  {
    title: '送货人电话',
    align: 'center',
    dataIndex: 'driverTel',
  },
  {
    title: '$t(车牌号)',
    align: 'center',
    dataIndex: 'carNo',
  },
  {
    title: '$t(创建人)',
    align: 'center',
    dataIndex: 'createBy_dictText',
  },
  {
    title: '$t(创建日期)',
    align: 'center',
    dataIndex: 'createTime',
  },
  {
    title: '$t(附件)',
    align: 'center',
    dataIndex: 'fileId',
    slots: { customRender: 'fileSlot' },
  },
  {
    title: '$t(备注)',
    align: 'center',
    dataIndex: 'remark',
  },
]

// 获取图片URL
const getImgView = (text) => {
  return `${window._CONFIG['domianURL']}/sys/common/view/${text}`
}

// 下载文件
const downloadFile = (text) => {
  window.open(`${window._CONFIG['domianURL']}/sys/common/download/${text}`)
}

// 获取查询字段
const getQueryField = () => {
  return ''
}

// 获取查询参数
const getQueryParams = () => {
  const param = Object.assign({}, queryParam, isorter)
  param.field = getQueryField()
  param.pageNo = ipagination.current
  param.pageSize = ipagination.pageSize
  return filterObj(param)
}

// 加载数据
const loadData = (arg) => {
  statusTotal()
  if (!url.list) {
    message.error('请设置url.list属性!')
    return
  }
  //加载数据 若传入参数1则加载第一页的内容
  if (arg === 1) {
    ipagination.current = 1
  }
  const params = getQueryParams() //查询条件
  params.status = imStatus.value
  loading.value = true
  getAction(url.list, params).then((res) => {
    if (res.success) {
      //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
      dataSource.value = res.result.records || res.result
      if (imStatus.value == '未完成') {
        total4.value = res.result.total
      } else if (imStatus.value == '已完成') {
        total5.value = res.result.total
      } else if (imStatus.value == '已取消') {
        total6.value = res.result.total
      }
      if (res.result.total) {
        ipagination.total = res.result.total
      }
    }
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

// 搜索查询
const searchQuery = () => {
  ipagination.current = 1
  loadData()
}

// 重置查询
const searchReset = () => {
  Object.assign(queryParam, {
    imNo: '',
    orderType: '',
    suplyCode: '',
    suplyName: '',
    cusNo: '',
    remark: ''
  })
  if (route.query.orderType) {
    queryParam.orderType = route.query.orderType
  } else {
    queryParam.orderType = null
  }
  loadData(1)
}

// 切换搜索状态
const handleToggleSearch = () => {
  toggleSearchStatus.value = !toggleSearchStatus.value
}

// 处理表格变化
const handleTableChange = (pagination, filters, sorter) => {
  // 排序
  if (sorter.field) {
    isorter.field = sorter.field
    isorter.order = sorter.order
  } else {
    isorter.field = ''
    isorter.order = ''
  }
  ipagination.current = pagination.current
  ipagination.pageSize = pagination.pageSize
  loadData()
}

// 选择变化
const onSelectChange = (newSelectedRowKeys, newSelectionRows) => {
  selectedRowKeys.value = newSelectedRowKeys
  selectionRows.value = newSelectionRows
}

// 清空选择
const onClearSelected = () => {
  selectedRowKeys.value = []
  selectionRows.value = []
}

// 展开行处理
const handleExpand = (expanded, record) => {
  expandedRowKeys.value = []
  if (expanded === true) {
    expandedRowKeys.value.push(record.id)
  }
}

// 标签页变化
const tabChange = (active) => {
  imStatus.value = active
  loadData()
}

// 数据比较
const comparison = (e) => {
  DataComparison.value?.open(e)
}

// 获取状态统计
const statusTotal = () => {
  getAction(url.getStatusTotal).then((res) => {
    if (res.success) {
      statusTotal1.value = res.result
    }
  })
}

// 导出Excel
const handleExportXls1 = (type) => {
  if (type == '入库主表') {
    window.open(`${window._CONFIG['domianURL']}${url.exportXlsUrl}?${new URLSearchParams(getQueryParams()).toString()}`)
  } else if (type == '入库模板') {
    const exportUrl = `${window._CONFIG['domianURL']}/busi/busiIm/exportXls2`
    window.open(exportUrl)
  }
}

// 添加入库
const handleAdd = () => {
  modalForm.value?.add()
  modalForm.value?.title = t('新增')
  modalForm.value?.disableSubmit = false
  modalForm.value?.status = 0
}

// 编辑入库
const handleEdit = (record) => {
  modalForm.value?.edit(record)
  modalForm.value?.title = t('编辑')
  modalForm.value?.disableSubmit = false
  modalForm.value?.status = 1
}

// 查看详情
const handleDetail = (record) => {
  modalForm.value?.edit(record)
  modalForm.value?.title = t('详情')
  modalForm.value?.disableSubmit = true
  modalForm.value?.status = 2
}

// 关闭表单
const close = () => {
  loadData()
}

// 模态框确定
const modalFormOk = () => {
  loadData()
}

// 打开打印列表
const openList = (record) => {
  modalForm1.value?.list(record)
  modalForm1.value?.title = '打印'
  modalForm1.value?.disableSubmit = false
}

// 打开打印列表1
const openList1 = (record, type) => {
  modalForm4.value?.list(record, type)
  modalForm4.value?.title = '打印'
  modalForm4.value?.disableSubmit = false
}

// 打印入库单
const printIm = (record) => {
  printRef.value?.show('naru', record.imNo)
}

// 打印自定义入库单
const printIm1 = (record) => {
  const url = `${window._CONFIG['domianURL']}/jmreport/view/818344224361271296?dataId=${record.imNo}&token=${tokenHeader.value['X-Access-Token']}`
  window.open(url)
}

// 打印自定义回执
const printIm2 = (record) => {
  const url = `${window._CONFIG['domianURL']}/jmreport/view/818656809027620864?dataId=${record.imNo}&token=${tokenHeader.value['X-Access-Token']}`
  window.open(url)
}

// 打印回执
const printImBack = (record) => {
  printRef.value?.show('ruku', record.imNo)
}

// 取消预约
const quxiaoyuyue = (imNo) => {
  getAction(`/busi/busiTaskIm/updateTaskStatus`, {
    imNo: imNo,
  }).then((res) => {
    if (res.success) {
      imNo.value = ''
      loadData()
      message.success(res.message)
    } else {
      message.error(res.message)
    }
  })
}

// 确认收货
const querenshouhuo = (imNo) => {
  getAction(`/busi/busiIm/gysquerenshouhuo`, {
    imNo: imNo,
  }).then((res) => {
    if (res.success) {
      imNo.value = ''
      loadData()
      message.success(res.message)
    } else {
      message.error(res.message)
    }
  })
}

// 完成预约
const wanchengyuyue = (imNo) => {
  getAction(`/busi/busiTaskIm/fulfilIm`, {
    imNo: imNo,
  }).then((res) => {
    if (res.success) {
      imNo.value = ''
      message.success(res.message)
    } else {
      message.error(res.message)
    }
  })
}

// 获取采购订单
const getBuyOrder = () => {
  modalForm2.value?.list()
  modalForm2.value?.title = '采购订单'
  modalForm2.value?.disableSubmit = false
}

// 获取越库任务
const getYuekuTask = () => {
  modalForm6.value?.list()
  modalForm6.value?.title = '越库信息'
  modalForm6.value?.disableSubmit = false
}

// 返回返修
const returnRepair = (type) => {
  let type1
  if (type == '2') {
    modalForm5.value?.title = '良品返修入库'
    type1 = '2,4'
  } else if (type == '4') {
    modalForm5.value?.title = '不良品返修入库'
    type1 = '2,4'
  } else if (type == '9') {
    modalForm5.value?.title = '良品退货入库'
    type1 = '9,blpthck'
  } else if (type == 'blpthck') {
    modalForm5.value?.title = '不良品退货入库'
    type1 = '9,blpthck'
  }
  modalForm5.value?.list(type1)
  modalForm5.value?.disableSubmit = false
  modalForm5.value?.type = type
}

// 获取加工信息
const getWorkInfo = () => {
  modalForm3.value?.list()
  modalForm3.value?.title = '加工信息'
  modalForm3.value?.disableSubmit = false
}

// 高级查询
const handleSuperQuery = (params) => {
  searchQuery()
}

// 获取高级查询字段列表
const getSuperFieldList = () => {
  const fieldList = [
    { type: 'string', value: 'imNo', text: '收货计划单号', dictCode: '' },
    { type: 'string', value: 'orderType', text: '订单类型', dictCode: '' },
    { type: 'string', value: 'suplyCode', text: '供应商代码', dictCode: '' },
    { type: 'string', value: 'suplyName', text: '供应商名称', dictCode: '' },
    { type: 'string', value: 'cusNo', text: '采购订单', dictCode: '' },
    { type: 'string', value: 'platformCode', text: '月台编码', dictCode: '' },
    { type: 'int', value: 'isYuyue', text: '是否预约', dictCode: '' },
    { type: 'date', value: 'expectTime', text: '预计到货时间' },
    { type: 'date', value: 'actTime', text: '实际到货时间' },
    { type: 'string', value: 'driver', text: '司机姓名', dictCode: '' },
    { type: 'string', value: 'driverTel', text: '司机电话', dictCode: '' },
    { type: 'string', value: 'carNo', text: '车牌号', dictCode: '' },
    { type: 'int', value: 'isEmptyContainer', text: '是否盛具回空', dictCode: '' },
    { type: 'string', value: 'priority', text: '优先级', dictCode: '' },
    { type: 'string', value: 'fileId', text: '附件', dictCode: '' },
    { type: 'Text', value: 'remark', text: '备注', dictCode: '' }
  ]
  superFieldList.value = fieldList
}

// 应用提交
const apply = (v) => {
  imNo.value = v.imNo
  v.lckey = lckey.value
  getAction(url.getProcessDataList, { lckey: v.lckey, status: 1, roles: true }).then((res) => {
    if (res.success) {
      const result = res.result || []
      if (result.length > 0) {
        processData.value = result[0]
        if (!processData.value.id || processData.value.id == 'null') {
          message.error('流程定义为空')
          return
        }
        selectedMainId.value = v.id
        form.id = v.id
        form.procDefId = processData.value.id
        form.procDeTitle = processData.value.processName
        // 加载审批人
        getAction(url.getFirstNode, {
          procDefId: processData.value.id,
          tableId: v.id,
          tableName: processData.value.businessTable,
        }).then((res) => {
          if (res.success) {
            modalVisible.value = true
            if (res.result.type == 3 || res.result.type == 4) {
              isGateway.value = true
              form.firstGateway = true
              showAssign.value = false
              error.value = ''
              return
            }
            form.firstGateway = false
            isGateway.value = false
            if (res.result.users && res.result.users.length > 0) {
              error.value = ''
              assigneeList.value = res.result.users
              // 默认勾选
              const ids = []
              res.result.users.forEach((e) => {
                ids.push(e.username)
              })
              if (ids.length == 1) {
                form.assignees = ids
              }
              showAssign.value = true
              form.title = res.result.title
            } else {
              form.assignees = []
              showAssign.value = true
              form.title = ''
              error.value = '审批节点未分配候选审批人员，请联系管理员！'
            }
            if (error.value) {
              message.error(error.value)
            }
          } else {
            message.error(res.message)
          }
        })
      } else {
        message.warning('未找到可用流程')
      }
    } else {
      message.warning(res.message)
    }
  })
}

// 应用提交确认
const applySubmit = () => {
  error.value = ''
  if (showAssign.value && form.assignees.length < 1) {
    error.value = '请至少选择一个审批人'
    message.error(error.value)
    return
  }
  submitLoading.value = true
  const params = Object.assign({}, form)
  params.assignees = params.assignees.join(',')
  params.tableName = processData.value.businessTable
  params.tableId = selectedMainId.value
  params.lcKey = lckey.value
  // 加载流程数据
  getAction(url.applyBusinessTob, params)
    .then((res) => {
      if (res.success) {
        message.success(t('操作成功'))
        wanchengyuyue(imNo.value)
        loadData()
        modalVisible.value = false
      } else {
        message.error(res.message)
      }
    })
    .finally(() => {
      submitLoading.value = false
    })
}

// 初始化
onMounted(() => {
  loadData()
  getSuperFieldList()
  getOperateList('wms/busi/BusiImList').then((res) => {
    imgUrl.value = res
  })
  if (route.query.orderType) {
    queryParam.orderType = route.query.orderType
  } else {
    queryParam.orderType = null
  }
})

// 监听路由变化
watch(() => route.query.orderType, (newVal) => {
  if (newVal) {
    queryParam.orderType = newVal
    loadData(1)
  } else {
    queryParam.orderType = null
    loadData(1)
  }
})
</script>
<style lang="less">
@import '~@assets/less/common.less';
</style>
