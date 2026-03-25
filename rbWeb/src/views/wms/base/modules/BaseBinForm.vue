<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,wh_no" :placeholder="$t('请选择仓库')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('存储类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsStorTypeNo">
              <j-popup
                v-model="model.goodsStorTypeNo"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="goodsStorTypeNo"
                field="goodsStorTypeNo"/>
              <j-search-select-tag v-model="model.goodsStorTypeNo" dict="conf_stor_type,stor_type_name,stor_type_no" :placeholder="$t('请选择存储类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('库位编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binNo">
              <a-input v-model="model.binNo" :placeholder="$t('请输入库位编码')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('库位条码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binBarCode">
              <a-input v-model="model.binBarCode" :placeholder="$t('请输入库位条码')" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('库位类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binType">
              <j-search-select-tag v-model="model.binType" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" :placeholder="$t('请选择库位类型')"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('库位属性')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binAttr">
              <j-dict-select-tag type="list" v-model="model.binAttr" dictCode="bin_attr" :placeholder="$t('请选择库位属性')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('产品属性')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="prodAttr">
              <j-dict-select-tag type="list" v-model="model.prodAttr" dictCode="prod_attr" :placeholder="$t('请选择产品属性')" />
            </a-form-model-item>
          </a-col> -->
          <!--          <a-col :span="span">-->
          <!--            <a-form-model-item :label="$t('最大重量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="maxWeight">-->
          <!--              <a-input v-model="model.maxWeight" :placeholder="$t('请输入最大重量')"  ></a-input>-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
          <a-col :span="span">
            <a-form-model-item :label="$t('最大存放托盘数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="maxTray">
              <a-input v-model="model.maxTray" :placeholder="$t('请输入最大存放托盘数量')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('长(cm)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="longs">
              <a-input-number v-model="model.longs" :placeholder="$t('请输入长')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('宽(cm)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="widths">
              <a-input-number v-model="model.widths" :placeholder="$t('请输入宽')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('高(cm)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="heighs">
              <a-input-number v-model="model.heighs" :placeholder="$t('请输入高')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('最大体积(cm³)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="maxVolume">
              <a-input v-model="model.maxVolume" :placeholder="$t('请输入最大体积(cm³)')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('停用')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stopUsing">
              <!-- <a-input-number v-model="model.stopUsing" :placeholder="$t('请输入停用')" style="width: 100%" /> -->
              <j-dict-select-tag type="radio" v-model="model.stopUsing" dictCode="is_select" :placeholder="$t('请选择是否停用')" />
            </a-form-model-item>
          </a-col>
          <!--          <a-col :span="span">-->
          <!--            <a-form-model-item :label="$t('动线')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="moveLine">-->
          <!--              <a-input v-model="model.moveLine" :placeholder="$t('请输入动线')"  ></a-input>-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
          <a-col :span="span">
            <a-form-model-item :label="$t('电子标签ID')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rfid">
              <a-input v-model="model.rfid" :placeholder="$t('请输入电子标签ID')" ></a-input>
            </a-form-model-item>
          </a-col>
          <!--          <a-col :span="span">-->
          <!--            <a-form-model-item :label="$t('最小批量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="minBatch">-->
          <!--              <a-input v-model="model.minBatch" :placeholder="$t('请输入最小批量')"  ></a-input>-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
          <!--          <a-col :span="span">-->
          <!--            <a-form-model-item :label="$t('最大批量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="maxBatch">-->
          <!--              <a-input v-model="model.maxBatch" :placeholder="$t('请输入最大批量')"  ></a-input>-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
          <!--          <a-col :span="span">-->
          <!--            <a-form-model-item :label="$t('入库口')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="grEntrance">-->
          <!--               <a-input v-model="model.grEntrance" :placeholder="$t('请输入入库口')"  ></a-input>-->
          <!--&lt;!&ndash;              <j-search-select-tag v-model="model.grEntrance" dict="conf_door,door_name,door_no" :placeholder="$t('请选择入库口')" />&ndash;&gt;-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
          <!--          <a-col :span="span">-->
          <!--            <a-form-model-item :label="$t('出库口')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giExit">-->
          <!--               <a-input v-model="model.giExit" :placeholder="$t('请输入出库口')"  ></a-input>-->
          <!-- &lt;!&ndash;   <j-search-select-tag v-model="model.giExit" dict="conf_door,door_name,door_no" :placeholder="$t('请选择出库口')" />&ndash;&gt;-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
          <a-col :span="span">
            <a-form-model-item :label="$t('仓位组别')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binGroup">
              <a-input v-model="model.binGroup" :placeholder="$t('请输入仓位组别')" ></a-input>
              <!-- <j-dict-select-tag type="list" v-model="model.binGroup" dictCode="bin_group" :placeholder="$t('请选择仓位组别')" /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('X坐标')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="axisX">
              <a-input v-model="model.axisX" :placeholder="$t('请输入X坐标')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('Y坐标')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="axisY">
              <a-input v-model="model.axisY" :placeholder="$t('请输入Y坐标')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('Z坐标')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="axisZ">
              <a-input v-model="model.axisZ" :placeholder="$t('请输入Z坐标')" ></a-input>
            </a-form-model-item>
          </a-col>
          <!--          <a-col :span="span">-->
          <!--            <a-form-model-item :label="$t('定位id')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gpsId">-->
          <!--              <a-input v-model="model.gpsId" :placeholder="$t('请输入定位id')"  ></a-input>-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
          <!--          <a-col :span="span">-->
          <!--            <a-form-model-item :label="$t('X0坐标')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="axisX0">-->
          <!--              <a-input v-model="model.axisX0" :placeholder="$t('请输入X0坐标')"  ></a-input>-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
          <!--          <a-col :span="span">-->
          <!--            <a-form-model-item :label="$t('Y0坐标')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="axisY0">-->
          <!--              <a-input v-model="model.axisY0" :placeholder="$t('请输入Y0坐标')"  ></a-input>-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
          <!--          <a-col :span="span">-->
          <!--            <a-form-model-item :label="$t('Z0坐标')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="axisZ0">-->
          <!--              <a-input v-model="model.axisZ0" :placeholder="$t('请输入Z0坐标')"  ></a-input>-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
          <!--           <a-col :span="span">-->
          <!--            <a-form-model-item :label="$t('X1坐标')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="axisX1">-->
          <!--              <a-input v-model="model.axisX1" :placeholder="$t('请输入X1坐标')"  ></a-input>-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
          <!--          <a-col :span="span">-->
          <!--            <a-form-model-item :label="$t('Y1坐标')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="axisY1">-->
          <!--              <a-input v-model="model.axisY1" :placeholder="$t('请输入Y1坐标')"  ></a-input>-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
          <!--          <a-col :span="span">-->
          <!--            <a-form-model-item :label="$t('Z1坐标')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="axisZ1">-->
          <!--              <a-input v-model="model.axisZ1" :placeholder="$t('请输入Z1坐标')"  ></a-input>-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>

  import { httpAction, getAction } from '@/api/manage'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'BaseBinForm',
    components: {
    },
    props: {
      // 表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      }
    },
    data () {
      return {
        model: {
         },
        labelCol: {
          xs: { span: 24 },
          sm: { span: 9 }
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 15 }
        },
        span: '8',
        confirmLoading: false,
        validatorRules: {
          whNo: [
              { required: true, message: '请选择仓库!' }
           ],
           goodsStorTypeNo: [
              { required: true, message: '请选择存储类型!' }
           ],
           binNo: [
              { required: true, message: '请输入库位编码!' }
            //  { validator: (rule, value, callback) => validateDuplicateValue('base_bin', 'bin_No', value, this.model.id, callback)},
           ],
           binBarCode: [
              { required: true, message: '请输入库位条码!' }
            //  { validator: (rule, value, callback) => validateDuplicateValue('base_bin', 'bin_Bar_Code', value, this.model.id, callback)},
           ],
           binType: [
              { required: true, message: '请选择库位类型!' }
           ],
           binAttr: [
              { required: true, message: '请输入库位属性!' }
           ],
            prodAttr: [
              { required: true, message: '请输入产品属性!' }
           ],
           maxWeight: [
              { required: true, message: '请输入最大重量!' }
           ],
           maxTray: [
              { required: true, message: '请输入最大托盘数!' }
           ],
           longs: [
              { required: true, message: '请输入长(cm)!' }
           ],
           widths: [
              { required: true, message: '请输入宽(cm)!' }
           ],
           heighs: [
              { required: true, message: '请输入高(cm)!' }
           ],
           maxVolume: [
              { required: true, message: '请输入最大体积!' }
           ],
           stopUsing: [
              { required: true, message: '请选择是否停用!' }
           ],
          //  moveLine: [
          //     { required: true, message: '请输入动线!'},
          //  ],
          //  rfid: [
          //     { required: true, message: '请输入电子标签ID!'},
          //    { validator: (rule, value, callback) => validateDuplicateValue('base_bin', 'rfid', value, this.model.id, callback)},

          //  ],
           minBatch: [
              { required: false, message: '请输入最小批量!' }
           ],
           maxBatch: [
              { required: false, message: '请输入最大批量!' }
           ],
           grEntrance: [
              { required: false, message: '请输入入库口!' }
           ],
           giExit: [
              { required: false, message: '请输入出库口!' }
           ],
           binGroup: [
              { required: false, message: '请输入仓位组别!' }
           ],
           axisX: [
              { required: false, message: '请输入X坐标!' }
           ],
           axisY: [
              { required: false, message: '请输入Y坐标!' }
           ],
           axisZ: [
              { required: false, message: '请输入Z坐标!' }
           ],
           axisZ: [
              { required: false, message: '请输入Z坐标!' }
           ],
           gpsId: [
              { required: false, message: '请输入定位id!' }
           ],
           axisX0: [
              { required: false, message: '请输入X0坐标!' }
           ],
           axisY0: [
              { required: false, message: '请输入Y0坐标!' }
           ],
           axisZ0: [
              { required: false, message: '请输入Z0坐标!' }
           ],
           axisX1: [
              { required: false, message: '请输入X1坐标!' }
           ],
           axisY1: [
              { required: false, message: '请输入Y1坐标!' }
           ],
           axisZ1: [
              { required: false, message: '请输入Z1坐标!' }
           ]
        },
        url: {
          add: '/base/baseBin/add',
          edit: '/base/baseBin/edit',
          queryById: '/base/baseBin/queryById'
        }
      }
    },
    computed: {
      formDisabled() {
        return this.disabled
      }
    },
    created () {
       // 备份model原始值
      this.modelDefault = JSON.parse(JSON.stringify(this.model))
    },
    methods: {
      add () {
        this.edit(this.modelDefault)
      },
      edit (record) {
        this.model = Object.assign({}, record)
        this.visible = true
      },
      submitForm () {
        const that = this
        // 触发表单验证
        this.$refs.form.validate(valid => {
          if (valid) {
            that.confirmLoading = true
            let httpurl = ''
            let method = ''
            if (!this.model.id) {
              httpurl += this.url.add
              method = 'post'
            } else {
              httpurl += this.url.edit
               method = 'put'
            }
            httpAction(httpurl, this.model, method).then((res) => {
              if (res.success) {
                that.$message.success(res.message)
                that.$emit('ok')
              } else {
                that.$message.warning(res.message)
              }
            }).finally(() => {
              that.confirmLoading = false
            })
          }
        })
      }
    }
  }
</script>
