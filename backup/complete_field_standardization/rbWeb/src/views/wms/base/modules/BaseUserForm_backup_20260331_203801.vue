<template>
  <a-spin :spinning="confirmLoading">
    <!-- 子表单区域 -->
    <a-tabs v-model="activeKey" @change="handleChangeTabs">
      <a-tab-pane :tab="$t('主数据')" :key="refKeys[0]" :forceRender="true">
        <j-form-container :disabled="formDisabled">
          <!-- 主表单区域 -->
          <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
            <a-row>
              <a-col :xs="24" :sm="12">
                <a-form-model-item :label="$t('员工编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="userNo">
                  <a-input v-model="model.userNo" :placeholder="$t('请输入员工编号')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item
                  :label="$t('操作人')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="userName"
                >
                  <a-input v-model="model.userName" :placeholder="$t('请输入操作人')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item :label="$t('班次')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="workClass">
                  <!-- <a-input v-model="model.workClass" :placeholder="$t('请输入班次')" ></a-input> -->
                  <j-dict-select-tag
                    type="list"
                    v-model="model.workClass"
                    dictCode="bc"
                    :placeholder="$t('请选择班次')"
                  />
                </a-form-model-item>
              </a-col>
              <!-- <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('技能')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="skill">
              <a-input v-model="model.skill" :placeholder="$t('请输入技能')" ></a-input>
            </a-form-model-item>
          </a-col> -->
              <a-col :xs="24" :sm="12">
                <a-form-model-item
                  :label="$t('联系方式')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="phoneNum"
                >
                  <a-input v-model="model.phoneNum" :placeholder="$t('请输入联系方式')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item :label="$t('标签ID')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rfid">
                  <a-input v-model="model.rfid" :placeholder="$t('请输入标签ID')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item
                  :label="$t('第三方登录ID')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="thirdPartyId"
                >
                  <a-input v-model="model.thirdPartyId" :placeholder="$t('请输入第三方登录ID')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item
                  :label="$t('接收消息方式')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="msgType"
                >
                  <!-- <a-input v-model="model.msgType" :placeholder="$t('请输入接收消息方式')" ></a-input> -->
                  <j-dict-select-tag
                    v-model="model.msgType"
                    dictCode="message_type"
                    :placeholder="$t('请选择接收消息方式')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item
                  :label="$t('员工类型')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="userType"
                >
                  <!-- <a-input v-model="model.userType" :placeholder="$t('请输入员工类型')" ></a-input> -->
                  <!-- <j-search-select-tag v-model="model.userType" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" :placeholder="$t('请选择人员类型')"  /> -->
                  <j-dict-select-tag
                    v-model="model.userType"
                    dictCode="staff_type"
                    :placeholder="$t('请选择员工类型')"
                  />
                </a-form-model-item>
              </a-col>

              <a-col :xs="24" :sm="12"  v-if="onShow">
                <a-form-model-item
                  has-feedback
                  label="密码"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="password"
                >
                  <a-input v-model="model.password" type="password" autocomplete="off" />
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12"  v-if="onShow">
                <a-form-model-item
                  has-feedback
                  label="确认密码"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="checkPass"
                >
                  <a-input v-model="model.checkPass" type="password" autocomplete="off" />
                </a-form-model-item>
              </a-col>
              <!--角色分配-->
              <a-col :xs="24" :sm="12"  v-if="onShow">
                <a-form-model-item
                  :label="$t('角色分配')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="selectedRole"
                >
                  <a-select
                    mode="multiple"
                    style="width: 100%"
                    :placeholder="$t('请选择用户角色')"
                    optionFilterProp="children"
                    v-model="model.selectedRole"
                    :getPopupContainer="(target) => target.parentNode"
                  >
                    <a-select-option
                      v-for="(role, roleindex) in roleList"
                      :key="roleindex.toString()"
                      :value="role.id"
                      >{{ role.roleName }}</a-select-option
                    >
                  </a-select>
                </a-form-model-item>
              </a-col>

              <!--租户分配-->
              <a-col :xs="24" :sm="12" v-if="onShow">
                <a-form-item :label="$t('租户分配')" :labelCol="labelCol" :wrapperCol="wrapperCol">
                  <a-select style="width: 100%" :placeholder="$t('请选择租户分配')" v-model="model.relTenantIds" dropdownClassName="language-box2-langValue4">
                    <a-select-option v-for="(item, index) in tenantList" :key="index" :value="item.id">{{
                      item.name
                    }}</a-select-option>
                  </a-select>
                </a-form-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item :label="$t('图片')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="fileId">
                  <!-- <a-input v-model="model.fileId" :placeholder="$t('请输入图片')" ></a-input> -->
                  <j-image-upload v-model="model.fileId"></j-image-upload>
                </a-form-model-item>
              </a-col>
            </a-row>
          </a-form-model>
        </j-form-container>
      </a-tab-pane>
      <a-tab-pane :tab="$t('人员配置(子)')" :key="refKeys[1]" :forceRender="true">
        <j-editable-table
          :ref="refKeys[1]"
          :loading="baseUserConfTable.loading"
          :columns="baseUserConfTable.columns"
          :dataSource="baseUserConfTable.dataSource"
          :maxHeight="300"
          :disabled="formDisabled"
          :rowNumber="true"
          :rowSelection="true"
          :actionButton="true"
        />
      </a-tab-pane>
    </a-tabs>
  </a-spin>
