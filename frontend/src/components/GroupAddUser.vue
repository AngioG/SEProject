<template>
  <div class="p-4">
    <!-- Back Button -->
    <v-btn :to="'/admin/groups/editgroup/' + groupId" :loading="isLoading" :disabled="isLoading">Back</v-btn>

    <!-- Title -->
    <h2 class="text-xl font-bold mb-4">Available users</h2>

    <!-- Refresh Button -->
    <v-btn style="height: inherit" @click="refresh" :loading="isLoading" :disabled="isLoading">
      <v-icon icon="mdi-refresh"></v-icon>
    </v-btn>

    <!-- Users Table -->
    <v-table v-if="availableUsers.length">
      <thead>
      <tr>
        <th class="text-left">First name</th>
        <th class="text-left">Last name</th>
        <th></th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="user in availableUsers" :key="user.id">
        <td>{{ user.firstName }}</td>
        <td>{{ user.lastName }}</td>
        <td class="text-right">
          <!-- Checkbox for adding/removing user -->
          <v-icon v-if="!isChecked[user.id]" icon="mdi-checkbox-blank-outline" @click="addUser(user.id)"></v-icon>
          <v-icon v-if="isChecked[user.id]" icon="mdi-checkbox-marked" @click="removeUser(user.id)"></v-icon>
        </td>
      </tr>
      </tbody>
    </v-table>

    <!-- No users message -->
    <v-alert v-if="!availableUsers.length" type="info" class="mt-3">
      No available users to add to this group.
    </v-alert>

    <!-- Add Users Button -->
    <v-btn @click="addUsers" :loading="isLoading" :disabled="isLoading || !userIds.length">
      Add Users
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
      allUsers: [],
      groupUsers: [],
      availableUsers: [],
      userIds: [],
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
        await this.getGroupUsers();
        await this.getAllUsers();
        this.getAvailableUsers();
      } catch (error) {
        console.error("Error refreshing data:", error);
      } finally {
        this.isLoading = false; // Reset loading state
      }
    },

    // Get all users assigned to the group
    async getGroupUsers() {
      try {
        const response = await axios.get(config["API_URL"] + '/groups/users/' + this.groupId, {headers: this.authStore.authHeader()});
        this.groupUsers = response.data;
      } catch (error) {
        console.error("Error fetching group users:", error);
      }
    },

    // Get all users
    async getAllUsers() {
      try {
        const response = await axios.get(config["API_URL"] + '/users', {headers: this.authStore.authHeader()});
        this.allUsers = response.data;
      } catch (error) {
        console.error("Error fetching all users:", error);
      }
    },

    // Filter available users that are not in the group
    getAvailableUsers() {
      this.availableUsers = this.allUsers.filter(
          (user) => !this.groupUsers.some((groupUser) => groupUser.id === user.id)
      );
    },

    // Add selected users to the group
    async addUsers() {
      if (this.isLoading) return; // Prevent adding users if already loading
      this.isLoading = true;
      try {
        for (let i = 0; i < this.userIds.length; i++) {
          let id = this.userIds[i];
          try {
            await axios.post(config["API_URL"] + '/groups/user/' + this.groupId + '/' + id, {}, {headers: this.authStore.authHeader()});
          } catch (error) {
            console.error("Error adding user with id " + id + " to group with id " + this.groupId + ": ", error);
          }
        }
        this.refresh(); // Refresh the list after adding users
      } catch (error) {
        console.error("Error adding users to the group:", error);
      } finally {
        this.isLoading = false;
      }
    },

    // Mark user as selected to add
    addUser(id) {
      this.isChecked[id] = true;
      this.userIds.push(id);
    },

    // Remove user from selected list
    removeUser(id) {
      this.isChecked[id] = false;
      this.userIds = this.userIds.filter((userId) => userId !== id);
    }
  }
};
</script>
