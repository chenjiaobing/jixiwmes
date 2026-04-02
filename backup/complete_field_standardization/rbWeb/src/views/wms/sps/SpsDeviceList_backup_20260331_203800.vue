<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="设备类型">
              <j-dict-select-tag placeholder="请选择设备类型" v-model="queryParam.deviceType" dictCode="device_type"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="设备编号">
              <a-input placeholder="请输入设备编号" v-model="queryParam.deviceNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="标签id">
              <a-input placeholder="请输入设备编号" v-model="queryParam.bqId"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="设备位置">
              <a-input placeholder="请输入设备位置" v-model="queryParam.devicePosition"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="设备名称">
                <a-input placeholder="请输入设备名称" v-model="queryParam.deviceName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="设备状态">
                <j-dict-select-tag placeholder="请选择设备状态" v-model="queryParam.status" dictCode="device_status"/>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('sps设备管理表')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>

      <a-button @click="mspDianliang" type="primary" icon="plus">点亮墨水屏</a-button>
      <a-button @click="mspcq('cq')" type="primary" icon="plus">重启</a-button>
      <a-button @click="mspcq('qp')" type="primary" icon="plus">清屏</a-button>
      <a-button @click="mspcq('glzd')" type="primary" icon="plus">功率最大</a-button>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <e-table headingCode="SpsDeviceList"
        ref="table"
        size="middle"

        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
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

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">编辑</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">详情</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </e-table>
    </div>

    <sps-device-modal ref="modalForm" @ok="modalFormOk"></sps-device-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import SpsDeviceModal from './modules/SpsDeviceModal'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'
  import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

  export default {
    name: 'SpsDeviceList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      SpsDevi
      OperateGuidance,
    },
    data () {
      return {
        description: 'sps设备管理表管理页面',
        // 表头
        columns: [
          {
            title: '#',
            dataIndex: '',
            key:'rowIndex',
            width:60,
            align:"center",
            customRender:function (t,r,index) {
              return parseInt(index)+1;
            }
          },
          {
            title:'仓库代码',
            align:"center",
            dataIndex: 'attr1'
          },
          {
            title:'设备类型',
            align:"center",
            dataIndex: 'deviceType_dictText'
          },
          {
            title:'设备编号',
            align:"center",
            dataIndex: 'deviceNo'
          },
          {
            title:'设备名称',
            align:"center",
            dataIndex: 'deviceName'
          },
          {
            title:'亮灯状态',
            align:"center",
            dataIndex: 'status_dictText'
          },
          {
            title:'标签id',
            align:"center",
            dataIndex: 'bqId'
          },
          {
            title:'设备电量',
            align:"center",
            dataIndex: 'deviceq'
          },
          {
            title:'设备位置',
            align:"center",
            dataIndex: 'devicePosition'
          },
          {
            title:'设备说明',
            align:"center",
            dataIndex: 'deviceDesc'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            fixed:"right",

            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: "/sps/spsDevice/list",
          delete: "/sps/spsDevice/delete",
          deleteBatch: "/sps/spsDevice/deleteBatch",
          exportXlsUrl: "/sps/spsDevice/exportXls",
          importExcelUrl: "sps/spsDevice/importExcel",

        },
        dictOptions:{},
        superFieldList:[],
      }
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_SPS_SPSDEVICELIST')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\sps\SpsDeviceList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList();
    },
    computed: {
      importExcelUrl: function(){
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      },
    },
    methods: {
      initDictConfig(){
      },
      mspDianliang(){
        getAction('/sps/busi/testOffLamp',{
          ids:this.selectedRowKeys.join(',')
        }).then(res => {
          if (res.success) {
              this.statusTotal1 = res.result
              this.$message.success(res.message)
            }else{
              this.$message.error(res.message)
            }
        })
      },
      mspcq(type){
        getAction('/sps/busi/offLamp1',{
          ids:this.selectedRowKeys.join(','),
          type: type
        }).then(res => {
          if (res.success) {
              this.statusTotal1 = res.result
              this.$message.success(res.message)
            }else{
              this.$message.error(res.message)
            }
        })
      },
      getSuperFieldList(){
        let fieldList=[];
        fieldList.push({type:'string',value:'deviceType',text:'设备类型',dictCode:'device_type'})
        fieldList.push({type:'string',value:'deviceNo',text:'设备编号',dictCode:''})
        fieldList.push({type:'string',value:'deviceName',text:'设备名称',dictCode:''})
        fieldList.push({type:'string',value:'status',text:'设备状态',dictCode:'device_status'})
        fieldList.push({type:'string',value:'deviceq',text:'设备电量',dictCode:''})
        fieldList.push({type:'popup',value:'devicePosition',text:'设备位置', popup:{code:'base_bin_pop',field:'warehouseCode',orgFields:'warehouseCode',destFields:'whNo'}})
        fieldList.push({type:'string',value:'deviceDesc',text:'设备说明',dictCode:''})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>