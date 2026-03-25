<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="扫描内容01">
              <a-input placeholder="请输入扫描内容01" v-model="queryParam.query01"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="扫描内容02">
              <a-input placeholder="请输入扫描内容02" v-model="queryParam.query02"></a-input>
            </a-form-item>
          </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="扫描内容03">
              <a-input placeholder="请输入扫描内容03" v-model="queryParam.query03"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="扫描内容29">
              <a-input placeholder="请输入扫描内容29" v-model="queryParam.query29"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('创建人')">
              <a-input :placeholder="$t('请输入创建人')" v-model="queryParam.createBy"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="10" :lg="14" :md="12" :sm="24">
            <a-form-item :label="$t('创建时间')">
              <j-date
                :placeholder="$t('请选择开始日期')"
                class="query-group-cust"
                dateFormat="YYYY-MM-DD HH:mm:ss"
                v-model="queryParam.createTime_begin"
              ></j-date>
              <span class="query-group-split-cust"></span>
              <j-date
                :placeholder="$t('请选择结束日期')"
                class="query-group-cust"
                dateFormat="YYYY-MM-DD HH:mm:ss"
                v-model="queryParam.createTime_end"
              ></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>

            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button type="primary" icon="download" @click="handleExportXls('PDA扫描历史记录')">导出</a-button>

      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>

    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <e-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        :columns="columns"
        headingCode="BusiLwPda01List"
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
          <a-popconfirm :title="$t('确定编辑?')" @confirm="() => handleEdit(record)">
            <a>{{ $t('编辑') }}</a>
          </a-popconfirm>
          <!--          <a @click="handleEdit(record)">编辑</a>-->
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

    <busi-lw-pda01-modal ref="modalForm" @ok="modalFormOk"></busi-lw-pda01-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BusiLwPda01Modal from './modules/BusiLwPda01Modal'

  export default {
    name: 'BusiLwPda01List',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      BusiLwPda01Modal
    },
    data () {
      return {
        description: 'PDA扫描记录',
        // 表头
        columns: [
/*          {
            title: '#',
            dataIndex: '',
            key:'rowIndex',
            width:60,
            align:"center",
            customRender:function (t,r,index) {
              return parseInt(index)+1;
            }
          }, */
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
            title: '扫描内容01',
            align: 'center',
            dataIndex: 'query01'
          },
          {
            title: '扫描内容02',
            align: 'center',
            dataIndex: 'query02'
          },
          {
            title: '扫描内容03',
            align: 'center',
            dataIndex: 'query03'
          },
          {
            title: '扫描内容04',
            align: 'center',
            dataIndex: 'query04'
          },
          {
            title: '扫描内容05',
            align: 'center',
            dataIndex: 'query05'
          },
          {
            title: '扫描内容06',
            align: 'center',
            dataIndex: 'query06'
          },
          {
            title: '扫描内容07',
            align: 'center',
            dataIndex: 'query07'
          },
          {
            title: '扫描内容08',
            align: 'center',
            dataIndex: 'query08'
          },
          {
            title: '扫描内容09',
            align: 'center',
            dataIndex: 'query09'
          },
          {
            title: '扫描内容10',
            align: 'center',
            dataIndex: 'query10'
          },
          {
            title: '扫描内容11',
            align: 'center',
            dataIndex: 'query11'
          },
          {
            title: '扫描内容12',
            align: 'center',
            dataIndex: 'query12'
          },
          {
            title: '扫描内容13',
            align: 'center',
            dataIndex: 'query13'
          },
          {
            title: '扫描内容14',
            align: 'center',
            dataIndex: 'query14'
          },
          {
            title: '扫描内容15',
            align: 'center',
            dataIndex: 'query15'
          },
          {
            title: '扫描内容16',
            align: 'center',
            dataIndex: 'query16'
          },
          {
            title: '扫描内容17',
            align: 'center',
            dataIndex: 'query17'
          },
          {
            title: '扫描内容18',
            align: 'center',
            dataIndex: 'query18'
          },
          {
            title: '扫描内容19',
            align: 'center',
            dataIndex: 'query19'
          },
          {
            title: '扫描内容20',
            align: 'center',
            dataIndex: 'query20'
          },
          {
            title: '扫描内容21',
            align: 'center',
            dataIndex: 'query21'
          },
          {
            title: '扫描内容22',
            align: 'center',
            dataIndex: 'query22'
          },
          {
            title: '扫描内容23',
            align: 'center',
            dataIndex: 'query23'
          },
          {
            title: '扫描内容24',
            align: 'center',
            dataIndex: 'query24'
          },
          {
            title: '扫描内容25',
            align: 'center',
            dataIndex: 'query25'
          },
          {
            title: '扫描内容26',
            align: 'center',
            dataIndex: 'query26'
          },
          {
            title: '扫描内容27',
            align: 'center',
            dataIndex: 'query27'
          },
          {
            title: '扫描内容28',
            align: 'center',
            dataIndex: 'query28'
          },
          {
            title: '扫描内容29',
            align: 'center',
            dataIndex: 'query29'
          },
          {
            title: '扫描内容30',
            align: 'center',
            dataIndex: 'query30'
          },
          {
            title: '数值01',
            align: 'center',
            dataIndex: 'num01'
          },
          {
            title: '数值02',
            align: 'center',
            dataIndex: 'num02'
          },
          {
            title: '数值03',
            align: 'center',
            dataIndex: 'num03'
          },
          {
            title: '数值04',
            align: 'center',
            dataIndex: 'num04'
          },
          {
            title: '数值05',
            align: 'center',
            dataIndex: 'num05'
          },
          {
            title: '数值06',
            align: 'center',
            dataIndex: 'num06'
          },
          {
            title: '数值07',
            align: 'center',
            dataIndex: 'num07'
          },
          {
            title: '数值08',
            align: 'center',
            dataIndex: 'num08'
          },
          {
            title: '数值09',
            align: 'center',
            dataIndex: 'num09'
          },
          {
            title: '数值10',
            align: 'center',
            dataIndex: 'num10'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align: 'center',
            fixed: 'right',
            width: 147,
            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: '/pda/busiLwPda01His/list',
          delete: '/pda/busiLwPda01His/delete',
          deleteBatch: '/pda/busiLwPda01His/deleteBatch',
          exportXlsUrl: '/pda/busiLwPda01His/exportXls',
          importExcelUrl: 'pda/busiLwPda01His/importExcel'

        },
        dictOptions: {},
        superFieldList: []
      }
    },
    created() {
    this.getSuperFieldList()
    },
    computed: {
      importExcelUrl: function() {
        return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
      }
    },
    methods: {
      initDictConfig() {
      },
      getSuperFieldList() {
        const fieldList = []
        fieldList.push({ type: 'string', value: 'query01', text: '扫描内容01', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query02', text: '扫描内容02', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query03', text: '扫描内容03', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query04', text: '扫描内容04', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query05', text: '扫描内容05', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query06', text: '扫描内容06', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query07', text: '扫描内容07', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query08', text: '扫描内容08', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query09', text: '扫描内容09', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query10', text: '扫描内容10', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query11', text: '扫描内容11', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query12', text: '扫描内容12', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query13', text: '扫描内容13', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query14', text: '扫描内容14', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query15', text: '扫描内容15', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query16', text: '扫描内容16', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query17', text: '扫描内容17', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query18', text: '扫描内容18', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query19', text: '扫描内容19', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query20', text: '扫描内容20', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query21', text: '扫描内容21', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query22', text: '扫描内容22', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query23', text: '扫描内容23', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query24', text: '扫描内容24', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query25', text: '扫描内容25', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query26', text: '扫描内容26', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query27', text: '扫描内容27', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query28', text: '扫描内容28', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query29', text: '扫描内容29', dictCode: '' })
        fieldList.push({ type: 'string', value: 'query30', text: '扫描内容30', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'num01', text: '数值01', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'num02', text: '数值02', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'num03', text: '数值03', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'num04', text: '数值04', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'num05', text: '数值05', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'num06', text: '数值06', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'num07', text: '数值07', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'num08', text: '数值08', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'num09', text: '数值09', dictCode: '' })
        fieldList.push({ type: 'BigDecimal', value: 'num10', text: '数值10', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
