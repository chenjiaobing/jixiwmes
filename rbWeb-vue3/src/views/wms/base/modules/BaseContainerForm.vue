<template>
   <a-spin :spinning="confirmLoading">
     <j-form-container :disabled="formDisabled">
       <!-- 主表单区域 -->
       <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
         <a-row>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('所有者代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ownerNo">
              <!-- <j-search-select-tag v-model="model.ownerNo" dict="base_supply,supply_no,supply_zh_name" :placeholder="请选择所有者代码"/> -->
              <j-popup
                v-model="model.ownerNo"
                field="ownerNo"
                org-fields="supply_no,supply_zh_name"
                dest-fields="ownerNo,ownerName"
                code="base_supply"
                :multi="false"
                @input="popupCallback"
                :placeholder="$t('请选择')"
                />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('所有者名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ownerName">
              <a-input v-model="model.ownerName" :placeholder="$t('请输入所有者名称')" disabled></a-input>
              <!-- <j-search-select-tag v-model="model.containerType" dict="base_supply,supply_no,supply_zh_name" :placeholder="$t('请选择所有者名称')"/> -->
            </a-form-model-item>
          </a-col>
            <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('盛具类别')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerLb">
              <j-dict-select-tag v-model="model.containerLb" dictCode="container_lb" :placeholder="$t('请选择盛具类别')" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('盛具名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerType">

                 <a-input v-model="model.containerType" :placeholder="$t('请输入盛具名称')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('长(cm)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="longs">
              <a-input-number v-model="model.longs" :placeholder="$t('请输入长(cm)')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('宽(cm)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="widths">
              <a-input-number v-model="model.widths" :placeholder="$t('请输入宽(cm)')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('高(cm)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="heighs">
              <a-input-number v-model="model.heighs" :placeholder="$t('请输入高(cm)')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('生命周期(月)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="useLimit">
              <a-input-number v-model="model.useLimit" :placeholder="$t('请输入生命周期(月)')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('容积(cm³)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="volume">
              <a-input v-model="model.volume" :placeholder="$t('请输入容积(cm³)')" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('容量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="capacity">
              <a-input v-model="model.capacity" :placeholder="$t('请输入容量')" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('自重(kg)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ownWeight">
              <a-input v-model="model.ownWeight" :placeholder="$t('请输入自重(kg)')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('自身体积(cm³)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ownVolume">
              <a-input v-model="model.ownVolume" :placeholder="$t('请输入自身体积(cm³)')" ></a-input>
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
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('库存上限')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="maxStock">
              <a-input v-model="model.maxStock" :placeholder="$t('请输入库存上限')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('库存下限')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="minStock">
              <a-input v-model="model.minStock" :placeholder="$t('请输入库存下限')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')" ></a-input>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
</template>
     </j-form-container>
      <!-- 子表单区域 -->
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane :tab="$t('盛具子表')" :key="refKeys[0]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[0]"
            :loading="baseContainerTypeTable.loading"
            :columns="baseContainerTypeTable.columns"
            :dataSource="baseContainerTypeTable.dataSource"
            :maxHeight="300"
            :disabled="formDisabled"
            :rowNumber="true"
            :rowSelection="true"
            :actionButton="true"/>
        </a-tab-pane>
      </a-tabs>
    </a-spin>
</template>

<script>

  import { FormTypes,getRefPromise,VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
  import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'BaseContainerForm',
    mixins: [JEditableTableModelMixin],
    components: {
    },
    data() {
      return {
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
        model:{
        },
        validatorRules: {
          ownerNo: [
              { required: true, message: '请输入所有者代码!'},
           ],
           ownerName: [
              { required: true, message: '请输入所有者名称!'},
           ],
           containerLb: [
              { required: true, message: '请选择盛具类别!'},
           ],
           containerType: [
              { required: true, message: '请输入盛具名称!'},
           ],
           longs: [
              { required: true, message: '请输入盛具长!'},
           ],
           widths: [
              { required: true, message: '请输入盛具宽!'},
           ],
           heighs: [
              { required: true, message: '请输入盛具高!'},
           ],
           useLimit: [
              { required: true, message: '请输入生命周期(月)!'},
           ],
           useLimit: [
              { required: true, message: '请输入生命周期(月)!'},
           ],
           volume: [
              { required: true, message: '请输入容积!'},
           ],
           capacity: [
              { required: true, message: '请输入容量!'},
           ],
           ownWeight: [
              { required: true, message: '请输入自重!'},
           ],
           ownVolume: [
              { required: true, message: '请输入自身体积!'},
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
        // 新增时子表默认添加几行空数据
        addDefaultRowNum: 1,
        refKeys: ['baseContainerType', ],
        tableKeys:['baseContainerType', ],
        activeKey: 'baseContainerType',
        // 盛具子表
        baseContainerTypeTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
              title: this.$t('盛具编码'),
              key: 'containerNo',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: this.$t('电子标签ID'),
              key: 'rfid',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: this.$t('是否有效'),
              key: 'isActive',
              type: FormTypes.select,
              dictCode:"is_select",
              width:"200px",
              placeholder: '请选择${title}',
              defaultValue:'',
            },
                        {
              title: this.$t('是否使用'),
              key: 'isUse',
              type: FormTypes.select,
              dictCode:"is_select",
              width:"200px",
              placeholder: '请选择${title}',
              defaultValue:'',
            },
            {
              title: this.$t('启用时间'),
              key: 'startDate',
              type: FormTypes.datetime,
              width:"200px",
              placeholder: '请选择${title}',
              defaultValue:'',
            },
            {
              title: this.$t('价格'),
              key: 'price',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: this.$t('定位ID'),
              key: 'gpsId',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: this.$t('备注'),
              key: 'remark',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
          ]
        },
        url: {
          add: "/base/baseContainer/add",
          edit: "/base/baseContainer/edit",
          baseContainerType: {
            list: '/base/baseContainer/queryBaseContainerTypeByMainId'
          },
        }
      }
    },
    props: {
      //表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      }
    },
    computed: {
      formDisabled() {
        return this.disabled
      },
    },
    created () {
    },
    methods: {
     addBefore() {
            this.baseContainerTypeTable.dataSource=[]
      },
      getAllTable() {
        let values = this.tableKeys.map(key => getRefPromise(this, key))
        return Promise.all(values)
      },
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
      //校验所有一对一子表表单
    validateSubForm(allValues) {
        return new Promise((resolve,reject)=>{
          Promise.all([
          ]).then(() => {
            resolve(allValues)
          }).catch(e => {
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

        return {
          ...main, // 展开
          baseContainerTypeList: allValues.tablesValue[0].values,
        }
      },
      validateError(msg) {
        this.$message.error(msg)
      },
     close() {
        this.visible = false
        this.$emit('close')
        this.$refs.form.clearValidate();
      },
      materialCodeChange(storeType) {
        this.param1 = {
          stor_type_no : " and goods_stor_type_no = '" + storeType + "' "
        }
      },
      popupCallback(value,row) {
        if(row.storeType) {
          this.materialCodeChange(row.storeType)
        }
        this.model = Object.assign(this.model, row);
     },

    }
  }
</script>

<style scoped>
</style>
