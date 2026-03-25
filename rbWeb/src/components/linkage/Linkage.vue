<template>
  <div>
    <a-select v-model="valueTemp" style="width: 120px" @change="handleProvinceChange">
      <a-select-option v-for="province in dataList" :key="province.key">
        {{ province.title }}
      </a-select-option>
    </a-select>
    <a-select v-model="linkChildTemp" style="width: 120px" @change="handleProvinceChange" >
      <a-select-option v-for="ch in childInfo" :key="ch.key">
        {{ ch.title }}
      </a-select-option>
    </a-select>
  </div>
</template>
<script>

export default {
  data() {
    return {
      childInfo: [],
      linkChildTemp: this.linkChild,
      valueTemp: this.value
    }
  },
  mounted() {
      this.initDataList()
  },
  props: {
      value: {
        type: String,
        required: false,
        default: '1'
      },
      linkChild: {
        type: String,
        required: false,
        default: '1'
      },
      dataList: {
        type: Array,
        required: true
      },
      childName: {
         type: String,
         required: false,
         default: ''
      }
  },
    watch: {
      valueTemp: {
        immediate: true,
        handler() {
          this.initDataList(this.value)
        }
      },
      linkChildTemp: {
        immediate: true,
        handler() {
          this.initDataList(this.value)
        }
      }
    },
  methods: {
    handleProvinceChange() {
        this.$emit('change', this.valueTemp, this.linkChildTemp)
    },
      initDataList() {
          if (this.dataList && this.dataList.length > 0) {
              this.childInfo = []
              this.dataList.forEach(item => {
                if (item.key == this.valueTemp) {
                    console.log('进来了')
                    this.linkChildTemp = this.linkChildTemp ? this.linkChildTemp : this.valueTemp
                    this.childInfo = item.child
                }
              })
          }
      }
  }
}
</script>
