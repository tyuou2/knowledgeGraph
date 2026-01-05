import {createRouter, createWebHistory} from 'vue-router'
import Layout from '@/layout/index.vue'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/',
            name: 'welcome',
            component: () => import('../views/welcome/login.vue'),
        },
        {
            path: '/login',
            name: 'login',
            component: () => import('../views/welcome/login.vue'),
        },
        {
            path: '/forgot-password',
            name: 'forgot-password',
            component: () => import('../views/welcome/forgotPassword.vue'),
        },
        {
            path: '/register',
            name: 'register',
            component: () => import('../views/welcome/register.vue'),
        },
        {
            path: '/KnowledgeGraph',
            component: Layout,
            redirect: '/KnowledgeGraph/homePage',
            children: [
                {
                    path: 'homePage',
                    name: 'homePage',
                    component: () => import('../views/HomePage.vue'),
                    meta: {role: 2}
                },
                {
                    path: 'graph',
                    name: 'graph',
                    component: () => import('../views/knowledgeGraph.vue'),
                    meta: {role: 2}
                },
                {
                    path:'smartQuery',
                    name:'smartQuery',
                    component: () => import('../views/smartQuery.vue'),
                },
                {
                    path: '/profile',
                    name: 'profile',
                    component: () => import('../views/welcome/profile.vue'),
                    meta: {role: 2}
                },
            ],
        }
    ],
})

router.beforeEach((to, from, next) => {
    const role = Number(localStorage.getItem('role'))
    console.log(role)
    if (to.meta.role && to.meta.role !== role) {
        console.log(`当前角色 ${role} 无权访问 ${to.path}`)
        return next('/login')
    }
    next()
})
export default router
