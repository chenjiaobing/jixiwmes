<template>
    <view v-if="isShow">
        <view class="show-box-bg wx-login-box">
            <view class="conten">
                <view class="titl">
                    {{ textmsg.title }}
                </view>
                <view class="text">
                    {{ textmsg.content }}
                </view>
				<view class="text" style="margin-bottom: 50rpx;">
				    {{ textmsg.contentTwo || '' }}
				</view>
                <view class="btn-box">
                    <view class="cancel" @tap="cancel()" v-if="textmsg.cancelbtn">
                        {{ textmsg.cancelText }}
                    </view>
                    <view class="confirm" @tap="success()">
                        {{ textmsg.confirmText }}
                    </view>
                </view>
            </view>
        </view>
    </view>
</template>

<script>
    import { defineComponent, ref, onShow, getCurrentInstance } from 'vue'
    export default defineComponent({
        setup() {
            const instance = getCurrentInstance()
            const globalProperties = instance.appContext.config.globalProperties
            
            // 响应式数据
            const isShow = ref(false)
            const textmsg = ref({
				title:'提示',
				content:'提示文本',
				cancelText:'取消',
				cancelbtn:true,
				confirmText:'确定',
				success:(res)=>{},
				cancel:(res)=>{},
			})
            
            // 生命周期钩子
            onShow(() => {
				// onShow 逻辑
			})
            
            // 方法
            const open = (res) => {
				isShow.value = true
				textmsg.value.title = res.title?res.title:'提示'
				textmsg.value.content = res.content?res.content:'' 
				textmsg.value.cancelText = res.cancelText?res.cancelText:'取消'
				textmsg.value.confirmText = res.confirmText?res.confirmText:'确认'
				textmsg.value.success = res.success?res.success:()=>{}
				textmsg.value.cancel = res.cancel?res.cancel:()=>{}
				textmsg.value.cancelbtn = res.cancelbtn == 1?false:true
			}
            
            const cancel = () => {
				isShow.value = false
				textmsg.value.cancel()
			}
            
            const success = () => {
				isShow.value = false
				textmsg.value.success({confirm:true})
			}
            
            return {
                isShow,
                textmsg,
                open,
                cancel,
                success
            }
        }
    })
</script>

<style scoped lang="scss">
    .wx-login-box {
        width: 100%;
        position: fixed;
        top: 0;
        left: 0;
        height: 100%;
        background-color: rgba(0, 0, 0, 0.6);
        z-index: 1000;
        .conten {
            width: 78%;
            // height: 400upx;
            background-color:#fff;
            z-index: 1;
            position: absolute;
            top: 50%;
            left: 50%;
            transform: translate(-50%,-50%);
            border-radius: 14upx;
            overflow: hidden;
            .titl {
                width: 100%;
                height: 110rpx;
                font-size: 35rpx;
                padding: 0 5%;
                color: black;
                text-align: center;
                line-height: 140rpx;
            }
            .text {
                width: 100%;
                font-size: 32rpx;
                color: black ;
                padding: 0 5%;
                text-align: center;
            }
            .btn-box {
                width: 100%;
                height: 90rpx;
                display: flex;
                border-top: 2rpx solid #d5d5d6;
                .cancel {
                    width: 50%;
                    height: 100%;
                    font-size: 40rpx;
                    color: #999;
                    text-align: center;
                    line-height: 89rpx;
                    border-right: 2rpx solid #d5d5d6;
                }
                .confirm {
					flex: 1;
                    font-size: 40rpx;
                    color: var(--primary-color);
                    text-align: center;
                    line-height: 99rpx;
                }
            }
        }
        
    }
    
</style>
