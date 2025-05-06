import {createRouter, createWebHistory, type RouteRecordRaw} from 'vue-router';
import {useAuthStore} from "@/stores/AuthStore";
import axios from "axios";
import config from "@/../config";

const routes: RouteRecordRaw[] = [
    // Home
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

    // Admin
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
                        path: 'addNewUser',
                        name: 'add new user',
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
                        ],
                    },
                ],
            },
            {
                path: 'products',
                component: () => import('@/layout/DefaultLink.vue'),
                children: [
                    {
                        path: '',
                        name: 'AdminProductsManagement',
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
                    {
                        path: ':productId/batches',
                        name: 'AdminProductBatches',
                        component: () => import('@/views/products/BatchList.vue'),
                    },
                    {
                        path: 'thirdPartyProduct/:id',
                        name: 'NewThirdPartyProduct',
                        component: () => import('@/views/admin/Shopping List/ThirdPartyProduct.vue'),
                    },
                    {
                        path: 'expiring-batches',
                        name: 'AdminExpiringBatches',
                        component: () => import('@/views/products/AdminExpiringBatches.vue'),
                    }
                ],
            },
            {
                path: 'tags',
                component: () => import('@/layout/DefaultLink.vue'),
                children: [
                    {
                        path: '',
                        name: 'AdminTagsManagement',
                        component: () => import('@/views/products/TagsManagement.vue'),
                    },
                ],
            },
            {
                path: 'shoppingList',
                component: () => import('@/layout/DefaultLink.vue'),
                children: [
                    {
                        path: '',
                        name: 'Manage Cart',
                        component: () => import('@/views/admin/Shopping List/AllShoppingLists.vue'),
                    },
                    {
                        path: ':id',
                        name: 'Manage User Cart',
                        component: () => import('@/views/admin/Shopping List/UserShoppingList.vue'),
                    },
                    {
                        path: ':id/addProduct',
                        name: 'Products to List',
                        component: () => import('@/views/products/ProductList.vue'),
                    },
                ]
            },
            {
                path: 'pending',
                name: 'Pending',
                component: () => import('@/views/admin/ApproveUsers.vue'),
            },
            {
                path: 'settings',
                name: 'Admin settings',
                component: () => import('@/views/admin/Settings.vue'),
            },
            {
                path: 'reports',
                name: 'Reports',
                component: () => import('@/views/admin/Reports.vue'),
            },
            {
                path: 'accessPortal',
                name: 'Access portal',
                component: () => import('@/layout/DefaultLink.vue'),
                children: [
                    {
                        path: '',
                        name: 'Manage Access portal',
                        component: () => import('@/views/admin/Access Portal/AccessPortalManagement.vue'),
                    },
                    {
                        path: 'addNewWebsite',
                        name: 'Add new website',
                        component: () => import('@/views/admin/Access Portal/WebsiteForm.vue'),
                    },
                    {
                        path: 'editWebsite/:id',
                        name: 'Edit existing website',
                        component: () => import('@/views/admin/Access Portal/EditWebsiteForm.vue'),
                    },
                ]
            },
        ],
    },
    // Products (public)
    {
        path: '/products',
        component: () => import('@/layout/Default.vue'),
        children: [
            {
                path: '',
                name: 'UserProductList',
                component: () => import('@/views/products/ProductList.vue'),
            },
            {
                path: 'checkout',
                name: 'Products checkout',
                component: () => import('@/views/products/Checkout.vue'),
            },
            {
                path: ':id',
                name: 'ProductDetail',
                component: () => import('@/views/products/ProductDetailPage.vue'),
                props: true
            }
        ],
    },

    // Events
    {
        path: '/events',
        component: () => import('@/layout/Default.vue'),
        children: [
            {
                path: '',
                name: 'EventsView',
                component: () => import('@/views/events/EventsView.vue'),
            },
            {
                path: 'admin',
                name: 'EventsAdmin',
                component: () => import('@/views/events/EventsAdmin.vue'),
            },
            {
                path: 'joined',
                name: 'JoinedEvents',
                component: () => import('@/views/events/JoinedEvents.vue'),
            },
            {
                path: 'new',
                name: 'AddEvent',
                component: () => import('@/components/EventsForm.vue'),
            },
            {
                path: ':id/edit',
                name: 'EditEvent',
                component: () => import('@/components/EventsForm.vue'),
            },
        ],
    },

    // Permissions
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

    // Profile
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
                    {
                        path: 'addCoins',
                        component: () => import('@/layout/DefaultLink.vue'),
                        children: [
                            {
                                path: '',
                                name: 'add imaginecoins',
                                component: () => import('@/views/users/Edit/AddCoins.vue')
                            },
                            {
                                path: 'success',
                                name: 'paypal success',
                                component: () => import('@/views/users/Edit/paypal/Success.vue')
                            },
                            {
                                path: 'cancelled',
                                name: 'paypal cancelled',
                                component: () => import('@/views/users/Edit/paypal/Cancelled.vue')
                            },
                            {
                                path: 'error',
                                name: 'paypal error',
                                component: () => import('@/views/users/Edit/paypal/Error.vue')
                            },
                        ]
                    },
                    {
                        path: 'purchaseHistory',
                        name: 'Purchase history',
                        component: () => import('@/views/users/Edit/PurchaseHistory.vue'),
                    },
                ],
            },
        ],
    },

    // Login
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/auth/Login.vue'),
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('@/views/auth/Register.vue'),
    },
    {
        path: '/forgotPassword',
        name: 'ForgotPassword',
        component: () => import('@/views/auth/ForgotPassword.vue'),
    },
    {
        path: '/emailValidated/:token',
        name: 'EmailSuccess',
        component: () => import('@/views/auth/Success.vue'),
    },
    {
        path: '/gdpr',
        name: 'GdprConsent',
        component: () => import('@/views/auth/GdprConsentPage.vue')
    },
    {
        path: '/privacy-policy',
        name: 'PrivacyPolicy',
        component: () => import('@/components/PrivacyPolicyPage.vue')
    },


    // Projects
    {
        path: '/projects',
        component: () => import('@/layout/Default.vue'),
        children: [
            {
                path: '',
                name: 'All Projects',
                component: () => import('@/views/projects/Projects.vue')
            },
            // {
            //     path: 'allProjects',
            //     name: 'All Projects',
            //     component: () => import('@/views/projects/Projects.vue')
            // },
            {
                path:'edit/:id',
                name: 'Edit Projects',
                component: () => import('@/views/projects/ProjectEdit.vue')
            },
            {
                path:':id',
                name: 'View Projects',
                component: () => import('@/views/projects/ProjectView.vue')
            },
        ],
    },
    // **404 Catch-All Route** (Must be the last route)
    {
        path: '/:pathMatch(.*)*', // Catch all paths that do not match
        name: 'NotFound',
        component: () => import('@/views/404.vue'),
    },
];

const router = createRouter({
    history: createWebHistory(),
    routes,
});

router.beforeEach((to, from, next) => {
    const publicPages = ['Login', 'Home', 'Register', 'ForgotPassword', 'EmailSuccess'];
    const authRequired = !publicPages.includes(to.name.toString());
    const authStore = useAuthStore();

    if (authRequired && !authStore.isLoggedIn) {
        return next('/login');
    }

    next();
});

export default router;
