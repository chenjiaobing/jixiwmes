<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="12">
            <a-form-model-item :label="$t('设备编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macNo">
              <a-input v-model="model.macNo" :placeholder="$t('请输入设备编号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('设备名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macName">
              <a-input v-model="model.macName" :placeholder="$t('请输入设备名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('设备类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macType">
              <!-- <a-input v-model="model.macType" :placeholder="$t('请输入设备类型')"  ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.macType" dictCode="mac_type" :placeholder="$t('请选择设备类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('设备描述')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macDesc">
              <a-input v-model="model.macDesc" :placeholder="$t('请输入设备描述')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('设备用途')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macUse">
              <!-- <a-input v-model="model.macUse" :placeholder="$t('请输入设备用途')"  ></a-input> -->

              <j-multi-select-tag
                v-model="model.macUse"
                dictCode="mac_use"
                :placeholder="$t('请选择设备用途')">
             </j-multi-select-tag>
            </a-form-model-item>
          </a-col>
           <a-col :span="12">
            <a-form-model-item :label="$t('设备价值')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="devicePrice">
              <a-input-number style="width: 100%" v-model="model.devicePrice" :placeholder="$t('请输入设备价值')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否有效')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isActive">
              <!-- <a-input-number v-model="model.isActive" :placeholder="$t('请输入是否有效')" style="width: 100%" /> -->
              <j-dict-select-tag type="radio" v-model="model.isActive" dictCode="is_select" :placeholder="$t('请选择是否有效')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('责任人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macCharge">
              <!-- <a-input v-model="model.macCharge" :placeholder="$t('请输入责任人')"  ></a-input> -->
              <j-popup
                v-model="model.macCharge"
                field="macCharge"
                org-fields="user_name"
                dest-fields="macCharge"
                code="pop_base_user"
                :multi="false"
                @input="popupCallback"
                :placeholder="$t('请选择')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('录入时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="inTime">
              <j-date :placeholder="$t('请选择录入时间')" v-model="model.inTime"  style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('归属单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="belongOrg">
              <!-- <a-input v-model="model.belongOrg" :placeholder="$t('请输入归属单位')"  ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.belongOrg" dictCode="belong_unit" :placeholder="$t('请选择归属单位')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('购买时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="buyDate">
              <j-date :placeholder="$t('请选择购买时间')" v-model="model.buyDate"  style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('生命周期(月)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cycle">
              <!-- <a-input v-model="model.cycle"  :placeholder="$t('请输入生命周期(月)')" /> -->
              <a-input-number v-model="model.cycle" :placeholder="$t('请输入生命周期(月)')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('使用说明')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="useDesc">
              <a-textarea v-model="model.useDesc" rows="1" :placeholder="$t('请输入使用说明')" />
            </a-form-model-item>
          </a-col>

          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('存储类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storeType">
              <j-popup
                v-model="model.storeType"
                field="storeType"
                org-fields="stor_type_no,stor_type_name"
                dest-fields="storeType,storTypeName"
                code="conf_stor_type"
                :multi="false"
                :placeholder="$t('请选择')"
                @input="popupCallback"
              />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('存放区域')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storageArea">
              <j-popup
                v-model="model.storageArea"
                field="storageArea"
                org-fields="bin_no"
                dest-fields="storageArea"
                code="base_bin_by_store_type_pop"
                :multi="true"
                :param="param1"
                @input="popupCallback"
              />
            </a-form-model-item>
          </a-col>

          <a-col :span="12">
          <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
          <a-input v-model="model.remark" :placeholder="$t('请输入备注')"  ></a-input>
          </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('附件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macFileId">
              <!-- <a-input v-model="model.macFileId" :placeholder="$t('请输入附件')"  ></a-input> -->
             <j-upload v-model="model.macFileId"></j-upload>
            </a-form-model-item>
          </a-col>

        </a-row>
      </a-form-model>
</template>
    </j-form-container>
  </a-spin>
</template>

<script>

  import { httpAction, getAction } from '@/api/manage'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'BaseDeviceForm',
    components: {
    },
    props: {
      //表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      }
    },
    data () {
      return {
        model:{
         },
        labelCol: {
          xs: { span: 24 },
          sm: { span: 6 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
           macNo: [
              { required: true, message: '请输入设备编号!'},
             { validator: (rule, value, callback) => validateDuplicateValue('base_device', 'mac_No', value, this.model.id, callback)},

           ],
           macName: [
              { required: true, message: '请输入设备名称!'},
           ],
           macType: [
              { required: true, message: '请输入设备类型!'},
           ],
           macDesc: [
              { required: true, message: '请输入设备描述!'},
           ],
           macUse: [
              { required: true, message: '请输入设备用途!'},
           ],
           devicePrice: [
              { required: true, message: '请输入设备价值!'},
           ],
           isActive: [
              { required: true, message: '请选择是否有效!'},
           ],
           macCharge: [
              { required: true, message: '请输入责任人!'},
           ],
           inTime: [
              { required: true, message: '请选择录入时间!'},
           ],
           belongOrg: [
              { required: true, message: '请输入归属单位!'},
           ],
           useDesc: [
              { required: true, message: '请输入使用说明!'},
           ],
           buyDate: [
              { required: true, message: '请选择购买时间!'},
           ],
           cycle: [
              { required: true, message: '请输入生命周期(月)!'},
           ],
           macFileId: [
              { required: true, message: '请上传附件!'},
           ],
           storeType: [
            { required: true, message: '请选择存储类型!'},
           ],
           storageArea: [
            { required: true, message: '请输入存放区域!'},
           ],
        },

        param1:{
          stor_type_no: " and goods_stor_type_no = ''  "
        },

        url: {
          add: "/base/baseDevice/add",
          edit: "/base/baseDevice/edit",
          queryById: "/base/baseDevice/queryById"
        }
      }
    },
    computed: {
      formDisabled() {
        return this.disabled
      },
      minioUploadAction() {
        return window._CONFIG['domianURL'] + this.url.minioUpload;
      },
    },
    created () {
       //备份model原始值
      this.modelDefault = JSON.parse(JSON.stringify(this.model));
    },
    methods: {
      /** 调用完edit()方法之后会自动调用此方法 */
      editAfter() {
        if (this.model.storeType) {
          this.materialCodeChange(this.model.storeType)
        }
        this.$nextTick(() => {
        })
        // 加载子表数据
        if (this.model.id) {
          let params = { id: this.model.containerType }
          this.requestSubTableData(this.url.baseContainerType.list, params, this.baseContainerTypeTable)
        }
      },
      add () {
        this.edit(this.modelDefault);
      },
      edit (record) {
        this.model = Object.assign({}, record);
        this.visible = true;
      },
      submitForm () {
        const that = this;
        // 触发表单验证
        this.$refs.form.validate(valid => {
          if (valid) {
            that.confirmLoading = true;
            let httpurl = '';
            let method = '';
            if(!this.model.id) {
              httpurl+=this.url.add;
              method = 'post';
            }else{
              httpurl+=this.url.edit;
               method = 'put';
            }
            httpAction(httpurl,this.model,method).then((res)=>{
              if(res.success) {
                that.$message.success(res.message);
                that.$emit('ok');
              }else{
                that.$message.warning(res.message);
              }
            }).finally(() => {
              that.confirmLoading = false;
            })
          }

        })
      },
       beforeUpload(file) {
        var fileType = file.type;
        if (fileType === 'image') {
          if (fileType.indexOf('image') < 0) {
            this.$message.warning('请上传图片');
            return false;
          }
        } else if (fileType === 'file') {
          if (fileType.indexOf('image') >= 0) {
            this.$message.warning('请上传文件');
            return false;
          }
        }
        return true
      },
      handleChange(info) {
        if (info.file.status === 'done') {
          if (info.file.response.success) {
            this.loadData()
            this.$message.success(`${info.file.name} 上传成功!`);
          } else {
            this.$message.error(`${info.file.response.message}`);
          }
        } else if (info.file.status === 'error') {
          this.$message.error(`${info.file.response.message}`);
        }
      },
      materialCodeChange(storeType) {
        this.param1 = {
          stor_type_no : " and goods_stor_type_no = '" + storeType + "' "
        }
      },
      popupCallback(value,row) {
        console.log('请选择责任人')
         this.model = Object.assign(this.model, row);

        if(row.storeType) {
          this.materialCodeChange(row.storeType)
        }
        this.model = Object.assign(this.model, row);
      },
    }
  }
</script>
