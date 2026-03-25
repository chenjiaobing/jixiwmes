<template>
	<view class="zai-box" @click="status = false">
		<view class="language-choose" @click.stop="status = (status ? false : true)">
			<view class="locale