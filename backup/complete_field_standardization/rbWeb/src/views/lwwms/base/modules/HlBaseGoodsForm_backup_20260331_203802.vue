<template>
  <a-spin :spinning='confirmLoading'>
    <a-tabs v-model='activeKey' @change='handleChangeTabs'>
      <a-tab-pane :tab="$t('主数据')" :key='refKeys[0]' :forceRender='true'>
        <j-form-container :disabled='formDisabled'>
          <a-form-model ref='form' :model='model' :rules='validatorRules' slot='detail'>
            <a-row>
              <a-col :span='span'>
                <a-form-model-item :label="$t('仓库')" :labelCol='labelCol' :wrapperCol='wrapperCol'>
                  <j-search-select-tag
                    v-model='model.whNo'
                    dict='conf_wh,wh_name,warehouseCode'
                    :placeholder="$t('请选择仓库')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item
                  :label="$t('物料名称')"
                  :labelCol='labelCol'
                  :wrapperCol='wrapperCol'
                  prop='materialName'
                >
                  <a-input v-model='model.materialName' :placeholder="$t('请输入物料名称')"></a-input>
                </a-form-model-item>
              </a-col>
            </a-row>
            <a-row>
              <a-col :span='span'>
                <a-form-model-item :label="$t('物料件号')" :labelCol='labelCol' :wrapperCol='wrapperCol' prop='materialCode'>
                  <a-input v-model='model.materialCode' :placeholder="$t('请输入物料件号')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('规格')" :labelCol='labelCol' :wrapperCol='wrapperCol' prop='groes'>
                  <a-input v-model='model.groes' :placeholder="$t('请输入规格')"></a-input>
                </a-form-model-item>
              </a-col>

              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item :label="$t('物料件号外部')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsNoOut" >-->
              <!--                  <a-input v-model="model.goodsNoOut" :placeholder="$t('请输入物料件号外部')"></a-input>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
