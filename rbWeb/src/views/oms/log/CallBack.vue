<template>
  <div class="body_T">
    <h1 data-content="Shipporo">Shipporo</h1>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { postAction } from '@/api/manage'

// 路由相关
const route = useRoute()
const router = useRouter()

// 响应式数据
const code = ref('')

// 获取token方法
const getToken = () => {
  const ebayAccountInformation = window.localStorage.getItem('setEbayAccountInformation')
  if (!ebayAccountInformation) return
  console.log(ebayAccountInformation)
  const appId = JSON.parse(ebayAccountInformation).appid
  postAction('/jeeoms/amazon/getToken', { code: code.value, appId }).then(res => {
    if (res.success) {
      message.success('操作成功')
    } else {
      message.warning('操作失败，原因：' + res.message)
    }
    router.replace('/oms/log/OmsOrderdownloadLogList')
  })
}

// 生命周期
onMounted(() => {
  code.value = route.query.code
  getToken()
})
</script>

<style scoped>
.body_T {
 min-height: 100%;
}
h1 {
 position: absolute;
 top: 50%;
 left: 50%;
 transform: translate(-50%, -50%);
 color: hsla(0,0%,100%,.3);
 font: 900 800% Baskerville, 'Palatino Linotype', Palatino, serif;
}

@keyframes loading {
 from { max-width: 0; }
}
h1:before {
 content: attr(data-content);
 position: absolute;
 overflow: hidden;
 max-width: 5em;
 color: #2194FF;
 animation: loading 10s linear;
}
</style>
