import LicenseKeyboard from "*.vue";

<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('计划编号')">
              <a-input v-model="queryParam.planNo" :placeholder="$t('请输入计划编号')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('加工编号')">
              <a-input v-model="queryParam.workNo" :placeholder="$t('请输入加工编号')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('投料仓库')">
              <a-input v-model="queryParam.whNo" :placeholder="$t('请输入投料仓库')" />
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('收货仓库')">
                <a-input v-model="queryParam.attr2" :placeholder="$t('请输入收货仓库')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('加工件号')">
                <a-input v-model="queryParam.workGoodsNo" :placeholder="$t('请输入加工件号')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('件号名称')">
                <a-input v-model="queryParam.goodsName" :placeholder="$t('请输入件号名称')" />
              </a-form-item>
            </a-col>
            <a-col :xl="10" :lg="14" :md="12" :sm="24">
              <a-form-item :label="$t('创建日期')">
                <j-date
                  :placeholder="$t('请选择开始时间')"
                  class="query-group-cust"
                  dateFormat="YYYY-MM-DD HH:mm:ss"
                  v-model="queryParam.createTime_begin"></j-date>
                <span class="query-group-split-cust"></span>
                <j-date
                  :placeholder="$t('请选择结束时间')"
                  class="query-group-cust"
                  dateFormat="YYYY-MM-DD HH:mm:ss"
                  v-model="queryParam.createTime_end"></j-date>
              </a-form-item>
            </a-col>
            <a-col :xl="3" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('创建人')">
                <a-input v-model="queryParam.createBy" :placeholder="$t('请输入')" />
              </a-form-item>
            </a-col>
            <a-col :xl="10" :lg="14" :md="12" :sm="24">
              <a-form-item :label="$t('计划生产时间')">
                <j-date
                  :placeholder="$t('请选择开始时间')"
                  class="query-group-cust"
                  dateFormat="YYYY-MM-DD HH:mm:ss"
                  v-model="queryParam.planTime_begin"></j-date>
                <span class="query-group-split-cust"></span>
                <j-date
                  :placeholder="$t('请选择结束时间')"
                  class="query-group-cust"
                  dateFormat="YYYY-MM-DD HH:mm:ss"
                  v-model="queryParam.planTime_end"></j-date>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('加工车间')">
                <a-input v-model="queryParam.workFarm" :placeholder="$t('请输入加工车间')" />
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="5" :lg="7" :md="8" :sm="24">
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
      <a-button type="primary" v-has="'admin:jiagongAdd'" icon="plus" @click="handleAdd">{{ $t('新增') }}</a-button>
      <a-button
        type="primary"
        v-has="'admin:jiagongExp'"
        icon="download"
        @click="handleExportXls('加工主表')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import" v-has="'admin:jiagongImp'">{{ $t('导入') }}</a-button>
      </a-upload>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelkouliaoUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import" v-has="'admin:jiagongkouliaoImp'">{{ $t('导入扣料') }}</a-button>
      </a-upload>

      <a-button type="primary" icon @click="generatePldTask" :loading="loadingPLd" v-has="'admin:batchPld'">{{
        $t('生成配料单')
      }}
      </a-button>

      <a-button type="primary" icon @click="generateFlTask" :loading="loading1" v-has="'admin:batchom'">{{
        $t('生成发料任务并完成')
      }}
      </a-button>

      <a-button type="primary" icon @click="generatexjTask" :loading="loading3" v-has="'admin:batchom'">{{
        $t('下架')
      }}
      </a-button>
      <a-button type="primary" icon @click="generateSAPTask" :loading="loading2" v-has="'admin:batchSAP'">{{
        $t('推送')
      }}
      </a-button>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel" v-has="'admin:batchdelbusiwork'">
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

    <div class="hqts">
      <a-modal
        id="htqsmodal"
        width="40%"
        :form="formCJHT"
        :visible="visibleCJHT"
        @ok="handleOkCJHT"
        @cancel="handleCancelCJHT">
        <p>装箱</p>
        <a-form :form="formCJHT" :label-col="labelCol" :wrapper-col="wrapperCol">
          <a-row type="flex" justify="space-between" :gutter="16">
            <a-col :span="12">
              <a-form-item label="物料编码">
                <a-input v-model="formCJHT.workGoodsNo" disabled />
              </a-form-item>
            </a-col>
            <a-col :span="12">
              <a-form-item label="物料描述">
                <a-input v-model="formCJHT.goodsName" disabled />
              </a-form-item>
            </a-col>
          </a-row>
          <a-row type="flex" justify="space-between" :gutter="16">
            <a-col :span="12">
              <a-form-item label="工单号">
                <a-input v-model="formCJHT.workNo" disabled />
              </a-form-item>
            </a-col>
            <a-col :span="12">
              <a-form-item label="加工数量">
                <a-input v-model="formCJHT.planNum" disabled />
              </a-form-item>
            </a-col>
          </a-row>

          <a-row type="flex" justify="space-between" :gutter="16">
            <a-col :span="12">
              <a-form-item label="收货数量">
                <a-input v-model="formCJHT.imNum" type="Number" placeholder="请输入收货数量" />
              </a-form-item>
            </a-col>
            <a-col :span="12">
              <a-form-item label="每箱数量">
                <a-input v-model="formCJHT.everyBoxNum" type="Number" placeholder="请输入每箱数量" />
              </a-form-item>
            </a-col>
          </a-row>
          <a-row type="flex" justify="space-between" :gutter="16">
            <a-col :span="12">
              <a-form-item label="工厂">
                <a-input v-model="formCJHT.werks" placeholder="请输入工厂" />
              </a-form-item>
            </a-col>
            <a-col :span="12">
              <a-form-item label="库存地点">
                <a-input v-model="formCJHT.lgort" placeholder="请输入库存地点" />
              </a-form-item>
            </a-col>
          </a-row>
          <a-row type="flex" justify="space-between" :gutter="16">
            <a-col :span="12">
              <a-form-item label="生产批次">
                <a-input v-model="formCJHT.proBatchNo" placeholder="请输入生产批次" />
              </a-form-item>
            </a-col>
            <a-col :span="12">
              <a-form-item label="生产日期">
                <a-input v-model="formCJHT.imBatchNo" placeholder="请输入生产日期" />
              </a-form-item>
            </a-col>
          </a-row>

          <a-form-item label="id" hidden>
            <a-input v-model="formCJHT.id" placeholder="id" />
          </a-form-item>

        </a-form>
      </a-modal>
    </div>

    <!-- table区域 begin -->
    <div>
      <a-alert type="info" showIcon style="margin-bottom: 16px;">
        <template slot="message">
          <span>{{ $t('已选择') }}</span>
          <a style="font-weight: 600;padding: 0 4px;">{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:jiagongClear'">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <a-tabs @change="tabChange" defaultActiveKey="未完成">
        <a-tab-pane :tab="$t('未完成') + '(' + statusTotal1.wwc + ')'" key="未完成">
          <e-table
            headingCode="BusiWorkList"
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
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand"
            @change="handleTableChange"
            @setChange="handleSetChange">
            <!-- 内嵌table区域 begin -->
            <template slot="expandedRowRender" slot-scope="record">
              <a-tabs tabPosition="top" class="infoTabsTable">
                <a-tab-pane :tab="$t('加工用料详细')" key="busiWorkInfo" forceRender>
                  <busi-work-info-sub-table :record="record" />
                </a-tab-pane>
                <a-tab-pane :tab="$t('工艺详细')" key="busiProcessInfo" forceRender>
                  <busi-process-info-sub-table :record="record" />
                </a-tab-pane>
                <a-tab-pane :tab="$t('工单操作记录')" key="busiWorkLogInfo" forceRender>
                  <busi-work-log-info-sub-table :record="record" />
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
                v-has="'admin:jiagongDwLoad'">
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <a-dropdown>
                <a class="ant-dropdown-link" v-has="'admin:rukuPr'">
                  {{ $t('打印') }}
                  <a-icon type="down" v-has="'admin:rukuPr'" />
                </a>
                <a-menu slot="overlay">
                  <a-menu-item v-has="'admin:rukuPrRko'">
                    <a @click="printIm(record)">{{ $t('打印加工单') }}</a>
                  </a-menu-item>
                  <a-menu-item>
                    <a @click="printIm2(record)">{{ $t('打印工艺单') }}</a>
                  </a-menu-item>
                  <a-menu-item v-has="'admin:fzprjgd'">
                    <a @click="printIm1(record)">{{ $t('自定义加工单') }}</a>
                  </a-menu-item>
                </a-menu>
              </a-dropdown>
              <a-divider type="vertical" />
              <a-popconfirm :title="$t('确定编辑?')" v-has="'admin:jiagongEdit'" @confirm="() => handleEdit(record)">
                <a>{{ $t('编辑') }}</a>
              </a-popconfirm>
              <!--          <a @click="handleEdit(record)" v-has="'admin:jiagongEdit'">{{$t('编辑')}}</a>-->
              <a-divider type="vertical" v-has="'admin:jiagongEdit'" />
              <a-popconfirm :title="$t('确定装箱?')" v-has="'admin:jiagongEdit'" @confirm="() => showModalCJHT(record.id)">
                <a>{{ $t('装箱') }}</a>
              </a-popconfirm>
              <!--         <a @click="showModalCJHT(record.id)" v-has="'admin:jiagongEdit'">{{$t('装箱')}}</a>-->
              <a-divider type="vertical" v-has="'admin:jiagongEdit'" />
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <a-divider type="vertical" v-has="'admin:jiagongCjgp'" />
              <a-popconfirm title="确定取消加工计划吗?" @confirm="() => handleDelete(record.id)">
                <a v-has="'admin:jiagongCjgp'">取消加工计划</a>
              </a-popconfirm>
            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已完成') + '(' + statusTotal1.ywc + ')'" key="已完成">
          <e-table
            headingCode="BusiWorkList"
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
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand"
            @change="handleTableChange">

            <!-- 内嵌table区域 begin -->
            <template slot="expandedRowRender" slot-scope="record">
              <a-tabs tabPosition="top">
                <a-tab-pane :tab="$t('加工用料详细')" key="busiWorkInfo" forceRender>
                  <busi-work-info-sub-table :record="record" />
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
                <img v-else :src="getImgView(text)" alt="" style="max-width:80px;height:25px;" />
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
                v-has="'admin:jiagongDwLoad'">
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->
              <!-- <a-divider type="vertical"/> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm> -->

            </template>
          </e-table>
        </a-tab-pane>
        <a-tab-pane :tab="$t('部分取消') + '(' + statusTotal1.bfqx + ')'" key="部分取消">
          <e-table
            headingCode="BusiWorkList"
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
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand"
            @change="handleTableChange">

            <!-- 内嵌table区域 begin -->
            <template slot="expandedRowRender" slot-scope="record">
              <a-tabs tabPosition="top">
                <a-tab-pane :tab="$t('加工用料详细')" key="busiWorkInfo" forceRender>
                  <busi-work-info-sub-table :record="record" />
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
                <img v-else :src="getImgView(text)" alt="" style="max-width:80px;height:25px;" />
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
                v-has="'admin:jiagongDwLoad'">
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->
              <!-- <a-divider type="vertical"/> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <!-- <a-divider type="vertical" />
              <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
               <a>{{$t('删除')}}</a>
            </a-popconfirm> -->

            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已取消') + '(' + statusTotal1.yqx + ')'" key="已取消">
          <e-table
            headingCode="BusiWorkList"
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
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand"
            @change="handleTableChange"
            @setChange="handleSetChange">

            <!-- 内嵌table区域 begin -->
            <template slot="expandedRowRender" slot-scope="record">
              <a-tabs tabPosition="top">
                <a-tab-pane :tab="$t('加工用料详细')" key="busiWorkInfo" forceRender>
                  <busi-work-info-sub-table :record="record" />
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
                <img v-else :src="getImgView(text)" alt="" style="max-width:80px;height:25px;" />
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
                v-has="'admin:jiagongDwLoad'">
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a>
          <a-divider type="vertical"/> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm> -->
            </template>
          </e-table>
        </a-tab-pane>
      </a-tabs>
    </div>
    <!-- table区域 end -->

    <!-- 装箱-->

    <!-- 表单区域 -->
    <busi-work-modal ref="modalForm" @ok="modalFormOk" />
    <print ref="print" />
    <WorkPidTaskModal ref="WorkPidTaskModal" @ok="WorkPidTaskOk" />
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiWorkModal from './modules/BusiWorkModal'
import WorkPidTaskModal from './modules/WorkPidTaskModal'
import BusiWorkInfoSubTable from './subTables/BusiWorkInfoSubTable'
import BusiProcessInfoSubTable from './subTables/BusiProcessInfoSubTable'
import BusiWorkLogInfoSubTable from './subTables/BusiWorkLogInfoSubTable'
import '@/assets/less/TableExpand.less'
import print from '@/components/print/print'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
import { ExportTemplate } from '@/utils/ExportTemplate'

export default {
  name: 'BusiWorkList',
  mixins: [JeecgListMixin],
  components: {
    BusiWorkModal,
    BusiWorkInfoSubTable,
    BusiProcessInfoSubTable,
    BusiWorkLogInfoSubTable,
    OperateGuidance,
    print,
    WorkPidTaskModal
  },
  data() {
    return {
      visibleCJHT: false,
      visibleSCHTQS: false,
      formCJHT: {},
      busiOm: {},
      description: '加工主表列表管理页面',
      imgUrl: '',
      total1: '0',
      total2: '0',
      total3: '0',
      disableMixinCreated: true,
      imStatus: '未完成',
      // 表头
      columns: [
        {
          title: this.$t('收货仓库'),
          align: 'center',
          dataIndex: 'attr2'
        },
        {
          title: this.$t('投料仓库'),
          align: 'center',
          dataIndex: 'whNo'
        },
        {
          title: this.$t('加工编号'),
          align: 'center',
          dataIndex: 'workNo'
        },
        {
          title: this.$t('计划编号'),
          align: 'center',
          dataIndex: 'planNo'
        },
        {
          title: this.$t('加工车间'),
          align: 'center',
          dataIndex: 'workFarm'
        },
        {
          title: this.$t('计划ID'),
          align: 'center',
          dataIndex: 'planId'
        },
        {
          title: this.$t('计划生产时间'),
          align: 'center',
          dataIndex: 'planTime'
        },
        {
          title: this.$t('生产线'),
          align: 'center',
          dataIndex: 'workLine'
        },
        {
          title: this.$t('班次'),
          align: 'center',
          dataIndex: 'workClass_dictText'
        },

        {
          title: this.$t('加工件号'),
          align: 'center',
          dataIndex: 'workGoodsNo'
        },
        {
          title: this.$t('件号名称'),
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
          title: this.$t('加工数量'),
          align: 'center',
          dataIndex: 'planNum'
        },
        {
          title: this.$t('未配料数量'),
          align: 'center',
          dataIndex: 'clearNum'
        },
        {
          title: this.$t('完成数量'),
          align: 'center',
          dataIndex: 'conpleteNum'
        },
        {
          title: this.$t('单位'),
          align: 'center',
          dataIndex: 'unit'
        },
        {
          title: this.$t('加工完成时间'),
          align: 'center',
          dataIndex: 'endTime'
        },
        {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status'
        },
        {
          title: this.$t('加工类型'),
          align: 'center',
          dataIndex: 'workType_dictText'
        },
        {
          title: this.$t('优先级'),
          align: 'center',
          dataIndex: 'priority_dictText'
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
          title: this.$t('预留号'),
          align: 'center',
          dataIndex: 'attr4'
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'action' }
        }
      ],
      // 字典选项
      dictOptions: {},
      // 展开的行test
      expandedRowKeys: [],
      url: {
        list: '/busi/busiWork/list',
        delete: '/busi/busiWork/delete',
        busiworkByid: '/busi/busiWork/queryById',
        busiworkImBox: '/busi/busiWork/busiimbox',
        deleteBatch: '/busi/busiWork/deleteBatch',
        exportXlsUrl: '/busi/busiWork/exportXls',
        importExcelUrl: '/busi/busiWork/importExcel',
        importExcelkouliaoUrl: '/busi/busiWork/importExcelkouliao',
        getStatusTotal: '/busi/busiWork/getStatusTotal'
      },
      superFieldList: [],
      statusTotal1: {}
    }
  },
  created() {
    this.loadData()
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiWorkList').then(res => {
      console.log(res, 'aoaoaoaoao')
      this.imgUrl = res
    })
  },
  computed: {
    importExcelUrl() {
      return window._CONFIG.domianURL + this.url.importExcelUrl
    },
    importExcelkouliaoUrl() {
      return window._CONFIG.domianURL + this.url.importExcelkouliaoUrl
    }
  },
  methods: {
    WorkPidTaskOk() {
      this.loadData(1)
      this.selectedRowKeys = []
      this.selectionRows = []
    },
    printIm(record) {
      this.$refs.print.show('jiagong', record.id)
    },
    printIm2(record) {
      this.$refs.print.show('gongyi', record.id)
    },
    printIm1(record) {
      const url = window._CONFIG.domianURL + '/jmreport/view/819359431141347328?dataId=' + record.workNo + '&token=' + this.tokenHeader['X-Access-Token']
      window.open(url)
    },
    tabChange(active) {
      this.imStatus = active
      this.loadData()
    },
    statusTotal() {
      getAction(this.url.getStatusTotal).then((res) => {
        if (res.success) {
          this.statusTotal1 = res.result
        }
      })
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
      const params = this.getQueryParams()// 查询条件
      params.status = this.imStatus
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          // update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          if (this.imStatus == '未完成') {
            this.total1 = res.result.total
          } else if (this.imStatus == '已完成') {
            this.total2 = res.result.total
          } else if (this.imStatus == '已取消') {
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
    initDictConfig() {
    },

    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    generatePldTask() {
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn(this.$t('请至少选择一条数据'))
        return
      }
      // else {
      //   this.Ids = []
      //   this.selectionRows.forEach((item) => {
      //     let choseId = {
      //       id: item.id
      //     }
      //     this.Ids.push(choseId)
      //   })
      //   console.log(this.Ids, '我是id和数量')
      // }
      // var that = this
      this.$refs.WorkPidTaskModal.show(this.selectionRows)
      // that.$confirm({
      //   title: this.$t('确认操作'),
      //   content: this.$t('是否生成配料任务?'),
      //   onOk: function() {
      //     that.loadingPLd = true
      //     postAction(`/busi/busiWork/BatchPld`, {
      //       list01: that.Ids,
      //       sourceType: 'PLD'
      //     }).then((res) => {
      //       if (res.success) {
      //         that.loadingPLd = false
      //         that.$message.success(res.message)
      //         that.loadData()
      //       } else {
      //         that.loadingPLd = false
      //         that.$message.error(res.message)
      //       }
      //     })
      //   }
      // })
    },

    generateFlTask() {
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
        content: this.$t('是否生成发料任务?'),
        onOk: function () {
          that.loading1 = true
          postAction('/busi/busiWork/BatchOm', {
            list01: that.Ids,
            sourceType: 'faliao'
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
    generatexjTask() {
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
        content: this.$t('是否完成下架任务?'),
        onOk: function () {
          that.loading3 = true
          postAction('/busi/busiWork/Batchxiajia', {
            list01: that.Ids,
            sourceType: 'xiajia'
          }).then((res) => {
            if (res.success) {
              that.loading3 = false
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

    generateSAPTask() {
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
        content: this.$t('是否推送?'),
        onOk: function () {
          that.loading2 = true
          postAction('/busi/busiWork/BatchSAP', {
            list01: that.Ids,
            sourceType: 'sap'
          }).then((res) => {
            if (res.success) {
              that.loading2 = false
              that.$message.success(res.message)
              that.loadData()
            } else {
              that.loading2 = false
              that.$message.error(res.message)
            }
          })
        }
      })
    },
    showModalCJHT(id) {
      this.formCJHT = []
      this.formCJHT.id = id
      const params = this.formCJHT
      getAction(this.url.busiworkByid, { id }).then((res) => {
        if (res.success) {
          this.formCJHT = res.result
        }
      })
      this.visibleCJHT = true
    },
    handleOkCJHT() {
      // 处理确定按钮点击事件
      const that = this
      postAction(that.url.busiworkImBox, this.formCJHT).then((res) => {
        if (res.code == 200) {
          this.$message.success(res.message)
          that.loadData()
        } else {
          this.$message.error(res.message)
        }
        console.log(res)
      })
      that.visibleCJHT = false
    },
    handleCancelCJHT() {
      // 处理取消按钮点击事件
      this.visibleCJHT = false
    },

    getSuperFieldList() {
      const fieldList = []
      fieldList.push({ type: 'string', value: 'workNo', text: '加工编号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'planNo', text: '计划编号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'workFarm', text: '加工车间', dictCode: '' })
      fieldList.push({ type: 'string', value: 'planId', text: '计划ID', dictCode: '' })
      fieldList.push({ type: 'date', value: 'planTime', text: '计划生产时间' })
      fieldList.push({ type: 'string', value: 'workLine', text: '生产线', dictCode: '' })
      fieldList.push({ type: 'string', value: 'workClass', text: '班次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'workGoodsNo', text: '加工件号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsName', text: '件号名称', dictCode: '' })

      fieldList.push({ type: 'BigDecimal', value: 'planNum', text: '加工数量', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'conpleteNum', text: '完成数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'unit', text: '单位', dictCode: '' })
      fieldList.push({ type: 'date', value: 'endTime', text: '加工完成时间' })
      fieldList.push({ type: 'string', value: 'status', text: '状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'workType', text: '加工类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'priority', text: '优先级', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style lang="less">
@import '~@assets/less/common.less';
</style>
