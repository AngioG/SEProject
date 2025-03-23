<template>
  <div>
    <h1>User List</h1>

    <!-- Refresh Button -->
    <v-btn style="height: inherit" @click="getUsers">
      <v-icon icon="mdi-refresh"></v-icon>
    </v-btn>

    <!-- Add User Button -->
    <v-btn style="height: inherit" :to="'users/addNewUser'">
      <v-icon icon="mdi-plus"></v-icon>
    </v-btn>
  </div>

  <!-- Loading State -->
  <v-alert
      v-if="isLoading"
      variant="outlined"
      color="blue"
      icon="mdi-loading"
      :loading="isLoading"
      :dense="true"
      type="info"
  >
    Loading users...
  </v-alert>

  <!-- Error State -->
  <v-alert
      v-if="errorOccurred"
      variant="outlined"
      color="red"
      icon="mdi-alert-circle"
      :dense="true"
      type="error"
  >
    There was an issue fetching the user data. Please try again later.
  </v-alert>

  <!-- No Users Available State -->
  <v-alert
      v-if="!isLoading && !errorOccurred && (!users || users.length === 0)"
      variant="outlined"
      color="warning"
      icon="mdi-information"
      :dense="true"
      type="info"
  >
    No users available. Please add a new user.
  </v-alert>

  <!-- User Table -->
  <div>
    <v-table v-if="!isLoading && !errorOccurred && users && users.length > 0">
      <thead>
      <tr>
        <th class="text-left">First name</th>
        <th class="text-left">Last name</th>
        <th class="text-left">Email</th>
        <th class="text-left">Imaginecoin balance</th>
        <th class="text-left"></th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="user in users" :key="user.id">
        <td>{{ user.firstName }}</td>
        <td>{{ user.lastName }}</td>
        <td>{{ user.email }}</td>
        <td>{{ user.imagineCoinBalance }}</td>
        <td>
          <v-btn size="small" :to="'users/editUser/' + user.id">
            <v-icon icon="mdi-pencil"></v-icon>
          </v-btn>
          <v-btn
              v-if="!(user.firstName === 'Admin')"
              size="small"
              @click="deleteUser(user.id)"
          >
            <v-icon icon="mdi-delete"></v-icon>
          </v-btn>
        </td>
      </tr>
      </tbody>
    </v-table>
  </div>
</template>

<script>
import axios from 'axios';
import config from "@/../config";
import { useAuthStore } from "@/stores/AuthStore";

export default {
  name: 'UserTable',
  data() {
    return {
      users: null,
      isLoading: false,
      errorOccurred: false,
      authStore: null,
    };
  },
  created() {
    this.authStore = useAuthStore();
    this.getUsers();
  },
  methods: {
    async getUsers() {
      this.isLoading = true;
      this.errorOccurred = false;

      try {
        const response = await axios.get(config["API_URL"] + '/users', { headers: this.authStore.authHeader() });
        this.users = response.data;
      } catch (error) {
        this.errorOccurred = true;
        console.error("Error fetching users:", error);
      } finally {
        this.isLoading = false;
      }
    },
    async deleteUser(id) {
      try {
        await axios.delete(config["API_URL"] + '/users/' + id, { headers: this.authStore.authHeader() });
        this.getUsers(); // Reload the users after deletion
      } catch (error) {
        console.error("Error deleting user with id ", id, ": ", error);
      }
    }
  }
};
</script>