<!--              <a-col :span='span'>-->
<!--                <a-form-model-item :label="$t('物料条码')" :labelCol='labelCol' :wrapperCol='wrapperCol' prop='barCode'>-->
<!--                  <a-input v-model='model.barCode' :placeholder="$t('请输入物料条码')"></a-input>-->
<!--                </a-form-model-item>-->
<!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('物料层级')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="goodsFold"-->
              <!--                >-->
              <!--                  <j-dict-select-tag-->
              <!--                    type="list"-->
              <!--                    v-model="model.goodsFold"-->
              <!--                    dictCode="goods_level"-->
              <!--                    :placeholder="$t('请选择物料层级')"-->
              <!--                  />-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <a-col :span='span'>
                <a-form-model-item
                  :label="$t('基本单位')"
                  :labelCol='labelCol'
                  :wrapperCol='wrapperCol'
                  prop='basicUnit'
                >
                  <j-popup
                    v-model='model.basicUnit'
                    field='basicUnit'
                    org-fields='unit'
                    dest-fields='basicUnit'
                    code='base_unit'
                    :multi='false'
                    @input='popupCallback'
                    :placeholder="$t('请选择')"
                  />
                </a-form-model-item>
              </a-col>
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('有效期（天）')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="actDay"-->
              <!--                >-->
              <!--                  <a-input-number v-model="model.actDay" :placeholder="$t('请输入有效期（天）')"></a-input-number>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('近效期（天）')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="nearDay"-->
              <!--                >-->
              <!--                  <a-input-number v-model="model.nearDay" :placeholder="$t('请输入近效期（天）')"></a-input-number>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('呆滞期（天）')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="retenDay"-->
              <!--                >-->
              <!--                  <a-input-number v-model="model.retenDay" :placeholder="$t('呆滞期（天）')"></a-input-number>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('物料分类')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="goodsType"-->
              <!--                >-->
              <!--                  <j-popup-->
              <!--                    v-model="model.goodsType"-->
              <!--                    field="goodsType"-->
              <!--                    org-fields="mat_stor_type_desc,mat_stor_type_no"-->
              <!--                    dest-fields="goodsTypeDesc,goodsType"-->
              <!--                    code="conf_mat_stor_type_marked"-->
              <!--                    :multi="false"-->
              <!--                    @input="popupCallback"-->
              <!--                    :placeholder="$t('请选择')"-->
              <!--                  />-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('物料分类描述')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="goodsTypeDesc"-->
              <!--                >-->
              <!--                  <a-input v-model="model.goodsTypeDesc" :placeholder="$t('请输入物料分类描述')" disabled></a-input>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('物料属性')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="goodsProperty"-->
              <!--                >-->
              <!--                  <j-search-select-tag-->
              <!--                    v-model="model.goodsProperty"-->
              <!--                    dict="goods_property"-->
              <!--                    :placeholder="$t('请选择物料属性')"-->
              <!--                  />-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('物料用途')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="goodsGroup"-->
              <!--                >-->
              <!--                  <j-search-select-tag-->
              <!--                    v-model="model.goodsGroup"-->
              <!--                    dict="goods_Group"-->
              <!--                    :placeholder="$t('请选择物料用途')"-->
              <!--                  />-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('是否启用序列号')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="isActSeq"-->
              <!--                >-->
              <!--                  <j-dict-select-tag-->
              <!--                    type="radio"-->
              <!--                    v-model="model.isActSeq"-->
              <!--                    dictCode="is_select"-->
              <!--                    :placeholder="$t('请选择是否启用序列号')"-->
              <!--                  />-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item :label="$t('是否动碰盘')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isDpp">-->
              <!--                  <j-dict-select-tag-->
              <!--                    type="radio"-->
              <!--                    v-model="model.isDpp"-->
              <!--                    dictCode="is_select"-->
              <!--                    :placeholder="$t('请选择是否启用序列号')"-->
              <!--                  />-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('是否启用效期管理')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="isActDay"-->
              <!--                >-->
              <!--                  <j-dict-select-tag-->
              <!--                    type="radio"-->
              <!--                    v-model="model.isActDay"-->
              <!--                    dictCode="is_select"-->
              <!--                    :placeholder="$t('请选择是否启用效期管理')"-->
              <!--                  />-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('是否需要复核数量')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="isConfirm"-->
              <!--                >-->
              <!--                  <j-dict-select-tag-->
              <!--                    type="radio"-->
              <!--                    v-model="model.isConfirm"-->
              <!--                    dictCode="is_select"-->
              <!--                    :placeholder="$t('是否需要复核数量')"-->
              <!--                  />-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->

              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('是否需要异常稽核')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="isRecheck"-->
              <!--                >-->
              <!--                  <j-dict-select-tag-->
              <!--                    type="radio"-->
              <!--                    v-model="model.isRecheck"-->
              <!--                    dictCode="is_select"-->
              <!--                    :placeholder="$t('是否需要异常稽核')"-->
              <!--                  />-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->

              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('是否启用生产日期')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="isBatch"-->
              <!--                >-->
              <!--                  <j-dict-select-tag-->
              <!--                    type="radio"-->
              <!--                    v-model="model.isBatch"-->
              <!--                    dictCode="is_select"-->
              <!--                    :placeholder="$t('请选择是否启用生产日期')"-->
              <!--                  />-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('是否启用原厂批次')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="isSourceBatch"-->
              <!--                >-->
              <!--                  <j-dict-select-tag-->
              <!--                    type="radio"-->
              <!--                    v-model="model.isSourceBatch"-->
              <!--                    dictCode="is_select"-->
              <!--                    :placeholder="$t('请选择是否启用原厂批次')"-->
              <!--                  />-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('适用车型')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="goodsGroupOut"-->
              <!--                >-->
              <!--                  <j-multi-select-tag-->
              <!--                    mode="multiple"-->
              <!--                    v-model="model.goodsGroupOut"-->
              <!--                    dictCode="car_type"-->
              <!--                    :placeholder="$t('请选择适用车型')"-->
              <!--                  >-->
              <!--                  </j-multi-select-tag>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('库存上限')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="maxStock"-->
              <!--                >-->
              <!--                  <a-input v-model="model.maxStock" :placeholder="$t('请输入库存上限')"></a-input>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item-->
              <!--                  :label="$t('库存下限')"-->
              <!--                  :labelCol="labelCol"-->
              <!--                  :wrapperCol="wrapperCol"-->
              <!--                  prop="minStock"-->
              <!--                >-->
              <!--                  <a-input v-model="model.minStock" :placeholder="$t('请输入库存下限')"></a-input>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item :label="$t('长')+ '('+ this.$store.state.app.lengthUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="longs">-->
              <!--                  <a-input v-model="model.longs" :placeholder="$t('请输入长')"></a-input>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item :label="$t('宽')+ '('+ this.$store.state.app.lengthUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="widths">-->
              <!--                  <a-input v-model="model.widths" :placeholder="$t('请输入宽')"></a-input>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item :label="$t('高')+ '('+ this.$store.state.app.lengthUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="heighs">-->
              <!--                  <a-input v-model="model.heighs" :placeholder="$t('请输入高')"></a-input>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item :label="$t('净重')+ '('+ this.$store.state.app.weightUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="nw">-->
              <!--                  <a-input v-model="model.nw" :placeholder="$t('请输入净重')"></a-input>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <a-col :span='span'>
                <a-form-model-item :label="$t('件长')+ '('+ this.$store.state.app.lengthUnit+')'" :labelCol='labelCol'
                                   :wrapperCol='wrapperCol' prop='khlongs'>
                  <a-input v-model='model.khlongs' :placeholder="$t('请输入长')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('件宽')+ '('+ this.$store.state.app.lengthUnit+')'" :labelCol='labelCol'
                                   :wrapperCol='wrapperCol' prop='khwidths'>
                  <a-input v-model='model.khwidths' :placeholder="$t('请输入宽')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('件高')+ '('+ this.$store.state.app.lengthUnit+')'" :labelCol='labelCol'
                                   :wrapperCol='wrapperCol' prop='khheighs'>
                  <a-input v-model='model.khheighs' :placeholder="$t('请输入高')"></a-input>
                </a-form-model-item>
              </a-col>
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item :label="$t('客户净重')+ '('+ this.$store.state.app.weightUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="khnw">-->
              <!--                  <a-input v-model="model.khnw" :placeholder="$t('请输入净重')"></a-input>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item :label="$t('体积')+ '('+ this.$store.state.app.weightUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="volume">-->
              <!--                  <a-input v-model="model.volume" :placeholder="$t('请输入体积')"></a-input>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--            </a-row>-->
              <!--            <a-row>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item :label="$t('客户毛重')+ '('+ this.$store.state.app.weightUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="khgw">-->
              <!--                  <a-input v-model="model.khgw" :placeholder="$t('请输入净重')"></a-input>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <a-col :span='span'>
                <a-form-model-item :label="$t('件重')+ '('+ this.$store.state.app.weightUnit+')'"
                                   :labelCol='labelCol' :wrapperCol='wrapperCol' prop='gw'>
                  <a-input v-model='model.gw' :placeholder="$t('请输入件重')"></a-input>
                </a-form-model-item>
              </a-col>
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item :label="$t('互斥类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="hcType">-->
              <!--                  <j-popup-->
              <!--                    v-model="model.hcType"-->
              <!--                    field="hcType"-->
              <!--                    org-fields="materialCode,materialName,basic_unit"-->
              <!--                    dest-fields="hcType,materialName,taskUnit"-->
              <!--                    code="base_goods"-->
              <!--                    :multi="true"-->
              <!--                    @input="popupCallback"-->
              <!--                  />-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item :label="$t('耗材')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="consumable">-->
              <!--                  <j-popup-->
              <!--                    v-model="model.attr1"-->
              <!--                    field="attr1"-->
              <!--                    org-fields="container_type"-->
              <!--                    dest-fields="attr1"-->
              <!--                    code="consumable"-->
              <!--                    :multi="true"-->
              <!--                    @input="popupCallback"-->
              <!--                  />-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->

              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item :label="$t('附件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsSupplyFileId">-->
              <!--                  <j-upload v-model="model.goodsSupplyFileId" :number="9"></j-upload>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->
              <!--              <a-col :span="span">-->
              <!--                <a-form-model-item :label="$t('料车位置')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">-->
              <!--                  <a-input v-model="model.lcBinNo" :placeholder="$t('请输入料车位置')"></a-input>-->
              <!--                </a-form-model-item>-->
              <!--              </a-col>-->

              <a-col :span='span'>
                <a-form-model-item :label="$t('件条形码')" :labelCol='labelCol' :wrapperCol='wrapperCol' prop='jbar'>
                  <a-input v-model='model.jbar' :placeholder="$t('请输入件条形码')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('件烟列数')" :labelCol='labelCol' :wrapperCol='wrapperCol' prop='columns'>
                  <a-input v-model='model.columns' :placeholder="$t('请输入件烟列数')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('列条数')" :labelCol='labelCol' :wrapperCol='wrapperCol'
                                   prop='numofcolumns'>
                  <a-input v-model='model.numofcolumns' :placeholder="$t('请输入列条数')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('自然件条数')" :labelCol='labelCol' :wrapperCol='wrapperCol'
                                   prop='mtrrateqty'>
                  <a-input v-model='model.mtrrateqty' :placeholder="$t('请输入自然件条数')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('小车压烟速度')" :labelCol='labelCol' :wrapperCol='wrapperCol'
                                   prop='pressspeed'>
                  <a-input v-model='model.pressspeed' :placeholder="$t('请输入小车压烟速度')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('小车行走速度')" :labelCol='labelCol' :wrapperCol='wrapperCol'
                                   prop='runspeed'>
                  <a-input v-model='model.runspeed' :placeholder="$t('请输入小车行走速度')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('小车推烟速度')" :labelCol='labelCol' :wrapperCol='wrapperCol'
                                   prop='pushspeed'>
                  <a-input v-model='model.pushspeed' :placeholder="$t('请输入小车推烟速度')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('物料规格')" :labelCol='labelCol' :wrapperCol='wrapperCol'
                                   prop='itemType'>
                  <j-search-select-tag v-model='model.itemType' dict='goods_itemType'
                                       :placeholder="$t('请选择物料规格')" />
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('是否异型分拣')" :labelCol='labelCol' :wrapperCol='wrapperCol'
                                   prop='isAbnormal'>
                  <j-dict-select-tag type='radio' v-model='model.isAbnormal' dictCode='is_select'
                                     :placeholder="$t('是否异型分拣')" />
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('垛型数量')" :labelCol='labelCol' :wrapperCol='wrapperCol'
                                   prop='trayProp'>
                  <a-input v-model='model.trayProp' :placeholder="$t('请输入垛型数量')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('垛型代码')" :labelCol='labelCol' :wrapperCol='wrapperCol' prop='attr1'>
                  <a-input v-model='model.attr1' :placeholder="$t('请输入垛型代码')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('ABC分类')" :labelCol='labelCol' :wrapperCol='wrapperCol' prop='abc'>
                  <a-input v-model='model.abc' :placeholder="$t('请输入ABC分类')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('条支比率')" :labelCol='labelCol' :wrapperCol='wrapperCol' prop='tsize'>
                  <a-input v-model='model.tsize' :placeholder="$t('请输入条支比率')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('件支比率')" :labelCol='labelCol' :wrapperCol='wrapperCol' prop='jsize'>
                  <a-input v-model='model.jsize' :placeholder="$t('请输入件支比率')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('万支支比率')" :labelCol='labelCol' :wrapperCol='wrapperCol' prop='wsize'>
                  <a-input v-model='model.wsize' :placeholder="$t('请输入万支支比率')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span='span'>
                <a-form-model-item :label="$t('备注')" :labelCol='labelCol' :wrapperCol='wrapperCol' prop='remark'>
                  <a-input v-model='model.remark' :placeholder="$t('请输入备注')"></a-input>
                </a-form-model-item>
              </a-col>
            </a-row>
          </a-form-model>
        </j-form-container>
      </a-tab-pane>
      <a-tab-pane :tab="$t('供应商物料信息(子)')" :key='refKeys[1]' :forceRender='true'>
        <j-editable-table class:='ceshi' :ref='refKeys[1]' :loading='baseGoodsSupplyTable.loading'
                          :columns='baseGoodsSupplyTable.columns' :dataSource='baseGoodsSupplyTable.dataSource'
                          :maxHeight='300'
                          :disabled='formDisabled' :rowNumber='true' :rowSelection='true' :actionButton='true'
                          :class='title' />
      </a-tab-pane>
      <a-tab-pane :tab="$t('物料运输仓位信息(子)')" :key='refKeys[2]' :forceRender='true'>
        <j-editable-table
          :ref='refKeys[2]'
          :loading='baseGoodsTransportStorTable.loading'
          :columns='baseGoodsTransportStorTable.columns'
          :dataSource='baseGoodsTransportStorTable.dataSource'
          :maxHeight='300'
          :disabled='formDisabled'
          :rowNumber='true'
          :param='param2'
          @valueChange='valueChange'
          :rowSelection='true'
          :actionButton='true'
          :uniq='true'
        />
      </a-tab-pane>
    </a-tabs>
  </a-spin>
