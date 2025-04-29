<template>
  <div class="mb-2">
    <v-btn
        style="height: inherit"
        :to="'/admin'"
        color="secondary"
        class="mr-2 py-1">
      <v-icon icon="mdi-arrow-left"></v-icon>
    </v-btn>
    <v-btn style="height: inherit" @click="getUsers" color="tertiary" class="mr-2 py-1">
        <v-icon icon="mdi-refresh"></v-icon>
    </v-btn>
    <v-btn class="py-1" style="height: inherit" color="tertiary" :to="'users/addNewUser'" v-if="this.permissionStore.hasPermission('manage_users')">
        <v-icon icon="mdi-plus"></v-icon>
    </v-btn>
  </div>
  <div>
    <h1>User List</h1>
    <v-table>
      <thead>
      <tr>
        <th class="text-left">First name</th>
        <th class="text-left">Last name</th>
        <th class="text-left">Email</th>
        <th class="text-left">Imaginecoin balance</th>
        <th class="text-right">Actions</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="user in users" :key="user.id">
        <td>{{ user.firstName }}</td>
        <td>{{ user.lastName }}</td>
        <td>{{ user.email }}</td>
        <td>{{ user.imagineCoinBalance }}</td>
        <td class="text-right" v-if="this.permissionStore.hasPermission('manage_users')&& user.firstName !== 'Admin'">
          <v-btn
              size="small"
              :to="'users/editUser/' + user.id"
              color="tertiary"
              class="mr-2">
            <v-icon icon="mdi-pencil"></v-icon>
          </v-btn>
          <v-btn
              size="small"
              @click="deleteUser(user.id)"
              color="red">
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
import {useAuthStore} from "@/stores/AuthStore";
import {PermissionStore} from "@/stores/PermissionStore.js";

export default{
    name: 'UserTable',
    data () {
      return {
        users: null,
        authStore: null,
        permissionStore: null,
      }
    },
    created() {
      this.authStore = useAuthStore();
      this.permissionStore = PermissionStore();
      this.getUsers()
    },
    methods: {
      async getUsers() {
        try {
          const response = await axios.get(config["API_URL"] + '/users', {headers: this.authStore.authHeader()});
          this.users = response.data;
        } catch (error) {
          console.error("Error fetching users:", error);
        }
      },
      async deleteUser(id) {
        try {
          await axios.delete(config["API_URL"] + '/users/' + id, {headers: this.authStore.authHeader()});
          this.getUsers()
        } catch (error) {
          console.error("Error deleting user with id ", id, ": ", error)
        }
      }
    }
  }
</script>