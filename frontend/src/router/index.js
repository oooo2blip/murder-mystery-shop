import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页看板', icon: 'Odometer', menuCode: 'dashboard' }
      },
      {
        path: 'scripts',
        name: 'Scripts',
        component: () => import('@/views/scripts/index.vue'),
        meta: { title: '剧本管理', icon: 'Document', menuCode: 'scripts' }
      },
      {
        path: 'sessions',
        name: 'Sessions',
        component: () => import('@/views/sessions/index.vue'),
        meta: { title: '场次管理', icon: 'Clock', menuCode: 'sessions' }
      },
      {
        path: 'bookings',
        name: 'Bookings',
        component: () => import('@/views/bookings/index.vue'),
        meta: { title: '预约管理', icon: 'Calendar', menuCode: 'bookings' }
      },
      {
        path: 'members',
        name: 'Members',
        component: () => import('@/views/members/index.vue'),
        meta: { title: '会员管理', icon: 'User', menuCode: 'members' }
      },
      {
        path: 'orders',
        name: 'Orders',
        component: () => import('@/views/orders/index.vue'),
        meta: { title: '订单管理', icon: 'Ticket', menuCode: 'orders' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/users/index.vue'),
        meta: { title: '用户管理', icon: 'UserFilled', menuCode: 'users' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  document.title = to.meta.title ? `${to.meta.title} - 剧本杀管理系统` : '剧本杀管理系统'
  
  if (to.meta.requiresAuth === false) {
    next()
  } else {
    if (userStore.token) {
      if (!userStore.userInfo.id) {
        try {
          await userStore.fetchUserInfo()
        } catch (error) {
          console.error('获取用户信息失败:', error)
          userStore.clearUser()
          next('/login')
          return
        }
      }
      next()
    } else {
      next('/login')
    }
  }
})

export default router
