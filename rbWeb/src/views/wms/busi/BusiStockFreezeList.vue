<template>
  <a-card :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <!-- <j-popup
                :placeholder="$t('请选择物料件号')"
                v-model="queryParam.goodsNo"
                code="base_goods"
                org-fields="goods_no,goods_name"
                dest-fields="goodsNo,goodsName"
                :field="getPopupField('goodsNo,goodsName')"
                :multi="true"
              /> -->
              <a-input :placeholder="$t('请输入物料件号')" v-model="queryParam.goodsNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
              <a-input :placeholder="$t('请输入物料名称')" v-model="queryParam.goodsName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.suplyCode"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input :placeholder="$t('请输入供应商名称')" v-model="queryParam.suplyName"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('是否虚拟件')">
                <j-dict-select-tag
                  :placeholder="$t('请选择是否虚拟件')"
                  v-model="queryParam.isXuni"
                  dictCode="is_select"
                />
              </a-form-item>
            </a-col> -->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('存储类型代码')">
                <a-input :placeholder="$t('请输入存储类型代码')" v-model="queryParam.storTypeNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('存储类型名称')">
                <a-input :placeholder="$t('请输入存储类型名称')" v-model="queryParam.storTypeName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('库位编码')">
                <a-input :placeholder="$t('请输入库位编码')" v-model="queryParam.storageCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('冻结单号')">
                <a-input :placeholder="$t('请输入冻结单号')" v-model="queryParam.attr1"></a-input>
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
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <!-- <div class="reason-btn"> -->
      <!-- <a-button type="primary">全部</a-button> -->
      <!-- <a-button type="primary" @click="qualityReason">品质原因</a-button>
    <a-button type="primary" @click="supplyReason">供应商原因</a-button>
    <a-button type="primary" @click="macReason">设变原因</a-button>
    <a-button type="primary" @click="validReason">效期原因</a-button>
      <a-button type="primary" @click="otherReason">其他原因</a-button>-->
      <!-- <a-button type="primary" @click="stockThaw">{{$t('解冻')}}</a-button> -->
      <!-- </div> -->
      <!-- <a-button type="primary">查询异常</a-button> -->
      <!-- <a-button type="primary">{{$t('冻结')}}</a-button> -->
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button> -->
      <a-button type="primary" @click="validReason" v-has="'admin:djkcXqyj'">{{ $t('效期预警') }}</a-button>
      <a-button type="primary" @click="freezeBtn" v-has="'admin:djkcFro'">{{ $t('冻结') }}</a-button>
      <a-button type="primary" @click="stockThaw" v-has="'admin:djkcUnFro'">{{ $t('解冻') }}</a-button>
      <a-button type="primary" @click="freezeRequest" v-has="'admin:djkcFro'">{{ $t('冻结申请') }}</a-button>
      <a-button type="primary" icon="download" v-has="'admin:djkcExp'" @click="handleExportXls('冻结库存')">
        {{ $t('导出') }}
      </a-button>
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

      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl2"
        @change="handleImportExcel" >
        <a-button type="primary" icon="import">{{ $t('导入序列号冻结') }}</a-button>
      </a-upload>

      <a-button type="primary" icon="download" v-has="'admin:djkcExp'" @click="handleExportXls2('序列号冻结模板')">
        {{ $t('导出序列号冻结模板') }}
      </a-button>

      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0"> -->
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"> {{ $t('删除') }}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作</a-button>
      </a-dropdown>
      <a-button type="primary" icon @click="pushtosap" :loading="loading1">{{
        $t('推送SAP')
      }}
      </a-button>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:djkcClear'">{{ $t('清空') }}</a>
      </div>

      <a-tabs @change="tabChange" defaultActiveKey="已冻结">
        <a-tab-pane :tab="$t('已冻结')+'('+statusTotal1.ydj+')'" key="已冻结">
          <e-table
            headingCode="BusiStockFreezeList"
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
              <span v-if="!text" style="font-size: 12px; font-style: italic">无文件</span>
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)">
                下载
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->
              <a @click="jiedongshenpi(record)" v-has="'admin:jdspBtn'" >      {{ $t('解冻审批') }}</a>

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
              <!-- <a-divider type="vertical" v-has="'admin:djkcZs'"/>
              <a @click="traceBack(record)" v-has="'admin:djkcZs'">追溯</a> -->
              <!-- <a-divider type="vertical" />
           <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
              </a-popconfirm>-->
            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已解冻')+'('+statusTotal1.yjd+')'" key="已解冻">
          <e-table
            headingCode="BusiStockFreezeList"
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
              <span v-if="!text" style="font-size: 12px; font-style: italic">无文件</span>
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)">
                下载
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>

              <!-- <a-divider type="vertical" v-has="'admin:djkcZs'"/>
              <a @click="traceBack(record)" v-has="'admin:djkcZs'">追溯</a> -->
            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('申请中')+'('+statusTotal1.sqz+')'" key="申请中">
          <e-table
            headingCode="BusiStockFreezeList"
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
              <span v-if="!text" style="font-size: 12px; font-style: italic">无文件</span>
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)">
                下载
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->

              <a @click="dongjieshenpi(record)" v-has="'admin:djspBtn'" >       {{ $t('冻结审批') }}</a>
              <a-popconfirm :title="$t('确定取消吗?')" @confirm="() => handleDelete(record.id)">
                <a style="margin-left:15px">{{ $t('取消') }}</a>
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
              <!-- <a-divider type="vertical" v-has="'admin:djkcZs'"/>
              <a @click="traceBack(record)" v-has="'admin:djkcZs'">追溯</a> -->
              <!-- <a-divider type="vertical" />
           <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
              </a-popconfirm>-->
            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('冻结汇总表')+'('+statusTotal1.djjdtotal+')'" key="冻结汇总表">
          <e-table
            headingCode="BusiStockFreezeList"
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
              <span v-if="!text" style="font-size: 12px; font-style: italic">无文件</span>
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)">
                下载
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->

              <!-- <a-divider type="vertical" /> -->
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
              <!-- <a-divider type="vertical" v-has="'admin:djkcZs'"/>
              <a @click="traceBack(record)" v-has="'admin:djkcZs'">追溯</a> -->
              <!-- <a-divider type="vertical" />
           <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
              </a-popconfirm>-->
            </template>
          </e-table>
        </a-tab-pane>

      </a-tabs>
    </div>
    <BusiStockFreezeModallwpda ref="modalForm4" @close="close" @ok="modalFormOk"></BusiStockFreezeModallwpda>
    <busi-stock-freeze-modal ref="modalForm" @ok="modalFormOk"></busi-stock-freeze-modal>
    <busi-stock-freeze-modal1 ref="modalForm1" @close="close" @ok="modalFormOk"></busi-stock-freeze-modal1>
    <busi-stock-freeze-modal2 ref="modalForm2" @close="close" @ok="modalFormOk"></busi-stock-freeze-modal2>
    <busi-stock-thaw-modal ref="modalForm3" @close="close" @ok="modalFormOk"></busi-stock-thaw-modal>
    <print ref="print" />
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiStockFreezeModal from './modules/BusiStockFreezeModal'
import BusiStockFreezeModal1 from './modules/BusiStockFreezeModal1'
import BusiStockFreezeModal2 from './modules/BusiStockFreezeModal2'
import BusiStockFreezeModallwpda from './modules/BusiStockFreezeModallwpda'
import BusiStockThawModal from './modules/BusiStockThawModal'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import print from '@/components/print/print'
import { getAction, postAction, getOperateList, downFile } from '@/api/manage'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'

