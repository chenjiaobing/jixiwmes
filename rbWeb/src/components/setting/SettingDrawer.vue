<template>
  <div class="setting-drawer">
    <a-drawer
      width="300"
      placement="right"
      :closable="false"
      @close="onClose"
      :visible="visible"
      :style="{}"
    >
      <div class="setting-drawer-index-content">

        <div :style="{ marginBottom: '24px' }">
          <!-- <a-list-item>
          <a-list-item-meta>
            <div slot="title">语言设置</div>
          </a-list-item-meta>
          <a-select size="small" style="width: 80px;" :defaultValue="$t('langValue')" @change="handleLanguageChange">
            <a-select-option value="zh-CN">中文</a-select-option>
            <a-select-option value="en-US">English</a-select-option>
            <a-select-option value="ja_JP">にほんご</a-select-option>
          </a-select>
        </a-list-item> -->
          <a-list-item class="language-box">
            <a-select
              size="small"
              style="width: 80px;"
              :defaultValue="$t('langValue')"
              @change="handleLanguageChange"
              dropdownClassName="language-box2-langValue1"
            >
              <a-select-option value="zh">{{ $t('中文') }}</a-select-option>
              <a-select-option value="en">{{ $t('英文') }}</a-select-option>
              <!-- <a-select-option value="ja">にほんご</a-select-option> -->
            </a-select>
          </a-list-item>
        </div>

        <!-- <div :style="{ marginBottom: '24px' }">
          <h3 class="setting-drawer-index-title">整体风格设置</h3>

          <div class="setting-drawer-index-blockChecbox">
            <a-tooltip>
              <template slot="title">
                暗色菜单风格
              </template>
              <div class="setting-drawer-index-item" @click="handleMenuTheme('dark')">
                <img src="https://gw.alipayobjects.com/zos/rmsportal/LCkqqYNmvBEbokSDscrm.svg" alt="dark">
                <div class="setting-drawer-index-selectIcon" v-if="navTheme === 'dark'">
                  <a-icon type="check"/>
                </div>
              </div>
            </a-tooltip>

            <a-tooltip>
              <template slot="title">
                亮色菜单风格
              </template>
              <div class="setting-drawer-index-item" @click="handleMenuTheme('light')">
                <img src="https://gw.alipayobjects.com/zos/rmsportal/jpRkZQMyYRryryPNtyIC.svg" alt="light">
                <div class="setting-drawer-index-selectIcon" v-if="navTheme !== 'dark'">
                  <a-icon type="check"/>
                </div>
              </div>
            </a-tooltip>
          </div>
        </div> -->

        <div :style="{ marginBottom: '24px' }">
          <h3 class="setting-drawer-index-title">{{ $t('主题色') }}</h3>

          <div style="height: 20px">
            <a-tooltip class="setting-drawer-theme-color-colorBlock" v-for="(item, index) in colorList" :key="index">
              <template slot="title">
                {{ item.key }}
              </template>
              <a-tag :color="item.color" @click="changeColor(item.color)">
                <a-icon type="check" v-if="item.color === primaryColor"></a-icon>
              </a-tag>
            </a-tooltip>

          </div>
        </div>
        <!-- <a-divider /> -->

        <!-- <div :style="{ marginBottom: '24px' }">
          <h3 class="setting-drawer-index-title">导航模式</h3>

          <div class="setting-drawer-index-blockChecbox">
            <a-tooltip>
              <template slot="title">
                侧边栏导航
              </template>
              <div class="setting-drawer-index-item" @click="handleLayout('sidemenu')">
                <img src="https://gw.alipayobjects.com/zos/rmsportal/JopDzEhOqwOjeNTXkoje.svg" alt="sidemenu">
                <div class="setting-drawer-index-selectIcon" v-if="layoutMode === 'sidemenu'">
                  <a-icon type="check"/>
                </div>
              </div>
            </a-tooltip>

            <a-tooltip>
              <template slot="title">
                顶部栏导航
              </template>
              <div class="setting-drawer-index-item" @click="handleLayout('topmenu')">
                <img src="https://gw.alipayobjects.com/zos/rmsportal/KDNDBbriJhLwuqMoxcAr.svg" alt="topmenu">
                <div class="setting-drawer-index-selectIcon" v-if="layoutMode !== 'sidemenu'">
                  <a-icon type="check"/>
                </div>
              </div>
            </a-tooltip>
          </div>
          <div :style="{ marginTop: '24px' }">
            <a-list :split="false">
              <a-list-item>
                <a-tooltip slot="actions">
                  <template slot="title">
                    该设定仅 [顶部栏导航] 时有效
                  </template>
                  <a-select size="small" style="width: 80px;" :defaultValue="contentWidth" @change="handleContentWidthChange">
                    <a-select-option value="Fixed">固定</a-select-option>
                    <a-select-option value="Fluid" v-if="layoutMode !== 'sidemenu'">流式</a-select-option>
                  </a-select>
                </a-tooltip>
                <a-list-item-meta>
                  <div slot="title">内容区域宽度</div>
                </a-list-item-meta>
              </a-list-item>
              <a-list-item>
                <a-switch slot="actions" size="small" :defaultChecked="fixedHeader" @change="handleFixedHeader" />
                <a-list-item-meta>
                  <div slot="title">固定 Header</div>
                </a-list-item-meta>
              </a-list-item>
              <a-list-item>
                <a-switch slot="actions" size="small" :disabled="!fixedHeader" :defaultChecked="autoHideHeader" @change="handleFixedHeaderHidden" />
                <a-list-item-meta>
                  <div slot="title" :style="{ textDecoration: !fixedHeader ? 'line-through' : 'unset' }">下滑时隐藏 Header</div>
                </a-list-item-meta>
              </a-list-item>
              <a-list-item>
                <a-switch slot="actions" size="small" :disabled="(layoutMode === 'topmenu')" :checked="dataFixSiderbar" @change="handleFixSiderbar" />
                <a-list-item-meta>
                  <div slot="title" :style="{ textDecoration: layoutMode === 'topmenu' ? 'line-through' : 'unset' }">固定侧边菜单</div>
                </a-list-item-meta>
              </a-list-item>
            </a-list>
          </div>
        </div> -->
        <!-- <a-divider /> -->

        <div :style="{ marginBottom: '24px' }">
          <h3 class="setting-drawer-index-title">{{ $t('其他设置') }}</h3>
          <div>
            <a-list :split="false">
              <a-list-item>
                <a-switch slot="actions" size="small" :defaultChecked="colorWeak" @change="onColorWeak" />
                <a-list-item-meta>
                  <div slot="title">{{ $t('色弱模式') }}</div>
                </a-list-item-meta>
              </a-list-item>
              <a-list-item>
                <a-switch slot="actions" size="small" :defaultChecked="multipage" @change="onMultipageWeak" />
                <a-list-item-meta>
                  <div slot="title">{{ $t('多页签模式') }}</div>
                </a-list-item-meta>
              </a-list-item>

              <a-list-item>
                <a-select slot="actions" size="small" style="width: 80px;" :defaultValue="lengthUnit" @change="handleContentLengthChange">
                  <a-select-option :value="item.text" v-for="(item,index) in lengthItem" :key="index">{{ item.text }}</a-select-option>
                </a-select>
                <a-list-item-meta>
                  <div slot="title">{{ $t('长度单位') }}</div>
                </a-list-item-meta>
              </a-list-item>

              <a-list-item>
                <a-select slot="actions" size="small" style="width: 80px;" :defaultValue="weightUnit" @change="handleContentWeightChange">
                  <a-select-option :value="item.text" v-for="(item,index) in weightItem" :key="index">{{ item.text }}</a-select-option>
                </a-select>
                <a-list-item-meta>
                  <div slot="title">{{ $t('重量单位') }}</div>
                </a-list-item-meta>
              </a-list-item>

            </a-list>
          </div>
        </div>
        <a-divider />
        <!-- <div :style="{ marginBottom: '24px' }">
          <a-alert type="warning">
            <span slot="message">
              配置栏只在开发环境用于预览，生产环境不会展现，请手动修改配置文件
              <a href="https://github.com/sendya/ant-design-pro-vue/blob/master/src/defaultSettings.js" target="_blank">src/defaultSettings.js</a>
            </span>
          </a-alert>
        </div> -->
      </div>
      <!-- <div class="setting-drawer-index-handle" @click="toggle" v-if="visible">
       <a-icon type="setting" v-if="!visible"/>
       <a-icon type="close" v-else/>
        <a-icon type="close" />
      </div> -->
    </a-drawer>
  </div>
