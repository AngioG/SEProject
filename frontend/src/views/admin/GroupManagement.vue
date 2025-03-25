<template>
    <v-toolbar color="primary" >
      <v-icon icon="mdi-wrench" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Group Management Panel</v-toolbar-title>
    </v-toolbar>

    <div class="container">
        <GroupTable></GroupTable>
    </div>
  </template>

<script>
import {PermissionStore} from "@/stores/PermissionStore.js";

const permissionStore = PermissionStore()
permissionStore.isAllowed("see_groups")



    import GroupTable from '@/components/GroupTable.vue'
import router from "@/router/index.js";

    export default {
        components: { GroupTable },
    }
</script>

