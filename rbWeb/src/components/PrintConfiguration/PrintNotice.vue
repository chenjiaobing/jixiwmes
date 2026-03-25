<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    @cancel="close">
    <a-row :gutter="8">
      <a-col :span="20">
        <div class="printBody" id="printPutIn2" style="padding: 10px">
          <h1
            v-for="item in TabTitle"
            :key="item.id"
            :class="['Dialog', 'p_' + item.id]"
            style="margin-top: 50px"
            :style="item.vueStyle"
          >
            {{ item.title }}
          </h1>

          <div class="print_p" style="margin: 10px 0">
            <p
              :class="['Dialog', 'p_' + item.id]"
              :style="item.vueStyle"
              v-for="item in TabMainCon"
              :key="item.id"
            >
              {{ item.title }}：{{ item.printKey }}
            </p>
          </div>

          <table border="1" id="printPutIn" style="margin: 0 auto; width: 100%">
            <tr>
              <th
                :class="['Dialog', 'p_' + item.id]"
                :style="item.vueStyle"
                v-for="item in TabHea"
                :key="item.id"
                @mousedown.stop="mouseDown"
              >
                {{ item.title }}
              </th>
            </tr>
            <tr @mousedown.stop="mouseDown2">
              <td :class="['Dialog', 'p_' + item.id]" :style="item.vueStyle" v-for="item in TabCon" :key="item.id">
                {{ item.printKey }}
              </td>
            </tr>
          </table>

          <div class="printBody_p" style="margin: 10px 0">
            <p :class="['Dialog', 'p_' + item.id]" :style="item.vueStyle" v-for="item in TabFoo" :key="item.id">
              {{ item.title }}：{{ item.printKey }}
            </p>
          </div>

          <!-- v-if="item.bqUse == 'qrCode'" -->
          <div :class="['print_code', 'Dialog', 'p_' + item.id]" v-for="item in qrCode" :key="item.id" v-drag>
            <vue-qr
              :text="item.printKey"
              :style="item.vueStyle"
              :size="120"
              :margin="0"
              ondragstart="return false;"
            ></vue-qr>
          </div>
        </div>
      </a-col>

      <a-col :span="4">
        <div class="action">
          <p>
            {{ $t('字体大小') }}：
            <a-input v-model="styleObj.fontSize"></a-input>
          </p>
          <p>
            {{ $t('字体行高') }}：
            <a-input v-model="styleObj.lineHeight"></a-input>
          </p>
          <p>
            {{ $t('字体加粗') }}：
            <a-input v-model="styleObj.fontWeight"></a-input>
          </p>
          <p>
            {{ $t('宽度') }}：
            <a-input v-model="styleObj.width"></a-input>
          </p>
          <p>
            {{ $t('高度') }}：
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
    <template #footer>
      <a-button @click="close">{{ $t('取消') }}</a-button>
      <a-button type="primary" v-print="'#printPutIn2'">{{ $t('预览') }}</a-button>
      <a-button type="primary" @click="handleOk">{{ $t('保存') }}</a-button>
    </template>
  </j-modal>
</template>

