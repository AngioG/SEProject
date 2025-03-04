import { createRouter, createWebHistory } from 'vue-router'
import {useAuthStore} from "@/stores/AuthStore";

const routes = [
    {
        path: '/',
        component: () => import('@/layout/Default.vue'),
        children: [
            {
                path: '',
                name: 'Home',
                component: () => import('@/views/Home.vue'),
            },
        ],
    },
    {
        path: '/admin',
        component: () => import('@/layout/Default.vue'),
        children: [
            {
                path: '',
                name: 'Admin',
                component: () => import('@/views/admin/Admin.vue'),
            },
        ],
    },
    {
        path: '/permissions',
        component: () => import('@/layout/Default.vue'),
        children: [
            {
                path: '',
                name: 'Permissions',
                component: () => import('@/views/permissions/Permissions.vue'),
            },
        ],
    },
    {
        path: '/products',
        component: () => import('@/layout/Default.vue'),
        children: [
            {
                path: '',
                name: 'Products',
                component: () => import('@/views/products/Products.vue'),
            },/*
            {
                path: '/new',
                name: 'AddProduct',
                component: ProductForm,
            },
            {
                path: '/:id/edit',
                name: 'EditProduct',
                component: ProductForm,
            },*/
        ],
    },
    {
        path: '/login',
        name: 'Login',
        children: [],
        component: () => import('@/views/auth/Login.vue'),
    },
    {
        path: '/projects',
        component: () => import('@/layout/Default.vue'),
        children: [
            {
                path: '',
                name: 'Projects',
                component: () => import(/* webpackChunkName: "projects" */ '@/views/projects/Projects.vue')
            },
            {
                path:'edit/:id',
                name: 'Edit Projects',
                component: () => import(/* webpackChunkName: "projects" */ '@/views/projects/ProjectEdit')
            },
            {
                path:':id',
                name: 'View Projects',
                component: () => import(/* webpackChunkName: "projects" */ '@/views/projects/ProjectView')
            }
        ]
    },
    // {
    //     path: '/projects/:id',
    //     component: () => import('@/layout/Default.vue'),
    //     children: [
    //         {
    //             path:'',
    //             name: 'Edit Projects',
    //             component: () => import(/* webpackChunkName: "projects" */ '@/views/projects/ProjectEdit')
    //         }
    //     ]
    // }
]

const router = createRouter({
    history: createWebHistory(),
    routes,
})

router.beforeEach((to, from, next) => {
    const publicPages = ['/login', '/', '/home']
    const authRequired = !publicPages.includes(to.path)
    const authStore = useAuthStore()

    // trying to access a restricted page + not logged in
    // redirect to login page
    if (authRequired && !authStore.isLoggedIn) {
        //TODO force login
        //return next('/login')
    }

    next()
})

export default router
