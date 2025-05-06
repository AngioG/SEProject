<template>
  <v-card elevation="4" class="pa-4">
    <v-toolbar flat color="primary" dark class="rounded mb-4">
      <v-icon icon="mdi-account-plus" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Approve users</v-toolbar-title>
    </v-toolbar>

    <div class="mb-2">
      <v-btn
          style="height: inherit"
          :to="'/admin'"
          color="secondary"
          class="mr-2 py-1">
        <v-icon icon="mdi-arrow-left"></v-icon>
      </v-btn>
    </div>

  <v-alert
      style="margin-top: 5%; margin-left: 10%; margin-right: 10%;"
      v-if="pending.length === 0"
      color="success"
      icon="success"
      title="No pending users"
      text="Every registered users has already been approved."
  ></v-alert>

  <v-table density="comfortable" v-else>
    <thead>
    <tr>
      <th class="text-left">First Name</th>
      <th class="text-left">Last Name</th>
      <th class="text-left">Email</th>
      <th class="text-right">Approve / Deny</th>
    </tr>
    </thead>
    <tbody>
    <tr v-for="user in pending">
      <td>{{ user.firstName }}</td>
      <td>{{ user.lastName }}</td>
      <td>{{ user.email }}</td>
      <td class="text-right">
        <v-btn size="small" rounded="sm" @click="approve(user.id)" color="green" class="mr-4">
          <v-icon icon="mdi-plus"></v-icon>
        </v-btn>
        <v-btn size="small" rounded="sm" @click="remove(user.id)" color="red">
          <v-icon icon="mdi-cancel"></v-icon>
        </v-btn>
      </td>
    </tr>
    </tbody>
  </v-table>
  </v-card>
</template>

<script setup>


import {PermissionStore} from "@/stores/PermissionStore.js";
import {ref} from "vue";
import axios from "axios";
import config from "../../../config.js";
import {useAuthStore} from "@/stores/AuthStore.js";

const authStore = useAuthStore()
const permissionStore = PermissionStore()
permissionStore.isAllowed("manage_users")

const pending = ref([])

function initializeData()
{
  axios.get(config["API_URL"] + '/users/pending', {headers: authStore.authHeader()})
  .then((response) => {
    if(response.data.length > 0){
      pending.value = response.data;
    }
  });
}

function approve(Id){
  axios.post(config["API_URL"] + '/users/'+Id+"/accept", "", {headers: authStore.authHeader()})
      .then((response) => {
        pending.value = pending.value.filter(user => user.id !== Id)
      }).catch(() => {
    initializeData();
  });
}

function remove(Id){
  axios.delete(config["API_URL"] + '/users/'+Id, {headers: authStore.authHeader()})
      .then((response) => {
        pending.value = pending.value.filter(user => user.id !== Id)
      }).catch(() => {
    initializeData();
  });
}
initializeData()
</script>