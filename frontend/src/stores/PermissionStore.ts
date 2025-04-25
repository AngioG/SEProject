import {defineStore} from 'pinia'
import {computed, Ref, ref} from "vue";
import axios from "axios";
import config from "../../config";
import {useAuthStore} from "@/stores/AuthStore";
import router from "@/router";


export const PermissionStore = defineStore('permission', () => {
    const userID: Ref<number> = ref<number>(-1)
    const userPermissions: Ref<Array<string>> = ref<Array<string>>([])
    const authStore = useAuthStore();

    async function getPermissions() {
        await axios.get(config["API_URL"] + '/users/permissions', {headers: authStore.authHeader()})
            .then(permResponse => {
                userPermissions.value = permResponse.data;
            }).catch(error => {
                return Promise.reject();
            })

        await axios.get(config["API_URL"] + '/users/current', {headers: authStore.authHeader()})
            .then(userResponse => {
                userID.value = userResponse.data["id"];
            }).catch(error => {
                return Promise.reject();
            })

        localStorage.setItem('userID', JSON.stringify(userID.value));
        localStorage.setItem('permissions', JSON.stringify(userPermissions.value));

        return Promise.resolve(true)

    }

    function permissionLogout() {
        localStorage.setItem('userID', JSON.stringify(-1));
        localStorage.setItem('permissions', JSON.stringify([]));
    }

    function loadPermissions() {
        if(authStore.isLoggedIn){
            userID.value = localStorage.getItem('userID') != undefined ? JSON.parse(localStorage.getItem('userID')) : -1;
            userPermissions.value = localStorage.getItem('permissions') != undefined ? JSON.parse(localStorage.getItem('permissions')) : [];

        }
    }
    loadPermissions();

    function hasPermission(required: string) {
        if(userID === null || userID.value === -1 || !authStore.isLoggedIn)
            return false

        return userPermissions.value.some((permission) => required === permission);
    }

    const UserID = computed(() => {
        return userID.value
    })

    function isAdmin()
    {
        if(userID === null || userID.value === -1 || !authStore.isLoggedIn)
            return false
        const adminPermissions = ["manage_permissions", "manage_products", "manage_batches", "see_users",  "manage_users",  "manage_wallet", "see_groups", "manage_groups", "manage_projects", "manage_events"]

        let i = 0
        while (i < adminPermissions.length) {
            let j = 0
            while (j < userPermissions.value.length) {
               if(userPermissions.value[j] === adminPermissions[i]){
                   return true
               }

                j++
            }
            i++
        }
        return false
    }
    function isAllowed(required: string): boolean {
        const allowed =
            userID.value !== -1 &&
            authStore.isLoggedIn &&
            hasPermission(required);

        if (!allowed) {
            // returns back
            router.back();
        }

        // returns true or false
        return allowed;
    }

    return {permissionLogout, getPermissions, hasPermission, UserID, isAdmin, isAllowed};
})
