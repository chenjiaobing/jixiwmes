<template>
  <a-select
    ref="select"
    style="width: 120px"
    @change="handleChange"
    :options="options"
    v-model:value="value2">
  </a-select>
</template>

<script>

export default {
  name: 'DataSelect',
  props: {
    options: {
      type: Array,
      default: []
    },
    values: {
      type: Number,
      default: 1
       }
  },
  watch: {

  },
  data() {
    return {
        value2: this.values
        // values:1
    }
  },
  methods: {
    handleChange(e) {
        this.$emit('changeOption', e)
    }
  }
}
</script>

<style scoped lang="less">

</style>
