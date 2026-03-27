<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="路径" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsPath">
              <!-- <a-input v-model="model.omsPath" placeholder="请输入路径"  ></a-input> -->
              <j-search-select-tag
                placeholder="请选择路径"
                v-model="model.omsPath"
                :dictOptions="dictOptions2"></j-search-select-tag>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="文件地址" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsUrl">
              <j-upload v-model="model.omsUrl"   :number="1"></j-upload>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="是否启用" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsParameter">
              <!-- <a-input v-model="model.omsParameter" placeholder="请输入omsParameter"  ></a-input> -->
               <j-dict-select-tag type="radio" v-model="model.omsParameter" dictCode="is_select" :placeholder="$t('请输入主键重复是否覆盖')"/>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
</template>
    </j-form-container>
  </a-spin>
</template>

<script>

  import { httpAction, getAction } from '@/api/manage'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'OmsTemplateForm',
    components: {
    },
    props: {
      //表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      }
    },
    data () {
      return {
        model:{
         },
        labelCol: {
          xs: { span: 24 },
          sm: { span: 5 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/jeeoms/omsTemplate/add",
          edit: "/jeeoms/omsTemplate/edit",
          queryById: "/jeeoms/omsTemplate/queryById"
        },
        dictOptions2:[]
      }
    },
    computed: {
      formDisabled() {
        return this.disabled
      },
    },
    created () {
       //备份model原始值
      this.modelDefault = JSON.parse(JSON.stringify(this.model));
    },
    methods: {
      init() {
        var newArr = []; // 用于存放转换后的数组
        var newObj = {};// 用于存放转换后的对象
        function arrOfOneDimension(arr) {
          arr.forEach((item) => {
            newArr.push({name:item.name,path:item.path,title:item.meta.title});
            if (Array.isArray(item.children)) {
              arrOfOneDimension(item.children); // // 如果还是数组继续递归调用
            }
          });
          return newArr;
        }
        let arr = arrOfOneDimension(this.$store.getters.permissionList)
        let arr2 = []
        arr.map(item=>{
          if(item.name.indexOf("-") != -1 && (item.path.indexOf('oms') != -1 || item.path.indexOf('wms') != -1 )) {
            let srtarr = item.path.split('/')
            arr2.push({
              text:item.title,
              value:srtarr[srtarr.length-1]
            })
          }
        })
        console.log(arr2,'-0----');
        this.dictOptions2 = arr2
      },
      add () {
        this.init()
        this.edit(this.modelDefault);
      },
      edit (record) {
        this.model = Object.assign({}, record);
        this.visible = true;
      },
      submitForm () {
        const that = this;
        // 触发表单验证
        this.$refs.form.validate(valid => {
          if (valid) {
            that.confirmLoading = true;
            let httpurl = '';
            let method = '';
            if(!this.model.id) {
              httpurl+=this.url.add;
              method = 'post';
            }else{
              httpurl+=this.url.edit;
               method = 'put';
            }
            httpAction(httpurl,this.model,method).then((res)=>{
              if(res.success) {
                that.$message.success(res.message);
                that.$emit('ok');
              }else{
                that.$message.warning(res.message);
              }
            }).finally(() => {
              that.confirmLoading = false;
            })
          }
         
        })
      },
    }
  }
</script>
