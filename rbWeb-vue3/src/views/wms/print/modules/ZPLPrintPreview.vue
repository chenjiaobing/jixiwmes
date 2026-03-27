﻿<template>
    <j-modal
      :maskClosable="false"
      :title="title"
      :width="width"
      :visible="visible"
      switchFullscreen
      @ok="handleOk"
      :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
      @cancel="handleCancel">
        <iframe v-if="URL" id="frame" :src="URL" onload="setHeight(this)" style="width: 100%;border: 0px;margin:0;"></iframe>
   </j-modal>
</template>
  
  <script>
    
    export default {
      name: 'PrintTempModal',
      data() {
        return {
          title:'打印预览',
          width:1080,
          visible: false,
          disableSubmit: false,
          previewImage:"",
          zplCode:"",
          URL:""
        }
      },
      methods:{
        async preview() {
            // try {
            //     const imageBuffer = await render(e);
            //     console.log(imageBuffer)
            //     this.previewImage = URL.createObjectURL(new Blob([imageBuffer], { type: 'image/png' }));
            // } catch (error) {
            //     console.error(error);
            // }
        },
        show (e) {
          this.visible=true
          this.URL = "https://api.labelary.com/v1/printers/8dpmm/labels/4x6/0/" + e
          window.open(this.URL)
          // this.preview(e)
        },
        close () {
          this.$emit('close');
          this.visible = false;
        },
        handleOk () {
          this.close();
        },
        handleCancel () {
          this.close()
        }
      }
    } 
  </script>
  
  <style scoped>

  </style>
