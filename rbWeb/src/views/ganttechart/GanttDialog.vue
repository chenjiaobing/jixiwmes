<template>
  <a-modal
    :visible.sync="visible"
    title="Basic Modal"
    @ok="handleOk"
    width="80%"
    wrapClassName="full-modal"
    @cancel="handleCancel"
  >
    <div class="app-container">
      <div ref="gantts" class="left-container" />
    </div>
  </a-modal>
</template>
<script>
import gantts from 'dhtmlx-gantt' // 引入模块
// import 'dhtmlx-gantt/codebase/dhtmlxgantt.css'
import 'dhtmlx-gantt/codebase/skins/dhtmlxgantt_terrace.css' // 皮肤
import 'dhtmlx-gantt/codebase/locale/locale_cn' // 本地化
import 'dhtmlx-gantt/codebase/ext/dhtmlxgantt_tooltip.js' // 任务条悬浮提示
import { getAction } from '@/api/manage'

export default {
  name: 'Gantts',
  data() {
    return {
      visible: false,
      tasks: {
        data: []
      }
    }
  },
  methods: {
    // 开始时间-结束时间参数
    DateDifference: function (strDateStart, strDateEnd) {
      const begintime_ms = Date.parse(new Date(strDateStart.replace(/-/g, '/'))) // begintime 为开始时间
      const endtime_ms = Date.parse(new Date(strDateEnd.replace(/-/g, '/'))) // endtime 为结束时间
      const date3 = endtime_ms - begintime_ms // 时间差的毫秒数
      const days = Math.floor(date3 / (24 * 3600 * 1000))
      return days
    },
    initData: function () {
      getAction('/aps/getgantdata', {
        gantType: 'gantetu'
      }).then((res) => {
        if (res.success) {
          const list = {
            result: [
              {
                id: 1,
                text: '管理员',
                open: 'true',
                parent: '',
                duration: '-59206.00',
                start_date: '2022-08-17 02:00:00',
                open: 'true'
              },
              {
                id: 2,
                render: 'split',
                text: '管理员1',
                open: 'true',
                parent: 1
              },
              {
                id: 100,
                parent: 2,
                start_date: '2022-08-19 07:20:00',
                duration: '3',
                text: '玩游戏',
                toolTipsTxt: '18:40_0_box111_box-10.00',
                open: 'true',
                type: '1'
              },
              {
                id: 101,
                parent: 2,
                start_date: '2022-08-19 13:20:00',
                duration: '5',
                text: '事情一',
                toolTipsTxt: '18:40_0_box111_box-10.00',
                open: 'true',
                type: '2'
              },
              {
                id: 102,
                parent: 2,
                start_date: '2022-08-19 18:20:00',
                duration: '2',
                text: '事情二',
                toolTipsTxt: '18:40_0_box111_box-10.00',
                open: 'true',
                type: '3'
              },

              // 第二组
              {
                id: 3,
                name: '小草',
                age: 16,
                render: 'split',
                text: '管理员2',
                open: 'true',
                parent: 1
              },
              {
                id: 104,
                parent: 3,
                start_date: '2022-08-20 02:20:00',
                end_date: '2022-08-20 08:00:00',
                text: '玩游戏',
                color: '#E6A23C',
                open: 'true'
              },
              {
                id: 105,
                parent: 3,
                start_date: '2022-08-20 9:10:00',
                end_date: '2022-08-20 13:00:00',
                text: '事情四',
                color: '#909399',
                open: 'true'
              },
              {
                id: 106,
                parent: 3,
                start_date: '2022-08-20 17:20:00',
                end_date: '2022-08-20 20:00:00',
                text: '事情五',
                color: '#67C23A',
                open: 'true'
              },

              // 第三组
              {
                id: 4,
                name: '小草',
                age: 16,
                render: 'split',
                text: '管理员2',
                open: 'true',
                parent: 1
              },
              {
                id: 107,
                parent: 4,
                start_date: '2022-08-21 02:20:00',
                end_date: '2022-08-21 08:00:00',
                text: '玩游戏',
                color: '#E6A23C',
                open: 'true'
              },
              {
                id: 108,
                parent: 4,
                start_date: '2022-08-21 9:10:00',
                end_date: '2022-08-21 13:00:00',
                text: '事情四',
                color: '#909399',
                open: 'true'
              },
              {
                id: 109,
                parent: 4,
                start_date: '2022-08-21 17:20:00',
                end_date: '2022-08-21 20:00:00',
                text: '事情五',
                color: '#67C23A',
                open: 'true'
              }
            ]
          }
          this.tasks.data = list.result.map(function (current, ind, arry) {
            let newObj = {}
            if (current.type) {
              // 存在type字段 说明非一级菜单，判断阶段的具体类型 设置不同颜色
              if (current.type == 1) {
                // 冒烟
                newObj = Object.assign({}, current, { color: '#fcca02' })
              } else if (current.type == 2) {
                // 单元
                newObj = Object.assign({}, current, { color: '#fec0dc' })
              } else if (current.type == 3) {
                // 回归
                newObj = Object.assign({}, current, { color: '#62ddd4' })
              } else if (current.type == 4) {
                newObj = Object.assign({}, current, { color: '#d1a6ff' })
              }
            } else {
              // 一级菜单是蓝色的
              newObj = Object.assign({}, current, { color: '#5692f0' })
            }

            return newObj
          })
          this.init()
        }
      })
    },
    init() {
      // 设置图表区域的日期坐标最大值 var date = new Date(dateString.replace(/-/,"/"))
      //  gantt.config.start_date = new Date("2020-04-08".replace(/-/,"/")) ;
      // gantt.config.end_date = new Date("2020-04-18".replace(/-/,"/")) ; //结束时间需要+1天

      // 自适应甘特图的尺寸大小, 使得在不出现滚动条的情况下, 显示全部任务
      gantts.config.autosize = true
      // 只读模式
      gantts.config.readonly = true
      // 是否显示左侧树表格
      gantts.config.show_grid = true
      // 表格列设置
      gantts.config.columns = [
        { name: 'text', label: '资源名称', tree: true, width: '250' }
        // { name: 'start_date', label: '开始时间', tree: true, width: '160' },
        // { name: 'duration',label: '时长',align: 'center',template: function (obj) {
        //   return obj.duration + '分钟'
        // },
        // },
        /* {name:"start_date", label:"开始时间", align: "center" },

        {name:"end_date",   label:"结束时间",   align: "center" }, */
      ]
      // 时间轴图表中，如果不设置，只有行边框，区分上下的任务，设置之后带有列的边框，整个时间轴变成格子状。
      gantts.config.show_task_cells = false
      // 设置x轴日期
      gantts.config.scale_unit = 'hour'
      gantts.config.duration_unit = 'hour'
      gantts.config.step = 2
      gantts.config.date_scale = '%H'
      // gantts.config.date_format = "%Y-%m-%d %H:%i";

      // 当task的长度改变时，自动调整图表坐标轴区间用于适配task的长度
      gantts.config.fit_tasks = true
      // 在时间线上增加一行显示星期
      gantts.config.subscales = [{ unit: 'day', step: 1, date: '%Y' + '年' + '%M' + '%d' + '日' }]

      // gantts.attachEvent('onTaskClick', function (id, e) {
      //   console.log(id,'565656')
      //   return true
      // })

      // gantts.attachEvent("onTaskSelected",function(id){
      //   console.log(id);
      // })
      // 时间轴图表中，任务条形图的高度
      gantts.config.task_height = 28

      gantts.config.min_column_width = 10
      // 时间轴图表中，甘特图的高度
      // .config.row_height = 36
      // 从后端过来的数据格式化
      gantts.config.xml_date = '%Y-%m-%d %H:%i'
      // 任务条显示内容
      gantts.templates.task_text = function (start, end, task) {
        return (
          "<span style='font-size: 14px' class='taskTextClick'>" + task.text + '(' + task.duration + ')' + '</span>'
        )
      }
      // gantts.templates.task_class = function(start, end, task){return "xx";};
      // 悬浮
      gantts.templates.tooltip_text = function (start, end, task) {
        return "<span style='font-size: 14px'>" + task.toolTipsTxt + '</span>'
      }

      gantts.templates.scale_cell_class = function (date) {
        /* if(date.getDay()== 0 || date.getDay()== 6){
          return "weekend";
        } */
        return 'weekend'
      }
      // 任务栏周末亮色
      /* gantts.templates.task_cell_class = function(item,date){
        if(date.getDay()== 0 || date.getDay()== 6){
          return "weekend";
        }
      }; */
      // 任务条上的文字大小 以及取消border自带样式
      gantts.templates.task_class = function (start, end, item) {
        return item.$level == 0 ? 'firstLevelTask' : 'secondLevelTask'
      }
      // 初始化
      gantts.init(this.$refs.gantts)

      // var aa = document.getElementsByClassName('taskTextClick')
      // console.log(aa,'555');
      // 数据解析
      gantts.parse(this.tasks)
    },
    open(e) {
      this.visible = true
      this.initData()
    },
    handleCancel() {
      this.$emit('initData')
      this.visible = false
    },
    handleOk() {
      this.$emit('initData')
      this.visible = false
    }
  }
}
</script>
<style lang="scss" scoped>
.firstLevelTask {
  border: none;
  .gantt_task_content {
    // font-weight: bold;
    font-size: 13px;
  }
}

