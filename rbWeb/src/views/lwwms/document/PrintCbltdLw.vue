<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="单号">
              <a-input placeholder="请输入单号" v-model="queryParam.ordercode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="库存地点">
              <a-input placeholder="请输库存地点" v-model="queryParam.lgort"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="成本中心">
              <a-input placeholder="请输入成本中心" v-model="queryParam.kostl"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a> -->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handlePrint">{{ $t('打印') }}</a-button>
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button> -->
      <!-- <a-button type="primary" icon="download" @click="handleExportXls('单据表')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload> -->
      <!-- 高级查询区域 -->
      <!-- <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        :scroll="{x:true}"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type:'radio'}"
        :customRow="clickThenSelect"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)">
            下载
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="distribute(record)" v-show="record.statusorder == '已获取'">下发</a>
        </span>
        <span slot="action" slot-scope="text, record">
          <a @click="distribute(record)" v-show="record.statusorder == '已获取'">下发</a>
        </span>

      </a-table>
    </div>

    <a-tabs defaultActiveKey="1">
      <a-tab-pane tab="单据明细" key="1" >
        <CbltdLwDocumentItemList :mainId="selectedMainId" />
      </a-tab-pane>
    </a-tabs>

    <lwDocument-modal ref="modalForm" @ok="modalFormOk"></lwDocument-modal>
  </a-card>
</template>

<script>
  export default {
    name: 'PrintCbltdLw',
    data() {
      return {
        title: '',
        visible: false,
        disableSubmit: false,
        dataArray: []
      }
    },
    methods: {
      show(v) {
        this.visible = true
        console.log(v, '----')
        this.dataArray = v
        // this.$nextTick(() => {
        //   this.$refs.realForm.edit(record)
        // })
      },
      close() {
        this.$emit('close')
        this.visible = false
      },
      handleOk() {
        this.$refs.realForm.submitForm()
      },
      submitCallback() {
        this.$emit('ok')
        this.visible = false
      },
      handleCancel() {
        this.close()
      }
    }
  }
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';
.table {
  border: 1px solid #000;
  width: 100%;
  border-collapse: collapse;
  td {
    border: 1px solid #000;
    text-align: center;
    // padding: 10px;
    width: 4%;
    font-size: 12px;
  }
}
.mgb{
  margin-bottom: 100px;
}
.But {
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: center;
  .input {
    width: 50%;
  }
}

.printBody .item .main .left p {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.printBody .item {
  // margin-left: 20px;
  position: relative;
  // margin-bottom: 200px;
  // width: 100%; //360px  450px
  // width: 360px; //360px  450px
  // height: 200px; // 320

  box-sizing: content-box;
  // border: 1px solid #333;
  padding: 10px;
  border-radius: 5px;
}

.printBody .item2 {
  // margin-left: 20px;
  position: relative;
  margin-bottom: 100px;
  // width: 100%; //360px  450px
  width: 99%; //360px  450px
  height: 200px; // 320

  box-sizing: content-box;
  // border: 1px solid #333;
  padding: 10px;
  border-radius: 5px;
  .main {
    display: flex;
    width: 100%;
    font-size: 14px; // 13px
    font-weight: 600;
    color: #000;
    align-items: center;
    border: 1px solid #000;
    margin: 10px 0;
    text-align: center;
    .code{
      width: 30%;
      text-align: center;
      // border-left: 1px solid #000;
      padding: 10px 0;
      // margin-right: 20px;
    }
    .code1{
      font-size: 100px;
      // padding-bottom: 18px;
    }
    .codeleft{
      width: 70%;
      display: flex;
      flex-direction: column;
      justify-content: center;
      border-right: 1px solid #000;
    }
    .code2{
      border-top: 1px solid #000;
      font-size: 40px;
      // font-weight: 700;
      // height: 15px;
      // padding-top: 8px;
    }
  }
}

/* .printBody .item:nth-child(2) {
  margin-top: 200px;
} */

.printBody .item .main {
  // display: flex;
  width: 100%;
  font-size: 14px; // 13px
  font-weight: 600;
  color: #000;
  align-items: center;
  border: 1px solid #000;
  padding: 10px 0;
  text-align: center;
  .code{
    width: 100%;
    text-align: center;
    padding-bottom: 10px;
    border-bottom: 1px solid #000;
  }
  .code2{
    border-top: 1px solid #000;
    font-weight: 700;
    font-size: 25px;
  }
}

.printBody .item .main .left {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 190px;
  // font-size: 16px;
}

.printBody .item .main .right {
  position: absolute;
  top: 20%;
  // padding-right: 10px;
  right: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  flex: 1;
  // margin-left: 40px;
}
.printBody .item .main .right .qrcode1 p {
  position: relative;
  top: 0;
  right: 15px;
  width: 130px;
  height: 30px;
  line-height: 30px;
  text-align: center;
}
.left .about {
  width: 80%;
  display: flex;
  // margin-bottom: 20px;
  /* margin-bottom: -10px; */
}

.left .about .title {
  width: 90px;  // 60px
}

.left .about .content {
  display: flex;
  flex-direction: column;
  flex: 1;
  font-weight: 400;
}
</style>
