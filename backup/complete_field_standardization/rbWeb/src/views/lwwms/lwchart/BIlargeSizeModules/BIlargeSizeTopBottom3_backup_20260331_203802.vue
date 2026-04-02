<template>
  <a-spin :spinning="loading" class="content">
    <div class="title">
      长期在库预警
    </div>
    <div class="content_body">
      <div class="content_body_item">
        <div class="title1" style="color: rgb(247, 237, 90);">材料</div>
        <div class="content_body_item_body">
          <div class="content_body_item_body_title">
            <p style="width: 50%;">物料</p>
            <p style="width: 30%;">库存</p>
            <p style="width: 20%;">在库天数</p>
          </div>
          <div  class="content_body_item_body_zaiku">
            <AutoScroll :list="dataList" :speed="0.3" :waitTime="100" :singleHeight="100">
              <div  v-for="item in dataList" :key="item" class="content_body_item_body_zaiku_item">
                <p style="width: 50%;">{{ item.materialCode }}</p>
                <p style="width: 30%;">{{ item.stockNum }}</p>
                <p style="width: 20%;">{{ item.attr2 }}</p>
              </div>
            </AutoScroll>
          </div>
        </div>
      </div>
      <div class="content_body_item">
        <div class="title1" style="color: rgb(28, 218, 210);">成品</div>
        <div class="content_body_item_body">
          <div class="content_body_item_body_title">
            <p style="width: 50%;">物料</p>
            <p style="width: 30%;">库存</p>
            <p style="width: 20%;">在库天数</p>
          </div>
          <div  class="content_body_item_body_zaiku">
            <AutoScroll :list="dataList2" :speed="0.1" :waitTime="0.1" :singleHeight="5">
              <div  v-for="item in dataList2" :key="item" class="content_body_item_body_zaiku_item">
                <p style="width: 50%;">{{ item.materialCode }}</p>
                <p style="width: 30%;">{{ item.stockNum }}</p>
                <p style="width: 20%;">{{ item.attr2 }}</p>
              </div>
            </AutoScroll>
          </div>
        </div>
      </div>
      <div class="content_body_item">
        <div class="title1" style="color: rgb(110, 163, 66);">半成品</div>
        <div class="content_body_item_body">
          <div class="content_body_item_body_title">
            <p style="width: 50%;">物料</p>
            <p style="width: 30%;">库存</p>
            <p style="width: 20%;">在库天数</p>
          </div>
          <div  class="content_body_item_body_zaiku">
            <AutoScroll :list="dataList3" :speed="0.1" :waitTime="0.1" :singleHeight="5">
              <div  v-for="item in dataList3" :key="item" class="content_body_item_body_zaiku_item">
                <p style="width: 50%;">{{ item.materialCode }}</p>
                <p style="width: 30%;">{{ item.stockNum }}</p>
                <p style="width: 20%;">{{ item.attr2 }}</p>
              </div>
            </AutoScroll>
          </div>
        </div>
      </div>
    </div>
  </a-spin>
</template>

<script>
import { getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import AutoScroll from './AutoScroll.vue'

export default {
  name: 'BIlargeSizeTopBottom3',
  components: {AutoScroll},
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      // 假设原始数据长度为8，用于示例
      originalDataLength: 8,
      // 原始数据，这里直接用固定数据代替实际获取逻辑
      data: [],
      dataList: [],
      dataList2: [],
      dataList3: [],
      loading:false
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_LWCHART_BILARGESIZEMODULES_BILARGESIZETOPBOTTOM3')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\lwchart\BIlargeSizeModules\BIlargeSizeTopBottom3.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
  },
  methods: {
    init(e){
      if(e != 1){
          this.loading = true
      }
      getAction('/busi/sxBusiStock/queryDataFour').then((res)=>{
        this.loading = false
        if (res.success && res.result.length != 0) {
          this.data = res.result
          let arr1 = []
          let arr2 = []
          let arr3 = []
          res.result.map(item=>{
            if(item.whNo == 'PMZ'){
              arr1.push(item)
            }else if(item.whNo == 'PMC'){
              arr2.push(item)
            }else if(item.whNo == 'PMP'){
              arr3.push(item)
            }
          })
          this.dataList = arr1
          this.dataList2 = arr2
          this.dataList3 = arr3
        }
      })
    },
  }
}
</script>
<style scoped lang="less">
.content {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  .title {
    margin: 5px auto 0;
    width: 85%;
    height: 40px;
    background-image: url('../../../../assets/Bi/title.png');
    background-size: 100% 100%;
    background-position: center;
    background-repeat: no-repeat;
    text-align: center;
    line-height: 40px;
    font-size: 24px;
    font-weight: 500;
    color: rgb(57, 214, 254);
  }

  .content_body {
    flex: 1;
    height: calc(100% - 40px);
    padding: 0 20px;
    .content_body_item {
      width: 100%;
      height: 32%;
      display: flex;
      flex-direction: column;
      .title1 {
        width: 100%;
        height: 35px;
        background: linear-gradient(to right, rgb(2, 18, 70), rgb(11, 23, 50));
        padding-left: 10px;
        line-height: 35px;
        font-size: 18px;
      }
      .content_body_item_body{
        flex: 1;
        height: calc(100% - 35px);
        color: #fff;
        display: flex;
        flex-direction: column;
        .content_body_item_body_title{
          width: 100%;
          height: 35px;
          background: rgb(9, 19, 42);
          line-height: 35px;
          font-size: 14px;
          border-bottom: 2px solid rgb(30, 41, 68);
          display: flex;
          padding-left: 10px;
        }
        .content_body_item_body_zaiku{
          // height: calc(100% - 35px);
          height: 10vh;
          overflow: auto;
          -ms-overflow-style: none;  /* IE 和 Edge */
          scrollbar-width: none;  /* Firefox */
          overflow: -moz-scrollbars-none; /* Older Firefox browsers */
          .content_body_item_body_zaiku_item{
            padding-left: 10px;
            width: 100%;
            height: 30px;
            background: rgb(11, 24, 53);
            line-height: 30px;
            font-size: 14px;
            border-bottom: 2px solid rgb(30, 41, 68);
            display: flex;
          }
        }
      }
    }
  }
}
::-webkit-scrollbar { /* 针对Webkit内核浏览器 */
  display: none;
}
/deep/ .ant-spin-nested-loading{
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
  }
  /deep/ .ant-spin-container{
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
  }
</style>
