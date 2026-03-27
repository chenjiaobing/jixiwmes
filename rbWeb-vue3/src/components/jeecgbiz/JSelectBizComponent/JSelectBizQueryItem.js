export default {
  name: 'JSelectBizQueryItem',
  props: {
    queryParam: Object,
    queryConfig: Array,
  },
  data() {
    return {}
  },
  methods: {
    renderQueryItem() {
      return this.queryConfig.map(queryItem => {
        const {key, label, placeholder, dictCode, props, customRender} = queryItem
        const options = {
          props: {},
          on: {
            pressEnter: () => this.$emit('pressEnter'),
          }
        }
        if (props != null) {
          Object.assign(options.props, props)
        }
        if (placeholder === undefined) {
          if (dictCode) {
            options.props['placeholder'] = `请选择${label}`
          } else {
            options.props['placeholder'] = `请输入${label}`
          }
        } else {
          options.props['placeholder'] = placeholder
        }

        let input
        if (typeof customRender === 'function') {
          input = customRender.call(this, {key, options, queryParam: this.queryParam})
        } else if (dictCode) {
          input = this.$createElement('j-dict-select-tag', {
            props: {
              ...options.props,
              dictCode: dictCode,
              value: this.queryParam[key]
            },
            on: options.on
          })
        } else {
          input = this.$createElement('a-input', {
            props: {
              ...options.props,
              value: this.queryParam[key]
            },
            on: {
              ...options.on,
              input: (e) => {
                this.queryParam[key] = e.target.value
              }
            }
          })
        }
        return this.$createElement('a-form-item', {
          key: key,
          props: {
            label: label
          }
        }, [input])
      })
    },
  },
  render() {
    return this.$createElement('span', this.renderQueryItem())
  },
}