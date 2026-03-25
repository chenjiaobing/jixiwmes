<template>
  <a-card class='j-inner-table-wrapper' :bordered='false'>
    <!-- 查询区域 begin -->
    <div class='table-page-search-wrapper'>
      <a-form layout='inline'>
        <a-row :gutter='24'>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('收货计划单号')">
              <a-input v-model='queryParam.imNo' :placeholder="$t('请输入收货计划单号')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('订单类型')">
              <a-input v-model='queryParam.orderType' :placeholder="$t('请输入订单类型')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('车牌号')">
              <a-input v-model='queryParam.carNo' :placeholder="$t('请输入车牌号')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('供应商代码')">
              <a-input v-model='queryParam.suplyCode' :placeholder="$t('请输入供应商代码')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('供应商名称')">
              <a-input v-model='queryParam.suplyName' :placeholder="$t('请输入供应商名称')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('仓库')">
              <a-input v-model='queryParam.whNo' :placeholder="$t('请输入仓库')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('理货状态')">
              <a-input v-model='queryParam.state' :placeholder="$t('请输入理货状态')" />
            </a-form-item>
          </a-col>
          <a-col :xl='3' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('状态')">
              <a-input v-model='queryParam.status' :placeholder="$t('请输入状态')" />
            </a-form-item>
          </a-col>
          <a-col :xl='3' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('创建人')">
              <a-input v-model='queryParam.createBy' :placeholder="$t('请输入')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('备注')">
              <a-input v-model='queryParam.cusNo' :placeholder="$t('请输入')" />
            </a-form-item>
          </a-col>
          <a-col :xl='10' :lg='14' :md='12' :sm='24'>
            <a-form-item :label="$t('创建日期')">
              <j-date
                :placeholder="$t('请选择开始日期')"
                class='query-group-cust'
                format='HH:mm:ss'
                v-model='queryParam.createTime_begin'
              ></j-date>
              <span class='query-group-split-cust'></span>
              <j-date
                :placeholder="$t('请选择结束日期')"
                class='query-group-cust'
                format='HH:mm:ss'
                v-model='queryParam.createTime_end'
              ></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl='10' :lg='14' :md='12' :sm='24'>
            <a-form-item :label="$t('实际到货时间')">
              <j-date
                :placeholder="$t('请选择开始日期')"
                class='query-group-cust'
                format='HH:mm:ss'
                v-model='queryParam.actTime_begin'
              ></j-date>
              <span class='query-group-split-cust'></span>
              <j-date
                :placeholder="$t('请选择结束日期')"
                class='query-group-cust'
                format='HH:mm:ss'
                v-model='queryParam.actTime_end'
              ></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl='10' :lg='14' :md='12' :sm='24'>
            <span class='table-page-search-submitButtons table-operator'>
              <a-button type='primary' icon='search' @click='searchQuery'>{{ $t('查询') }}</a-button>
              <a-button type='primary' icon='reload' @click='searchReset'>{{ $t('重置') }}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class='table-operator'>
      <a-button type='primary' v-has="'admin:rukuAdd'" icon='plus' @click='handleAdd'>{{ $t('新增') }}</a-button>
      <a-button type='primary' v-has="'admin:HL'" icon='hdd' @click='handleActNuRuAndNuRu'>{{ $t('确认到货') }}</a-button>
      <a-button type='primary' v-has="'admin:HL'" icon='inbox' @click='handleShangjia'>{{ $t('确认上架') }}</a-button>
      <a-button type='primary' v-has="'admin:HL'" icon='fork' @click='handleBackLMS'>{{ $t('上架反馈LMS') }}</a-button>
      <a-button type='primary' icon @click='hechengrukudan' :loading='loading1' v-has="'admin:rkHeBing'">{{ $t('合成入库单') }}</a-button>
      <a-button type='primary' v-has="'admin:rukuExp'" icon='download' @click="handleExportXls1('入库主表')">{{ $t('导出') }}</a-button>
      <a-button type='primary' v-has="'admin:rukuExp'" icon='download' @click="handleExportXls1('入库模板')">{{ $t('导出模板') }}</a-button>
      <a-upload
        name='file'
        :show-upload-list='false'
        :multiple='false'
        :headers='tokenHeader'
        :action='importExcelUrlall'
        @change='handleImportExcel'
      >
        <a-button type='primary' v-has="'admin:rukuImp'" icon='import'>{{ $t('只导入订单') }}</a-button>
      </a-upload>
      <a-upload
        name='file'
        :show-upload-list='false'
        :multiple='false'
        :headers='tokenHeader'
        :action='importExcelUrl'
        @change='handleImportExcel'
      >
        <a-button type='primary' v-has="'admin:rukuImp'" icon='import'>{{ $t('导入') }}</a-button>
      </a-upload>
    </div>
    <!-- 操作按钮区域 end -->

    <!-- table区域 begin -->
    <div>
      <a-alert type='info' show-icon style='margin-bottom: 16px'>
        <template #message>
          <span>{{ $t('已选择') }}</span>
          <a style='font-weight: 600; padding: 0 4px'>{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style='margin-left: 24px' @click='onClearSelected' v-has="'admin:rukuClear'">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <a-tabs @change='tabChange' default-active-key='未完成'>
        <a-tab-pane :tab="$t('未完成') + '(' + statusTotal1.wwc + ')" key='未完成'>
          <e-table
            heading-code='LwBusiImList'
            ref='tableRef'
            size='middle'
            bordered
            row-key='id'
            class='j-table-force-nowrap'
            :loading='loading'
            :columns='columns'
            :data-source='dataSource'
            :pagination='ipagination'
            :expanded-row-keys='expandedRowKeys'
            :row-selection='{ selectedRowKeys, onChange: onSelectChange }'
            @expand='handleExpand'
            @change='handleTableChange'
          >
            <!-- 内嵌table区域 begin -->
            <template #expanded-row-render="{ record }">
              <a-tabs tab-position='top'>
                <a-tab-pane :tab="$t('入库详细表')" key='busiImInfo' force-render>
                  <busi-im-info-sub-table :record='record' />
                </a-tab-pane>
                <a-tab-pane :tab="$t('箱标')" key='busiImBox' force-render>
                  <busi-im-box-sub-table :record='record' />
                </a-tab-pane>
              </a-tabs>
            </template>
            <!-- 内嵌table区域 end -->

            <template #html-slot="{ text }">
              <div v-html='text'></div>
            </template>

            <template #img-slot="{ text }">
              <div style='font-size: 12px; font-style: italic'>
                <span v-if='!text'>{{ $t('无图片') }}</span>
                <img v-else :src='getImgView(text)' alt style='max-width: 80px; height: 25px' />
              </div>
            </template>

            <template #file-slot="{ text }">
              <span v-if='!text' style='font-size: 12px; font-style: italic'>{{ $t('无文件') }}</span>
              <a-button v-else ghost type='primary' icon='download' size='small' @click='downloadFile(text)'>
                <span v-has="'admin:rukuDwLoad'">{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template #action="{ record }">
              <template v-if="record.status == '已入厂' || record.status == '在途' || record.status == '未完成'">
                <a-popconfirm :title="$t('确定完成收货?')" @confirm='() => apply(record)'>
                  <a v-has="'admin:rukuCoRe'">{{ $t('完成收货') }}</a>
                </a-popconfirm>
                <a-divider type='vertical' v-has="'admin:rukuCoRe'" />
              </template>
              <template v-if="record.status == '未完成'">
                <a-popconfirm :title="$t('确定关闭入库订单吗?')" @confirm='() => closeIm(record)'>
                  <a v-has="'admin:Hl'">{{ $t('关闭') }}</a>
                </a-popconfirm>
                <a-divider type='vertical' v-has="'admin:Hl'" />
              </template>
              <a-dropdown>
                <a class='ant-dropdown-link' v-has="'admin:rukuPr'">
                  {{ $t('打印') }}
                  <a-icon type='down' v-has="'admin:rukuPr'" />
                </a>
                <template #overlay>
                  <a-menu>
                    <a-menu-item>
                      <a @click='printIm(record)' v-has="'admin:rukuPrRko'">{{ $t('打印入库单') }}</a>
                    </a-menu-item>
                    <a-menu-item>
                      <a @click='printIm3(record)' v-has="'admin:rukuPrRko'">{{ $t('打印收货单') }}</a>
                    </a-menu-item>
                    <a-menu-item>
                      <a @click='printIm1(record)' v-has="'admin:rukuPrRko1'">{{ $t('自定义入库单') }}</a>
                    </a-menu-item>
                    <a-menu-item>
                      <a @click='printIm2(record)' v-has="'admin:rukuPrRko2'">{{ $t('自定义回执') }}</a>
                    </a-menu-item>
                    <a-menu-item>
                      <a @click='printImBack(record)' v-has="'admin:rukuPrHz'">{{ $t('打印回执') }}</a>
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
              <a-divider type='vertical' v-has="'admin:rukuPr'" />
              <a @click='generateBox(record.imNo)' v-has="'admin:rukuCoRe'">{{ $t('箱码') }}</a>
              <a-divider type='vertical' v-has="'admin:rukuPr'" />
              <a-popconfirm :title="$t('确定编辑?')" @confirm='() => handleEdit(record)'>
                <a v-has="'admin:rukuEdit'">{{ $t('编辑') }}</a>
              </a-popconfirm>
              <a-divider type='vertical' v-has="'admin:rukuEdit'" />
              <a-popconfirm v-if="record.orderType == 'CGRK' || record.orderType == 'DBRK'" :title="$t('确定调度?')" @confirm='() => handleEditDispatch(record)'>
                <a v-has="'admin:hl'">{{ $t('调度') }}</a>
              </a-popconfirm>
              <a-divider v-if="record.orderType == 'CGRK' || record.orderType == 'DBRK'" type='vertical' v-has="'admin:hl'" />
              <a @click='handleDetail(record)'>{{ $t('详情') }}</a>
              <template v-if="record.status !== '已入厂' && record.status !== '已离厂' && record.status !== '已完成'">
                <a-divider type='vertical' v-has="'admin:rukuCyy'" />
                <a-popconfirm title='确定取消预约吗?' @confirm='() => quxiaoyuyue(record.imNo)'>
                  <a v-has="'admin:rukuCyy'">{{ $t('取消预约') }}</a>
                </a-popconfirm>
              </template>
            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已完成') + '(' + statusTotal1.ywc + ')" key='已完成'>
          <e-table
            heading-code='LwBusiImList'
            ref='tableRef'
            size='middle'
            bordered
            row-key='id'
            class='j-table-force-nowrap'
            :loading='loading'
            :columns='columns'
            :data-source='dataSource'
            :pagination='ipagination'
            :expanded-row-keys='expandedRowKeys'
            :row-selection='{ selectedRowKeys, onChange: onSelectChange }'
            @expand='handleExpand'
            @change='handleTableChange'
          >
            <!-- 内嵌table区域 begin -->
            <template #expanded-row-render="{ record }">
              <a-tabs tab-position='top' class='infoTabsTable'>
                <a-tab-pane :tab="$t('入库详细表')" key='busiImInfo' force-render>
                  <busi-im-info-sub-table :record='record' />
                </a-tab-pane>
                <a-tab-pane :tab="$t('箱标')" key='busiImBox' force-render>
                  <busi-im-box-sub-table :record='record' />
                </a-tab-pane>
              </a-tabs>
            </template>
            <!-- 内嵌table区域 end -->

            <template #img-slot="{ text }">
              <div style='font-size: 12px; font-style: italic'>
                <span v-if='!text'>{{ $t('无图片') }}</span>
                <img v-else :src='getImgView(text)' alt style='max-width: 80px; height: 25px' />
              </div>
            </template>

            <template #file-slot="{ text }">
              <span v-if='!text' style='font-size: 12px; font-style: italic'>{{ $t('无文件') }}</span>
              <a-button v-else ghost type='primary' icon='download' size='small' @click='downloadFile(text)'>
                <span v-has="'admin:rukuDwLoad'">{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template #action="{ record }">
              <a-dropdown v-has="'admin:rukuPr'">
                <a class='ant-dropdown-link'>
                  {{ $t('打印') }}
                  <a-icon type='down' />
                </a>
                <template #overlay>
                  <a-menu>
                    <a-menu-item v-has="'admin:rukuPrRko'">
                      <a @click='printIm(record)'>{{ $t('打印入库单') }}</a>
                    </a-menu-item>
                    <a-menu-item v-has="'admin:rukuPrRko'">
                      <a @click='printIm3(record)'>{{ $t('打印收货单') }}</a>
                    </a-menu-item>
                    <a-menu-item v-has="'admin:rukuPrRko1'">
                      <a @click='printIm1(record)'>{{ $t('自定义入库单') }}</a>
                    </a-menu-item>
                    <a-menu-item v-has="'admin:rukuPrRko2'">
                      <a @click='printIm2(record)'>{{ $t('自定义回执') }}</a>
                    </a-menu-item>
                    <a-menu-item v-has="'admin:rukuPrHz'">
                      <a @click='printImBack(record)'>{{ $t('打印回执') }}</a>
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
              <a-divider type='vertical' />
              <a @click='handleDetail(record)'>{{ $t('详情') }}</a>
              <template v-if="record.status == '已完成' && !record.qrr">
                <a-divider type='vertical' v-has="'admin:querenshouhuo'" />
                <a-popconfirm title='确认收货吗?' @confirm='() => querenshouhuo(record.imNo)'>
                  <a v-has="'admin:querenshouhuo'">{{ $t('确认收货') }}</a>
                </a-popconfirm>
              </template>
            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已取消') + '(' + statusTotal1.yqx + ')" key='已取消'>
          <e-table
            heading-code='LwBusiImList'
            ref='tableRef'
            size='middle'
            bordered
            row-key='id'
            class='j-table-force-nowrap'
            :loading='loading'
            :columns='columns'
            :data-source='dataSource'
            :pagination='ipagination'
            :expanded-row-keys='expandedRowKeys'
            :row-selection='{ selectedRowKeys, onChange: onSelectChange }'
            @expand='handleExpand'
            @change='handleTableChange'
          >
            <!-- 内嵌table区域 begin -->
            <template #expanded-row-render="{ record }">
              <a-tabs tab-position='top'>
                <a-tab-pane :tab="$t('入库详细表')" key='busiImInfo' force-render>
                  <busi-im-info-sub-table :record='record' />
                </a-tab-pane>
                <a-tab-pane :tab="$t('箱标')" key='busiImBox' force-render>
                  <busi-im-box-sub-table :record='record' />
                </a-tab-pane>
              </a-tabs>
            </template>
            <!-- 内嵌table区域 end -->

            <template #html-slot="{ text }">
              <div v-html='text'></div>
            </template>

            <template #img-slot="{ text }">
              <div style='font-size: 12px; font-style: italic'>
                <span v-if='!text'>{{ $t('无图片') }}</span>
                <img v-else :src='getImgView(text)' alt style='max-width: 80px; height: 25px' />
              </div>
            </template>

            <template #file-slot="{ text }">
              <span v-if='!text' style='font-size: 12px; font-style: italic'>{{ $t('无文件') }}</span>
              <a-button v-else ghost type='primary' icon='download' size='small' @click='downloadFile(text)'>
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template #action="{ record }">
              <a @click='handleDetail(record)'>{{ $t('详情') }}</a>
            </template>
          </e-table>
        </a-tab-pane>
      </a-tabs>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <BusiImGysForm ref='modalFormRef' @close='close' @ok='modalFormOk' />
    <DataComparison ref='DataComparisonRef' />
    <busi-im-modal1 ref='modalForm1Ref' @close='close' @ok='modalFormOk' />
    <busi-im-po-modal ref='modalForm2Ref' @close='close' @ok='modalFormOk' />
    <busi-im-yueku-modal ref='modalForm6Ref' @close='close' @ok='modalFormOk' />
    <busi-im-repair-modal ref='modalForm5Ref' @close='close' @ok='modalFormOk' />
    <busi-im-work-modal ref='modalForm3Ref' @close='close' @ok='modalFormOk' />
    <busi-im-modal4 ref='modalForm4Ref' @close='close' @ok='modalFormOk' />
    <print ref='printRef' />
    <printSHD ref='printshdRef' />

    <!--提交申请表单-->
    <a-modal :title="$t('提交申请')" v-model:visible='modalVisible' :mask-closable='false' :width='500' :footer='null'>
      <div v-if='modalVisible'>
        <a-form-item :label="$t('下一环节')" v-show='showAssign'>
          <a-input v-model='form.title' disabled='disabled' />
        </a-form-item>
        <a-form-item :label="$t('选择审批人')" v-show='showAssign'>
          <a-select
            style='width: 100%'
            v-model='form.assignees'
            mode='multiple'
            :placeholder="$t('请选择')"
            :allow-clear='true'
          >
            <a-select-option v-for='(item, i) in assigneeList' :key='i' :value='item.username'>
              {{ item.realname }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item :label="$t('选择审批人')" v-show='showAssign'>
          <a-select
            style='width: 100%'
            v-model='form.assignees'
            mode='multiple'
            :placeholder="$t('请选择')"
            :allow-clear='true'
          >
            <a-select-option v-for='(item, i) in assigneeList' :key='i' :value='item.username'>
              {{ item.realname }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item :label="$t('优先级')" prop='priority'>
          <a-select v-model='form.priority' :placeholder="$t('请选择')" :allow-clear='true' style='width: 100%'>
            <a-select-option :value='0'>{{ $t('普通') }}</a-select-option>
            <a-select-option :value='1'>{{ $t('重要') }}</a-select-option>
            <a-select-option :value='2'>{{ $t('紧急') }}</a-select-option>
          </a-select>
        </a-form-item>
        <div slot='footer'>
          <a-button type='text' @click='modalVisible = false'>{{ $t('取消') }}</a-button>
          <div style='display: inline-block; width: 20px'></div>
          <a-button type='primary' :disabled='submitLoading' @click='applySubmit'>{{ $t('提交') }}</a-button>
        </div>
      </div>
    </a-modal>
    <!--提交申请表单-->
  </a-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ACCESS_TOKEN } from '@/store/mutation-types'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiImGysForm from './modules/BusiImGysModal'
import DataComparison from './modules/DataComparison' // 数据比较弹窗
import BusiImModal1 from './modules/BusiImModal1'
import BusiImModal4 from './modules/BusiImModal4'
import BusiImPoModal from './modules/BusiImPoModal'
import BusiImYuekuModal from './modules/BusiImYuekuModal'
import BusiImWorkModal from './modules/BusiImWorkModal'
import printSHD from './modules/printSHD'
import BusiImRepairModal from './modules/BusiImRepairModal'
import BusiImInfoSubTable from './subTables/BusiImInfoSubTable'
import BusiImBoxSubTable from './subTables/BusiImBoxSubTable'
import '@/assets/less/TableExpand.less'
import print from '@/components/print/print'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'

// 使用mixin
const {
  dataSource, ipagination, loading, selectedRowKeys, queryParam, toggleSearchStatus,
  tokenHeader, tableRef, modalFormRef, superQueryModalRef,
  searchQuery, searchReset, handleToggleSearch, handleAdd, handleEdit,
  handleDelete, handleDetail, handleExportXls, handleImportExcel,
  modalFormOk, handleSuperQuery, batchDel, onClearSelected,
  onSelectChange, handleTableChange, getImgView, downloadFile,
  selectionRows, loadData
} = JeecgListMixin()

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
const printshdRef = ref(null)

// 响应式数据
const loading1 = ref(false)
const expandedRowKeys = ref([])
const superFieldList = ref([])
const statusTotal1 = ref({})
const imStatus = ref('未完成')
const total4 = ref('0')
const total5 = ref('0')
const total6 = ref('0')
const modalVisible = ref(false)
const submitLoading = ref(false)
const showAssign = ref(false)
const isGateway = ref(false)
const error = ref('')
const assigneeList = ref([])
const selectedMainId = ref('')
const imNo = ref('')
const lckey = ref('nrwc')

const form = ref({
  id: '',
  procDefId: '',
  procDeTitle: '',
  firstGateway: false,
  assignees: [],
  title: '',
  priority: ''
})

// 计算属性
const importExcelUrl = computed(() => {
  return window._CONFIG['domianURL'] + '/busi/busiIm/importExcel'
})

const importExcelUrlall = computed(() => {
  return window._CONFIG['domianURL'] + '/busi/busiIm/importExcelUrlall'
})

// 表头配置
const columns = ref([
  {
    title: $t('操作'),
    dataIndex: 'action',
    align: 'center',
    fixed: "left",
    width: 176,
    slots: { customRender: 'action' }
  },
  {
    title: $t('仓库'),
    align: 'center',
    dataIndex: 'whNo'
  },
  {
    title: $t('收货计划单号'),
    align: 'center',
    dataIndex: 'imNo'
  },
  {
    title: $t('理货状态'),
    align: 'center',
    dataIndex: 'state'
  },
  {
    title: $t('oms单号'),
    align: 'center',
    dataIndex: 'omsOrderid'
  },
  {
    title: $t('订单类型'),
    align: 'center',
    dataIndex: 'orderType_dictText'
  },
  {
    title: $t('货物来源'),
    align: 'center',
    dataIndex: 'shPlace_dictText'
  },
  {
    title: $t('供应商代码'),
    align: 'center',
    dataIndex: 'suplyCode'
  },
  {
    title: $t('供应商名称'),
    align: 'center',
    dataIndex: 'suplyName'
  },
  {
    title: $t('预计到货时间'),
    align: 'center',
    dataIndex: 'expectTime'
  },
  {
    title: $t('状态'),
    align: 'center',
    dataIndex: 'status'
  },
  {
    title: $t('是否已调度'),
    align: 'center',
    dataIndex: 'isInTaskIm'
  },
  {
    title: $t('是否预约'),
    align: 'center',
    dataIndex: 'isYuyue_dictText'
  },
  {
    title: $t('实际到货时间'),
    align: 'center',
    dataIndex: 'actTime'
  },
  {
    title: $t('司机姓名'),
    align: 'center',
    dataIndex: 'driver'
  },
  {
    title: $t('司机电话'),
    align: 'center',
    dataIndex: 'driverTel'
  },
  {
    title: $t('车牌号'),
    align: 'center',
    dataIndex: 'carNo'
  },
  {
    title: $t('优先级'),
    align: 'center',
    dataIndex: 'priority_dictText'
  },
  {
    title: $t('创建人'),
    align: 'center',
    dataIndex: 'createBy_dictText'
  },
  {
    title: $t('创建日期'),
    align: 'center',
    dataIndex: 'createTime'
  },
  {
    title: $t('附件'),
    align: 'center',
    dataIndex: 'fileId',
    slots: { customRender: 'fileSlot' }
  },
  {
    title: $t('备注'),
    align: 'center',
    dataIndex: 'remark'
  }
])

// URL配置
const url = {
  list: '/busi/busiIm/list',
  delete: '/busi/busiIm/delete',
  getStatusTotal: '/busi/busiIm/getStatusTotal',
  deleteBatch: '/busi/busiIm/deleteBatch',
  exportXlsUrl: '/busi/busiIm/exportXls',
  importExcelUrl: '/busi/busiIm/importExcel',
  importExcelUrlall: '/busi/busiIm/importExcelUrlall',
  getProcessDataList: '/activiti_process/listData',
  getFirstNode: '/actProcessIns/getFirstNodeTob',
  applyBusinessTob: '/actProcessIns/applyTob',
  getBusinessByTableIdAndName: '/actBusiness/getBusinessByTableIdAndName',
  list2: '/busi/busiIm/queryBusiImInfoByMainId2',
  actNuRuAndNuRu: '/Hl/Hlcallinginterface/actNuRuAndNuRu',
  shangjia: '/Hl/Hlcallinginterface/shangjia',
  uploadStoreInLineBody: '/cqwz/receive/uploadStoreInLineBody',
  closeIm: '/busi/busiIm/closeIm',
  postHeCheng: '/busi/busiIm/postHeCheng'
}

// 方法定义
const hechengrukudan = () => {
  if (!selectionRows.value || selectionRows.value.length == 0) {
    console.warn($t('请至少选择一条数据'))
    return
  }
  
  for (let i = 0; i < selectionRows.value.length; i++) {
    const element = selectionRows.value[i]
    if (element.state == '已到仓') {
      console.warn($t('选中订单中已有订单已入库，暂无法合成'))
      return
    }
  }
  
  let Ids = []
  selectionRows.value.forEach((item) => {
    let choseId = {
      id: item.imNo
    }
    Ids.push(choseId)
  })
  
  loading1.value = true
  postAction(url.postHeCheng, { list01: Ids }).then((res) => {
    loading1.value = false
    if (res.success) {
      console.success(res.message)
      loadData()
      onClearSelected()
    } else {
      console.error(res.message)
    }
  })
}

const closeIm = (v) => {
  let imNo = v.imNo
  postAction(url.closeIm, v).then((res) => {
    if (res.success) {
      loadData()
      console.success(res.message)
    } else {
      console.warning(res.message)
    }
  })
}

const handleBackLMS = () => {
  if (!selectionRows.value || selectionRows.value.length == 0) {
    console.warn($t('请至少选择一条数据'))
    return
  }
  if (selectionRows.value.length > 1) {
    console.warn($t('反馈请选择一条数据'))
    return
  }
  
  loading1.value = true
  postAction(url.uploadStoreInLineBody, selectionRows.value).then((res) => {
    loading1.value = false
    if (res.success) {
      console.success(res.message)
      loadData()
      onClearSelected()
    } else {
      console.error(res.message)
    }
  })
}

const handleActNuRuAndNuRu = () => {
  if (!selectionRows.value || selectionRows.value.length == 0) {
    console.warn($t('请至少选择一条数据'))
    return
  }
  
  loading1.value = true
  postAction(url.actNuRuAndNuRu, selectionRows.value).then((res) => {
    loading1.value = false
    if (res.success) {
      console.success(res.message)
      loadData()
      onClearSelected()
    } else {
      console.error(res.message)
    }
  })
}

const handleShangjia = () => {
  if (!selectionRows.value || selectionRows.value.length == 0) {
    console.warn($t('请至少选择一条数据'))
    return
  }
  
  loading1.value = true
  postAction(url.shangjia, selectionRows.value).then((res) => {
    loading1.value = false
    if (res.success) {
      console.success(res.message)
      loadData()
      onClearSelected()
    } else {
      console.error(res.message)
    }
  })
}

const comparison = (e) => {
  DataComparison.value.open(e)
}

const statusTotal = () => {
  getAction(url.getStatusTotal, {
    // orderType:'naru'
  }).then((res) => {
    if (res.success) {
      statusTotal1.value.ywc = res.result.ywc || res.result.YWC
      statusTotal1.value.wwc = res.result.wwc || res.result.WWC
      statusTotal1.value.yqx = res.result.yqx || res.result.YQX
    }
  })
}

const handleExportXls1 = (type) => {
  if (type == '入库主表') {
    url.exportXlsUrl = '/busi/busiIm/exportXls'
    handleExportXls(type)
  } else if (type == '入库模板') {
    url.exportXlsUrl = '/busi/busiIm/exportXls2'
    selectedRowKeys.value.push('-1')
    handleExportXls(type)
    onClearSelected()
  }
}

const close = () => {
  loadData()
}

const openList1 = (record, type) => {
  modalForm4.value.list(record, type)
  modalForm4.value.title = '打印'
  modalForm4.value.disableSubmit = false
}

const tabChange = (active) => {
  imStatus.value = active
  loadData()
}

const handleEditDispatch = (record) => {
  modalForm.value.edit(record)
  modalForm.value.title = $t('调度')
  modalForm.value.disableSubmit = false
  modalForm.value.status = 1
}

const generateBox = (v) => {
  window.location.href = '#/lwwms/box/LwBusiImBoxList?linkNo=' + v
}

const printIm = (record) => {
  printRef.value.show('naru', record.imNo)
}

const printIm3 = (record) => {
  var params = {
    imNo: record.imNo
  }
  getAction(url.list2, params).then(res => {
    if (res.success) {
      let datas = res.result.records || res.result
      printshdRef.value.show(datas)
    }
    if (res.code === 510) {
      console.warn(res.message)
    }
  })
}

const printIm1 = (record) => {
  let token = localStorage.getItem(ACCESS_TOKEN)
  let url = window._CONFIG['domianURL'] + '/jmreport/view/818344224361271296?dataId=' + record.imNo + '&token=' + token
  window.open(url)
}

const printIm2 = (record) => {
  let token = localStorage.getItem(ACCESS_TOKEN)
  let url = window._CONFIG['domianURL'] + '/jmreport/view/818656809027620864?dataId=' + record.imNo + '&token=' + token
  window.open(url)
}

const printImBack = (record) => {
  printRef.value.show('ruku', record.imNo)
}

const quxiaoyuyue = (imNo) => {
  getAction(`/busi/busiTaskIm/updateTaskStatus`, {
    imNo: imNo
  }).then((res) => {
    if (res.success) {
      loadData()
      console.success(res.message)
    } else {
      console.error(res.message)
    }
  })
}

const querenshouhuo = (imNo) => {
  getAction(`/busi/busiIm/gysquerenshouhuo`, {
    imNo: imNo
  }).then((res) => {
    if (res.success) {
      loadData()
      console.success(res.message)
    } else {
      console.error(res.message)
    }
  })
}

const apply = (v) => {
  let imNo = v.imNo
  v.lckey = lckey.value
  getAction(url.getProcessDataList, { lckey: v.lckey, status: 1, roles: true }).then((res) => {
    if (res.success) {
      let result = res.result || []
      if (result.length > 0) {
        let processData = result[0]
        if (!processData.id || processData.id == 'null') {
          console.error('流程定义为空')
          return
        }
        let selectedMainId = v.id
        form.value.id = v.id
        form.value.procDefId = processData.id
        form.value.procDeTitle = processData.processName
        
        // 加载审批人
        getAction(url.getFirstNode, {
          procDefId: processData.id,
          tableId: v.id,
          tableName: processData.businessTable
        }).then((res) => {
          if (res.success) {
            modalVisible.value = true
            if (res.result.type == 3 || res.result.type == 4) {
              isGateway.value = true
              form.value.firstGateway = true
              showAssign.value = false
              error.value = ''
              return
            }
            form.value.firstGateway = false
            isGateway.value = false
            if (res.result.users && res.result.users.length > 0) {
              error.value = ''
              assigneeList.value = res.result.users
              // 默认勾选
              let ids = []
              res.result.users.forEach((e) => {
                ids.push(e.username)
              })
              if (ids.length == 1) {
                form.value.assignees = ids
              }
              showAssign.value = true
              form.value.title = res.result.title
            } else {
              form.value.assignees = []
              showAssign.value = true
              form.value.title = ''
              error.value = '审批节点未分配候选审批人员，请联系管理员！'
            }
            if (error.value) {
              console.error(error.value)
            }
          } else {
            console.error(res.message)
          }
        })
      } else {
        console.warning('未找到可用流程')
      }
    } else {
      console.warning(res.message)
    }
  })
}

const applySubmit = () => {
  error.value = ''
  if (showAssign.value && form.value.assignees.length < 1) {
    error.value = '请至少选择一个审批人'
    console.error(error.value)
    return
  }
  
  submitLoading.value = true
  let params = { ...form.value }
  params.assignees = params.assignees.join(',')
  params.tableName = params.procDeTitle
  params.tableId = params.id
  params.lcKey = lckey.value
  
  getAction(url.applyBusinessTob, params)
    .then((res) => {
      submitLoading.value = false
      if (res.success) {
        console.success($t('操作成功'))
        loadData()
        modalVisible.value = false
      } else {
        console.error(res.message)
      }
    })
    .finally(() => {
      submitLoading.value = false
    })
}

const handleExpand = (expanded, record) => {
  expandedRowKeys.value = []
  if (expanded === true) {
    expandedRowKeys.value.push(record.id)
  }
}

const getSuperFieldList = () => {
  let fieldList = []
  fieldList.push({ type: 'string', value: 'imNo', text: '收货计划单号', dictCode: '' })
  fieldList.push({ type: 'string', value: 'orderType', text: '订单类型', dictCode: '' })
  fieldList.push({ type: 'string', value: 'suplyCode', text: '供应商代码', dictCode: '' })
  fieldList.push({ type: 'string', value: 'suplyName', text: '供应商名称', dictCode: '' })
  fieldList.push({ type: 'string', value: 'cusNo', text: '采购订单', dictCode: '' })
  fieldList.push({ type: 'string', value: 'platformCode', text: '月台编码', dictCode: '' })
  fieldList.push({ type: 'int', value: 'isYuyue', text: '是否预约', dictCode: '' })
  fieldList.push({ type: 'date', value: 'expectTime', text: '预计到货时间' })
  fieldList.push({ type: 'date', value: 'actTime', text: '实际到货时间' })
  fieldList.push({ type: 'string', value: 'driver', text: '司机姓名', dictCode: '' })
  fieldList.push({ type: 'string', value: 'driverTel', text: '司机电话', dictCode: '' })
  fieldList.push({ type: 'string', value: 'carNo', text: '车牌号', dictCode: '' })
  fieldList.push({ type: 'int', value: 'isEmptyContainer', text: '是否盛具回空', dictCode: '' })
  fieldList.push({ type: 'string', value: 'priority', text: '优先级', dictCode: '' })
  fieldList.push({ type: 'string', value: 'fileId', text: '附件', dictCode: '' })
  fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
  superFieldList.value = fieldList
}

// 生命周期
onMounted(() => {
  loadData()
  getSuperFieldList()
})
</script>
<style lang='less' scoped>
@import '~@assets/less/common.less';
</style>