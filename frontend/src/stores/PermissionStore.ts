import { defineStore } from 'pinia'
import {computed, Ref, ref, UnwrapRef} from "vue";
import axios from "axios";
import config from "../../config";
import {useAuthStore} from "@/stores/AuthStore";
import router from "@/router";


export const PermissionStore = defineStore('permission', () => {
    const userID: Ref<number> = ref<number>(-1)
    const userPermissions: Ref<Array<string>> = ref<Array<string>>([])

    async function getPermissions() {
        const authStore = useAuthStore();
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

        console.log(JSON.parse(localStorage.getItem('userID')))

        return Promise.resolve(true)

    }

    function permissionLogout() {
        localStorage.setItem('userID', JSON.stringify(-1));
        localStorage.setItem('permissions', JSON.stringify([]));
    }

    function loadPermissions() {
        userID.value = localStorage.getItem('userID') != undefined ? JSON.parse(localStorage.getItem('userID')) : -1;
        userPermissions.value = localStorage.getItem('permissions') != undefined ? JSON.parse(localStorage.getItem('permissions')) : [];

        console.log(userID.value)
    }
    loadPermissions();

    function hasPermission(required: string) {
        if(userID === null || userID.value === -1)
            return false

        return userPermissions.value.some((permission) => required === permission);
    }

    const UserID = computed(() => {
        return userID.value
    })

    function isAdmin()
    {
        if(userID === null || userID.value === -1)
            return false

        const adminPermissions = ["see_permissions", "manage_permissions", "manage_products", "manage_batches", "see_users",  "manage_users",  "manage_wallet", "see_groups", "manage_groups", "manage_projects", "manage_events"]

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
    function isAllowed(required: string) {
        if(!hasPermission(required))
            router.back();
    }

    return {permissionLogout, getPermissions, hasPermission, UserID, isAdmin, isAllowed};
})
