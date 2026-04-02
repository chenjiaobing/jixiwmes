<template>
  <a-modal :title="title" :width="900" :visible="visible" @ok="handleOk" @cancel="handleCancel">
    <a-form :model="formData" :labelCol="{ span: 5 }" :wrapperCol="{ span: 16 }">
      <!-- 模块编码 -->
      <a-form-item label="模块编码">
        <a-input v-model="formData.moduleCode" placeholder="请输入模块编码（如：WMS_INBOUND）" />
      </a-form-item>

      <!-- 模块名称 -->
      <a-form-item label="模块名称">
        <a-input v-model="formData.moduleName" placeholder="请输入模块名称" />
      </a-form-item>

      <!-- 问题标题 -->
      <a-form-item label="问题标题" required>
        <a-input v-model="formData.question" placeholder="请输入问题标题" maxlength="500" show-count />
      </a-form-item>

      <!-- 答案内容（富文本编辑器） -->
      <a-form-item label="答案内容" required>
        <a-textarea 
          v-model="formData.answer" 
          :rows="8" 
          placeholder="请输入答案内容（支持 HTML 格式）"
        />
        <div style="margin-top: 8px; color: #999; font-size: 12px">
          <a-icon type="info-circle" /> 支持 HTML 标签，可使用富文本编辑器增强体验
        </div>
      </a-form-item>

      <!-- 问题分类 -->
      <a-form-item label="问题分类">
        <a-select v-model="formData.category" placeholder="请选择问题分类" allow-clear>
          <a-option value="operation">操作指南</a-option>
          <a-option value="troubleshooting">故障排查</a-option>
          <a-option value="policy">政策规则</a-option>
          <a-option value="other">其他</a-option>
        </a-select>
      </a-form-item>

      <!-- 排序 -->
      <a-form-item label="排序">
        <a-input-number v-model="formData.sortOrder" :min="0" placeholder="数值越小越靠前" style="width: 100%" />
      </a-form-item>

      <!-- 浏览次数（只读） -->
      <a-form-item label="浏览次数">
        <a-input-number v-model="formData.viewCount" :min="0" disabled style="width: 100%" />
      </a-form-item>

      <!-- 是否热门 -->
      <a-form-item label="是否热门">
        <a-radio-group v-model="formData.isHot">
          <a-radio value="1">是</a-radio>
          <a-radio value="0">否</a-radio>
        </a-radio-group>
      </a-form-item>

      <!-- 角色 -->
      <a-form-item label="角色">
        <a-input v-model="formData.role" placeholder="请输入角色（可选）" />
      </a-form-item>

      <!-- 类型 -->
      <a-form-item label="类型">
        <a-select v-model="formData.type" placeholder="请选择类型" allow-clear>
          <a-option value="WMS">WMS</a-option>
          <a-option value="MES">MES</a-option>
          <a-option value="BMS">BMS</a-option>
        </a-select>
      </a-form-item>

      <!-- 备注说明 -->
      <a-form-item label="备注说明">
        <a-textarea v-model="formData.remark" :rows="3" placeholder="请输入备注说明" />
      </a-form-item>
    </a-form>
  </a-modal>
</template>

<script>
import { queryFaqById } from '@/api/wms/ComconfWfFaqApi'
import { postAction } from '@/api/manage'

export default {
  name: 'ComconfWfFaqModal',
  data() {
    return {
      title: '操作',
      visible: false,
      formData: {
        moduleCode: '',
        moduleName: '',
        question: '',
        answer: '',
        category: '',
        sortOrder: 0,
        viewCount: 0,
        isHot: '0',
        role: '',
        type: '',
        remark: ''
      },
      url: {
        add: '/wmsConfig/comconfWfFaq/add',
        edit: '/wmsConfig/comconfWfFaq/edit'
      }
    }
  },
  methods: {
    // 打开弹窗
    open(record) {
      this.visible = true
      if (record && record.id) {
        this.title = '编辑'
        this.loadInfo(record.id)
      } else {
        this.title = '新增'
        this.resetFormData()
      }
    },

    // 加载详情
    loadInfo(id) {
      queryFaqById(id).then(res => {
        if (res.success) {
          this.formData = { ...res.result }
        }
      }).catch(error => {
        this.$message.error('加载详情失败：' + error.message)
      })
    },

    // 重置表单
    resetFormData() {
      this.formData = {
        moduleCode: '',
        moduleName: '',
        question: '',
        answer: '',
        category: '',
        sortOrder: 0,
        viewCount: 0,
        isHot: '0',
        role: '',
        type: '',
        remark: ''
      }
    },

    // 确定按钮
    handleOk() {
      if (!this.formData.moduleCode) {
        this.$message.warning('请输入模块编码')
        return
      }
      if (!this.formData.question) {
        this.$message.warning('请输入问题标题')
        return
      }
      if (!this.formData.answer) {
        this.$message.warning('请输入答案内容')
        return
      }

      const api = this.formData.id ? this.url.edit : this.url.add
      postAction(api, this.formData).then(res => {
        if (res.success) {
          this.$message.success(res.message)
          this.$emit('ok')
          this.visible = false
        } else {
          this.$message.warning(res.message)
        }
      }).catch(error => {
        this.$message.error('保存失败：' + error.message)
      })
    },

    // 取消按钮
    handleCancel() {
      this.visible = false
      this.resetFormData()
    }
  }
}
</script>

<style scoped>
/* 可以添加富文本编辑器样式 */
</style>
