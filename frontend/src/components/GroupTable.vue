<template>
    <div class="mb-2">
      <v-btn
          style="height: inherit"
          :to="'/admin'"
          color="secondary"
          class="mr-2 py-1">
        <v-icon icon="mdi-arrow-left"></v-icon>
      </v-btn>
      <v-btn style="height: inherit" @click="getGroups" color="tertiary" class="mr-2 py-1">
          <v-icon icon="mdi-refresh"></v-icon>
      </v-btn>
  
      <v-btn v-if="this.permissionStore.hasPermission('manage_groups')"
             style="height: inherit" :to="'groups/addGroup'"
             color="tertiary" class="py-1">
          <v-icon icon="mdi-plus"></v-icon>
      </v-btn>
    </div>
    <div>
      <h1>Group List</h1>
      <v-table>
        <thead>
        <tr>
          <th class="text-left">Name</th>
          <th class="text-right">Actions</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="group in groups" :key="group.id">
          <td>{{ group.name }}</td>
          <td class="text-right"
              v-if="this.permissionStore.hasPermission('manage_groups')">
            <v-btn
                v-if="!(group.name === 'Admins') && !(group.name === 'Users') && !(group.name === 'Pending')"
                size="small"
                @click="deleteGroup(group.id)"
                color="red"
                class="mr-2">
              <v-icon icon="mdi-delete"></v-icon>
            </v-btn>
            <v-btn size="small" :to="'groups/editgroup/' + group.id" color="tertiary">
              <v-icon icon="mdi-dots-vertical"></v-icon>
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
          groups: null,
          authStore: null,
          permissionStore: null,
        }
      },
      created() {
        this.authStore = useAuthStore();
        this.getGroups();
        this.permissionStore = PermissionStore()
      },
      methods: {
        async getGroups() {
          try {
            const response = await axios.get(config["API_URL"] + '/groups', {headers: this.authStore.authHeader()});
            this.groups = response.data;
          } catch (error) {
            console.error("Error fetching groups:", error);
          }
        },
        async deleteGroup(groupId) {
            try {
                await axios.delete(config["API_URL"] + '/groups/' + groupId, {headers: this.authStore.authHeader()});
                this.getGroups()
            } catch (error) {
                console.error("Error deleting group with id " + groupId + " : ", error);
            }
        }
      }
    }
  </script>