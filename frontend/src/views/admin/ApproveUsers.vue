<template>
  <v-toolbar color="primary">
    <v-icon icon="mdi-account-plus" style="margin-left:2%"></v-icon>
    <v-toolbar-title>Approve users</v-toolbar-title>
  </v-toolbar>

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
      <th class="text-left">Approve</th>
      <th class="text-left">Delete account</th>
    </tr>
    </thead>
    <tbody>
    <tr v-for="user in pending">
      <td>{{ user.firstName }}</td>
      <td>{{ user.lastName }}</td>
      <td>{{ user.email }}</td>
      <td>
        <v-btn icon="mdi-plus" size="small" rounded="sm" @click="approve(user.id)" color="green"></v-btn>
      </td>
      <td>
        <v-btn icon="mdi-cancel" size="small" rounded="sm" @click="remove(user.id)" color="red"></v-btn>
      </td>
    </tr>
    </tbody>
  </v-table>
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