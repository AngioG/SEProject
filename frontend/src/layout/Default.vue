<template>
  <v-app id="inspire">
    <v-app-bar>
      <div>
        <v-img contain
               width="150"
               max-height="50"
               :src='config["API_URL"]+"/image/imaginelab_logo.png"'/>
      </div>

      <v-spacer></v-spacer>
      <v-btn style="height: inherit" to="/">
        HOME
      </v-btn>
      <v-btn style="height: inherit" to="/products" v-if="permissionStore.hasPermission('see_products')">
        PRODUCTS
      </v-btn>
      <v-btn style="height: inherit" href="/projects" v-if="permissionStore.hasPermission('see_projects')">
        PROJECTS
      </v-btn>
      <v-btn style="height: inherit" href="/events" v-if="permissionStore.hasPermission('see_events')">
        EVENTS
      </v-btn>
      <v-btn style="height: inherit" to="/admin" v-if="permissionStore.isAdmin()">
        ADMIN
      </v-btn>
      <div>
        <v-fab
            v-if="authStore.isLoggedIn"
            class="mx-4"
            variant="tonal"
            size="40"
            @click="user=true"
            :key="'absolute'"
            :location="'right center'"
            icon
        >
          <v-icon>mdi-account-circle</v-icon>
          <v-speed-dial v-model="user" :location="'bottom'"
                        activator="parent">
            <v-card key="1" class="d-flex flex-column mt-4 pa-2">
              <v-btn prepend-icon="mdi-account" to="/profile" class="mb-2">Profile</v-btn>
              <v-btn prepend-icon="mdi-lock" to="/profile/password" class="mb-2">Change Password</v-btn>
              <v-btn prepend-icon="mdi-currency-eur" to="/profile/addCoins" class="mb-2">Add ImagineCoins</v-btn>
              <v-btn color="#a22106" prepend-icon="mdi-logout" @click="authStore.logout()">Logout</v-btn>
            </v-card>
          </v-speed-dial>
        </v-fab>
      </div>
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
        <v-sheet>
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
import {ref} from "vue";
import config from "../../config";

const user = ref(false);
const authStore = useAuthStore();
const router = useRouter();

const permissionStore = PermissionStore();
</script>
