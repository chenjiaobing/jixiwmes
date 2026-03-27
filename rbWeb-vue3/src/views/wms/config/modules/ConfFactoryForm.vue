<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="24">
            <a-form-model-item
              :label="$t('工厂编号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="factoryNo"
            >
              <a-input v-model="model.factoryNo " :placeholder="$t('请输入工厂编号')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item
              :label="$t('工厂名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="factoryName"
            >
              <a-input v-model="model.factoryName" :placeholder="$t('请输入工厂名称')"></a-input>
            </a-form-model-item>
          </a-col>

          <a-col :span="24">
            <a-form-model-item
              :label="$t('工厂日历')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="factoryCal"
            >
              <a-input v-model="model.factoryCal" :placeholder="$t('请输入工厂日历')"></a-input>
              <!-- <a-calendar  v-model="model.factoryCal" :placeholder="$t('请输入工厂日历')"></a-calendar> -->
              <!-- <Calendar
                   @select="select"
                   :fullscreen="false"
                 >
              </Calendar>-->
            </a-form-model-item>
          </a-col>

          <a-col :span="24">
            <a-form-model-item
              :label="$t('工厂地址')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="factoryAddr"
            >
              <a-input v-model="model.factoryAddr" :placeholder="$t('请输入工厂地址')"></a-input>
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
// import Calendar from '@/components/calendar/calendar.vue'
import { duplicateCheck } from '@api/api'

export default {
  name: 'ConfFactoryForm',
  components: {
    // Calendar
  },
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false
    }
  },
  data() {
    return {
      model: {},
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      confirmLoading: false,
      validatorRules: {
        factoryNo: [
          { required: true, message: '请输入工厂编号!' },
          {
            validator: (rule, value, callback) =>
              validateDuplicateValue('conf_factory', 'factory_no', value, this.model.id, callback)
          }
        ]
      },
      url: {
        add: '/wmsConfig/confFactory/add',
        edit: '/wmsConfig/confFactory/edit',
        queryById: '/wmsConfig/confFactory/queryById'
      }
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    }
  },
  created() {
    //备份model原始值
    this.modelDefault = JSON.parse(JSON.stringify(this.model))
  },
  methods: {
    add() {
      this.edit(this.modelDefault)
    },
    edit(record) {
      this.model = Object.assign({}, record)
      this.visible = true
    },
    submitForm() {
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
          httpAction(httpurl, this.model, method)
            .then(res => {
              if (res.success) {
                that.$message.success(res.message)
                that.$emit('ok')
              } else {
                that.$message.warning(res.message)
              }
            })
            .finally(() => {
              that.confirmLoading = false
            })
        }
      })
    },
    select() {
      console.log('我被选择了')
    },
    validate1(rule, value, callback) {
      var params = {
        tableName: 'CONF_FACTORY',
        fieldName: 'FACTORY_NO',
        fieldVal: value,
        dataId: this.id
      }
      duplicateCheck(params).then(res => {
        if (res.success) {
          callback()
        } else {
          callback('工厂已存在!')
        }
      })
    }
  }
}
</script>
