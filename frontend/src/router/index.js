import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('../views/Login.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/practice',
    children: [
      { path: 'practice', component: () => import('../views/Practice.vue'), meta: { title: '刷题' } },
      { path: 'wrong', component: () => import('../views/WrongBook.vue'), meta: { title: '错题本' } },
      { path: 'favorite', component: () => import('../views/Favorite.vue'), meta: { title: '我的收藏' } },
      { path: 'stats', component: () => import('../views/Stats.vue'), meta: { title: '刷题统计' } },
      { path: 'ai', component: () => import('../views/AiChat.vue'), meta: { title: 'AI 问答' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/practice' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (!to.meta.public && !token) {
    return { path: '/login' }
  }
  return true
})

export default router
