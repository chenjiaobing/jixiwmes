<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('出库单号')">
              <a-input v-model="queryParam.omNo" :placeholder="$t('请输入出库单号')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input v-model="queryParam.attr1" :placeholder="$t('请输入物料件号')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('是否已生成发料')">
              <j-dict-select-tag
                :placeholder="$t('请选择是否已生成发料')"
                v-model="queryParam.isGenerate"
                dictCode="is_select"
              />
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="仓库代码">
                <j-dict-select-tag
                  placeholder="请选择仓库代码"
                  v-model="queryParam.whno"
                  dictCode="conf_wh,wh_name,wh_no"
                />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商代码')">
                <a-input v-model="queryParam.suplyCode" :placeholder="$t('请输入供应商代码')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('操作人')">
                <j-popup
                  v-model="queryParam.operUser_t"
                  field="operUser_t"
                  org-fields="username,realname"
                  dest-fields="operUser,operUser_t"
                  code="sys_user"
                  :multi="false"
                  @input="popupCallback"
                />
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">{{ $t('查询') }}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class="table-operator">
      <a-button type="primary" v-has="'admin:ckAdd'" icon="plus" @click="handleAdd">{{ $t('新增') }}</a-button>
      <a-button type="primary" icon="download" v-has="'admin:ckExp'" @click="handleExportXls('出库主表')">{{
        $t('导出')
      }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import" v-has="'admin:ckImp'">{{ $t('导入') }}</a-button>
      </a-upload>
      <a-button type="primary" icon @click="getFlInfo" v-has="'admin:ckHqJgFl'">{{ $t('获取加工发料') }}</a-button>
      <a-button type="primary" icon @click="generateFlTask" :loading="loading1" v-has="'admin:ckGeFl'">{{
        $t('生成发料任务')
      }}</a-button>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <template #overlay>
          <a-menu>
            <a-menu-item key="1" @click="batchDel">
              <a-icon type="delete" />
              <span>{{ $t('删除') }}</span>
            </a-menu-item>
          </a-menu>
        </template>
        <a-button style="margin-left: 8px">
          <span>{{ $t('批量操作') }}</span>
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>
    <!-- 操作按钮区域 end -->

    <!-- table区域 begin -->
    <div>
      <a-tabs type="card" v-model:activeKey="activeKey">
        <a-tab-pane
          :tab="$t('未完成') + '(' + statusTotal1.wwc + ')'
