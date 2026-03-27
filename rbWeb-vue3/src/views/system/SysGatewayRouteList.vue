<template>
  <a-card :bordered="false">
    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="showModal(null)" type="primary" icon="plus">{{$t('新增')}}</a-button>
    </div>
    <div>
      <a-table
        ref="table"
        size="middle"
        :scroll="{x:true}"
        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="false"
        :loading="loading"
        class="j-table-force-nowrap"
        @change="handleTableChange">
         <template v-slot:status="text, record, index">
<span  >
            <a-tag color="pink" v-if="text==0">{{$t('禁用')}}</a-tag>
            <a-tag color="#87d068" v-if="text==1" >{{$t('正常')}}</a-tag>
        </span>
</template>
        <template v-slot:action="text, record">
<span  >
          <a @click="showModal(record)">{{$t('编辑')}}</a>

          <a-divider type="vertical"/>
          <!-- <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down"/></a>
            <a-menu slot="overlay">
              <a-menu-item>
              </a-menu-item>
            </a-menu>
          </a-dropdown> -->
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
          </a-popconfirm>
        </span>
</template>

      </a-table>
    </div>
    <gate-way-route-modal ref="modalForm" @ok="modalFormOk"></gate-way-route-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import GateWayRouteModal from './modules/GateWayRouteModal'

  export default {
    name: 'TenantList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      GateWayRouteModal
    },
    data() {
      return {
        description: 'adad管理页面',
        // 表头
        columns: [
          {
            title: this.$t('操作'),
            dataIndex: 'action',
            align: 'center',
            fixed: 'left',
            width: 147,
            scopedSlots: { customRender: 'action' }
          },
          {
            title: this.$t('路由ID'),
            align: 'center',
            dataIndex: 'routerId'
          }, {
            title: this.$t('路由名称'),
            align: 'center',
            dataIndex: 'name'
          },
          {
            title: this.$t('路由URI'),
            align: 'center',
            dataIndex: 'uri'
          },
          {
            title: this.$t('状态'),
            align: 'center',
            dataIndex: 'status',
            scopedSlots: { customRender: 'status' }
          },
        ],
        url: {
          list: '/sys/gatewayRoute/list',
          delete: '/sys/gatewayRoute/delete'
        },
        dictOptions: {}
      }
    },
    created() {
    },
    methods: {
      showModal(record) {
        this.$refs['modalForm'].show(record)
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
