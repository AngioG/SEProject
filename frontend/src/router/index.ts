import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from "@/stores/AuthStore";

const routes : RouteRecordRaw[] = [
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
        path: '/products',
        component: () => import('@/layout/Default.vue'),
        children: [
            {
                path: '',
                name: 'ProductsManagement',
                component: () => import('@/views/products/ProductsManagement.vue'),
            },
            {
                path: 'new',
                name: 'AdminAddProduct',
                component: () => import('@/views/products/ProductForm.vue'),
            },
            {
                path: ':id/edit',
                name: 'AdminEditProduct',
                component: () => import('@/views/products/ProductForm.vue'),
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
                        name: 'ChangePassword',
                        component: () => import('@/views/users/Edit/ChangePassword.vue'),
                    },
                ],
            },
        ],
    },
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/auth/Login.vue'),
    },
    {
        path: '/projects',
        component: () => import('@/layout/Default.vue'),
        children: [
            {
                path: 'myProjects',
                name: 'My Projects',
                component: () => import(/* webpackChunkName: "projects" */ '@/views/projects/Projects.vue')
            },
            {
                path: 'allProjects',
                name: 'All Projects',
                component: () => import(/* webpackChunkName: "projects" */ '@/views/projects/Projects.vue')
            },
            {
                path:'edit/:id',
                name: 'Edit Projects',
                component: () => import(/* webpackChunkName: "projects" */ '@/views/projects/ProjectEdit.vue')
            },
            {
                path:':id',
                name: 'View Projects',
                component: () => import(/* webpackChunkName: "projects" */ '@/views/projects/ProjectView.vue')
            }
        ]
    },
]

const router = createRouter({
    history: createWebHistory(),
    routes,
});

router.beforeEach((to, from, next) => {
    const publicPages = ['/login', '/', '/home'];
    const authRequired = !publicPages.includes(to.path);
    const authStore = useAuthStore();

    // trying to access a restricted page + not logged in
    // redirect to login page
    if (authRequired && !authStore.isLoggedIn) {
        return next('/login');
    }

    next();
});

router.afterEach((to, from) => {});

export default router;
