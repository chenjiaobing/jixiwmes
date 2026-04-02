<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="8">
            <a-form-model-item label="站点编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stationName">
              <a-input v-model="model.stationName" placeholder="请输入站点编号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="站点类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stationType">
              <j-dict-select-tag type="list" v-model="model.stationType" dictCode="station_type" placeholder="请选择站点类型" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="status">
              <j-dict-select-tag type="list" v-model="model.status" dictCode="device_status" placeholder="请选择状态" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="站点说明" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stationDesc">
              <a-input v-model="model.stationDesc" placeholder="请输入站点说明"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="站点区域" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stationArea">
              <j-popup
                v-model="model.stationArea"
                field="stationArea"
                org-fields="warehouseCode,bin_no,bin_bar_code,rfid,gps_id"
                dest-fields="whNo,stationArea,binBarCode,rfid,gpsId"
                code="base_bin_pop"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="所属线路" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="belongLine">
              <j-dict-select-tag type="list" v-model="model.belongLine" dictCode="belong_line" placeholder="请选择所属线路" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="取下料车线路" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskLine">
              <j-dict-select-tag type="list" v-model="model.taskLine" dictCode="belong_line" placeholder="请选择取下料车线路" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="取下料车类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mainTaskType">
              <j-dict-select-tag type="list" v-model="model.mainTaskType" dictCode="main_task_type" placeholder="请选择取下料车类型" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="上一个站点" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stationPrev">
              <j-popup
                v-model="model.stationPrev"
                field="stationPrev"
                org-fields="station_name"
                dest-fields="stationPrev"
                code="agv_addr_pop"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="下一个站点" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stationNext">
              <j-popup
                v-model="model.stationNext"
                field="stationNext"
                org-fields="station_name"
                dest-fields="stationNext"
                code="agv_addr_pop"
                :multi="true"
                @input="popupCallback"
                />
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
    name: 'SpsAgvAddrForm',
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
          add: "/sps/spsAgvAddr/add",
          edit: "/sps/spsAgvAddr/edit",
          queryById: "/sps/spsAgvAddr/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_SPS_MODULES_SPSAGVADDRFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\sps\modules\SpsAgvAddrForm.vue').then((res) => {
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
      popupCallback(value,row){
         this.model = Object.assign(this.model, row);
      },
    }
  }
</script>