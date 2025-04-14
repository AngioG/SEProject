<template>
  <v-toolbar color="primary">
    <v-icon icon="mdi-cart-outline" style="margin-left:2%"></v-icon>
    <v-toolbar-title>Edit Shopping lists</v-toolbar-title>
    <v-spacer></v-spacer>
    <v-btn
        class="mr-4" color="white"
        variant="outlined"
        @click="router.push('/admin')">
      Back
    </v-btn>
  </v-toolbar>
  <v-sheet elevation="1"  class="pl-3 mb-4 ml-2 mr-2 ">
    <v-switch
        v-model="showEmpty"
        hide-details
        color="primary"
        @click="hide"
        :label="'Show empty carts'"
    ></v-switch>
  </v-sheet>

  <v-table density="comfortable" height="50%">
    <thead>
    <tr>
      <th class="text-left">
        Name
      </th>
      <th class="text-left">
        Surname
      </th>
      <th class="Items">
        Number of Items
      </th>
      <th class="Items">
        Edit
      </th>
    </tr>
    </thead>
    <tbody>
    <tr
        v-for="user in shownUsers"
    >
      <td>{{ user.firstName }}</td>
      <td>{{ user.lastName }}</td>
      <td>{{user.items}}</td>
      <td>
        <v-btn size="small" :to="'shoppingList/' + user.id">
          <v-icon icon="mdi-pencil"></v-icon>
        </v-btn>
      </td>
    </tr>
    </tbody>
  </v-table>
</template>

<script setup>

import {PermissionStore} from "@/stores/PermissionStore.js";
import {ref} from "vue";
import axios from "axios";
import {useAuthStore} from "@/stores/AuthStore.js";
import config from "../../../../config.js";
import router from "@/router/index.js";

const authStore = useAuthStore()
const permissionStore = PermissionStore()
permissionStore.isAllowed("manage_shopping_list")

const users = ref([])
const shownUsers = ref([])
const showEmpty = ref(false);

async function init()
{
  await axios.get(config["API_URL"] + '/shopping-list', {headers: authStore.authHeader()})
      .then(res => {
        users.value = res.data;
        shownUsers.value = res.data
      })
}
init()

function hide()
{
  shownUsers.value = users.value;
  if(!showEmpty.value)
    shownUsers.value = shownUsers.value.filter((user) => user.items > 0);
}
</script>
