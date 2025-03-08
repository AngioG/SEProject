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
                path: 'users',
                component: () => import('@/layout/DefaultLink.vue'),
                children: [
                    {
                        path: '',
                        name: 'user management',
                        component: () => import('@/views/admin/UserManagement.vue'),
                    },
                    {
                        path: 'addUser',
                        name: 'add user',
                        component: () => import('@/components/UserForm.vue'),
                    },
                    {
                        path: 'editUser/:userId',
                        name: 'edit user',
                        component: () => import('@/components/UserEditForm.vue'),
                    },
                ],
            },
            {
                path: 'groups',
                component: () => import('@/layout/DefaultLink.vue'),
                children: [
                    {
                        path: '',
                        name: 'group management',
                        component: () => import('@/views/admin/GroupManagement.vue'),
                    },
                    {
                        path: 'addGroup',
                        name: 'add group',
                        component: () => import('@/components/GroupForm.vue'),
                    },
                    {
                        path: 'editgroup/:groupId',
                        component: () => import('@/layout/DefaultLink.vue'),
                        children: [
                            {
                                path: '',
                                name: 'edit group',
                                component: () => import('@/components/GroupEdit.vue'),
                            },
                            {
                                path: 'addUser',
                                name: 'add user',
                                component: () => import('@/components/GroupAddUser.vue'),
                            },
                            {
                                path: 'addPermission',
                                name: 'add permission',
                                component: () => import('@/components/GroupAddPermission.vue'),
                            },
                            
                        ]
                    }
                ],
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
