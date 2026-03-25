<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('设备编号')">
              <a-input :placeholder="$t('请输入设备编号')" v-model="queryParam.macNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('设备名称')">
              <a-input :placeholder="$t('请输入设备名称')" v-model="queryParam.macName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('点检单号')">
              <a-input :placeholder="$t('请输入点检单号')" v-model="queryParam.checkNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a> -->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <!--      <a-button @click="handleAdd" type="primary" v-has="'admin:sbdjjlAdd'" icon="plus">{{$t('新增')}}</a-button>-->
      <!--      <a-button type="primary" icon="download" v-has="'admin:sbdjjlExp'" @click="handleExportXls('设备点检记录')">{{$t('导出')}}</a-button>-->
      <!--      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">-->
      <!--        <a-button type="primary" v-has="'admin:sbdjjlImp'" icon="import">{{$t('导入')}}</a-button>-->
      <!--      </a-upload>-->
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0"> -->
      <!-- <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>{{$t('删除')}}</a-menu-item>
        </a-menu> -->
      <!-- <a-button style="margin-left: 8px"> {{$t('批量操作')}} <a-icon type="down" /></a-button> -->
      <!-- </a-dropdown> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }} <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:sbdjjlClear'">{{ $t('清空') }}</a>
      </div>

      <a-tabs @change="tabChange" defaultActiveKey="未点检">
        <a-tab-pane :tab="this.$t('未点检')+'('+total1+')'" key="未点检" >
          <e-table
            headingCode="OtInspRecordList"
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
              <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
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
                v-has="'admin:sbdjjlDwLoad'">
                {{ $t('下载') }}
              </a-button>
            </template>

            <span slot="action" slot-scope="text, record">
              <a @click="handleEdit(record)" v-has="'admin:sbdjjlEdit'">{{ $t('编辑') }}</a>

              <a-divider type="vertical" v-has="'admin:sbdjjlEdit'"/>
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
          </a-dropdown> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <a-divider type="vertical" v-has="'admin:sbdjjlCdjP'"/>
              <a-popconfirm :title="$t('确定取消点检计划吗?')" @confirm="() => handleDelete(record.id)">
                <a v-has="'admin:sbdjjlCdjP'">{{ $t('取消点检计划') }}</a>
              </a-popconfirm>
            </span>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="this.$t('已点检')+'('+total2+')'" key="已点检" >
          <e-table
            headingCode="OtInspRecordList"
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
              <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
            </template>
            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)">
                {{ $t('下载') }}
              </a-button>
            </template>

            <span slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->

              <!-- <a-divider type="vertical" /> -->
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            <!-- <a-divider type="vertical" />
            <a-popconfirm title="确定取消点检计划吗?" @confirm="() => handleDelete(record.id)">
             <a>取消点检计划</a>
          </a-popconfirm> -->
            </span>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="this.$t('已取消')+'('+total3+')'" key="已取消" >
          <e-table
            headingCode="OtInspRecordList"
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
              <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
            </template>
            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
              <a-button
                v-else
                :ghost="true"
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)">
                {{ $t('下载') }}
              </a-button>
            </template>

            <span slot="action" slot-scope="text, record">
              <!-- <a @click="handleEdit(record)">{{$t('编辑')}}</a> -->

              <a-divider type="vertical" />
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
            <!-- <a-divider type="vertical" />
            <a-popconfirm title="确定取消点检计划吗?" @confirm="() => handleDelete(record.id)">
             <a>取消点检计划</a>
          </a-popconfirm> -->
            </span>
          </e-table>
        </a-tab-pane>
      </a-tabs>
    </div>

    <ot-insp-record-modal ref="modalForm" @ok="modalFormOk"/>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import OtInspRecordModal from './modules/OtInspRecordModal'
  import { getAction } from '@/api/manage'
  import '@/assets/less/TableExpand.less'

  export default {
    name: 'OtInspRecordList',
    mixins: [JeecgListMixin],
    components: {
      OtInspRecordModal
    },
    data () {
      return {
        description: '设备点检记录管理页面',
        total1: '0',
        total2: '0',
        total3: '0',
        disableMixinCreated: true,
        imStatus: '未点检',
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
            title: this.$t('设备编号'),
            align: 'center',
            dataIndex: 'macNo'
          },
          {
            title: this.$t('设备名称'),
            align: 'center',
            dataIndex: 'macName'
          },
          {
            title: this.$t('点检单号'),
            align: 'center',
            dataIndex: 'checkNo'
          },
          {
            title: this.$t('点检时间'),
            align: 'center',
            dataIndex: 'checkTime',
            customRender: function (text) {
              return !text ? '' : (text.length > 10 ? text.substr(0, 10) : text)
            }
          },
          {
            title: this.$t('点检状态'),
            align: 'center',
            dataIndex: 'checkStatus'
          },
          {
            title: this.$t('点检人'),
            align: 'center',
            dataIndex: 'checkPeo'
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
          }
          // {
          //   title:'是否删除',
          //   align:"center",
          //   dataIndex: 'isDel'
          // },
        ],
        url: {
          list: '/ot/otInspRecord/list',
          delete: '/ot/otInspRecord/delete',
          deleteBatch: '/ot/otInspRecord/deleteBatch',
          exportXlsUrl: '/ot/otInspRecord/exportXls',
          importExcelUrl: 'ot/otInspRecord/importExcel'

        },
        expandedRowKeys: [],
        dictOptions: {},
        superFieldList: []
      }
    },
    created() {
      this.getSuperFieldList()
      this.loadData()
    },
    computed: {
      importExcelUrl: function() {
        return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
      }
    },
    methods: {
      initDictConfig() {
      },
      tabChange(active) {
        this.imStatus = active
        this.loadData()
      },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      // 加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      const params = this.getQueryParams()// 查询条件
      // console.log(params,'88899')
      params.checkStatus = this.imStatus
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          // update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          if (this.imStatus == '未点检') {
            this.total1 = res.result.total
          } else if (this.imStatus == '已点检') {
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
    handleExpand(expanded, record) {
        this.expandedRowKeys = []
        if (expanded === true) {
          this.expandedRowKeys.push(record.id)
        }
      },
      getSuperFieldList() {
        const fieldList = []
         fieldList.push({ type: 'string', value: 'macNo', text: '设备编号', dictCode: '' })
         fieldList.push({ type: 'string', value: 'macName', text: '设备名称', dictCode: '' })
         fieldList.push({ type: 'string', value: 'checkNo', text: '点检单号', dictCode: '' })
         fieldList.push({ type: 'date', value: 'checkTime', text: '点检时间' })
         fieldList.push({ type: 'string', value: 'checkStatus', text: '点检状态', dictCode: '' })
         fieldList.push({ type: 'string', value: 'checkPeo', text: '点检人', dictCode: '' })
         fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
        //  fieldList.push({type:'int',value:'isDel',text:'是否删除',dictCode:''})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
