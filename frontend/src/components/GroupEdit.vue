<template>
  <v-container>
    <!-- Toolbar Section -->
    <v-toolbar color="primary">
      <v-icon icon="mdi-wrench" style="margin-left:2%"></v-icon>
      <v-toolbar-title>
        Management Panel Group: "{{ group?.name || 'Loading...' }}"
      </v-toolbar-title>
    </v-toolbar>

    <!-- Refresh Button -->
    <v-btn
        style="height: inherit"
        @click="refresh"
        :loading="isLoading"
        :disabled="isLoading"
    >
      <v-icon icon="mdi-refresh"></v-icon>
    </v-btn>

    <!-- User List Section -->
    <div>
      <h1>User List</h1>
    </div>
    <v-btn
        style="height: inherit"
        :to="groupId + '/addUser'"
        :loading="isLoading"
        :disabled="isLoading"
    >
      <v-icon icon="mdi-plus"></v-icon>
    </v-btn>

    <!-- Users Table -->
    <v-table v-if="users.length">
      <thead>
      <tr>
        <th class="text-left">First name</th>
        <th class="text-left">Last name</th>
        <th></th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="user in users" :key="user.id">
        <td>{{ user.firstName }}</td>
        <td>{{ user.lastName }}</td>
        <td class="text-right">
          <v-btn  v-if="!(user.firstName === 'Admin')" size="small" @click="deleteUser(user.id)" :loading="isLoading">
            <v-icon icon="mdi-delete"></v-icon>
          </v-btn>
        </td>
      </tr>
      </tbody>
    </v-table>

    <!-- Permissions List Section -->
    <div>
      <h1>Permissions List</h1>
    </div>
    <v-btn
        style="height: inherit"
        :to="groupId + '/addPermission'"
        :loading="isLoading"
        :disabled="isLoading"
    >
      <v-icon icon="mdi-plus"></v-icon>
    </v-btn>

    <!-- Permissions Table -->
    <v-table v-if="permissions.length">
      <thead>
      <tr>
        <th class="text-left">Name</th>
        <th class="text-left">Description</th>
        <th></th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="permission in permissions" :key="permission.id">
        <td>{{ permission.name }}</td>
        <td>{{ permission.description }}</td>
        <td class="text-right">
          <v-btn v-if="!(group.name === 'Admins')" size="small" @click="deletePermission(permission.id)" :loading="isLoading">
            <v-icon icon="mdi-delete"></v-icon>
          </v-btn>
        </td>
      </tr>
      </tbody>
    </v-table>

    <!-- No data message for users and permissions if they are empty -->
    <v-alert v-if="!users.length" type="info" class="mt-3">
      No users found in this group.
    </v-alert>

    <v-alert v-if="!permissions.length" type="info" class="mt-3">
      No permissions found in this group.
    </v-alert>
  </v-container>
</template>

<script>
import axios from "axios";
import config from "@/../config";
import { useAuthStore } from "@/stores/AuthStore";

export default {
  data() {
    return {
      group: null,
      users: [],
      permissions: [],
      authStore: null,
      groupId: null,
      isLoading: false,  // Track if any action is in progress
    };
  },
  created() {
    this.authStore = useAuthStore();
    this.groupId = this.$route.params.groupId;
    this.refresh();
  },
  methods: {
    // Refresh the page data
    async refresh() {
      if (this.isLoading) return; // Prevent refreshing if already loading
      this.isLoading = true; // Set loading state to true
      try {
        await this.getGroup();
        await this.getUsers();
        this.permissions = this.group.permissions;
      } catch (error) {
        console.error("Error refreshing data:", error);
      } finally {
        this.isLoading = false; // Reset loading state
      }
    },

    // Get the group details
    async getGroup() {
      try {
        const response = await axios.get(config["API_URL"] + '/groups/' + this.groupId, {
          headers: this.authStore.authHeader(),
        });
        this.group = response.data;
      } catch (error) {
        console.error("Error getting group with id ", this.groupId, ": ", error);
      }
    },

    // Get users in the group
    async getUsers() {
      try {
        const response = await axios.get(config["API_URL"] + '/groups/users/' + this.groupId, {
          headers: this.authStore.authHeader(),
        });
        this.users = response.data;
      } catch (error) {
        console.error("Error getting users from group with id ", this.groupId, ": ", error);
      }
    },

    // Delete a permission
    async deletePermission(permissionId) {
      if (this.isLoading) return; // Prevent delete if already loading
      this.isLoading = true;
      try {
        await axios.delete(config["API_URL"] + "/groups/permission/" + this.groupId + "/" + permissionId, {
          headers: this.authStore.authHeader(),
        });
        this.refresh();
      } catch (error) {
        console.error("Error deleting permission with id ", permissionId, ": ", error);
      } finally {
        this.isLoading = false;
      }
    },

    // Delete a user from the group
    async deleteUser(userId) {
      if (this.isLoading) return; // Prevent delete if already loading
      this.isLoading = true;
      try {
        await axios.delete(config["API_URL"] + "/groups/user/" + this.groupId + "/" + userId, {
          headers: this.authStore.authHeader(),
        });
        this.refresh();
      } catch (error) {
        console.error("Error deleting user with id ", userId, ": ", error);
      } finally {
        this.isLoading = false;
      }
    },
  },
};
</script>