</template>

<script>
import { FormTypes, getRefPromise, VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
import { validateDuplicateValue } from '@/utils/util'
import { getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import { changeUnit } from '@/utils/util'

export default {
  name: 'HlBaseGoodsForm',
  mixins: [JEditableTableModelMixin],
  components: {},
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      labelCol: {
        xs: { span: 24 },
        sm: { span: 11 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 13 }
      },
      labelCol1: {
        xs: { span: 24 },
        sm: { span: 6 }
      },
      wrapperCol1: {
        xs: { span: 24 },
        sm: { span: 18 }
      },
      span: '6',
      labelCol2: {
        xs: { span: 24 },
        sm: { span: 4 }
      },
      wrapperCol2: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      model: {
        isActSeq: 0,
        isActDay: 0,
        isConfirm: 0,
        isRecheck: 0,
        isBatch: 0,
        isSourceBatch: 0
      },
      validatorRules: {
        whNo: [{ required: false, message: '请选择仓库!' }],
        materialName: [{ required: true, message: '请输入物料名称!' }],
        materialCode: [
          { required: true, message: '请输入物料件号!' },
          {
            validator: (rule, value, callback) =>
              validateDuplicateValue('base_goods', 'goods_No', value, this.model.id, callback)
          }
        ]
        // goodsNoOut: [{ required: true, message: '请输入物料件号外部!' }],
        // goodsFold: [{ required: true, message: '请输入物料层次!' }],
        // basicUnit: [{ required: true, message: '请选择基本单位!' }],
        // actDay: [{ required: true, message: '请输入有效期（天）!' }],
        // goodsType: [{ required: true, message: '请选择物料分类!' }],
        // goodsTypeDesc: [{ required: true, message: '请输入物料分类描述!' }],
        // goodsGroup: [{ required: true, message: '请输入物料用途!' }],
        // isActSeq: [{ required: true, message: '请选择是否启用序列号!' }],
        // isActDay: [{ required: true, message: '请选择是否启用效期管理!' }],
        // isConfirm: [{ required: true, message: '请选择是否需要复核数量!' }],
        // isRecheck: [{ required: true, message: '请选择是否需要稽核' }],
        // isBatch: [{ required: true, message: '请选择是否启用批次!' }],
        // isSourceBatch: [{ required: true, message: '请选择是否启用原厂批次!' }],
        // goodsGroupOut: [{ required: true, message: '请输入适用车型!' }],
        // maxStock: [{ required: true, message: '请输入库存上限!' }],
        // minStock: [{ required: true, message: '请输入库存上限!' }],
      },
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      refKeys: ['form', 'baseGoodsSupply', 'baseGoodsTransportStor'],
      tableKeys: ['form', 'baseGoodsSupply', 'baseGoodsTransportStor'],
      activeKey: 'form',
      // 物料仓储数据(子)
      // baseGoodsStorTable: {
      //   loading: false,
      //   dataSource: [],
      //   columns: [
      //     {
      //       title: this.$t('存储类型'),
      //       key: 'goodsStorTypeNo',
      //       // type: FormTypes.sel_search,
      //       type: FormTypes.select,
      //       dictCode: 'conf_stor_type,stor_type_name,stor_type_no',
      //       width: '200px',
      //       placeholder: '请选择${title}',
      //       defaultValue: '',
      //       // validateRules: [{ required: true, message: '${title}不能为空' }],
      //     },
      //     {
      //       title: this.$t('仓位编码'),
      //       key: 'goodsBinNo',
      //       // type: FormTypes.sel_search,
      //       type: FormTypes.select,
      //       dictCode: 'base_bin,bin_no,bin_no',
      //       width: '200px',
      //       placeholder: '请选择${title}',
      //       defaultValue: '',
      //       // validateRules: [{ required: true, message: '${title}不能为空' }],
      //     },
      //     {
      //       title: this.$t('库存'),
      //       key: 'goodsStock',
      //       type: FormTypes.input,
      //       width: '200px',
      //       placeholder: '请输入${title}',
      //       defaultValue: '',
      //       // validateRules: [{ required: true, message: '${title}不能为空' }],
      //     },
      //     {
      //       title: this.$t('仓储附件'),
      //       key: 'goodsFileId',
      //       type: FormTypes.upload,
      //       placeholder: '点击上传',
      //       width: '200px',
      //       // placeholder: '请输入${title}',
      //       defaultValue: '',
      //     },
      //     {
      //       title: this.$t('库存上限'),
      //       key: 'maxStock',
      //       type: FormTypes.input,
      //       width: '200px',
      //       placeholder: '请输入${title}',
      //       defaultValue: '',
      //     },
      //     {
      //       title: this.$t('库存下限'),
      //       key: 'minStock',
      //       type: FormTypes.input,
      //       width: '200px',
      //       placeholder: '请输入${title}',
      //       defaultValue: '',
      //     },
      //     {
      //       title: this.$t('控制数量'),
      //       key: 'controlNum',
      //       type: FormTypes.input,
      //       width: '200px',
      //       placeholder: '请输入${title}',
      //       defaultValue: '',
      //     },
      //     {
      //       title: this.$t('补充数量'),
      //       key: 'repNum',
      //       type: FormTypes.input,
      //       width: '200px',
      //       placeholder: '请输入${title}',
      //       defaultValue: '',
      //     },
      //   ],
      // },
      // 供应商物料信息(子)
      baseGoodsSupplyTable: {
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('仓库代码'),
            key: 'whNo',
            type: FormTypes.select,
            dictCode: 'conf_wh,wh_name,warehouseCode',
            width: '100px',
            placeholder: this.$t('请输入仓库代码'),
            defaultValue: '',
            validateRules: [{ required: true, message: '仓库代码不能为空' }]
          },
          {
            title: this.$t('供应商代码'),
            key: 'supplyNo',
            type: FormTypes.popup,
            popupCode: 'base_supply',
            destFields: 'supplyNo,supplyName',
            orgFields: 'supply_no,supply_zh_name',
            width: '150px',
            placeholder: this.$t('请输入供应商代码'),
            defaultValue: '',
            validateRules: [{ required: true, message: '供应商代码不能为空' }],
            className: 'title'
          },
          {
            title: this.$t('供应商名称'),
            key: 'supplyName',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入供应商名称'),
            defaultValue: '',
            disabled: true,
            validateRules: [{ required: true, message: '供应商名称不能为空' }]
          },
          {
            title: this.$t('检验类型'),
            key: 'mianjianType',
            type: FormTypes.select,
            dictCode: 'is_mianjian',
            width: '100px',
            placeholder: this.$t('请选择检验类型'),
            defaultValue: ''
          },
          {
            title: this.$t('是否送检'),
            key: 'isSongjian',
            type: FormTypes.select,
            dictCode: 'is_select',
            width: '100px',
            placeholder: this.$t('请选择是否送检'),
            defaultValue: ''
          },
          {
            title: this.$t('是否带板'),
            key: 'isStack',
            type: FormTypes.select,
            dictCode: 'is_select',
            width: '100px',
            placeholder: this.$t('请选择是否带板'),
            defaultValue: ''
          },
          {
            title: this.$t('检验数量'),
            key: 'songjianNum',
            type: FormTypes.input,
            dictCode: 'operation',
            width: '100px',
            placeholder: this.$t('请输入检验数量'),
            defaultValue: ''
          },
          {
            title: this.$t('库存上限'),
            key: 'maxStock',
            type: FormTypes.input,
            width: '100px',
            placeholder: this.$t('请输入库存上限'),
            defaultValue: ''
          },
          {
            title: this.$t('库存下限'),
            key: 'minStock',
            type: FormTypes.input,
            width: '100px',
            placeholder: this.$t('请输入库存下限'),
            defaultValue: ''
          },
          {
            title: this.$t('检验比例'),
            key: 'songjianBl',
            type: FormTypes.input,
            dictCode: 'operation',
            width: '100px',
            placeholder: this.$t('请输入检验比例'),
            defaultValue: ''
          },
          {
            title: this.$t('供应商物料编码'),
            key: 'supplyGoodsNo',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入供应商物料编码'),
            defaultValue: '',
            validateRules: [{ required: true, message: '供应商物料编码不能为空' }]
          },
          {
            title: this.$t('堆码层数'),
            key: 'dmNum',
            type: FormTypes.input,
            width: '100px',
            placeholder: this.$t('请输入堆码层数'),
            defaultValue: ''
          },
          {
            title: this.$t('每层箱数'),
            key: 'dmBoxNum',
            type: FormTypes.input,
            width: '100px',
            placeholder: this.$t('请输入每层箱数'),
            defaultValue: ''
          },
          {
            title: this.$t('每箱数量'),
            key: 'eachDBoxNum',
            type: FormTypes.input,
            width: '100px',
            placeholder: this.$t('请输入每箱数量'),
            defaultValue: ''
          },
          // {
          //   title: this.$t('物料分类'),
          //   key: 'goodsType',
          //   type: FormTypes.sel_search,
          //   width:"200px",
          //   placeholder: this.$t('请输入${title}'),
          //   defaultValue:'',
          // },
          // {
          //   title: this.$t('有效开始时间'),
          //   key: 'actStartDate',
          //   type: FormTypes.datetime,
          //   width: '200px',
          //   placeholder: this.$t('请选择${title}'),
          //   defaultValue: '',
          // },
          // {
          //   title: this.$t('有效结束时间'),
          //   key: 'actEndDate',
          //   type: FormTypes.datetime,
          //   width: '200px',
          //   placeholder: this.$t('请选择${title}'),
          //   defaultValue: '',
          // },
          {
            title: this.$t('物料供应商附件'),
            key: 'goodsSupplyFileId',
            type: FormTypes.file,
            token: true,
            responseName: 'message',
            width: '200px',
            placeholder: this.$t('请选择文件'),
            defaultValue: ''
          }
        ]
      },
      // 物料转换单位(子)
      // baseGoodsChangeUnitTable: {
      //   loading: false,
      //   dataSource: [],
      //   columns: [
      //     {
      //       title: this.$t('原始单位'),
      //       key: 'ysUnit',
      //       // type: FormTypes.sel_search,
      //       type: FormTypes.select,
      //       dictCode: 'base_unit,unit,unit',
      //       width: '200px',
      //       placeholder: '请选择${title}',
      //       defaultValue: '',
      //       validateRules: [{ required: true, message: '${title}不能为空' }],
      //     },
      //     {
      //       title: this.$t('转换系数'),
      //       key: 'changeRatio',
      //       type: FormTypes.input,
      //       width: '200px',
      //       placeholder: '请输入${title}',
      //       defaultValue: '',
      //       validateRules: [{ required: true, message: '${title}不能为空' }],
      //     },
      //     {
      //       title: this.$t('转换单位'),
      //       key: 'changeUnit',
      //       // type: FormTypes.sel_search,
      //       type: FormTypes.select,
      //       dictCode: 'base_unit,unit,unit',
      //       width: '200px',
      //       placeholder: '请选择${title}',
      //       defaultValue: '',
      //     },
      //     {
      //       title: this.$t('长'),
      //       key: 'longs',
      //       type: FormTypes.input,
      //       width: '200px',
      //       placeholder: '请输入${title}',
      //       defaultValue: '',
      //     },
      //     {
      //       title: this.$t('宽'),
      //       key: 'widths',
      //       type: FormTypes.input,
      //       width: '200px',
      //       placeholder: '请输入${title}',
      //       defaultValue: '',
      //     },
      //     {
      //       title: this.$t('高'),
      //       key: 'heighs',
      //       type: FormTypes.input,
      //       width: '200px',
      //       placeholder: '请输入${title}',
      //       defaultValue: '',
      //     },
      //     {
      //       title: this.$t('净重'),
      //       key: 'nw',
      //       type: FormTypes.input,
      //       width: '200px',
      //       placeholder: '请输入${title}',
      //       defaultValue: '',
      //     },
      //     {
      //       title: this.$t('毛重'),
      //       key: 'gw',
      //       type: FormTypes.input,
      //       width: '200px',
      //       placeholder: '请输入${title}',
      //       defaultValue: '',
      //     },
      //     {
      //       title: this.$t('最大顶部负荷'),
      //       key: 'maxLoad',
      //       type: FormTypes.input,
      //       width: '200px',
      //       placeholder: '请输入${title}',
      //       defaultValue: '',
      //     },
      //     {
      //       title: this.$t('条码'),
      //       key: 'barCode',
      //       type: FormTypes.input,
      //       width: '200px',
      //       placeholder: '请输入${title}',
      //       defaultValue: '',
      //     },
      //   ],
      // },
      // 物料运输仓位信息(子)
      baseGoodsTransportStorTable: {
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('仓库代码'),
            key: 'whNo',
            type: FormTypes.select,
            dictCode: 'conf_wh,wh_name,warehouseCode',
            width: '100px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }]
          },
          {
            title: this.$t('存储类型'),
            key: 'storTypeNo',
            type: FormTypes.popup,
            popupCode: 'conf_stor_type',
            destFields: 'storTypeNo,storTypeName',
            orgFields: 'stor_type_no,stor_type_name',
            width: '100px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }]
          },
          {
            title: this.$t('存储类型名称'),
            key: 'storTypeName',
            type: FormTypes.input,
            width: '100px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            disabled: true,
            validateRules: [{ required: true, message: '${title}不能为空' }]
          },
          {
            title: this.$t('SNP'),
            key: 'transportNum1',
            type: FormTypes.input,
            width: '100px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }]
          },
          {
            title: this.$t('供应商代码'),
            key: 'supplyNo',
            type: FormTypes.popup,
            popupCode: 'base_supply',
            destFields: 'supplyNo,supplyName',
            orgFields: 'supply_no,supply_zh_name',
            width: '150px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }],
            className: 'title'
          },
          {
            title: this.$t('供应商名称'),
            key: 'supplyName',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }]
          },
          {
            title: this.$t('供应商物料编码'),
            key: 'supplyGoodsNo',
            type: FormTypes.input,
            width: '150px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }]
          },
          {
            title: this.$t('单位'),
            key: 'transportUnit1',
            type: FormTypes.popup,
            popupCode: 'base_unit',
            destFields: 'transportUnit1',
            orgFields: 'unit',
            width: '100px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }]
          },
          {
            title: this.$t('盛具类型'),
            key: 'transportName1',
            type: FormTypes.popup,
            popupCode: 'base_container',
            destFields: 'transportName1',
            orgFields: 'container_type',
            width: '150px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }]
          },
          {
            title: this.$t('存放区域'),
            key: 'fixedBin',
            type: FormTypes.popup,
            popupCode: 'base_bin_sup',
            destFields: 'fixedBin',
            orgFields: 'bin_no',
            width: '200px',
            placeholder: this.$t('请输入'),
            multi: true,
            defaultValue: ''
            // validateRules: [{ required: true, message: '${title}不能为空' }],
          },
          {
            title: this.$t('仓位上限'),
            key: 'maxBin',
            type: FormTypes.input,
            width: '80px',
            placeholder: this.$t('请输入'),
            defaultValue: ''
          },
          {
            title: this.$t('仓位下限'),
            key: 'minBin',
            type: FormTypes.input,
            width: '80px',
            placeholder: this.$t('请输入'),
            defaultValue: ''
          },
          {
            title: this.$t('盛具存放数量'),
            key: 'maxStackNum',
            type: FormTypes.input,
            width: '80px',
            placeholder: this.$t('请输入'),
            defaultValue: ''
          },
          {
            title: this.$t('控制数量'),
            key: 'controlNum',
            type: FormTypes.input,
            width: '80px',
            placeholder: this.$t('请输入'),
            defaultValue: ''
          },
          {
            title: this.$t('补充数量'),
            key: 'repNum',
            type: FormTypes.input,
            width: '80px',
            placeholder: this.$t('请输入'),
            defaultValue: ''
          },
          {
            title: this.$t('取整数量'),
            key: 'intNum',
            type: FormTypes.input,
            width: '80px',
            placeholder: this.$t('请输入'),
            defaultValue: ''
          },
          {
            title: this.$t('仓储附件'),
            key: 'goodsFileId',
            type: FormTypes.file,
            token: true,
            responseName: 'message',
            width: '150px',
            placeholder: this.$t('请选择'),
            defaultValue: ''
          },
          {
            title: this.$t('是否打印条码'),
            key: 'barCode',
            type: FormTypes.select,
            dictCode: 'is_select',
            width: '100px',
            placeholder: this.$t('请选择'),
            defaultValue: ''
          },
          {
            title: this.$t('是否需要确认交接'),
            key: 'isConfirm',
            type: FormTypes.select,
            dictCode: 'is_select',
            width: '250px',
            placeholder: this.$t('请选择'),
            defaultValue: ''
          }
        ]
      },
      url: {
        add: '/base/baseGoods/add',
        edit: '/base/baseGoods/edit',
        baseGoodsStor: {
          list: '/base/baseGoods/queryBaseGoodsStorByMainId'
        },
        baseGoodsSupply: {
          list: '/base/baseGoods/queryBaseGoodsSupplyByMainId'
        },
        baseGoodsChangeUnit: {
          list: '/base/baseGoods/queryBaseGoodsChangeUnitByMainId'
        },
        baseGoodsTransportStor: {
          list: '/base/baseGoods/queryBaseGoodsTransportStorByMainId'
        }
      },
      GoodsTransportStor: [],
      param2: {
        supply_no_sup: ' and supply_no = \'-1\' '
      }
    }
  },
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BASE_MODULES_HLBASEGOODSFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\base\modules\HlBaseGoodsForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
  },
  methods: {
    addBefore() {
      this.baseGoodsSupplyTable.dataSource = []
      this.baseGoodsTransportStorTable.dataSource = []
      this.model = {
        isActSeq: 0,
        isActDay: 0,
        isConfirm: 0,
        isRecheck: 0,
        isBatch: 0,
        isSourceBatch: 0
      }
    },
    getAllTable() {
      let values = this.tableKeys.map((key) => getRefPromise(this, key))
      return Promise.all(values)
    },
    /** 调用完edit()方法之后会自动调用此方法 */
    editAfter() {
      this.$nextTick(() => {
      })
      // 加载子表数据
      if (this.model.id) {
        // 单位换算
        let lengthUnit = this.$store.state.app.lengthUnit
        let weightUnit = this.$store.state.app.weightUnit
        this.model.longs = changeUnit(this.model.longs, 'CM', lengthUnit)
        this.model.widths = changeUnit(this.model.widths, 'CM', lengthUnit)
        this.model.heighs = changeUnit(this.model.heighs, 'CM', lengthUnit)
        this.model.nw = changeUnit(this.model.nw, 'CM', weightUnit)
        let params = { id: this.model.materialCode }
        // this.requestSubTableData(this.url.baseGoodsStor.list, params, this.baseGoodsStorTable)
        this.requestSubTableData(this.url.baseGoodsSupply.list, params, this.baseGoodsSupplyTable)
        // this.requestSubTableData(this.url.baseGoodsChangeUnit.list, params, this.baseGoodsChangeUnitTable)
        this.requestSubTableData(this.url.baseGoodsTransportStor.list, params, this.baseGoodsTransportStorTable)
      }
    },
    //校验所有一对一子表表单
    validateSubForm(allValues) {
      console.log(213123)
      return new Promise((resolve, reject) => {
        Promise.all([])
          .then(() => {
            resolve(allValues)
          })
          .catch((e) => {
            if (e.error === VALIDATE_NO_PASSED) {
              // 如果有未通过表单验证的子表，就自动跳转到它所在的tab
              this.activeKey = e.index == null ? this.activeKey : this.refKeys[e.index]
            } else {
              console.error(e)
            }
          })
      })
    },
    /** 整理成formData */
    classifyIntoFormData(allValues) {
      console.log(allValues)
      // 单位换算
      let lengthUnit = this.$store.state.app.lengthUnit
      let weightUnit = this.$store.state.app.weightUnit
      this.model.omsLongs = changeUnit(this.model.omsLongs, lengthUnit, 'CM')
      this.model.omsWidths = changeUnit(this.model.omsWidths, lengthUnit, 'CM')
      this.model.omsHeighs = changeUnit(this.model.omsHeighs, lengthUnit, 'CM')
      this.model.omsSuttle = changeUnit(this.model.omsSuttle, weightUnit, 'CM')
      let main = Object.assign(this.model, allValues.formValue)
      return {
        ...main, // 展开
        // baseGoodsStorList: allValues.tablesValue[0].values,
        baseGoodsSupplyList: allValues.tablesValue[1].values,
        // baseGoodsChangeUnitList: allValues.tablesValue[2].values,
        baseGoodsTransportStorList: allValues.tablesValue[2].values
      }
    },
    validateError(msg) {
      this.$message.error(msg)
    },
    close() {
      this.visible = false
      this.GoodsTransportStor = []
      this.$emit('close')
      console.log('触发了')
      this.$refs.form.clearValidate()
    },
    valueChange(pop) {
      let row = pop.row
      if (row.supplyNo) {
        this.goodsNoChange(row.supplyNo, row.storTypeNo)
      }
      if (row.storTypeNo) {
        this.storTypeNoChange(row.storTypeNo)
      }
    },
    goodsNoChange(supplierCode, storTypeNo) {
      this.param2 = {
        supply_no_sup: ' and supply_no = \'' + supplierCode + '\'  and goods_stor_type_No = \'' + storTypeNo + '\' '
      }
    },
    storTypeNoChange(storTypeNo) {
      if ('500,510,520'.indexOf(storTypeNo) === -1) {
        this.param2 = {
          supply_no_sup: ' and goods_stor_type_No = \'' + storTypeNo + '\' '
        }
      }
    },
    popupCallback(value, row) {
      this.model = Object.assign(this.model, row)
    }
  }
}
</script>

<style lang='less' scoped>
::v-deep {
  .input-table .thead .td {
    flex: 1 !important;
  }

  .input-table .tbody .td {
    flex: 1 !important;
    padding: 14px 20px 14px 0;
  }
}
</style>