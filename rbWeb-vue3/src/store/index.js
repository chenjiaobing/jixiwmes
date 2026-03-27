import { createStore } from 'vuex'

import app from './modules/app'
import user from './modules/user'
import permission from './modules/permission'
import enhance from './modules/enhance'
import online from './modules/online'
import getters from './getters'

export default createStore({
  modules: {
    app,
    user,
    permission,
    enhance,
    online
  },
  getters
})
