<template>
  <j-modal :title="$t('推送SAP')" width="500px" :visible="visible" @cancel="conceal" @ok="handleOk">
    <div>
      <a-form>
        <a-form-item :label="$t('ruleno')" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag
            type="list"
            v-model="ruleno"
            style="width: 200px; height: 30px"
            dictCode="ruleno"
            placeholder="请选择"
          />
        </a-form-item>
      </a-form>
    </div>
  </j-modal>
</template>

<script>
import { getAction } from '@/api/manage'
// 检验单，包装领料单
export default {
  name: 'HisListPush',

  props: {},
  data() {
    return {
      visible: false,
      ruleno: '',
      labelCol: {
        xs: { span: 24 },
        sm: { span: 6 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      linkNo: ''
    }
  },
  methods: {
    handleOk() {
      let params = {}
      const pushUrl = '/push/lwPushItem/migo'
      params = {
        linkno: this.linkNo,
        ruleno: this.ruleno
      }
      console.log(params, 'params')
      getAction(pushUrl, params).then((res) => {
        if (res.code === 200) {
          this.$message.success(res.message)
          this.visible = false
        } else {
          this.$message.error(res.message)
        }
      })
    },
    onShow(e) {
      console.log(e, '----')
      this.visible = true
      this.linkNo = e.linkNo
      console.log(this.linkNo, 'ooooo')
      // if (e.param) {
      //   this.type = e.param.type
      //   this.getdata(e)
      // } else {
      //   this.data = e
      // }
    },
    conceal() {
      this.visible = false
      // this.data = []
      // this.bqNum = 1
    }
  }
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';
</style>
