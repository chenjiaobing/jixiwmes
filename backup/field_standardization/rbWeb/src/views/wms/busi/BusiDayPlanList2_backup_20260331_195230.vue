<template>
  <a-card :bordered="false">
    <!-- <OperateGuidance :wfUrl="imgUrl"></OperateGuidance> -->
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('交易单号')">
              <a-input :placeholder="$t('请输入交易单号')" v-model="params2.orderCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('配送单号')">
              <a-input :placeholder="$t('请输入配送单号')" v-model="params2.transferCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('外部单号')">
              <a-input :placeholder="$t('请输入外部单号')" v-model="params2.warehouseCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物流订单')">
              <a-input :placeholder="$t('请输入物流订单')" v-model="params2.billCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.supCusCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('交易创建时间')">
              <a-input :placeholder="$t('请输入交易创建时间')" v-model="params2.registerDate"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('销售平台')">
              <a-input :placeholder="$t('请输入销售平台')" v-model="params2.platformName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('订单状态')">
              <a-input :placeholder="$t('请输入订单状态')" v-model="queryParam.status"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('货品ID')">
              <a-input :placeholder="$t('请输入货品ID')" v-model="queryParam.partCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料条码')">
              <a-input :placeholder="$t('请输入物料条码')" v-model="params2.barCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('店铺名称')">
              <a-input :placeholder="$t('请输入店铺名称')" v-model="params2.shopsName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('订单类型')">
              <a-input :placeholder="$t('请输入订单类型')" v-model="queryParam.typeoforder"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('发货仓')">
              <a-input :placeholder="$t('请输入发货仓')" v-model="params2.sendSite"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('收货人电话')">
              <a-input :placeholder="$t('请输入收货人电话')" v-model="params2.acceptManPhone"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-button type="primary" @click="searchQuery" icon="search" tyle="margin-bottom:10px">{{
              $t('查询')
            }}</a-button>
            <a-button type="primary" @click="searchReset1" icon="reload" style="margin-left: 8px; margin-bottom: 10px">{{
              $t('重置')
            }}</a-button>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <!-- <a-button @click="generateOm" :loading="loading1" type="primary"
      v-has="'admin:rjhMerGene'"
      icon="plus">{{$t('合并生成出库单')}}</a-button> -->
      <a-button @click="generateOm2" type="primary" v-has="'admin:rjhMerGene2'" icon="plus" :disabled="PD01 && PD02 && selectedRowKeys.length <= 0">{{
        $t('生成波次')
      }}</a-button>

      <a-button @click="generateOm3" type="primary" v-has="'admin:rjhMerGene2'" icon="plus" :disabled="PD01 && PD02 && selectedRowKeys.length <= 0">{{
        $t('创建并生成波次')
      }}</a-button>

      <!-- <a-button @click="handleAdd" v-has="'admin:rjhAdd'" type="primary" icon="plus">{{ $t('新增') }}</a-button> -->
      <a-button type="primary" v-has="'admin:rjhExp'" icon="download" @click="handleExportXls('日计划')">{{
        $t('导出')
      }}</a-button>
      <!-- <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import" v-has="'admin:rjhImp'">{{ $t('导入') }}</a-button>
      </a-upload> -->
      <!-- 高级查询区域 -->

      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>-->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
        >{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:rjhClear'">{{ $t('清空') }}</a>
      </div>

      <a-tabs @change="tabChange" defaultActiveKey="未生成">
        <a-tab-pane :tab="$t('未生成') + '(' + statusTotal1.wsc + ')'" key="未生成">
          <e-table headingCode="BusiDayPlanList2"
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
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
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:rjhDwLoad'"
                >{{ $t('下载') }}</a-button
              >
            </template>

            <span slot="action" slot-scope="text, record">
              <a @click="handleDetail1(record)">{{ $t('详情1') }}</a>
              <!-- <a-divider type="vertical" v-has="'admin:ckPrCko'" />
              <a @click="cancelPlan(record)" v-has="'admin:rjhCp'">{{ $t('取消计划') }}</a>
              <a-divider type="vertical" />
              <a @click="getFlInfo(record)">{{ $t('选择生产批次') }}</a> -->
              <!-- <a-divider type="vertical" /> -->
              <!-- <a-popconfirm title="确定生成发料吗?" @confirm="() => generateTask(record)">
                <a>生成发料</a>
              </a-popconfirm> -->
              <!-- <a-divider type="vertical" v-has="'admin:rjhCp'" />
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <a-divider type="vertical" v-has="'admin:rjhCp'" />
              <a @click="handleEdit(record)">{{ $t('编辑') }}</a> -->
            </span>
          </e-table>
        </a-tab-pane>
        <a-tab-pane :tab="$t('未完成') + '(' + statusTotal1.wwc + ')'" key="未完成">
          <e-table headingCode="BusiDayPlanList2"
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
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
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:rjhDwLoad'"
                >{{ $t('下载') }}</a-button
              >
            </template>

            <span slot="action" slot-scope="text, record">
              <a @click="cancelPlan(record)" v-has="'admin:rjhCp'">{{ $t('取消计划') }}</a>
              <!-- <a-divider type="vertical" /> -->
              <!-- <a-popconfirm title="确定生成发料吗?" @confirm="() => generateTask(record)">
                <a>生成发料</a>
              </a-popconfirm> -->
              <a-divider type="vertical" v-has="'admin:rjhCp'" />
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            </span>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已完成') + '(' + statusTotal1.ywc + ')'" key="已完成">
          <e-table headingCode="BusiDayPlanList2"
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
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
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:rjhDwLoad'"
                >{{ $t('下载') }}</a-button
              >
            </template>

            <span slot="action" slot-scope="text, record">
              <!-- <a @click="cancelPlan(record)">取消计划</a>
          <a-divider type="vertical" />
          <a-popconfirm title="确定生成发料吗?" @confirm="() => generateTask(record)">
            <a>生成发料</a>
              </a-popconfirm>-->
              <!-- <a-divider type="vertical" /> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            </span>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('部分取消') + '(' + statusTotal1.bfqx + ')'" key="部分取消">
          <e-table headingCode="BusiDayPlanList2"
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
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
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:rjhDwLoad'"
                >{{ $t('下载') }}</a-button
              >
            </template>

            <span slot="action" slot-scope="text, record">
              <!-- <a @click="cancelPlan(record)">取消计划</a>
          <a-divider type="vertical" />
          <a @click="generateTask(record)">生成发料</a>
              <a-divider type="vertical" />-->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            </span>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已取消') + '(' + statusTotal1.yqx + ')'" key="已取消">
          <e-table headingCode="BusiDayPlanList2"
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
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
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:rjhDwLoad'"
                >{{ $t('下载') }}</a-button
              >
            </template>

            <span slot="action" slot-scope="text, record">
              <!-- <a @click="cancelPlan(record)">取消计划</a>
          <a-divider type="vertical" />
          <a @click="generateTask(record)">生成发料</a>
              <a-divider type="vertical" />-->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            </span>
          </e-table>
        </a-tab-pane>
      </a-tabs>
    </div>

    <a-modal
      :visible="visible1"
      :key="$t('取消计划')"
      :keyok-text="$t('确认')"
      :keycancel-text="$t('取消')"
      @ok="handelModal"
      @cancel="cancelModal"
    >
      <a-row>
        <a-col :span="12">
          <a-form-model-item :label="$t('计划数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planNum">
            <a-input-number v-model="planNum" :placeholder="$t('请输入取消数量')" disabled></a-input-number>
          </a-form-model-item>
        </a-col>
        <a-col :span="12">
          <a-form-model-item :label="$t('取消数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cancelNum">
            <a-input-number v-model="cancelNum" :placeholder="$t('请输入取消数量')"></a-input-number>
          </a-form-model-item>
        </a-col>
      </a-row>
    </a-modal>
    <a-modal :visible="visibleGenerate" :title="$t('选择波次')" @cancel="cancelGenerate">
      <a-row>
        <a-col :span="24">
          <a-form-model-item :label="$t('波次')" :labelCol="labelCol2" :wrapperCol="wrapperCol2">
            <j-dict-select-tag
              style="width: 100%"
              v-model="queryParam.bcid"
              :placeholder="$t('请选择波次')"
              dictCode="conf_wave,bc_name,id"
            />
          </a-form-model-item>
        </a-col>
      </a-row>
      <template #footer>
        <a-button key="back" @click="cancelGenerate">{{ $t('取消') }}</a-button>
        <a-button key="submit" type="primary" :loading="loading1" @click="handelGenerate">{{ $t('确定') }}</a-button>
      </template>
    </a-modal>
    <BusiDayPlanModal2 ref="modalForm" @ok="modalFormOk"></BusiDayPlanModal2>
    <busi-om-kc-modal ref="modalForm1" @ok="modalFormOk" />
    <conf-wave-modal ref="modalForm2" @ok="ConfWaveModalOk"></conf-wave-modal>
    <busi-om-modal3 ref="modalForm3" @ok="modalFormOk" />

  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiDayPlanModal2 from './modules/BusiDayPlanModal2'
import BusiOmKcModal from './modules/BusiOmKcModal'
import BusiOmModal3 from './modules/BusiOmModal1'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
import ConfWaveModal from '../config/modules/ConfWaveModal'

export default {
  name: 'BusiDayPlanList2',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BusiDayPlanModal2,
    OperateGuidance,
    BusiOmKcModal,
    ConfWaveModal,
    
      OperateGuidance,3
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      PD01:true,
      PD02:true,
      selectedRowKeys:[],
      params2: {},
      labelCol: {
        xs: { span: 24 },
        sm: { span: 12 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 12 },
      },
      labelCol2: {
        xs: { span: 24 },
        sm: { span: 5 },
      },
      wrapperCol2: {
        xs: { span: 24 },
        sm: { span: 14 },
      },
      description: '日计划管理页面',
      imgUrl: '',
      visible1: false,
      visibleGenerate: false,
      total1: '0',
      total2: '0',
      total3: '0',
      total4: '0',
      total5: '0',
      loading1: false,
      disableMixinCreated: true,
      imStatus: '未生成',
      // 表头
      columns: [
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "left",
          scopedSlots: { customRender: 'action' },
        },
                {
          title: this.$t('仓储单号'),
          dataIndex: 'warehouseCode',
          align: 'center',
        },
        {
          title: this.$t('交易单号'),
          dataIndex: 'orderCode',
          align: 'center',
        },
        {
          title: this.$t('配送单号'),
          dataIndex: 'transferCode',
          align: 'center',
        },
        {
          title: this.$t('物流订单'),
          dataIndex: 'billCode',
          align: 'center',
        },
        {
          title: this.$t('订单类型'),
          dataIndex: 'typeoforder',
          align: 'center',
          customRender: function (text, record) {
            if (text == 1) {
              return '2B'
            } else if (text == 0) {
              return '2C'
            } else {
              return text
            }
          },
        },
        {
          title: this.$t('清关状态'),
          dataIndex: 'customsStatus',
          align: 'center',
        },
        {
          title: this.$t('发货仓'),
          dataIndex: 'sendSite',
          align: 'center',
        },
        {
          title: this.$t('供应商代码'),
          dataIndex: 'supCusCode',
          align: 'center',
        },
        {
          title: this.$t('供应商名称'),
          dataIndex: 'supCusName',
          align: 'center',
        },
        {
          title: this.$t('清关状态'),
          dataIndex: 'customs_status',
          align: 'center',
        },
        {
          title: this.$t('店铺名称'),
          dataIndex: 'shopsName',
          align: 'center',
        },
        {
          title: this.$t('销售渠道'),
          dataIndex: 'platformName',
          align: 'center',
        },
        // {
        //   title: this.$t('包裹重量'),
        //   dataIndex: 'action',
        //   align: 'center',
        // },
        {
          title: this.$t('快递公司'),
          dataIndex: 'disp_service_code',
          align: 'center',
        },
        // {
        //   title: this.$t('预包件'),
        //   dataIndex: 'action',
        //   align: 'center',
        // },
        {
          title: this.$t('买家信息'),
          dataIndex: 'acceptMan',
          align: 'center',
          customRender: function (text, record) {
            return text && record.acceptManPhone ? text + '\r\n' + record.acceptManPhone : ''
          },
        },
        {
          title: this.$t('邮政编码'),
          dataIndex: 'acceptZipCode',
          align: 'center',
        },
        {
          title: this.$t('收货地址'),
          dataIndex: 'acceptManAddress',
          align: 'center',
          customRender: function (text, record) {
            if (
              record.acceptCountry &&
              record.acceptProvince &&
              record.acceptCity &&
              record.acceptCounty &&
              record.acceptManAddress
            ) {
              return (
                record.acceptCountry +
                '\r\n' +
                record.acceptProvince +
                '\r\n' +
                record.acceptCity +
                '\r\n' +
                record.acceptCounty +
                '\r\n' +
                record.acceptManAddress
              )
            } else {
              return ''
            }
          },
        },
        {
          title: this.$t('订单金额'),
          dataIndex: 'payFee',
          align: 'center',
        },
        {
          title: this.$t('交易创建时间'),
          dataIndex: 'registerDate',
          align: 'center',
        },
        // {
        //   title: this.$t('物流订单创建时间'),
        //   dataIndex: 'registerDate',
        //   align: 'center',
        // },
        // {
        //   title: this.$t('是否hold单'),
        //   dataIndex: 'action',
        //   align: 'center',
        // },
        // {
        //   title: this.$t('hold单结束时间'),
        //   dataIndex: 'action',
        //   align: 'center',
        // },
        {
          title: this.$t('备注'),
          dataIndex: 'remark',
          align: 'center',
        },
      ],
      url: {
        list: '/busi/busiDayPlan/list1',
        delete: '/busi/busiDayPlan/delete',
        getStatusTotal: '/busi/busiDayPlan/getStatusTotal',
        deleteBatch: '/busi/busiDayPlan/deleteBatch',
        exportXlsUrl: '/busi/busiDayPlan/exportXls',
        importExcelUrl: 'busi/busiDayPlan/importExcel',
        cancelPlan: '/busi/busiDayPlan/cancelPlan',
      },
      expandedRowKeys: [],
      dictOptions: {},
      superFieldList: [],
      cancelNum: 0,
      planNum: 0,
      statusTotal1: {},
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_DAY_PLAN_2')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiDayPlanList2.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiDayPlanList').then((res) => {
      console.log(res, 'aoaoaoaoao')
      this.imgUrl = res
    })
    this.loadData()
  },
  watch: {
    params2: {
      handler(val, oldVal) {
        var a = ''
        for (let key in val) {
          if(a==1)continue;
            if (val[key] || val[key] === 0) {
                a = 1
            }else{
                a = 0
            }
        }
        this.PD01 = a == 1 ? false :true
        console.log(this.PD01,val,'--',this.selectedRowKeys)
      },
    deep: true
  },
  queryParam: {
    handler(val, oldVal) {
      var c = ''
        for (let key in val) {
          if(c==1)continue;
            if (val[key] || val[key] === 0) {
                c = 1
            }else{
                c = 0
            }
        }
        this.PD02 = c == 1 ? false :true
        console.log(this.PD02,val,'--1')
      },
    deep: true
  }
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
  },
  methods: {
    searchReset1(){
      this.params2 = {}
      this.searchReset()
    },
    handleDetail1: function (record) {
      this.$refs.modalForm3.details(record)
      this.$refs.modalForm3.disableSubmit = true
      this.$refs.modalForm3.flag = 1
    },
    ConfWaveModalOk(e) {
      this.queryParam.bcid = e
      this.handelGenerate()
    },
    generateOm3() {
      this.$refs.modalForm2.add()
    },
    // searchQuery() {
    //   // let superQueryModalREF = this.$refs.superQueryModal
    //   // let params = superQueryModalREF.removeEmptyObject(superQueryModalREF.queryParamsModel)
    //   let params = {}
    //   console.log(params)
    //   let params2 = []
    //   params.map((item,index)=>{
    //     if(item.field && item.val){
    //       params2.push(item)
    //     }
    //   })
    //   let matchType = superQueryModalREF.matchType
    //   if(params2.length == 0){
    //     this.superQueryParams=''
    //     this.superQueryFlag = false
    //   }else{
    //     this.superQueryFlag = true
    //     this.superQueryParams=JSON.stringify(params2)
    //     this.superQueryMatchType = matchType
    //   }
    //   this.loadData(1)
    // },
    statusTotal() {
      getAction(this.url.getStatusTotal).then((res) => {
        if (res.success) {
          this.statusTotal1 = res.result
        }
      })
    },
    getFlInfo(record) {
      this.$refs.modalForm1.planId = record.id
      this.$refs.modalForm1.suplyCode = record.supCusCode
      this.$refs.modalForm1.goodsNo = record.partCode
      this.$refs.modalForm1.list()
      this.$refs.modalForm1.title = this.$t('库存信息')
      this.$refs.modalForm1.disableSubmit = false
    },
    tabChange(active) {
      this.imStatus = active
      this.loadData()
    },
    loadData(arg) {
      this.statusTotal()
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.getQueryParams() //查询条件
      params.status = this.imStatus
      params.jsonObject = JSON.stringify(this.params2)
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          console.log(res)
          let arr = res.result.records || res.result
          let arr2 = []
          arr.map((item, index) => {
            if (item.jsonBdt) {
              arr2.push({ ...JSON.parse(item.jsonBdt), ...item })
            } else {
              arr2.push(item)
            }
          })
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = arr2
          // if (this.imStatus == '未生成') {
          //   this.total1 = res.result.total
          // }else if (this.imStatus == '未完成') {
          //   this.total2 = res.result.total
          // } else if (this.imStatus == '已完成') {
          //   this.total3 = res.result.total
          // } else if (this.imStatus == '部分取消') {
          //   this.total4 = res.result.total
          // } else if (this.imStatus == '已取消') {
          //   this.total5 = res.result.total
          // }
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
          //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    generateTask(item) {
      getAction('/busi/busiDayPlan/generateTask', {
        id: item.id,
      }).then((res) => {
        if (res.success) {
          this.$message.success(res.message)
        } else {
          this.$message.error(res.message)
        }
      })
    },
    handelModal() {
      if (this.cancelNum > 0) {
        this.cancelNum = -this.cancelNum
      }
      getAction(this.url.cancelPlan, {
        id: this.planId,
        cancelNum: this.cancelNum,
      }).then((res) => {
        if (res.success) {
          this.cancelModal()
          this.loadData()
          this.$message.success(res.message)
        } else {
          this.$message.warning(res.message)
        }
      })
    },
    cancelModal() {
      this.visible1 = false
      this.cancelNum = ''
      this.planId = ''
    },
    cancelPlan(rowItem) {
      this.visible1 = true
      this.planId = rowItem.id
      this.planNum = rowItem.num
    },
    generateOm2() {
      this.visibleGenerate = true
    },
    handelGenerate() {
      if (!this.queryParam.bcid) return this.$message.error('请选择波次')
      let that = this
      that.loading1 = true
      let arr = []
      this.selectionRows.map((item, index) => {
        arr.push(item.omsOrderid)
      })
      if (arr.length > 0) {
        this.queryParam['selections'] = arr.join(',')
      }
      getAction('/busi/busiDayPlan/generateOm2', this.queryParam).then((res) => {
        if (res.success) {
          that.loadData()
          that.cancelGenerate()
          that.loading1 = false
          that.$message.success(res.message)
        } else {
          that.loading1 = false
          that.$message.error(res.message)
        }
      })
    },
    cancelGenerate() {
      this.visibleGenerate = false
      this.queryParam.bcid = ''
    },
    generateOm() {
      let that = this
      this.$confirm({
        title: this.$t('提示'),
        content: '确认生成 ?',
        onOk() {
          that.loading1 = true
          getAction('/busi/busiDayPlan/generateOm', {
            selections: that.selectedRowKeys.join(','),
          }).then((res) => {
            if (res.success) {
              that.loadData()
              that.loading1 = false
              that.$message.success(res.message)
            } else {
              that.loading1 = false
              that.$message.error(res.message)
            }
          })
        },
        onCancel() {},
      })
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'otherId', text: 'ID', dictCode: '' })
      fieldList.push({ type: 'string', value: 'isShenhe', text: '是否审核', dictCode: 'is_select' })
      fieldList.push({ type: 'string', value: 'planId', text: '计划编号', dictCode: '' })
      fieldList.push({ type: 'date', value: 'proDate', text: '生产日期' })
      fieldList.push({ type: 'string', value: 'isPrint', text: '是否打印', dictCode: 'is_select' })
      fieldList.push({ type: 'string', value: 'isRefuse', text: '是否拒绝', dictCode: 'is_select' })
      fieldList.push({ type: 'date', value: 'needTime', text: '需求日期' })
      fieldList.push({ type: 'date', value: 'datee', text: '日期' })
      fieldList.push({ type: 'string', value: 'noo', text: '编号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'xuHao', text: '序号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'facName', text: '工厂名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'partCode', text: '部品代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'partName', text: '部品名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'vimPostt', text: 'VMI岗位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'barCode', text: '条形码编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'meaUnit', text: '计量单位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'staCode', text: '工位代码', dictCode: '' })
      fieldList.push({ type: 'date', value: 'arriDate', text: '到货日期' })
      fieldList.push({ type: 'string', value: 'arriTime', text: '到货时间', dictCode: '' })
      fieldList.push({ type: 'string', value: 'num', text: '数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'pallStadNum', text: '包装标准量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'boxs', text: '箱数', dictCode: '' })
      fieldList.push({ type: 'string', value: 'startBoxs', text: '起始箱数', dictCode: '' })
      fieldList.push({ type: 'string', value: 'endBoxs', text: '结束箱数', dictCode: '' })
      fieldList.push({ type: 'string', value: 'unpackNum', text: '拆包数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'deliLine', text: '配送线路及物料类别', dictCode: '' })
      fieldList.push({ type: 'string', value: 'pallModel', text: '包装型号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'whCusCode', text: '仓储客户代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supCusCode', text: '供货客户代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supCusName', text: '供货供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'planXu', text: '计划序号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'branLocaCode', text: '分线工位代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'planMen', text: '计划员', dictCode: '' })
      fieldList.push({ type: 'string', value: 'explainDes', text: '说明', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
      fieldList.push({ type: 'string', value: 'isEndPlan', text: '是否终止计划', dictCode: 'is_select' })
      fieldList.push({ type: 'string', value: 'isInvalid', text: '是否无效', dictCode: 'is_select' })
      fieldList.push({ type: 'string', value: 'refuReas', text: '拒绝原因', dictCode: '' })
      fieldList.push({ type: 'datetime', value: 'printTime', text: '打印时间' })
      fieldList.push({ type: 'string', value: 'imAddr', text: '收货地址', dictCode: '' })
      fieldList.push({ type: 'string', value: 'rdcPostt', text: 'RDC岗位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'proLineSect', text: '生产线工段', dictCode: '' })
      fieldList.push({ type: 'string', value: 'abnorNum', text: '异常数量', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
