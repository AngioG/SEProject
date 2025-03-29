<template>
  <div>
    <h1>Group List</h1>
    <!-- Refresh Button with Loading Indicator -->
    <v-btn style="height: inherit" @click="getGroups" :loading="isLoading">
      <v-icon icon="mdi-refresh"></v-icon>
    </v-btn>

    <!-- Add New Group Button -->
    <v-btn style="height: inherit" :to="'groups/addGroup'">
      <v-icon icon="mdi-plus"></v-icon>
    </v-btn>
  </div>

  <!-- Groups Table -->
  <div>
    <v-table v-if="groups">
      <thead>
      <tr>
        <th class="text-left">Name</th>
        <th class="text-right">Settings</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="group in groups" :key="group.id">
        <td>{{ group.name }}</td>
        <td class="text-right">
          <!-- Delete Group Button -->
          <v-btn
              v-if="!(group.name === 'Admins')"
              size="small"
              @click="deleteGroup(group.id)"
              :loading="isDeletingGroup"
              :disabled="isDeletingGroup"
          >
            <v-icon icon="mdi-delete"></v-icon>
          </v-btn>

          <!-- Edit Group Button -->
          <v-btn size="small" :to="'groups/editgroup/' + group.id">
            <v-icon icon="mdi-dots-vertical"></v-icon>
          </v-btn>
        </td>
      </tr>
      </tbody>
    </v-table>

    <!-- Loading Spinner (while fetching groups) -->
    <v-spinner v-if="isLoading" size="56" class="mx-auto my-4" color="primary"></v-spinner>

    <!-- No Groups Available Message -->
    <v-alert v-if="!groups && !isLoading" type="info" class="mt-3">
      No groups available.
    </v-alert>
  </div>
</template>

<script>
import axios from 'axios';
import config from "@/../config";
import { useAuthStore } from "@/stores/AuthStore";

export default {
  name: 'GroupList',
  data() {
    return {
      groups: null,
      isLoading: false,  // Track if groups are being fetched
      isDeletingGroup: false,  // Track if a group is being deleted
      authStore: null,
    };
  },
  created() {
    this.authStore = useAuthStore();
    this.getGroups();
  },
  methods: {
    async getGroups() {
      this.isLoading = true; // Start loading
      try {
        const response = await axios.get(config["API_URL"] + '/groups', { headers: this.authStore.authHeader() });
        this.groups = response.data;
      } catch (error) {
        console.error("Error fetching groups:", error);
      } finally {
        this.isLoading = false; // Stop loading
      }
    },
    async deleteGroup(groupId) {
      this.isDeletingGroup = true; // Start deleting
      try {
        await axios.delete(config["API_URL"] + '/groups/' + groupId, { headers: this.authStore.authHeader() });
        this.getGroups(); // Refresh group list after deletion
      } catch (error) {
        console.error("Error deleting group with id " + groupId + ":", error);
      } finally {
        this.isDeletingGroup = false; // Stop deleting
      }
    }
  }
};
</script>