</template>

<script setup>
  import { ref, onMounted } from 'vue'
  import { message } from 'ant-design-vue'
  import { ajaxGetDictItems } from '@/api/api'
  import SettingItem from '@/components/setting/SettingItem.vue'
  import config from '@/defaultSettings'
  import { updateTheme, updateColorWeak, colorList } from '@/components/tools/setting'
  import { mixin, mixinDevice } from '@/utils/mixin.js'
  import { triggerWindowResizeEvent } from '@/utils/util'
  import { setup } from '@/components/lang/locale'
  import useAppStore from '@/stores/app'

  // 获取store实例
  const appStore = useAppStore()

  // 使用ref创建响应式数据
  const visible = ref(true)
  const dataFixSiderbar = ref(false)
  const lengthItem = ref([])
  const weightItem = ref([])
  const weightUnit = ref(window.localStorage.getItem('weightUnit') ? window.localStorage.getItem('weightUnit') : 'KG')
  const lengthUnit = ref(window.localStorage.getItem('lengthUnit') ? window.localStorage.getItem('lengthUnit') : 'CM')

  // 生命周期钩子
  onMounted(() => {
    setTimeout(() => {
      visible.value = false
    }, 16)
    
    // 当主题色不是默认色时，才进行主题编译
    if (appStore.color !== config.primaryColor) {
      updateTheme(appStore.color)
    }
    if (appStore.colorWeak !== config.colorWeak) {
      updateColorWeak(appStore.colorWeak)
    }
    if (appStore.multiPage !== config.multipage) {
      appStore.toggleMultiPage(appStore.multiPage)
    }
    
    GetDictItem('length_unit')
    GetDictItem('weight_unit')
  })

  // 方法定义
  const GetDictItem = (dictCode) => {
    ajaxGetDictItems(dictCode, null).then((res) => {
      if (res.success && res.result) {
        if (dictCode == 'length_unit') {
          lengthItem.value = res.result
        } else {
          weightItem.value = res.result
        }
      }
    })
  }

  const handleContentLengthChange = (newLengthUnit) => {
    appStore.ToggleLengthUnit(newLengthUnit)
    window.localStorage.setItem('lengthUnit', newLengthUnit)
  }

  const handleContentWeightChange = (newWeightUnit) => {
    appStore.ToggleWeightUnit(newWeightUnit)
    window.localStorage.setItem('weightUnit', newWeightUnit)
  }

  const handleLanguageChange = (lang) => {
    window.localStorage.setItem('Language', lang)
    appStore.setLanguage(lang)
    appStore.lang = lang
    setup(lang)
    
    // 触发页面刷新
    window.location.reload()
    message.success('操作成功')
  }

  const showDrawer = () => {
    visible.value = true
  }

  const onClose = () => {
    visible.value = false
  }

  const toggle = () => {
    visible.value = !visible.value
  }

  const onColorWeak = (checked) => {
    appStore.toggleColorWeak(checked)
    updateColorWeak(checked)
  }

  const onMultipageWeak = (checked) => {
    appStore.toggleMultiPage(checked)
  }

  const handleMenuTheme = (theme) => {
    appStore.toggleTheme(theme)
  }

  const handleLayout = (mode) => {
    appStore.toggleLayoutMode(mode)
    // 因为顶部菜单不能固定左侧菜单栏，所以强制关闭
    handleFixSiderbar(false)
    // 触发窗口resize事件
    triggerWindowResizeEvent()
  }

  const handleContentWidthChange = (type) => {
    appStore.toggleContentWidth(type)
  }

  const changeColor = (color) => {
    if (appStore.color !== color) {
      appStore.toggleColor(color)
      updateTheme(color)
    }
  }

  const handleFixedHeader = (fixed) => {
    appStore.toggleFixedHeader(fixed)
  }

  const handleFixedHeaderHidden = (autoHidden) => {
    appStore.toggleFixedHeaderHidden(autoHidden)
  }

  const handleFixSiderbar = (fixed) => {
    if (appStore.layout === 'topmenu') {
      fixed = false
    }
    dataFixSiderbar.value = fixed
    appStore.toggleFixedSiderbar(fixed)
  }
