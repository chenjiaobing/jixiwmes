<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
              <a-input :placeholder="$t('请输入物料名称')" v-model="queryParam.goodsName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
<!--               <j-popup-->
<!--                :placeholder="$t('请选择物料件号')"-->
<!--                v-model="queryParam.goodsNo"-->
<!--                code="base_goods"-->
<!--                org-fields="goods_no,goods_name"-->
<!--                dest-fields="goodsNo,goodsName"-->
<!--                :field="getPopupField('goodsNo,goodsName')"-->
<!--                :multi="true"-->
<!--              />-->
              <a-input :placeholder="$t('请输入物料件号')" v-model="queryParam.goodsNo"></a-input>
            </a-form-item>
          </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商代码')">
                <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.supplyNo"></a-input>
              </a-form-item>
            </a-col>
            <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input :placeholder="$t('请输入供应商名称')" v-model="queryParam.supplyName"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{$t('重置')}}</a-button>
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
      <a-button @click="handleAdd" type="primary" icon="plus"  v-has="'BaseGoodsSupplyList:Add'">{{$t('新增')}}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('base_goods_supply')" v-has="'BaseGoodsSupplyList:download'">{{$t('导出')}}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
        v-has="'BaseGoodsSupplyList:import'"
      >
        <a-button type="primary" icon="import">{{$t('导入')}}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete" v-has="'BaseGoodsSupplyList:delete'"/>{{$t('删除')}}
          </a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px">
          {{$t('批量操作')}}
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected">{{$t('清空')}}</a>
      </div>

      <e-table headingCode="BaseGoodsSupplyList"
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
        @change="handleTableChange"
      >
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无图片')}}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width:80px;font-size: 12px;font-style: italic;"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无文件')}}</span>
          <a v-else  @click="downloadFile(text)" >{{$t('下载')}}</a>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)" v-has="'BaseGoodsSupplyList:Edit'">{{$t('编辑')}}</a>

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
          <a @click="handleDetail(record)">{{$t('详情')}}</a>
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a v-has="'BaseGoodsSupplyList:delete'">{{$t('删除')}}</a>
          </a-popconfirm>
        </span>
      </e-table>
    </div>

    <base-goods-supply-modal ref="modalForm" @ok="modalFormOk"></base-goods-supply-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BaseGoodsSupplyModal from './modules/BaseGoodsSupplyModal'

export default {
  name: 'BaseGoodsSupplyList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BaseGoodsSupp
      OperateGuidance,
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: 'base_goods_supply管理页面',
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
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'goodsName'
        },
        {
          title: this.$t('物料件号'),
          align: 'center',
          dataIndex: 'goodsNo'
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'supplyNo'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'supplyName'
        },
        {
          title: this.$t('供应商物料编码'),
          align: 'center',
          dataIndex: 'supplyGoodsNo'
        },
        {
          title: this.$t('堆码层数'),
          align: 'center',
          dataIndex: 'dmNum'
        },
        {
          title: this.$t('堆码每层箱数'),
          align: 'center',
          dataIndex: 'dmBoxNum'
        },
        {
          title: this.$t('每箱数量'),
          align: 'center',
          dataIndex: 'eachDBoxNum'
        },
        // {
        //   title: this.$t('物料分类'),
        //   align: 'center',
        //   dataIndex: 'goodsType'
        // },
        // {
        //   title: this.$t('物料分类描述'),
        //   align: 'center',
        //   dataIndex: 'goodsTypeDesc'
        // },
        {
          title: this.$t('检验类型'),
          align: 'center',
          dataIndex: 'mianjianType_dictText'
        },
        {
          title: this.$t('是否带板'),
          align: 'center',
          dataIndex: 'isStack_dictText'
        },
        // {
        //   title: this.$t('有效开始时间'),
        //   align: 'center',
        //   dataIndex: 'actStartDate'
        // },
        // {
        //   title: this.$t('有效结束时间'),
        //   align: 'center',
        //   dataIndex: 'actEndDate'
        // },
        {
          title: this.$t('物料供应商附件'),
          align: 'center',
          dataIndex: 'goodsSupplyFileId',
          scopedSlots: {customRender: 'fileSlot'}
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'action' }
        },
      ],
      url: {
        list: '/base/baseGoodsSupply/list',
        delete: '/base/baseGoodsSupply/delete',
        deleteBatch: '/base/baseGoodsSupply/deleteBatch',
        exportXlsUrl: '/base/baseGoodsSupply/exportXls',
        importExcelUrl: 'base/baseGoodsSupply/importExcel'
      },
      dictOptions: {},
      superFieldList: []
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BASE_BASEGOODSSUPPLYLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\base\BaseGoodsSupplyList.vue').then((res) => {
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
  methods: {
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
      fieldList.push({
        type: 'popup',
        value: 'goodsNo',
        text: '物料件号',
        popup: { code: 'base_goods', field: 'goods_no', orgFields: 'goods_no', destFields: 'goodsNo' }
      })
      fieldList.push({ type: 'string', value: 'supplyNo', text: '供应商代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supplyName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supplyGoodsNo', text: '供应商物料编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'dmNum', text: '堆码层数', dictCode: '' })
      fieldList.push({ type: 'string', value: 'dmBoxNum', text: '堆码每层箱数', dictCode: '' })
      fieldList.push({ type: 'string', value: 'eachDBoxNum', text: '每堆箱数', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsType', text: '物料分类', dictCode: '' })
      fieldList.push({ type: 'datetime', value: 'actStartDate', text: '有效开始时间' })
      fieldList.push({ type: 'datetime', value: 'actEndDate', text: '有效结束时间' })
      fieldList.push({ type: 'string', value: 'goodsSupplyFileId', text: '物料供应商附件', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>