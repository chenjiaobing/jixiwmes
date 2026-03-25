<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    @cancel="close"
  >
    <div class="print_body">
      <a-row :gutter="8">
        <a-col :span="18">
          <div class="item" style="page-break-before:always" id="print_item">
            <p
              :class="'p_'+item.id"
              v-drag
              v-for="(item) in domList"
              :key="item.id"
              :style="item.vueStyle"
              style="position: absolute;padding:5px;box-sizing: content-box;"
              @click="pClick(item,item.id)"
            >
              {{ item.bqUse == 'text'?item.title + ': ' + item.printKey:'' }}
              <vue-qr
                v-if="item.bqUse == 'qrCode'"
                :text="item.printKey"
                style="height:100%;width:100%;"
                :size="120"
                :margin="0"
                ondragstart="return false;"
              ></vue-qr>
            </p>
          </div>
        </a-col>
        <a-col :span="6">
          <div class="action">
            <p>
              字体大小：
              <a-input v-model="styleObj.fontSize"></a-input>
            </p>
            <p>
              字体行高：
              <a-input v-model="styleObj.lineHeight"></a-input>
            </p>
            <p>
              字体加粗：
              <a-input v-model="styleObj.fontWeight"></a-input>
            </p>
            <p>
              宽度：
              <a-input v-model="styleObj.width"></a-input>
            </p>
            <p>
              高度：
              <a-input v-model="styleObj.height"></a-input>
            </p>
            <p>
              left：
              <a-input v-model="styleObj.left"></a-input>
            </p>
            <p>
              top:
              <a-input v-model="styleObj.top"></a-input>
            </p>
          </div>
        </a-col>
      </a-row>
    </div>
    <template #footer>
      <a-button @click="close">取消</a-button>
      <a-button type="primary" v-print="'#print_item'">预览</a-button>
      <a-button type="primary" @click="handleOk">保存</a-button>
    </template>
  </j-modal>
</template>

<script>
import Vue from 'vue'
import $ from 'jquery'
import { getAction, putAction } from '@/api/manage'
export default {
  name: 'PrintLable',
  data() {
    return {
      title: '打印模板',
      width: 1200,
      visible: false,
      styleObj: {},
      html2: '',
      model: {},
      domList: [],
      pitchOn: []
    }
  },
  watch: {
    pitchOn: {
      handler: function(n, y) {
        const cla = n[0]
        this.styleObj = {
          fontSize: $(cla).css('font-size'),
          lineHeight: $(cla).css('line-height'),
          fontWeight: $(cla).css('font-weight'),
          textAlign: $(cla).css('text-align'),
          width: $(cla).css('width'),
          height: $(cla).css('height'),
          left: $(cla).css('left'),
          top: $(cla).css('top')
        }
      },
      deep: true // 开启深度监控
    },
    styleObj: {
      handler: function(n, y) {
        this.pitchOn.map((v, i) => {
          const top = $(v).css('top')
          $(v).css({ ...n, top })
        })
      },
      deep: true // 开启深度监控
    }
  },
  // components: {
  //   'print-dom': {
  //     props: ['html'],
  //     render(h) {
  //       const com = Vue.extend({
  //         template: this.html
  //       })
  //       return h(com, {})
  //     }
  //   }
  // },
  directives: {
    drag: function(el) {
      const dragBox = el
      dragBox.onmousedown = e => {
        const disX = e.clientX - dragBox.offsetLeft
        const disY = e.clientY - dragBox.offsetTop
        document.onmousemove = e => {
          const left = e.clientX - disX
          const top = e.clientY - disY
          dragBox.style.left = left + 'px'
          dragBox.style.top = top + 'px'
        }
        document.onmouseup = e => {
          document.onmousemove = null
          document.onmouseup = null
        }
      }
    }
  },
  created() {},
  mounted() {
    this.watchKeyEvent()
  },
  methods: {
    watchKeyEvent() {
      const setKeyStatus = (keyCode, status) => {
        switch (keyCode) {
          case 16:
            if (this.onShfit === status) return
            this.onShfit = status
            break
        }
      }
      document.onkeydown = e => {
        setKeyStatus(e.keyCode, true)
      }
      document.onkeyup = e => {
        setKeyStatus(e.keyCode, false)
      }
    },
    pClick(item, id) {
      if (this.onShfit) {
        const index = this.pitchOn.indexOf('.p_' + item.id)
        if (index > -1) {
          this.pitchOn.splice(index, 1, '.p_' + item.id)
        } else {
          this.pitchOn.push('.p_' + id)
        }
      } else {
        this.pitchOn = []
        this.pitchOn.push('.p_' + id)
      }
      this.domList.map((item, index) => {
        const cla = '.p_' + item.id
        $(cla).css('background', '#ececec')
        this.pitchOn.map((v, i) => {
          $(v).css('background', '#fff')
        })
      })
    },
  open(e) {
      this.visible = true
      this.model = e
      this.getdate()
    },
    getdate() {
      getAction('/print/printTemp/queryPrintTempDetailByMainId', { id: this.model.id }).then(res => {
        this.domList = res.result
      })
    },
    close() {
      this.visible = false
      this.visible = false
      this.styleObj = {}
      this.html2 = ''
      this.model = {}
      this.domList = []
      this.pitchOn = []
    },
    handleOk() {
      const printTempDetailList = []
      this.domList.map((item, index) => {
        const cla = '.p_' + item.id
        const sty = $(cla).attr('style')
        printTempDetailList.push({
          ...item,
          vueStyle: sty
        })
      })
      const prom = { ...this.model, printTempDetailList }
      putAction('/print/printTemp/edit', prom).then(res => {
        this.close()
        console.log(res)
      })
    }
  }
}
</script>
<style scoped lang='less'>
.print_body {
  background-color: #ececec;
  padding: 5px;
  .item {
    background: #00ff00;
    -moz-user-select: none; /*火狐*/
    -webkit-user-select: none; /*webkit浏览器*/
    -ms-user-select: none; /*IE10*/
    -khtml-user-select: none; /*早期浏览器*/
    user-select: none;
    position: relative;
    p {
      position: absolute;

    }
  }
  p {
    padding: 0;
    margin: 0;
  }
  .action {
    display: flex;
    flex-wrap: wrap;
    p {
      margin-bottom: 5px;
    }
    input {
      width: 50%;
    }
  }
}
</style>
