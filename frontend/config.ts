const config = {
    API_URL : import.meta.env.VITE_API_URL,
    //FRONT_END_URL : import.meta.env.VITE_EF_URL,
    FRONT_END_URL : "http://localhost:3000",
    NAVIGATION: [ // Describes the links in the navigation bar
        {
            name: 'Home',
            location: '/',
            icon: 'mdi-home',
            allowedRoles: ['Administrator', 'Tester'],
        },
        {
            name: 'User management',
            location: '/users',
            icon: 'mdi-account-group',
            allowedRoles: ['Administrator'],
        },
        {
            name: 'Role management',
            location: '/roles',
            icon: 'mdi-lock-open',
            allowedRoles: ['Administrator'],
        }
    ]
}

export default config