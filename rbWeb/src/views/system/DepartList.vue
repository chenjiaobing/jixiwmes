<template xmlns:background-color="http://www.w3.org/1999/xhtml">
  <a-row :gutter="10">
    <a-col :md="12" :sm="24">
      <a-card :bordered="false">
        <!-- 按钮操作区域 -->
        <a-row style="margin-left: 14px">
          <a-button @click="handleAdd(1)" type="primary">{{ t('添加部门') }}</a-button>
          <a-button @click="handleAdd(2)" type="primary">{{ t('添加下级') }}</a-button>
          <a-button type="primary" :icon="DownloadOutlined" @click="handleExportXls('部门信息')">{{ t('导出') }}</a-button>
          <a-upload
            name="file"
            :show-upload-list="false"
            :multiple="false"
            :headers="tokenHeader"
            :action="importExcelUrl"
            @change="handleImportExcel"
          >
            <a-button type="primary" :icon="ImportOutlined">{{ t('导入') }}</a-button>
          </a-upload>
          <a-button title="删除多条数据" @click="batchDel" type="default">{{ t('批量删除') }}</a-button>
        </a-row>
        <div style="background: #fff;padding-left:16px;height: 100%; margin-top: 5px">
          <a-alert type="info" :show-icon="true">
            <template #message>
              {{ t('当前选择') }}：
              <span v-if="currSelected.title">{{ getCurrSelectedTitle() }}</span>
              <a
                v-if="currSelected.title"
                style="margin-left: 10px"
                @click="onClearSelected"
              >取消选择</a>
            </template>
          </a-alert>
          <a-input-search
            @search="onSearch"
            style="width:100%;margin-top: 10px"
            :placeholder="t('请输入部门名称')"
          />
          <!-- 树-->
          <a-col :md="10" :sm="24">
            <template>
              <a-dropdown :trigger="[dropTrigger]" @visible-change="dropStatus">
                <span style="user-select: none">
                  <a-tree
                    checkable
                    multiple
                    @select="onSelect"
                    @check="onCheck"
                    @contextmenu="rightHandle"
                    :selected-keys="selectedKeys"
                    :checked-keys="checkedKeys"
                    :tree-data="departTree"
                    :check-strictly="checkStrictly"
                    :expanded-keys="iExpandedKeys"
                    :auto-expand-parent="autoExpandParent"
                    @expand="onExpand"
                  />
                </span>
                <!--新增右键点击事件,和增加添加和删除功能-->
                <template #overlay>
                  <a-menu>
                    <a-menu-item @click="handleAdd(3)" key="1">添加</a-menu-item>
                    <a-menu-item @click="handleDelete" key="2">{{ t('删除') }}</a-menu-item>
                    <a-menu-item @click="closeDrop" key="3">取消</a-menu-item>
                  </a-menu>
                </template>
              </a-dropdown>
            </template>
          </a-col>
        </div>
      </a-card>
      <!---- author:os_chengtgen -- date:20190827 --  for:切换父子勾选模式 =======------>
      <div class="drawer-bootom-button1">
        <a-dropdown :trigger="['click']" placement="topCenter">
          <template #overlay>
            <a-menu>
              <a-menu-item key="1" @click="switchCheckStrictly(1)">{{ t('父子关联') }}</a-menu-item>
              <a-menu-item key="2" @click="switchCheckStrictly(2)">{{ t('取消关联') }}</a-menu-item>
              <a-menu-item key="3" @click="checkALL">{{ t('全部勾选') }}</a-menu-item>
              <a-menu-item key="4" @click="cancelCheckALL">{{ t('取消全选') }}</a-menu-item>
              <a-menu-item key="5" @click="expandAll">{{ t('展开所有') }}</a-menu-item>
              <a-menu-item key="6" @click="closeAll">{{ t('合并所有') }}</a-menu-item>
            </a-menu>
          </template>
          <a-button>
            {{ t('树操作') }}
            <UpOutlined />
          </a-button>
        </a-dropdown>
      </div>
      <!---- author:os_chengtgen -- date:20190827 --  for:切换父子勾选模式 =======------>
    </a-col>
    <a-col :md="12" :sm="24">
      <a-tabs default-active-key="1">
        <a-tab-pane :tab="t('基本信息')" key="1">
          <a-card :bordered="false" v-if="selectedKeys.length>0">
            <a-form :model="formData" :rules="validatorRules" ref="formRef">
              <a-form-item :label-col="labelCol" :wrapper-col="wrapperCol" label="机构名称" name="departName">
                <a-input
                  placeholder="请输入机构/部门名称"
                  v-model:value="formData.departName"
                />
              </a-form-item>
              <a-form-item :label-col="labelCol" :wrapper-col="wrapperCol" label="上级部门">
                <a-tree-select
                  style="width:100%"
                  :dropdown-style="{maxHeight:'200px',overflow:'auto'}"
                  :tree-data="treeData"
                  :disabled="disable"
                  v-model:value="model.parentId"
                  placeholder="无"
                ></a-tree-select>
              </a-form-item>
              <a-form-item :label-col="labelCol" :wrapper-col="wrapperCol" label="机构编码" name="orgCode">
                <a-input
                  disabled
                  placeholder="请输入机构编码"
                  v-model:value="formData.orgCode"
                />
              </a-form-item>
              <a-form-item :label-col="labelCol" :wrapper-col="wrapperCol" label="机构类型" name="orgCategory">
                <template v-if="orgCategoryDisabled">
                  <a-radio-group v-model:value="formData.orgCategory">
                    <a-radio value="1">公司</a-radio>
                  </a-radio-group>
                </template>
                <template v-else>
                  <a-radio-group v-model:value="formData.orgCategory">
                    <a-radio value="2">部门</a-radio>
                    <a-radio value="3">岗位</a-radio>
                  </a-radio-group>
                </template>
              </a-form-item>
              <a-form-item :label-col="labelCol" :wrapper-col="wrapperCol" label="排序" name="departOrder">
                <a-input-number v-model:value="formData.departOrder" />
              </a-form-item>
              <a-form-item :label-col="labelCol" :wrapper-col="wrapperCol" label="手机号" name="mobile">
                <a-input placeholder="请输入手机号" v-model:value="formData.mobile" />
              </a-form-item>
              <a-form-item :label-col="labelCol" :wrapper-col="wrapperCol" label="地址" name="address">
                <a-input placeholder="请输入地址" v-model:value="formData.address" />
              </a-form-item>
              <a-form-item :label-col="labelCol" :wrapper-col="wrapperCol" label="备注" name="memo">
                <a-textarea placeholder="请输入备注" v-model:value="formData.memo" />
              </a-form-item>
            </a-form>
            <div class="anty-form-btn">
              <a-button @click="emptyCurrForm" type="default" html-type="button" :icon="SyncOutlined">{{ t('重置') }}</a-button>
              <a-button @click="submitCurrForm" type="primary" html-type="button" :icon="FormOutlined">保存</a-button>
            </div>
          </a-card>
          <a-card v-else>
            <a-empty>
              <template #description>{{ t('请先选择一个部门!') }}</template>
            </a-empty>
          </a-card>
        </a-tab-pane>
        <a-tab-pane :tab="t('部门权限')" key="2" force-render>
          <depart-auth-modal ref="departAuthRef" />
        </a-tab-pane>
      </a-tabs>
    </a-col>
    <depart-modal ref="departModalRef" @ok="loadTree"></depart-modal>
  </a-row>
