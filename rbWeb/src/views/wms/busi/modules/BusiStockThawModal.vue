<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    :confirmLoading="confirmLoading"
    switchFullscreen
    @ok="handleOk"
    okText="解冻"
    @cancel="handleCancel"
    cancelText="取消">

    <a-form-model-item :label="$t('解冻原因')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jdDesc">
      <a-input v-model="jdDesc" :placeholder="$t('请输入解冻原因')" ></a-input>
    </a-form-model-item>
    <a-form-model-item :label="$t('解冻备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jdRemark">
      <a-input v-model="jdRemark" :placeholder="$t('请输入解冻备注')" ></a-input>
    </a-form-model-item>
  </j-modal>
</template>

<script>

import pick from 'lodash.pick'
import { validateDuplicateValue } from '@/utils/util'
import JDate from '@/components/jeecg/JDate'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction, postAction } from '@/api/manage'

export default {
  name: 'ReconciledRecordModal',
  components: {
    JDate,
    JeecgListMixin
  },
  props: {
    mainId: {
      required: false,
      default: ''
    }
  },
  data () {
    return {
      form: this.$form.createForm(this),
      title: '操作',
      width: 480,
      visible: false,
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
      url: {
        stockThaw: '/busi/busiStockFreeze/stockThaw'
      },
      isPenalty: '否',
      selectedMainId: '',
      jdDesc: '',
      jdRemark: '',
      ids: ''
    }
  },
  created () {
  },
  methods: {
    add (ids) {
      this.visible = true
      console.log(ids, '选中的id')
      this.ids = ids.join(',')
    },
    close () {
      this.$emit('close')
      this.visible = false
      this.jdDesc = ''
      this.jdRemark = ''
    },
    handleOk () {
      const that = this

      const param = {
        jdDesc: this.jdDesc,
        jdRemark: this.jdRemark,
        id: this.ids
      }

      this.$confirm({
        title: this.$t('提示'),
        content: this.$t('确认解冻库存？'),
        onOk() {
            postAction(that.url.stockThaw, param).then(res => {
              if (res.success) {
                that.$message.success(res.message)
                that.close()
              } else {
                that.$message.error(res.message)
              }
            })
        },
        onCancel() {
        }
      })
    },
    handleCancel () {
      this.close()
    }
  }
}
</script>
<style  lang="less" scoped>
.ant-card1{
  padding: 0;
}
.ant-alert1{
  color: rgba(0, 0, 0, 0.65);
  border-radius: 4px;
  width:1150px;
  padding: 4px 15px 4px 37px;
}
.ant-alert-info1 {
  border: 1px solid color(~`colorPalette("@{primary-color}", 3)`);
  background-color: color(~`colorPalette("@{primary-color}", 1)`);
}
::v-deep {
  .ant-card-body {
  //  background-color: red;
   padding: 20px 0;
  }
}
</style>
