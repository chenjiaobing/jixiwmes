<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item :label="$t('仓库代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择仓库代码')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('门编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="doorNo">
              <a-input v-model="model.doorNo" :placeholder="$t('请输入门编号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('门')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="doorName">
              <a-input v-model="model.doorName" :placeholder="$t('请输入门')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('是否可收货')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isGr">
              <j-dict-select-tag type="radio" v-model="model.isGr" dictCode="is_select" :placeholder="$t('请选择是否可收货')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('是否可发货')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isGi">
              <j-dict-select-tag type="radio" v-model="model.isGi" dictCode="is_select" :placeholder="$t('请选择是否可发货')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('是否可交叉入库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="crossGiGr">
              <j-dict-select-tag type="radio" v-model="model.crossGiGr" dictCode="is_select" :placeholder="$t('请选择是否可交叉入库')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('IP1')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="doorIp1">
              <a-input v-model="model.doorIp1" :placeholder="$t('请输入IP1')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('IP2')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="doorIp2">
              <a-input v-model="model.doorIp2" :placeholder="$t('请输入IP2')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('IP3')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="doorIp3">
              <a-input v-model="model.doorIp3" :placeholder="$t('请输入IP3')"  ></a-input>
            </a-form-model-item>
          </a-col>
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
    name: 'ConfDoorForm',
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
           whNo: [
              { required: true, message: '请输入仓库代码!'},
           ],
           doorNo: [
              { required: true, message: '请输入门编号!'},
             { validator: (rule, value, callback) => validateDuplicateValue('conf_door', 'DOOR_NO', value, this.model.id, callback)},

           ],
           doorName: [
              { required: true, message: '请输入门!'},
           ],
        },
        url: {
          add: "/wmsConfig/confDoor/add",
          edit: "/wmsConfig/confDoor/edit",
          queryById: "/wmsConfig/confDoor/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_MODULES_CONFDOORFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\modules\ConfDoorForm.vue').then((res) => {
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