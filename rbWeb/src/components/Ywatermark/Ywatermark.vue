// <template>
//     <div class="make">
//         <div class="list" v-if="PROJECT_WATERMARK == 'YES'">
//             <div class="item" v-for="i in 500">
//                 <span>{{info}}</span>
//             </div>
//         </div>
//     </div>
// </template>
// <script>
//     export default {
//         name: "watermark",
//         props: {
//             info: {
//                 type: String,
//                 default: '全局水印'
//             }
//         },
//         data() {
//             return {
//             };
//         }
//     }
// </script>
// <style lang="less">
//     .make {
//         position: fixed;
//         width: 100%;
//         height: 100%;
//         top: 0;
//         left: 0;
//         z-index: 9999;
//         background: rgba(0, 0, 0, 0);
//         background-color: rgba(0, 0, 0, 0) !important;
//         pointer-events: none;
//         .list {
//             width: 250%;
//             height: 450%;
//             position: absolute;
//             top: -50%;
//             left: -50%;
//             transform: rotate(-45deg);
//             display: flex;
//             flex-wrap: wrap;
//             justify-content: space-between;
//             // background-color:  !important;
//             pointer-events: none;
//             .item {
//                 font-size: 18px;
//                 color: rgba(220, 220, 220,0.3);
//                 padding: 120px;
//                 pointer-events: none;
//                 // opacity: 0.1;
//             }
//         }
//     }
// .make *{
//   background-color: rgba(0, 0, 0, 0) !important;
// }
// </style>


<template>
  <div class="make">
<div class="list" v-if="PROJECT_WATERMARK == 'YES'">
<div class="item" v-for="i in 500">
  <span>{{info}}</span>
</div>
</div>
</div>
</template>
<script>
export default {
  name: "watermark",
  props: {
    info: {
      type: String,
      default: '全局水印'
    }
  },
  data() {
    return {
    };
  }
}
</script>
<style lang="less">
.make {
  position: fixed;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  z-index: 9999;
  background-color: rgba(0, 0, 0, 0) !important;
  background: rgba(0, 0, 0, 0);
  pointer-events: none;
.list {
    width: 250%;
    height: 450%;
    position: absolute;
    top: -50%;
    left: -50%;
    transform: rotate(-45deg);
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
    pointer-events: none;
  .item {
      font-size: 18px;
      // color: rgba(220, 220, 220,1);
      padding: 120px;
      pointer-events: none;
      // opacity: 0.4;
      span{
        color: rgba(220, 220, 220,0.4) !important;
      }
    }
  }
}
.make *{
  background-color: rgba(0, 0, 0, 0) !important;
}
</style>ss