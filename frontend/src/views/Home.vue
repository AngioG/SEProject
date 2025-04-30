<template>
  <div class="pa-5 text-center">
    <h2>Links to our other websites</h2>
    <v-row>
      <v-col v-for="website in websites" :key="website.id" cols="12" md="4">
        <v-card
            :href="website.link"
            target="_blank"
            rel="noopener noreferrer"
            :title="website.name"
            :text="website.description"
            hover
        >
        </v-card>
      </v-col>
    </v-row>
  </div>
  <v-alert
      v-if="authStore.isLoggedIn && !permissionStore.hasPermission('email_verified')"
      color="error"
      icon="error"
      title="Verify your email address!"
      text="You have to verify your email address to use the features of this website. Check your inbox or click here to get another link."
      @click="sendVerificationEmail"
  ></v-alert>
</template>

<script lang="ts" setup>
import {onMounted, ref} from 'vue';
import {PermissionStore} from "@/stores/PermissionStore";
import {useAuthStore} from "@/stores/AuthStore";
import {Website} from "@/models/Website";
import {Id} from "@/models/User";
import axios from "axios";
import config from "../../config";

const authStore = useAuthStore()
const permissionStore = PermissionStore()

const websites = ref<Website[]>([])

async function sendVerificationEmail() {
  const payload = new Id(permissionStore.UserID)
  await axios.post(config["API_URL"] + '/auth/newVerificationEmail', payload);
}

async function getWebsites() {
  try {
    const res = await axios.get(config["API_URL"] + '/websites');
    websites.value = res.data
  } catch (error) {
    console.error("Error getting websites: " + error);
  }
}

onMounted(() => {
  getWebsites();
});
</script>
