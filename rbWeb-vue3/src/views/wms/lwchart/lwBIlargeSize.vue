<template>
    <a-card :bordered='false' class="bodyss">
        <a-button style="margin-left: 8px"  @click="toggleFullScreen" type="primary"> {{$t('查看大屏')}} <a-icon type="fullscreen" /></a-button>
        <div ref="fullscreenElement" class="bi_daping" v-show="show">
            <div class="title22">仓库看板</div>
            <div class="title">
                <div class="title1">{{ day }}</div>
                <div class="title2">
                    <p>{{ time2 }}</p>
                    <p>{{ Week }}</p>
                </div>
            </div>
            <div class="byte">
                <div class="top">
                    <div class="top1">
                        <BIlargeSizeTop1 ref="BIlargeSizeTop1" />
                        <span class="box-one"></span>
                        <span class="box-two"></span>
                    </div>
                    <div class="top2">
                        <BIlargeSizeTop2 ref="BIlargeSizeTop2" />
                        <span class="box-one"></span>
                        <span class="box-two"></span>
                    </div>
                </div>
                <div class="bottom">
                    <div class="bottom1">
                        <BIlargeSizeTopBottom12 ref="BIlargeSizeTopBottom12" />
                        <span class="box-one"></span>
                        <span class="box-two"></span>
                    </div>
                    <div style="width: 50%;height: 100%;display: flex;">
                        <div class="bottom2">
                            <BIlargeSizeTopBottom2 ref="BIlargeSizeTopBottom2" />
                            <span class="box-one"></span>
                            <span class="box-two"></span>
                        </div>
                        <div class="bottom3">
                            <BIlargeSizeTopBottom3 ref="BIlargeSizeTopBottom3" />
                            <span class="box-one"></span>
                            <span class="box-two"></span>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </a-card>
</template>

<script>
import { getAction } from '@/api/manage'
import BIlargeSizeTop1 from './BIlargeSizeModules/BIlargeSizeTop1.vue'
import BIlargeSizeTop2 from './BIlargeSizeModules/BIlargeSizeTop2.vue'
import BIlargeSizeTopBottom12 from './BIlargeSizeModules/BIlargeSizeTopBottom12.vue'
import BIlargeSizeTopBottom2 from './BIlargeSizeModules/BIlargeSizeTopBottom2.vue'
import BIlargeSizeTopBottom3 from './BIlargeSizeModules/BIlargeSizeTopBottom3.vue'

