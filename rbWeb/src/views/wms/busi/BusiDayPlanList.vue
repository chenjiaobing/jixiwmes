<template>
  <a-card :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.supCusCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="供应商名称">
              <a-input placeholder="请输入供应商名称" v-model="queryParam.supCusName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input :placeholder="$t('请输入物料件号')" v-model="queryParam.partCode"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="是否删除">
                <j-dict-select-tag placeholder="请选择是否删除" v-model="queryParam.vimPostt" dictCode="is_del_day_plan"/>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('新车件')">
                <j-dict-select-tag v-model="queryParam.otherId" dictCode="is_xc" :placeholder="$t('请选择是否新车件')" />
              </a-form-item>
            </a-col>
            <a-col :xl="10" :lg="14" :md="12" :sm="24">
              <a-form-item :label="$t('需求日期')">
                <j-date
                  :placeholder="$t('请选择开始日期')"
                  class="query-group-cust"
                  dateFormat="YYYY-MM-DD"
                  v-model="queryParam.arriDate_begin"
                ></j-date>
                <span class="query-group-split-cust"></span>
                <j-date
                  :placeholder="$t('请选择结束日期')"
                  class="query-group-cust"
                  dateFormat="YYYY-MM-DD"
                  v-model="queryParam.arriDate_end"
                ></j-date>
              </a-form-item>
            </a-col>

            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('计划类型')">
                <j-search-select-tag
                  v-model="queryParam.planType"
                  dict="sap_plan_type"
                  :placeholder="$t('请选择计划类型')"
                >
                </j-search-select-tag>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('来料类型')">
                <j-search-select-tag
                  v-model="queryParam.imGoodsType"
                  dict="im_Goods_Type"
                  :placeholder="$t('请选择来料类型')"
                >
                </j-search-select-tag>
              </a-form-item>
            </a-col>

            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('采购计划号')">
                <a-input :placeholder="$t('请输入计划号')" v-model="queryParam.planId"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('物料分类编号')">
                <a-input :placeholder="$t('请输入物料分类编号')" v-model="queryParam.refuReas"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="部品名称">
                <a-input placeholder="请输入部品名称" v-model="queryParam.partName"></a-input>
              </a-form-item>
          </a-col>-->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="工位地址">
                <a-input placeholder="请输入工位地址" v-model="queryParam.staCode"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="10" :lg="11" :md="12" :sm="24">
              <a-form-item label="到货日期">
                <j-date placeholder="请选择开始日期" class="query-group-cust" v-model="queryParam.arriDate_begin"></j-date>
                <span class="query-group-split-cust"></span>
                <j-date placeholder="请选择结束日期" class="query-group-cust" v-model="queryParam.arriDate_end"></j-date>
              </a-form-item>
          </a-col>-->
            <!-- <a-col :xl="10" :lg="11" :md="12" :sm="24">
              <a-form-item label="到货时间">
                <a-input placeholder="请输入最小值" class="query-group-cust" v-model="queryParam.arriTime_begin"></a-input>
                <span class="query-group-split-cust"></span>
                <a-input placeholder="请输入最大值" class="query-group-cust" v-model="queryParam.arriTime_end"></a-input>
              </a-form-item>
          </a-col>-->
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="包装型号">
                <a-input placeholder="请输入包装型号" v-model="queryParam.pallModel"></a-input>
              </a-form-item>
          </a-col>-->
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="仓储客户代码">
                <a-input placeholder="请输入仓储客户代码" v-model="queryParam.whCusCode"></a-input>
              </a-form-item>
            </a-col> -->

            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="分线工位代码">
                <a-input placeholder="请输入分线工位代码" v-model="queryParam.branLocaCode"></a-input>
              </a-form-item>
            </a-col> -->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('计划员')">
                <a-input :placeholder="$t('请输入计划员')" v-model="queryParam.planMen"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('备注')">
                <a-input placeholder="请输入备注" v-model="queryParam.remark"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="12" :sm="24">
              <a-form-item >
                 <j-super-query2
                    :fieldList="superFieldList"
                    ref="superQueryModal"
                    @handleSuperQuery="handleSuperQuery"
                  />
              </a-form-item>
            </a-col> -->
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="是否无效">
                <j-dict-select-tag placeholder="请选择是否无效" v-model="queryParam.isInvalid" dictCode="is_select"/>
              </a-form-item>
            </a-col>-->
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="拒绝原因">
                <a-input placeholder="请输入拒绝原因" v-model="queryParam.refuReas"></a-input>
              </a-form-item>
            </a-col>-->
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="收货地址">
                <a-input placeholder="请输入收货地址" v-model="queryParam.imAddr"></a-input>
              </a-form-item>
            </a-col>-->
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="生产线工段">
                <a-input placeholder="请输入生产线工段" v-model="queryParam.proLineSect"></a-input>
              </a-form-item>
            </a-col>-->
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
      <!-- <j-super-query2
          :fieldList="superFieldList"
          ref="superQueryModal"
          @handleSuperQuery="handleSuperQuery"
        />
        <a-button type="primary" @click="searchQuery" icon="search" tyle="margin-bottom:10px">{{$t('查询')}}</a-button>
        <a-button
          type="primary"
          @click="searchReset"
          icon="reload"
          style="margin-left: 8px;margin-bottom:10px"
        >{{$t('重置')}}</a-button> -->
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button
        @click="generateOm"
        :loading="loading1"
        type="primary"
        v-has="'admin:rjhMerGene'"
        icon="plus">{{ $t('合并生成出库单') }}</a-button>
      <a-button
        @click="generateOm2"
        type="primary"
        v-has="'admin:rjhMerGene2'"
        icon="plus"
        :loading="loading1">{{ $t('合并出库') }}</a-button>
      <a-button
        @click="cancelPlans"
        :loading="loading1"
        type="primary"
        icon="plus">{{ $t('取消计划') }}</a-button>
      <a-button
        @click="handleAdd"
        v-has="'admin:rjhAdd'"
        type="primary"
        icon="plus">{{ $t('新增') }}</a-button>
      <a-button
        type="primary"
        v-has="'admin:rjhExp'"
        icon="download"
        @click="handleExportSetXls('日计划')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import" v-has="'admin:rjhImp'">{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      />
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>-->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:rjhClear'">{{ $t('清空') }}</a>
      </div>

      <a-tabs @change="tabChange" defaultActiveKey="未生成">
        <a-tab-pane :tab="$t('未生成')+'('+statusTotal1.wsc+')'" key="未生成">
          <e-table
            headingCode="BusiDayPlanList"
            ref="table"
            size="middle"
            bordered

            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
            @change="handleTableChange"
            @setChange="handleSetChange"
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
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:rjhDwLoad'"
              >{{ $t('下载') }}</a-button>
            </template>

            <span slot="action" slot-scope="text, record">
              <a @click="cancelPlan(record)" v-has="'admin:rjhCp'">{{ $t('取消计划') }}</a>
              <a-divider type="vertical" />
              <a @click="getFlInfo(record)">{{ $t('选择生产批次') }}</a>
              <!-- <a-divider type="vertical" /> -->
              <!-- <a-popconfirm title="确定生成发料吗?" @confirm="() => generateTask(record)">
                <a>生成发料</a>
              </a-popconfirm> -->
              <a-divider type="vertical" v-has="'admin:rjhCp'"/>
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <a-divider type="vertical" v-has="'admin:rjhCp'"/>
              <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
            </span>
          </e-table>
        </a-tab-pane>
        <a-tab-pane :tab="$t('未完成')+'('+statusTotal1.wwc+')'" key="未完成">
          <e-table
            headingCode="BusiDayPlanList"
            ref="table"
            size="middle"
            bordered

            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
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
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:rjhDwLoad'"
              >{{ $t('下载') }}</a-button>
            </template>

            <span slot="action" slot-scope="text, record">
              <a @click="cancelPlan(record)" v-has="'admin:rjhCp'">{{ $t('取消计划') }}</a>
              <!-- <a-divider type="vertical" /> -->
              <!-- <a-popconfirm title="确定生成发料吗?" @confirm="() => generateTask(record)">
                <a>生成发料</a>
              </a-popconfirm> -->
              <a-divider type="vertical" v-has="'admin:rjhCp'"/>
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            </span>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已完成')+'('+statusTotal1.ywc+')'" key="已完成">
          <e-table
            headingCode="BusiDayPlanList"
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"

            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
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
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:rjhDwLoad'"
              >{{ $t('下载') }}</a-button>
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

        <a-tab-pane :tab="$t('部分取消')+'('+statusTotal1.bfqx+')'" key="部分取消">
          <e-table
            headingCode="BusiDayPlanList"
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"

            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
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
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:rjhDwLoad'"
              >{{ $t('下载') }}</a-button>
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

        <a-tab-pane :tab="$t('已取消')+'('+statusTotal1.yqx+')'" key="已取消">
          <e-table
            headingCode="BusiDayPlanList"
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"

            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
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
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:rjhDwLoad'"
              >{{ $t('下载') }}</a-button>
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
      :title="$t('取消计划')"
      @ok="handelModal"
      @cancel="cancelModal"
      :confirmLoading="confirmLoading"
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
    <a-modal
      :visible="visibleGenerate"
      :title="$t('选择波次')"
      @cancel="cancelGenerate"
    >
      <a-row>
        <a-col :span="24">
          <a-form-model-item :label="$t('波次')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" >
            <j-dict-select-tag style="width:100%" v-model="queryParam.bcid" :placeholder="$t('请选择波次')" dictCode="conf_wave,bc_name,id" />
            <!-- <j-popup
              v-model="queryParam.bcid"
              code="conf_wave"
              org-fields="id"
              dest-fields="id"
              field="id"/> -->
          </a-form-model-item>
        </a-col>
      </a-row>
      <template #footer>
        <a-button key="back" @click="cancelGenerate">{{ $t('取消') }}</a-button>
        <a-button key="submit" type="primary" :loading="loading1" @click="handelGenerate">{{ $t('确定') }}</a-button>
      </template>
    </a-modal>
    <busi-day-plan-modal ref="modalForm" @ok="modalFormOk"></busi-day-plan-modal>
    <busi-om-kc-modal ref="modalForm1" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiDayPlanModal from './modules/BusiDayPlanModal'
import BusiOmKcModal from './modules/BusiOmKcModal'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'

export default {
  name: 'BusiDayPlanList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BusiDayPlanModal,
    OperateGuidance,
    BusiOmKcModal
  },
  data() {
    return {
      labelCol: {
        xs: { span: 24 },
        sm: { span: 10 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 14 }
      },
      labelCol2: {
        xs: { span: 24 },
        sm: { span: 5 }
      },
      wrapperCol2: {
        xs: { span: 24 },
        sm: { span: 14 }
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
        // {
        //   title: this.$t('ID'),
        //   align: 'center',
        //   dataIndex: 'otherId'
        // },
        // {
        //   title: this.$t('是否审核'),
        //   align: 'center',
        //   dataIndex: 'isShenhe_dictText'
        // },
        // {
        //   title: this.$t('生产日期'),
        //   align: 'center',
        //   dataIndex: 'proDate',
        //   customRender: function(text) {
        //     return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
        //   }
        // },
        // {
        //   title: this.$t('是否打印'),
        //   align: 'center',
        //   dataIndex: 'isPrint_dictText'
        // },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'left',
          scopedSlots: { customRender: 'action' }
        },
        // {
        //   title: this.$t('仓库代码'),
        //   align: 'center',
        //   dataIndex: 'whCusCode'
        // },
        // {
        //   title: this.$t('工厂'),
        //   align: 'center',
        //   dataIndex: 'facName_dictText'
        // },
        {
          title: this.$t('采购计划单号'),
          align: 'center',
          dataIndex: 'planId'
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'supCusCode'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'supCusName'
        },
        {
          title: this.$t('物料件号'),
          align: 'center',
          dataIndex: 'partCode'
        },
        // {
        //   title: this.$t('自编号'),
        //   align: 'center',
        //   dataIndex: 'xkGoodsNo'
        // },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'partName'
        },
        {
          title: this.$t('计划数量'),
          align: 'center',
          dataIndex: 'num'
        },
        {
          title: this.$t('取消数量'),
          align: 'center',
          dataIndex: 'clearNum'
        },
        // {
        //   title: this.$t('需求日期'),
        //   align: 'center',
        //   dataIndex: 'needTime',
        //   customRender: function(text) {
        //     return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
        //   }
        // },
        // {
        //   title: this.$t('货运代理'),
        //   align: 'center',
        //   dataIndex: 'hyProxy'
        // },
        // {
        //   title: this.$t('货运代理名称'),
        //   align: 'center',
        //   dataIndex: 'hyProxyName'
        // },
        // {
        //   title: this.$t('交货日期'),
        //   align: 'center',
        //   dataIndex: 'arriTime'
        // },
         {
          title: this.$t('计划员'),
          align: 'center',
          dataIndex: 'planMen'
        },
        {
          title: this.$t('上线时间'),
          align: 'center',
          dataIndex: 'dhTime'
        },
        // {
        //   title: this.$t('到货地点'),
        //   align: 'center',
        //   dataIndex: 'facAddr'
        // },
         {
          title: this.$t('上线日期'),
           align: 'center',
          dataIndex: 'arriDate'
        },
        // {
        //   title: this.$t('发料时间'),
        //   align: 'center',
        //   dataIndex: 'faliaoDate'
        // },
        // {
        //   title: this.$t('提前准备时间(时)'),
        //   align: 'center',
        //   dataIndex: 'tqzbDate'
        // },
        {
          title: this.$t('创建日期'),
          align: 'center',
          // dataIndex: 'datee',
          dataIndex: 'createTime'
          // customRender: function(text) {
          //   return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          // }
        },
        {
          title: this.$t('创建人'),
          align: 'center',
          // dataIndex: 'planMen',
          dataIndex: 'createBy'
        },
        {
          title: this.$t('是否删除'),
          align: 'center',
          dataIndex: 'vimPostt'
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark'
        },

        {
          title: this.$t('新车件'),
          align: 'center',
          dataIndex: 'otherId'
        },
        // {
        //   title: this.$t('是否已生成任务'),
        //   align: 'center',
        //   dataIndex: 'isGenerate'
        // },
        // {
        //   title: this.$t('序号'),
        //   align: 'center',
        //   dataIndex: 'xuHao'
        // },
        // {
        //   title: this.$t('VMI岗位'),
        //   align: 'center',
        //   dataIndex: 'vimPostt'
        // },
        // {
        //   title: this.$t('条形码编码'),
        //   align: 'center',
        //   dataIndex: 'barCode'
        // },
        // {
        //   title: this.$t('计量单位'),
        //   align: 'center',
        //   dataIndex: 'meaUnit'
        // },
         {
           title: this.$t('工位代码'),
           align: 'center',
           dataIndex: 'staCode'
         }

        // {
        //   title: this.$t('取消数量'),
        //   align: 'center',
        //   dataIndex: 'clearNum'
        // },
        // {
        //   title: this.$t('包装标准量'),
        //   align: 'center',
        //   dataIndex: 'pallStadNum'
        // },
        // {
        //   title: this.$t('箱数'),
        //   align: 'center',
        //   dataIndex: 'boxs'
        // },
        // {
        //   title: this.$t('起始箱数'),
        //   align: 'center',
        //   dataIndex: 'startBoxs'
        // },
        // {
        //   title: this.$t('结束箱数'),
        //   align: 'center',
        //   dataIndex: 'endBoxs'
        // },
        // {
        //   title: this.$t('拆包数量'),
        //   align: 'center',
        //   dataIndex: 'unpackNum'
        // },
        // {
        //   title: this.$t('配送线路及物料类别'),
        //   align: 'center',
        //   dataIndex: 'deliLine'
        // },
        // {
        //   title: this.$t('包装型号'),
        //   align: 'center',
        //   dataIndex: 'pallModel'
        // },
        // {
        //   title: this.$t('计划序号'),
        //   align: 'center',
        //   dataIndex: 'planXu'
        // },
        // {
        //   title: this.$t('分线工位代码'),
        //   align: 'center',
        //   dataIndex: 'branLocaCode'
        // },
        // {
        //   title: this.$t('说明'),
        //   align: 'center',
        //   dataIndex: 'explainDes'
        // },
        // {
        //   title: this.$t('备注'),
        //   align: 'center',
        //   dataIndex: 'remark'
        // },
        // {
        //   title: this.$t('是否终止计划'),
        //   align: 'center',
        //   dataIndex: 'isEndPlan_dictText'
        // },
        // {
        //   title: this.$t('是否无效'),
        //   align: 'center',
        //   dataIndex: 'isInvalid_dictText'
        // },
        // {
        //   title: this.$t('拒绝原因'),
        //   align: 'center',
        //   dataIndex: 'refuReas'
        // },
        // {
        //   title: this.$t('打印时间'),
        //   align: 'center',
        //   dataIndex: 'printTime'
        // },
        // {
        //   title: this.$t('收货地址'),
        //   align: 'center',
        //   dataIndex: 'imAddr'
        // },
        // {
        //   title: this.$t('RDC岗位'),
        //   align: 'center',
        //   dataIndex: 'rdcPostt'
        // },
        // {
        //   title: this.$t('生产线工段'),
        //   align: 'center',
        //   dataIndex: 'proLineSect'
        // },
        // {
        //   title: this.$t('异常数量'),
        //   align: 'center',
        //   dataIndex: 'abnorNum'
        // }
      ],
      url: {
        list: '/busi/busiDayPlan/list',
        delete: '/busi/busiDayPlan/delete',
        getStatusTotal: '/busi/busiDayPlan/getStatusTotal',
        deleteBatch: '/busi/busiDayPlan/deleteBatch',
        exportXlsUrl: '/busi/busiDayPlan/exportXls',
        importExcelUrl: 'busi/busiDayPlan/importExcel',
        cancelPlan: '/busi/busiDayPlan/cancelPlan'
      },
      expandedRowKeys: [],
      dictOptions: {},
      superFieldList: [],
      cancelNum: 0,
      planNum: 0,
      confirmLoading: false,
      statusTotal1: {}
    }
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiDayPlanList').then(res => {
      console.log(res, 'aoaoaoaoao')
      this.imgUrl = res
    })
    this.loadData()
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    searchQuery() {
      const superQueryModalREF = this.$refs.superQueryModal
      const params = superQueryModalREF.removeEmptyObject(superQueryModalREF.queryParamsModel)
      console.log(params)
      const params2 = []
      params.map((item, index) => {
        if (item.field && item.val) {
          params2.push(item)
        }
      })
      const matchType = superQueryModalREF.matchType
      if (params2.length == 0) {
        this.superQueryParams = ''
        this.superQueryFlag = false
      } else {
        this.superQueryFlag = true
        this.superQueryParams = JSON.stringify(params2)
        this.superQueryMatchType = matchType
      }
      this.loadData(1)
    },
    statusTotal() {
      getAction(this.url.getStatusTotal).then(res => {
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
      this.$refs.modalForm1.title = '库存信息'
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
      // 加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      const params = this.getQueryParams() // 查询条件
      this.queryParam.status = this.imStatus
      params.status = this.imStatus
      this.loading = true
      getAction(this.url.list, params).then(res => {
        if (res.success) {
          // update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          if (this.imStatus == '未生成') {
            this.total1 = res.result.total
          } else if (this.imStatus == '未完成') {
            this.total2 = res.result.total
          } else if (this.imStatus == '已完成') {
            this.total3 = res.result.total
          } else if (this.imStatus == '部分取消') {
            this.total4 = res.result.total
          } else if (this.imStatus == '已取消') {
            this.total5 = res.result.total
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
    generateTask(item) {
      getAction('/busi/busiDayPlan/generateTask', {
        id: item.id
      }).then(res => {
        if (res.success) {
          this.$message.success(res.message)
        } else {
          this.$message.error(res.message)
        }
      })
    },
    handelModal() {
      this.confirmLoading = true
      if (this.cancelNum > 0) {
        this.cancelNum = -this.cancelNum
      }
      getAction(this.url.cancelPlan, {
        id: this.planId,
        cancelNum: this.cancelNum
      }).then(res => {
        if (res.success) {
          this.cancelModal()
          this.loadData()
          this.$message.success(res.message)
        } else {
          this.$message.warning(res.message)
        }
          this.confirmLoading = false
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
    cancelPlans() {
      postAction('/busi/busiDayPlan/cancelPlans', {
          id: this.selectedRowKeys.join(',')
      }).then(res => {
        if (res.success) {
          this.$message.success(res.message)
        } else {
          this.$message.warning(res.message)
        }
      })
    },
    generateOm2() {
      this.visibleGenerate = true
    },
    handelGenerate() {
      if (!this.queryParam.bcid) return this.$message.error('请选择波次')
      const that = this
      that.loading1 = true
      const arr = []
      this.selectionRows.map((item, index) => {
        arr.push(item.omsOrderid)
      })
      if (arr.length > 0) {
        this.queryParam.selections = arr.join(',')
      }
      getAction('/busi/busiDayPlan/generateOm2', this.queryParam).then(res => {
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
      const that = this
      this.$confirm({
        title: this.$t('提示'),
        content: this.$t('确认生成 ?'),
        onOk() {
          that.loading1 = true
          postAction('/busi/busiDayPlan/generateOm1', {
            id: that.selectedRowKeys.join(',')
          }).then(res => {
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
        onCancel() {}
      })
    },
    initDictConfig() {},
    getSuperFieldList() {
      const fieldList = []
      // fieldList.push({ type: 'string', value: 'otherId', text: 'ID', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'isShenhe', text: '是否审核', dictCode: 'is_select' })
      fieldList.push({ type: 'string', value: 'planId', text: '计划编号', dictCode: '' })
      fieldList.push({ type: 'date', value: 'proDate', text: '生产日期' })
      // fieldList.push({ type: 'string', value: 'isPrint', text: '是否打印', dictCode: 'is_select' })
      // fieldList.push({ type: 'string', value: 'isRefuse', text: '是否拒绝', dictCode: 'is_select' })
      fieldList.push({ type: 'date', value: 'needTime', text: '需求日期' })
      // fieldList.push({ type: 'date', value: 'datee', text: '日期' })
      // fieldList.push({ type: 'string', value: 'noo', text: '编号', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'xuHao', text: '序号', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'facName', text: '工厂名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'partCode', text: '部品代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'partName', text: '部品名称', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'vimPostt', text: 'VMI岗位', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'barCode', text: '条形码编码', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'meaUnit', text: '计量单位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'staCode', text: '工位地址', dictCode: '' })
      // fieldList.push({ type: 'date', value: 'arriDate', text: '到货日期' })
      fieldList.push({ type: 'string', value: 'arriTime', text: '到货时间', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'num', text: '数量', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'pallStadNum', text: '包装标准量', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'boxs', text: '箱数', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'startBoxs', text: '起始箱数', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'endBoxs', text: '结束箱数', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'unpackNum', text: '拆包数量', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'deliLine', text: '配送线路及物料类别', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'pallModel', text: '包装型号', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'whCusCode', text: '仓储客户代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supCusCode', text: '供货客户代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supCusName', text: '供货供应商名称', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'planXu', text: '计划序号', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'branLocaCode', text: '分线工位代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'planMen', text: '计划员', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'explainDes', text: '说明', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'isEndPlan', text: '是否终止计划', dictCode: 'is_select' })
      // fieldList.push({ type: 'string', value: 'isInvalid', text: '是否无效', dictCode: 'is_select' })
      // fieldList.push({ type: 'string', value: 'refuReas', text: '拒绝原因', dictCode: '' })
      // fieldList.push({ type: 'datetime', value: 'printTime', text: '打印时间' })
      // fieldList.push({ type: 'string', value: 'imAddr', text: '收货地址', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'rdcPostt', text: 'RDC岗位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'proLineSect', text: '生产线工段', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'abnorNum', text: '异常数量', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
