<template>
  <a-card>
    {{ $t('装袋') }}
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction, postAction ,getOperateList } from '@/api/manage'

export default {
  name: 'BusiBagging',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
   
  },
  data() {
    return {
      description: '装袋页面',
    }
  },
 
  methods: {
   
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
