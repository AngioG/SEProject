<template>
  <div class="pa-5 text-center">
    <h2>Home</h2>
    <p>This is our homepage of our tutorial application</p>
  </div>
  <v-alert
      v-if="authStore.isLoggedIn && !permissionStore.hasPermission('email_verified')"
      color="error"
      icon="error"
      title="Verify you email address!"
      text="You have to verify you email address to use the features of this website. Check your inbox or click here to get another link."
      @click="sendVerificationEmail"
  ></v-alert>
</template>

<script lang="ts" setup>

import {PermissionStore} from "@/stores/PermissionStore";
import {useAuthStore} from "@/stores/AuthStore";
import axios from "axios";
import config from "../../config";
import {Id} from "@/models/User";

const authStore = useAuthStore()
const permissionStore = PermissionStore()

async function sendVerificationEmail() {
  const payload = new Id(permissionStore.UserID)
  await axios.post(config["API_URL"] + '/auth/newVerificationEmail', payload);


}
</script>
