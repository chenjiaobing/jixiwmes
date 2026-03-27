<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter="searchQuery">
        <a-row :gutter="24">
            <a-col :xl="12" :lg="10" :md="12" :sm="24">
            <a-form-item :label="$t('时间')">
              <j-date
                :placeholder="$t('请选择开始时间')"
                class="query-group-cust"
                :showTime="false"
                dateFormat="YYYY-MM-DD"
                v-model="queryParam.startTime"
              ></j-date>
              <span class="query-group-split-cust"></span>
              <j-date
                :placeholder="$t('请选择结束时间')"
                class="query-group-cust"
                :showTime="false"
                dateFormat="YYYY-MM-DD"
                v-model="queryParam.endTime"
              ></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
            <a-input v-model="queryParam.suply" :placeholder="$t('请输入供应商代码')"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
            <a-input v-model="queryParam.goods" :placeholder="$t('请输入物料件号')"/>
            </a-form-item>
          </a-col>
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('操作人')">
            <a-input v-model="queryParam.userName" :placeholder="$t('请输入操作人')"/>
            </a-form-item>
          </a-col> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{$t('重置')}}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button type="primary"
v-has="'admin:sfczbExp'"
icon="download"
      @click="handleExportXls3('数据总表')">{{$t('导出')}}</a-button>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected" v-has="'admin:rkTkClear'">{{$t('清空')}}</a>
      </div>

      <a-table
        ref="table"
        size="middle"
        bordered
        rowKey="index"
        :columns="columns"
        :scroll="{x:1910}"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange"
      >

        <template v-slot:query15="text, record">
<span  >
          <a @click="getBuyOrder(record,'shangjia')">{{record.query15}}</a>
        </span>
</template>
        <template v-slot:query16="text, record">
<span  >
          <a @click="getBuyOrder(record,'jianyan')">{{record.query16}}</a>
        </span>
</template>
        <template v-slot:query17="text, record">
<span  >
          <a @click="getBuyOrder(record,'faliao')">{{record.query17}}</a>
        </span>
</template>
        <template v-slot:query18="text, record">
<span  >
          <a @click="getBuyOrder(record,'zth')">{{record.query18}}</a>
        </span>
</template>
        <template v-slot:query24="text, record">
<span  >
          <a @click="getBuyOrder4(record,'cjrk')">{{record.query24}}</a>
        </span>
</template>
        <template v-slot:query25="text, record">
<span  >
          <a @click="getBuyOrder4(record,'sfrk')">{{record.query25}}</a>
        </span>
</template>
        <template v-slot:query26="text, record">
<span  >
          <a @click="getBuyOrder4(record,'gysfxlprk')">{{record.query26}}</a>
        </span>
</template>
        <template v-slot:query27="text, record">
<span  >
          <a @click="getBuyOrder4(record,'gysfxblprk')">{{record.query27}}</a>
        </span>
</template>
        <template v-slot:query28="text, record">
<span  >
          <a @click="getBuyOrder4(record,'zjcfxlprk')">{{record.query28}}</a>
        </span>
</template>
        <template v-slot:query29="text, record">
<span  >
          <a @click="getBuyOrder4(record,'zjcfxblprk')">{{record.query29}}</a>
        </span>
</template>
        <template v-slot:query30="text, record">
<span  >
          <a @click="getBuyOrder4(record,'lfzly')">{{record.query30}}</a>
        </span>
</template>
        <template v-slot:query31="text, record">
<span  >
          <a @click="getBuyOrder4(record,'gfzly')">{{record.query31}}</a>
        </span>
</template>
        <template v-slot:query45="text, record">
<span  >
          <a @click="getBuyOrder5(record,'gyslpth')">{{record.query45}}</a>
        </span>
</template>
        <template v-slot:query46="text, record">
<span  >
          <a @click="getBuyOrder5(record,'lftsf')">{{record.query46}}</a>
        </span>
</template>
        <template v-slot:query47="text, record">
<span  >
          <a @click="getBuyOrder5(record,'lftgys')">{{record.query47}}</a>
        </span>
