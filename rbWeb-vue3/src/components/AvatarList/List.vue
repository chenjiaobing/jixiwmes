<template>
  <div :class="[prefixCls, size]">
    <ul v-if="filteredItems.length" :class="`${prefixCls}-items`">
      <li v-for="(item, index) in displayItems" :key="index" :class="[`${prefixCls}-item`, size]">
        <slot name="default" :item="item" />
      </li>
      <li v-if="showExcess" :class="[`${prefixCls}-item`, size]">
        <a-avatar :size="size" :style="excessItemsStyle">{{ `+${excessCount}` }}</a-avatar>
      </li>
    </ul>
  </div>
</template>

<script>
  import { filterEmpty } from '@/components/_util/util'

  export default {
    name: "AvatarList",
    components: {},
    props: {
      prefixCls: {
        type: String,
        default: 'ant-pro-avatar-list'
      },
      /**
       * 头像大小 类型: large、small 、mini, default
       * 默认值: default
       */
      size: {
        type: [String, Number],
        default: 'default'
      },
      /**
       * 要显示的最大项目
       */
      maxLength: {
        type: Number,
        default: 0
      },
      /**
       * 多余的项目风格
       */
      excessItemsStyle: {
        type: Object,
        default: () => {
          return {
            color: '#f56a00',
            backgroundColor: '#fde3cf'
          }
        }
      }
    },
    computed: {
      filteredItems() {
        return filterEmpty(this.$slots.default) || []
      },
      displayItems() {
        if (this.maxLength > 0) {
          return this.filteredItems.slice(0, this.maxLength)
        }
        return this.filteredItems
      },
      showExcess() {
        return this.maxLength > 0 && this.filteredItems.length > this.maxLength
      },
      excessCount() {
        return this.filteredItems.length - this.maxLength
      }
    }
  }
</script>
