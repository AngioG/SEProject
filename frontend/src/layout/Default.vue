<template>
  <v-app id="inspire">
    <v-app-bar>
      <v-btn style="height: inherit" to="/">
        <v-icon>mdi-home</v-icon>
        HOME
      </v-btn>
      <v-btn style="height: inherit" to="/products" v-if="permissionStore.hasPermission('see_products')">
        <v-icon>mdi-currency-usd</v-icon>
        PRODUCTS
      </v-btn>
      <v-btn style="height: inherit" href="/projects" v-if="permissionStore.hasPermission('see_projects')">
        <v-icon icon="mdi-application"></v-icon>
        PROJECTS
      </v-btn>
      <v-btn style="height: inherit" href="/events" v-if="permissionStore.hasPermission('see_events')">
        <v-icon icon="mdi-application"></v-icon>
        EVENTS
      </v-btn>
      <v-btn style="height: inherit" to="/admin" v-if="permissionStore.isAdmin()">
        <v-icon>mdi-wrench</v-icon>
        ADMIN
      </v-btn>
      <v-spacer></v-spacer>
      <v-avatar
          v-if="authStore.isLoggedIn"
          class="me-10 ms-4"
          color="grey-darken-1"
          size="40"
          @click="router.push('/profile')"
      >
        <v-icon>mdi-account-circle</v-icon>
      </v-avatar>
      <v-btn
          v-if="authStore.isLoggedIn"
          style="background-color: red; margin-right: 10px"
          @click="authStore.logout()"
          size="40"
      >
        <v-icon>mdi-logout</v-icon>
      </v-btn>
      <v-btn
          v-if="!authStore.isLoggedIn"
          style="height: inherit;"
          color="primary"
          to="/register"
      >
        <v-icon style="font-size: x-large">mdi-account-plus</v-icon>
        <p style="font-size: x-large">REGISTER</p>
      </v-btn>
      <v-btn
          v-if="!authStore.isLoggedIn"
          style="height: inherit;"
          color="primary"
          to="/login"
      >
        <v-icon style="font-size: x-large">mdi-account</v-icon>
        <p style="font-size: x-large">LOGIN</p>
      </v-btn>
    </v-app-bar>
    <v-main>
      <v-container>
        <v-sheet min-height="70vh" rounded="lg">
          <RouterView />
        </v-sheet>
      </v-container>
    </v-main>
  </v-app>
</template>

<script lang="ts" setup>
import {useAuthStore} from "@/stores/AuthStore";
import {useRouter} from "vue-router";
import {PermissionStore} from "@/stores/PermissionStore";

const authStore = useAuthStore();
const router = useRouter();
const permissionStore = PermissionStore();
</script>