</template>
<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter, useRoute } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import DepartModal from './modules/DepartModal'
import { pick } from 'lodash-es'
import { queryDepartTreeList, searchByKeywords, deleteByDepartId } from '@/api/api'
import { httpAction, deleteAction } from '@/api/manage'
import DepartAuthModal from './modules/DepartAuthModal'
import { 
  DownloadOutlined, 
  ImportOutlined, 
  UpOutlined, 
  SyncOutlined, 
  FormOutlined 
} from '@ant-design/icons-vue'
import { getToken } from '@/utils/auth'

// 国际化
const { t } = useI18n()

// 路由
const router = useRouter()
const route = useRoute()

// 组件引用
const departModalRef = ref()
const departAuthRef = ref()
const formRef = ref()

// 数据定义
const iExpandedKeys = ref([])
const loading = ref(false)
const autoExpandParent = ref(true)
const currFlowId = ref('')
const currFlowName = ref('')
const disable = ref(true)
const treeData = ref([])
const departTree = ref([])
const rightClickSelectedKey = ref('')
const rightClickSelectedOrgCode = ref('')
const hiding = ref(true)
const model = ref({})
const dropTrigger = ref('')
const checkedKeys = ref([])
const selectedKeys = ref([])
const currSelected = ref({})
const allTreeKeys = ref([])
const checkStrictly = ref(true)
const orgCategoryDisabled = ref(false)

// 表单数据
const formData = reactive({
  departName: '',
  orgCategory: '',
  orgCode: '',
  departOrder: 0,
  mobile: '',
  fax: '',
  address: '',
  memo: ''
})

// 表单配置
const labelCol = {
  xs: { span: 24 },
  sm: { span: 5 }
}

const wrapperCol = {
  xs: { span: 24 },
  sm: { span: 16 }
}

// 表单验证规则
const validatorRules = {
  departName: [{ required: true, message: '请输入机构/部门名称!' }],
  orgCode: [{ required: true, message: '请输入机构编码!' }],
  orgCategory: [{ required: true, message: '请选择机构类型!' }]
}

