<template>
    <div class="pa-4">
    <h2 class="text-xl font-bold mb-4">Available permissions</h2>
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
                        <v-icon v-if="!isChecked[permission.id]" icon="mdi-checkbox-blank-outline" @click="addPermission(permission.id)"></v-icon>
                        <v-icon v-if="isChecked[permission.id]" icon="mdi-checkbox-marked" @click="removePermission(permission.id)"></v-icon>
                    </td>
                </tr>
            </tbody>
        </v-table>

    <v-btn @click="addPermissions" color="success">Add Permissions</v-btn>
    </div>
</template>
  
<script>
import axios from "axios";
import config from "@/../config";
import {useAuthStore} from "@/stores/AuthStore";

export default {
        data() {
            return {
                allPermissions: [],
                groupPermissions: [],
                availablePermissions: [],
                permissionIds: [],
                isChecked: []
            };
        },
        created() {
                this.authStore = useAuthStore()
                this.groupId = this.$route.params.groupId
                this.refresh()
            },
        methods: {
            async refresh() {
                await this.getGroupPermissions()
                await this.getAllPermissions()
                this.getAvailablePermissions()
            },
            async getGroupPermissions() {
                try {
                    const response = await axios.get(config["API_URL"] + '/groups/' + this.groupId, {headers: this.authStore.authHeader()});
                    let group = response.data;
                    this.groupPermissions = group.permissions
                } catch (error) {
                    console.error("Error getting group with id ", this.groupId, ": ", error)
                }
            },
            async getAllPermissions() {
                try {
                    const response = await axios.get(config["API_URL"] + '/permissions', {headers: this.authStore.authHeader()});
                    this.allPermissions = response.data;
                } catch (error) {
                    console.error("Error fetching permissions:", error);
                }
            },
            getAvailablePermissions () {
                this.availablePermissions = this.allPermissions.filter(item1 => 
                    !this.groupPermissions.some(item2 => item2.id === item1.id)
                );
            },
            async addPermissions() {
                for (let i = 0; i < this.permissionIds.length; i++) {
                    let id = this.permissionIds[i]
                    try {
                        await axios.post(config["API_URL"] + '/groups/permission/' + this.groupId + '/' + id,{}, {headers: this.authStore.authHeader()});
                    } catch (error) {
                        console.error("Error adding permission with id " + id + " to group with id " + this.groupId + ": ", error);
                    }
                }
                this.refresh()
            },
            addPermission(id) {
                this.isChecked[id] = true
                this.permissionIds.push(id);
            },
            removePermission(id) {
                this.isChecked[id] = false
                this.permissionIds = this.permissionIds.filter(permissionId => permissionId !== id);
            }
        }
    }
</script>