.secondLevelTask {
  border: none;
}

.thirdLevelTask {
  border: 2px solid #da645d;
  color: #da645d;
  background: #da645d;
}

.milestone-default {
  border: none;
  background: rgba(0, 0, 0, 0.45);
}

.milestone-unfinished {
  border: none;
  background: #5692f0;
}

.milestone-finished {
  border: none;
  background: #84bd54;
}

.milestone-canceled {
  border: none;
  background: #da645d;
}

html,
body {
  margin: 0px;
  padding: 0px;
  height: 100%;
  overflow: hidden;
}

.container {
  height: 900px;
  .left-container {
    height: 100%;
  }
}

.left-container {
  height: 600px;
}

.gantt_scale_line {
  border-top: 0;
}

.weekend {
  //background:#f4f7f4!important;
  color: #000000 !important;
}

.gantt_selected .weekend {
  background: #f7eb91 !important;
}

.gantt_task_content {
  text-align: left;
  padding-left: 10px;
}

//上面任务条样式
.gantt_task_scale {
  height: 45px !important;
}

.gantt_task .gantt_task_scale .gantt_scale_cell {
  line-height: 30px !important;
  height: 28px !important;
}

::v-deep .gantt_dependent_task {
  background-color: #fff !important;
}

::v-deep .gantt_task_line {
  border: none;
}
</style>
