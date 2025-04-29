<template>
  <v-card elevation="4" class="pa-4">
    <v-toolbar flat color="primary" dark class="rounded mb-4">
      <v-icon icon="mdi-wrench" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Management Panel Group: "{{ group?.name || 'Loading...' }}"</v-toolbar-title>
    </v-toolbar>
  <div class="mb-2">
    <v-btn
        style="height: inherit"
        :to="'/admin/groups'"
        color="secondary"
        class="mr-2 py-1">
      <v-icon icon="mdi-arrow-left"></v-icon>
    </v-btn>
    <v-btn style="height: inherit" @click="refresh" color="tertiary" class="mr-2 py-1">
      <v-icon icon="mdi-refresh"></v-icon>
    </v-btn>
  </div>
    <div>
        <h1>User List</h1>
    </div>
    <v-btn color="tertiary" class="mr-2 py-1" style="height: inherit" :to="groupId + '/addUser'">
        <v-icon icon="mdi-plus"></v-icon>
    </v-btn>
    <div>
        <v-table>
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
                        <v-btn color="red" size="small" v-if="group.name !== 'Users'
                                                  && !(group.name === 'Admins' && user.firstName === 'Admin')
                                                  && group.name !== 'Pending'">
                            <v-icon icon="mdi-delete" @click="deleteUser(user.id)"></v-icon>
                        </v-btn>
                    </td>
                </tr>
            </tbody>
        </v-table>
    </div>
    <div>
        <h1>Permissions List</h1>
    </div>
    <v-btn color="tertiary" class="mr-2 py-1" style="height: inherit" :to="groupId + '/addPermission'">
        <v-icon icon="mdi-plus"></v-icon>
    </v-btn>
    <div>
        <v-table>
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
                        <v-btn color="red" size="small" @click="deletePermission(permission.id)">
                            <v-icon icon="mdi-delete"></v-icon>
                        </v-btn>
                    </td>
                </tr>
            </tbody>
        </v-table>
    </div>
  </v-card>
</template>

<script>
import axios from "axios";
import config from "@/../config";
import {useAuthStore} from "@/stores/AuthStore";

export default {
        data() {
            return {
                group: null,
                users: [],
                permissions: [],
                authStore: null,
                groupId: null,
            }
        },
        created() {
            this.authStore = useAuthStore()
            this.groupId = this.$route.params.groupId
            this.refresh()
        },
        methods: {
            async refresh() {
                await this.getGroup()
                await this.getUsers()
                this.permissions = this.group.permissions
            },
            async getGroup() {
                try {
                    const response = await axios.get(config["API_URL"] + '/groups/' + this.groupId, {headers: this.authStore.authHeader()});
                    this.group = response.data;
                } catch (error) {
                    console.error("Error getting group with id ", this.groupId, ": ", error)
                }
            },
            async getUsers() {
                try {
                    const response = await axios.get(config["API_URL"] + '/groups/users/' + this.groupId, {headers: this.authStore.authHeader(),});
                    this.users = response.data;
                } catch (error) {
                    console.error("Error getting users from group with id ", this.groupId, ": ", error)
                }
            },
            async deletePermission(permissionId) {
                try {
                    await axios.delete(config["API_URL"] + "/groups/permission/" + this.groupId +"/" + permissionId, {headers: this.authStore.authHeader()});
                    this.refresh()
                } catch (error) {
                    console.error("Error deleting permission with id ", permissionId, " from group with id ", this.groupId, ": ", error)
                }
            },
            async deleteUser(userId) {
                try {
                    await axios.delete(config["API_URL"] + "/groups/user/" + this.groupId +"/" + userId, {headers: this.authStore.authHeader()});
                    this.refresh()
                } catch (error) {
                    console.error("Error deleting user with id ", userId, " from group with id ", this.groupId, ": ", error)
                }
            }
        }
    }
</script>
