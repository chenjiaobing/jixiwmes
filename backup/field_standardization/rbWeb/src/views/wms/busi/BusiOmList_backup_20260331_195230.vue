<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('出库单号')">
              <a-input v-model="queryParam.omNo" :placeholder="$t('请输入出库单号')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input v-model="queryParam.attr1" :placeholder="$t('请输入物料件号')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('是否已生成发料')">
              <j-dict-select-tag
                :placeholder="$t('请选择是否已生成发料')"
                v-model="queryParam.isGenerate"
                dictCode="is_select"
              />
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="仓库代码">
                <j-dict-select-tag
                  placeholder="请选择仓库代码"
                  v-model="queryParam.whno"
                  dictCode="conf_wh,wh_name,wh_no"
                />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商代码')">
                <a-input v-model="queryParam.suplyCode" :placeholder="$t('请输入供应商代码')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('操作人')">
                <j-popup
                  v-model="queryParam.operUser_t"
                  field="operUser_t"
                  org-fields="username,realname"
                  dest-fields="operUser,operUser_t"
                  code="sys_user"
                  :multi="false"
                  @input="popupCallback"
                />
                <!-- <a-input :placeholder="$t('请输入操作人')" v-model="queryParam.operUser"></a-input> -->
              </a-form-item>
            </a-col>
          </template>
          <!-- <template> -->
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('计划行项目')">
               <a-input v-model="queryParam.planId" :placeholder="$t('请输入')"/>
              </a-form-item>
          </a-col>-->
          <!-- </template> -->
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
      <a-button type="primary" v-has="'admin:ckAdd'" icon="plus" @click="handleAdd">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" v-has="'admin:ckExp'" @click="handleExportXls('出库主表')">{{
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
        <a-button type="primary" icon="import" v-has="'admin:ckImp'">{{ $t('导入') }}</a-button>
      </a-upload>
      <a-button type="primary" icon @click="getFlInfo" v-has="'admin:ckHqJgFl'">{{ $t('获取加工发料') }}</a-button>
      <a-button type="primary" icon @click="generateFlTask" :loading="loading1" v-has="'admin:ckGeFl'">{{
        $t('生成发料任务')
      }}</a-button>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete"/>
            <span>{{$t('删除')}}</span>
          </a-menu-item>
        </a-menu>
        <a-button>
          <span>批量操作</span>
          <a-icon type="down"/>
        </a-button>
      </a-dropdown>-->
    </div>
    <!-- 操作按钮区域 end -->

    <!-- table区域 begin -->
    <div>
      <a-alert type="info" showIcon style="margin-bottom: 16px">
        <template slot="message">
          <span>{{ $t('已选择') }}</span>
          <a style="font-weight: 600; padding: 0 4px">{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:ckClear'">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <a-tabs @change="tabChange" defaultActiveKey="未完成">
        <a-tab-pane :tab="$t('未完成') + '(' + statusTotal1.wwc + ')'" key="未完成">
          <e-table
            headingCode="BusiOmList"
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
          >
            <!-- 内嵌table区域 begin -->
            <template slot="expandedRowRender" slot-scope="record">
              <a-tabs tabPosition="top" class="infoTabsTable">
                <a-tab-pane :tab="$t('出库明细表')" key="busiOmInfo" forceRender>
                  <busi-om-info-sub-table :initPrams="queryParam" :record="record" @onQuery="searchQuery" />
                </a-tab-pane>
              </a-tabs>
            </template>
            <!-- 内嵌table区域 end -->

            <template slot="htmlSlot" slot-scope="text">
              <div v-html="text"></div>
            </template>

            <template slot="imgSlot" slot-scope="text">
              <div style="font-size: 12px; font-style: italic">
                <span v-if="!text">{{ $t('无图片') }}</span>
                <img v-else :src="getImgView(text)" alt style="max-width: 80px; height: 25px" />
              </div>
            </template>

            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
              <a-button
                v-else
                ghost
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:ckDwLoad'"
              >
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)" v-has="'admin:ckEdit'">{{ $t('编辑') }}</a>
              <a-divider type="vertical" v-has="'admin:ckEdit'" /> -->
              <!-- <a-dropdown>
            <a class="ant-dropdown-link">
              <span>更多 <a-icon type="down"/></span>
            </a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
              </a-dropdown>-->
              <!-- <a @click="handleDetail(record)">{{ $t('详情') }}</a> -->
              <!-- <a-divider type="vertical" v-has="'admin:ckPrCko'" /> -->
              <a @click="printOm(record)" v-has="'admin:ckPrCko'">{{ $t('打印拣货单') }}</a>
              <a-divider type="vertical" v-has="'admin:ckPrCko1'" />
              <a @click="printOm1(record)" v-has="'admin:ckPrCko1'">{{ $t('自定义拣货单') }}</a>
              <a-divider type="vertical" v-has="'admin:SortOutPrint'" />
              <a @click="printExpress(record)" v-has="'admin:SortOutPrint'">{{ $t('打印面单') }}</a>
              <a-divider type="vertical" v-has="'admin:SortOutPrint'" />
              <a @click="printSortOut(record)" v-has="'admin:SortOutPrint'">{{ $t('打印批次单') }}</a>
              <!-- v-has="'admin:PrePackageTag'" -->
              <a-divider type="vertical" v-if="record.omType == 'ybjh'" />
              <a @click="printOm2(record)" v-if="record.omType == 'ybjh'">{{ $t('打印预包标签') }}</a>
              <a-divider type="vertical" v-has="'admin:ckCck'" />
              <a-popconfirm :title="$t('确定取消波次吗?')" @confirm="() => handleDelete(record.id)">
                <a v-has="'admin:ckCck'">{{ $t('取消波次') }}</a>
              </a-popconfirm>
            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已完成') + '(' + statusTotal1.ywc + ')'" key="已完成">
          <e-table
            headingCode="BusiOmList"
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
          >
            <!-- 内嵌table区域 begin -->
            <template slot="expandedRowRender" slot-scope="record">
              <a-tabs tabPosition="top">
                <a-tab-pane :tab="$t('出库明细表')" key="busiOmInfo" forceRender>
                  <busi-om-info-sub-table :initPrams="queryParam" :record="record" />
                </a-tab-pane>
              </a-tabs>
            </template>
            <!-- 内嵌table区域 end -->

            <template slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a>
          <a-divider type="vertical"/> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <!-- <a-divider type="vertical" />
            <a-popconfirm title="确定取消出库吗?" @confirm="() => handleDelete(record.id)">
             <a>取消出库</a>
          </a-popconfirm> -->
            </template>
          </e-table>
        </a-tab-pane>
        <a-tab-pane :tab="$t('部分取消') + '(' + statusTotal1.bfqx + ')'" key="部分取消">
          <e-table
            headingCode="BusiOmList"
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
          >
            <template slot="imgSlot" slot-scope="text">
              <div style="font-size: 12px; font-style: italic">
                <span v-if="!text">{{ $t('无图片') }}</span>
                <img v-else :src="getImgView(text)" alt style="max-width: 80px; height: 25px" />
              </div>
            </template>

            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
              <a-button
                v-else
                ghost
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:ckDwLoad'"
              >
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a>
              <a-divider type="vertical" /> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <!-- <a-divider type="vertical" />
              <a-popconfirm title="确定取消出库吗?" @confirm="() => handleDelete(record.id)">
                <a>取消出库</a>
              </a-popconfirm> -->
            </template>
          </e-table>
        </a-tab-pane>
        <a-tab-pane :tab="$t('已取消') + '(' + statusTotal1.yqx + ')'" key="已取消">
          <e-table
            headingCode="BusiOmList"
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
          >
            <template slot="imgSlot" slot-scope="text">
              <div style="font-size: 12px; font-style: italic">
                <span v-if="!text">{{ $t('无图片') }}</span>
                <img v-else :src="getImgView(text)" alt style="max-width: 80px; height: 25px" />
              </div>
            </template>

            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
              <a-button
                v-else
                ghost
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:ckDwLoad'"
              >
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a>
              <a-divider type="vertical" /> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <!-- <a-divider type="vertical" />
              <a-popconfirm title="确定取消出库吗?" @confirm="() => handleDelete(record.id)">
                <a>取消出库</a>
              </a-popconfirm> -->
            </template>
          </e-table>
        </a-tab-pane>
      </a-tabs>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <print ref="print" />
    <SortOutPrint ref="SortOutPrint" />
    <printExpressOrd ref="printExpressOrd" />
    <PrePackageTag ref="PrePackageTag" />
    <busi-om-modal ref="modalForm" @ok="modalFormOk" />
    <busi-om-ck-modal ref="modalForm1" @close="refresh" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiOmModal from './modules/BusiOmModal'
