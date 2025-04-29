<template>
  <v-card elevation="4" class="pa-4">
    <v-toolbar flat color="primary" dark class="rounded mb-4">
      <v-icon icon="mdi-wrench" style="margin-left:2%"></v-icon>
      <v-toolbar-title>User Management Panel</v-toolbar-title>
    </v-toolbar>

    <div class="container">
        <UserTable></UserTable>
    </div>
  </v-card>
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

