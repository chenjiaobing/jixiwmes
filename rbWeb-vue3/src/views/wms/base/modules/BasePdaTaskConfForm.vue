<template>
   <a-spin :spinning="confirmLoading">
     <j-form-container :disabled="formDisabled">
       <!-- 主表单区域 -->
       <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
         <a-row>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('操作类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operType">
              <!-- <j-dict-select-tag v-model="model.operType" :placeholder="$t('请选择操作类型')"  dictCode="operation"  /> -->
              <a-input v-model="model.operType" :placeholder="$t('请输入类型')" > </a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operName">
              <a-input v-model="model.operName" :placeholder="$t('请输入名称')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="remark">
              <a-textarea v-model="model.remark" rows="1" :placeholder="$t('请输入备注')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('SQL')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="querySql">
              <a-textarea v-model="model.querySql" rows="1" :placeholder="$t('请输入SQL')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('参数1')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="query01">
              <a-textarea v-model="model.query01" rows="1" :placeholder="$t('请输入参数1')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('参数2')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="query02">
              <a-textarea v-model="model.query02" rows="1" :placeholder="$t('请输入参数2')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('参数3')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="query03">
              <a-textarea v-model="model.query03" rows="1" :placeholder="$t('请输入参数3')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('参数4')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="query04">
              <a-textarea v-model="model.query04" rows="1" :placeholder="$t('请输入参数4')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('参数5')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="query05">
              <a-textarea v-model="model.query05" rows="1" :placeholder="$t('请输入参数5')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('参数6')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="query06">
              <a-textarea v-model="model.query06" rows="1" :placeholder="$t('请输入参数6')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('参数7')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="query07">
              <a-textarea v-model="model.query07" rows="1" :placeholder="$t('请输入参数7')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('参数8')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="query08">
              <a-textarea v-model="model.query08" rows="1" :placeholder="$t('请输入参数8')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('参数9')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="query09">
              <a-textarea v-model="model.query09" rows="1" :placeholder="$t('请输入参数9')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('参数10')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="query10">
              <a-textarea v-model="model.query10" rows="1" :placeholder="$t('请输入参数10')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('末尾sql')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="lastSql">
              <a-textarea v-model="model.lastSql" rows="1" :placeholder="$t('末尾sql')" />
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
</template>
     </j-form-container>
      <!-- 子表单区域 -->
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane :tab="$t('任务配置表子')" :key="refKeys[0]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[0]"
            :loading="basePdaTaskConfSonTable.loading"
            :columns="basePdaTaskConfSonTable.columns"
            :dataSource="basePdaTaskConfSonTable.dataSource"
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
    name: 'BasePdaTaskConfForm',
    mixins: [JEditableTableModelMixin],
    components: {
    },
    data() {
      return {
        labelCol: {
          xs: { span: 24 },
          sm: { span: 8 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 14 },
        },
        labelCol2: {
          xs: { span: 24 },
          sm: { span: 4 },
        },
        wrapperCol2: {
          xs: { span: 24 },
          sm: { span: 19 },
        },
        model:{
        },
        validatorRules: {
          operType: [
              { required: true, message: '请选择操作类型!'},
           ],
           operName: [
              { required: true, message: '请输入名称!'},
           ],
        },
        // 新增时子表默认添加几行空数据
        addDefaultRowNum: 1,
        refKeys: ['basePdaTaskConfSon', ],
        tableKeys:['basePdaTaskConfSon', ],
        activeKey: 'basePdaTaskConfSon',
        // 任务配置表子
        basePdaTaskConfSonTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
              title: this.$t('操作类型'),
              key: 'operType',
              type: FormTypes.input,
              // type: FormTypes.select,
              width:"200px",
              dictCode:"operation",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('名称'),
              key: 'operName',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('备注'),
              key: 'remark',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('SQL'),
              key: 'querySql',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('参数1'),
              key: 'query01',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('参数2'),
              key: 'query02',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('参数3'),
              key: 'query03',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('参数4'),
              key: 'query04',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('参数5'),
              key: 'query05',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('参数6'),
              key: 'query06',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('参数7'),
              key: 'query07',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('参数8'),
              key: 'query08',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('参数9'),
              key: 'query09',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('参数10'),
              key: 'query10',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('末尾sql'),
              key: 'lastSql',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
          ]
        },
        url: {
          add: "/base/basePdaTaskConf/add",
          edit: "/base/basePdaTaskConf/edit",
          basePdaTaskConfSon: {
            list: '/base/basePdaTaskConf/queryBasePdaTaskConfSonByMainId'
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
            this.basePdaTaskConfSonTable.dataSource=[]
      },
      getAllTable() {
        let values = this.tableKeys.map(key => getRefPromise(this, key))
        return Promise.all(values)
      },
      /** 调用完edit()方法之后会自动调用此方法 */
      editAfter() {
        this.$nextTick(() => {
        })
        // 加载子表数据
        if (this.model.id) {
          let params = { id: this.model.id }
          this.requestSubTableData(this.url.basePdaTaskConfSon.list, params, this.basePdaTaskConfSonTable)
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
          basePdaTaskConfSonList: allValues.tablesValue[0].values,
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

    }
  }
</script>

<style scoped>
</style>
