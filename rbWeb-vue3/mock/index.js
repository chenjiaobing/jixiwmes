// Mock 数据配置
export default [
  // 登录接口
  {
    url: '/sys/login',
    method: 'post',
    response: () => {
      return {
        success: true,
        message: '登录成功',
        result: {
          token: 'mock-token-' + Date.now(),
          userInfo: {
            id: '1',
            username: 'admin',
            realname: '管理员',
            avatar: null
          }
        }
      }
    }
  },
  // 获取用户信息
  {
    url: '/sys/user/getUserInfo',
    method: 'get',
    response: () => {
      return {
        success: true,
        message: '获取成功',
        result: {
          id: '1',
          username: 'admin',
          realname: '管理员',
          avatar: null,
          roles: ['admin']
        }
      }
    }
  },
  // 获取权限列表
  {
    url: '/sys/permission/getUserPermissionByToken',
    method: 'get',
    response: () => {
      return {
        success: true,
        message: '获取成功',
        result: {
          menu: [
            {
              id: '1',
              name: '首页',
              path: '/dashboard/analysis',
              component: 'dashboard/Analysis',
              meta: { title: '首页', icon: 'home' }
            }
          ],
          auth: []
        }
      }
    }
  },
  // 获取 Logo 配置
  {
    url: '/sys/common/loginLogo',
    method: 'get',
    response: () => {
      return {
        success: true,
        message: '获取成功',
        result: {
          loginLogoImg: null,
          logoName: 'JixiWMS',
          logoIco: '/favicon.ico'
        }
      }
    }
  },
  // 获取字典项 - alternate_unit
  {
    url: '/sys/dict/getDictItems/alternate_unit',
    method: 'get',
    response: () => {
      return {
        success: true,
        message: '获取成功',
        result: [
          { value: '© 2024 JixiWMS', text: '版权信息' }
        ]
      }
    }
  },
  // 获取字典项 - version_info/path
  {
    url: '/sys/dict/getDictText/version_info/path',
    method: 'get',
    response: () => {
      return {
        success: true,
        message: '获取成功',
        result: '/download'
      }
    }
  },
  // 获取登录配置
  {
    url: '/sys/dict/getDictItems/loginWEB',
    method: 'get',
    response: () => {
      return {
        success: true,
        message: '获取成功',
        result: [
          { title: 'http://localhost:3001', value: '1' }
        ]
      }
    }
  },
  // 验证码接口
  {
    url: '/sys/randomImage',
    method: 'get',
    response: () => {
      return {
        success: true,
        message: '获取成功',
        result: 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=='
      }
    }
  },
  // 获取租户列表
  {
    url: '/sys/tenant/list',
    method: 'get',
    response: () => {
      return {
        success: true,
        message: '获取成功',
        result: {
          records: [
            { id: '1', name: '默认租户' }
          ]
        }
      }
    }
  }
]
