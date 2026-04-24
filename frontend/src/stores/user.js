import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, logout, getUserInfo, refreshToken } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const refreshTokenValue = ref(localStorage.getItem('refreshToken') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  const menus = ref(JSON.parse(localStorage.getItem('menus') || '[]'))
  const permissions = ref(JSON.parse(localStorage.getItem('permissions') || '[]'))

  const menuCodes = computed(() => {
    const codes = []
    const extractCodes = (menuList) => {
      menuList.forEach(menu => {
        if (menu.menuCode) {
          codes.push(menu.menuCode)
        }
        if (menu.children && menu.children.length > 0) {
          extractCodes(menu.children)
        }
      })
    }
    extractCodes(menus.value)
    return codes
  })

  const handleLogin = async (loginForm) => {
    const res = await login(loginForm)
    token.value = res.data.token
    refreshTokenValue.value = res.data.refreshToken
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('refreshToken', res.data.refreshToken)
    await fetchUserInfo()
    return res
  }

  const handleLogout = async () => {
    try {
      await logout()
    } finally {
      clearUser()
    }
  }

  const clearUser = () => {
    token.value = ''
    refreshTokenValue.value = ''
    userInfo.value = {}
    menus.value = []
    permissions.value = []
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('userInfo')
    localStorage.removeItem('menus')
    localStorage.removeItem('permissions')
  }

  const fetchUserInfo = async () => {
    const res = await getUserInfo()
    userInfo.value = {
      id: res.data.id,
      username: res.data.username,
      realName: res.data.realName,
      role: res.data.role,
      phone: res.data.phone
    }
    menus.value = res.data.menus || []
    permissions.value = res.data.permissions || []
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    localStorage.setItem('menus', JSON.stringify(menus.value))
    localStorage.setItem('permissions', JSON.stringify(permissions.value))
    return res
  }

  const refreshUserToken = async () => {
    if (!refreshTokenValue.value) {
      throw new Error('无刷新令牌')
    }
    const res = await refreshToken(refreshTokenValue.value)
    token.value = res.data.token
    refreshTokenValue.value = res.data.refreshToken
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('refreshToken', res.data.refreshToken)
    return res
  }

  const hasPermission = (permission) => {
    return permissions.value.includes(permission)
  }

  const hasAnyPermission = (permissionList) => {
    return permissionList.some(p => permissions.value.includes(p))
  }

  const hasMenu = (menuCode) => {
    return menuCodes.value.includes(menuCode)
  }

  return {
    token,
    refreshTokenValue,
    userInfo,
    menus,
    permissions,
    menuCodes,
    handleLogin,
    handleLogout,
    clearUser,
    fetchUserInfo,
    refreshUserToken,
    hasPermission,
    hasAnyPermission,
    hasMenu
  }
})
