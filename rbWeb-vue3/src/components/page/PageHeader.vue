<template>
  <div class="page-header">
    <div class="page-header-index-wide">
      <a-breadcrumb class="breadcrumb">
        <a-breadcrumb-item v-for="(item, index) in breadList" :key="index">
          <router-link v-if="item.name != name" :to="{ path: item.path }">
            {{ item.meta.title }}
          </router-link>
          <span v-else>{{ item.meta.title }}</span>
        </a-breadcrumb-item>
      </a-breadcrumb>

      <div class="detail">
        <div class="main" v-if="!$route.meta.hiddenHeaderContent">
          <div class="row">
            <img v-if="logo" :src="logo" class="logo"/>
            <h1 v-if="title" class="title">{{ title }}</h1>
            <div class="action">
              <slot name="action"></slot>
            </div>
          </div>
          <div class="row">
            <div v-if="avatar" class="avatar">
              <a-avatar :src="avatar"/>
            </div>
            <div v-if="this.$slots.content" class="headerContent">
              <slot name="content"></slot>
            </div>
            <div v-if="this.$slots.extra" class="extra">
              <slot name="extra"></slot>
            </div>
          </div>
          <div>
            <slot name="pageMenu"></slot>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<script>
  import Breadcrumb from '@/components/tools/Breadcrumb'

  export default {
    name: "PageHeader",
    components: {
      "s-breadcrumb": Breadcrumb
    },
    props: {
      title: {
        type: String,
        default: '',
        required: false
      },
      breadcrumb: {
        type: Array,
        default: null,
        required: false
      },
      logo: {
        type: String,
        default: '',
        required: false
      },
      avatar: {
        type: String,
        default: '',
        required: false
      }
    },
    data() {
      return {
        name: '',
        breadList: [],
      }
    },
    created() {
      this.getBreadcrumb()
    },
    methods: {
      getBreadcrumb() {

        this.breadList = []
        // this.breadList.push({name: 'index', path: '/dashboard/', meta: {title: '首页'}})

        this.name = this.$route.name
        this.$route.matched.forEach((item) => {
          // item.name !== 'index' && this.breadList.push(item)
          this.breadList.push(item)
        })
      }
    },
    watch: {
      $route() {
        this.getBreadcrumb()
      }
    }
  }
</script>

<style scoped>

  .page-header {
    background: #fff;
    padding: 16px 32px 0;
    border-bottom: 1px solid #e8e8e8;
  }

  .page-header .breadcrumb {
    margin-bottom: 16px;
  }

  .page-header .detail {
    display: flex;
    /*margin-bottom: 16px;*/
  }

  .page-header .detail .avatar {
    flex: 0 1 72px;
    margin: 0 24px 8px 0;
  }

  .page-header .detail .avatar > span {
    border-radius: 72px;
    display: block;
    width: 72px;
    height: 72px;
  }

  .page-header .detail .main {
    width: 100%;
    flex: 0 1 auto;
  }

  .page-header .detail .main .row {
    display: flex;
    width: 100%;
  }

  .page-header .detail .main .row .avatar {
    margin-bottom: 16px;
  }

  .page-header .detail .main .title {
    font-size: 20px;
    font-weight: 500;
    line-height: 28px;
    color: rgba(0,0,0,.85);
    margin-bottom: 16px;
    flex: auto;
  }

  .page-header .detail .main .logo {
    width: 28px;
    height: 28px;
    border-radius: 4px;
    margin-right: 16px;
  }

  .page-header .detail .main .content,
  .page-header .detail .main .headerContent {
    flex: auto;
    color: rgba(0,0,0,.45);
    line-height: 22px;
  }

  .page-header .detail .main .content .link,
  .page-header .detail .main .headerContent .link {
    margin-top: 16px;
    line-height: 24px;
  }

  .page-header .detail .main .content .link a,
  .page-header .detail .main .headerContent .link a {
    font-size: 14px;
    margin-right: 32px;
  }

  .page-header .detail .main .extra {
    flex: 0 1 auto;
    margin-left: 88px;
    min-width: 242px;
    text-align: right;
  }

  .page-header .detail .main .action {
    margin-left: 56px;
    min-width: 266px;
    flex: 0 1 auto;
    text-align: right;
  }

  .page-header .detail .main .action:empty {
    display: none;
  }

  .mobile .page-header .main .row {
    flex-wrap: wrap;
  }

  .mobile .page-header .main .row .avatar {
    flex: 0 1 25%;
    margin: 0 2% 8px 0;
  }

  .mobile .page-header .main .row .content,
  .mobile .page-header .main .row .headerContent {
    flex: 0 1 70%;
  }

  .mobile .page-header .main .row .content .link,
  .mobile .page-header .main .row .headerContent .link {
    margin-top: 16px;
    line-height: 24px;
  }

  .mobile .page-header .main .row .content .link a,
  .mobile .page-header .main .row .headerContent .link a {
    font-size: 14px;
    margin-right: 10px;
  }

  .mobile .page-header .main .row .extra {
    flex: 1 1 auto;
    margin-left: 0;
    min-width: 0;
    text-align: right;
  }

  .mobile .page-header .main .row .action {
    margin-left: unset;
    min-width: 266px;
    flex: 0 1 auto;
    text-align: left;
    margin-bottom: 12px;
  }

  .mobile .page-header .main .row .action:empty {
    display: none;
  }
</style>
