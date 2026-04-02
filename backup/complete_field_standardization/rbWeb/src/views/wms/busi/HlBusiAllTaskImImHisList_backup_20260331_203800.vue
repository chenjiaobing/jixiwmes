<template>
  <a-card :bordered='false'>
    <!-- 查询区域 -->
    <div class='table-page-search-wrapper'>
      <a-form layout='inline' @keyup.enter.native='searchQuery'>
        <a-row :gutter='24'>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('任务类型')">
              <!-- <a-input :placeholder="$t('请选择任务类型')" v-model="queryParam.taskType"></a-input> -->
              <j-dict-select-tag v-model='queryParam.taskType' dictCode='operation' :placeholder="$t('请选择')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('关联类型')">
              <!-- <a-input :placeholder="$t('请输入关联类型')" v-model="queryParam.linkType"></a-input> -->
              <j-dict-select-tag :placeholder="$t('请选择关联类型')" v-model='queryParam.linkType'
                                 dictCode='task_link_type' />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('关联单号')">
              <a-input :placeholder="$t('请输入关联单号')" v-model='queryParam.linkNo'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('批次')">
              <a-input :placeholder="$t('请输入批次')" v-model='queryParam.imBatchNo'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('物料件号')">
              <a-input :placeholder="$t('请输入物料件号')" v-model='queryParam.materialCode'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('物料名称')">
              <a-input :placeholder="$t('请输入物料名称')" v-model='queryParam.materialName'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('载具码')">
              <a-input :placeholder="$t('请输入载具码')" v-model='queryParam.stackNo'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='9' :lg='14' :md='12' :sm='24'>
            <a-form-item :label="$t('创建时间')">
              <j-date
                :placeholder="$t('请选择开始日期')"
                class='query-group-cust'
                dateFormat='YYYY-MM-DD HH:mm:ss'
                v-model='queryParam.createTime_begin'
              ></j-date>
              <span class='query-group-split-cust'></span>
              <j-date
                :placeholder="$t('请选择结束日期')"
                class='query-group-cust'
                dateFormat='YYYY-MM-DD HH:mm:ss'
                v-model='queryParam.createTime_end'
              ></j-date>
            </a-form-item>
          </a-col>
          <template v-if='toggleSearchStatus'>
            <!--            <a-col :xl="6" :lg="7" :md="8" :sm="24">-->
            <!--              <a-form-item :label="$t('关联类型')">-->
            <!--                <j-dict-select-tag v-model="queryParam.linkType" dictCode="operation" :placeholder="$t('请选择')"  />-->
            <!--              </a-form-item>-->
            <!--            </a-col>-->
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
            <a-col :xl='3' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('创建人')">
                <a-input :placeholder="$t('请输入')" v-model='queryParam.createBy'></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('源仓位')">
                <a-input :placeholder="$t('请输入源仓位')" v-model='queryParam.sourceStorage'></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('目标仓位')">
                <a-input :placeholder="$t('请输入目标仓位')" v-model='queryParam.tarStorage'></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <span style='float: left;overflow: hidden;' class='table-page-search-submitButtons'>
              <a-button type='primary' @click='searchQuery' icon='search'>{{ $t('查询') }}</a-button>
              <a-button
                type='primary'
                @click='searchReset'
                icon='reload'
                style='margin-left: 8px'
              >{{ $t('重置') }}</a-button>
              <a @click='handleToggleSearch' style='margin-left: 8px'>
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
    <div class='table-operator'>
      <a-button type='primary' icon='download'
                v-has="'admin:allTkExp'"
                @click="handleExportXls('历史任务-全部记录')">{{ $t('导出') }}
      </a-button>
      <a-upload
        name='file'
        :showUploadList='false'
        :multiple='false'
        :headers='tokenHeader'
        :action='importExcelUrl'
        @change='handleImportExcel'
      >
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList='superFieldList'
        ref='superQueryModal'
        @handleSuperQuery='handleSuperQuery'
      ></j-super-query>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class='ant-alert ant-alert-info' style='margin-bottom: 16px;'>
        <i class='anticon anticon-info-circle ant-alert-icon'></i> {{ $t('已选择') }}
        <a style='font-weight: 600'>{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style='margin-left: 24px' @click='onClearSelected'>{{ $t('清空') }}</a>
        <a style='margin-left: 24px' @click='onLoadSumGoodsStockNum'>{{ $t('刷新统计') }}</a>
        <span style='margin-left: 30px'>{{ $t('条数：' + reduceT) }}</span>
        <span style='margin-left: 30px'>{{ $t('件数：' + reduceJ) }}</span>
        <span style='margin-left: 30px'>{{ $t('万支数：' + reduceW) }}</span>
      </div>

      <e-table headingCode='HlBusiAllTaskImImHisList'
               ref='table'
               size='middle'

               bordered
               rowKey='id'
               :columns='columns'
               :dataSource='dataSource'
               :pagination='ipagination'
               :loading='loading'
               :rowSelection='{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}'
               class='j-table-force-nowrap'
               @change='handleTableChange'
      >
        <template slot='htmlSlot' slot-scope='text'>
          <div v-html='text'></div>
        </template>
        <template slot='imgSlot' slot-scope='text'>
          <span v-if='!text' style='font-size: 12px;font-style: italic;'>{{ $t('无图片') }}</span>
          <img
            v-else
            :src='getImgView(text)'
            height='25px'
            alt
            style='max-width:80px;font-size: 12px;font-style: italic;'
          />
        </template>
        <template slot='fileSlot' slot-scope='text'>
          <span v-if='!text' style='font-size: 12px;font-style: italic;'>{{ $t('无文件') }}</span>
          <a-button
            v-else
            :ghost='true'
            type='primary'
            icon='download'
            size='small'
            @click='downloadFile(text)'
            v-has="'admin:allTkDwLoad'"
          >{{ $t('下载') }}
          </a-button>
        </template>

        <span slot='action' slot-scope='text, record'>
<!--          <a-popconfirm :title="$t('确定编辑?')" @confirm="() => handleEdit(record)">-->
          <!--            <a>{{$t('编辑')}}</a>-->
          <!--          </a-popconfirm>-->
          <!--          <a-divider type="vertical" />-->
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
          <a @click='handleDetail(record)'>{{ $t('详情') }}</a>
          <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm>-->
        </span>
      </e-table>
    </div>

    <busi-all-task-im-his-modal ref='modalForm' @ok='modalFormOk'></busi-all-task-im-his-modal>
    <HisListPush ref='HisListPush' />
    <printCPRKD ref='printCPRKD' />
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiAllTaskImHisModal from './modules/BusiAllTaskImHisModal'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import HisListPush from '@/views/wms/busi/modules/hisListPush'
import printCPRKD from './modules/printCPRKD'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'HlBusiAllTaskImImHisList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BusiAllTaskImH
      OperateGuidance,
    HisListPush,
    printCPRKD
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      disableMixinCreated: true,
      isAddPoint: false,
      description: '历史任务-管理页面',
      // 表头
      columns: [
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "left",
          // width:82,
          scopedSlots: { customRender: 'action' }
        },
        /*          {
                    title: '#',
                    dataIndex: '',
                    key:'rowIndex',
                    width:60,
                    align:"center",
                    customRender:function (t,r,index) {
                      return parseInt(index)+1;
                    }
                  },*/
        {
          title: this.$t('仓库'),
          align: 'center',
          dataIndex: 'whNo'
        },
        {
          title: this.$t('关联类型'),
          align: 'center',
          dataIndex: 'linkType_dictText'
        },
        {
          title: this.$t('关联单号'),
          align: 'center',
          dataIndex: 'linkNo'
        },
        {
          title: this.$t('物料件号'),
          align: 'center',
          dataIndex: 'materialCode'
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'materialName'
        },
        {
          title: this.$t('载具码'),
          align: 'center',
          dataIndex: 'stackNo'
        },
        {
          title: this.$t('任务单号'),
          align: 'center',
          dataIndex: 'taskNo'
        },
        {
          title: this.$t('库存类型'),
          align: 'center',
          dataIndex: 'imGoodsType'
        },
        {
          title: this.$t('任务类型'),
          align: 'center',
          dataIndex: 'taskType_dictText'
        },
        {
          title: this.$t('源类型'),
          align: 'center',
          dataIndex: 'sourceType_dictText'
        },
        {
          title: this.$t('源仓位'),
          align: 'center',
          dataIndex: 'sourceStorage'
        },
        {
          title: this.$t('目标类型'),
          align: 'center',
          dataIndex: 'tarType_dictText'
        },
        {
          title: this.$t('目标仓位'),
          align: 'center',
          dataIndex: 'tarStorage'
        },
        {
          title: this.$t('任务数量'),
          align: 'center',
          dataIndex: 'taskNum'
        },
        {
          title: this.$t('已完成数量'),
          align: 'center',
          dataIndex: 'completeNum'
        },
        {
          title: this.$t('请求人'),
          align: 'center',
          dataIndex: 'reqUser'
        },
        {
          title: this.$t('请求时间'),
          align: 'center',
          dataIndex: 'reqTime'
        },
        {
          title: this.$t('操作人'),
          align: 'center',
          dataIndex: 'operUser'
        },
        {
          title: this.$t('最后操作时间'),
          align: 'center',
          dataIndex: 'operTime'
        },
        {
          title: this.$t('标准工时(分)'),
          align: 'center',
          dataIndex: 'standardHour'
        },
        {
          title: this.$t('处理时限（分）'),
          align: 'center',
          dataIndex: 'limitHour'
        },
        {
          title: this.$t('任务优先级'),
          align: 'center',
          dataIndex: 'priority_dictText'
        },
        {
          title: this.$t('生产批次'),
          align: 'center',
          dataIndex: 'produceBatchNo'
        },
        {
          title: this.$t('生产日期'),
          align: 'center',
          dataIndex: 'imBatchNo'
        },
        {
          title: this.$t('任务状态'),
          align: 'center',
          dataIndex: 'taskStatus_dictText'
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
        }
      ],
      url: {
        list: '/busi/busiTaskImHis/listPage1',
        delete: '/busi/busiTaskImHis/delete',
        deleteBatch: '/busi/busiTaskImHis/deleteBatch',
        exportXlsUrl: '/busi/busiTaskImHis/exportXls',
        importExcelUrl: 'busi/busiTaskImHis/importExcel',
        pushUrl: '/push/lwPushItem/migo',
        sumGoodsHisStockNum: '/Hl/vBusiStock/sumGoodsHisStockNum'
      },
      dictOptions: {},
      superFieldList: [],
      // taskType:'naru'
      reduceT: 0,
      reduceJ: 0,
      reduceW: 0
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_HLBUSIALLTASKIMIMHISLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\HlBusiAllTaskImImHisList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  watch: {
    'queryParam'(newVal, oldVal) {
      this.onLoadSumGoodsStockNum()
    }
  },
  methods: {
    onLoadSumGoodsStockNum() {
      let that = this
      getAction(this.url.sumGoodsHisStockNum, that.queryParam).then(res => {
        if (res.success) {
          console.log('onLoadSumGoodsStockNum：' + JSON.stringify(res))
          that.reduceT = res.result.reduceT
          that.reduceJ = res.result.reduceJ
          that.reduceW = res.result.reduceW
        }
      })
    },
    printOm() {
      if (this.selectedRowKeys.length < 1) {
        this.$message.warning(this.$t('请选择记录!'))
        return
      }
      var firstRow = this.selectionRows[0].linkNo
      var everyResult = this.selectionRows.every(item => item.linkNo == firstRow)
      if (!everyResult) {
        this.$message.warning(this.$t('请选择相同关联单号的数据进行打印!'))
        return
      }
      this.$refs.printCPRKD.show(this.selectionRows)

    },
    menuPush() {
      if (this.selectedRowKeys.length != 1) {
        this.$message.warning(this.$t('请选择一条记录!'))
        return
      }
      let obj = {
        linkNo: this.selectionRows[0].linkNo
      }
      this.$refs.HisListPush.onShow(obj)

      console.log(this.selectionRows, '----')
    },
    pushtosap() {
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn(this.$t('请至少选择一条数据'))
        return
      } else {
        this.Ids = []
        this.selectionRows.forEach((item) => {
          let choseId = {
            id: item.id
          }
          this.Ids.push(choseId)
        })
        console.log(this.Ids, '我是id和数量')
      }
      var that = this
      that.$confirm({
        title: this.$t('确认操作'),
        content: this.$t('是否批量推送SAP?'),
        onOk: function() {
          that.loading1 = true
          postAction(`/push/lwPushItem/posttosap`, {
            list01: that.Ids,
            sourceType: 'pushtosap'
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
    initDictConfig() {
    },
    //   loadData(arg) {
    //   if(!this.url.list){
    //     this.$message.error("请设置url.list属性!")
    //     return
    //   }
    //   //加载数据 若传入参数1则加载第一页的内容
    //   if (arg === 1) {
    //     this.ipagination.current = 1;
    //   }
    //   var params = this.getQueryParams();//查询条件
    //   params.taskType = this.taskType
    //   this.loading = true;
    //   getAction(this.url.list, params).then((res) => {
    //     if (res.success) {
    //       this.dataSource = res.result.records||res.result;
    //       if(res.result.total)
    //       {
    //         this.ipagination.total = res.result.total;
    //       }
    //       //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
    //     }
    //     if(res.code===510){
    //       this.$message.warning(res.message)
    //     }
    //     this.loading = false;
    //   })
    // },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'taskNo', text: '任务单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'materialCode', text: '物料件号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'materialName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'stackNo', text: '载具码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supplierCode', text: '供应商代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supplierName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'taskType', text: '任务类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkName', text: '关联单号名称', dictCode: '' })
     fieldList.push({ type: 'string', value: 'sourceType', text: this.$t('源类型'), dictCode: '' })
      fieldList.push({ type: 'string', value: 'sourceStorage', text: this.$t('源仓位'), dictCode: '' })
      // fieldList.push({type:'string',value:'huozhu',text:'调入货主',dictCode:''})
            fieldList.push({ type: 'string', value: 'tarType', text: this.$t('目标类型'), dictCode: '' })

      fieldList.push({ type: 'string', value: 'tarStorage', text: this.$t('目标仓位'), dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'taskNum', text: '任务数量', dictCode: '' })
      // fieldList.push({type:'string',value:'taskUnit',text:'任务单位',dictCode:''})
      fieldList.push({ type: 'BigDecimal', value: 'completeNum', text: '已完成数量', dictCode: '' })
      // fieldList.push({type:'int',value:'isChange',text:'单位是否转换',dictCode:'is_select'})
      fieldList.push({ type: 'string', value: 'workClass', text: '班次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'reqUser', text: '请求人', dictCode: '' })
      fieldList.push({ type: 'date', value: 'reqTime', text: '请求时间' })
      fieldList.push({ type: 'string', value: 'operUser', text: '操作人', dictCode: '' })
      fieldList.push({ type: 'date', value: 'operTime', text: '最后操作时间' })
      fieldList.push({ type: 'BigDecimal', value: 'standardHour', text: '标准工时(分)', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'limitHour', text: '处理时限（分）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'priority', text: '任务优先级', dictCode: '' })
      fieldList.push({ type: 'string', value: 'approUser', text: '审核人', dictCode: '' })
      fieldList.push({ type: 'date', value: 'approTime', text: '最后审核时间' })
      fieldList.push({ type: 'string', value: 'dealStatus', text: '处理状态', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isUnnormal', text: '是否异常单', dictCode: '' })
      fieldList.push({ type: 'string', value: 'produceBatchNo', text: '生产批次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'imBatchNo', text: '生产日期', dictCode: '' })
      fieldList.push({ type: 'string', value: 'fileId', text: '附件ID', dictCode: '' })
      fieldList.push({ type: 'string', value: 'taskStatus', text: '任务状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkNo', text: '关联单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'linkType', text: '关联类型', dictCode: '' })
      // fieldList.push({type:'string',value:'linkLineItemNo',text:'关联行项目号',dictCode:''})
      // fieldList.push({type:'date',value:'bakTime',text:'备份时间'})
      fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped lang='less'>
@import '~@assets/less/common.less';

.ant-table-row-cell-break-word {
  text-align: center;
}
</style>