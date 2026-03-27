<template>
  <div className="body_T">
    <h1 data-content="Shipporo">Shipporo</h1>
  </div>
</template>

<script>
import { getAction,postAction,getOperateList} from '@/api/manage'
export default {
  name:'CallBack',
  data() {
    return{
      code:''
    }
  },
  mounted() {
    this.code = this.$route.query.code
    this.getToken()
  },
  methods:{
    getToken() {
      let  ebayAccountInformation = window.localStorage.getItem('setEbayAccountInformation')
      if(!ebayAccountInformation) return;
      console.log(ebayAccountInformation);
      let appId = JSON.parse(ebayAccountInformation).appid
      postAction(`/jeeoms/amazon/getToken`,{code:this.code,appId}).then(res=>{
        if(res.success) {
          this.$message.success("操作成功")
        }else{
          this.$message.warning("操作失败，原因："+ res.message)
        }
        this.$router.replace('/oms/log/OmsOrderdownloadLogList')
      })
    },
  }
}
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
