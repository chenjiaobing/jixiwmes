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
            <a-form-item label="问题分类">
              <a-input v-model="queryParam.category" placeholder="请输入问题分类" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="是否热门">
              <a-select v-model="queryParam.isHot" placeholder="请选择" allow-clear>
                <a-option value="1">是</a-option>
                <a-option value="0">否</a-option>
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
        <template slot="questionSlot" slot-scope="text">
          <a-tooltip :title="text">
            <span style="max-width: 300px; display: inline-block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap">{{ text }}</span>
          </a-tooltip>
        </template>
        <template slot="answerSlot" slot-scope="text">
          <a-popover title="答案详情" trigger="hover">
            <template slot="content">
              <div v-html="text" style="max-width: 400px; max-height: 200px; overflow-y: auto"></div>
            </template>
            <span style="max-width: 300px; display: inline-block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap">{{ stripHtml(text) }}</span>
          </a-popover>
        </template>
        <template slot="isHotSlot" slot-scope="text">
          <a-badge v-if="text === '1'" status="success" text="热门" />
          <span v-else>普通</span>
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
    <comconf-wf-faq-modal ref="modalForm" @ok="modalFormOk" />
    
    <!-- FAQ 搜索面板（用于前端集成） -->
    <a-drawer
      :visible="searchDrawerVisible"
      placement="right"
      :width="500"
      @close="searchDrawerVisible = false"
    >
      <template slot="title">
        <a-icon type="search" /> FAQ 搜索
      </template>
      <div>
        <a-input-search
          v-model="searchKeyword"
          placeholder="输入关键字搜索 FAQ"
          size="large"
          @search="handleSearchFaq"
          style="margin-bottom: 16px"
        />
        <a-list
          :loading="searchLoading"
          :data-source="searchResults"
          size="small"
        >
          <a-list-item slot="renderItem" slot-scope="item">
            <a-collapse :bordered="false">
              <a-collapse-panel :header="item.question" key="1">
                <div v-html="item.answer"></div>
                <div style="margin-top: 8px; color: #999; font-size: 12px">
                  <a-tag v-if="item.isHot === '1'" color="red">热门</a-tag>
                  <span>浏览：{{ item.viewCount }}次</span>
                </div>
              </a-collapse-panel>
            </a-collapse>
          </a-list-item>
        </a-list>
      </div>
    </a-drawer>
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ComconfWfFaqModal from './modules/ComconfWfFaqModal'
import { queryFaqList, deleteFaq, deleteBatchFaq, searchFaq } from '@/api/wms/ComconfWfFaqApi'

export default {
  name: 'ComconfWfFaqList',
  mixins: [JeecgListMixin],
  components: {
    ComconfWfFaqModal
  },
  data() {
    return {
      description: '常见问题 FAQ 管理',
      url: {
        list: '/wmsConfig/comconfWfFaq/list',
        add: '/wmsConfig/comconfWfFaq/add',
        edit: '/wmsConfig/comconfWfFaq/edit',
        delete: '/wmsConfig/comconfWfFaq/delete',
        deleteBatch: '/wmsConfig/comconfWfFaq/deleteBatch'
      },
      columns: [
        {
          title: '模块编码',
          align: 'center',
          dataIndex: 'moduleCode'
        },
        {
          title: '问题标题',
          align: 'center',
          dataIndex: 'question',
          scopedSlots: { customRender: 'questionSlot' },
          width: 300
        },
        {
          title: '答案内容',
          align: 'center',
          dataIndex: 'answer',
          scopedSlots: { customRender: 'answerSlot' }
        },
        {
          title: '分类',
          align: 'center',
          dataIndex: 'category'
        },
        {
          title: '排序',
          align: 'center',
          dataIndex: 'sortOrder'
        },
        {
          title: '浏览次数',
          align: 'center',
          dataIndex: 'viewCount'
        },
        {
          title: '是否热门',
          align: 'center',
          dataIndex: 'isHot',
          scopedSlots: { customRender: 'isHotSlot' }
        },
        {
          title: '操作',
          align: 'center',
          dataIndex: 'action',
          scopedSlots: { customRender: 'action' },
          fixed: 'right',
          width: 147
        }
      ],
      // 搜索相关
      searchDrawerVisible: false,
      searchKeyword: '',
      searchResults: [],
      searchLoading: false
    }
  },
  methods: {
    // 重写查询方法，使用 API 模块
    queryData() {
      const params = this.getQueryParams()
      this.loading = true
      queryFaqList(params).then(res => {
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
          deleteBatchFaq(ids).then(res => {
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
      deleteFaq(record).then(res => {
        if (res.success) {
          this.$message.success('删除成功！')
          this.loadTreeData()
        } else {
          this.$message.warning(res.message)
        }
      }).catch(error => {
        this.$message.error('删除失败：' + error.message)
      })
    },

    // 去除 HTML 标签
    stripHtml(html) {
      const tmp = document.createElement('div')
      tmp.innerHTML = html
      return tmp.textContent || tmp.innerText || ''
    },

    // 打开搜索面板
    openSearchDrawer() {
      this.searchDrawerVisible = true
    },

    // 搜索 FAQ
    handleSearchFaq() {
      if (!this.searchKeyword.trim()) {
        this.$message.warning('请输入搜索关键字')
        return
      }
      
      this.searchLoading = true
      searchFaq({ keyword: this.searchKeyword }).then(res => {
        if (res.success) {
          this.searchResults = res.result
          if (this.searchResults.length === 0) {
            this.$message.info('未找到相关结果')
          }
        }
        this.searchLoading = false
      }).catch(error => {
        this.$message.error('搜索失败：' + error.message)
        this.searchLoading = false
      })
    }
  }
}
</script>

<style scoped>
.table-operator button {
  margin-right: 8px;
}
</style>