</template>

<script>
import { FormTypes, getRefPromise, VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
import { validateDuplicateValue } from '@/utils/util'
import { addUser, editUser, queryUserRole, queryall } from '@/api/api'
import { getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'BaseUserForm',
  mixins: [JEditableTableModelMixin],
  components: {},
  data() {
    let validatePass = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请输入密码'))
      } else {
        if (this.model.checkPass !== '') {
          this.$refs.form.validateField('checkPass')
        }
        callback()
      }
    }
    let validatePass2 = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请再次输入密码'))
      } else if (value !== this.model.password) {
        callback(new Error('两次输入密码不一致!'))
      } else {
        callback()
      }
    }
    return {
      roleList: [],
      tenantList: [],
      labelCol: {
        xs: { span: 24 },
        sm: { span: 6 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 },
      },
      labelCol2: {
        xs: { span: 24 },
        sm: { span: 3 },
      },
      wrapperCol2: {
        xs: { span: 24 },
        sm: { span: 20 },
      },
      model: {},
      validatorRules: {
        password: [
          { required: true, message: '' },
          { validator: validatePass }
        ],
        checkPass: [
          { required: true, message: '' },
          { validator: validatePass2 }
        ],
        userNo: [
          { required: true, message: '请输入员工编号!' },
          {
            validator: (rule, value, callback) =>
              validateDuplicateValue('base_user', 'user_no', value, this.model.id, callback),
          },
        ],
        userName: [{ required: true, message: '请输入操作人!' }],
        workClass: [{ required: true, message: '请选择班次!' }],
        phoneNum: [{ required: true, message: '请输入联系方式!' }],
        rfid: [
          { required: true, message: '请输入标签ID!' },
          {
            validator: (rule, value, callback) =>
              validateDuplicateValue('base_user', 'rfid', value, this.model.id, callback),
          },
        ],
        thirdPartyId: [
          { required: true, message: '请输入第三方登录ID!' },
          {
            validator: (rule, value, callback) =>
              validateDuplicateValue('base_user', 'third_Party_Id', value, this.model.id, callback),
          },
        ],
        msgType: [{ required: true, message: '请选择接收消息方式!' }],
        userType: [{ required: true, message: '请选择员工类型!' }],
        selectedRole: [{ required: true, message: '请分配角色' }],
      },
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      refKeys: ['form', 'baseUserConf'],
      tableKeys: ['form', 'baseUserConf'],
      activeKey: 'form',
      // 人员配置(子)
      baseUserConfTable: {
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('配置项类型'),
            key: 'confItemType',
            dictCode: 'user_conf_type',
            type: FormTypes.select,
            width: '200px',
            placeholder: '请选择${title}',
            defaultValue: '',
          },
          {
            title: this.$t('配置编号'),
            key: 'confNo',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
          {
            title: this.$t('配置项'),
            key: 'confItem',
            dictCode: 'operation',
            type: FormTypes.select,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
          },
          {
            title: this.$t('优先级'),
            key: 'priority',
            type: FormTypes.select,
            dictCode: 'priority_level',
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
          },
          {
            title: this.$t('配置值'),
            key: 'confVal',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
          },
          {
            title: this.$t('说明'),
            key: 'confDesc',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
          },
          {
            title: this.$t('关联供应商'),
            key: 'supplyNo',
            type: FormTypes.popup,
            popupCode: 'base_supply',
            destFields: 'supplyNo',
            orgFields: 'supply_no',
            multi: true,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
          },
          {
            title: this.$t('关联物料用途'),
            key: 'goodsGroup',
            type: FormTypes.list_multi,
            dictCode: 'goods_group',
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
          },
          {
            title: this.$t('关联仓位组'),
            key: 'binGroup',
            type: FormTypes.popup,
            popupCode: 'online_bin_group',
            destFields: 'binGroup',
            orgFields: 'bin_group',
            width: '200px',
            multi: true,
            placeholder: '请输入${title}',
            defaultValue: '',
          },
          {
            title: this.$t('关联仓库'),
            key: 'whNo',
            type: FormTypes.popup,
            popupCode: 'conf_wh',
            destFields: 'whNo',
            orgFields: 'warehouseCode',
            width: '200px',
            multi: true,
            placeholder: '请输入${title}',
            defaultValue: '',
          },
          {
            title: this.$t('关联异常类型'),
            key: 'attr1',
            type: FormTypes.list_multi,
            dictCode: 'base_unnormal,unnormal_name,unnormal_name,1=1 group by unnormal_name',
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
          },
        ],
      },
      onShow:true,
      url: {
        add: '/base/baseUser/add',
        edit: '/base/baseUser/edit',
        baseUserConf: {
          list: '/base/baseUser/queryBaseUserConfByMainId',
        },
        queryTenantList: '/sys/tenant/queryList',
      },
    }
  },
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false,
    },
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
    minioUploadAction() {
      return window._CONFIG['domianURL'] + this.url.minioUpload
    },
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BASE_MODULES_BASEUSERFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\base\modules\BaseUserForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.initialRoleList()
    this.initTenantList()
  },
  methods: {
    initTenantList() {
      getAction(this.url.queryTenantList).then((res) => {
        if (res.success) {
          this.tenantList = res.result
        }
      })
    },
    initialRoleList() {
      queryall().then((res) => {
        if (res.success) {
          this.roleList = res.result
        } else {
          console.log(res.message)
        }
      })
    },
    loadUserRoles(userid) {
      queryUserRole({ userid: userid }).then((res) => {
        if (res.success) {
          this.selectedRole = res.result
        } else {
          console.log(res.message)
        }
      })
    },
    addBefore() {
      this.baseUserConfTable.dataSource = []
    },
    getAllTable() {
      let values = this.tableKeys.map((key) => getRefPromise(this, key))
      return Promise.all(values)
    },
    /** 调用完edit()方法之后会自动调用此方法 */
    editAfter() {
      this.onShow = false
      this.$nextTick(() => {})
      // 加载子表数据
      if (this.model.id) {
        let params = { id: this.model.userNo }
        this.requestSubTableData(this.url.baseUserConf.list, params, this.baseUserConfTable)
      }
    },
    //校验所有一对一子表表单
    validateSubForm(allValues) {
      return new Promise((resolve, reject) => {
        Promise.all([])
          .then(() => {
            resolve(allValues)
          })
          .catch((e) => {
            if (e.error === VALIDATE_NO_PASSED) {
              // 如果有未通过表单验证的子表，就自动跳转到它所在的tab
              this.activeKey = e.index == null ? this.activeKey : this.refKeys[e.index]
            } else {
              console.error(e)
            }
          })
      })
    },
    /** 整理成formData */
    classifyIntoFormData(allValues) {
      let main = Object.assign(this.model, allValues.formValue)
      main.selectedRole = main.selectedRole?main.selectedRole.join(','):''
      return {
        ...main, // 展开
        baseUserConfList: allValues.tablesValue[1].values,
      }
    },
    validateError(msg) {
      this.$message.error(msg)
    },
    close() {
      console.log(12213231213213231213)
      this.onShow = true
      this.visible = false
      this.$emit('close')
      this.$refs.form.clearValidate()
    },
    beforeUpload(file) {
      var fileType = file.type
      if (fileType === 'image') {
        if (fileType.indexOf('image') < 0) {
          this.$message.warning('请上传图片')
          return false
        }
      } else if (fileType === 'file') {
        if (fileType.indexOf('image') >= 0) {
          this.$message.warning('请上传文件')
          return false
        }
      }
      return true
    },
    handleChange(info) {
      if (info.file.status === 'done') {
        if (info.file.response.success) {
          this.loadData()
          this.$message.success(`${info.file.name} 上传成功!`)
        } else {
          this.$message.error(`${info.file.response.message}`)
        }
      } else if (info.file.status === 'error') {
        this.$message.error(`${info.file.response.message}`)
      }
    },
  },
}
</script>

<style scoped>
</style>
<style>
.language-box2-langValue4 {
  min-width: 280px !important;
}
</style>