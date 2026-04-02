<template>
  <div class="operate-guidance-container">
    <a-card 
      :bordered="false" 
      class="stepTips" 
      v-if="showGuidance && (wfUrl || stepTips.length > 0)"
      :class="{ 'collapsed': !isExpanded }"
    >
      <div class="top-tips">
        <div class="tips-header" @click="toggleExpand">
          <div class="header-left">
            <a-icon type="book" theme="filled" style="color: #1890ff; margin-right: 8px;" />
            <span class="title">{{ title || $t('操作指引') }}</span>
            <a-tag v-if="tag" :color="tag.color" style="margin-left: 12px">{{ tag.text }}</a-tag>
          </div>
          <div class="header-actions">
            <a-tooltip :title="isExpanded ? '收起' : '展开'">
              <a class="action-link" @click.stop="toggleExpand">
                {{ isExpanded ? $t('收起') : $t('展开') }}
                <a-icon :type="isExpanded ? 'up' : 'down'" />
              </a>
            </a-tooltip>
            <a-divider type="vertical" />
            <a-tooltip :title="helpVisible ? '隐藏帮助' : '显示帮助'">
              <a class="action-link" @click.stop="toggleHelp">
                <a-icon type="question-circle" />
              </a>
            </a-tooltip>
          </div>
        </div>
      </div>
      
      <div class="stepTipLine" v-if="isExpanded && wfUrl">
        <img :src="wfUrl" alt="操作指引" @error="handleImageError" />
      </div>
      
      <div class="step-tips-content" v-if="isExpanded && stepTips.length > 0">
        <a-timeline>
          <a-timeline-item 
            v-for="(tip, index) in stepTips" 
            :key="index"
            :color="getColor(index)"
          >
            <template slot="dot">
              <a-icon :type="getIcon(index)" :style="{ color: getColor(index), fontSize: '16px' }" />
            </template>
            <div class="tip-item">
              <div class="tip-title">
                <strong>步骤 {{ index + 1 }}:</strong> {{ tip.text }}
              </div>
              <div class="tip-description" v-if="tip.description">{{ tip.description }}</div>
              <div class="tip-image" v-if="tip.img">
                <img :src="tip.img" :alt="tip.text" @error="handleImageError" />
              </div>
            </div>
          </a-timeline-item>
        </a-timeline>
      </div>
      
      <a-alert
        v-if="isExpanded && helpVisible && helpText"
        type="info"
        show-icon
        style="margin-top: 16px;"
        :message="helpText"
        :description="helpDescription"
      />
    </a-card>
  </div>
</template>

<script>
export default {
  name: 'OperateGuidance',
  props: {
    // 指引图片 URL
    wfUrl: {
      type: String,
      default: ''
    },
    // 操作步骤数组
    stepTips: {
      type: Array,
      default: () => []
    },
    // 是否显示指引
    showGuidance: {
      type: Boolean,
      default: true
    },
    // 默认展开状态
    defaultExpanded: {
      type: Boolean,
      default: false
    },
    // 自定义标题
    title: {
      type: String,
      default: ''
    },
    // 标签
    tag: {
      type: Object,
      default: null // { text: '新手必看', color: 'red' }
    },
    // 帮助文本
    helpText: {
      type: String,
      default: ''
    },
    // 帮助详细描述
    helpDescription: {
      type: String,
      default: ''
    },
    // 是否显示帮助图标
    helpVisible: {
      type: Boolean,
      default: true
    }
  },
  data() {
    return {
      isExpanded: this.defaultExpanded,
      colorMap: {
        0: 'red',
        1: 'orange',
        2: 'yellow',
        3: 'green',
        4: 'cyan',
        5: 'blue',
        6: 'purple'
      },
      iconMap: {
        0: 'play-circle',
        1: 'edit',
        2: 'save',
        3: 'check-circle',
        4: 'upload',
        5: 'download',
        6: 'setting'
      }
    }
  },
  methods: {
    toggleExpand() {
      this.isExpanded = !this.isExpanded
      this.$emit('expand-change', this.isExpanded)
    },
    toggleHelp() {
      this.$emit('help-toggle', !this.helpVisible)
    },
    handleImageError(e) {
      console.error('图片加载失败:', e.target.src)
      e.target.style.display = 'none'
    },
    getColor(index) {
      return this.colorMap[index % 7] || 'blue'
    },
    getIcon(index) {
      return this.iconMap[index % 7] || 'circle'
    }
  },
  watch: {
    defaultExpanded(newVal) {
      this.isExpanded = newVal
    }
  }
}
</script>

<style lang="less" scoped>
.operate-guidance-container {
  margin-bottom: 16px;
}

.stepTips {
  transition: all 0.3s;
  
  &.collapsed {
    margin-bottom: 0;
  }

  .top-tips {
    .tips-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      cursor: pointer;
      padding: 4px 0;

      .header-left {
        display: flex;
        align-items: center;

        .title {
          font-size: 16px;
          font-weight: 500;
          color: rgba(0, 0, 0, 0.85);
        }
      }

      .header-actions {
        display: flex;
        align-items: center;
        gap: 8px;

        .action-link {
          color: #1890ff;
          cursor: pointer;
          transition: color 0.3s;

          &:hover {
            color: #40a9ff;
          }
        }
      }
    }
  }

  .stepTipLine {
    width: 100%;
    min-height: 200px;
    max-height: 600px;
    overflow: auto;
    margin-top: 16px;
    border-radius: 4px;
    background: #fafafa;
    padding: 16px;

    img {
      max-width: 100%;
      height: auto;
      display: block;
      margin: 0 auto;
    }
  }

  .step-tips-content {
    margin-top: 16px;
    padding: 16px 0;

    .tip-item {
      .tip-title {
        font-size: 14px;
        color: rgba(0, 0, 0, 0.85);
        margin-bottom: 8px;
      }

      .tip-description {
        font-size: 13px;
        color: rgba(0, 0, 0, 0.65);
        margin-bottom: 12px;
        line-height: 1.6;
      }

      .tip-image {
        text-align: center;
        margin-top: 12px;

        img {
          max-width: 100%;
          max-height: 300px;
          border-radius: 4px;
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
        }
      }
    }
  }
}
</style>
