<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="12">
            <a-form-model-item :label="$t('车牌号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="carNo">
              <a-input v-model="model.carNo" :placeholder="$t('请输入车牌号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('司机姓名')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="driver">
              <a-input v-model="model.driver" :placeholder="$t('请输入司机姓名')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('司机电话')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="driverTel">
              <a-input v-model="model.driverTel" :placeholder="$t('请输入司机电话')"  ></a-input>
            </a-form-model-item>
          </a-col>
           <a-col :span="12">
            <a-form-model-item :label="$t('预约单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkNo">
              <a-input type="list" v-model="model.linkNo" :placeholder="$t('请输入预约单号')" />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="12">
            <a-form-model-item :label="$t('是否加急')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isUrgent">
              <a-input-number v-model="model.isUrgent" :placeholder="$t('请输入是否加急')" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="12">
            <a-form-model-item :label="$t('审批人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="approUser">
              <a-input v-model="model.approUser" :placeholder="$t('请输入审批人')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('审批时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="approTime">
              <j-date :placeholder="$t('请选择审批时间')" v-model="model.approTime"  style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('月台编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="platformCode">
              <a-input v-model="model.platformCode" :placeholder="$t('请输入月台编码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('月台名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="platform">
              <a-input v-model="model.platform" :placeholder="$t('请输入月台名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="12">
            <a-form-model-item :label="$t('登记人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="checkUser">
              <a-input v-model="model.checkUser" :placeholder="$t('请输入登记人')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="12">
            <a-form-model-item :label="$t('登记时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="checkTime">
              <j-date :placeholder="$t('请选择登记时间')" v-model="model.checkTime"  style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('登记入口')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="checkIn">
              <!-- <a-input v-model="model.checkIn" :placeholder="$t('请输入登记入口')"  ></a-input> -->
               <j-search-select-tag v-model="model.checkIn" dict="conf_door,door_name,door_no" :placeholder="$t('请选择登记入口')" />
              <!-- <j-popup
                v-model="model.checkIn"
                field="checkIn"
                org-fields="door_no"
                dest-fields="checkIn"
                code="conf_door"
                :multi="false"
                @input="popupCallback"
                /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否预约')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isYuyue">
              <!-- <a-input-number v-model="model.isYuyue" :placeholder="$t('请输入是否预约')" style="width: 100%" /> -->
              <j-dict-select-tag type="radio" v-model="model.isYuyue" dictCode="is_select" :placeholder="$t('请选择是否预约')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('预约到达时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planTime">
              <j-date :placeholder="$t('请选择预约到达时间')" v-model="model.planTime"  style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('预约结束时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planLeaveTime">
              <j-date :placeholder="$t('请选择预约结束时间')" v-model="model.planLeaveTime"  style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('实际开始时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="actTime">
              <j-date :placeholder="$t('请选择实际开始时间')" v-model="model.actTime"  style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('实际结束时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="actLeaveTime">
              <j-date :placeholder="$t('请选择实际结束时间')" v-model="model.actLeaveTime"  style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('排队状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orderStatus">
              <!-- <a-input v-model="model.orderStatus" :placeholder="$t('请输入排队状态')"  ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.orderStatus" dictCode="order_status" :placeholder="$t('请选择排队状态')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('优先级')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="priority">
              <!-- <a-input v-model="model.priority" :placeholder="$t('请输入优先级')"  ></a-input> -->
               <j-dict-select-tag type="list" v-model="model.priority" dictCode="priority_level" :placeholder="$t('请选择优先级')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('创建人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createBy">
              <a-input v-model="model.createBy" :placeholder="$t('请输入创建人')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('创建日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date v-model="model.createTime" :placeholder="$t('请选择创建日期')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
           <a-col :span="12">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('附件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macFileId">
            <j-upload v-model="model.macFileId" ></j-upload>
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
    name: 'BusiCarSeqForm',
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
          platformCode: [
              { required: true, message: '请输入月台编码!'},
           ],
           platform: [
              { required: true, message: '请输入月台名称!'},
           ],
           carNo: [
              { required: true, message: '请输入车牌号!'},
           ],
           driver: [
              { required: true, message: '请输入司机姓名!'},
           ],
           driverTel: [
              { required: true, message: '请输入司机电话!'},
           ],
          //  linkNo: [
          //     { required: true, message: '请输入预约单号!'},
          //  ],
           approUser: [
              { required: true, message: '请输入审批人!'},
           ],
           approTime: [
              { required: true, message: '请选择审批时间!'},
           ],
          //  checkUser: [
          //     { required: true, message: '请输入登记人!'},
          //  ],
           checkTime: [
              { required: true, message: '请选择登记时间!'},
           ],
           checkIn: [
              { required: true, message: '请选择登记入口!'},
           ],
          //  isYuyue: [
          //     { required: true, message: '请选择是否预约!'},
          //  ],
          //  planTime: [
          //     { required: true, message: '请选择预约到达时间!'},
          //  ],
          //  planLeaveTime: [
          //     { required: true, message: '请选择预约结束时间!'},
          //  ],
        },
        url: {
          add: "/busi/busiCarSeq/add",
          edit: "/busi/busiCarSeq/edit",
          queryById: "/busi/busiCarSeq/queryById"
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
    }
  }
</script>
