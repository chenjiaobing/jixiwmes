<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="模块编码">
              <a-input v-model="queryParam.moduleCode" placeholder="请输入模块编码" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="模块名称">
              <a-input v-model="queryParam.moduleName" placeholder="请输入模块名称" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="类型">
              <a-select v-model="queryParam.type" placeholder="请选择类型" allow-clear>
                <a-option value="BMS">BMS</a-option>
                <a-option value="WMS">WMS</a-option>
                <a-option value="MES">MES</a-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">查询</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">重置</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class="table-operator">
      <a-button type="primary" icon="plus" @click="handleAdd">新增</a-button>
      <a-button type="primary" icon="edit" @click="handleEdit">编辑</a-button>
      <a-button type="primary" icon="delete" @click="batchDel">批量删除</a-button>
    </div>
    <!-- 操作按钮区域 end -->

    <!-- table 区域 begin -->
    <div>
      <e-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
        @change="handleTableChange"
      >
        <template slot="coverImageSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">无封面图</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width: 80px; font-size: 12px; font-style: italic"
          />
        </template>
        <template slot="videoSlot" slot-scope="text, record">
          <div v-if="!text" style="font-size: 12px; font-style: italic">无视频</div>
          <video
            v-else
            :src="getImgView(text)"
            controls
            width="200"
            :poster="record.coverImage ? getImgView(record.coverImage) : ''"
            style="max-height: 120px"
          >
            您的浏览器不支持视频标签
          </video>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">编辑</a>
          <a-divider type="vertical" />
          <a-popconfirm :title="'确定删除吗？'" @confirm="() => handleDelete(record.id)">
            <a>删除</a>
          </a-popconfirm>
        </span>
      </e-table>
    </div>
    <!-- table 区域 end -->

    <!-- 表单弹窗 -->
    <comconf-wf-video-modal ref="modalForm" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ComconfWfVideoModal from './modules/ComconfWfVideoModal'
import { queryVideoList, deleteVideo, deleteBatchVideo } from '@/api/wms/ComconfWfVideoApi'

export default {
  name: 'ComconfWfVideoList',
  mixins: [JeecgListMixin],
  components: {
    ComconfWfVideoModal
  },
  data() {
    return {
      description: '操作视频指引管理',
      url: {
        list: '/wmsConfig/comconfWfVideo/list',
        add: '/wmsConfig/comconfWfVideo/add',
        edit: '/wmsConfig/comconfWfVideo/edit',
        delete: '/wmsConfig/comconfWfVideo/delete',
        deleteBatch: '/wmsConfig/comconfWfVideo/deleteBatch'
      },
      columns: [
        {
          title: '模块编码',
          align: 'center',
          dataIndex: 'moduleCode'
        },
        {
          title: '模块名称',
          align: 'center',
          dataIndex: 'moduleName'
        },
        {
          title: '封面图片',
          align: 'center',
          dataIndex: 'coverImage',
          scopedSlots: { customRender: 'coverImageSlot' }
        },
        {
          title: '视频预览',
          align: 'center',
          dataIndex: 'videoUrl',
          scopedSlots: { customRender: 'videoSlot' },
          width: 250
        },
        {
          title: '时长 (秒)',
          align: 'center',
          dataIndex: 'duration'
        },
        {
          title: '文件大小 (MB)',
          align: 'center',
          dataIndex: 'fileSize'
        },
        {
          title: '播放次数',
          align: 'center',
          dataIndex: 'playCount'
        },
        {
          title: '类型',
          align: 'center',
          dataIndex: 'type'
        },
        {
          title: '操作',
          align: 'center',
          dataIndex: 'action',
          scopedSlots: { customRender: 'action' },
          fixed: 'right',
          width: 147
        }
      ]
    }
  },
  methods: {
    // 重写查询方法，使用 API 模块
    queryData() {
      const params = this.getQueryParams()
      this.loading = true
      queryVideoList(params).then(res => {
        if (res.success) {
          this.dataSource = res.result.records || res.result.rows
          this.ipagination.total = res.result.total
        }
        this.loading = false
      }).catch(error => {
        this.$message.error('查询失败：' + error.message)
        this.loading = false
      })
    },
    
    // 批量删除
    batchDel() {
      if (this.selectedRowKeys.length <= 0) {
        this.$message.warning('请选择一条记录！')
        return
      }
      const ids = this.selectedRowKeys.join(',')
      this.$confirm({
        title: '确认删除',
        content: '是否删除选中项？',
        onOk: () => {
          deleteBatchVideo(ids).then(res => {
            if (res.success) {
              this.$message.success('删除成功！')
              this.loadTreeData()
            } else {
              this.$message.warning(res.message)
            }
          }).catch(error => {
            this.$message.error('删除失败：' + error.message)
          })
        }
      })
    },

    // 单个删除
    handleDelete(record) {
      deleteVideo(record).then(res => {
        if (res.success) {
          this.$message.success('删除成功！')
          this.loadTreeData()
        } else {
          this.$message.warning(res.message)
        }
      }).catch(error => {
        this.$message.error('删除失败：' + error.message)
      })
    }
  }
}
</script>

<style scoped>
.video-player-container {
  position: relative;
  background: #000;
  border-radius: 4px;
  overflow: hidden;
}
</style>
