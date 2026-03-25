<template>
    <view class="make">
        <view class="list" v-if="WATERMARK == 'YES'">
            <view class="item" v-for="i in 500">
                <text>{{info + "-" + $store.state.DATE_timer}}</text>
            </view>
        </view>
    </view>
</template>
<script>
	import { USER_INFO } from "@/common/util/constants"
	import { defineComponent, ref, onMounted, onUnmounted, onShow, onLoad, onHide, onUnload, useStore, getCurrentInstance } from 'vue'
	export default defineComponent({
		name: "Ywatermark",
		setup() {
			const instance = getCurrentInstance()
			const globalProperties = instance.appContext.config.globalProperties
			const store = useStore()
			
			// 响应式数据
			const info = ref("")
			let timer = null
			
			// 生命周期钩子
			onShow(() => {
				console.log('onShow')
			})
			
			onLoad(() => {
				console.log('onLoad')
			})
			
			onMounted(() => {
				clearTimeout(timer)
				timer = null
				getdate()
			})
			
			onUnmounted(() => {
				clearTimeout(timer)
				timer = null
				console.log('组件已被销毁')
			})
			
			onHide(() => {
				console.log(12321312, '--12-213-2132-')
			})
			
			onUnload(() => {
				console.log(12321312, '--12-213-2132-onUnload')
			})
			
			// 方法
			const getdate = () => {
				let userInfo = uni.getStorageSync(USER_INFO)
				info.value = userInfo.username + "-" + userInfo.realname
				
				// 注释掉的定时器功能
				// if(timer) {
				//     clearTimeout(timer)
				// }
				// timer = setTimeout(() => {
				//     var now = new Date();
				//     var year = now.getFullYear();
				//     var month = now.getMonth() + 1;
				//     var day = now.getDate();
				//     var hour = now.getHours();
				//     var minute = now.getMinutes();
				//     var second = now.getSeconds() < 10 ? "0" + now.getSeconds() : now.getSeconds();
				//     var time = year + '/' + month + '/' + day + '-' + hour + ':' + minute + ':' + second;
				//     let userInfo = uni.getStorageSync(USER_INFO)
				//     info.value = userInfo.username + "-" + userInfo.realname  + "-" + time
				//     console.log(info.value);
				//     getdate()
				// }, 1000)
			}
			
			return {
				info,
				store,
				WATERMARK: globalProperties.WATERMARK
			}
		}
	})
</script>
<style lang="less">
    .make {
        position: fixed;
        width: 100%;
        height: 100%;
        top: 0;
        left: 0;
        z-index: 9999;
        background: rgba(0, 0, 0, 0);
        pointer-events: none;
        .list {
            width:250%;
            height:220%;
            position: absolute;
            top: -50%;
            left: -50%;
            transform: rotate(-45deg);
            display: flex;
            flex-wrap: wrap;
            justify-content: space-between;
            pointer-events: none;
            .item {
                font-size: 10px;
                color: rgba(220, 220, 220,1);
                padding: 55px 10px;
                pointer-events: none;
				opacity: 0.3;
            }
        }
    }
</style>
