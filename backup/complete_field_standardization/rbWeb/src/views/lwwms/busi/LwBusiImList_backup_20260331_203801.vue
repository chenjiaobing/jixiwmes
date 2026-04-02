<template>
  <a-card class='j-inner-table-wrapper' :bordered='false'>
    <!-- <OperateGuidance :wfUrl="imgUrl"></OperateGuidance> -->
    <!-- 查询区域 begin -->
    <div class='table-page-search-wrapper'>
      <a-form layout='inline'>
        <a-row :gutter='24'>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('收货计划单号')">
              <a-input v-model='queryParam.imNo' :placeholder="$t('请输入收货计划单号')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('订单类型')">
              <a-input v-model='queryParam.orderType' :placeholder="$t('请输入订单类型')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('车牌号')">
              <a-input v-model='queryParam.carNo' :placeholder="$t('请输入车牌号')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('供应商代码')">
              <a-input v-model='queryParam.supplierCode' :placeholder="$t('请输入供应商代码')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('供应商名称')">
              <a-input v-model='queryParam.supplierName' :placeholder="$t('请输入供应商名称')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('仓库')">
              <a-input v-model='queryParam.whNo' :placeholder="$t('请输入仓库')" />
            </a-form-item>
          </a-col>
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('采购订单号')">
              <a-input v-model="queryParam.cusNo" :placeholder="$t('请输入')" />
            </a-form-item>
          </a-col> -->
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('oms单号')">
              <a-input v-model="queryParam.omsOrderid" :placeholder="$t('请输入')" />
            </a-form-item>
          </a-col> -->
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('理货状态')">
              <a-input v-model='queryParam.state' :placeholder="$t('请输入理货状态')" />
            </a-form-item>
          </a-col>
          <!--          <template v-if="toggleSearchStatus">-->
          <a-col :xl='3' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('状态')">
              <a-input v-model='queryParam.status' :placeholder="$t('请输入状态')" />
            </a-form-item>
          </a-col>
          <a-col :xl='3' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('创建人')">
              <a-input v-model='queryParam.createBy' :placeholder="$t('请输入')" />
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('备注')">
              <a-input v-model='queryParam.cusNo' :placeholder="$t('请输入')" />
            </a-form-item>
          </a-col>
          <!--          </template>-->
          <a-col :xl='10' :lg='14' :md='12' :sm='24'>
            <a-form-item :label="$t('创建日期')">
              <j-date
                :placeholder="$t('请选择开始日期')"
                class='query-group-cust'
                format='HH:mm:ss'
                v-model='queryParam.createTime_begin'
              ></j-date>
              <span class='query-group-split-cust'></span>
              <j-date
                :placeholder="$t('请选择结束日期')"
                class='query-group-cust'
                format='HH:mm:ss'
                v-model='queryParam.createTime_end'
              ></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl='10' :lg='14' :md='12' :sm='24'>
            <a-form-item :label="$t('实际到货时间')">
              <j-date
                :placeholder="$t('请选择开始日期')"
                class='query-group-cust'
                format='HH:mm:ss'
                v-model='queryParam.actTime_begin'
              ></j-date>
              <span class='query-group-split-cust'></span>
              <j-date
                :placeholder="$t('请选择结束日期')"
                class='query-group-cust'
                format='HH:mm:ss'
                v-model='queryParam.actTime_end'
              ></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl='3' :lg='7' :md='8' :sm='24'>
            <span class='table-page-search-submitButtons table-operator'>
              <a-button type='primary' icon='search' @click='searchQuery'>{{ $t('查询') }}</a-button>
              <a-button type='primary' icon='reload' @click='searchReset'>{{ $t('重置') }}</a-button>
              <!--              <a @click="handleToggleSearch" style="margin-left: 8px">
                              <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                              <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
                            </a>-->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class='table-operator'>
      <a-button type='primary' v-has="'admin:rukuAdd'" icon='plus' @click='handleAdd'>{{ $t('新增') }}</a-button>
      <a-button type='primary' v-has="'admin:HL'" icon='hdd' @click='handleActNuRuAndNuRu'>{{ $t('确认到货') }}
      </a-button>
      <a-button type='primary' v-has="'admin:HL'" icon='inbox' @click='handleShangjia'>{{ $t('确认上架') }}</a-button>
      <a-button type='primary' v-has="'admin:HL'" icon='fork' @click='handleBackLMS'>{{ $t('上架反馈LMS') }}</a-button>
      <a-button type='primary' icon @click='hechengrukudan' :loading='loading1' v-has="'admin:rkHeBing'">{{ $t('合成入库单') }}</a-button>
      <a-button type='primary'
                v-has="'admin:rukuExp'"
                icon='download' @click="handleExportXls1('入库主表')">{{ $t('导出') }}
      </a-button>
      <a-button type='primary' v-has="'admin:rukuExp'" icon='download' @click="handleExportXls1('入库模板')">{{
          $t('导出模板')
        }}
      </a-button>
      <a-upload
        name='file'
        :showUploadList='false'
        :multiple='false'
        :headers='tokenHeader'
        :action='importExcelUrlall'
        @change='handleImportExcel'
      >
        <a-button type='primary' v-has="'admin:rukuImp'" icon='import'>{{ $t('只导入订单') }}</a-button>
      </a-upload>
      <a-upload
        name='file'
        :showUploadList='false'
        :multiple='false'
        :headers='tokenHeader'
        :action='importExcelUrl'
        @change='handleImportExcel'
      >
        <a-button type='primary' v-has="'admin:rukuImp'" icon='import'>{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- <a-button type="primary" icon @click="getBuyOrder" v-has="'admin:rukuCgo'">{{ $t('采购订单') }}</a-button> -->
      <!-- <a-button type="primary" icon @click="getYuekuTask" v-has="'admin:YuekuTask'">{{ $t('越库信息') }}</a-button>
      <a-button type="primary" icon @click="getWorkInfo" v-has="'admin:rukuJg'">{{ $t('加工信息') }}</a-button>
      <a-button type="primary" icon @click="returnRepair('2')" v-has="'admin:rukuLpFxRk'">{{ $t('良品返修入库') }}</a-button>
      <a-button type="primary" icon @click="returnRepair('4')" v-has="'admin:rukuBlpFxRk'">{{ $t('不良品返修入库') }}</a-button>
      <a-button type="primary" icon @click="returnRepair('9')" v-has="'admin:rukuLpThRk'">{{ $t('良品退货入库') }}</a-button>
      <a-button type="primary" icon @click="returnRepair('10')" v-has="'admin:rukuBlpThRk'">{{ $t('不良品退货入库') }}</a-button> -->
      <!-- <a-button type="primary" icon @click="generatePlanTask">生成计划任务</a-button> -->
      <!-- 高级查询区域 -->
      <!-- <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query> -->
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete"/>
            <span>{{$t('删除')}}</span>
          </a-menu-item>
        </a-menu>
        <a-button>
          <span>批量操作</span>
          <a-icon type="down"/>
        </a-button>
      </a-dropdown>-->
    </div>
    <!-- 操作按钮区域 end -->
    <div>

    </div>

    <!-- table区域 begin -->
    <div>
      <a-alert type='info' showIcon style='margin-bottom: 16px'>
        <template slot='message'>
          <span>{{ $t('已选择') }}</span>
          <a style='font-weight: 600; padding: 0 4px'>{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style='margin-left: 24px' @click='onClearSelected' v-has="'admin:rukuClear'">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <a-tabs @change='tabChange' defaultActiveKey='未完成'>
        <a-tab-pane :tab="$t('未完成') + '(' + statusTotal1.wwc + ')'" key='未完成'>
          <e-table
            headingCode='LwBusiImList'
            ref='table'
            size='middle'
            bordered
            rowKey='id'
            class='j-table-force-nowrap'
            :loading='loading'
            :columns='columns'
            :dataSource='dataSource'
            :pagination='ipagination'
            :expandedRowKeys='expandedRowKeys'
            :rowSelection='{ selectedRowKeys, onChange: onSelectChange }'
            @expand='handleExpand'
            @change='handleTableChange'
          >
            <!-- 内嵌table区域 begin    -->
            <!-- :scroll="{x:true}" -->
            <template slot='expandedRowRender' slot-scope='record'>
              <a-tabs tabPosition='top'>
                <a-tab-pane :tab="$t('入库详细表')" key='busiImInfo' forceRender>
                  <busi-im-info-sub-table :record='record' />
                </a-tab-pane>
                <a-tab-pane :tab="$t('箱标')" key='busiImBox' forceRender>
                  <busi-im-box-sub-table :record='record' />
                </a-tab-pane>
              </a-tabs>
            </template>
            <!-- 内嵌table区域 end -->

            <template slot='htmlSlot' slot-scope='text'>
              <div v-html='text'></div>
            </template>

            <template slot='imgSlot' slot-scope='text'>
              <div style='font-size: 12px; font-style: italic'>
                <span v-if='!text'>{{ $t('无图片') }}</span>
                <img v-else :src='getImgView(text)' alt style='max-width: 80px; height: 25px' />
              </div>
            </template>

            <template slot='fileSlot' slot-scope='text'>
              <span v-if='!text' style='font-size: 12px; font-style: italic'>{{ $t('无文件') }}</span>
              <a-button v-else ghost type='primary' icon='download' size='small' @click='downloadFile(text)'>
                <span v-has="'admin:rukuDwLoad'">{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot='action' slot-scope='text, record'>
              <template v-if="record.status == '已入厂' || record.status == '在途' || record.status == '未完成'">
                <a-popconfirm :title="$t('确定完成收货?')" @confirm='() => apply(record)'>
                  <a v-has="'admin:rukuCoRe'">{{ $t('完成收货') }}</a>
                </a-popconfirm>
                <!--                <a @click="apply(record)" v-has="'admin:rukuCoRe'">{{ $t('完成收货') }}</a>-->
                <a-divider type='vertical' v-has="'admin:rukuCoRe'" />
              </template>
              <template v-if="record.status == '未完成'">
                <a-popconfirm :title="$t('确定关闭入库订单吗?')" @confirm='() => closeIm(record)'>
                  <a v-has="'admin:Hl'">{{ $t('关闭') }}</a>
                </a-popconfirm>
                <a-divider type='vertical' v-has="'admin:Hl'" />
              </template>
              <a-dropdown>
                <a class='ant-dropdown-link' v-has="'admin:rukuPr'">
                  {{ $t('打印') }}
                  <a-icon type='down' v-has="'admin:rukuPr'" />
                </a>
                <a-menu slot='overlay'>
                  <a-menu-item>
                    <a @click='printIm(record)' v-has="'admin:rukuPrRko'">{{ $t('打印入库单') }}</a>
                  </a-menu-item>
                  <a-menu-item v-has="'admin:rukuPrRko'">
                    <a @click='printIm3(record)'>{{ $t('打印收货单') }}</a>
                  </a-menu-item>
                  <a-menu-item v-has="'admin:rukuPrRko1'">
                    <a @click='printIm1(record)'>{{ $t('自定义入库单') }}</a>
                  </a-menu-item>
                  <a-menu-item v-has="'admin:rukuPrRko2'">
                    <a @click='printIm2(record)'>{{ $t('自定义回执') }}</a>
                  </a-menu-item>
                  <a-menu-item>
                    <a @click='printImBack(record)' v-has="'admin:rukuPrHz'">{{ $t('打印回执') }}</a>
                  </a-menu-item>
                  <!-- <a-menu-item>
                    <a @click="openList(record)">打印标签</a>
                  </a-menu-item> -->
                  <a-menu-item>
                    <a @click="openList1(record, 'xh')" v-has="'admin:rukuPrXb'">{{ $t('打印箱标') }}</a>
                  </a-menu-item>
                  <a-menu-item>
                    <a @click="openList1(record, 'tp')" v-has="'admin:rukuPrTpb'">{{ $t('打印托盘标') }}</a>
                  </a-menu-item>
                </a-menu>
              </a-dropdown>
              <!-- <a @click="printIm(record)">{{$t('打印入库单')}}</a>
                   <a-divider type="vertical"/>
                   <a @click="printImBack(record)">{{$t('打印回执')}}</a>
                   <a-divider type="vertical"/>
                   <a @click="openList(record)">{{$t('打印标签')}}</a>
                   <a-divider type="vertical"/>
                   <a @click="openList1(record,'xh')">{{$t('打印箱标')}}</a>
                   <a-divider type="vertical"/>
              <a @click="openList1(record,'tp')">{{$t('打印托盘标')}}</a>-->
              <a-divider type='vertical' v-has="'admin:rukuPr'" />
              <a @click='generateBox(record.imNo)' v-has="'admin:rukuCoRe'">{{ $t('箱码') }}</a>
              <a-divider type='vertical' v-has="'admin:rukuPr'" />
              <!--               <a @click="handleEdit(record)" v-has="'admin:rukuEdit'">{{ $t('编辑') }}</a>-->
              <a-popconfirm :title="$t('确定编辑?')" @confirm='() => handleEdit(record)'>
                <a v-has="'admin:rukuEdit'">{{ $t('编辑') }}</a>
              </a-popconfirm>
              <a-divider type='vertical' v-has="'admin:rukuEdit'" />
              <a-popconfirm v-if='record.orderType == "CGRK" || record.orderType == "DBRK"' :title="$t('确定调度?')"
                            @confirm='() => handleEditDispatch(record)'>
                <a v-has="'admin:hl'">{{ $t('调度') }}</a>
              </a-popconfirm>
              <a-divider v-if='record.orderType == "CGRK" || record.orderType == "DBRK"' type='vertical'
                         v-has="'admin:hl'" />
              <a @click='handleDetail(record)'>{{ $t('详情') }}</a>
              <template v-if="record.status !== '已入厂' && record.status !== '已离厂' && record.status !== '已完成'">
                <a-divider type='vertical' v-has="'admin:rukuCyy'" />
                <a-popconfirm title='确定取消预约吗?' @confirm='quxiaoyuyue(record.imNo)'>
                  <a v-has="'admin:rukuCyy'">{{ $t('取消预约') }}</a>
                </a-popconfirm>
              </template>
              <!-- <a-divider type="vertical" />
              <a @click="comparison(record)">{{ $t('数据对比') }}</a> -->
            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已完成') + '(' + statusTotal1.ywc + ')'" key='已完成'>
          <e-table
            headingCode='LwBusiImList'
            ref='table'
            size='middle'
            bordered
            rowKey='id'
            class='j-table-force-nowrap'
            :loading='loading'
            :columns='columns'
            :dataSource='dataSource'
            :pagination='ipagination'
            :expandedRowKeys='expandedRowKeys'
            :rowSelection='{ selectedRowKeys, onChange: onSelectChange }'
            @expand='handleExpand'
            @change='handleTableChange'
          >
            <!-- 内嵌table区域 begin    -->
            <!-- :scroll="{x:true}" -->
            <template slot='expandedRowRender' slot-scope='record'>
              <a-tabs tabPosition='top' class='infoTabsTable'>
                <a-tab-pane :tab="$t('入库详细表')" key='busiImInfo' forceRender>
                  <busi-im-info-sub-table :record='record' />
                </a-tab-pane>
                <a-tab-pane :tab="$t('箱标')" key='busiImBox' forceRender>
                  <busi-im-box-sub-table :record='record' />
                </a-tab-pane>
              </a-tabs>
            </template>
            <!-- 内嵌table区域 end -->
            <!-- slot-scope="text, record" -->
            <!-- <a @click="apply(record)" >完成收货</a>
          <a-divider type="vertical"/> -->
            <template slot='imgSlot' slot-scope='text'>
              <div style='font-size: 12px; font-style: italic'>
                <span v-if='!text'>{{ $t('无图片') }}</span>
                <img v-else :src='getImgView(text)' alt style='max-width: 80px; height: 25px' />
              </div>
            </template>

            <template slot='fileSlot' slot-scope='text'>
              <span v-if='!text' style='font-size: 12px; font-style: italic'>{{ $t('无文件') }}</span>
              <a-button v-else ghost type='primary' icon='download' size='small' @click='downloadFile(text)'>
                <span v-has="'admin:rukuDwLoad'">{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot='action' slot-scope='text, record'>
              <!-- <a @click="apply(record)">完成收货</a>
              <a-divider type="vertical" /> -->
              <a-dropdown v-has="'admin:rukuPr'">
                <a class='ant-dropdown-link'> 打印
                  <a-icon type='down' />
                </a>
                <a-menu slot='overlay'>
                  <a-menu-item v-has="'admin:rukuPrRko'">
                    <a @click='printIm(record)'>{{ $t('打印入库单') }}</a>
                  </a-menu-item>
                  <a-menu-item v-has="'admin:rukuPrRko'">
                    <a @click='printIm3(record)'>{{ $t('打印收货单') }}</a>
                  </a-menu-item>
                  <a-menu-item v-has="'admin:rukuPrRko1'">
                    <a @click='printIm1(record)'>{{ $t('自定义入库单') }}</a>
                  </a-menu-item>
                  <a-menu-item v-has="'admin:rukuPrRko2'">
                    <a @click='printIm2(record)'>{{ $t('自定义回执') }}</a>
                  </a-menu-item>
                  <a-menu-item v-has="'admin:rukuPrHz'">
                    <a @click='printImBack(record)'>{{ $t('打印回执') }}</a>
                  </a-menu-item>
                  <!-- <a-menu-item>
                    <a @click="openList(record)">{{$t('打印标签')}}</a>
                  </a-menu-item> -->
                  <a-menu-item v-has="'admin:rukuPrXb'">
                    <a @click="openList1(record, 'xh')">{{ $t('打印箱标') }}</a>
                  </a-menu-item>
                  <a-menu-item v-has="'admin:rukuPrTpb'">
                    <a @click="openList1(record, 'tp')">{{ $t('打印托盘标') }}</a>
                  </a-menu-item>
                </a-menu>
              </a-dropdown>
              <a-divider type='vertical' />
              <a @click='handleDetail(record)'>{{ $t('详情') }}</a>
              <!-- <a-divider type="vertical" />
              <a @click="comparison(record)">{{ $t('数据对比') }}</a> -->
              <template v-if="record.status == '已完成' && !record.qrr">
                <a-divider type='vertical' v-has="'admin:querenshouhuo'" />
                <a-popconfirm title='确认收货吗?' @confirm='querenshouhuo(record.imNo)'>
                  <a v-has="'admin:querenshouhuo'">{{ $t('确认收货') }}</a>
                </a-popconfirm>
              </template>
            </template>
          </e-table>
        </a-tab-pane>

        <a-tab-pane :tab="$t('已取消') + '(' + statusTotal1.yqx + ')'" key='已取消'>
          <e-table
            headingCode='LwBusiImList'
            ref='table'
            size='middle'
            bordered
            rowKey='id'
            class='j-table-force-nowrap'
            :loading='loading'
            :columns='columns'
            :dataSource='dataSource'
            :pagination='ipagination'
            :expandedRowKeys='expandedRowKeys'
            :rowSelection='{ selectedRowKeys, onChange: onSelectChange }'
            @expand='handleExpand'
            @change='handleTableChange'
          >
            <!-- 内嵌table区域 begin    -->
            <!-- :scroll="{x:true}" -->
            <template slot='expandedRowRender' slot-scope='record'>
              <a-tabs tabPosition='top'>
                <a-tab-pane :tab="$t('入库详细表')" key='busiImInfo' forceRender>
                  <busi-im-info-sub-table :record='record' />
                </a-tab-pane>
                <a-tab-pane :tab="$t('箱标')" key='busiImBox' forceRender>
                  <busi-im-box-sub-table :record='record' />
                </a-tab-pane>
              </a-tabs>
            </template>
            <!-- 内嵌table区域 end -->

            <template slot='htmlSlot' slot-scope='text'>
              <div v-html='text'></div>
            </template>

            <template slot='imgSlot' slot-scope='text'>
              <div style='font-size: 12px; font-style: italic'>
                <span v-if='!text'>{{ $t('无图片') }}</span>
                <img v-else :src='getImgView(text)' alt style='max-width: 80px; height: 25px' />
              </div>
            </template>

            <template slot='fileSlot' slot-scope='text'>
              <span v-if='!text' style='font-size: 12px; font-style: italic'>{{ $t('无文件') }}</span>
              <a-button v-else ghost type='primary' icon='download' size='small' @click='downloadFile(text)'>
                <span>{{ $t('下载') }}</span>
              </a-button>
            </template>

            <template slot='action' slot-scope='text, record'>
              <a @click='handleDetail(record)'>{{ $t('详情') }}</a>
            </template>
          </e-table>
        </a-tab-pane>
      </a-tabs>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <BusiImGysForm ref='modalForm' @close='close()' @ok='modalFormOk' />
    <DataComparison ref='DataComparison' />
    <busi-im-modal1 ref='modalForm1' @close='close()' @ok='modalFormOk' />
    <busi-im-po-modal ref='modalForm2' @close='close()' @ok='modalFormOk' />
    <busi-im-yueku-modal ref='modalForm6' @close='close()' @ok='modalFormOk' />
    <busi-im-repair-modal ref='modalForm5' @close='close()' @ok='modalFormOk' />
    <busi-im-work-modal ref='modalForm3' @close='close()' @ok='modalFormOk' />
    <busi-im-modal4 ref='modalForm4' @close='close()' @ok='modalFormOk' />
    <print ref='print' />
    <printSHD ref='printshd' />

    <!--提交申请表单-->
    <a-modal :title="$t('提交申请')" v-model='modalVisible' :mask-closable='false' :width='500' :footer='null'>
      <div v-if='modalVisible'>
        <a-form-item :label="$t('下一环节')" v-show='showAssign'>
          <a-input v-model='form.title' disabled='disabled' />
        </a-form-item>
        <a-form-item :label="$t('选择审批人')" v-show='showAssign'>
          <a-select
            style='width: 100%'
            v-model='form.assignees'
            mode='multiple'
            :placeholder="$t('请选择')"
            :allowClear='true'
          >
            <a-select-option v-for='(item, i) in assigneeList' :key='i' :value='item.username'>
              {{ item.realname }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item :label="$t('下一审批人')" v-show='isGateway'>
          <a-alert type='info' showIcon message='分支网关处不支持自定义选择下一审批人，将自动下发给所有可审批人。'
          >，{{ $t('将发送给下一节点所有人') }}
          </a-alert
          >
        </a-form-item>
        <a-form-item :label="$t('优先级')" prop='priority'>
          <a-select v-model='form.priority' :placeholder="$t('请选择')" :allowClear='true' style='width: 100%'>
            <a-select-option :value='0'>{{ $t('普通') }}</a-select-option>
            <a-select-option :value='1'>{{ $t('重要') }}</a-select-option>
            <a-select-option :value='2'>{{ $t('紧急') }}</a-select-option>
          </a-select>
        </a-form-item>
        <!-- <a-form-item :label="$t('消息通知')">
          <a-checkbox v-model="form.sendMessage">站内消息通知</a-checkbox>
          <a-checkbox v-model="form.sendSms" disabled>短信通知</a-checkbox>
          <a-checkbox v-model="form.sendEmail" disabled>邮件通知</a-checkbox>
        </a-form-item> -->
        <div slot='footer'>
          <a-button type='text' @click='modalVisible = false'>{{ $t('取消') }}</a-button>
          <div style='display: inline-block; width: 20px'></div>
          <a-button type='primary' :disabled='submitLoading' @click='applySubmit'>{{ $t('提交') }}</a-button>
        </div>
      </div>
    </a-modal>
    <!--提交申请表单-->
  </a-card>
</template>

<script>
import { ACCESS_TOKEN } from '@/store/mutation-types'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiImGysForm from './modules/BusiImGysModal'
import DataComparison from './modules/DataComparison' // 数据比较弹窗
import BusiImModal1 from './modules/BusiImModal1'
import BusiImModal4 from './modules/BusiImModal4'
import BusiImPoModal from './modules/BusiImPoModal'
import BusiImYuekuModal from './modules/BusiImYuekuModal'
import BusiImWorkModal from './modules/BusiImWorkModal'
import printSHD from './modules/printSHD'
import BusiImRepairModal from './modules/BusiImRepairModal'
import BusiImInfoSubTable from './subTables/BusiImInfoSubTable'
import BusiImBoxSubTable from './subTables/BusiImBoxSubTable'
import '@/assets/less/TableExpand.less'
import print from '@/components/print/print'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'

export default {
  name: 'LwBusiImList',
  mixins: [JeecgListMixin],
  components: {
    DataComparison,
    BusiImGysForm,
    BusiImInfoSubTable,
    BusiImBoxSubTable,
    print,
    printSHD,
    BusiImModal1,
    BusiImPoModal,
    BusiImWorkModal,
    OperateGuidance,
    BusiImModal4,
    BusiImRepairModal,
    BusiImYue
      OperateGuidance,
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: '入库主表列表管理页面',
      printType: '',
      dataId: '',
      item: {},
      Ids: [],
      imgUrl: '',
      total5: '0',
      total4: '0',
      total6: '0',
      disableMixinCreated: true,
      // 表头
      columns: [
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "left",
          width: 176,
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('仓库'),
          align: 'center',
          dataIndex: 'whNo'
        },
        {
          title: this.$t('收货计划单号'),
          align: 'center',
          dataIndex: 'imNo'
        },
        {
          title: this.$t('理货状态'),
          align: 'center',
          dataIndex: 'state'
        },
        {
          title: this.$t('oms单号'),
          align: 'center',
          dataIndex: 'omsOrderid'
        },
        {
          title: this.$t('订单类型'),
          align: 'center',
          dataIndex: 'orderType_dictText'
        },
        {
          title: this.$t('货物来源'),
          align: 'center',
          dataIndex: 'shPlace_dictText'
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'supplierCode'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'supplierName'
        },
        // {
        //   title: this.$t('采购订单'),
        //   align: 'center',
        //   dataIndex: 'cusNo',
        // },
        {
          title: this.$t('预计到货时间'),
          align: 'center',
          dataIndex: 'expectTime'
        },
        {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status'
        },
        {
          title: this.$t('是否已调度'),
          align: 'center',
          dataIndex: 'isInTaskIm'
        },
        // {
        //   title: this.$t('月台编码'),
        //   align: 'center',
        //   dataIndex: 'platformCode',
        // },
        {
          title: this.$t('是否预约'),
          align: 'center',
          dataIndex: 'isYuyue_dictText'
        },
        {
          title: this.$t('实际到货时间'),
          align: 'center',
          dataIndex: 'actTime'
        },
        {
          title: this.$t('司机姓名'),
          align: 'center',
          dataIndex: 'driver'
        },
        {
          title: this.$t('司机电话'),
          align: 'center',
          dataIndex: 'driverTel'
        },
        {
          title: this.$t('车牌号'),
          align: 'center',
          dataIndex: 'carNo'
        },
        // {
        //   title: this.$t('是否盛具回空'),
        //   align: 'center',
        //   dataIndex: 'isEmptyContainer',
        // },
        {
          title: this.$t('优先级'),
          align: 'center',
          dataIndex: 'priority_dictText'
        },
        {
          title: this.$t('创建人'),
          align: 'center',
          dataIndex: 'createBy_dictText'
        },
        {
          title: this.$t('创建日期'),
          align: 'center',
          dataIndex: 'createTime'
        },
        {
          title: this.$t('附件'),
          align: 'center',
          dataIndex: 'fileId',
          scopedSlots: { customRender: 'fileSlot' }
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark'
        }
      ],
      // 字典选项
      dictOptions: {},
      // 展开的行test
      expandedRowKeys: [],
      url: {
        list: '/busi/busiIm/list',
        delete: '/busi/busiIm/delete',
        getStatusTotal: '/busi/busiIm/getStatusTotal',
        deleteBatch: '/busi/busiIm/deleteBatch',
        exportXlsUrl: '/busi/busiIm/exportXls',
        importExcelUrl: '/busi/busiIm/importExcel',
        importExcelUrlall: '/busi/busiIm/importExcelUrlall',
        getProcessDataList: '/activiti_process/listData',
        getFirstNode: '/actProcessIns/getFirstNodeTob',
        applyBusinessTob: '/actProcessIns/applyTob',
        getBusinessByTableIdAndName: '/actBusiness/getBusinessByTableIdAndName',
        list2: '/busi/busiIm/queryBusiImInfoByMainId2',
        actNuRuAndNuRu: '/Hl/Hlcallinginterface/actNuRuAndNuRu',
        shangjia: '/Hl/Hlcallinginterface/shangjia',
        uploadStoreInLineBody: '/cqwz/receive/uploadStoreInLineBody',
        closeIm: '/busi/busiIm/closeIm',
        postHeCheng: '/busi/busiIm/postHeCheng',
      },
      superFieldList: [],
      processData: {},
      form: {},
      showAssign: false,
      isGateway: false,
      error: '',
      assigneeList: [],
      modalVisible: false,
      submitLoading: false,
      selectedMainId: '',
      imNo: '',
      lckey: 'nrwc',
      imStatus: '未完成',
      statusTotal1: {},
      loading1: false
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BUSI_LWBUSIIMLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\busi\LwBusiImList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.loadData()
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiImList').then((res) => {
      // console.log(res,'aoaoaoaoao')
      this.imgUrl = res
    })
  },
  computed: {
    importExcelUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelUrl
    },
    importExcelUrlall() {
      return window._CONFIG['domianURL'] + this.url.importExcelUrlall
    }
  },
  methods: {
    hechengrukudan() {
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn(this.$t('请至少选择一条数据'))
        return
      } else {
        this.Ids = []
        this.selectionRows.forEach((item) => {
          let choseId = {
            id: item.imNo
          }
          this.Ids.push(choseId)
        })
        console.log(this.Ids, '我是id和数量')
      }
      for (let i = 0; i < this.selectionRows.length; i++) {
        const element = this.selectionRows[i]
        if (element.state == '已到仓') {
          this.$message.warn(this.$t('选中订单中已有订单已入库，暂无法合成'))
          return
        }
      }
      var that = this
      that.$confirm({
        title: this.$t('确认操作'),
        content: this.$t('是否合成入库单?'),
        onOk: function() {
          that.loading1 = true
          postAction(that.url.postHeCheng,{list01:that.Ids}).then((res) => {
            if (res.success) {
              that.loading1 = false
              that.$message.success(res.message)
              that.loadData()
              that.onClearSelected()
            } else {
              that.loading1 = false
              that.$message.error(res.message)
            }
          })
        }
      })
    },
    closeIm(v) {
      let that = this
      this.imNo = v.imNo
      postAction(this.url.closeIm, v).then((res) => {
        if (res.success) {
          this.loadData()
          this.$message.success(res.message)
        } else {
          that.$message.warning(res.message)
        }
      })
    },
    handleBackLMS() {
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn(this.$t('请至少选择一条数据'))
        return
      }
      if (this.selectionRows.length > 1) {
        this.$message.warn(this.$t('反馈请选择一条数据'))
        return
      }
      var that = this
      that.$confirm({
        title: this.$t('确认操作'),
        content: this.$t('是否确认反馈LMS?'),
        onOk: function() {
          that.loading1 = true
          postAction(that.url.uploadStoreInLineBody, that.selectionRows).then((res) => {
            if (res.success) {
              that.loading1 = false
              that.$message.success(res.message)
              that.loadData()
              that.onClearSelected()
            } else {
              that.loading1 = false
              that.$message.error(res.message)
            }
          })
        }
      })
    },
    handleActNuRuAndNuRu() {
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn(this.$t('请至少选择一条数据'))
        return
      }
      var that = this
      that.$confirm({
        title: this.$t('确认操作'),
        content: this.$t('是否确认到货?'),
        onOk: function() {
          that.loading1 = true
          postAction(that.url.actNuRuAndNuRu, that.selectionRows).then((res) => {
            if (res.success) {
              that.loading1 = false
              that.$message.success(res.message)
              that.loadData()
              that.onClearSelected()
            } else {
              that.loading1 = false
              that.$message.error(res.message)
            }
          })
        }
      })
    },
    handleShangjia() {
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn(this.$t('请至少选择一条数据'))
        return
      }
      var that = this
      that.$confirm({
        title: this.$t('确认操作'),
        content: this.$t('是否确认上架?'),
        onOk: function() {
          that.loading1 = true
          postAction(that.url.shangjia, that.selectionRows).then((res) => {
            if (res.success) {
              that.loading1 = false
              that.$message.success(res.message)
              that.loadData()
              that.onClearSelected()
            } else {
              that.loading1 = false
              that.$message.error(res.message)
            }
          })
        }
      })
    },
    comparison(e) {
      this.$refs.DataComparison.open(e)
    },
    statusTotal() {
      getAction(this.url.getStatusTotal, {
        // orderType:'naru'
      }).then((res) => {
        if (res.success) {
          // this.statusTotal1 = res.result
          this.statusTotal1.ywc = res.result.ywc || res.result.YWC
          this.statusTotal1.wwc = res.result.wwc || res.result.WWC
          this.statusTotal1.yqx = res.result.yqx || res.result.YQX
        }
      })
    },
    handleExportXls1(type) {
      if (type == '入库主表') {
        this.url.exportXlsUrl = '/busi/busiIm/exportXls'
        this.handleExportXls(type)
      } else if (type == '入库模板') {
        this.url.exportXlsUrl = '/busi/busiIm/exportXls2'
        this.selectedRowKeys.push('-1')
        this.handleExportXls(type)
        this.onClearSelected()
      }
    },
    initDictConfig() {
    },
    handleAdd: function() {
      this.$refs.modalForm.add()
      this.$refs.modalForm.title = this.$t('新增')
      this.$refs.modalForm.disableSubmit = false
      this.$refs.modalForm.status = 0
    },
    handleEdit: function(record) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = this.$t('编辑')
      this.$refs.modalForm.disableSubmit = false
      this.$refs.modalForm.status = 1
    },
    handleEditDispatch: function(record) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = this.$t('调度')
      this.$refs.modalForm.disableSubmit = false
      this.$refs.modalForm.status = 1
    },
    close() {
      this.loadData()
    },
    openList(record) {
      this.$refs.modalForm1.list(record)
      this.$refs.modalForm1.title = '打印'
      this.$refs.modalForm1.disableSubmit = false
    },
    openList1(record, type) {
      this.$refs.modalForm4.list(record, type)
      this.$refs.modalForm4.title = '打印'
      this.$refs.modalForm4.disableSubmit = false
    },
    tabChange(active) {
      this.imStatus = active
      this.loadData()
    },
    loadData(arg) {
      this.statusTotal()
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.getQueryParams() //查询条件
      params.status = this.imStatus
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          if (this.imStatus == '未完成') {
            this.total4 = res.result.total
          } else if (this.imStatus == '已完成') {
            this.total5 = res.result.total
          } else if (this.imStatus == '已取消') {
            this.total6 = res.result.total
          }
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
          //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'imNo', text: '收货计划单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'orderType', text: '订单类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supplierCode', text: '供应商代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'supplierName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'cusNo', text: '采购订单', dictCode: '' })
      fieldList.push({ type: 'string', value: 'platformCode', text: '月台编码', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isYuyue', text: '是否预约', dictCode: '' })
      fieldList.push({ type: 'date', value: 'expectTime', text: '预计到货时间' })
      fieldList.push({ type: 'date', value: 'actTime', text: '实际到货时间' })
      fieldList.push({ type: 'string', value: 'driver', text: '司机姓名', dictCode: '' })
      fieldList.push({ type: 'string', value: 'driverTel', text: '司机电话', dictCode: '' })
      fieldList.push({ type: 'string', value: 'carNo', text: '车牌号', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isEmptyContainer', text: '是否盛具回空', dictCode: '' })
      fieldList.push({ type: 'string', value: 'priority', text: '优先级', dictCode: '' })
      fieldList.push({ type: 'string', value: 'fileId', text: '附件', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    },
    printIm(record) {
      this.$refs.print.show('naru', record.imNo)
    },
    printIm3(record) {
      var params = this.getQueryParams()//查询条件
      // console.log(params,'779999')
      params.imNo = record.imNo
      getAction(this.url.list2, params).then(res => {
        if (res.success) {
          let datas = res.result.records || res.result
          this.$refs.printshd.show(datas)
          // this.$refs.pddy.show(datas);
          // this.$refs.pddy.disableSubmit = true;
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
      })
    },
    printIm1(record) {
      let url = window._CONFIG['domianURL'] + '/jmreport/view/818344224361271296?dataId=' + record.imNo + '&token=' + this.tokenHeader['X-Access-Token']
      window.open(url)
    },
    printIm2(record) {
      let url = window._CONFIG['domianURL'] + '/jmreport/view/818656809027620864?dataId=' + record.imNo + '&token=' + this.tokenHeader['X-Access-Token']
      window.open(url)
    },
    printImBack(record) {
      this.$refs.print.show('ruku', record.imNo)
    },
    quxiaoyuyue(imNo) {
      getAction(`/busi/busiTaskIm/updateTaskStatus`, {
        imNo: imNo
      }).then((res) => {
        if (res.success) {
          this.imNo = ''
          this.loadData()
          this.$message.success(res.message)
        } else {
          this.$message.error(res.message)
        }
      })
    },
    querenshouhuo(imNo) {
      getAction(`/busi/busiIm/gysquerenshouhuo`, {
        imNo: imNo
      }).then((res) => {
        if (res.success) {
          this.imNo = ''
          this.loadData()
          this.$message.success(res.message)
        } else {
          this.$message.error(res.message)
        }
      })
    },
    wanchengyuyue(imNo) {
      getAction(`/busi/busiTaskIm/fulfilIm`, {
        imNo: imNo
      }).then((res) => {
        if (res.success) {
          this.imNo = ''
          this.$message.success(res.message)
        } else {
          this.$message.error(res.message)
        }
      })
    },
    getBuyOrder() {
      this.$refs.modalForm2.list()
      this.$refs.modalForm2.title = '采购订单'
      this.$refs.modalForm2.disableSubmit = false
    },
    getYuekuTask() {
      this.$refs.modalForm6.list()
      this.$refs.modalForm6.title = '越库信息'
      this.$refs.modalForm6.disableSubmit = false
    },
    returnRepair(type) {
      // <a-button type="primary" icon @click="returnRepair('2')">良品返修入库</a-button>
      // <a-button type="primary" icon @click="returnRepair('4')">不良品返修入库</a-button>
      // <a-button type="primary" icon @click="returnRepair('9')">良品退货入库</a-button>
      // <a-button type="primary" icon @click="returnRepair('10')">不良品退货入库</a-button>
      let type1
      if (type == '2') {
        this.$refs.modalForm5.title = '良品返修入库'
        type1 = '2,4'
      } else if (type == '4') {
        this.$refs.modalForm5.title = '不良品返修入库'
        type1 = '2,4'
      } else if (type == '9') {
        this.$refs.modalForm5.title = '良品退货入库'
        type1 = '9,10'
      } else if (type == '10') {
        this.$refs.modalForm5.title = '不良品退货入库'
        type1 = '9,10'
      }
      this.$refs.modalForm5.list(type1)
      this.$refs.modalForm5.disableSubmit = false
      this.$refs.modalForm5.type = type
    },
    getWorkInfo() {
      this.$refs.modalForm3.list()
      this.$refs.modalForm3.title = '加工信息'
      this.$refs.modalForm3.disableSubmit = false
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.selectedRowKeys = selectedRowKeys
      this.selectionRows = selectionRows
      // console.log(this.selectionRows, '我是选中页面的数据')
    },
    generatePlanTask() {
      if (!this.selectionRows || this.selectionRows.length == 0) {
        this.$message.warn('请至少选择一条数据')
        return
      } else {
        this.Ids = []
        this.selectionRows.forEach((item) => {
          let choseId = {
            id: item.id
          }
          this.Ids.push(choseId)
        })
        // console.log(this.Ids, '我是id和数量')
      }
      var that = this
      that.$confirm({
        title: this.$t('确认操作'),
        content: '是否生成计划任务?',
        onOk: function() {
          postAction(`/base/webPapi/postdata`, {
            list01: that.Ids,
            sourceType: 'jihua'
          }).then((res) => {
            if (res.success) {
              that.$message.success(res.message)
            } else {
              that.$message.error(res.message)
            }
          })
        }
      })
    },
    // ------------------------------- 工作流使用 -------------------------------------------------------
    generateBox(v) {
      this.$router.push({ path: '/lwwms/box/LwBusiImBoxList', query: { linkNo: v } })
    },
    apply(v) {
      this.imNo = v.imNo
      v.lckey = this.lckey
      this.getAction(this.url.getProcessDataList, { lckey: v.lckey, status: 1, roles: true }).then((res) => {
        if (res.success) {
          let result = res.result || []
          if (result.length > 0) {
            this.processData = result[0]
            if (!this.processData.id || this.processData.id == 'null') {
              this.$message.error('流程定义为空')
              return
            }
            this.selectedMainId = v.id
            this.form.id = v.id
            this.form.procDefId = this.processData.id
            this.form.procDeTitle = this.processData.processName
            // 加载审批人
            this.getAction(this.url.getFirstNode, {
              procDefId: this.processData.id,
              tableId: v.id,
              tableName: this.processData.businessTable
            }).then((res) => {
              if (res.success) {
                this.modalVisible = true
                if (res.result.type == 3 || res.result.type == 4) {
                  this.isGateway = true
                  this.form.firstGateway = true
                  this.showAssign = false
                  this.error = ''
                  return
                }
                this.form.firstGateway = false
                this.isGateway = false
                if (res.result.users && res.result.users.length > 0) {
                  this.error = ''
                  this.assigneeList = res.result.users
                  // 默认勾选
                  let ids = []
                  res.result.users.forEach((e) => {
                    ids.push(e.username)
                  })
                  if (ids.length == 1) {
                    this.form.assignees = ids
                  }
                  this.showAssign = true
                  this.form.title = res.result.title
                } else {
                  this.form.assignees = []
                  this.showAssign = true
                  this.form.title = ''
                  this.error = '审批节点未分配候选审批人员，请联系管理员！'
                }
                if (this.error) {
                  this.$message.error(this.error)
                }
              } else {
                this.$message.error(res.message)
              }
            })
          } else {
            this.$message.warning('未找到可用流程')
          }
        } else {
          this.$message.warning(res.message)
        }
      })
    },

    applySubmit() {
      this.error = ''
      if (this.showAssign && this.form.assignees.length < 1) {
        this.error = '请至少选择一个审批人'
        this.$message.error(this.error)
        return
      }
      this.submitLoading = true
      let params = Object.assign({}, this.form)
      params.assignees = params.assignees.join(',')
      params.tableName = this.processData.businessTable
      params.tableId = this.selectedMainId
      params.lcKey = this.lckey
      // 加载流程数据
      this.getAction(this.url.applyBusinessTob, params)
        .then((res) => {
          if (res.success) {
            this.$message.success(this.$t('操作成功'))
            this.wanchengyuyue(this.imNo)
            this.loadData()
            this.modalVisible = false
            this.$emit('afterSubmit')
          } else {
            this.$message.error(res.message)
          }
        })
        .finally(() => (this.submitLoading = false))
    }
  }
}
</script>
<style lang='less' scoped>
@import '~@assets/less/common.less';
</style>