// API地址
const url = {
  delete: '/sys/sysDepart/delete',
  edit: '/sys/sysDepart/edit',
  deleteBatch: '/sys/sysDepart/deleteBatch',
  exportXlsUrl: 'sys/sysDepart/exportXls',
  importExcelUrl: 'sys/sysDepart/importExcel'
}

// 计算属性
const importExcelUrl = computed(() => {
  return `${window._CONFIG['domianURL']}/${url.importExcelUrl}`
})

const tokenHeader = computed(() => {
  return {
    'X-Access-Token': getToken()
  }
})

// 加载树数据
const loadTree = async () => {
  treeData.value = []
  departTree.value = []
  try {
    const res = await queryDepartTreeList()
    if (res.success) {
      // 部门全选后，再添加部门，选中数量增多
      allTreeKeys.value = []
      for (let i = 0; i < res.result.length; i++) {
        let temp = res.result[i]
        treeData.value.push(temp)
        departTree.value.push(temp)
        setThisExpandedKeys(temp)
        getAllKeys(temp)
      }
      loading.value = false
    }
  } catch (error) {
    console.error('加载部门树失败:', error)
    loading.value = false
  }
}

// 设置展开节点
const setThisExpandedKeys = (node) => {
  if (node.children && node.children.length > 0) {
    iExpandedKeys.value.push(node.key)
    for (let a = 0; a < node.children.length; a++) {
      setThisExpandedKeys(node.children[a])
    }
  }
}

// 刷新数据
const refresh = () => {
  loading.value = true
  loadTree()
}

// 右键操作方法
const rightHandle = (node) => {
  dropTrigger.value = 'contextmenu'
  rightClickSelectedKey.value = node.node.eventKey
  rightClickSelectedOrgCode.value = node.node.dataRef.orgCode
}

// 展开事件
const onExpand = (expandedKeys) => {
  iExpandedKeys.value = expandedKeys
  autoExpandParent.value = false
}

// 返回流程列表
const backFlowList = () => {
  router.back(-1)
}

// 右键点击下拉框改变事件
const dropStatus = (visible) => {
  if (visible === false) {
    dropTrigger.value = ''
  }
}

// 右键点击下拉关闭下拉框
const closeDrop = () => {
  dropTrigger.value = ''
}

// 批量删除
const batchDel = async () => {
  if (checkedKeys.value.length <= 0) {
    message.warning(t('请选择一条记录！'))
    return
  }
  
  const ids = checkedKeys.value.join(',')
  
  Modal.confirm({
    title: t('确认删除'),
    content: t('确定要删除所选中的') + checkedKeys.value.length + t('条数据，以及子节点数据吗?'),
    onOk: async () => {
      try {
        const res = await deleteAction(url.deleteBatch, { ids })
        if (res.success) {
          message.success(res.message)
          loadTree()
          onClearSelected()
        } else {
          message.warning(res.message)
        }
      } catch (error) {
        console.error('批量删除失败:', error)
      }
    }
  })
}

// 搜索
const onSearch = async (value) => {
  if (value) {
    try {
      const res = await searchByKeywords({ keyWord: value })
      if (res.success) {
        departTree.value = res.result
      } else {
        message.warning(res.message)
      }
    } catch (error) {
      console.error('搜索失败:', error)
    }
  } else {
    loadTree()
  }
}

// 勾选事件
const onCheck = (checkedKeysValue, info) => {
  hiding.value = false
  if (checkStrictly.value) {
    checkedKeys.value = checkedKeysValue.checked
  } else {
    checkedKeys.value = checkedKeysValue
  }
}

// 选择事件
const onSelect = (selectedKeysValue, e) => {
  hiding.value = false
  const record = e.node.dataRef
  currSelected.value = Object.assign({}, record)
  model.value = currSelected.value
  selectedKeys.value = [record.key]
  model.value.parentId = record.parentId
  setValuesToForm(record)
  departAuthRef.value?.show(record.id)
}

// 触发onSelect事件时,为部门树右侧的form表单赋值
const setValuesToForm = (record) => {
  if (record.orgCategory === '1') {
    orgCategoryDisabled.value = true
  } else {
    orgCategoryDisabled.value = false
  }
  
  // 为表单赋值
  Object.assign(formData, pick(record, 'departName', 'orgCategory', 'orgCode', 'departOrder', 'mobile', 'fax', 'address', 'memo'))
}

// 获取当前选择的标题
const getCurrSelectedTitle = () => {
  return !currSelected.value.title ? '' : currSelected.value.title
}

