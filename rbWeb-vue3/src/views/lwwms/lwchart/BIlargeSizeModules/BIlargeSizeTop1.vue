<template>
    <a-spin :spinning="loading" class="content">
        <div class="title"> 实际入库数 </div>
        <div class="content_body">
            <div class="" id="sxtop12" style="overflow: hidden;">
                <div id="sxtop1" style="  width: 100%;  height: 100%;"></div>
            </div>
            <div class="right">
                <div>
                    <p>今日入库数</p>
                    <p style="color:rgb(0,248,161);font-size:18px">{{ obj.query01 }} <span
                            style="font-size: 14px;">台</span></p>
                </div>
                <div>
                    <p>昨日入库数</p>
                    <p style="color:rgb(0,248,161);font-size:18px">{{ obj.query02 }} <span
                            style="font-size: 14px;">台</span></p>
                </div>
            </div>
        </div>
    </a-spin>
</template>

<script>
import { getAction } from '@/api/manage'
import * as echart from 'echarts';

export default {
    name: 'BIlargeSizeTop1',
    components: {},
    data() {
        return {
            loading: false,
            myChart: null,
            data: [0, 0, 0, 0, 0],
            obj: {
                query01: 0,
                query02: 0,
            },
            width: 0,
            height: 0,
            maxWidth: 0,
            maxHeight: 0,
            isMax: 0
        }
    },
    created() {
    },
    mounted() {
    },
    methods: {
        init(e) {
            if (e != 1) {
                this.loading = true
            }
            this.isMax = 1
            getAction('/base/lwpdaGapi/getList', { query02: 1, listType: 'biRuku' }).then((res) => {
                this.loading = false
                if (res.success && res.result.records.length != 0) {
                    let arr = res.result.records
                    this.data = [arr[0].query01, arr[1].query01, arr[2].query01, arr[3].query01, arr[4].query01]
                    let num = 0
                    this.data.map(item => {
                        num += Number(item)
                    })
                    this.obj.query01 = num
                    this.obj.query02 = arr[5].query01
                }
                this.init2(this.data)
            })
        },
        zhixingdonghua(W, H) {
            if (this.myChart) {
                let option = this.myChart.getOption();
                this.myChart.clear();
                this.$nextTick(() => {
                    let width = 0
                    let height = 0
                    let that = this
                    setTimeout(() => {
                        var chartContainer = document.getElementById('sxtop12');
                        width = chartContainer.clientWidth;
                        height = chartContainer.clientHeight;
                        that.myChart.setOption(option);
                        that.myChart.resize({
                            width: width,
                            height: height
                        });
                        that.loading = false
                    }, 600);
                })
            }
        },
        donghua() {
            let option = this.myChart.getOption();
            this.myChart.clear();
            this.myChart.setOption(option);
        },
        init2(data) {
            var chartDom = document.getElementById('sxtop1');
            this.width = chartDom.clientWidth;
            this.height = chartDom.clientHeight;
            this.myChart = echart.init(chartDom);
            var option;
            option = {
                color: ['rgb(33,81,163)'], // 设置柱子颜色
                grid: {
                    left: '10%',   // 设置图表左边距
                    right: '2%',  // 设置图表右边距
                    top: '10%',    // 设置图表上边距
                    bottom: '12%'  // 设置图表下边距
                },
                xAxis: {
                    type: 'category',
                    data: ['材料', '成品', '半成品'],
                    axisLine: { // 设置X轴线颜色
                        lineStyle: {
                            color: 'rgb(101,162,197)' // X轴线颜色
                        }
                    },
                    axisLabel: { // 设置X轴文字样式
                        color: 'rgb(101,162,197)' // X轴文字颜色
                    },
                    axisTick: { // 去除X轴刻度线
                        show: false
                    }
                },
                yAxis: {
                    type: 'value',
                    axisLine: { // 设置Y轴线颜色
                        lineStyle: {
                            color: 'rgb(101,162,197)' // Y轴线颜色
                        }
                    },
                    splitLine: { // 设置分割线样式
                        lineStyle: {
                            color: ['rgb(101,162,197)'], // 分割线颜色
                        }
                    },
                    axisLabel: { // 设置Y轴文字样式
                        color: 'rgb(101,162,197)' // Y轴文字颜色
                    }
                },
                series: [
                    {
                        data: data,
                        type: 'bar',
                        barWidth: '40%', // 设置柱子宽度
                        label: { // 设置柱子上的文字样式
                            show: true,
                            position: 'top', // 文字显示在柱子顶部
                            color: "#fff"
                        },
                        itemStyle: { // 添加这一段来设置柱子的样式
                            color: new echart.graphic.LinearGradient(0, 0, 0, 1, [ // 渐变色的定义
                                { offset: 0, color: 'rgb(33,81,163)' }, // 渐变起始颜色
                                { offset: 1, color: 'rgb(53,166,223)' }   // 渐变结束颜色
                            ])
                        }
                    }
                ]
            };
            option && this.myChart.setOption(option);
        }
    }
}
</script>
<style scoped lang="less">
.content {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    border-radius: 20px;
    position: relative;
    overflow: hidden;
    z-index: 1;

    .title {
        margin: 5px auto 0;
        width: 45%;
        height: 40px;
        background-image: url('../../../../assets/Bi/title.png');
        background-size: 100% 100%;
        background-position: center;
        background-repeat: no-repeat;
        text-align: center;
        line-height: 40px;
        font-size: 24px;
        font-weight: 500;
        color: rgb(57, 214, 254);
    }

    .content_body {
        display: flex;
        color: rgb(57, 214, 254);
        height: calc(100% - 55px);
        flex: 1;

        #sxtop12 {
            width: 80%;
            height: calc(100% - 5px);
        }

        .right {
            width: 20%;
            height: 100%;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: space-around;
            margin-right: 20px;

            p {
                margin: 0;
            }

            div {
                width: 100%;
                height: 35%;
                background-image: url('../../../../assets/Bi/RUKUSHU.png');
                background-size: 100% 100%;
                background-position: center;
                background-repeat: no-repeat;
                padding: 15px;

                p {
                    color: rgb(40, 181, 230);
                    text-align: right;

                    &:first-child {
                        text-align: left;
                        font-size: 16px;
                    }
                }
            }
        }
    }

    /deep/ .ant-spin-nested-loading {
        width: 100%;
        height: 100%;
        display: flex;
        flex-direction: column;
    }

    /deep/ .ant-spin-container {
        width: 100%;
        height: 100%;
        display: flex;
        flex-direction: column;
    }
}
</style>

