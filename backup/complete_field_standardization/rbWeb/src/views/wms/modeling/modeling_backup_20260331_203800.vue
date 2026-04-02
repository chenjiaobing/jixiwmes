<template>
  <div class="app-wrap">
    <div class="label" v-show="onShowText" :style="{left:ShowTextStyle.left,top:ShowTextStyle.top}">
      <h2>{{Text}}</h2>
      <div class="label_body" v-show="ShowData.length != 0">
        <div class="label_herder">
          <p>名称</p>
          <p>SKU</p>
          <p>数量</p>
        </div>
        <div v-for="(item,index) in ShowData" :key="index" class="label_item">
          <p>{{item.materialName}}</p>
          <p>{{item.goodsID}}</p>
          <p>{{item.qty}}</p>
        </div>
      </div>
    </div>
    <div class="esc" v-show="subordinate">按ESC返回上级</div>
    <div class="app-wrap" ref="view"></div>
    <div v-if="loading" class="loadingboy">
      <div class="loading">
        <div>
          <span></span>
        </div>
        <div>
          <span></span>
        </div>
        <div>
          <span></span>
        </div>
      </div>
    </div>
  </div>
</template>
<script>
import * as THREE from 'three'
import $ from 'jquery'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls'
import TWEEN from '@tweenjs/tween.js'
import * as Stats from 'three/examples/js/libs/stats.min.js'
import CONFIG from './js/config'
import MODULES from './js/Modules'
import CONPOSER from './js/ThreeJs_Composer'
import DRAG from './js/ThreeJs_Drag'
import DAT from './js/dat.gui.min'

var stats, scene, camera, renderer, controls, light, composer, transformControls, options, RollTexture

