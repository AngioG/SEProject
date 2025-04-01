<template>
  <v-toolbar color="primary" >
    <v-icon icon="mdi-key" style="margin-left:2%"></v-icon>
    <v-toolbar-title>Permission Panel</v-toolbar-title>
  </v-toolbar>
  <v-table
      height = "400px"
      fixed-header
      hover
      style="margin-left: 5%; margin-right: 5%;
              font-size: large"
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
    </tr>
    </thead>
    <tbody>
    <tr
        v-for="p in permissions"
        :key="p.id"
        @click="view(p.id)"
    >
      <td>{{ p.id }}</td>
      <td>{{ p.name }}</td>
      <td>{{ p.description.length < 30
          ? p.description
        : p.description.substring(0, 30) + "..."}}
      </td>
    </tr>
    </tbody>
  </v-table>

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
  const res = await axios.get(config["API_URL"] + "/permissions/all", {headers: authStore.authHeader()});
  if(res && res.data) {
    permissions.value = res.data;
  } else {
    permissions.value = [];
    console.log("No data returned from API: " + res.status)
  }
}
initData();


function view(id: number | undefined) {
  router.push('/permissions/' + id);
}
</script>