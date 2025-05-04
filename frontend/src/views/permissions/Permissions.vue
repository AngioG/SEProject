<template>
  <v-card elevation="4" class="pa-4">
    <v-toolbar flat color="primary" dark class="rounded mb-4">
      <v-icon icon="mdi-key" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Permission Panel</v-toolbar-title>
  </v-toolbar>
    <div class="mb-2">
      <v-btn
          style="height: inherit"
          :to="'/admin'"
          color="secondary"
          class="mr-2 py-1">
        <v-icon icon="mdi-arrow-left"></v-icon>
      </v-btn>
    </div>
  <h1>Permission List</h1>
  <v-table
      height = "750"
      fixed-header
  >
    <thead style="font-size: larger">
    <tr>
      <th class="text-left">
        Id
      </th>
      <th class="text-left">
        Name
      </th>
      <th class="text-left">
        Description
      </th>
      <th class="text-right">Actions</th>
    </tr>
    </thead>
    <tbody>
    <tr
        v-for="p in permissions"
        :key="p.id"
    >
      <td>{{ p.id }}</td>
      <td>{{ p.name }}</td>
      <td>{{ p.description.length < 30
          ? p.description
        : p.description.substring(0, 30) + "..."}}
      </td>
      <td class="text-right">
        <v-btn size="small" @click="view(p.id)" color="tertiary">
          <v-icon icon="mdi-pencil"></v-icon>
        </v-btn>
      </td>

    </tr>
    </tbody>
  </v-table>
  </v-card>
</template>

<script lang="ts" setup>
// Call /api/users with axios
import axios from "axios";
import config from "../../../config";
import {ref} from "vue";
import {Permission} from "@/models/Permission";
import {useAuthStore} from "@/stores/AuthStore"
import router from "@/router";
import {PermissionStore} from "@/stores/PermissionStore.js";

const permissions = ref<Array<Permission>>([]);
const authStore = useAuthStore();
const permissionStore = PermissionStore()
permissionStore.isAllowed("see_permissions")

async function initData() {
  const res = await axios.get(config["API_URL"] + "/permissions", {headers: authStore.authHeader()});
  if(res && res.data) {
    permissions.value = res.data;
  } else {
    permissions.value = [];
    console.log("No data returned from API: " + res.status)
  }
}
initData();


async function view(id: number | undefined) {
  await router.push('/permissions/' + id);
}
</script>