import { createRouter, createWebHistory } from 'vue-router'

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
            {
                path: 'products',
                name: 'AdminProducts',
                component: () => import('@/views/products/Products.vue'),
            },
            {
                path: 'products/new',
                name: 'AdminAddProduct',
                component: () => import('@/views/products/ProductForm.vue'),
            },
            {
                path: 'products/:id/edit',
                name: 'AdminEditProduct',
                component: () => import('@/views/products/ProductForm.vue'),
                props: true,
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
        path: '/login',
        name: 'Login',
        children: [],
        component: () => import('@/views/auth/Login.vue'),
    },
]

const router = createRouter({
    history: createWebHistory(),
    routes,
})

export default router;