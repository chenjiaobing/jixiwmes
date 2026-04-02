<template>
  <a-modal :title="title" :width="800" :visible="visible" @ok="handleOk" @cancel="handleCancel">
    <a-form :model="formData" :labelCol="{ span: 5 }" :wrapperCol="{ span: 16 }">
      <!-- 模块编码 -->
      <a-form-item label="模块编码">
        <a-input v-model="formData.moduleCode" placeholder="请输入模块编码（如：WMS_INBOUND）" />
      </a-form-item>

      <!-- 模块名称 -->
      <a-form-item label="模块名称">
        <a-input v-model="formData.moduleName" placeholder="请输入模块名称" />
      </a-form-item>

      <!-- 视频文件上传 -->
      <a-form-item label="视频文件">
        <a-upload
          name="file"
          :multiple="false"
          :headers="tokenHeader"
          :action="uploadAction"
          @change="handleVideoUploadChange"
        >
          <a-button icon="upload">上传视频</a-button>
        </a-upload>
        <div v-if="formData.videoUrl" style="margin-top: 10px">
          <video
            :src="getImgView(formData.videoUrl)"
            controls
            width="400"
            style="max-height: 225px"
          >
            您的浏览器不支持视频标签
          </video>
          <br />
          <a-button type="link" @click="previewVideo" icon="eye">预览</a-button>
          <a-button type="link" @click="formData.videoUrl = ''" icon="delete">删除视频</a-button>
        </div>
      </a-form-item>

      <!-- 封面图片上传 -->
      <a-form-item label="封面图片">
        <a-upload
          name="file"
          :multiple="false"
          :headers="tokenHeader"
          :action="uploadAction"
          @change="handleCoverImageUploadChange"
        >
          <a-button icon="upload">上传图片</a-button>
        </a-upload>
        <div v-if="formData.coverImage" style="margin-top: 10px">
          <img :src="getImgView(formData.coverImage)" alt="封面图片" style="max-width: 300px; height: auto" />
          <br />
          <a-button type="link" @click="previewImage" icon="eye">预览大图</a-button>
          <a-button type="link" @click="formData.coverImage = ''" icon="delete">删除图片</a-button>
        </div>
      </a-form-item>

      <!-- 视频时长 -->
      <a-form-item label="视频时长 (秒)">
        <a-input-number v-model="formData.duration" :min="0" placeholder="请输入视频时长（秒）" style="width: 100%" />
      </a-form-item>

      <!-- 文件大小 -->
      <a-form-item label="文件大小 (MB)">
        <a-input-number v-model="formData.fileSize" :min="0" :precision="2" placeholder="请输入文件大小（MB）" style="width: 100%" />
      </a-form-item>

      <!-- 播放次数（只读） -->
      <a-form-item label="播放次数">
        <a-input-number v-model="formData.playCount" :min="0" disabled style="width: 100%" />
      </a-form-item>

      <!-- 角色 -->
      <a-form-item label="角色">
        <a-input v-model="formData.role" placeholder="请输入角色（可选）" />
      </a-form-item>

      <!-- 类型 -->
      <a-form-item label="类型">
        <a-select v-model="formData.type" placeholder="请选择类型">
          <a-option value="WMS">WMS</a-option>
          <a-option value="MES">MES</a-option>
          <a-option value="BMS">BMS</a-option>
        </a-select>
      </a-form-item>

      <!-- 备注说明 -->
      <a-form-item label="备注说明">
        <a-textarea v-model="formData.remark" :rows="4" placeholder="请输入备注说明" />
      </a-form-item>
    </a-form>
  </a-modal>
</template>

<script>
import { queryVideoById } from '@/api/wms/ComconfWfVideoApi'
import { getAction, postAction } from '@/api/manage'
import { getFileAccessHttpUrl } from '@/api/manage'

export default {
  name: 'ComconfWfVideoModal',
  data() {
    return {
      title: '操作',
      visible: false,
      uploadAction: '',
      tokenHeader: {},
      formData: {
        moduleCode: '',
        moduleName: '',
        videoUrl: '',
        coverImage: '',
        duration: 0,
        fileSize: 0,
        playCount: 0,
        role: '',
        type: '',
        remark: ''
      },
      url: {
        add: '/wmsConfig/comconfWfVideo/add',
        edit: '/wmsConfig/comconfWfVideo/edit'
      }
    }
  },
  created() {
    this.initUploadConfig()
  },
  methods: {
    // 初始化上传配置
    initUploadConfig() {
      const token = window.localStorage.getItem('token')
      if (token) {
        this.tokenHeader = { 'X-Auth-Token': token }
      }
      this.uploadAction = window._CONFIG['domianURL'] + '/sys/common/upload'
    },

    // 处理视频上传
    handleVideoUploadChange(info) {
      if (info.file.status === 'done') {
        if (info.file.response.success) {
          this.formData.videoUrl = info.file.response.message
          this.$message.success('视频上传成功！')
        } else {
          this.$message.error(info.file.response.message || '视频上传失败')
        }
      } else if (info.file.status === 'error') {
        this.$message.error('视频上传失败')
      }
    },

    // 处理封面图上传
    handleCoverImageUploadChange(info) {
      if (info.file.status === 'done') {
        if (info.file.response.success) {
          this.formData.coverImage = info.file.response.message
          this.$message.success('封面图上传成功！')
        } else {
          this.$message.error(info.file.response.message || '封面图上传失败')
        }
      } else if (info.file.status === 'error') {
        this.$message.error('封面图上传失败')
      }
    },

    // 预览视频
    previewVideo() {
      if (this.formData.videoUrl) {
        window.open(getFileAccessHttpUrl(this.formData.videoUrl))
      }
    },

    // 预览图片
    previewImage() {
      if (this.formData.coverImage) {
        window.open(getFileAccessHttpUrl(this.formData.coverImage))
      }
    },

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
      queryVideoById(id).then(res => {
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
        videoUrl: '',
        coverImage: '',
        duration: 0,
        fileSize: 0,
        playCount: 0,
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
      if (!this.formData.moduleName) {
        this.$message.warning('请输入模块名称')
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
.video-player {
  background: #000;
  border-radius: 4px;
}
</style>