export default {
  name: 'BusiStockFreezeList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BusiStockFreezeModal,
    BusiStockFreezeModal1,
    BusiStockFreezeModal2,
    BusiStockThawModal,
    print,
    OperateGuidance,
    BusiStockFreezeModallwpda
  },
  data() {
    return {
      dj: {},
      jd: {},
      busiStockFreeze: {
        id: ''
      },
      statusTotal1: {},
      description: '冻结库存管理页面',
      imgUrl: '',
      total: '0',
      total1: '0',
      total2: '0',
      total3: '0',
      disableMixinCreated: true,
      imStatus: '已冻结',
      labelCol: {
        xs: { span: 24 },
        sm: { span: 8 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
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
          fixed: 'left',
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('物料件号'),
          align: 'center',
          dataIndex: 'goodsNo'
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'goodsName'
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'suplyCode'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'suplyName'
        },
        {
          title: this.$t('存储类型代码'),
          align: 'center',
          dataIndex: 'storTypeNo'
        },
        {
          title: this.$t('存储类型名称'),
          align: 'center',
          dataIndex: 'storTypeName'
        },
        {
          title: this.$t('是否虚拟件'),
          align: 'center',
          dataIndex: 'isXuni_dictText'
        },
        {
          title: this.$t('库位编码'),
          align: 'center',
          dataIndex: 'storageCode'
        },
        {
          title: this.$t('库存数量'),
          align: 'center',
          dataIndex: 'stockNum'
        },
        {
          title: this.$t('冻结数量'),
          align: 'center',
          dataIndex: 'useableNum'
        },
        // {
        //   title: this.$t('冻结状态'),
        //   align: 'center',
        //   dataIndex: 'freezeStatus_dictText'
        // },
        {
          title: this.$t('审批状态'),
          align: 'center',
          dataIndex: 'actStatus'
        },
        {
          title: this.$t('物料类型'),
          align: 'center',
          dataIndex: 'useType_dictText'
        },
        {
          title: this.$t('原厂批次'),
          align: 'center',
          dataIndex: 'produceBatchNo'
        },
        {
          title: this.$t('单位'),
          align: 'center',
          dataIndex: 'unit'
        },
        {
          title: this.$t('库存类型'),
          align: 'center',
          dataIndex: 'storageType_dictText'
        },
        {
          title: this.$t('载具码'),
          align: 'center',
          dataIndex: 'stackNo'
        },
        {
          title: '冻结原因',
          align: 'center',
          dataIndex: 'freezeType'
        },
        {
          title: this.$t('冻结时间'),
          align: 'center',
          dataIndex: 'freezeTime'
        },
        {
          title: this.$t('冻结人'),
          align: 'center',
          dataIndex: 'freezeUser'
        },
        {
          title: this.$t('解冻时间'),
          align: 'center',
          dataIndex: 'jdTime'
        },
        {
          title: this.$t('解冻人'),
          align: 'center',
          dataIndex: 'jdUser'
        },
        {
          title: this.$t('解冻原因'),
          align: 'center',
          dataIndex: 'jdDesc'
        },
        {
          title: this.$t('解冻备注'),
          align: 'center',
          dataIndex: 'jdRemark'
        },
        {
          title: this.$t('创建人'),
          align: 'center',
          dataIndex: 'createBy_dictText'
        },
        {
          title: this.$t('创建日期'),
          align: 'center',
          dataIndex: 'createTime'
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark'
        },
        {
          title: this.$t('冻结单号'),
          align: 'center',
          dataIndex: 'attr1'
        },
        {
          title: this.$t('解冻单号'),
          align: 'center',
          dataIndex: 'attr3'
        },
        // {
        //   title: this.$t('解冻原因'),
        //   align: 'center',
        //   dataIndex: 'attr4'
        // },
        {
          title: this.$t('冻结凭证'),
          align: 'center',
          dataIndex: 'attr5'
        },
        {
          title: this.$t('解冻凭证'),
          align: 'center',
          dataIndex: 'attr6'
        },
        {
          title: this.$t('返回消息'),
          align: 'center',
          dataIndex: 'attr7'
        },
        {
          title: this.$t('冻结附件'),
          align: 'center',
          dataIndex: 'attr8',
          scopedSlots: { customRender: 'fileSlot' }
        },
        {
          title: this.$t('解冻附件'),
          align: 'center',
          dataIndex: 'attr9',
          scopedSlots: { customRender: 'fileSlot' }
        }
      ],
      url: {
        list: '/busi/busiStockFreeze/list',
        delete: '/busi/busiStockFreeze/delete',
        getStatusTotal: '/busi/busiStockFreeze/getStatusTotal',
        deleteBatch: '/busi/busiStockFreeze/deleteBatch',
        exportXlsUrl: '/busi/busiStockFreeze/exportXls',
        exportXlsUrl2: '/busi/busiStockFreeze/xlhexportXls',
        importExcelUrl: 'busi/busiStockFreeze/importExcel',
        importExcelUrl2: 'busi/busiStockFreeze/xlhimportExcel',
        DJSP: '/busi/busiStockFreeze/DJSP',
        JDSP: '/busi/busiStockFreeze/JDSP'
      },
      // 展开的行test
      expandedRowKeys: [],
      dictOptions: {},
      superFieldList: []
    }
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiStockFreezeList').then(res => {
      // console.log(res, 'aoaoaoaoao')
      this.imgUrl = res
    })
    this.loadData()
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
    },
    importExcelUrl2: function() {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl2}`
    }
  },
  methods: {
    handleExportXls2(fileName) {
      if (!fileName || typeof fileName !== 'string') {
        fileName = '导出文件'
      }
      const myparam = {}
      Object.assign(myparam, this.queryParam)
      for (const mkey in myparam) {
        if (myparam[mkey] != null && myparam[mkey] != '' && (myparam[mkey].indexOf('_nlike') == -1) && myparam[mkey].indexOf('*') == -1 && mkey != ('workClassDate') && mkey.indexOf('Time') == -1) {
          if (this.isAddPoint) {
            myparam[mkey] = '*' + myparam[mkey] + '*'
          } else {
            myparam[mkey] = myparam[mkey]
          }
        }
        if (myparam[mkey].indexOf('_nlike') != -1) {
          myparam[mkey] = myparam[mkey].split('_')[0]
        }
      }

      const param = { ...myparam }
      if (this.selectedRowKeys && this.selectedRowKeys.length > 0) {
        param.selections = this.selectedRowKeys.join(',')
      }
      console.log('导出参数', param)
      downFile(this.url.exportXlsUrl2, param).then((data) => {
        if (!data) {
          this.$message.warning(this.$t('文件下载失败'))
          return
        }
        if (typeof window.navigator.msSaveBlob !== 'undefined') {
          window.navigator.msSaveBlob(new Blob([data], { type: 'application/vnd.ms-excel' }), fileName + '.xls')
        } else {
          const url = window.URL.createObjectURL(new Blob([data], { type: 'application/vnd.ms-excel' }))
          const link = document.createElement('a')
          link.style.display = 'none'
          link.href = url
          link.setAttribute('download', fileName + '.xls')
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link) // 下载完成移除元素
          window.URL.revokeObjectURL(url) // 释放掉blob对象
        }
      })
    },

    dongjieshenpi(e) {
      this.dj = e
       const that = this
      that.$confirm({
        title: this.$t('确认操作'),
        content: this.$t('是否冻结审批?'),
        onOk: function() {
          that.loading1 = true
          postAction('/busi/busiStockFreeze/stockDJlw', {
            id: that.dj.id
          }).then((res) => {
            if (res.success) {
              that.loading1 = false
              that.$message.success(res.message)
              that.loadData()
            } else {
              that.loading1 = false
              that.$message.error(res.message)
            }
          })
        }
      })
    },

    jiedongshenpi(e) {
      if (e.attr3 == null || e.attr3 == '') {
        this.$message.error(this.$t('暂无法解冻，请先申请解冻'))
        return
      }
      this.jd = e
      const that = this
      that.$confirm({
        title: this.$t('确认操作'),
        content: this.$t('是否解冻审批?'),
        onOk: function() {
          that.loading1 = true
          postAction('/busi/busiStockFreeze/stockThawlw', {
            id: that.jd.id
          }).then((res) => {
            if (res.success) {
              that.loading1 = false
              that.$message.success(res.message)
              that.loadData()
            } else {
              that.loading1 = false
              that.$message.error(res.message)
            }
          })
        }
      })
    },

    statusTotal() {
      getAction(this.url.getStatusTotal).then(res => {
        if (res.success) {
          this.statusTotal1 = res.result
        }
      })
    },
    freezeBtn1() {
      if (!this.selectedRowKeys || this.selectedRowKeys.length == 0) {
        this.$message.error(this.$t('请选中需要冻结审批的库存'))
        return
      }
      const that = this
      this.busiStockFreeze.id = this.selectedRowKeys[0]
      const param = this.busiStockFreeze
      getAction(this.url.DJSP, param).then(res => {
        if (res.success) {
          that.$message.success(res.message)
        }
      })
    },
    freezeBtn2() {
      if (!this.selectedRowKeys || this.selectedRowKeys.length == 0) {
        this.$message.error(this.$t('请选中需要解冻审批的库存'))
        return
      }
      const that = this
      this.busiStockFreeze.id = this.selectedRowKeys[0]
      const param = this.busiStockFreeze
      getAction(this.url.JDSP, param).then(res => {
        if (res.success) {
          that.$message.success(res.message)
        }
      })
    },
    freezeBtn() {
      this.$refs.modalForm2.add()
      this.$refs.modalForm2.title = this.$t('冻结')
      this.$refs.modalForm2.disableSubmit = false
    },
    freezeRequest() {
      this.$refs.modalForm4.add()
      this.$refs.modalForm4.title = this.$t('冻结申请')
      this.$refs.modalForm4.disableSubmit = false
    },
    tabChange(active) {
      this.imStatus = active
      this.loadData()
    },
    loadData(arg) {
      this.statusTotal()
      if (!this.url.list) {
        this.$message.error(this.$t('请设置url.list属性!'))
        return
      }
      // 加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      const params = this.getQueryParams() // 查询条件

      let status = null
      if (this.imStatus == '全部') {
        status = null
      } else if (this.imStatus == '已冻结') {
        status = 0
      } else if (this.imStatus == '已解冻') {
        status = 1
      } else if (this.imStatus == '申请中') {
        status = -1
      }
      params.freezeStatus = status
      this.loading = true
      getAction(this.url.list, params).then(res => {
        if (res.success) {
          // update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          if (this.imStatus == '全部') {
            this.total = res.result.total
          } else if (this.imStatus == '已冻结') {
            this.total1 = res.result.total
          } else if (this.imStatus == '已解冻') {
            this.total2 = res.result.total
          } else if (this.imStatus == '申请中') {
            this.total3 = res.result.total
          }
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
          // update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    pushtosap() {
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn(this.$t('请至少选择一条数据'))
        return
      } else {
        this.Ids = []
        this.selectionRows.forEach((item) => {
          const choseId = {
            id: item.id
          }
          this.Ids.push(choseId)
        })
        console.log(this.Ids, '我是id和数量')
      }
      const that = this
      that.$confirm({
        title: this.$t('确认操作'),
        content: this.$t('是否推送SAP?'),
        onOk: function() {
          that.loading1 = true
          postAction('/push/lwPushItem/postdata', {
            list01: that.Ids,
            sourceType: 'djdjdd'
          }).then((res) => {
            if (res.success) {
              that.loading1 = false
              that.$message.success(res.message)
              that.loadData()
            } else {
              that.loading1 = false
              that.$message.error(res.message)
            }
          })
        }
      })
    },
    // qualityReason(){
    //   this.$refs.modalForm2.add();
    //   this.$refs.modalForm2.title = "品质原因";
    //   this.$refs.modalForm2.disableSubmit = false;
    // },
    // supplyReason(){
    //   this.$refs.modalForm2.add();
    //   this.$refs.modalForm2.title = "供应商原因";
    //   this.$refs.modalForm2.disableSubmit = false;
    // },
    // macReason(){
    //   this.$refs.modalForm2.add();
    //   this.$refs.modalForm2.title = "设变原因";
    //   this.$refs.modalForm2.disableSubmit = false;
    // },
    validReason() {
      this.$refs.modalForm1.add()
      this.$refs.modalForm1.title = this.$t('效期原因')
      this.$refs.modalForm1.disableSubmit = false
    },
    // otherReason(){
    //   this.$refs.modalForm2.add();
    //   this.$refs.modalForm2.title = "其他原因";
    //   this.$refs.modalForm2.disableSubmit = false;
    // },
    stockThaw() {
      if (!this.selectedRowKeys || this.selectedRowKeys.length == 0) {
        this.$message.error(this.$t('请选中需要解冻的库存'))
        return
      }
      this.$refs.modalForm3.add(this.selectedRowKeys)
      this.$refs.modalForm3.title = this.$t('库存解冻')
      this.$refs.modalForm3.disableSubmit = false
    },
    close() {
      this.onClearSelected()
      this.loadData()
    },
    initDictConfig() {
    },
    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    getSuperFieldList() {
      const fieldList = []
      fieldList.push({
        type: 'popup',
        value: 'goodsNo',
        text: '物料件号',
        popup: { code: 'base_goods', field: 'goods_no', orgFields: 'goods_no', destFields: 'goodsNo' }
      })
      fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'suplyCode', text: '供应商代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'suplyName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storTypeNo', text: '存储类型代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storTypeName', text: '存储类型名称', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isXuni', text: '是否虚拟件', dictCode: 'is_select' })
      fieldList.push({
        type: 'popup',
        value: 'storageCode',
        text: '库位编码',
        popup: { code: '', field: '', orgFields: '', destFields: '' }
      })
      fieldList.push({ type: 'BigDecimal', value: 'stockNum', text: '库存数量', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'useableNum', text: '可用数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'freezeStatus', text: '冻结状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'useType', text: '生产日期', dictCode: '' })
      fieldList.push({ type: 'string', value: 'produceBatchNo', text: '生产批次', dictCode: '' })
      fieldList.push({
        type: 'popup',
        value: 'unit',
        text: '单位',
        popup: { code: '', field: '', orgFields: '', destFields: '' }
      })
      fieldList.push({ type: 'string', value: 'storageType', text: '库存类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'stackNo', text: '载具码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'freezeType', text: '冻结类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
      fieldList.push({ type: 'datetime', value: 'freezeTime', text: '冻结时间' })
      fieldList.push({ type: 'string', value: 'freezeUser', text: '冻结人', dictCode: '' })
      fieldList.push({ type: 'datetime', value: 'jdTime', text: '解冻时间' })
      fieldList.push({ type: 'string', value: 'jdUser', text: '解冻人', dictCode: '' })
      fieldList.push({ type: 'string', value: 'jdDesc', text: '解冻原因', dictCode: '' })
      fieldList.push({ type: 'string', value: 'jdRemark', text: '解冻备注', dictCode: '' })
      this.superFieldList = fieldList
    },
    traceBack(record) {
      console.log(record.freezeType, '我是record')
      this.$refs.print.show(record.freezeType, record.goodsNo)
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
