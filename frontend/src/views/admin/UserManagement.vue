<template>
    <v-toolbar color="primary" >
      <v-icon icon="mdi-wrench" style="margin-left:2%"></v-icon>
      <v-toolbar-title>User Management Panel</v-toolbar-title>
    </v-toolbar>

    <div class="container">
        <UserTable></UserTable>
    </div>
  </template>

<script>
import {PermissionStore} from "@/stores/PermissionStore.js";
import UserTable from '@/components/UserTable.vue'

const permissionStore = PermissionStore();
permissionStore.isAllowed("see_users")

export default {
        components: { UserTable }
    }
</script>

