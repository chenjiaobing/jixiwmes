//utils.js
var music = {
	//因为这个音效听起来是de的声音，所以我取这个函数名，方便记忆音效，找的合适的场景就能想起来。
	error: function() {
		const innerAudioContext = uni.createInnerAudioContext();
		innerAudioContext.autoplay = true;
		innerAudioContext.src = '/static/music/error.mp3';
		innerAudioContext.onPlay(() => {
			console.log('开始播放');
		});
		innerAudioContext.onEnded(() => {
			innerAudioContext.destroy()
		});
		innerAudioContext.onError((res) => {
			console.log('失败错误信息',res.errMsg);
			console.log('失败错误码',res.errCode);
		});
	},
	success: function() {
		const innerAudioContext = uni.createInnerAudioContext();
		innerAudioContext.autoplay = true;
		innerAudioContext.src = '/static/music/success.mp3';
		innerAudioContext.onPlay(() => {
			// console.log('开始播放');
		});
		innerAudioContext.onEnded(() => {
			innerAudioContext.destroy()
		});
		innerAudioContext.onError((res) => {
			console.log('失败错误信息',res.errMsg);
			console.log('失败错误码',res.errCode);
		});
	},
}
module.exports = music;