</template>
        <template v-slot:query48="text, record">
<span  >
          <a @click="getBuyOrder5(record,'lpfxgys')">{{record.query48}}</a>
        </span>
</template>
        <template v-slot:query49="text, record">
<span  >
          <a @click="getBuyOrder5(record,'blpfxgys')">{{record.query49}}</a>
        </span>
</template>
        <template v-slot:query51="text, record">
<span  >
          <a @click="getBuyOrder5(record,'lpfxzjc')">{{record.query51}}</a>
        </span>
</template>
        <template v-slot:query52="text, record">
<span  >
          <a @click="getBuyOrder5(record,'blpfxzjc')">{{record.query52}}</a>
        </span>
</template>
        <template v-slot:query53="text, record">
<span  >
          <a @click="getBuyOrder5(record,'wwfzck')">{{record.query53}}</a>
        </span>
</template>
        <template v-slot:query54="text, record">
<span  >
          <a @click="getBuyOrder5(record,'dzjth')">{{record.query54}}</a>
        </span>
</template>

        <template v-slot:query56="text, record">
<span  >
          <a @click="getBuyOrder1(record,'gyszclf')">{{record.query56}}</a>
        </span>
</template>
        <template v-slot:query57="text, record">
<span  >
          <a @click="getBuyOrder(record,'jianyan')">{{record.query57}}</a>
        </span>
</template>
        <template v-slot:query58="text, record">
<span  >
          <a @click="getBuyOrder1(record,'rbwlzclf')">{{record.query58}}</a>
        </span>
</template>
        <template v-slot:query59="text, record">
<span  >
          <a @click="getBuyOrder1(record,'fzzclf')">{{record.query59}}</a>
        </span>
</template>


        <template v-slot:query61="text, record">
<span  >
          <a @click="getBuyOrder5(record,'xtdh')">{{record.query61}}</a>
        </span>
</template>
        <template v-slot:query62="text, record">
<span  >
          <a @click="getBuyOrder5(record,'fzdh')">{{record.query62}}</a>
        </span>
</template>
        <template v-slot:query63="text, record">
<span  >
          <a @click="getBuyOrder5(record,'jpdh')">{{record.query63}}</a>
        </span>
</template>
        <template v-slot:query64="text, record">
<span  >
          <a @click="getBuyOrder5(record,'cbdh')">{{record.query64}}</a>
        </span>
</template>

        <template v-slot:query66="text, record">
<span  >
          <a @click="getBuyOrder2(record,'xbtjp')">{{record.query66}}</a>
        </span>
</template>
        <template v-slot:query67="text, record">
<span  >
          <a @click="getBuyOrder2(record,'xbtlp')">{{record.query67}}</a>
        </span>
</template>
        <template v-slot:query68="text, record">
<span  >
          <a @click="getBuyOrder2(record,'fztjp')">{{record.query68}}</a>
        </span>
</template>
        <template v-slot:query69="text, record">
<span  >
          <a @click="getBuyOrder2(record,'fztlp')">{{record.query69}}</a>
        </span>
</template>
        <template v-slot:query70="text, record">
<span  >
          <a @click="getBuyOrder2(record,'jptlp')">{{record.query70}}</a>
        </span>
</template>
        <template v-slot:query71="text, record">
<span  >
          <a @click="getBuyOrder2(record,'cbtlp')">{{record.query71}}</a>
        </span>
</template>

        <template v-slot:query72="text, record">
<span  >
          <a @click="getBuyOrder3(record,'lptz')">{{record.query72}}</a>
        </span>
</template>
        <template v-slot:query73="text, record">
<span  >
          <a @click="getBuyOrder3(record,'blptz')">{{record.query73}}</a>
        </span>
</template>

        <template v-slot:query33="text, record">
<span  >
          <a @click="getBuyOrder(record)">{{record.query33}}</a>
        </span>
</template>
        <template v-slot:query34="text, record">
<span  >
          <a @click="getBuyOrder1(record,'gfs')">{{record.query34}}</a>
        </span>
