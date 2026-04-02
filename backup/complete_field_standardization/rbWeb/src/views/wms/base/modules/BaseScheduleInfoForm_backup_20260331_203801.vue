<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="6">
            <a-form-model-item label="仓库代码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <a-input v-model="model.whNo" placeholder="请输入仓库代码"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="6">
            <a-form-model-item label="员工编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="userNo">
              <a-input v-model="model.userNo" placeholder="请输入员工编号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="6">
            <a-form-model-item label="操作人" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="userName">
              <a-input v-model="model.userName" placeholder="请输入操作人"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="6">
            <a-form-model-item label="员工技能" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="userSkill">
              <a-input v-model="model.userSkill" placeholder="请输入员工技能"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="6">
            <a-form-model-item label="员工部门" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orgCode">
              <a-input v-model="model.orgCode" placeholder="请输入员工部门"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="6">
            <a-form-model-item label="员工操作优先级" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="priority">
              <a-input-number v-model="model.priority" placeholder="请输入员工操作优先级" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="6">
            <a-form-model-item label="员工关联物料用途" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="groupType">
              <a-input v-model="model.groupType" placeholder="请输入员工关联物料用途"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="6">
            <a-form-model-item label="排班日期" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planDate">
              <j-date placeholder="请选择排班日期"  v-model="model.planDate" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="6">
            <a-form-model-item label="排班时间(json)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planDateTime">
              <a-textarea v-model="model.planDateTime" rows="4" placeholder="请输入排班时间(json)" />
            </a-form-model-item>
          </a-col>
          <a-col :span="6">
            <a-form-model-item label="已占用时间(分钟)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="occupyTime">
              <a-input-number v-model="model.occupyTime" placeholder="请输入已占用时间(分钟)" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="6">
            <a-form-model-item label="空闲时间(分钟)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="freeTime">
              <a-input-number v-model="model.freeTime" placeholder="请输入空闲时间(分钟)" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="6">
            <a-form-model-item label="是否休息" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isRest">
              <a-input v-model="model.isRest" placeholder="请输入是否休息"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="6">
            <a-form-model-item label="关联id" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkId">
              <a-input v-model="model.linkId" placeholder="请输入关联id"  ></a-input>
            </a-form-model-item>
          </a-col>
<!--          <a-col :span="6">-->
<!--            <a-form-model-item label="行项目号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lineItemNo">-->
<!--              <a-input v-model="model.lineItemNo" placeholder="请输入行项目号"  ></a-input>-->
<!--            </a-form-model-item>-->
<!--          </a-col>-->
<!--          <a-col :span="6">-->
<!--            <a-form-model-item label="备用字段" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr1">-->
<!--              <a-input v-model="model.attr1" placeholder="请输入备用字段"  ></a-input>-->
<!--            </a-form-model-item>-->
<!--          </a-col>-->
<!--          <a-col :span="6">-->
<!--            <a-form-model-item label="备用字段" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr2">-->
<!--              <a-input v-model="model.attr2" placeholder="请输入备用字段"  ></a-input>-->
<!--            </a-form-model-item>-->
<!--          </a-col>-->
<!--          <a-col :span="6">-->
<!--            <a-form-model-item label="备用字段" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr3">-->
<!--              <a-input v-model="model.attr3" placeholder="请输入备用字段"  ></a-input>-->
<!--            </a-form-model-item>-->
<!--          </a-col>-->
<!--          <a-col :span="6">-->
<!--            <a-form-model-item label="备用字段" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr4">-->
<!--              <a-input v-model="model.attr4" placeholder="请输入备用字段"  ></a-input>-->
<!--            </a-form-model-item>-->
<!--          </a-col>-->
<!--          <a-col :span="6">-->
<!--            <a-form-model-item label="备用字段" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr5">-->
<!--              <a-input v-model="model.attr5" placeholder="请输入备用字段"  ></a-input>-->
<!--            </a-form-model-item>-->
<!--          </a-col>-->
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>

  import { httpAction, getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'BaseScheduleInfoForm',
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
        },
        url: {
          add: "/base/baseScheduleInfo/add",
          edit: "/base/baseScheduleInfo/edit",
          queryById: "/base/baseScheduleInfo/queryById"
        }
      }
    },
    computed: {
      formDisabled(){
        return this.disabled
      },
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BASE_MODULES_BASESCHEDULEINFOFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\base\modules\BaseScheduleInfoForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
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
            if(!this.model.id){
              httpurl+=this.url.add;
              method = 'post';
            }else{
              httpurl+=this.url.edit;
               method = 'put';
            }
            httpAction(httpurl,this.model,method).then((res)=>{
              if(res.success){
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