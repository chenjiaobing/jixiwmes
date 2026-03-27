<template>
  <a-card :bordered="false" :bodyStyle="bodyStyle" class="card">
    <!-- <iframe :src="`http://54.193.56.94:8080/pda/#/pages/index/index?[params]`" width="390px" height="844px" scrolling="auto" ref="newScreen" ></iframe> -->
    <!-- width="100%" 
    height="100%"  -->
    <div class="phone">
      <div class="phoneContent">
        <iframe
          ref="newScreen"
          @load="sendMessage"
          frameborder="0"
          :src="url"
          height="100%"
          id="ysOpenDevice"
          allowfullscreen
        />
      </div>
    </div>
    <!-- <img src="@/assets/phoneFrame2.png" class="phoneFrame" alt=""> -->
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { getAction, postAction, getOperateList } from '@/api/manage'

export default {
  name: 'BusiQualityTest',
  // mixins: [JeecgListMixin, mixinDevice],
  components: {},
  data() {
    return {
      // , "background-color": "yellow"
      description: '质检页面',
      bodyStyle: { height: '900px', 'text-align': 'center' },
      params: '',
      iframeWin: null,
      url: '',
    }
  },

  mounted() {
    this.GetDictItems('iframeAddress')
    this.iframeWin = this.$refs.newScreen.contentWindow
  },

  methods: {
    sendMessage() {
      this.iframeWin.postMessage({ params: 'open' }, '*')
    },
    GetDictItems(Code) {
      getAction('/sys/dict/getDictItems/' + Code).then((res) => {
        if (res.result.length > 0) {
          let baseUrl = res.result[0].text
           this.url = baseUrl + '/pda/#/pages/index/index'
        } else {
           this.url = ''
           this.$message.warning(this.$t('没有配置请求地址'))
        }
      })
    }
  },
}
</script>
<style lang="less" scoped>
@import '~@assets/less/common.less';
.card {
  position: relative;
}
.phone {
  height: 80%; // 546
  width: 360px; // 289  25%
  position: absolute;
  top: 0px;
  left: 50%;
  transform: translateX(-50%);
  background-image: url('../../../assets/phoneFrame2.png') !important;
  background-size: 100% 100%;
  background-repeat: no-repeat;
  .phoneContent {
    height: 100%; // 546
    width: 100%; // 289
    padding: 68px 21px 82px 17px;
    background: transparent;
    iframe {
      width: 100%;
      height: 100%;
      // margin-top: 50%;
      // margin-left: 50%;
      // transform: translate(-50%,-50%);
    }
  }
}
</style>
