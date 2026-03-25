import { createStore } from 'vuex'
import api from "@/api/api"
import MinCache from'@/common/util/MinCache.js'
import { ACCESS_TOKEN,USER_NAME,USER_INFO,TASK_TYPE,TASK_TYPES,RFID_PRE,SYS_ALL_DICT_ITEMS,RFID_SCAN,USERS} from "@/common/util/constants"

export default createStore({
  state: {
    token: '',
    userid:'',
    username: '',
    realname: '',
    welcome: '',
    avatar: '',
	taskTypes:[],
	taskType:'',
	rfidPre:{},
	rfidType:'',
	shFlag:true,
	onShowFlag: true,
	skin: `--primary-color:#1890ff`,
	DATE_timer: "",
	newsCount: 0,
	newsStr:"",
  },
  mutations: {
	  SET_NEWS_STR:(state, newsStr)=>{
		  state.newsStr = newsStr
	  },
	  SET_NEWS_COUNT:(state, newsCount)=>{
		  state.newsCount = newsCount
	  },
    SET_RFID_TYPE: (state, rfidType) => {
      state.rfidType = rfidType
    },
    SET_TOKEN: (state, token) => {
      state.token = token
    },
	SET_ONSHOWFLAG: (state, flag) => {
      state.onShowFlag = flag
    },
	SET_SHFLAG: (state, flag) => {
      state.shFlag = flag
    },
	SET_RFID_PRE: (state, rfidPre) => {
      state.rfidPre = rfidPre
    },
    SET_NAME: (state, { username, realname, welcome }) => {
      state.username = username
      state.realname = realname
      state.welcome = welcome
    },
    SET_AVATAR: (state, avatar) => {
      state.avatar = avatar
    },
	skinPeeler(state,skin){
		state.skin = skin;
	},
	set_DATE_timer(state,time){
		state.DATE_timer = time;
	}
  },

  actions: {
    // 登录
    mLogin({ commit }, userInfo) {
      return new Promise((resolve, reject) => {
       api.login(userInfo).then(response => {
          if(response.data.code ==200){ 
            const result = response.data.result
            const userInfo = result.userInfo
			uni.setStorageSync(ACCESS_TOKEN,result.token);
			uni.setStorageSync(USER_INFO,userInfo);
			uni.setStorageSync(TASK_TYPE,result.taskType[0]);
			uni.setStorageSync(TASK_TYPES,result.taskType);
			uni.setStorageSync(RFID_PRE,result.rfidPre); 
			uni.setStorageSync(SYS_ALL_DICT_ITEMS,result.sysAllDictItems);
			uni.setStorageSync(RFID_SCAN,result.rfidScan);
			uni.setStorageSync(USERS,result.users);
            commit('SET_RFID_PRE', result.rfidPre);
            commit('SET_TOKEN', result.token);
            commit('SET_AVATAR', userInfo.avatar)
			commit('SET_ONSHOWFLAG',true)
            commit('SET_NAME', { username: userInfo.username,realname: userInfo.realname})
            resolve(response)
          }else{
            resolve(response)
          }
        }).catch(error => {
			console.log("catch===>response",response)
          reject(error)
        })
      })
    },
    //手机号登录
    PhoneLogin({ commit }, userInfo) {
      return new Promise((resolve, reject) => {
        api.phoneNoLogin(userInfo).then(response => {
          if(response.data.code ==200){
            const result = response.data.result
            const userInfo = result.userInfo
			const taskType = result.taskType
			uni.setStorageSync(ACCESS_TOKEN,result.token);
			uni.setStorageSync(USER_INFO,userInfo);
			// uni.setStorageSync(TASK_TYPE,taskType);
            commit('SET_TOKEN', result.token)
            commit('SET_NAME', { username: userInfo.username,realname: userInfo.realname})
            commit('SET_AVATAR', userInfo.avatar)
            resolve(response)
          }else{
            reject(response)
          }
        }).catch(error => {
          reject(error)
        })
      })
    },
    // 登出
    Logout({ commit, state }) {
      return new Promise((resolve) => {
        let logoutToken = state.token;
        commit('SET_TOKEN', '')
        uni.removeStorageSync(ACCESS_TOKEN)
        api.logout(logoutToken).then(() => {
          resolve()
        }).catch(() => {
          resolve()
        })
      })
    },

  },
  getters:{
    token: state => state.token,
	onShowFlag: state => state.onShowFlag,
	username: state => {state.userid=uni.getStorageSync(USER_INFO).username; return state.username},
	nickname: state => {state.userid=uni.getStorageSync(USER_INFO).realname; return state.user.realname},
	avatar: state => {state.userid=uni.getStorageSync(USER_INFO).avatar; return state.user.avatar},
	userid:state => {state.userid=uni.getStorageSync(USER_INFO).id; return state.userid},
	rfidPre:state => {
		console.log('我执行了')
		state.rfidPre=uni.getStorageSync(RFID_PRE); 
		return state.rfidPre
	},
	rfidType:state => {
		console.log('我执行了')
		return state.rfidType
	}
  }
})
