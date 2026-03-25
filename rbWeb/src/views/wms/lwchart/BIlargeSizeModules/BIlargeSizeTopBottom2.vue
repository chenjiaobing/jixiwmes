<template>
  <a-spin :spinning="loading" class="content">
    <div class="title">
      冻结库存
    </div>
    <div class="title1">
      <p>冻结库存</p>
      <p>物料类别汇总数</p>
    </div>

    <div class="content_body">
      <div class="content_body_ITEM" v-for="(item, index) in data" :key="index">
        <div class="content_body_ITEM_title">
          <p></p>
          <p>{{ item.query01 }}</p>
          <div class="content_body_ITEM_tiao">
            <div v-if="is_SHow" :style="{ width: (item.query03 / maxNumber) * 100 + '%' }">
              <p></p>
            </div>
          </div>
          <p :style="{ width: 15 + '%', textAlign: 'right' }">{{ item.query03 }}</p>
        </div>
        <div style="margin-left: 10px;line-height: 30px;display: flex;height:30px;">
          冻结原因:
          <div class="ScrollQuery04">
            <AutoScroll :list="item.list" :speed="0.1" :waitTime="0.1" :singleHeight="5">
              <p v-for="(v,i) in item.list" :key="i">{{ v.query01 }}</p>
            </AutoScroll>
          </div>
        </div>
      </div>
    </div>
  </a-spin>
</template>

<script>
import { getAction } from '@/api/manage'
import AutoScroll from './AutoScroll.vue'

export default {
  name: 'BIlargeSizeTopBottom2',
  components: { AutoScroll },
  data() {
    return {
      loading: false,
      data: [],
      arr: [1, 2, 3, 4, 5, 6],
      maxNumber: 0,
      is_SHow: false
    }
  },
  created() {
  },
  methods: {
    init(e) {
      if (e != 1) {
          this.loading = true
      }
      getAction('/busi/sxBusiStock/queryDataThree').then((res) => {
        this.loading = false
        this.is_SHow = true
        if (res.success && res.result.length != 0) {
          console.log(res.result[0])
          const arr = []
          res.result.map(item => {
            const num = item.query03 ? item.query03 : 0
            arr.push(Number(num))
          })
          const maxNumber = Math.max(...arr)
          this.maxNumber = maxNumber
          this.data = res.result
        }
      })
    },
    zhixingdonghua() {
      this.is_SHow = false
      this.$nextTick(() => {
        this.is_SHow = true
      })
    }
  }
}
</script>
<style scoped lang="less">
.content {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  position: relative;
  z-index: 300;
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

  .title1 {
    width: 100%;
    padding: 0 20px;
    margin-top: 10px;

    p {
      margin: 0;
      color: rgb(157, 180, 255);
      font-size: 16px;
      font-weight: 600;

      &:last-child {
        text-align: right;
      }
    }
  }

  .content_body {
    flex: 1;
    padding: 0 20px 20px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;

    .content_body_ITEM {
      width: 100%;
      height: 18%;
      border: 1px solid rgb(121, 78, 154);
      color: #fff;

      .content_body_ITEM_title {
        display: flex;
        align-items: center;

        color: rgb(157, 180, 255);
        font-size: 14px;
        font-weight: 600;
        height: 50%;
        border-bottom: rgb(42, 49, 91) solid 2px;

        p {
          margin: 0 10px;
        }
      }

      .content_body_ITEM_tiao {
        flex: 1;
        height: 10px;
        border-radius: 20px;
        background: rgb(13, 25, 69);
        overflow: hidden;

        div {
          height: 100%;
          overflow: hidden;
        }
        p {
          margin: 0;
          width: 100%;
          height: 100%;
          background: linear-gradient(to right, rgb(113, 27, 254), rgb(103, 123, 254));
          animation: loginLeft 1s linear 1;
        }
      }
    }
  }
}
::-webkit-scrollbar { /* 针对Webkit内核浏览器 */
  display: none;
}
.ScrollQuery04{
  flex: 1;
  height: 100%;
  overflow: auto;
  -ms-overflow-style: none;  /* IE 和 Edge */
  scrollbar-width: none;  /* Firefox */
  overflow: -moz-scrollbars-none; /* Older Firefox browsers */
  p{
    margin: 0;
    width: 100%;
    height: 100%;
    margin-left: 5px;
  }
}

@keyframes loginLeft {
  0% {
    width: 0;
  }

  50%,
  100% {
    width: 100%;
  }
}

/deep/ .ant-spin-nested-loading {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

/deep/ .ant-spin-container {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}
</style>
