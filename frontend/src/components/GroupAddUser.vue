<template>
    <div class="pa-4">
    <h2 class="text-xl font-bold mb-4">Available users</h2>
      <div class="mb-2">
        <v-btn
            style="height: inherit"
            :to="'/admin/groups/editgroup/' + groupId"
            color="secondary"
            class="mr-2 py-1">
          <v-icon icon="mdi-arrow-left"></v-icon>
        </v-btn>
        <v-btn style="height: inherit" @click="refresh" color="tertiary" class="mr-2 py-1">
          <v-icon icon="mdi-refresh"></v-icon>
        </v-btn>
      </div>
        <v-table>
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
                    <td class="text-right" v-if="this.permissionStore.hasPermission('manage_groups')">
                        <v-icon v-if="!isChecked[user.id]" icon="mdi-checkbox-blank-outline" @click="addUser(user.id)"></v-icon>
                        <v-icon v-if="isChecked[user.id]" icon="mdi-checkbox-marked" @click="removeUser(user.id)"></v-icon>
                    </td>
                </tr>
            </tbody>
        </v-table>
    
    <v-btn @click="addUsers" color="success">Add Users</v-btn>
    </div>
</template>
  
<script>
import axios from "axios";
import config from "@/../config";
import {useAuthStore} from "@/stores/AuthStore";
import {PermissionStore} from "@/stores/PermissionStore.js";

export default {
        data() {
            return {
                allUsers: [],
                groupUsers: [],
                availableUsers: [],
                userIds: [],
                isChecked: [],
                permissionStore: null
            };
        },
        created() {
                this.authStore = useAuthStore()
                this.groupId = this.$route.params.groupId
                this.permissionStore = PermissionStore()
                this.refresh()
            },
        methods: {
            async refresh() {
                await this.getGroupUsers()
                await this.getAllUsers()
                this.getAvailableUsers()
            },
            async getGroupUsers() {
                try {
                    const response = await axios.get(config["API_URL"] + '/groups/users/' + this.groupId, {headers: this.authStore.authHeader(),});
                    this.groupUsers = response.data;
                } catch (error) {
                    console.error("Error getting users from group with id ", this.groupId, ": ", error)
                }
            },
            async getAllUsers() {
                try {
                    const response = await axios.get(config["API_URL"] + '/users', {headers: this.authStore.authHeader()});
                    this.allUsers = response.data;
                } catch (error) {
                    console.error("Error fetching users:", error);
                }
            },
            getAvailableUsers () {
                this.availableUsers = this.allUsers.filter(item1 => 
                    !this.groupUsers.some(item2 => item2.id === item1.id)
                );
            },
            async addUsers() {
                for (let i = 0; i < this.userIds.length; i++) {
                    let id = this.userIds[i]
                    try {
                        await axios.post(config["API_URL"] + '/groups/user/' + this.groupId + '/' + id,{}, {headers: this.authStore.authHeader()});
                    } catch (error) {
                        console.error("Error adding user with id " + id + " to group with id " + this.groupId + ": ", error);
                    }
                }
                this.refresh()
            },
            addUser(id) {
                this.isChecked[id] = true
                this.userIds.push(id);
            },
            removeUser(id) {
                this.isChecked[id] = false
                this.userIds = this.userIds.filter(userId => userId !== id);
            }
        }
    }
</script>