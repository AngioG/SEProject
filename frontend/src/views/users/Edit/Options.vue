<template>
  <v-card elevation="4" class="pa-4">
    <v-toolbar flat color="primary" dark class="rounded mb-4">
      <v-icon icon="mdi-pencil" style="margin-left:2%"></v-icon>
      <v-toolbar-title>EDIT YOUR PROFILE</v-toolbar-title>
    </v-toolbar>
  <div class="d-flex">
    <div class="d-flex flex-column mt-4 mr-4">
      <v-btn class="mb-2"
             color="primary"
             :disabled="route.name=='Profile'"
             to="/profile">
        <v-icon icon="mdi-account" style="margin-right: 5%"></v-icon>
        Profile
      </v-btn>
      <v-btn class="mb-2"
             color="primary"
             :disabled="route.name=='ChangePassword'"
             to="/profile/password">
        <v-icon icon="mdi-lock" style="margin-right: 5%"></v-icon>
        Change Password
      </v-btn>
      <v-btn class="mb-2"
             color="primary"
             to="/profile/addCoins"
             :disabled="route.name=='add imaginecoins'"
             v-if="permissionStore.hasPermission('add_money_paypal')">
        <v-icon icon="mdi-currency-eur" style="margin-right: 5%"></v-icon>
        Add Imaginecoins
      </v-btn>
      <v-btn class="mb-2"
             color="primary"
             href="/profile/purchaseHistory">
        <v-icon icon="mdi-currency-eur" style="margin-right: 5%"></v-icon>
        Purchase History
      </v-btn>
    </div>
    <div class="flex-fill"><RouterView/></div>
  </div>
  </v-card>
</template>

<style scoped>

</style>
<script setup lang="ts">
import {PermissionStore} from "@/stores/PermissionStore";
import {useRoute} from "vue-router";

const route = useRoute();
console.log(route.name);
const permissionStore = PermissionStore()

</script>