import { getAction } from '@api/manage'
export default {
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      viewNode: null,
      animationId: null,
      onShowText: false,
      ShowTextStyle: {},
      ShowData: [],
      Text: '',
      cangku: '',
      ConfWhList: [],
      ConfStorTypeList: [],
      BaseBinList: [],
      GoodsList: [],
      loading: true,
      subordinate: false,
      floor: null
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_MODELING_MODELING')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\modeling\modeling.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.cangku = this.$route.query.cangku
  },
  mounted() {
    let that = this
    this.viewNode = this.$refs.view
    MODULES.initMat()
    Promise.all([
      that.getConfWhList(),
      that.getConfStorTypeList(),
      that.getBaseBinList(),
      that.getBusiStockList()
    ]).then(result => {
      that.loading = false
      that.ConfWhList = result[0]
      that.ConfStorTypeList = result[1]
      that.BaseBinList = result[2]
      that.GoodsList = result[3]
      that.initThreeScene()
      that.animation()
    })
  },
  methods: {
    //three场景初始化
    initThreeScene() {
      this.initScene() // 初始化场景
      this.initCamera() // 初始化相机
      this.initRenderer() // 初始化渲染器
      this.initLight() //初始化光源
      this.initControls() //初始化控制器
      this.createFloor(this.ConfWhList) //创建地板
      this.createStorType(this.ConfStorTypeList) // 创建库区
      // this.createShelf(this.BaseBinList) // 创建货架
      // this.createGoods() // 创建货物
      composer = new CONPOSER.ThreeJs_Composer(
        renderer,
        scene,
        camera,
        options,
        this.composerCallBack,
        this.MouseDblClick,
      ) // 添加事件
    },
    // 初始化场景
    initScene() {
      scene = new THREE.Scene()
    },
    // 初始化相机
    initCamera() {
      camera = new THREE.PerspectiveCamera(45, this.viewNode.clientWidth / this.viewNode.clientHeight, 1, 18000)
      camera.position.set(0, 3000, 3000)
    },
    // 初始化渲染器
    initRenderer() {
      renderer = new THREE.WebGLRenderer({ alpha: true })
      renderer.setSize(this.viewNode.clientWidth, this.viewNode.clientHeight)
      renderer.setClearColor(0x4682b4, 1.0)
      this.viewNode.appendChild(renderer.domElement)
    },
    // 初始化光源
    initLight() {
      var directionalLight = new THREE.DirectionalLight(0xffffff, 0.3) //模拟远处类似太阳的光源
      directionalLight.color.setHSL(0.1, 1, 0.95)
      directionalLight.position.set(0, 200, 0).normalize()
      scene.add(directionalLight)
      var ambient = new THREE.AmbientLight(0xffffff, 1) //AmbientLight,影响整个场景的光源
      ambient.position.set(0, 0, 0)
      scene.add(ambient)
    },
    initControls() {
      controls = new OrbitControls(camera, renderer.domElement)
      controls.enableDamping = true
      controls.dampingFactor = 0.5
      controls.minDistance = 200  // 视角最小距离
      controls.maxDistance = 20000 // 视角最远距离
      controls.maxPolarAngle = 45 // 最大角度
      controls.target = new THREE.Vector3(50, 50, 0)
    },
    //创建仓库地板面积
    createFloor(ConfWhList) {
      var loader = new THREE.TextureLoader()
      let that = this
      loader.load('/static/ThreeJs/images/floor.jpg', function(texture) {
        texture.wrapS = texture.wrapT = THREE.RepeatWrapping
        if (ConfWhList.Ax && ConfWhList.Ay) {
          texture.repeat.set(5, 5)
        } else {
          texture.repeat.set(10, 10)
        }
        var floorGeometry = new THREE.BoxGeometry(Number(ConfWhList.attr1), Number(ConfWhList.attr2), 1)
        var floorMaterial = new THREE.MeshBasicMaterial({
          map: texture
        })
        var floor = new THREE.Mesh(floorGeometry, floorMaterial)
        // if (ConfWhList.Ax && ConfWhList.Ay) {
        //   floor.position.set(ConfWhList.Ax, 10, ConfWhList.Ay)
        // } else {
        //   floor.position.set(0, -10, 0)
        // }
        floor.position.set(0, -10, 0)
        floor.rotation.x = -Math.PI / 2
        floor.rotation.x = -Math.PI / 2
        floor.name = '地面'
        scene.add(floor)
        that.floor = floor
      })
    },
    // 重置画面
    reDirect() {

    },
    //创建库区
    createStorType(ConfStorTypeList, onC) {
      ConfStorTypeList.map((item, index) => {
        MODULES.addArea(
          Number(item.attr3),
          Number(item.attr4),
          Number(item.attr1),
          Number(item.attr2),
          scene,
          item.storTypeName,
          item.storTypeNo,
          'FF0000',
          '80',
          '居中',
          onC
        )
      })
    },
    // 创建货架
    createShelf(BaseBinList) {
      BaseBinList.map((item, index) => {
        var shelf_obj = new MODULES.shelf(
          item.goodsStorTypeNo,
          item.binNo,
          item.binNo,
          Number(item.longs), // 货架板面长度
          Number(item.widths), // 货架板面宽度
          5, // 货架板面高度
          5, // 支架长度
          5, // 支架宽度
          Number(item.heighs), // 支架高度
          Number(item.axisX), // 仓库X轴对应电脑屏幕X轴）
          Number(item.axisZ), // 仓库Z轴对应电脑屏幕Y轴）
          Number(item.axisY), // 仓库Y轴对应电脑屏幕Z轴）
          null, // 货架层数
          1 // 货架每层列数
        )
        MODULES.addShelf(shelf_obj)
        MODULES.addRack(
          Number(item.axisX),
          Number(item.axisZ),
          Number(item.axisY),
          Number(item.longs),
          5,
          Number(item.widths),
          5,
          Number(item.heighs),
          5,
          scene,
          item.binNo,
          1
        )
      })
    },
    // 创建货物
    createGoods() {
      this.GoodsList.map((item, index) => {
        MODULES.addOneUnitCargos(item.KW, item.layer, 1, item.boxLong, item.boxWidth, item.boxHieght, scene)
      })
    },
    animation() {
      composer.render()
      renderer.render(scene, camera)
      this.animationId = requestAnimationFrame(this.animation)
    },
    // 点击回调
    composerCallBack(text, left, top, show) {
      this.onShowText = show
      this.Text = text
      if (!show) return
      let arr = []
      this.GoodsList.map((item, index) => {
        if (item.KW == text) {
          arr.push(item)
        }
      })
      this.ShowData = arr
      this.ShowTextStyle = { left: left + 'px', top: top + 'px' }
    },
    // 获取仓库信息
    getConfWhList() {
      return new Promise((resolve, reject) => {
        getAction('/wmsConfig/confWh/list', { pageNo: 1, pageSize: 1000, whNo: this.cangku }).then(res => {
          if (res.result.records.length > 0) {
            resolve(res.result.records[0])
          }
        })
      })
    },
    // 获取库区信息
    getConfStorTypeList() {
      return new Promise((resolve, reject) => {
        getAction('/wmsConfig/confStorType/list', { pageNo: 1, pageSize: 10000, whNo: this.cangku }).then(res => {
          resolve(res.result.records)
        })
      })
    },
    // 获取库位信息
    getBaseBinList() {
      return new Promise((resolve, reject) => {
        getAction('/base/baseBin/list', { pageNo: 1, pageSize: 10000, whNo: this.cangku }).then(res => {
          resolve(res.result.records)
        })
      })
    },
    // 获取库存信息
    getBusiStockList() {
      return new Promise((resolve, reject) => {
        getAction('/busi/busiStock/getStockWvListPage', { pageNo: 1, pageSize: 10000, whNo: this.cangku }).then(res => {
          resolve(CONFIG.SP())
        })
      })
    },
    MouseDblClick(code) {
      let that = this
      let arr = []
      scene.children.map(obj => {
        if (obj.type === 'Mesh') {
          arr.push(obj)
        }
        if (obj.type === 'Group') {
          arr.push(obj)
        }
      })
      scene.remove(...arr)
      if (code) {
        let arr1 = [] // 存放库区对象
        let arr2 = [] // 存放货架对象
        let floorObj = {}  // 地板对象（要移动到中心的新地板）
        let storageObj = {}  // 库区对象 （要移动到中心的新库区）
        let moveX = 0  // 货架到中心要移动的X轴距离(地板/库区移动了多少，上面的货架也要跟着移动多少)
        let moveY = 0  // 货架到中心要移动的Y轴距离(地板/库区移动了多少，上面的货架也要跟着移动多少)
        that.ConfStorTypeList.map((item, index) => {
          if (item.storTypeNo == code) {
            moveX = item.attr3
            moveY = item.attr4
            storageObj = {
              ...item,
              attr3: 0, 
              attr4: 0,
            }
            // arr1.push(item)
            arr1.push(storageObj)
            floorObj = {
              attr1: item.attr1,
              attr2: item.attr2,
              Ax: 0,
              Ay: 0
            }
          }
        })
        that.BaseBinList.map((item, index) => {
          if (item.goodsStorTypeNo == code) { 
            let obj3 = JSON.parse(JSON.stringify(item)) 
            obj3 = {
              ...obj3,
              axisX: Number(obj3.axisX) - moveX,
              axisY: Number(obj3.axisY) - moveY,
            } 
            arr2.push(obj3)
            // arr2.push(item)
            console.log('arr2',arr2)
          }
        })
        if (arr1.length != 0) {
          that.createFloor(floorObj) //创建地板
          that.createStorType(arr1, 1) // 创建库区
          that.createShelf(arr2)
          document.onkeydown = function(e) {
            let key = window.event.keyCode
            if (key == 27) {
              that.MouseDblClick()
            }
          }
          that.subordinate = true
        }
      } else {
        that.subordinate = false
        document.body.removeEventListener('keydown', () => event.preventDefault(), false)
        that.createFloor(that.ConfWhList) //创建地板
        that.createStorType(that.ConfStorTypeList) // 创建库区
      }
    }
  },
  //页面销毁时销毁场景防止内存泄漏
  destroyed() {
    renderer.dispose()
    renderer.forceContextLoss()
    renderer.content = null
    cancelAnimationFrame(this.animationId)
  }
}
</script>
<style scoped lang="less">
.app-wrap {
  width: 100%;
  height: 100%;
  position: relative;
  overflow: hidden;
}
.esc {
  position: absolute;
  top: 0;
  left: 0;
  color: #e3e3e3;
  z-index: 9999;
}
.label {
  width: 200px;
  position: absolute;
  padding: 10px 0;
  background: rgba(255, 255, 255, 0.6);
  line-height: 1;
  border-radius: 5px;
  z-index: 9999;
  color: #000;
  p {
    margin: 0;
    text-align: center;
    width: 33%;
  }
  h2 {
    text-align: center;
    margin: 0;
  }
  .label_body {
    width: 100%;
    height: auto;
    margin-top: 10px;
    .label_herder {
      display: flex;
      align-items: center;
      justify-content: space-between;
      font-size: 14px;
      font-weight: 500;
    }
    .label_item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin: 5px 0;
      cursor: pointer;
    }
  }
}
.loadingboy {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: fixed;
  top: 0;
  left: 0;
  z-index: 100000;
}

.loading {
  width: 60px;
  height: 60px;
  position: relative;
  animation: load 3s linear infinite;
}
.loading div {
  width: 100%;
  height: 100%;
  position: absolute;
}
.loading span {
  display: inline-block;
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: #99cc66;
  position: absolute;
  left: 50%;
  margin-top: -15px;
  margin-left: -15px;
  animation: changeBgColor 3s ease infinite;
}
@keyframes load {
  0% {
    transform: rotate(0deg);
  }
  33.3% {
    transform: rotate(120deg);
  }
  66.6% {
    transform: rotate(240deg);
  }
  100% {
    transform: rotate(360deg);
  }
}
@keyframes changeBgColor {
  0%,
  100% {
    background: #99cc66;
  }
  33.3% {
    background: #ffff66;
  }
  66.6% {
    background: #ff6666;
  }
}
.loading div:nth-child(2) {
  transform: rotate(120deg);
}
.loading div:nth-child(3) {
  transform: rotate(240deg);
}
.loading div:nth-child(2) span {
  animation-delay: 1s;
}
.loading div:nth-child(3) span {
  animation-delay: 2s;
}
</style>
