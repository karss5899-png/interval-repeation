import { createRouter, createWebHistory } from 'vue-router'

// Views - Lazy load
const Home = () => import('@/views/Home.vue')
const Login = () => import('@/views/Login.vue')
const Register = () => import('@/views/Register.vue')
const BookList = () => import('@/views/BookList.vue')
const BookForm = () => import('@/views/BookForm.vue')
const CardList = () => import('@/views/CardList.vue')
const CardForm = () => import('@/views/CardForm.vue')
const ReviewPage = () => import('@/views/ReviewPage.vue')
const FileTest = () => import('@/views/FileTest.vue')
const FileUpload = () => import('@/views/FileUpload.vue')
const UserManage = () => import('@/views/UserManage.vue')
const AdminManage = () => import('@/views/AdminManage.vue')

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'Register',
    component: Register
  },
  {
    path: '/pages/test/book-list',
    name: 'BookList',
    component: BookList
  },
  {
    path: '/pages/test/book-select',
    name: 'BookSelect',
    component: () => import('@/views/BookSelect.vue')
  },
  {
    path: '/pages/test/book-form',
    name: 'BookForm',
    component: BookForm,
    meta: { requiresAdmin: true }
  },
  {
    path: '/pages/test/card-list',
    name: 'CardList',
    component: CardList
  },
  {
    path: '/pages/test/card-form',
    name: 'CardForm',
    component: CardForm
  },
  {
    path: '/pages/page2/page1', // Match uniapp path for easier porting
    name: 'ReviewPage',
    component: ReviewPage
  },
  {
    path: '/file-test',
    name: 'FileTest',
    component: FileTest
  },
  {
    path: '/admin/manage',
    name: 'AdminManage',
    component: AdminManage,
    meta: { requiresAdmin: true }
  },
  {
    path: '/admin/file-upload',
    name: 'FileUpload',
    component: FileUpload,
    meta: { requiresAdmin: true }
  },
  {
    path: '/admin/user-manage',
    name: 'UserManage',
    component: UserManage,
    meta: { requiresAdmin: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：检查登录状态和管理员权限
router.beforeEach(async (to, from, next) => {
  // 不需要登录的页面
  const publicPages = ['/login', '/register']
  const isPublicPage = publicPages.includes(to.path)
  
  // 检查是否有 token
  const token = localStorage.getItem('token')
  
  if (!isPublicPage && !token) {
    // 需要登录但未登录，跳转到登录页
    next('/login')
    return
  }
  
  if (isPublicPage && token) {
    // 已登录用户访问登录/注册页，跳转到首页
    next('/')
    return
  }
  
  // 检查管理员权限
  if (to.meta.requiresAdmin) {
    const userStr = localStorage.getItem('user')
    if (userStr) {
      try {
        const user = JSON.parse(userStr)
        if (user.isAdmin !== 1) {
          // 不是管理员，跳转到首页
          next('/')
          return
        }
      } catch (e) {
        console.error('Failed to parse user info:', e)
        next('/login')
        return
      }
    } else {
      next('/login')
      return
    }
  }
  
  // 正常访问
  next()
})

export default router

