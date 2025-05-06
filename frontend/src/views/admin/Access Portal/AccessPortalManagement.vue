<template>
  <v-card elevation="4" class="pa-4">
    <v-toolbar flat color="primary" dark class="rounded mb-4">
      <v-icon icon="mdi-cog" style="margin-left:2%"></v-icon>
      <v-toolbar-title>WEBSITE LIST</v-toolbar-title>
    </v-toolbar>
    <div class="mb-2">
      <v-btn
          style="height: inherit"
          :to="'/admin'"
          color="secondary"
          class="mr-2 py-1">
        <v-icon icon="mdi-arrow-left"></v-icon>
      </v-btn>
      <v-btn style="height: inherit" @click="getWebsites" color="tertiary" class="mr-2 py-1">
        <v-icon icon="mdi-refresh"></v-icon>
      </v-btn>
      <v-btn class="py-1" style="height: inherit" color="tertiary" :to="'accessPortal/addNewWebsite'" v-if="permissionStore.hasPermission('manage_access_portal')">
        <v-icon icon="mdi-plus"></v-icon>
      </v-btn>
    </div>
  <div>
    <v-table>
      <thead>
      <tr>
        <th class="text-left">Name</th>
        <th class="text-left">Description</th>
        <th class="text-left">Link</th>
        <th class="text-right"></th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="website in websites" :key="website.id">
        <td>{{ website.name }}</td>
        <td>{{ website.description }}</td>
        <td>{{ website.link }}</td>
        <td class="text-right">
          <v-btn color="tertiary" size="small" class="mr-2" :to="'accessPortal/editWebsite/' + website.id">
            <v-icon icon="mdi-pencil"></v-icon>
          </v-btn>
          <v-btn color="tertiary" size="small" @click="deleteWebsite(website.id)">
            <v-icon icon="mdi-delete"></v-icon>
          </v-btn>
        </td>
      </tr>
      </tbody>
    </v-table>
  </div>
  </v-card>
</template>

<script lang="ts" setup>
import {onMounted, ref} from 'vue';
import {PermissionStore} from "@/stores/PermissionStore";
import {useAuthStore} from "@/stores/AuthStore";
import {Website} from "@/models/Website";
import axios from "axios";
import config from "../../../../config";


const authStore = useAuthStore()
const permissionStore = PermissionStore()
const websites = ref<Website[]>([])

async function getWebsites() {
  try {
    const res = await axios.get(config["API_URL"] + '/websites');
    websites.value = res.data
  } catch (error) {
    console.error("Error getting websites: " + error);
  }
}

async function deleteWebsite(id) {
  try {
    await axios.delete(config["API_URL"] + '/websites/delete/' + id, {headers: authStore.authHeader()});
    getWebsites();
  } catch (error) {
    console.error("Error deleteing website with id " + id + ": " + error);
  }
}

onMounted(() => {
  getWebsites();
});
</script>