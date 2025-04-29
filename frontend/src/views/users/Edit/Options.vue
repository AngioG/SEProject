<template>
  <v-toolbar color="primary" >
    <v-icon icon="mdi-pencil" style="margin-left:2%"></v-icon>
    <v-toolbar-title>EDIT YOUR PROFILE</v-toolbar-title>
  </v-toolbar>
  <div class="d-flex">
    <div class="d-flex flex-column mt-4 mr-4">
      <v-btn class="mb-2"
             color="primary"
             href="/profile">
        <v-icon icon="mdi-account" style="margin-right: 5%"></v-icon>
        Profile
      </v-btn>
      <v-btn class="mb-2"
             color="primary"
             href="/profile/password">
        <v-icon icon="mdi-lock" style="margin-right: 5%"></v-icon>
        Change Password
      </v-btn>
      <v-btn class="mb-2"
             color="primary"
             href="/profile/addCoins"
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
</template>

<style scoped>

</style>
<script setup lang="ts">
import {PermissionStore} from "@/stores/PermissionStore";

const permissionStore = PermissionStore()

</script>