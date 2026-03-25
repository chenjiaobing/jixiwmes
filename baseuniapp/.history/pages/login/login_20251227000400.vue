<template>
	<view class="zai-box" @click="status = false">
		<view class="language-choose" @click.stop="status = (status ? false : true)">
			<view class="locale-setting">{{$t(lang)}}</view>
			<view class="img-size">
				<image src="../../static/littlearrowdown.png" mode=""></image>
			</view>
		</view>
		<view class="locale-list" v-if="status">
			<view class="locale-item" v-for="(item, index) in locales" :key="index" @click="onLocaleChange(item