<template>
  <a-card :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('排队状态')">
              <j-dict-select-tag type="list" v-model="queryParam.orderStatus" dictCode="order_status" placeholder="请选择排队状态" />
            </a-form-item>
          </a-col>-->
          <!-- <template v-if="toggleSearchStatus"> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('车牌号')">
              <a-input :placeholder="$t('请输入车牌号')" v-model="queryParam.carNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('司机电话')">
              <a-input :placeholder="$t('请输入司机电话')" v-model="queryParam.driverTel"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('预约单号')">
              <a-input :placeholder="$t('请输入预约单号')" v-model="queryParam.linkNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{
                $t('重置')
              }}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button> -->
      <a-button type="primary" v-has="'admin:clpdExp'" icon="download" @click="handleExportSetXls('车辆排队表')">{{
        $t('导出')
      }}</a-button>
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
    <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
      <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
      <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
      >{{ $t('项') }}
      <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:clpdClear'">{{ $t('清空') }}</a>
    </div>

    <a-tabs @change="tabChange" defaultActiveKey="在途">
      <a-tab-pane :tab="$t('在途') + '(' + statusTotal1.zts + ')'" key="在途">
        <e-table
          headingCode="BusiCarSeqTab"
          ref="table"
          size="middle"
          bordered
          rowKey="id"
          :columns="columns"
          :dataSource="dataSource"
          :pagination="ipagination"
          :rowClassName="tableRowClass"
          :loading="loading"
          :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
          class="j-table-force-nowrap"
          @change="handleTableChange"
          @setChange="handleSetChange"
        >
          <span slot="linkNo" slot-scope="text, record">
            <a @click="linkIm(record)">{{ record.linkNo }}</a>
          </span>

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
              v-has="'admin:clpdDwLoad'"
              >{{ $t('下载') }}</a-button
            >
          </template>

          <span slot="action" slot-scope="text, record">
            <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->
            <!-- <a-divider type="vertical"/> -->
            <!-- <a-popconfirm title="确定改变状态吗" @confirm="() => changeStatus(record.id,'排队中')"> -->
            <a @click="chooseDriver(record.id, '排队中')" v-has="'admin:clpdLiUp'">{{ $t('排队') }}</a>
            <!-- </a-popconfirm> -->
            <a-divider type="vertical" v-has="'admin:clpdLiUp'" />
            <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
            </a-popconfirm>-->
          </span>
        </e-table>
      </a-tab-pane>
      <a-tab-pane :tab="$t('排队中') + '(' + statusTotal1.pdz + ')'" key="排队中">
        <e-table
          headingCode="BusiCarSeqTab"
          ref="table"
          size="middle"
          bordered
          rowKey="id"
          :columns="columns"
          :dataSource="dataSource"
          :pagination="ipagination"
          :rowClassName="tableRowClass"
          :loading="loading"
          :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
          class="j-table-force-nowrap"
          @change="handleTableChange"
          @setChange="handleSetChange"
        >
          <span slot="linkNo" slot-scope="text, record">
            <a @click="linkIm(record)">{{ record.linkNo }}</a>
          </span>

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
              v-has="'admin:clpdDwLoad'"
              >{{ $t('下载') }}</a-button
            >
          </template>

          <span slot="action" slot-scope="text, record">
            <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->
            <!-- <a-divider type="vertical"/> -->
            <!-- <a-popconfirm  @confirm="() => changeStatus(record.id,'已入厂')"> -->
            <a @click="chooseType(record.id)" v-has="'admin:clpdRc'">{{ $t('入厂') }}</a>
            <!-- </a-popconfirm> -->
            <a-divider type="vertical" v-has="'admin:clpdRc'" />
            <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
            </a-popconfirm>-->
          </span>
        </e-table>
      </a-tab-pane>
      <a-tab-pane :tab="$t('已入厂') + '(' + statusTotal1.yrc + ')'" key="已入厂">
        <e-table
          headingCode="BusiCarSeqTab"
          ref="table"
          size="middle"
          bordered
          rowKey="id"
          :columns="columns"
          :dataSource="dataSource"
          :pagination="ipagination"
          :rowClassName="tableRowClass"
          :loading="loading"
          :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
          class="j-table-force-nowrap"
          @change="handleTableChange"
          @setChange="handleSetChange"
        >
          <span slot="linkNo" slot-scope="text, record">
            <a @click="linkIm(record)">{{ record.linkNo }}</a>
          </span>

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
              v-has="'admin:clpdDwLoad'"
              >{{ $t('下载') }}</a-button
            >
          </template>

          <span slot="action" slot-scope="text, record">
            <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->
            <!-- <a-divider type="vertical"/> -->
            <a-popconfirm :title="$t('确定改变状态吗')" @confirm="() => changeStatus(record.id, '卸货中')">
              <a v-has="'admin:clpdXh'">{{ $t('卸货') }}</a>
            </a-popconfirm>
            <a-divider type="vertical" v-has="'admin:clpdXh'" />
            <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
            </a-popconfirm>-->
          </span>
        </e-table>
      </a-tab-pane>
      <a-tab-pane :tab="$t('卸货中') + '(' + statusTotal1.xhz + ')'" key="卸货中">
        <e-table
          headingCode="BusiCarSeqTab"
          ref="table"
          size="middle"
          bordered
          rowKey="id"
          :columns="columns"
          :dataSource="dataSource"
          :pagination="ipagination"
          :rowClassName="tableRowClass"
          :loading="loading"
          :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
          class="j-table-force-nowrap"
          @change="handleTableChange"
          @setChange="handleSetChange"
        >
          <span slot="linkNo" slot-scope="text, record">
            <a @click="linkIm(record)">{{ record.linkNo }}</a>
          </span>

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
              v-has="'admin:clpdDwLoad'"
              >{{ $t('下载') }}</a-button
            >
          </template>

          <span slot="action" slot-scope="text, record">
            <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->
            <!-- <a-divider type="vertical"/> -->
            <a-popconfirm :title="$t('确定改变状态吗')" @confirm="() => changeStatus(record.id, '已离厂')">
              <a v-has="'admin:clpdLc'">{{ $t('离厂') }}</a>
            </a-popconfirm>
            <a-divider type="vertical" v-has="'admin:clpdLc'" />
            <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          </span>
        </e-table>
      </a-tab-pane>
      <a-tab-pane :tab="$t('已离厂') + '(' + statusTotal1.ylc + ')'" key="已离厂">
        <e-table
          headingCode="BusiCarSeqTab"
          ref="table"
          size="middle"
          bordered
          rowKey="id"
          :columns="columns"
          :dataSource="dataSource"
          :pagination="ipagination"
          :rowClassName="tableRowClass"
          :loading="loading"
          :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
          class="j-table-force-nowrap"
          @change="handleTableChange"
          @setChange="handleSetChange"
        >
          <span slot="linkNo" slot-scope="text, record">
            <a @click="linkIm(record)">{{ record.linkNo }}</a>
          </span>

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
              v-has="'admin:clpdDwLoad'"
              >{{ $t('下载') }}</a-button
            >
          </template>
          <span slot="action" slot-scope="text, record">
            <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a>
            <a-divider type="vertical" /> -->
            <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          </span>
        </e-table>
      </a-tab-pane>
    </a-tabs>
    <a-modal
      :visible="visible1"
      :title="$t('月台信息')"
      :ok-text="$t('确认')"
      :cancel-text="$t('取消')"
      @ok="handleOk"
      :ok-button-props="{ props: { loading: loading1 } }"
      :cancel-button-props="{ props: { loading: loading1 } }"
      @cancel="handleCancel"
    >
      <a-form-model-item :label="$t('月台')" props="binNo">
        <j-popup
          v-model="model.binNo"
          field="binNo"
          org-fields="bin_no"
          dest-fields="binNo"
          code="conf_stor_type_yuetai"
          :multi="false"
          @input="popupCallback"
        />
      </a-form-model-item>
    </a-modal>

    <a-modal :visible="visible2" :title="$t('司机信息')" @ok="handleOk1" @cancel="handleCancel">
      <a-form-model ref="ruleForm" :model="model" :rules="rules">
        <!-- prop="carNo" -->
        <a-form-model-item :label="$t('车牌号')" :labelCol="labelCol" :wrapperCol="wrapperCol" class="showLicense">
          <!-- <j-popup
                  v-model="model.driver"
                  field="driver"
                  org-fields="driver,car_no,driver_tel"
                  dest-fields="driver,carNo,driverTel"
                  code="base_car"
                  :multi="false"
                  @input="popupCallback"
          /> -->
          <LicenseKeyboard v-model="model.carNo" :title="$t('点击输入')" v-if="showLicense" />
          <a-input :placeholder="$t('请输入车牌号')" v-model="model.carNo"></a-input>
        </a-form-model-item>
        <a-form-model-item :label="$t('司机号码')" prop="driverTel" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input :placeholder="$t('请输入司机号码')" v-model="model.driverTel"></a-input>
        </a-form-model-item>
      </a-form-model>
    </a-modal>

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
// import BusiCarSeqList from './BusiCarSeqList'
import { getAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import LicenseKeyboard from '@/components/tools/LicenseKeyboard.vue'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
import { ajaxGetDictItems } from '@/api/api'
import { squareSqlKey } from '@/utils/util'

export default {
  name: 'BusiCarSeqTab',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BusiCarSeqModal,
    LicenseKeyboard,
    OperateGuidance,
    
      OperateGuidance,
    // BusiCarSeqList
  },
  data() {
    // const checkLicense = (rule, value, callback) => {
    //   var regex = /^[A-Z][0-9]+$/ //正则表达式  /^([A-Z][0-9]+)*(?=.*?[A-Z])(?=.*?\d).*$/
    //   if (value && !regex.test(value)) {
    //     // console.log(regex.test(value),'-----------')
    //     // this.$message.warning('请输入大写字母和数字')
    //     callback(new Error('请输入大写字母和数字'))
    //     // callback()
    //   } else {
    //     callback()
    //   }
    // }

    return {
      // regex: new RegExp('^(?=.*?[A-Z][0-9]+)(?=.*?[A-Z])(?=.*?\d).*$'),
      carOrder: '',
      description: '车辆排队表管理页面',
      imgUrl: '',
      visible1: false,
      visible2: false,
      seqStatus: '在途',
      isorter: {
        column: '',
        order: '',
      },
      loading1: false,
      labelCol: {
        xs: { span: 24 },
        sm: { span: 8 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 12 },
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
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          scopedSlots: { customRender: 'action' },
        },
        {
          title: this.$t('车牌号'),
          align: 'center',
          dataIndex: 'carNo',
        },
        {
          title: this.$t('供应商编号'),
          align: 'center',
          dataIndex: 'suplyCode',
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'suplyName',
        },
        {
          title: this.$t('司机电话'),
          align: 'center',
          dataIndex: 'driverTel',
        },
        {
          title: this.$t('预约单号'),
          align: 'center',
          dataIndex: 'linkNo',
          scopedSlots: { customRender: 'linkNo' },
        },
        // {
        //   title:this.$t('是否加急'),
        //   align:"center",
        //   dataIndex: 'isUrgent_dictText'
        // },
        // {
        //   title: this.$t('审批人'),
        //   align: 'center',
        //   dataIndex: 'approUser'
        // },
        // {
        //   title: this.$t('审批时间'),
        //   align: 'center',
        //   dataIndex: 'approTime',
        // customRender: function(text) {
        //   return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
        // }
        // },
        {
          title: this.$t('月台编码'),
          align: 'center',
          dataIndex: 'platformCode',
        },
        {
          title: this.$t('月台名称'),
          align: 'center',
          dataIndex: 'platform',
        },
        // {
        //   title:this.$t('登记人'),
        //   align:"center",
        //   dataIndex: 'checkUser'
        // },
        {
          title: this.$t('登记时间'),
          align: 'center',
          dataIndex: 'checkTime',
          // customRender: function(text) {
          //   return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          // }
        },
        {
          title: this.$t('登记入口'),
          align: 'center',
          dataIndex: 'checkIn',
        },
        {
          title: this.$t('是否预约'),
          align: 'center',
          dataIndex: 'isYuyue_dictText',
        },
        {
          title: this.$t('预约到达时间'),
          align: 'center',
          dataIndex: 'planTime',
          // customRender: function(text) {
          //   return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          // }
        },
        {
          title: this.$t('预约结束时间'),
          align: 'center',
          dataIndex: 'planLeaveTime',
          // customRender: function(text) {
          //   return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          // }
        },
        {
          title: this.$t('实际开始时间'),
          align: 'center',
          dataIndex: 'actTime',
          // customRender: function(text) {
          //   return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          // }
        },
        {
          title: this.$t('实际结束时间'),
          align: 'center',
          dataIndex: 'actLeaveTime',
          // customRender: function(text) {
          //   return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          // }
        },
        {
          title: this.$t('排队状态'),
          align: 'center',
          dataIndex: 'orderStatus',
        },
        {
          title: this.$t('优先级'),
          align: 'center',
          dataIndex: 'priority_dictText',
        },
        {
          title: this.$t('创建人'),
          align: 'center',
          dataIndex: 'createBy',
        },
        {
          title: this.$t('创建日期'),
          align: 'center',
          dataIndex: 'createTime',
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark',
        },
        {
          title: this.$t('附件'),
          align: 'center',
          dataIndex: 'macFileId',
          scopedSlots: { customRender: 'fileSlot' },
        },
        // {
        //   title:'状态',
        //   align:"center",
        //   dataIndex: 'status_dictText'
        // },
      ],
      model: {},
      url: {
        list: '/busi/busiCarSeq/list',
        delete: '/busi/busiCarSeq/delete',
        getStatusTotal: '/busi/busiCarSeq/getStatusTotal',
        deleteBatch: '/busi/busiCarSeq/deleteBatch',
        exportXlsUrl: '/busi/busiCarSeq/exportXls',
        importExcelUrl: 'busi/busiCarSeq/importExcel',
        edit: '/busi/busiCarSeq/edit',
      },
      dictOptions: {},
      superFieldList: [],
      carStatus: true,
      disableMixinCreated: true,
      total1: 0,
      total2: 0,
      total3: 0,
      total4: 0,
      total5: 0,
      id: '',
      id1: '',
      statusTotal1: {},
      rules: {
        carNo: [
          // { required: true, message: '请输入车牌号' },
          // { validator: checkLicense, trigger: ['blur','change'] }
          { pattern: '', message: '名称需允许包含大写字母和数字' },
        ],
      },
      dictItem: {},
      showLicense: true,
      // add 2024-11-22
      timer: null, // 保存定时器 ID

    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_CAR_SEQ_TAB')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiCarSeqTab.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.queryParam.orderStatus = this.seqStatus
    this.loadData()
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiCarSeqList').then((res) => {
      this.imgUrl = res
    })
    this.GetDictItem('is_license')
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
  },
  // add 2024-11-22
  mounted() {
    this.startTimer()
  },
  // 组件销毁前清除定时器 add 2024-11-22
  beforeDestroy() {
    this.stopTimer() 
  },
  methods: {
    tableRowClass(record) {
      let num = new Number(record.priority)
      if (num > 0) {
        return 'rowClass'
      }
      return ''
    },
    GetDictItem(dictCode) {
      ajaxGetDictItems(dictCode, null).then((res) => {
        if (res.success && res.result.length) {
          this.dictItem = res.result[0]
          if (this.dictItem.value == '否') {
            this.showLicense = false
          } else {
            this.showLicense = true
          }
          let regex = squareSqlKey(res.result[0].text, '^', '$')
          this.rules.carNo[0].pattern = new RegExp(`^${regex}$`)
          console.log(this.rules.carNo[0].pattern, 888888888)
        } else {
          this.dictItem = {}
          this.rules = {}
          this.showLicense = true
        }
      })
    },
    statusTotal() {
      getAction(this.url.getStatusTotal).then((res) => {
        if (res.success) {
          this.statusTotal1 = res.result
        }
      })
    },
    linkIm(record) {
      getAction(`/busi/busiIm/queryById`, {
        id: record.linkNo,
      }).then((res) => {
        if (res.success) {
          this.$refs.modalForm1.edit(res.result)
          this.$refs.modalForm1.title = '详情'
          this.$refs.modalForm1.disableSubmit = true
        } else {
          this.$message.error(res.message)
        }
      })
    },
    // 启动定时器 add 2024-11-22
    startTimer() {
      this.loadData(1) // 可立即执行一次
      this.timer = setInterval(() => {
        this.loadData(1)
      }, 10000) // 10S
    },
    // 停止定时器 add 2024-11-22
    stopTimer() {
      if (this.timer) {
        clearInterval(this.timer)
        this.timer = null
      }
    },
    tabChange(active) {
      this.seqStatus = active
      this.queryParam.orderStatus = active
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
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          if (this.seqStatus == '在途') {
            this.total1 = res.result.total
          } else if (this.seqStatus == '排队中') {
            this.total2 = res.result.total
          } else if (this.seqStatus == '已入厂') {
            this.total3 = res.result.total
          } else if (this.seqStatus == '卸货中') {
            this.total4 = res.result.total
          } else if (this.seqStatus == '已离厂') {
            this.total5 = res.result.total
          }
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
    chooseType(id) {
      this.id = id
      this.visible1 = true
    },
    chooseDriver(id1) {
      this.id1 = id1
      this.visible2 = true
    },
    handleCancel() {
      this.visible1 = false
      this.visible2 = false
      this.$refs.ruleForm.resetFields()
    },
    popupCallback(value, row) {
      this.model = Object.assign(this.model, row)
    },
    handleOk() {
      this.loading1 = true
      this.seqStatus = '已入厂'
      this.changeStatus(this.id, this.seqStatus, this.model.binNo)
    },
    handleOk1() {
      const that = this
      // 触发表单验证
      this.$refs.ruleForm.validate((valid) => {
        if (valid) {
          // console.log('成功',that.model.carNo)
          if (!this.model.carNo) {
            this.$message.error('请填写车牌')
            return
          }
          this.visible2 = false
          this.seqStatus = '排队中'
          // console.log(this.id1, this.seqStatus,this.model.carNo,this.model.driver,this.model.driverTel,)
          this.changeStatus1(this.id1, this.seqStatus, this.model.carNo, this.model.driver, this.model.driverTel)
        }
      })
    },
    changeStatus1(id1, seqStatus, carNo, driver, driverTel) {
      getAction('/busi/busiCarSeq/changeStatusById', {
        id: id1,
        status: seqStatus,
        carNo: carNo,
        driver: driver,
        driverTel: driverTel,
      }).then((res) => {
        if (res.success) {
          this.$message.success(res.message)
          this.loadData()
        } else {
          this.$message.error(res.message)
        }
      })
    },
    changeStatus(id, seqStatus, sortTypeNo) {
      getAction('/busi/busiCarSeq/changeStatusById', {
        id: id,
        status: seqStatus,
        binNo: sortTypeNo,
      }).then((res) => {
        if (res.success) {
          this.loading1 = false
          this.visible1 = false
          this.$message.success(res.message)
          this.loadData()
        } else {
          this.loading1 = false
          this.$message.error(res.message)
        }
      })
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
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
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';
.showLicense /deep/ .ant-form-explain {
  display: block;
}
.showLicense {
  margin-bottom: 14px !important;
}
/deep/.rowClass {
  color: red !important;
}
</style>
