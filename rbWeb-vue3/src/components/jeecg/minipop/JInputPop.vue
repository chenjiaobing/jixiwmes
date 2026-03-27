<template>
  <a-popover
    trigger="contextmenu"
    v-model="visible"
    :placement="position"
    overlayClassName="j-input-pop"
  >
    <!--"(node) => node.parentNode.parentNode"-->
    <template v-slot:title>
<div >
      <span>{{ title }}</span>
      <span style="float: right" :title="$t('关闭')">
        <a-icon type="close" @click="visible=false" />
      </span>
    </div>
</template>
    <a-input :value="inputContent" :disabled="disabled" @change="handleInputChange">
      <template v-slot:suffix>
<a-icon  type="fullscreen" @click.stop="pop" />
</template>
    </a-input>
    <template v-slot:content>
<div >
      <a-textarea
        ref="textarea"
        :value="inputContent"
        :disabled="disabled"
        @input="handleInputChange"
        :style="{ height: height + 'px', width: width + 'px' }"
      />
    </div>
</template>
  </a-popover>
</template>

<script>
export default {
  name: 'JInputPop',
  props: {
    title: {
      type: String,
      default: '',
      required: false
    },
    position: {
      type: String,
      default: 'right',
      required: false
    },
    height: {
      type: Number,
      default: 200,
      required: false
    },
    width: {
      type: Number,
      default: 150,
      required: false
    },
    value: {
      type: String,
      required: false
    },
    popContainer: {
      type: String,
      default: '',
      required: false
    },
    disabled: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      visible: false,
      inputContent: ''
    }
  },

  watch: {
    value: {
      immediate: true,
      handler: function() {
        if (this.value && this.value.length > 0) {
          this.inputContent = this.value
        }
      }
    }
  },
  model: {
    prop: 'value',
    event: 'change'
  },
  methods: {
    handleInputChange(event) {
      this.inputContent = event.target.value
      this.$emit('change', this.inputContent)
    },
    pop() {
      this.visible = true
      this.$nextTick(() => {
        this.$refs.textarea.focus()
      })
    },
    getPopupContainer(node) {
      if (!this.popContainer) {
        return node.parentNode
      } else {
        return document.getElementById(this.popContainer)
      }
    }
  }
}
</script>

<style scoped>
</style>