import BusiOmCkModal from './modules/BusiOmCkModal'
import BusiOmInfoSubTable from './subTables/BusiOmInfoSubTable'
import '@/assets/less/TableExpand.less'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import print from '@/components/print/print'
import SortOutPrint from '@/components/print/SortOutPrint'
import printExpressOrd from '@/components/print/printExpressOrd'
import PrePackageTag from '@/components/print/PrePackageTag'
import { tailStrokePrint } from '@/utils/printTailStroke/wavePickPrint'

export default {
  name: 'BusiOmList',
  mixins: [JeecgListMixin],
  components: {
    BusiOmModal,
    BusiOmInfoSubTable,
    printExpressOrd,
    BusiOmCkModal,
    OperateGuidance,
    print,
    PrePackageTag,
    SortOutPrint,
  },
  data() {
    return {
      description: '出库主表列表管理页面',
      // 操作指引配置（初始为空，从后端加载）
      guidanceConfig: {},
      imgUrl: '',
      total1: '0',
      total2: '0',
      total3: '0',
      disableMixinCreated: true,
      loading1: false,
      imStatus: '未完成',
      // 表头
      columns: [
        // {
        //   title: '#',
        //   key: 'rowIndex',
        //   width: 60,
        //   align: 'center',
        //   customRender: (t, r, index) => parseInt(index) + 1
        // },
        {
          title: this.$t('创建日期'),
          align: 'center',
          dataIndex: 'createTime',
        },
        {
          title: this.$t('创建人'),
          align: 'center',
          dataIndex: 'createBy_dictText',
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'suplyCode',
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'suplyName',
        },
        {
          title: this.$t('仓库'),
          align: 'center',
          dataIndex: 'whNo_dictText',
        },
        {
          title: this.$t('出库单号'),
          align: 'center',
          dataIndex: 'omNo',
        },
        {
          title: this.$t('是否已生成发料'),
          align: 'center',
          dataIndex: 'isGenerate_dictText',
        },
        {
          title: this.$t('订单类型'),
          align: 'center',
          dataIndex: 'omType_dictText',
        },
        {
          title: this.$t('要求交货时间'),
          align: 'center',
          dataIndex: 'endTime',
        },
        // {
        //   title: this.$t('发料时间'),
        //   align: 'center',
        //   dataIndex: 'planTime',
        // },
        {
          title: this.$t('计划编号'),
          align: 'center',
          dataIndex: 'planNo',
        },
        // {
        //   title: this.$t('计划行项目'),
        //   align: 'center',
        //   dataIndex: 'planId',
        // },
        // {
        //   title: this.$t('货品ID数量'),
        //   align: 'center',
        //   dataIndex: 'numberOfGoods'
        // },
        // {
        //   title: this.$t('产品数量'),
        //   align: 'center',
        //   dataIndex: 'numberOfProduct'
        // },
        {
          title: this.$t('订单数量'),
          align: 'center',
          dataIndex: 'numberOfOrder',
        },
        // {
        //   title: this.$t('产品链路名称'),
        //   align: 'center',
        //   dataIndex: 'productLink'
        // },
        {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status',
        },
        {
          title: this.$t('出库类型'),
          align: 'center',
          dataIndex: 'outmType',
        },
        {
          title: this.$t('优先级'),
          align: 'center',
          dataIndex: '0',
        },
        {
          title: this.$t('附件'),
          align: 'center',
          dataIndex: 'macFileId',
          scopedSlots: { customRender: 'fileSlot' },
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark',
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'action' },
        },
      ],
      // 字典选项
      dictOptions: {},
      // 展开的行test
      expandedRowKeys: [],
      url: {
        list: '/busi/busiOm/list',
        delete: '/busi/busiOm/delete',
        getStatusTotal: '/busi/busiOm/getStatusTotal',
        deleteBatch: '/busi/busiOm/deleteBatch',
        exportXlsUrl: '/busi/busiOm/exportXls',
        importExcelUrl: '/busi/busiOm/importExcel',
      },
      superFieldList: [],
      Ids: [],
      statusTotal1: {},
    }
  },
  created() {
    this.loadData()
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiOmList').then((res) => {
      // console.log(res,'aoaoaoaoao')
      this.imgUrl = res
    })
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('OUTBOUND_OM')
  },
  computed: {
    importExcelUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelUrl
    },
  },
  methods: {
    statusTotal() {
      getAction(this.url.getStatusTotal, {
        omType:
          '1,3,szck,wwfzck,yhjh,lsdh,5,8,bcck,ybjh,ybck,2BCK,msck,gfll,lfll,sxck,spsck,spssx,DDCK,DBCK,BFPCK,YBZCK',
      }).then((res) => {
        if (res.success) {
          this.statusTotal1 = res.result
        }
      })
    },
    printOm(record) {
      this.$refs.print.show('om', record.omNo)
    },
    printOm1(record) {
      let url =
        window._CONFIG['domianURL'] +
        '/jmreport/view/818714644574883840?dataId=' +
        record.omNo +
        '&token=' +
        this.tokenHeader['X-Access-Token']
      window.open(url)
    },
    printSortOut(record) {
      this.$refs.SortOutPrint.show('ecfj', record.omNo)
    },
    printExpress(record) {
      // this.$refs.printExpressOrd.show('ecfj', record.omNo)
      const { omNo } = record
      tailStrokePrint(omNo)
    },
    deWeight(arr) {
      for (var i = 0; i < arr.length - 1; i++) {
        for (var j = i + 1; j < arr.length; j++) {
          if (arr[i].expressNo == arr[j].expressNo) {
            arr.splice(j, 1)
            j--
          }
        }
      }
      return arr
    },
    async printOm2(record) {
      let arrIt = []
      await getAction('/busi/busiTaskIm/list2', {
        taskType: 'fanbao',
        linkNo: record.omNo,
        pageNo: 1,
        pageSize: 10000,
      }).then((res) => {
        let arr = this.deWeight(JSON.parse(JSON.stringify(res.result.records)))
        arr.map((item, index) => {
          let obj = {
            expressNo: item.stackNo,
            omNo: record.omNo,
            list: [],
          }
          res.result.records.map((v, i) => {
            if (obj.expressNo == v.stackNo) {
              obj.list.push({
                goodsName: '11508-02A',
                goodsNo: '11508-02A',
                num: v.taskNum,
              })
            }
          })
          arrIt.push(obj)
        })
      })
      this.$refs.PrePackageTag.show(arrIt)
    },
    initDictConfig() {},
    tabChange(active) {
      this.imStatus = active
      this.loadData()
    },
    refresh() {
      this.loadData()
    },
    loadData(arg) {
      this.statusTotal()
      if (!this.url.list) {
        this.$message.error(this.$t('请设置url.list属性!'))
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.getQueryParams() //查询条件
      // console.log(this.getQueryParams());
      // console.log(this);
      params.status = this.imStatus
      params.omType =
        '1,3,szck,wwfzck,yhjh,lsdh,5,8,bcck,ybjh,ybck,2BCK,msck,gfll,lfll,sxck,spsck,spssx,DDCK,DBCK,BFPCK,YBZCK'
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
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
          //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    handleDetail: function (record) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = this.$t('详情')
      this.$refs.modalForm.disableSubmit = true
      this.$refs.modalForm.flag = 1
    },
    handleEdit: function (record) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = this.$t('编辑')
      this.$refs.modalForm.disableSubmit = false
      this.$refs.modalForm.flag = 1
    },
    handleAdd: function () {
      this.$refs.modalForm.add()
      this.$refs.modalForm.title = this.$t('新增')
      this.$refs.modalForm.disableSubmit = false
      this.$refs.modalForm.flag = 1
    },
    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'omNo', text: '出库单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'planNo', text: '计划编号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'planId', text: '计划行项目', dictCode: '' })
      fieldList.push({ type: 'date', value: 'endTime', text: '要求交货时间' })
      fieldList.push({ type: 'date', value: 'planTime', text: '下达时间' })
      fieldList.push({ type: 'string', value: 'planUser', text: '下达人', dictCode: '' })
      fieldList.push({ type: 'string', value: 'status', text: '状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omType', text: '出库类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'priority', text: '优先级', dictCode: '' })
      fieldList.push({ type: 'string', value: 'macFileId', text: '附件', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    },
    getFlInfo() {
      this.$refs.modalForm1.list()
      this.$refs.modalForm1.title = this.$t('出库表')
      this.$refs.modalForm1.disableSubmit = false
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.selectedRowKeys = selectedRowKeys
      this.selectionRows = selectionRows
      console.log(this.selectionRows, '我是选中页面的数据')
    },
    generateFlTask() {
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn(this.$t('请至少选择一条数据'))
        return
      } else {
        this.Ids = []
        this.selectionRows.forEach((item) => {
          let choseId = {
            id: item.omNo,
          }
          this.Ids.push(choseId)
        })
        console.log(this.Ids, '我是id和数量')
      }
      var that = this
      that.$confirm({
        title: this.$t('确认操作'),
        content: this.$t('是否生成发料任务?'),
        onOk: function () {
          that.loading1 = true
          postAction(`/base/webPapi/postdata`, {
            list01: that.Ids,
            sourceType: 'faliao',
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
        },
      })
    },
  },
}
</script>
<style lang="less" scoped>
@import '~@assets/less/common.less';
</style>