export default {
    name: 'BIlargeSize',
    components: { BIlargeSizeTop1, BIlargeSizeTop2, BIlargeSizeTopBottom12, BIlargeSizeTopBottom2, BIlargeSizeTopBottom3, },
    data() {
        return {
            description: '',
            dataList: [],
            confirmLoading: false,
            queryParam: {},
            ISreli: false,
            haloStyle: {},
            time: null,
            time3: null,
            time2: '',
            day: '',
            Week: '',
            obj:{
                top1W:0,
                top1H:0,
                top1MW:0,
                top1MH:0,

                top2W:0,
                top2H:0,
                top2MW:0,
                top2MH:0,

                bottom1W:0,
                bottom1H:0,
                bottom1MW:0,
                bottom1MH:0,
            },
            show:false
        }
    },
    created() {
    },
    mounted() {
        document.addEventListener('fullscreenchange', this.resizeChange);
        this.day = this.getTodayDate()
        this.Week = this.getDayOfWeek()
        this.settime3()
        this.$refs.BIlargeSizeTop1.init()
        this.$refs.BIlargeSizeTop2.init()
        this.$refs.BIlargeSizeTopBottom12.init()
        this.$refs.BIlargeSizeTopBottom2.init()
        this.$refs.BIlargeSizeTopBottom3.init()
        this.settime()
        this.settime4()
    },
    beforeUnmount() {
        document.removeEventListener('fullscreenchange', this.resizeChange);
    },
    methods: {
        resizeChange() {
            if (!document.fullscreenElement) {
                this.show = false
            }
            this.$nextTick(()=>{
                this.$refs.BIlargeSizeTop1.zhixingdonghua(this.obj.top1W,this.obj.top1H)
                this.$refs.BIlargeSizeTop2.zhixingdonghua(this.obj.top2W,this.obj.top2H)
                this.$refs.BIlargeSizeTopBottom12.zhixingdonghua(this.obj.bottom1W,this.obj.bottom1H)
            })
        },
        getTodayDate() {
            const today = new Date();
            const year = today.getFullYear();
            const month = String(today.getMonth() + 1).padStart(2, '0');
            const day = String(today.getDate()).padStart(2, '0');
            return `${year}-${month}-${day}`;
        },
        // 获取当前时间
        getCurrentTime() {
            const today = new Date();
            const hours = String(today.getHours()).padStart(2, '0');
            const minutes = String(today.getMinutes()).padStart(2, '0');
            const seconds = String(today.getSeconds()).padStart(2, '0');
            return `${hours}:${minutes}:${seconds}`;
        },
        // 获取今天是星期几
        getDayOfWeek() {
            const days = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'];
            const today = new Date().getDay();
            return days[today];
        },
        settime4() {
            if (this.time4) {
                clearTimeout(this.time4);
                this.time4 = null;
            }
            this.time4 = setTimeout(() => {
                this.$refs.BIlargeSizeTop1.init(1)
                this.$refs.BIlargeSizeTop2.init(1)
                this.$refs.BIlargeSizeTopBottom12.init(1)
                this.$refs.BIlargeSizeTopBottom2.init(1)
                this.$refs.BIlargeSizeTopBottom3.init(1)
                this.settime4();
            }, 600000);
        },
        settime3() {
            if (this.time3) {
                clearTimeout(this.time3);
                this.time3 = null;
            }
            this.time3 = setTimeout(() => {
                this.time2 = this.getCurrentTime();
                this.settime3();
            }, 1000);
        },
        settime() {
            if (this.time) {
                clearTimeout(this.time);
                this.time = null;
            }
            this.time = setTimeout(() => {
                this.donghua();
                this.settime();
            }, 10000);
        },
        // 定时刷新数据
        donghua() {
            this.$refs.BIlargeSizeTop1.donghua()
            this.$refs.BIlargeSizeTop2.donghua()
            this.$refs.BIlargeSizeTopBottom12.donghua()
            this.$refs.BIlargeSizeTopBottom2.zhixingdonghua()
            this.day = this.getTodayDate()
            this.Week = this.getDayOfWeek()
        },
        toggleFullScreen() {
            if (!document.fullscreenElement) {
                this.enterFullScreen();
            }
        },
        enterFullScreen() {
            this.show = true
            let element = this.$refs.fullscreenElement;
            console.log(element);
            if (element.requestFullscreen) {
                element.requestFullscreen();
            } else if (element.mozRequestFullScreen) { /* Firefox */
                element.mozRequestFullScreen();
            } else if (element.webkitRequestFullscreen) { /* Chrome, Safari & Opera */
                element.webkitRequestFullscreen();
            } else if (element.msRequestFullscreen) { /* IE/Edge */
                element.msRequestFullscreen();
            }
        },
    }
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';

.bodyss {
    width: 100%;
    height: 100%;
    user-select: none; /* 禁止文本选择 */
    -webkit-user-select: none; /* 兼容WebKit浏览器 */
    -moz-user-select: none; /* 兼容Firefox浏览器 */
    -ms-user-select: none; /* 兼容IE浏览器 */
}

.bi_daping {
    width: 100%;
    height: 100vh;
    background-image: url('../../../assets/Bi/bgtu2.png');
    background-size: cover;
    background-position: center;
    background-repeat: no-repeat;
    display: flex;
    flex-direction: column;
    position: relative;
    z-index: 0;
    .title22{
        width: 100%;
        height: 45px;
        background: -webkit-linear-gradient(90deg, rgb(57, 214, 254), rgb(130,193,222)); /* Chrome, Safari */
        background: linear-gradient(90deg, rgb(57, 214, 254), rgb(130,193,222)); /* Standard syntax */
        -webkit-background-clip: text; /* Chrome, Safari */
        background-clip: text;
        letter-spacing: 6px;
        -webkit-text-fill-color: transparent; /* Chrome, Safari */
        color: transparent; /* Fallback color for browsers that don't support background-clip */
        font-weight: 600;
        font-size: 35px;
        text-align: center;
        position: absolute;
        font-family: "黑体", "SimHei", "Arial", sans-serif;
        top: 0;
        left: 0;
    }
    .title {
        width: 100%;
        color: rgb(57, 214, 254);
        display: flex;
        align-items: center;
        justify-content: flex-end;
        padding: 0 20px;

        p {
            margin: 0;
        }

        .title1 {
            font-size: 23px;
            line-height: 60px;
        }

        .title2 {
            margin-left: 10%;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-direction: column;
        }
    }

    .byte {
        flex: 1;
        padding: 0 20px;
        display: flex;
        flex-direction: column;
        .top {
            width: 100%;
            height: 30%;
            display: flex;
            // align-items: center;
            // justify-content: space-between;
            margin-top: 10px;
            .top1 {
                width: 50%;
                height: 100%;
                background-image: url('../../../assets/Bi/1.png');
                background-size: 100% 100%;
                background-position: center;
                background-repeat: no-repeat;
                border-radius: 20px;
                position: relative;
                overflow: hidden;
                margin-right: 10px;
            }

            .top2 {
                width: 50%;
                height: 100%;
                background-image: url('../../../assets/Bi/2.png');
                background-size: 100% 100%;
                background-position: center;
                background-repeat: no-repeat;
                border-radius: 20px;
                position: relative;
                overflow: hidden;
            }
        }

        .bottom {
            flex: 1;
            display: flex;
            // align-items: center;
            // justify-content: space-between;
            margin: 10px 0;
            .bottom1 {
                width: 50%;
                height: 100%;
                background-image: url('../../../assets/Bi/3.png');
                background-size: 100% 100%;
                background-position: center;
                background-repeat: no-repeat;
                border-radius: 17px;
                position: relative;
                overflow: hidden;
                margin-right: 10px;
            }
            .bottom2 {
                width: 50%;
                height: 100%;
                background-image: url('../../../assets/Bi/4.png');
                background-size: 100% 100%;
                background-position: center;
                background-repeat: no-repeat;
                border-radius: 12px;
                position: relative;
                overflow: hidden;
                margin-right: 5px;
            }
            .bottom3 {
                margin-left: 5px;
                width: 50%;
                height: 100%;
                background-image: url('../../../assets/Bi/5.png');
                background-size: 100% 100%;
                background-position: center;
                background-repeat: no-repeat;
                border-radius: 12px;
                position: relative;
                overflow: hidden;
            }
        }
    }

    .box-one,
    .box-two {
        position: absolute;
        display: block;
        width: calc(100% - 6px);
        height: calc(100% - 8px);
        top: 3px;
        left: 3px;
    }

    .box-one::before,
    .box-one::after,
    .box-two::before,
    .box-two::after {
        content: '';
        position: absolute;
        z-index: 1;
    }

    .box-one::before {
        filter: hue-rotate(0deg);
        top: 0px;
        left: 0;
        width: 100%;
        height: 2px;
        background: linear-gradient(90deg, transparent, #409EFF);
        animation: loginLeft 3s linear infinite;
    }

    .box-one::after {
        filter: hue-rotate(0deg);
        top: -100%;
        right: 0px;
        width: 2px;
        height: 100%;
        background: linear-gradient(180deg, transparent, #409EFF);
        animation: loginTop 3s linear infinite;
        animation-delay: 0.7s;
    }

    .box-two::before {
        filter: hue-rotate(0deg);
        bottom: 0px;
        right: -100%;
        width: 100%;
        height: 2px;
        background: linear-gradient(270deg, transparent, #409EFF);
        animation: loginRight 3s linear infinite;
        animation-delay: 1.4s;
    }

    .box-two::after {
        filter: hue-rotate(0deg);
        bottom: -100%;
        left: 0px;
        width: 2px;
        height: 100%;
        background: linear-gradient(360deg, transparent, #409EFF);
        animation: loginBottom 3s linear infinite;
        animation-delay: 2.1s;
    }

    @keyframes loginLeft {
        0% {
            left: -100%;
        }

        50%,
        100% {
            left: 100%;
        }
    }

    @keyframes loginTop {
        0% {
            top: -100%;
        }

        50%,
        100% {
            top: 100%;
        }
    }

    @keyframes loginRight {
        0% {
            right: -100%;
        }

        50%,
        100% {
            right: 100%;
        }
    }

    @keyframes loginBottom {
        0% {
            bottom: -100%;
        }

        50%,
        100% {
            bottom: 100%;
        }
    }
}
</style>