</template>
        <template v-slot:query35="text, record">
<span  >
          <a @click="getBuyOrder1(record,'lfs')">{{record.query35}}</a>
        </span>
</template>
        <template v-slot:query74="text, record">
<span  >
          <a @click="getBuyOrder(record,'lys')">{{record.query74}}</a>
        </span>
</template>
        <template v-slot:query37="text, record">
<span  >
          <a @click="getBuyOrder5(record,'zzll')">{{record.query37}}</a>
        </span>
</template>
        <template v-slot:query38="text, record">
<span  >
          <a @click="getBuyOrder5(record,'tzll')">{{record.query38}}</a>
        </span>
</template>
        <template v-slot:query39="text, record">
<span  >
          <a @click="getBuyOrder5(record,'hzll')">{{record.query39}}</a>
        </span>
</template>
        <template v-slot:query40="text, record">
<span  >
          <a @click="getBuyOrder5(record,'zcwlll')">{{record.query40}}</a>
        </span>
</template>
        <template v-slot:query41="text, record">
<span  >
          <a @click="getBuyOrder5(record,'bjll')">{{record.query41}}</a>
        </span>
</template>
        <template v-slot:query42="text, record">
<span  >
          <a @click="getBuyOrder5(record,'fxll')">{{record.query42}}</a>
        </span>
</template>
        <template v-slot:query43="text, record">
<span  >
          <a @click="getBuyOrder5(record,'3cll')">{{record.query43}}</a>
        </span>
</template>
      <template v-slot:outAll="text">
<span   align="center">{{text}}</span>
</template>
        <template v-slot:customTitle>
<span  class="more-info1">生产出库汇总
          <a-icon type="plus" class="plus-style1" @click="openMore('query32')" v-if="status == 0"/>
          <a-icon type="minus" class="plus-style1" @click="closeMore('query32')" v-if="status == 1"/>
      </span>
</template>
      <template v-slot:noOutAll="text">
<span   align="center">{{text}}</span>
</template>
        <template v-slot:customTitle1>
<span  class="more-info2">非生产出库汇总
          <a-icon type="plus" class="plus-style2" @click="openMore1('query36')" v-if="status1 == 0"/>
          <a-icon type="minus" class="plus-style2" @click="closeMore1('query36')" v-if="status1 == 1"/>
      </span>
</template>
  </a-table>
</div>
    <ReportTotalTaskModal ref="modalForm" @ok="modalFormOk" />
    <ReportTotalLyModal ref="modalForm1" @ok="modalFormOk" />
    <ReportTotalYkModal ref="modalForm2" @ok="modalFormOk" />
    <ReportTotalTzModal ref="modalForm3" @ok="modalFormOk" />
    <ReportTotalImModal ref="modalForm4" @ok="modalFormOk" />
    <ReportTotalOmModal ref="modalForm5" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import JDate from '../../../components/jeecg/JDate.vue'
