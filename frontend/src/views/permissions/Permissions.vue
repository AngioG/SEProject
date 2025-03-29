<template>
  <v-container>
    <!-- Toolbar with Permission Panel Title -->
    <v-toolbar color="primary">
      <v-icon icon="mdi-key" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Permission Panel</v-toolbar-title>
    </v-toolbar>

    <!-- Table of Permissions -->
    <v-table
        height="400px"
        fixed-header
        hover
        style="margin-left: 5%; margin-right: 5%; font-size: large"
    >
      <thead style="font-size: larger">
      <tr>
        <th class="text-left">Id</th>
        <th class="text-left">Name</th>
        <th class="text-left">Description</th>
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
        <td>{{ p.description.length < 30 ? p.description : p.description.substring(0, 30) + "..." }}</td>
      </tr>
      </tbody>
    </v-table>

    <!-- Error Snackbar -->
    <v-snackbar v-model="snackbarVisible" color="red" top>
      {{ errorMessage }}
      <v-btn color="white" text @click="snackbarVisible = false">Close</v-btn>
    </v-snackbar>
  </v-container>
</template>

<script lang="ts" setup>
import axios from 'axios';
import config from '../../../config';
import { ref } from 'vue';
import { Permission } from '@/models/Permission';
import { useAuthStore } from '@/stores/AuthStore';
import router from '@/router';

// Reactive references
const permissions = ref<Array<Permission>>([]);
const errorMessage = ref('');
const snackbarVisible = ref(false);
const authStore = useAuthStore();

// Function to fetch permissions data from API
async function initData() {
  try {
    const res = await axios.get(config["API_URL"] + "/permissions/all", { headers: authStore.authHeader() });

    if (res && res.data) {
      permissions.value = res.data;
    } else {
      permissions.value = [];
      console.log("No data returned from API: " + res.status);
    }
  } catch (error) {
    console.error('Error fetching permissions:', error);
    errorMessage.value = 'Failed to load permissions. Please try again later.';
    snackbarVisible.value = true; // Show error snackbar
  }
}

// Call initData when the component is mounted
initData();

// Function to navigate to the detail view of a permission
function view(id: number | undefined) {
  router.push('/permissions/' + id);
}
</script>
