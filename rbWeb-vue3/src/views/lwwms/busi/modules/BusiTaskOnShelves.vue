<template>
  <j-modal :title="$t('物料上架')" width="300px" :visible="visible" @cancel="conceal" @ok="handleOk">
    <div>
      <a-form>
        <a-form-item :label="$t('目标仓位')" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-model="tarStorage" />
        </a-form-item>
      </a-form>
    </div>
  </j-modal>
</template>

<script>
import { getAction } from '@/api/manage'
export default {
  name: 'BusiTaskOnShelves',
  props: {},
  data() {
    return {
      visible: false,
      labelCol: {
        xs: { span: 24 },
        sm: { span: 6 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 },
      },
      tarStorage: '',
      stackNos: ''
    }
  },
  methods: {
    handleOk() {
    	if (!this.tarStorage) {
      	this.$message.error('请输入目标仓位');
      	return;
    	}
      let params = {
        tarStorage: this.tarStorage,
        stackNos: this.stackNos
      }
      console.log(params, 'params');
      getAction('/busi/busiTaskIm/onShelves', params).then((res) => {
        if (res.code === 200) {
          this.$message.success(res.message)
          this.visible = false
        } else {
          this.$message.error(res.message)
        }
      })
    },
    onShow(obj) {
      console.log(obj, '----');
      this.visible = true
      this.stackNos = obj.stackNos
      console.log(this.stackNos, 'ooooo');
    },
    conceal() {
      this.visible = false
    },
  },
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';
</style>
