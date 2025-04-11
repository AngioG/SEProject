<template>
  <v-toolbar color="primary" >
    <v-icon icon="mdi-pencil" style="margin-left:2%"></v-icon>
    <v-toolbar-title>EDIT YOUR PROFILE</v-toolbar-title>
  </v-toolbar>
  <v-row>
    <v-col class="v-col-auto" style="max-width: 300px; max-height: 300px;margin-right: 5%;
                                  margin-top:3%; margin-bottom:3%;">
      <v-row style="margin-left:3%; margin-bottom:3%; margin-right:3%">
        <v-col>
          <v-btn style="width: 100%"
                 color="primary"
                 href="/profile">
            <v-icon icon="mdi-account" style="margin-right: 5%"></v-icon>
            Profile
          </v-btn>
    </v-col>
        <v-col>
          <v-btn style="width: 100%"
                 color="primary"
                 href="/profile/password">
            <v-icon icon="mdi-lock" style="margin-right: 5%"></v-icon>
            Change Password
          </v-btn>
        </v-col>
        <v-col>
          <v-btn style="width: 100%"
                 color="primary"
                 href="/profile/addCoins"
                 v-if="permissionStore.hasPermission('add_money_paypal')">
            <v-icon icon="mdi-currency-eur" style="margin-right: 5%"></v-icon>
            Add Imaginecoins
          </v-btn>
        </v-col>
        </v-row>
    </v-col>
    <v-col class="v-col-auto" style="min-width: 60%">


      <RouterView/>
    </v-col>
    </v-row>
</template>

<style scoped>

</style>
<script setup lang="ts">
import {PermissionStore} from "@/stores/PermissionStore";

const permissionStore = PermissionStore()

</script>