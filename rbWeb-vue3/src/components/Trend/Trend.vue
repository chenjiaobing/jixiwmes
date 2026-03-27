<template>
  <div :class="[prefixCls, reverseColor && 'reverse-color' ]">
    <span>
      <slot name="term"></slot>
      <span class="item-text">
        <slot></slot>
      </span>
    </span>
    <span :class="[flag]"><a-icon :type="`caret-${flag}`"/></span>
  </div>
</template>

<script>
  export default {
    name: "Trend",
    props: {
      prefixCls: {
        type: String,
        default: 'ant-pro-trend'
      },
      /**
       * 上升下降标识：up|down
       */
      flag: {
        type: String,
        required: true
      },
      /**
       * 颜色反转
       */
      reverseColor: {
        type: Boolean,
        default: false
      }
    }
  }
</script>

<style scoped>
  .ant-pro-trend {
    display: inline-block;
    font-size: 14px;
    line-height: 22px;
  }

  .ant-pro-trend .up,
  .ant-pro-trend .down {
    margin-left: 4px;
    position: relative;
    top: 1px;
  }

  .ant-pro-trend .up i,
  .ant-pro-trend .down i {
    font-size: 12px;
    transform: scale(0.83);
  }

  .ant-pro-trend .item-text {
    display: inline-block;
    margin-left: 8px;
    color: rgba(0,0,0,.85);
  }

  .ant-pro-trend .up {
    color: #ff4d4f;
  }

  .ant-pro-trend .down {
    color: #52c41a;
    top: -1px;
  }

  .ant-pro-trend.reverse-color .up {
    color: #52c41a;
  }

  .ant-pro-trend.reverse-color .down {
    color: #ff4d4f;
  }
</style>
