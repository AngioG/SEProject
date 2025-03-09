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
            {
                path: '/users',
                name: 'user management',
                component: () => import('@/views/admin/UserManagement.vue'),
            },
            {
                path: '/addUser',
                name: 'add user',
                children: [],
                component: () => import('@/components/UserForm.vue'),
            },
            {
                path: '/editUser/:userId',
                name: 'edit user',
                children: [],
                component: () => import('@/components/UserEditForm.vue'),
            },

        ],
    },
    {
        path: '/events',
        component: () => import('@/layout/Default.vue'),
        children: [
            {
                path: '',
                name: 'Events',
                component: () => import('@/views/events/Events.vue'),
            },
            {
                path: '/events/new',
                name: 'AddEvent',
                component: () => import('@/components/EventsForm.vue'),
            },
            {
                path: '/events/:id/edit',
                name: 'EditEvent',
                component: () => import('@/components/EventsForm.vue'),
            },
        ]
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
            {
                path: ':id',
                name: 'ViewPermissions',
                component: () => import('@/views/permissions/View.vue'),
            },
        ],
    },
    {
        path: '/profile',
        component: () => import('@/layout/Default.vue'),
        children: [
            {
                path: '',
                component: () => import('@/views/users/Edit/Options.vue'),
                children: [
                    {
                        path: '',
                        name: 'Profile',
                        component: () => import('@/views/users/Edit/Profile.vue'),
                    },
                    {
                        path: 'password',
                        name: 'Change Password',
                        component: () => import('@/views/users/Edit/ChangePassword.vue'),
                    }
                ],
            },]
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
        return next('/login')
    }

    next();
})

router.afterEach((to, from, next) => {
})

export default router