<script>
import { getAction, putAction } from '@/api/manage'
import $ from 'jquery'
export default {
  data() {
    return {
      title: this.$t('打印模板'),
      width: 1200,
      visible: false,
      styleObj: {},
      html2: '',
      model: {},
      onShfit: false,
      domList: [],
      pitchOn: [],
      TabMainCon: [],
      TabHea: [],
      TabCon: [],
      TabFoo: [],
      TabTitle: [],
      qrCode: []
    }
  },
  watch: {
    pitchOn: {
      handler: function (n, y) {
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
      handler: function (n, y) {
        this.pitchOn.map((v, i) => {
          const top = $(v).css('top')
          $(v).css({ ...n, top })
        })
      },
      deep: true // 开启深度监控
    }
  },

  directives: {
    drag: function (el) {
      const dragBox = el
      dragBox.onmousedown = (e) => {
        const disX = e.clientX - dragBox.offsetLeft
        const disY = e.clientY - dragBox.offsetTop
        console.log(151, disX, disY)
        document.onmousemove = (e) => {
          const left = e.clientX - disX
          const top = e.clientY - disY
          dragBox.style.left = left + 'px'
          dragBox.style.top = top + 'px'
          console.log(157, (dragBox.style.left = left + 'px'), (dragBox.style.top = top + 'px'))
        }
        document.onmouseup = (e) => {
          document.onmousemove = null
          document.onmouseup = null
        }
      }
    }
  },

  created() {},

  mounted() {
    this.watchKeyEvent()
    const that = this
    $(document).on('click', '.Dialog', function (e) {
      that.clickPrintBody(e, this)
    })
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
      document.onkeydown = (e) => {
        setKeyStatus(e.keyCode, true)
      }
      document.onkeyup = (e) => {
        setKeyStatus(e.keyCode, false)
      }
    },
    clickPrintBody(e, that) {
      if (e.target === $(that)[0]) {
        const str = $(that).attr('class')
        const i = str.indexOf('p_')
        const len = str.substring(i + 2, str.length)
        if (this.onShfit) {
          const index = this.pitchOn.indexOf('.p_' + len)
          if (index == -1) {
            this.pitchOn.push('.p_' + len)
          }
        } else {
          this.pitchOn = []
          this.pitchOn.push('.p_' + len)
        }
        this.domList.map((item, index) => {
          const cla = '.p_' + item.id
          $(cla).css('background', '#fff')
          this.pitchOn.map((v, i) => {
            $(v).css('background', '#ececec')
          })
        })
      }
    },
    mouseDown(event) {
      const screenX = event.screenX
      const screenY = event.screenY
      const width = $(event.path[0]).width()
      const height = $(event.path[0]).height()
      document.onmousemove = (e) => {
        const width2 = width - (screenX - e.screenX)
        const height2 = height - (screenY - e.screenY)
        $(event.path[0]).width(width2)
        $(event.path[0]).height(height2)
      }
      document.onmouseup = (e) => {
        document.onmousemove = null
        document.onmouseup = null
      }
    },
    mouseDown2(event) {
      const screenY = event.screenY
      const height = $(event.path[0]).height()
      document.onmousemove = (e) => {
        const height2 = height - (screenY - e.screenY)
        $(event.path[0]).height(height2)
      }
      document.onmouseup = (e) => {
        document.onmousemove = null
        document.onmouseup = null
      }
    },
    mouseUp() {
      document.removeEventListener('mousemove', this.mouseMove)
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
    getdate() {
      getAction('/print/printTemp/queryPrintTempDetailByMainId', { id: this.model.id }).then((res) => {
        res.result.map((item, index) => {
          if (item.bqUse == 'TabMainCon') {
            //  主表详情
            this.TabMainCon.push(item)
          } else if (item.bqUse == 'TabHea') {
            //  表头
            this.TabHea.push(item)
          } else if (item.bqUse == 'TabCon') {
            //  表内容
            this.TabCon.push(item)
          } else if (item.bqUse == 'TabFoo') {
            //  页脚
            this.TabFoo.push(item)
          } else if (item.bqUse == 'TabTitle') {
            //  标题
            this.TabTitle.push(item)
          } else if (item.bqUse == 'qrCode') {
            //  二维码
            this.qrCode.push(item)
          }
        })
        this.domList = res.result
        console.log(this.domList)
      })
    },
    open(e) {
      this.visible = true
      this.model = e
      this.getdate()
    },

    close() {
      this.visible = false
      this.styleObj = {}
      this.html2 = ''
      this.model = {}
      this.domList = []
      this.pitchOn = []
      this.TabMainCon = []
      this.TabHea = []
      this.TabCon = []
      this.TabFoo = []
      this.TabTitle = []
      this.qrCode = []
      this.mouseUp()
    },
    handleOk() {
      const printTempDetailList = []
      this.domList.map((item, index) => {
        const cla = '.p_' + item.id
        const sty = $(cla).attr('style')
        console.log(sty)
        printTempDetailList.push({
          ...item,
          vueStyle: sty
        })
      })
      const prom = { ...this.model, printTempDetailList }
      putAction('/print/printTemp/edit', prom).then(res => {
        this.close()
      })
    }
  }
}
</script>

<style scoped lang="less">
@import '~@assets/less/common.less';
.But {
  height: 70px;
  .printPutInBut {
    float: right;
  }
}
.printBody {
  width: 800px;
  margin: 0 auto;
  color: #000;
  position: relative;
  // background-color: #ececec;
  -moz-user-select: none; /*火狐*/
  -webkit-user-select: none; /*webkit浏览器*/
  -ms-user-select: none; /*IE10*/
  -khtml-user-select: none; /*早期浏览器*/
  user-select: none;
  // padding-top: 20px;
  h1,
  h2 {
    text-align: center;
  }
  tr {
    height: 25.05pt;
    th {
      text-align: center;
    }
    td {
      max-width: 100px;
      text-align: center;
    }
  }
  .print_p {
    position: relative;
    width: 100%;
    height: auto;
    p {
      // position: absolute;
      display: inline-block;
      width: 50%;
      margin: 3px 0;
    }

    // .pDrag1 {
    //     position: absolute;
    //     // background-color: red;
    // }
  }
  .printBody_p {
    width: 100%;
    height: auto;
    p {
      display: inline-block;
      width: 33.3333%;
      margin: 3px 0;
    }
  }
  .pist {
    position: absolute;
    top: 0px;
    right: 0;
  }

  .print_code {
    position: absolute;
    top: 50px;
    right: 50px;
  }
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
</style>