// 清空选择
const onClearSelected = () => {
  hiding.value = true
  checkedKeys.value = []
  currSelected.value = {}
  formRef.value?.resetFields()
  selectedKeys.value = []
  departAuthRef.value?.departId = ''
  // 清空表单数据
  Object.assign(formData, {
    departName: '',
    orgCategory: '',
    orgCode: '',
    departOrder: 0,
    mobile: '',
    fax: '',
    address: '',
    memo: ''
  })
}

// 提交当前表单
const submitCurrForm = async () => {
  if (!currSelected.value.id) {
    message.warning('请点击选择要修改部门!')
    return
  }
  
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    const formDataToSubmit = Object.assign({}, currSelected.value, formData)
    const res = await httpAction(url.edit, formDataToSubmit, 'put')
    if (res.success) {
      message.success('保存成功!')
      loadTree()
    } else {
      message.error(res.message)
    }
  } catch (error) {
    console.error('表单验证失败或保存失败:', error)
  }
}

// 清空当前表单
const emptyCurrForm = () => {
  formRef.value?.resetFields()
}

// 添加部门
const handleAdd = (num) => {
  if (num === 1) {
    departModalRef.value?.show()
  } else if (num === 2) {
    const key = currSelected.value.key
    if (!key) {
      message.warning('请先点击选中上级部门！')
      return false
    }
    departModalRef.value?.show(selectedKeys.value)
  } else {
    departModalRef.value?.show(rightClickSelectedKey.value)
  }
}

// 删除部门
const handleDelete = () => {
  Modal.confirm({
    title: t('确认删除'),
    content: t('确定要删除此部门以及子节点数据吗?'),
    onOk: async () => {
      try {
        const resp = await deleteByDepartId({ id: rightClickSelectedKey.value })
        if (resp.success) {
          // 删除成功后，去除已选中中的数据
          const index = checkedKeys.value.findIndex(key => key === rightClickSelectedKey.value)
          if (index > -1) {
            checkedKeys.value.splice(index, 1)
          }
          message.success(t('删除成功!'))
          loadTree()
          // 删除后同步清空右侧基本信息内容
          if (formData.orgCode === rightClickSelectedOrgCode.value) {
            onClearSelected()
          }
        } else {
          message.warning(t('删除失败!'))
        }
      } catch (error) {
        console.error('删除失败:', error)
      }
    }
  })
}

// 展开所有
const expandAll = () => {
  iExpandedKeys.value = allTreeKeys.value
}

// 关闭所有
const closeAll = () => {
  iExpandedKeys.value = []
}

// 全部勾选
const checkALL = () => {
  checkStrictly.value = false
  checkedKeys.value = allTreeKeys.value
}

// 取消全选
const cancelCheckALL = () => {
  checkedKeys.value = []
}

// 切换勾选模式
const switchCheckStrictly = (v) => {
  if (v === 1) {
    checkStrictly.value = false
  } else if (v === 2) {
    checkStrictly.value = true
  }
}

// 获取所有节点key
const getAllKeys = (node) => {
  allTreeKeys.value.push(node.key)
  if (node.children && node.children.length > 0) {
    for (let a = 0; a < node.children.length; a++) {
      getAllKeys(node.children[a])
    }
  }
}

// 导出
const handleExportXls = (title) => {
  window.open(`${window._CONFIG['domianURL']}${url.exportXlsUrl}`)
}

// 导入
const handleImportExcel = (info) => {
  const { status } = info.file
  if (status === 'done') {
    const response = info.file.response
    if (response.success) {
      loadTree()
    }
  }
}

// 初始化
onMounted(() => {
  currFlowId.value = route.params.id
  currFlowName.value = route.params.name
  loadTree()
})
</script>
<style scoped>
.ant-card-body .table-operator {
  margin: 15px;
}

.anty-form-btn {
  width: 100%;
  text-align: center;
}

.anty-form-btn button {
  margin: 0 5px;
}

.anty-node-layout .ant-layout-header {
  padding-right: 0;
}

.header {
  padding: 0 8px;
}

.header button {
  margin: 0 3px;
}

.ant-modal-cust-warp {
  height: 100%;
}

.ant-modal-cust-warp .ant-modal-body {
  height: calc(100% - 110px) !important;
  overflow-y: auto;
}

.ant-modal-cust-warp .ant-modal-content {
  height: 90% !important;
  overflow-y: hidden;
}

#app .desktop {
  height: auto !important;
}

/** Button按钮间距 */
.ant-btn {
  margin-left: 3px;
}

.drawer-bootom-button1 {
  /*position: absolute;*/
  bottom: 0;
  width: 100%;
  border-top: 1px solid #e8e8e8;
  padding: 10px 16px;
  text-align: left;
  left: 0;
  background: #fff;
  border-radius: 0 0 2px 2px;
}
</style>