<template>
  <v-toolbar color="primary">
    <v-icon icon="mdi-pencil" style="margin-left:2%"></v-icon>
    <v-toolbar-title>EDIT YOUR PROFILE</v-toolbar-title>
  </v-toolbar>

  <!-- Error Alert -->
  <v-alert
      v-if="showError"
      v-model="showError"
      color="error"
      variant="tonal"
      border="start"
      closable
      close-label="Close Alert"
      title="Error"
  >
    {{ errorMessage }}
  </v-alert>

  <!-- Success Alert -->
  <v-alert
      v-if="showSuccess"
      v-model="showSuccess"
      color="success"
      variant="tonal"
      border="start"
      closable
      close-label="Close Alert"
      title="Success"
  >
    {{ successMessage }}
  </v-alert>

  <!-- Profile Navigation -->
  <v-row>
    <v-col
        class="v-col-auto"
        style="max-width: 300px; max-height: 300px; margin-right: 5%; margin-top:3%; margin-bottom:3%;"
    >
      <v-row style="margin-left:3%; margin-bottom:3%; margin-right:3%">
        <v-col>
          <v-btn style="width: 100%" color="primary" href="/profile">
            <v-icon icon="mdi-account" style="margin-right: 5%"></v-icon>
            Profile
          </v-btn>
        </v-col>
        <v-col>
          <v-btn style="width: 100%" color="primary" href="/profile/password">
            <v-icon icon="mdi-lock" style="margin-right: 5%"></v-icon>
            Change Password
          </v-btn>
        </v-col>
      </v-row>
    </v-col>

    <!-- Profile Content -->
    <v-col class="v-col-auto" style="min-width: 60%">
      <!-- Loading Spinner -->
      <v-skeleton-loader
          v-if="isLoading"
          type="list-item-two-line-avatar"
          class="mb-3"
      ></v-skeleton-loader>

      <!-- Content injected by RouterView -->
      <RouterView />
    </v-col>
  </v-row>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import axios from "axios";
import config from "../../../../config.js";
import { useAuthStore } from "@/stores/AuthStore";

const authStore = useAuthStore();

// Loading and error states
const isLoading = ref(true);
const showError = ref(false);
const errorMessage = ref("");
const showSuccess = ref(false);
const successMessage = ref("");

// Function to fetch user profile or handle profile change requests
async function fetchProfile() {
  try {
    isLoading.value = true;
    // Replace with the actual API request for fetching profile data
    const response = await axios.get(config["API_URL"] + "/users/profile", {
      headers: authStore.authHeader(),
    });
    // Assume success, if response data is returned
    successMessage.value = "Profile fetched successfully!";
    showSuccess.value = true;
  } catch (error) {
    showError.value = true;
    errorMessage.value = error.response ? error.response.data.message : "An error occurred";
  } finally {
    isLoading.value = false;
  }
}

// Fetch profile data on component mount
onMounted(() => {
  fetchProfile();
});
</script>

<style scoped>
/* Add any scoped styles here */
</style>