import ReportTotalTaskModal from './modules/ReportTotalTaskModal'
import ReportTotalLyModal from './modules/ReportTotalLyModal'
import ReportTotalYkModal from './modules/ReportTotalYkModal'
import ReportTotalTzModal from './modules/ReportTotalTzModal'
import ReportTotalImModal from './modules/ReportTotalImModal'
import ReportTotalOmModal from './modules/ReportTotalOmModal'

  export default {
    name: 'ReportTotalList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
        JDate,
        ReportTotalTaskModal,
        ReportTotalLyModal,
        ReportTotalYkModal,
        ReportTotalTzModal,
        ReportTotalImModal,
        ReportTotalOmModal
    },
    data () {
      return {
        description: '任务-总表管理页面',
        isAddPoint:false,
        dataSource:[],
        status:0,
        flag:-1,
        flag1:-1,
        status1:0,
        // 表头
         columns: [
          {
            title: this.$t('供应商代码'),
            align:"center",
            width:120,
            dataIndex: 'query01',
            ellipsis: true,
            fixed: 'left'
          },
          {
            title: this.$t('供应商名称'),
            align:"center",
            width:120,
            dataIndex: 'query02',
            ellipsis: true,
            fixed: 'left'
          },
          {
            title: this.$t('物料件号'),
            align:"center",
            width:150,
            dataIndex: 'query03',
            ellipsis: true,
            fixed: 'left'
          },
          {
            title: this.$t('物料名称'),
            align:"center",
            width:120,
            dataIndex: 'query04',
            ellipsis: true,
            fixed: 'left'
          },
          {
            title: this.$t('检验类型'),
            align:"center",
            width:120,
            dataIndex: 'query06',
          },
          {
            title: this.$t('期初不良品库存'),
            align:"center",
            width:200,
            dataIndex: 'query08',
          },
          {
            title: this.$t('期初待检品库存'),
            align:"center",
            width:120,
            dataIndex: 'query09',
          },
          {
            title: this.$t('期初待修品库存'),
            align:"center",
            width:150,
            dataIndex: 'query10',
          },
          {
            title: this.$t('期初送检品库存'),
            align:"center",
            width:120,
            dataIndex: 'query11',
          },
          {
            title: this.$t('期初报检品库存'),
            align:"center",
            width:120,
            dataIndex: 'query12',
          },
          {
            title: this.$t('期初良品库存'),
            align:"center",
            width:120,
            dataIndex: 'query14',
          },
          {
            title: this.$t('良品入库数'),
            align:"center",
            width:120,
            dataIndex: 'query15',
            scopedSlots: { customRender: 'query15' }
          },
          {
            title: this.$t('不良品入库数'),
            align:"center",
            width:120,
            dataIndex: 'query16',
            scopedSlots: { customRender: 'query16' }
          },
           {
            title: this.$t('总出库'),
            align:"center",
            width:120,
            dataIndex: 'query17',
            scopedSlots: { customRender: 'query17' }
          },
          {
            title: this.$t('总退货'),
            align:"center",
            width:120,
            dataIndex: 'query18',
            scopedSlots: { customRender: 'query18' }
          },
          {
            title: this.$t('待检品结存'),
            align:"center",
            width:120,
            dataIndex: 'query19'
          },
          {
            title: this.$t('待修品结存'),
            align:"center",
            width:120,
            dataIndex: 'query20'
          },
          {
            title: this.$t('送检品结存'),
            align:"center",
            width:120,
            dataIndex: 'query21'
          },
          {
            title: this.$t('期末良品结存'),
            align:"center",
            width:120,
            dataIndex: 'query22'
          },
          {
            title: this.$t('期末占用结存'),
            align:"center",
            width:120,
            dataIndex: 'query75'
          },
          {
            title: this.$t('期末不良品结存'),
            align:"center",
            width:120,
            dataIndex: 'query23'
          },
          {
            title: this.$t('厂家入库'),
            align:"center",
            width:120,
            dataIndex: 'query24',
            scopedSlots: { customRender: 'query24' }
          },
          {
            title: this.$t('三方入库'),
            align:"center",
            width:120,
            dataIndex: 'query25',
            scopedSlots: { customRender: 'query25' }
          },
          {
            title: this.$t('供应商返修良品入库'),
            align:"center",
            width:160,
            dataIndex: 'query26',
            scopedSlots: { customRender: 'query26' }
          },
          {
            title: this.$t('供应商返修不良品入库'),
            align:"center",
            width:160,
            dataIndex: 'query27',
            scopedSlots: { customRender: 'query27' }
          },
          {
            title: this.$t('主机厂返修良品入库'),
            align:"center",
            width:160,
            dataIndex: 'query28',
            scopedSlots: { customRender: 'query28' }
          },
          {
            title: this.$t('主机厂返修不良品入库'),
            align:"center",
            width:160,
            dataIndex: 'query29',
            scopedSlots: { customRender: 'query29' }
          },
          {
            title: this.$t('料废再利用'),
            align:"center",
            width:120,
            dataIndex: 'query30',
            scopedSlots: { customRender: 'query30' }
          },
          {
            title: this.$t('工废再利用'),
            align:"center",
            width:120,
            dataIndex: 'query31',
            scopedSlots: { customRender: 'query31' }
          },
          {
            // title: this.$t('生产出库汇总'),
            align:"center",
            width:120,
            dataIndex: 'query32',
            key:'query32',
            slots:{ title:'customTitle'},
            scopedSlots: { customRender: 'outAll'} //汇总前字段长度30
          },
          {
            // title: this.$t('非生产出库汇总'),
            align:"center",
            width:120,
            dataIndex: 'query36',
            key:'query36',
            slots:{ title:'customTitle1'},
            scopedSlots: { customRender: 'noOutAll'}
          },
          {
            title: this.$t('退货出库汇总供应商'),
            align:"center",
            width:160,
            dataIndex: 'query44'
          },
          {
            title: this.$t('供应商良品退货'),
            align:"center",
            width:120,
            dataIndex: 'query45',
            scopedSlots: { customRender: 'query45' }
          },
          {
            title: this.$t('料废退三方'),
            align:"center",
            width:120,
            dataIndex: 'query46',
            scopedSlots: { customRender: 'query46' }
          },
          {
            title: this.$t('料废退供应商'),
            align:"center",
            width:120,
            dataIndex: 'query47',
            scopedSlots: { customRender: 'query47' }
          },
          {
            title: this.$t('良品返修供应商'),
            align:"center",
            width:120,
            dataIndex: 'query48',
            scopedSlots: { customRender: 'query48' }
          },
          {
            title: this.$t('不良品返修供应商'),
            align:"center",
            width:120,
            dataIndex: 'query49',
            scopedSlots: { customRender: 'query49' }
          },
          {
            title: this.$t('EGT借出汇总'),
            align:"center",
            width:120,
            dataIndex: 'query50'
          },
          {
            title: this.$t('良品返修主机厂'),
            align:"center",
            width:120,
            dataIndex: 'query51',
            scopedSlots: { customRender: 'query51' }
          },
          {
            title: this.$t('不良品返修主机厂'),
            align:"center",
            width:120,
            dataIndex: 'query52',
            scopedSlots: { customRender: 'query52' }
          },
          {
            title: this.$t('委外分装出库'),
            align:"center",
            width:120,
            dataIndex: 'query53',
            scopedSlots: { customRender: 'query53' }
          },
          {
            title: this.$t('呆滞件退货'),
            align:"center",
            width:120,
            dataIndex: 'query54',
            scopedSlots: { customRender: 'query54' }
          },
          {
            title: this.$t('不良品汇总'),
            align:"center",
            width:120,
            dataIndex: 'query55'
          },
          {
            title: this.$t('供应商制程料废'),
            align:"center",
            width:120,
            dataIndex: 'query56',
            scopedSlots: { customRender: 'query56' }
          },
          {
            title: this.$t('来料料废'),
            align:"center",
            width:120,
            dataIndex: 'query57',
            scopedSlots: { customRender: 'query57' }
          },
          {
            title: this.$t('睿博物流制程料废'),
            align:"center",
            width:120,
            dataIndex: 'query58',
            scopedSlots: { customRender: 'query58' }
          },
          {
            title: this.$t('分装制程料废'),
            align:"center",
            width:120,
            dataIndex: 'query59',
            scopedSlots: { customRender: 'query59' }
          },
          {
            title: this.$t('调货出库汇总'),
            align:"center",
            width:120,
            dataIndex: 'query60'
          },
          {
            title: this.$t('线体调货'),
            align:"center",
            width:120,
            dataIndex: 'query61',
            scopedSlots: { customRender: 'query61' }
          },
          {
            title: this.$t('分装调货'),
            align:"center",
            width:120,
            dataIndex: 'query62',
            scopedSlots: { customRender: 'query62' }
          },
          {
            title: this.$t('集配调货'),
            align:"center",
            width:120,
            dataIndex: 'query63',
            scopedSlots: { customRender: 'query63' }
          },
          {
            title: this.$t('拆包调货'),
            align:"center",
            width:120,
            dataIndex: 'query64',
            scopedSlots: { customRender: 'query64' }
          },
          {
            title: this.$t('良品退库汇总'),
            align:"center",
            width:120,
            dataIndex: 'query65'
          },
          {
            title: this.$t('线边退集配'),
            align:"center",
            width:120,
            dataIndex: 'query66',
            scopedSlots: { customRender: 'query66' }
          },
          {
            title: this.$t('线边退良品'),
            align:"center",
            width:120,
            dataIndex: 'query67',
            scopedSlots: { customRender: 'query67' }
          },
          {
            title: this.$t('分装退集配'),
            align:"center",
            width:120,
            dataIndex: 'query68',
            scopedSlots: { customRender: 'query68' }
          },
          {
            title: this.$t('分装退良品'),
            align:"center",
            width:120,
            dataIndex: 'query69',
            scopedSlots: { customRender: 'query69' }
          },
          {
            title: this.$t('集配退良品'),
            align:"center",
            width:120,
            dataIndex: 'query70',
            scopedSlots: { customRender: 'query70' }
          },
          {
            title: this.$t('拆包退良品'),
            align:"center",
            width:120,
            dataIndex: 'query71',
            scopedSlots: { customRender: 'query71' }
          },
          {
            title: this.$t('良品调账'),
            align:"center",
            width:120,
            dataIndex: 'query72',
            scopedSlots: { customRender: 'query72' }
          },
          {
            title: this.$t('不良品调账'),
            align:"center",
            width:120,
            dataIndex: 'query73',
            scopedSlots: { customRender: 'query73' }
          },
          ],
          // 生产出库汇总 长度4
          columns1: [
           {
            title: this.$t('正常出库'),
            align:"center",
            width:120,
            dataIndex: 'query33'
          },
          {
            title: this.$t('工废数'),
            align:"center",
            width:120,
            dataIndex: 'query34',
            scopedSlots: { customRender: 'query34' }
          },
          {
            title:'料废数',
            align:"center",
            width:120,
            dataIndex: 'query35',
            scopedSlots: { customRender: 'query35' }
          },
          {
            title:'领用数',
            align:"center",
            width:120,
            dataIndex: 'query74',
            scopedSlots: { customRender: 'query74' }
          },
          ],
          // 非生产出库汇总 长度 7
          columns2: [
            {
            title: this.$t('总装领料'),
            align:"center",
            width:120,
            dataIndex: 'query37',
            scopedSlots: { customRender: 'query37' }
          },
          {
            title: this.$t('涂装领料'),
            align:"center",
            width:120,
            dataIndex: 'query38',
            scopedSlots: { customRender: 'query38' }
          },
          {
            title: this.$t('焊装领料'),
            align:"center",
            width:120,
            dataIndex: 'query39',
            scopedSlots: { customRender: 'query39' }
          },
          {
            title: this.$t('整车物流领料'),
            align:"center",
            width:120,
            dataIndex: 'query40',
            scopedSlots: { customRender: 'query40' }
          },
          {
            title: this.$t('备件领料'),
            align:"center",
            width:120,
            dataIndex: 'query41',
            scopedSlots: { customRender: 'query41' }
          },
          {
            title: this.$t('返修领料'),
            align:"center",
            width:120,
            dataIndex: 'query42',
            scopedSlots: { customRender: 'query42' }
          },
          {
            title: this.$t('3c领料'),
            align:"center",
            width:120,
            dataIndex: 'query43',
            scopedSlots: { customRender: 'query43' }
          },
          ],
        url: {
          list: "/base/reportapi/shujuzongbiaolist2",
          exportXlsUrl: '/base/reportapi/shujuzongbiaoExport2'
        },
      dictOptions: {},
      superFieldList: [],
    }
  },
  created() {
      // this.loadData()
  },
  methods: {
    getBuyOrder(record,taskType) {
      this.$refs.modalForm.startTime = this.queryParam.startTime
      this.$refs.modalForm.endTime = this.queryParam.endTime
      this.$refs.modalForm.taskType = taskType
      this.$refs.modalForm.list(record)
      this.$refs.modalForm.title = '任务详情'
      this.$refs.modalForm.disableSubmit = false

    },
    getBuyOrder1(record,taskType) {
      this.$refs.modalForm1.startTime = this.queryParam.startTime
      this.$refs.modalForm1.endTime = this.queryParam.endTime
      this.$refs.modalForm1.taskType = taskType
      this.$refs.modalForm1.list(record)
      this.$refs.modalForm1.title = '领用详情'
      this.$refs.modalForm1.disableSubmit = false
    },
    getBuyOrder2(record,taskType) {
      this.$refs.modalForm2.startTime = this.queryParam.startTime
      this.$refs.modalForm2.endTime = this.queryParam.endTime
      this.$refs.modalForm2.taskType = taskType
      this.$refs.modalForm2.list(record)
      this.$refs.modalForm2.title = '移库详情'
      this.$refs.modalForm2.disableSubmit = false
    },
    getBuyOrder3(record,taskType) {
      this.$refs.modalForm3.startTime = this.queryParam.startTime
      this.$refs.modalForm3.endTime = this.queryParam.endTime
      this.$refs.modalForm3.taskType = taskType
      this.$refs.modalForm3.list(record)
      this.$refs.modalForm3.title = '调账详情'
      this.$refs.modalForm3.disableSubmit = false
    },
    getBuyOrder4(record,taskType) {
      this.$refs.modalForm4.startTime = this.queryParam.startTime
      this.$refs.modalForm4.endTime = this.queryParam.endTime
      this.$refs.modalForm4.taskType = taskType
      this.$refs.modalForm4.list(record)
      this.$refs.modalForm4.title = '入库详情'
      this.$refs.modalForm4.disableSubmit = false
    },
    getBuyOrder5(record,taskType) {
      this.$refs.modalForm5.startTime = this.queryParam.startTime
      this.$refs.modalForm5.endTime = this.queryParam.endTime
      this.$refs.modalForm5.taskType = taskType
      this.$refs.modalForm5.list(record)
      this.$refs.modalForm5.title = '出库详情'
      this.$refs.modalForm5.disableSubmit = false
    },
    init() {
    },
    initDictConfig() {},
    openMore(text) {
      let index
      for(let i = 0; i < this.columns.length; i++) {
        let item = this.columns[i]
        if(item.dataIndex === text) {
          index = i
        }
      }
      // 在点击单元格的下一个索引，删除0个元素， 添加columns1
      this.columns.splice(index+1,0,...this.columns1)
      this.status = 1
      },
      closeMore(text) {
        let index
        for(let i = 0; i < this.columns.length; i++) {
          let item = this.columns[i]
          if(item.dataIndex === text) {
            index = i
          }
        }
        this.columns.splice(index+1,this.columns1.length)
        this.status = 0
      },
      openMore1(text) {
          let index
         for(let i = 0; i < this.columns.length; i++) {
        let item = this.columns[i]
        if(item.dataIndex === text) {
          index = i
        }
       }
         this.columns.splice(index+1,0,...this.columns2)
         this.status1 = 1
        },
      closeMore1(text) {
        let index
        for(let i = 0; i < this.columns.length; i++) {
          let item = this.columns[i]
          if(item.dataIndex === text) {
            index = i
          }
        }
        this.columns.splice(index+1,this.columns2.length)
        this.status1 = 0
      }
     },
}
</script>
<style scoped>
@import '~@assets/less/common.less';
.ant-table-row-cell-break-word {
  text-align: center;
}
 .more-info1{
     position: relative;
   }
   .plus-style1{
   position: absolute;
   color:rgb(18, 161, 228);
   left:96px;
   top: 2px;
 }
 .more-info2{
     position: relative;
   }
   .plus-style2{
    position: absolute;
    color:rgb(18, 161, 228);
    left:101px;
    top: 2px;
 }

</style>

