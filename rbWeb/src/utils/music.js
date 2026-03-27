
var music = {
	//因为这个音效听起来是de的声音，所以我取这个函数名，方便记忆音效，找的合适的场景就能想起来。
	error: function () {
		let sound = new Audio();
		sound.autoplay = true;
		console.log(sound)
		sound.src = require('../assets/music/error.mp3');
		sound.play();
	},
	success: function () {
		let sound = new Audio();
		sound.autoplay = true;
		console.log(sound)
		sound.src = require('../assets/music/success.mp3');
		sound.play()
	},
	sortingMint: function (e) {
		let str = ''
		switch (e) {
			case '01':
				str = 'D1.wav'
				break;
			case '02':
				str = 'D2.wav'
				break;
			case '03':
				str = 'D3.wav'
				break;
			case '04':
				str = 'D4.wav'
				break;
			case '05':
				str = 'D5.wav'
				break;
			case '06':
				str = 'D6.wav'
				break;
			case '07':
				str = 'D7.wav'
				break;
			case '08':
				str = 'D8.wav'
				break;
			case '09':
				str = 'D9.wav'
				break;
			default:
				str = 'success.mp3'
				break;
		}
		let sound = new Audio();
		sound.autoplay = true;
		sound.src = require(`../assets/music/D0.wav`);
		sound.play()
		setTimeout(() => {
			sound.src = require(`../assets/music/${str}`);
			sound.play()
		}, 400)
	},
}
module.exports = music;

