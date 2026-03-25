<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :md="6" :sm="12">
            <a-form-item :label="t('账号')">
              <!--<a-input placeholder="请输入账号查询" v-model="queryParam.username"></a-input>-->
              <j-input :placeholder="t('输入账号模糊查询')" v-model="queryParam.username"></j-input>
            </a-form-item>
          </a-col>
          <a-col :md="6" :sm="8">
            <a-form-item :label="t('性别')">
              <a-select v-model="queryParam.sex" :placeholder="t('请选择性别')" dropdown-class-name="language-box2-langValue5">
                <a-select-option value>{{ t('请选择') }}</a-select-option>
                <a-select-option value="1">{{ t('男性') }}</a-select-option>
                <a-select-option value="2">{{ t('女性') }}</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :md="6" :sm="8">
            <a-form-item :label="t('真实名字')">
              <a-input :placeholder="t('请输入真实名字')" v-model="queryParam.realname"></a-input>
            </a-form-item>
          </a-col>
          <a-col :md="6" :sm="8">
            <a-form-item :label="t('手机号码')">
              <a-input :placeholder="t('请输入手机号码查询')" v-model="queryParam.phone"></a-input>
            </a-form-item>
          </a-col>
          <a-col :md="6" :sm="8">
            <a-form-item :label="t('用户状态')">
              <a-select v-model="queryParam.status" :placeholder="t('请选择')" dropdown-class-name="language-box2-langValue5">
                <a-select-option value>{{ t('请选择') }}</a-select-option>
                <a-select-option value="1">{{ t('正常') }}</a-select-option>
                <a-select-option value="2">{{ t('冻结') }}</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :md="6" :sm="8">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ t('查询') }}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{ t('重置') }}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>

    <!-- 操作按钮区域 -->
    <div class="table-operator" style="border-top: 5px">
      <a-button @click="handleAdd" type="primary" icon="plus">{{ t('添加用户') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('用户信息')">{{ t('导出') }}</a-button>
      <a-upload
        name="file"
        :show-upload-list="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ t('导入') }}</a-button>
      </a-upload>
      <a-button type="primary" icon="hdd" @click="recycleBinVisible = true">{{ t('回收站') }}</a-button>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <template #overlay>
          <a-menu @click="handleMenuClick">
            <a-menu-item key="1">
              <a-icon type="delete" @click="batchDel" />{{ t('删除') }}
            </a-menu-item>
            <a-menu-item key="2">
              <a-icon type="lock" @click="batchFrozen('2')" />{{ t('冻结') }}
            </a-menu-item>
            <a-menu-item key="3">
              <a-icon type="unlock" @click="batchFrozen('1')" />{{ t('解冻') }}
            </a-menu-item>
          </a-menu>
        </template>
        <a-button style="margin-left: 8px">
          {{ t('批量操作') }}
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
      <j-super-query :field-list="superQueryFieldList" @handle-super-query="handleSuperQuery" />
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i>
        {{ t('已选择') }}&nbsp;
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>
        {{ t('项') }}&nbsp;&nbsp;
        <a
          style="margin-left: 24px"
          @click="onClearSelected"
        >{{ t('清空') }}</a>
      </div>

      <a-table
        ref="table"
        bordered
        size="middle"
        row-key="id"
        :columns="columns"
        :data-source="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :row-selection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        @change="handleTableChange"
      >
        <template #avatarslot="{ text, record, index }">
          <div class="anty-img-wrap">
            <a-avatar shape="square" :src="getAvatarView(record.avatar)" icon="user" />
          </div>
        </template>

        <template #action="{ text, record }">
          <a @click="handleEdit(record)">{{ t('编辑') }}</a>

          <a-divider type="vertical" />

          <a href="javascript:;" @click="handleDetail(record)">{{ t('详情') }}</a>
          <a-divider type="vertical" />
          <a href="javascript:;" @click="handleChangePassword(record.username)">{{ t('密码') }}</a>
          <a-divider type="vertical" />
          <a-popconfirm :title="t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{ t('删除') }}</a>
          </a-popconfirm>
          <a-divider type="vertical" />
          <a-popconfirm
            v-if="record.status == 1"
            :title="t('确定冻结吗?')"
            @confirm="() => handleFrozen(record.id, 2, record.username)"
          >
            <a>{{ t('冻结') }}</a>
          </a-popconfirm>
          <a-popconfirm
            v-if="record.status == 2"
            :title="t('确定解冻吗?')"
            @confirm="() => handleFrozen(record.id, 1, record.username)"
          >
            <a>{{ t('解冻') }}</a>
          </a-popconfirm>
        </template>
      </a-table>
    </div>
    <!-- table区域-end -->

    <user-modal ref="modalForm" @ok="modalFormOk"></user-modal>
    <password-modal ref="passwordmodal"></password-modal>

    <!-- 用户回收站 -->
    <user-recycle-bin-modal :visible="recycleBinVisible" @update:visible="recycleBinVisible = $event" @ok="modalFormOk" />
  </a-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { message } from 'ant-design-vue'
import UserModal from './modules/UserModal'
import PasswordModal from './modules/PasswordModal'
import { putAction, getFileAccessHttpUrl } from '@/api/manage'
import { frozenBatch } from '@/api/api'
import JInput from '@/components/jeecg/JInput'
import UserRecycleBinModal from './modules/UserRecycleBinModal'
import JSuperQuery from '@/components/jeecg/JSuperQuery'

// i18n
const { t } = useI18n()

// 组件引用
const modalForm = ref(null)
const passwordmodal = ref(null)
const table = ref(null)

// 响应式数据
const queryParam = ref({})
const recycleBinVisible = ref(false)
const selectedRowKeys = ref([])
const selectionRows = ref([])
const dataSource = ref([])
const ipagination = ref({
  current: 1,
  pageSize: 10,
  pageSizeOptions: ['10', '20', '30', '40'],
  showQuickJumper: true,
  showSizeChanger: true,
  total: 0
})
const loading = ref(false)

// 计算属性
const importExcelUrl = computed(() => {
  return `${window._CONFIG?.domianURL}/sys/user/importExcel`
})

// API地址
const url = {
  syncUser: '/act/process/extActProcess/doSyncUser',
  list: '/sys/user/list',
  delete: '/sys/user/delete',
  deleteBatch: '/sys/user/deleteBatch',
  exportXlsUrl: '/sys/user/exportXls',
  importExcelUrl: 'sys/user/importExcel'
}

// 表格列定义
const columns = [
  {
    title: t('操作'),
    dataIndex: 'action',
    slots: { customRender: 'action' },
    align: 'center',
    fixed: 'left',
    width: 170
  },
  {
    title: t('用户账号'),
    align: 'center',
    dataIndex: 'username',
    width: 120,
    sorter: true
  },
  {
    title: t('用户姓名'),
    align: 'center',
    width: 100,
    dataIndex: 'realname'
  },
  {
    title: t('头像'),
    align: 'center',
    width: 120,
    dataIndex: 'avatar',
    slots: { customRender: 'avatarslot' }
  },
  {
    title: t('性别'),
    align: 'center',
    width: 80,
    dataIndex: 'sex_dictText',
    sorter: true
  },
  {
    title: t('生日'),
    align: 'center',
    width: 100,
    dataIndex: 'birthday'
  },
  {
    title: t('手机号码'),
    align: 'center',
    width: 100,
    dataIndex: 'phone'
  },
  {
    title: t('部门'),
    align: 'center',
    width: 180,
    dataIndex: 'orgCodeTxt'
  },
  {
    title: t('负责部门'),
    align: 'center',
    width: 180,
    dataIndex: 'departIds_dictText'
  },
  {
    title: t('状态'),
    align: 'center',
    width: 80,
    dataIndex: 'status_dictText'
  }
]

// 高级查询字段列表
const superQueryFieldList = [
  { type: 'input', value: 'username', text: '用户账号' },
  { type: 'input', value: 'realname', text: '用户姓名' },
  { type: 'select', value: 'sex', text: '性别', dictCode: 'sex' }
]

// 获取头像URL
const getAvatarView = (avatar) => {
  return getFileAccessHttpUrl(avatar)
}

// 批量冻结/解冻
const batchFrozen = (status) => {
  if (selectedRowKeys.value.length <= 0) {
    message.warning('请选择一条记录！')
    return false
  } else {
    let ids = ''
    let isAdmin = false
    selectionRows.value.forEach(function(row) {
      if (row.username == 'admin') {
        isAdmin = true
      }
    })
    if (isAdmin) {
      message.warning('管理员账号不允许此操作,请重新选择！')
      return
    }
    selectedRowKeys.value.forEach(function(val) {
      ids += val + ','
    })

    message.confirm('是否' + (status == 1 ? '解冻' : '冻结') + '选中账号?')
      .then(() => {
        frozenBatch({ ids, status }).then(res => {
          if (res.success) {
            message.success(res.message)
            loadData()
            onClearSelected()
          } else {
            message.warning(res.message)
          }
        })
      })
      .catch(() => {
        // 取消操作
      })
  }
}

// 菜单点击处理
const handleMenuClick = (e) => {
  if (e.key == 1) {
    batchDel()
  } else if (e.key == 2) {
    batchFrozen(2)
  } else if (e.key == 3) {
    batchFrozen(1)
  }
}

// 冻结/解冻单个用户
const handleFrozen = (id, status, username) => {
  // TODO 后台校验管理员角色
  if (username == 'admin') {
    message.warning('管理员账号不允许此操作！')
    return
  }
  frozenBatch({ ids: id, status }).then(res => {
    if (res.success) {
      message.success(res.message)
      loadData()
    } else {
      message.warning(res.message)
    }
  })
}

// 修改密码
const handleChangePassword = (username) => {
  passwordmodal.value?.show(username)
}

// 以下是JeecgListMixin的核心功能实现
const tokenHeader = ref({ 'X-Access-Token': localStorage.getItem('ACCESS_TOKEN') })

// 加载数据
const loadData = () => {
  // 这里需要实现加载数据的逻辑，暂时留空
  console.log('加载用户数据')
}

// 搜索查询
const searchQuery = () => {
  ipagination.value.current = 1
  loadData()
}

// 重置查询
const searchReset = () => {
  queryParam.value = {}
  searchQuery()
}

// 添加用户
const handleAdd = () => {
  modalForm.value?.add()
}

// 编辑用户
const handleEdit = (record) => {
  modalForm.value?.edit(record)
}

// 删除用户
const handleDelete = (id) => {
  // 这里需要实现删除用户的逻辑，暂时留空
  console.log('删除用户', id)
}

// 批量删除
const batchDel = () => {
  // 这里需要实现批量删除的逻辑，暂时留空
  console.log('批量删除用户')
}

// 导出Excel
const handleExportXls = (title) => {
  // 这里需要实现导出Excel的逻辑，暂时留空
  console.log('导出Excel', title)
}

// 导入Excel
const handleImportExcel = (info) => {
  // 这里需要实现导入Excel的逻辑，暂时留空
  console.log('导入Excel', info)
}

// 清空选择
const onClearSelected = () => {
  selectedRowKeys.value = []
  selectionRows.value = []
}

// 选择变化
const onSelectChange = (selectedRowKeys, selectionRows) => {
  selectedRowKeys.value = selectedRowKeys
  selectionRows.value = selectionRows
}

// 表格变化
const handleTableChange = (pagination, filters, sorter) => {
  ipagination.value = pagination
  loadData()
}

// 模态框确定
const modalFormOk = () => {
  loadData()
}

// 高级查询
const handleSuperQuery = (params) => {
  // 这里需要实现高级查询的逻辑，暂时留空
  console.log('高级查询', params)
}

// 详情
const handleDetail = (record) => {
  // 这里需要实现详情的逻辑，暂时留空
  console.log('查看详情', record)
}

// 生命周期钩子
onMounted(() => {
  loadData()
})
</script>

<style scoped>
@import '~@assets/less/common.less';
</style>

<style>
.language-box2-langValue5 {
  min-width: auto;
  width: 320px !important;
}
</style>
