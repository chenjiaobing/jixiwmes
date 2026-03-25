<template>
  <a-card class='j-inner-table-wrapper' :bordered='false'>
    <OperateGuidance :wfUrl='imgUrl'></OperateGuidance>
    <!-- 查询区域 begin -->
    <div class='table-page-search-wrapper'>
      <a-form layout='inline'>
        <a-row :gutter='24'>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('出库单号')">
              <a-input v-model='queryParam.omNo' :placeholder="$t('请输入出库单号')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('计划编号')">
              <a-input v-model='queryParam.planNo' :placeholder="$t('请输入计划编号')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('是否已生成发料')">
              <j-dict-select-tag :placeholder="$t('请选择')" v-model='queryParam.isGenerate' dictCode='is_select' />
            </a-form-item>
          </a-col>
          <!--          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('状态')">
              <j-dict-select-tag :placeholder="$t('请选择')" v-model='queryParam.status' dictCode='zhuangtai' />
            </a-form-item>
          </a-col>-->          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('状态')">
              <a-select v-model='queryParam.status' :placeholder="$t('请选择')">
                <a-select-option value='已完成'>已完成</a-select-option>
                <a-select-option value='未完成'>未完成</a-select-option>
                <a-select-option value='已取消'>已取消</a-select-option>
                <a-select-option value='已关闭'>已关闭</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('订单类型')">
              <j-search-select-tag
                type='list'
                v-model='queryParam.omType'
                dict='order_types'
                :placeholder="$t('请输入订单类型')"
              />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('仓库')">
              <a-input v-model='queryParam.whNo' :placeholder="$t('请输入仓库')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('调入仓库')">
              <a-input v-model='queryParam.needDept' :placeholder="$t('请输入调入仓库')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('备注')">
              <a-input v-model='queryParam.remark' :placeholder="$t('请输入备注')" />
            </a-form-item>
          </a-col>
          <a-col :xl='9' :lg='14' :md='12' :sm='24'>
            <a-form-item :label="$t('创建时间')">
              <j-date
                :placeholder="$t('请选择开始日期')"
                class='query-group-cust'
                dateFormat='YYYY-MM-DD HH:mm:ss'
                v-model='queryParam.createTime_begin'
              ></j-date>
              <span class='query-group-split-cust'></span>
              <j-date
                :placeholder="$t('请选择结束日期')"
                class='query-group-cust'
                dateFormat='YYYY-MM-DD HH:mm:ss'
                v-model='queryParam.createTime_end'
              ></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl='3' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('创建人')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.createBy'></a-input>
            </a-form-item>
          </a-col>
          <!-- <template> -->
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('计划行项目')">
               <a-input v-model="queryParam.planId" :placeholder="$t('请输入')"/>
              </a-form-item>
          </a-col>-->
          <!-- </template> -->
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <span class='table-page-search-submitButtons table-operator'>
              <a-button type='primary' icon='search' @click='searchQuery'>{{ $t('查询') }}</a-button>
              <a-button type='primary' icon='reload' @click='searchReset'>{{ $t('重置') }}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>-->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin   v-has="'admin:ckExp'"  v-has="'admin:ckImp'" -->
    <div class='table-operator'>
      <a-button type='primary' v-has="'admin:ckAdd'" icon='plus' @click='handleAdd'>{{ $t('新增') }}</a-button>
      <a-button type='primary' icon='download' @click="handleExportXls('出库主表')">{{ $t('导出') }}</a-button>
      <a-upload
        name='file'
        :show-upload-list='false'
        :multiple='false'
        :headers='tokenHeader'
        :action='importExcelUrl'
        @change='handleImportExcel'
      >
        <a-button type='primary' icon='import'>{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- <a-button type='primary' icon @click='getFlInfo' v-has="'admin:ckHqJgFl'">{{ $t('获取加工发料') }}</a-button> -->
      <a-button type='primary' icon @click='generateFlTask' :loading='loading1' v-has="'admin:ck  GeFl'"
      >{{ $t('生成发料任务') }}
      </a-button>
      <a-button type='primary' icon @click='generateXiajiaTask' :loading='loading1' v-has="'admin:ckGeXIAJIA'"
      >{{ $t('批量下架') }}
      </a-button>
      <a-button type='primary' icon @click='generateJipeiTask' :loading='loading1' v-has="'admin:ckGeJIPEI'"
      >{{ $t('批量归位') }}
      </a-button>
      <a-button type='primary' icon @click='getjiesuo' :loading='loading' v-has="'admin:jiesuo'"
      >{{ $t('交货单解锁') }}
      </a-button>
      <a-button type='primary' icon @click='getsuodin' :loading='loading' v-has="'admin:suodin'"
      >{{ $t('交货单锁定') }}
      </a-button>
      <!-- 高级查询区域 -->
      <j-super-query
        :field-list='superFieldList'
        ref='superQueryModal'
        @handle-super-query='handleSuperQuery'
      ></j-super-query>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete"/>
            <span>{{$t('删除')}}</span>
          </a-menu-item>
        </a-menu></template>
        <a-button>
          <span>批量操作</span>
          <a-icon type="down"/>
        </a-button>
      </a-dropdown>-->
      <a-button v-has="'admin:gm'" type='primary' @click='showModalCJHT' icon>{{ $t('合同签署') }}</a-button>
      <a-button v-has="'admin:hl'" type='primary' @click='showModalHCFJCKD' icon>{{ $t('合成分拣出库单') }}</a-button>
    </div>
    <!-- 操作按钮区域 end -->

    <!-- 分拣出库信息 -->
    <div class='hqts'>
      <a-modal
        id='htqsmodal'
        :form='formHCFJCKD'
        :visible='visibleHCFJCKD'
        @ok='handleOkHCFJCKD'
        @cancel='handleCancelHCFJCKD'
        :confirm-loading='loadingHl'
      >
        <p>分拣出库信息</p>
        <a-form :form='formHCFJCKD' :label-col='labelCol' :wrapper-col='wrapperCol'>
          <a-form-item label='时间'>
            <a-date-picker v-model='formHCFJCKD.pickdate' id='pickdate' />
          </a-form-item>
          <a-form-item label='类型'>
             
            <j-dict-select-tag type='list' v-model='formHCFJCKD.manualautosupply' dict-code='omBinType'
                               :placeholder="$t('请选择')" />
          </a-form-item>
          <a-form-item label='批次' class='language-box2'>
            <j-search-select-tag v-model='formHCFJCKD.batchno' :dict-options='persons' :placeholder="$t('请选择')" />
          </a-form-item>
        </a-form>
      </a-modal>
    </div>

    <!-- 合同签署 -->
    <div class='hqts'>
      <a-modal
        id='htqsmodal'
        width='40%'
        :form='formCJHT'
        :visible='visibleCJHT'
        @ok='handleOkCJHT'
        @cancel='handleCancelCJHT'
      >
        <p>合同签署</p>
        <a-form :form='formCJHT' :label-col='labelCol' :wrapper-col='wrapperCol'>
          <a-form-item label='供应商'>
            <a-input v-model='formCJHT.baseSupplyOne.supplyZhName' disabled placeholder='请输入供应商' />
          </a-form-item>
          <a-form-item label='供应商ID'>
            <a-input v-model='formCJHT.baseSupplyOne.attr2' disabled placeholder='请输入供应商ID' />
          </a-form-item>
          <a-form-item label='项目编号'>
            <a-input v-model='formCJHT.baseSupplyOne.attr3' disabled placeholder='请输入项目编号' />
          </a-form-item>
          <a-form-item label='货主'>
            <a-input v-model='formCJHT.baseSupplyTwo.supplyZhName' disabled placeholder='请输入货主' />
          </a-form-item>
          <a-form-item label='货主ID'>
            <a-input v-model='formCJHT.baseSupplyTwo.attr2' disabled placeholder='请输入货主ID' />
          </a-form-item>
          <a-form-item label='id' hidden>
            <a-input v-model='formCJHT.id' placeholder='id' />
          </a-form-item>
        </a-form>
      </a-modal>
    </div>

    <!-- table区域 begin -->
    <div>
      <a-alert type='info' show-icon style='margin-bottom: 16px'>
        <template #message>
          <span>{{ $t('已选择') }}</span>
          <a style='font-weight: 600; padding: 0 4px'>{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style='margin-left: 24px' @click='onClearSelected' v-has="'admin:ckClear'">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <!--      <a-tabs @change='tabChange' defaultActiveKey='未完成'>
        <a-tab-pane :tab="$t('全部信息')+ '(' + statusTotal1.rckjhtotal + ')" key='全部信息'>-->      <e-table
        heading-code='LwBusiOmList'
        ref='table'
        size='middle'
        bordered
        row-key='id'
        class='j-table-force-nowrap'
        :loading='loading'
        :columns='columns'
        :data-source='dataSource'
        :pagination='ipagination'
        :expanded-row-keys='expandedRowKeys'
        :row-selection='{ selectedRowKeys, onChange: onSelectChange }'
        @expand='handleExpand'
        @change='handleTableChange'
      >
        <!-- 内嵌table区域 begin -->
        <template #expanded-row-render="{ record }">
          <a-tabs tab-position='top' class='infoTabsTable'>
            <a-tab-pane :tab="$t('出库明细表')" key='busiOmInfo' forceRender>
              <busi-om-info-sub-table :record='record' />
            </a-tab-pane>
          </a-tabs>
        </template>
        <!-- 内嵌table区域 end -->

        <template #html-slot="{ text }">
          <div v-html='text'></div>
        </template>

        <template #img-slot="{ text }">
          <span v-if='!text' style='font-size: 12px; font-style: italic'>无图片</span>
          <img
            v-else
            :src='getImgView(text)'
            height='25px'
            alt=''
            style='max-width: 80px; font-size: 12px; font-style: italic'
          />
        </template>

        <template #file-slot="{ text }">
          <span v-if='!text' style='font-size: 12px; font-style: italic'>无文件</span>
          <a-button v-else :ghost='true' type='primary' icon='download' size='small' @click='downloadFile(text)'>
            下载
          </a-button>
        </template>

        <template #action="{ text, record }">
          <!-- <a @click="handleEdit(record)" v-has="'admin:ckEdit'">{{ $t('编辑') }}</a>
              <a-divider type="vertical" v-has="'admin:ckEdit'" /> -->
          <!-- <a-dropdown>
            <a class="ant-dropdown-link">
              <span>更多 <a-icon type="down"/></span>
            </a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
              </a-dropdown>-->
          <!-- <a @click="handleDetail(record)">{{ $t('详情') }}</a> -->
          <!-- <a-divider type="vertical" v-has="'admin:ckPrCko'" /> -->
          <a-dropdown v-has="'admin:ckPrCko'">
            <a class='ant-dropdown-link'>
              打印
              <a-icon type='down' />
            </a>
            <template #overlay><a-menu>
              <a-menu-item v-has="'admin:ckPrCko'">
                <a @click="printOm3(record, 'xsckd')">{{ $t('销售出库单') }}</a>
              </a-menu-item>
              <a-menu-item v-has="'admin:ckPrCko'">
                <a @click="printOm3(record, 'dbd')">{{ $t('调拨单') }}</a>
              </a-menu-item>
              <!-- <a-menu-item v-has="'admin:ckPrCko'">
                    <a @click="printOm(record)">{{ $t('拣货单') }}</a>
                  </a-menu-item> -->
              <a-menu-item v-has="'admin:ckPrCko'">
                <a @click="printOm3(record, 'tld')">{{ $t('退料单') }}</a>
              </a-menu-item>
              <a-menu-item v-has="'admin:ckPrCko'">
                <a @click="printOm3(record, 'jhd')">{{ $t('拣货单') }}</a>
              </a-menu-item>
              <a-menu-item v-has="'admin:ckPrCko'">
                <a @click="printOm3(record, 'lld')">{{ $t('领料单') }}</a>
              </a-menu-item>
              <a-menu-item v-has="'admin:ckPrCko'" v-show="record.omType == 'HQZY'">
                <a @click="printOm4(record, 'lld')">{{ $t('合同') }}</a>
              </a-menu-item>
              <a-menu-item v-has="'admin:ckPrCko'">
                <a @click="printOm3(record, 'hqzy')">{{ $t('货物出库单') }}</a>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
          <!-- <a-divider type="vertical"/> -->
          <!-- <a @click="printOm(record)" v-has="'admin:ckPrCko'">{{ $t('打印拣货单') }}</a> -->
          <!-- <a-divider type="vertical"/> -->
          <!-- <a @click="printOm3(record)" v-has="'admin:ckPrCko'">{{ $t('打印销售出库单') }}</a> -->
          <a-divider type='vertical' v-has="'admin:ckPrCko1'" />
          <a @click='printOm1(record)' v-has="'admin:ckPrCko1'">{{ $t('自定义拣货单') }}</a>
          <a-divider type='vertical' v-has="'admin:SortOutPrint'" />
          <a @click='printExpress(record)' v-has="'admin:SortOutPrint'">{{ $t('打印面单') }}</a>
          <a-divider type='vertical' v-has="'admin:SortOutPrint'" />
          <a @click='printSortOut(record)' v-has="'admin:SortOutPrint'">{{ $t('打印批次单') }}</a>
          <!-- v-has="'admin:PrePackageTag'" -->
          <a-divider type='vertical' v-if="record.omType == 'ybjh'" />
          <a @click='printOm2(record)' v-if="record.omType == 'ybjh'">{{ $t('打印预包标签') }}</a>
          <a-divider type='vertical' />
          <a-popconfirm :title="$t('确定编辑?')" @confirm='() => handleEdit(record)'>
            <a v-has="'admin:ckEdit'">{{ $t('编辑') }}</a>
          </a-popconfirm>
          <a-divider type='vertical' />
          <a @click='handleDetail(record)'>{{ $t('详情') }}</a>
          <a-divider type='vertical' v-has="'admin:ckCck'" />
          <a-popconfirm :title="$t('确定取消吗?')" @confirm='() => handleDelete(record.id)'>
            <a v-has="'admin:ckCck'">{{ $t('取消') }}</a>
          </a-popconfirm>
          <!--          <a v-has="'admin:ckEdit'" @click="handleEdit(record)">{{ $t('编辑') }}</a>-->
          <a-divider type='vertical' v-has="'admin:ckCck'" />
          <a-popconfirm :title="$t('确定关闭吗?')" @confirm='() => handleClose(record)'>
            <a v-has="'admin:ckCck'">{{ $t('关闭') }}</a>
          </a-popconfirm>
        </template>
      </e-table>
      <!--        </a-tab-pane>
        <a-tab-pane :tab="$t('未完成') + '(' + statusTotal1.wwc + ')" key="未完成">
          <e-table
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :expandedRowKeys="expandedRowKeys"
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand"
            @change="handleTableChange"
          >
            &lt;!&ndash; 内嵌table区域 begin &ndash;&gt;
            <template slot="expandedRowRender" slot-scope="record">
              <a-tabs tabPosition="top" class="infoTabsTable">
                <a-tab-pane :tab="$t('出库明细表')" key="busiOmInfo" forceRender>
                  <busi-om-info-sub-table :record="record" />
                </a-tab-pane>
              </a-tabs>
            </template>
            &lt;!&ndash; 内嵌table区域 end &ndash;&gt;

            <template slot="htmlSlot" slot-scope="text">
              <div v-html="text"></div>
            </template>

            <template slot="imgSlot" slot-scope="text">
              <div style="font-size: 12px; font-style: italic">
                <span v-if="!text">{{ $t('无图片') }}</span>
                <img v-else :src="getImgView(text)" alt style="max-width: 80px; height: 25px" />
              </div>
            </template>

            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
              <a-button
                v-else
                ghost
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:ckDwLoad'"
              >
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              &lt;!&ndash; <a @click="handleEdit(record)" v-has="'admin:ckEdit'">{{ $t('编辑') }}</a>
              <a-divider type="vertical" v-has="'admin:ckEdit'" /> &ndash;&gt;
              &lt;!&ndash; <a-dropdown>
            <a class="ant-dropdown-link">
              <span>更多 <a-icon type="down"/></span>
            </a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
              </a-dropdown>&ndash;&gt;
              &lt;!&ndash; <a @click="handleDetail(record)">{{ $t('详情') }}</a> &ndash;&gt;
              &lt;!&ndash; <a-divider type="vertical" v-has="'admin:ckPrCko'" /> &ndash;&gt;
              <a-dropdown  v-has="'admin:ckPrCko'">
                <a class="ant-dropdown-link"> 打印 <a-icon type="down" /> </a>
                <a-menu slot="overlay">
                  <a-menu-item  v-has="'admin:ckPrCko'">
                    <a @click="printOm3(record,'xsckd')">{{ $t('销售出库单') }}</a>
                  </a-menu-item>
                  <a-menu-item  v-has="'admin:ckPrCko'">
                    <a @click="printOm3(record,'dbd')">{{ $t('调拨单') }}</a>
                  </a-menu-item>
                  &lt;!&ndash; <a-menu-item v-has="'admin:ckPrCko'">
                    <a @click="printOm(record)">{{ $t('拣货单') }}</a>
                  </a-menu-item> &ndash;&gt;
                  <a-menu-item v-has="'admin:ckPrCko'">
                    <a @click="printOm3(record,'tld')">{{ $t('退料单') }}</a>
                  </a-menu-item>
                   <a-menu-item v-has="'admin:ckPrCko'">
                    <a @click="printOm3(record,'jhd')">{{ $t('拣货单') }}</a>
                  </a-menu-item>
                  <a-menu-item v-has="'admin:ckPrCko'">
                    <a @click="printOm3(record,'lld')">{{ $t('领料单') }}</a>
                  </a-menu-item>
                </a-menu>
              </a-dropdown>
              &lt;!&ndash; <a-divider type="vertical"/> &ndash;&gt;
              &lt;!&ndash; <a @click="printOm(record)" v-has="'admin:ckPrCko'">{{ $t('打印拣货单') }}</a> &ndash;&gt;
              &lt;!&ndash; <a-divider type="vertical"/> &ndash;&gt;
              &lt;!&ndash; <a @click="printOm3(record)" v-has="'admin:ckPrCko'">{{ $t('打印销售出库单') }}</a> &ndash;&gt;
              <a-divider type="vertical" v-has="'admin:ckPrCko1'" />
              <a @click="printOm1(record)" v-has="'admin:ckPrCko1'">{{ $t('自定义拣货单') }}</a>
              <a-divider type="vertical" v-has="'admin:SortOutPrint'" />
              <a @click="printExpress(record)" v-has="'admin:SortOutPrint'">{{ $t('打印面单') }}</a>
              <a-divider type="vertical" v-has="'admin:SortOutPrint'" />
              <a @click="printSortOut(record)" v-has="'admin:SortOutPrint'">{{ $t('打印批次单') }}</a>
              &lt;!&ndash; v-has="'admin:PrePackageTag'" &ndash;&gt;
              <a-divider type="vertical" v-if="record.omType == 'ybjh'" />
              <a @click="printOm2(record)" v-if="record.omType == 'ybjh'">{{ $t('打印预包标签') }}</a>
              <a-divider type="vertical" v-has="'admin:ckCck'" />
              <a-popconfirm :title="$t('确定取消吗?')" @confirm="() => handleDelete(record.id)">
                <a v-has="'admin:ckCck'">{{ $t('取消') }}</a>
              </a-popconfirm>
              <a-divider type="vertical" />
              <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
              <a-divider type="vertical" v-has="'admin:ckCck'" />
              <a-popconfirm :title="$t('确定关闭吗?')" @confirm="() => handleClose(record)">
                <a v-has="'admin:ckCck'">{{ $t('关闭') }}</a>
              </a-popconfirm>
            </template>
          </e-table>
        </a-tab-pane>
        <a-tab-pane :tab="$t('已完成') + '(' + statusTotal1.ywc + ')" key="已完成">
          <e-table
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :expandedRowKeys="expandedRowKeys"
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand"
            @change="handleTableChange"
          >
            &lt;!&ndash; 内嵌table区域 begin &ndash;&gt;
            <template slot="expandedRowRender" slot-scope="record">
              <a-tabs tabPosition="top">
                <a-tab-pane :tab="$t('出库明细表')" key="busiOmInfo" forceRender>
                  <busi-om-info-sub-table :record="record" />
                </a-tab-pane>
              </a-tabs>
            </template>
            &lt;!&ndash; 内嵌table区域 end &ndash;&gt;

            <template slot="action" slot-scope="text, record">
              <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
              <a-divider type="vertical" />
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              <a-divider type="vertical" />
              <a-dropdown  >
                <a class="ant-dropdown-link"> 打印 <a-icon type="down" /> </a>
                <a-menu slot="overlay">
                  <a-menu-item  v-has="'admin:ckPrCko'">
                    <a @click="printOm3(record,'xsckd')">{{ $t('销售出库单') }}</a>
                  </a-menu-item>
                  <a-menu-item  v-has="'admin:ckPrCko'">
                    <a @click="printOm3(record,'dbd')">{{ $t('调拨单') }}</a>
                  </a-menu-item>
                  <a-menu-item v-has="'admin:ckPrCko'">
                    <a @click="printOm(record)">{{ $t('拣货单') }}</a>
                  </a-menu-item>
                  <a-menu-item v-has="'admin:ckPrCko'">
                    <a @click="printOm3(record,'tld')">{{ $t('退料单') }}</a>
                  </a-menu-item>
                   <a-menu-item v-has="'admin:ckPrCko'">
                    <a @click="printOm3(record,'jhd')">{{ $t('拣货单') }}</a>
                  </a-menu-item>
                  <a-menu-item v-has="'admin:ckPrCko'">
                    <a @click="printOm3(record,'lld')">{{ $t('领料单') }}</a>
                  </a-menu-item>
                </a-menu>
              </a-dropdown>
              &lt;!&ndash; <a-divider type="vertical" />
            <a-popconfirm title="确定取消出库吗?" @confirm="() => handleDelete(record.id)">
             <a>取消出库</a>
          </a-popconfirm> &ndash;&gt;
            </template>
          </e-table>
        </a-tab-pane>
        <a-tab-pane :tab="$t('部分取消') + '(' + statusTotal1.bfqx + ')" key="部分取消">
          <e-table
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :expandedRowKeys="expandedRowKeys"
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand"
            @change="handleTableChange"
          >
            <template slot="imgSlot" slot-scope="text">
              <div style="font-size: 12px; font-style: italic">
                <span v-if="!text">{{ $t('无图片') }}</span>
                <img v-else :src="getImgView(text)" alt style="max-width: 80px; height: 25px" />
              </div>
            </template>

            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
              <a-button
                v-else
                ghost
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:ckDwLoad'"
              >
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              &lt;!&ndash; <a @click="handleEdit(record)">{{$t('编辑')}}</a>
              <a-divider type="vertical" /> &ndash;&gt;
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              &lt;!&ndash; <a-divider type="vertical" />
              <a-popconfirm title="确定取消出库吗?" @confirm="() => handleDelete(record.id)">
                <a>取消出库</a>
              </a-popconfirm> &ndash;&gt;
            </template>
          </e-table>
        </a-tab-pane>
        <a-tab-pane :tab="$t('已取消') + '(' + statusTotal1.yqx + ')" key="已取消">
          <e-table
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :expandedRowKeys="expandedRowKeys"
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand"
            @change="handleTableChange"
          >
            <template slot="imgSlot" slot-scope="text">
              <div style="font-size: 12px; font-style: italic">
                <span v-if="!text">{{ $t('无图片') }}</span>
                <img v-else :src="getImgView(text)" alt style="max-width: 80px; height: 25px" />
              </div>
            </template>

            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
              <a-button
                v-else
                ghost
                type="primary"
                icon="download"
                size="small"
                @click="downloadFile(text)"
                v-has="'admin:ckDwLoad'"
              >
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot="action" slot-scope="text, record">
              &lt;!&ndash; <a @click="handleEdit(record)">{{$t('编辑')}}</a>
              <a-divider type="vertical" /> &ndash;&gt;
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              &lt;!&ndash; <a-divider type="vertical" />
              <a-popconfirm title="确定取消出库吗?" @confirm="() => handleDelete(record.id)">
                <a>取消出库</a>
              </a-popconfirm> &ndash;&gt;
            </template>
          </e-table>
        </a-tab-pane>
        <a-tab-pane :tab="$t('已关闭') + '(' + statusTotal1.ygb + ')" key="已关闭">
          <e-table
            ref="table"
            size="middle"
            bordered
            rowKey="id"
            class="j-table-force-nowrap"
            :loading="loading"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :expandedRowKeys="expandedRowKeys"
            :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
            @expand="handleExpand"
            @change="handleTableChange"
          >
            <template slot="action" slot-scope="text, record">
              &lt;!&ndash; <a @click="handleEdit(record)">{{$t('编辑')}}</a>
              <a-divider type="vertical" /> &ndash;&gt;
              <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              &lt;!&ndash; <a-divider type="vertical" />
              <a-popconfirm title="确定取消出库吗?" @confirm="() => handleDelete(record.id)">
                <a>取消出库</a>
              </a-popconfirm> &ndash;&gt;
            </template>
          </e-table>
        </a-tab-pane>
      </a-tabs>-->    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <printXSCKD ref='printxsckd' />
    <printTLD ref='printtld' />
    <printJHD2 ref='printJHD2' />
    <printJHD3 ref='printJHD3' />
    <printJHD ref='printjhd' />
    <printDBD ref='printdbd' />
    <printLLD ref='printlld' />
    <printHQZY ref='printhqzy' />
    <print ref='print' />
    <SortOutPrint ref='SortOutPrint' />
    <printExpressOrd ref='printExpressOrd' />
    <PrePackageTag ref='PrePackageTag' />
    <busi-om-modal ref='modalForm' @ok='modalFormOk' />
    <busi-om-ck-modal ref='modalForm1' @close='refresh' @ok='modalFormOk' />
  </a-card>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiOmModal from './modules/BusiOmModal'
import BusiOmCkModal from './modules/BusiOmCkModal'
import BusiOmInfoSubTable from './subTables/BusiOmInfoSubTable'
import '@/assets/less/TableExpand.less'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
import print from '@/components/print/print'
import SortOutPrint from '@/components/print/SortOutPrint'
import printExpressOrd from '@/components/print/printExpressOrd'
import printXSCKD from './modules/printXSCKD'
import printDBD from './modules/printDBD'
import printTLD from './modules/printtld'
import printJHD from './modules/printJHD'
import printLLD from './modules/printLLD'
import printJHD2 from './modules/printJHD2'
import printJHD3 from './modules/printJHD3'
import printHQZY from './modules/printHQZY'
import PrePackageTag from '@/components/print/PrePackageTag'
import { dat } from '../../wms/modeling/js/dat.gui.min'

// 使用mixin
const {
  dataSource, ipagination, loading, selectedRowKeys, queryParam, superFieldList,
  tokenHeader, tableRef, modalFormRef, superQueryModalRef,
  searchQuery, searchReset, handleToggleSearch, handleAdd, handleEdit,
  handleDelete, handleDetail, handleExportXls, handleImportExcel,
  modalFormOk, handleSuperQuery, batchDel, onClearSelected,
  onSelectChange, handleTableChange, getImgView, downloadFile,
  selectionRows, loadData, getQueryParams
} = JeecgListMixin()

// 组件引用
const modalForm = ref(null)
const modalForm1 = ref(null)
const printxsckd = ref(null)
const printtld = ref(null)
const printJHD2 = ref(null)
const printJHD3 = ref(null)
const printjhd = ref(null)
const printdbd = ref(null)
const printlld = ref(null)
const printhqzy = ref(null)
const printRef = ref(null)
const SortOutPrint = ref(null)
const printExpressOrd = ref(null)
const PrePackageTag = ref(null)
const superQueryModal = ref(null)

// 响应式数据
const loadingHl = ref(false)
const selectedPerson = ref('')
const isLoading = ref(false)
const persons = ref([])
const linkNo = ref('')
const linkType = ref('HT')
const formData = ref({
  userId: ''
})
const formCJHT = ref({
  baseSupplyOne: {
    attr2: '',
    attr3: '',
    supplyZhName: ''
  },
  baseSupplyTwo: {
    attr2: '',
    attr3: '',
    supplyZhName: ''
  }
})
const formHCFJCKD = ref({})
const labelCol = ref({
  xs: { span: 28 },
  sm: { span: 5 }
})
const wrapperCol = ref({
  xs: { span: 28 },
  sm: { span: 12 }
})
const visibleCJHT = ref(false)
const visibleHCFJCKD = ref(false)
const visibleSCHTQS = ref(false)
const description = ref('出库主表列表管理页面')
const imgUrl = ref('')
const total = ref('0')
const disableMixinCreated = ref(true)
const loading1 = ref(false)
const expandedRowKeys = ref([])
const statusTotal1 = ref({})
const busiOm = ref({})
const Ids = ref([])

// 表头配置
const columns = ref([
  {
    title: $t('操作'),
    dataIndex: 'action',
    align: 'center',
    fixed: "left",
    slots: { customRender: 'action' }
  },
  {
    title: $t('创建日期'),
    align: 'center',
    dataIndex: 'createTime'
  },
  {
    title: $t('仓库'),
    align: 'center',
    dataIndex: 'whNo'
  },
  {
    title: $t('出库单号'),
    align: 'center',
    dataIndex: 'omNo'
  },
  {
    title: $t('是否已生成发料'),
    align: 'center',
    dataIndex: 'isGenerate_dictText'
  },
  {
    title: $t('订单类型'),
    align: 'center',
    dataIndex: 'omType_dictText'
  },
  {
    title: $t('要求交货时间'),
    align: 'center',
    dataIndex: 'endTime'
  },
  {
    title: $t('发料时间'),
    align: 'center',
    dataIndex: 'planTime'
  },
  {
    title: $t('计划编号'),
    align: 'center',
    dataIndex: 'planNo'
  },
  {
    title: $t('计划行项目'),
    align: 'center',
    dataIndex: 'planId'
  },
  {
    title: $t('货品ID数量'),
    align: 'center',
    dataIndex: 'numberOfGoods'
  },
  {
    title: $t('产品数量'),
    align: 'center',
    dataIndex: 'numberOfProduct'
  },
  {
    title: $t('订单数量'),
    align: 'center',
    dataIndex: 'numberOfOrder'
  },
  {
    title: $t('产品链路名称'),
    align: 'center',
    dataIndex: 'productLink'
  },
  {
    title: $t('状态'),
    align: 'center',
    dataIndex: 'status'
  },
  {
    title: $t('出库类型'),
    align: 'center',
    dataIndex: 'outmType'
  },
  {
    title: $t('优先级'),
    align: 'center',
    dataIndex: 'priority_dictText'
  },
  {
    title: $t('附件'),
    align: 'center',
    dataIndex: 'attr3',
    slots: { customRender: 'fileSlot' }
  },
  {
    title: $t('车型'),
    align: 'center',
    dataIndex: 'motorcyCle'
  },
  {
    title: $t('车牌号'),
    align: 'center',
    dataIndex: 'carNumber'
  },
  {
    title: $t('联系方式'),
    align: 'center',
    dataIndex: 'contAct'
  },
  {
    title: $t('备注'),
    align: 'center',
    dataIndex: 'remark'
  },
  {
    title: $t('创建人'),
    align: 'center',
    dataIndex: 'createBy_dictText'
  },
  {
    title: $t('调入仓库'),
    align: 'center',
    dataIndex: 'needDept'
  }
])

// URL配置
const url = {
  list: '/busi/busiOm/list',
  delete: '/busi/busiOm/delete',
  getStatusTotal: '/busi/busiOm/getStatusTotal',
  deleteBatch: '/busi/busiOm/deleteBatch',
  exportXlsUrl: '/busi/busiOm/exportXls',
  importExcelUrl: '/busi/busiOm/importExcel',
  list1: '/busi/busiOm/queryBusiOmInfoByMainId',
  getBusiOmPrintInfoUrl: '/busi/busiOm/getBusiOmPrintInfo',
  cfca3201: 'busi/busiOm/cfca3201',
  cfca3203: 'busi/busiOm/cfca3203',
  queryBusiOmAndSupply: 'busi/busiOm/queryBusiOmAndSupply',
  updateByIdBusiOm: 'busi/busiOm/updateByIdBusiOm'
}

// 计算属性
const importExcelUrl = computed(() => {
  return window._CONFIG['domianURL'] + url.importExcelUrl
})

// 监听
watch(() => formHCFJCKD.value.manualautosupply, () => {
  console.log('manualautosupply:', formHCFJCKD.value)
  persons.value = []
  changePickdate()
})

// 方法定义
const changePickdate = () => {
  postAction('/Hl/supplyPlan/queryBatchNo', formHCFJCKD.value).then((res) => {
    if (res.code == 200) {
      console.success(res.message)
      fetchPersons(res.result)
    } else {
      console.error(res.message)
    }
    console.log(res)
  })
}

const fetchPersons = (data) => {
  isLoading.value = true
  // 发起异步请求获取人员数据
  // 这里使用setTimeout模拟异步请求的延迟
  setTimeout(() => {
    console.log('23423423', data)
    let arr = []
    data.map((item, index) => {
      arr.push({
        value: item.batchno,
        text: item.batchno
      })
    })
    persons.value = arr
    isLoading.value = false
  }, 1000)
}

const handleDropdownVisibleChange = (visible) => {
  if (visible && persons.value.length === 0) {
    fetchPersons()
  }
}

const showModalHCFJCKD = () => {
  visibleHCFJCKD.value = true
}

const handleOkHCFJCKD = () => {
  loadingHl.value = true
  // 处理确定按钮点击事件
  postAction('/Hl/supplyPlan/transitionOm', formHCFJCKD.value).then((res) => {
    if (res.code == 200) {
      loadingHl.value = false
      console.success(res.message)
      visibleHCFJCKD.value = false
      loadData()
    } else {
      loadingHl.value = false
      console.error(res.message)
    }
    console.log(res)
  })
}

const handleCancelHCFJCKD = () => {
  // 处理取消按钮点击事件
  visibleHCFJCKD.value = false
}

const printOm4 = (e) => {
  if (e.omType != 'HQZY') {
    console.warn($t('非货权转移'))
    return
  }
  printJHD3.value.show(e)
}

const showModalCJHT = () => {
  if (!selectionRows.value || selectionRows.value.length == 0) {
    console.warn($t('请至少选择一条数据'))
    return
  }
  if (selectionRows.value[0].omType != 'HQZY') {
    console.warn($t('货权转移才可签署合同'))
    return
  }
  visibleCJHT.value = true
}

const handleOkCJHT = () => {
  // 处理确定按钮点击事件
  postAction(url.updateByIdBusiOm, busiOm.value).then((res) => {
    if (res.code == 200) {
      console.success(res.message)
      loadData()
      onClearSelected()
    } else {
      console.error(res.message)
    }
    console.log(res)
  })
  visibleCJHT.value = false
}

const handleCancelCJHT = () => {
  // 处理取消按钮点击事件
  visibleCJHT.value = false
}

const changeGetSupply = (id) => {
  formCJHT.value.id = id
  let params = formCJHT.value
  getAction(url.queryBusiOmAndSupply, params).then((res) => {
    if (res.success) {
      console.log(res)
      if (res.result.baseSupplyOne) {
        formCJHT.value = res.result
        linkNo.value = formCJHT.value.baseSupplyTwo.attr2
        formData.value.userId = formCJHT.value.baseSupplyOne.attr2
      }
    }
  })
}

const statusTotal = () => {
  getAction(url.getStatusTotal, {}).then((res) => {
    if (res.success) {
      statusTotal1.value = res.result
    }
  })
}

const printOm3 = (record, type) => {
  var params = getQueryParams() //查询条件
  params.omNo = record.omNo
  params.type = type
  getAction(url.getBusiOmPrintInfoUrl, params).then((res) => {
    if (res.success) {
      if (type == 'xsckd') {
        printxsckd.value.show(res.result)
      } else if (type == 'dbd') {
        printdbd.value.show(res.result)
      } else if (type == 'tld') {
        printtld.value.show(res.result)
      } else if (type == 'jhd') {
        printjhd.value.show(res.result)
      } else if (type == 'lld') {
        printlld.value.show(res.result)
      } else if (type == 'htmb') {
        printlld.value.show(res.result)
      } else if (type == 'hqzy') {
        console.log('货权转移--', res.result)
        printhqzy.value.show(res.result)
      }
    }
    if (res.code === 510) {
      console.warn(res.message)
    }
  })
}

const printOm = (record) => {
  printRef.value.show('om', record.omNo)
}

const printOm1 = (record) => {
  let url = 
    window._CONFIG['domianURL'] +
    '/jmreport/view/818714644574883840?dataId=' +
    record.omNo +
    '&token=' +
    tokenHeader.value['X-Access-Token']
  window.open(url)
}

const printSortOut = (record) => {
  SortOutPrint.value.show('ecfj', record.omNo)
}

const printExpress = (record) => {
  printExpressOrd.value.show('ecfj', record.omNo)
}

const deWeight = (arr) => {
  for (var i = 0; i < arr.length - 1; i++) {
    for (var j = i + 1; j < arr.length; j++) {
      if (arr[i].expressNo == arr[j].expressNo) {
        arr.splice(j, 1)
        j--
      }
    }
  }
  return arr
}

const printOm2 = async (record) => {
  let arrIt = []
  await getAction('/busi/busiTaskIm/list2', {
    taskType: 'fanbao',
    linkNo: record.omNo,
    pageNo: 1,
    pageSize: 10000
  }).then((res) => {
    let arr = deWeight(JSON.parse(JSON.stringify(res.result.records)))
    arr.map((item, index) => {
      let obj = {
        expressNo: item.stackNo,
        omNo: record.omNo,
        list: []
      }
      res.result.records.map((v, i) => {
        if (obj.expressNo == v.stackNo) {
          obj.list.push({
            goodsName: '11508-02A',
            goodsNo: '11508-02A',
            num: v.taskNum
          })
        }
      })
      arrIt.push(obj)
    })
  })
  PrePackageTag.value.show(arrIt)
}

const initDictConfig = () => {
}

const refresh = () => {
  console.log('aaaaaaaaaaa')
  loadData()
}

const getSuperFieldList = () => {
  let fieldList = []
  fieldList.push({ type: 'string', value: 'omNo', text: '出库单号', dictCode: '' })
  fieldList.push({ type: 'string', value: 'planNo', text: '计划编号', dictCode: '' })
  fieldList.push({ type: 'string', value: 'omType', text: '订单类型', dictCode: '' })
  fieldList.push({ type: 'string', value: 'status', text: '状态', dictCode: '' })
  fieldList.push({ type: 'string', value: 'priority', text: '优先级', dictCode: '' })
  fieldList.push({ type: 'string', value: 'motorcyCle', text: '车型', dictCode: '' })
  fieldList.push({ type: 'string', value: 'carNumber', text: '车牌号', dictCode: '' })
  fieldList.push({ type: 'string', value: 'contAct', text: '联系方式', dictCode: '' })
  fieldList.push({ type: 'string', value: 'needDept', text: '调入仓库', dictCode: '' })
  fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
  superFieldList.value = fieldList
}

const generateFlTask = () => {
  // 生成发料任务逻辑
}

const generateXiajiaTask = () => {
  // 批量下架逻辑
}

const generateJipeiTask = () => {
  // 批量归位逻辑
}

const getjiesuo = () => {
  // 交货单解锁逻辑
}

const getsuodin = () => {
  // 交货单锁定逻辑
}

const handleClose = (record) => {
  getAction('/busi/busiOm/close', { id: record.id }).then((res) => {
    if (res.success) {
      console.success(res.message)
      loadData()
    }
  })
}

// 生命周期
onMounted(() => {
  getSuperFieldList()
  getOperateList('wms/busi/BusiOmList').then((res) => {
    imgUrl.value = res
  })
  loadData()
})
</script>
<style lang='less' scoped>
@import '~@assets/less/common.less';
</style>