</script>

<style lang="less">

  .setting-drawer-index-content {

    .setting-drawer-index-blockChecbox {
      display: flex;

      .setting-drawer-index-item {
        margin-right: 16px;
        position: relative;
        border-radius: 4px;
        cursor: pointer;

        img {
          width: 48px;
        }

        .setting-drawer-index-selectIcon {
          position: absolute;
          top: 0;
          right: 0;
          width: 100%;
          padding-top: 15px;
          padding-left: 24px;
          height: 100%;
          color: #1890ff;
          font-size: 14px;
          font-weight: 700;
        }
      }
    }
    .setting-drawer-theme-color-colorBlock {
      width: 20px;
      height: 20px;
      border-radius: 2px;
      float: left;
      cursor: pointer;
      margin-right: 8px;
      padding-left: 0px;
      padding-right: 0px;
      text-align: center;
      color: #fff;
      font-weight: 700;

      i {
        font-size: 14px;
      }
    }
  }

  .setting-drawer-index-handle {
    position: absolute;
    top: 240px;
    background: #1890ff;
    width: 48px;
    height: 48px;
    right: 300px;
    display: flex;
    justify-content: center;
    align-items: center;
    cursor: pointer;
    pointer-events: auto;
    z-index: 1001;
    text-align: center;
    font-size: 16px;
    border-radius: 4px 0 0 4px;

    i {
      color: rgb(255, 255, 255);
      font-size: 20px;
    }
  }
</style>

<style>
.language-box2-langValue1{
  min-width: 80px !important;
}
</style>
