<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="24">
            <a-form-model-item :label="$t('班次编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="shiftCode">
              <a-input v-model="model.shiftCode" :placeholder="$t('请输入班次编码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('班次名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="shiftName">
              <a-input v-model="model.shiftName" :placeholder="$t('请输入班次名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('序号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="shiftItem">
              <a-input v-model="model.shiftItem" :placeholder="$t('请输入序号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('开始时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="shiftBegin">
              <!-- <a-input v-model="model.shiftBegin" :placeholder="$t('请输入开始时间')"  ></a-input> -->
              <j-date :placeholder="$t('请选择开始时间')"  v-model="model.shiftBegin" :show-time="true" date-format="HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('结束时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="shiftEnd">
              <!-- <a-input v-model="model.shiftEnd" :placeholder="$t('请输入结束时间')"  ></a-input> -->
              <j-date :placeholder="$t('请选择结束时间')"  v-model="model.shiftEnd" :show-time="true" date-format="HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('是否下一天')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="shiftIsNextDay">
              <!-- <a-input v-model="model.shiftIsNextDay" :placeholder="$t('请输入是否下一天')"  ></a-input> -->
              <j-dict-select-tag type="radio" v-model="model.shiftIsNextDay" dictCode="is_select" :placeholder="$t('请输入是否下一天')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('时长')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="shiftTime">
              <a-input v-model="model.shiftTime" :placeholder="$t('请输入时长')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')"  ></a-input>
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
    name: 'ComconfShiftForm',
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
          sm: { span: 5 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
          shiftCode:[ { required: true, message: `不能为空`}, ]
        },
        url: {
          add: "/comconf/comconfShift/add",
          edit: "/comconf/comconfShift/edit",
          queryById: "/comconf/comconfShift/queryById"
        }
      }
    },
    computed: {
      formDisabled() {
        return this.disabled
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
    }
  }
</script>
