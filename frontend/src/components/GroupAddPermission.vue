<template>
  <div class="p-4">
    <!-- Back Button -->
    <v-btn :to="'/admin/groups/editgroup/' + groupId" :loading="isLoading" :disabled="isLoading">Back</v-btn>

    <!-- Title -->
    <h2 class="text-xl font-bold mb-4">Available permissions</h2>

    <!-- Refresh Button -->
    <v-btn style="height: inherit" @click="refresh" :loading="isLoading" :disabled="isLoading">
      <v-icon icon="mdi-refresh"></v-icon>
    </v-btn>

    <!-- Permissions Table -->
    <v-table v-if="availablePermissions.length">
      <thead>
      <tr>
        <th class="text-left">Name</th>
        <th class="text-left">Description</th>
        <th></th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="permission in availablePermissions" :key="permission.id">
        <td>{{ permission.name }}</td>
        <td>{{ permission.description }}</td>
        <td class="text-right">
          <!-- Checkbox for adding/removing permission -->
          <v-icon v-if="!isChecked[permission.id]" icon="mdi-checkbox-blank-outline" @click="addPermission(permission.id)"></v-icon>
          <v-icon v-if="isChecked[permission.id]" icon="mdi-checkbox-marked" @click="removePermission(permission.id)"></v-icon>
        </td>
      </tr>
      </tbody>
    </v-table>

    <!-- No permissions message -->
    <v-alert v-if="!availablePermissions.length" type="info" class="mt-3">
      No available permissions to add to this group.
    </v-alert>

    <!-- Add Permissions Button -->
    <v-btn @click="addPermissions" :loading="isLoading" :disabled="isLoading || !permissionIds.length">
      Add Permissions
    </v-btn>

  </div>
</template>

<script>
import axios from "axios";
import config from "@/../config";
import { useAuthStore } from "@/stores/AuthStore";

export default {
  data() {
    return {
      allPermissions: [],
      groupPermissions: [],
      availablePermissions: [],
      permissionIds: [],
      isChecked: {},
      isLoading: false,  // Track loading state to prevent multiple actions
      groupId: null
    };
  },
  created() {
    this.authStore = useAuthStore();
    this.groupId = this.$route.params.groupId;
    this.refresh();
  },
  methods: {
    // Refresh the data
    async refresh() {
      if (this.isLoading) return; // Prevent refresh if already loading
      this.isLoading = true;  // Set loading state to true
      try {
        await this.getGroupPermissions();
        await this.getAllPermissions();
        this.getAvailablePermissions();
      } catch (error) {
        console.error("Error refreshing data:", error);
      } finally {
        this.isLoading = false; // Reset loading state
      }
    },

    // Get all permissions assigned to the group
    async getGroupPermissions() {
      try {
        const response = await axios.get(config["API_URL"] + '/groups/' + this.groupId, {headers: this.authStore.authHeader()});
        let group = response.data;
        this.groupPermissions = group.permissions;
      } catch (error) {
        console.error("Error fetching group permissions:", error);
      }
    },

    // Get all permissions
    async getAllPermissions() {
      try {
        const response = await axios.get(config["API_URL"] + '/permissions/all', {headers: this.authStore.authHeader()});
        this.allPermissions = response.data;
      } catch (error) {
        console.error("Error fetching all permissions:", error);
      }
    },

    // Filter available permissions that are not in the group
    getAvailablePermissions() {
      this.availablePermissions = this.allPermissions.filter(
          (permission) => !this.groupPermissions.some((groupPermission) => groupPermission.id === permission.id)
      );
    },

    // Add selected permissions to the group
    async addPermissions() {
      if (this.isLoading) return; // Prevent adding permissions if already loading
      this.isLoading = true;
      try {
        for (let i = 0; i < this.permissionIds.length; i++) {
          let id = this.permissionIds[i];
          try {
            await axios.post(config["API_URL"] + '/groups/permission/' + this.groupId + '/' + id, {}, {headers: this.authStore.authHeader()});
          } catch (error) {
            console.error("Error adding permission with id " + id + " to group with id " + this.groupId + ": ", error);
          }
        }
        this.refresh(); // Refresh the list after adding permissions
      } catch (error) {
        console.error("Error adding permissions to the group:", error);
      } finally {
        this.isLoading = false;
      }
    },

    // Mark permission as selected to add
    addPermission(id) {
      this.isChecked[id] = true;
      this.permissionIds.push(id);
    },

    // Remove permission from selected list
    removePermission(id) {
      this.isChecked[id] = false;
      this.permissionIds = this.permissionIds.filter((permissionId) => permissionId !== id);
    }
  }
};
</script>
