<template>
  <v-row style="margin-top:3%;">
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

    <!-- Name Field -->
    <v-col class="v-col-auto" style="margin-top:3%">
      NAME:
    </v-col>
    <v-col>
      <v-text-field
          v-model="currentUser.firstName"
          label="Name"
          :disabled="isLoading"
      ></v-text-field>
    </v-col>

    <!-- Surname Field -->
    <v-row style="margin-top:3%">
      <v-col class="v-col-auto" style="margin-top:3%">
        SURNAME:
      </v-col>
      <v-col>
        <v-text-field
            v-model="currentUser.lastName"
            label="Surname"
            :disabled="isLoading"
        ></v-text-field>
      </v-col>
    </v-row>

    <!-- Email Field -->
    <v-row style="margin-top:3%">
      <v-col class="v-col-auto" style="margin-top:3%">
        EMAIL:
      </v-col>
      <v-col>
        <v-text-field disabled>{{ currentUser.email }}</v-text-field>
        Ask an administrator to change your email address.
      </v-col>
    </v-row>

    <!-- Imagine Coin Balance Field -->
    <v-row style="margin-top:3%">
      <v-col class="v-col-auto" style="margin-top:3%; margin-left:3%;">
        <v-icon icon="mdi-currency-eur"></v-icon>
      </v-col>
      <v-col>
        <v-text-field disabled>{{ currentUser.imagineCoinBalance }}</v-text-field>
      </v-col>
      <v-spacer></v-spacer>
      <v-col>
        <v-btn
            size="x-large"
            color="primary"
            @click="edit"
            :disabled="isLoading"
        >
          <v-icon icon="mdi-pencil" style="margin-right: 5%"></v-icon>
          Edit
        </v-btn>
      </v-col>
    </v-row>
  </v-row>

  <!-- Loading Spinner -->
  <v-skeleton-loader
      v-if="isLoading"
      type="list-item-two-line-avatar"
      class="mb-3"
  ></v-skeleton-loader>
</template>

<script setup>
import axios from "axios";
import config from "@/../config";
import { ref } from "vue";
import { useAuthStore } from "@/stores/AuthStore";
import router from "@/router";
import { useRoute } from "vue-router";
import { User } from "@/models/User.js";

// Reactive states
const route = useRoute();
let currentUser = ref(new User(0, "", "", "", 0));
const authStore = useAuthStore();
const isLoading = ref(true);
const showError = ref(false);
const errorMessage = ref("");
const showSuccess = ref(false);
const successMessage = ref("");

// Fetch current user data
async function initData() {
  try {
    const res = await axios.get(config["API_URL"] + "/users/current", {
      headers: authStore.authHeader(),
    });
    if (res && res.data && res.status === 200) {
      currentUser.value = res.data;
    }
  } catch (err) {
    console.log(err);
    authStore.logout();
    router.push("/login");
  } finally {
    isLoading.value = false;
  }
}

// Update current user data
function edit() {
  if (isLoading.value) return; // Prevent clicking while loading
  isLoading.value = true;

  axios
      .post(config["API_URL"] + "/users/current", currentUser.value, {
        headers: authStore.authHeader(),
      })
      .then(() => {
        successMessage.value = "Profile updated successfully!";
        showSuccess.value = true;

        // Redirect after a short delay
        setTimeout(() => {
          router.push("/");
        }, 1000);
      })
      .catch((error) => {
        console.log(error);
        showError.value = true;
        errorMessage.value =
            error.response?.data?.message || "An error occurred while updating your profile.";
        authStore.logout();
        router.push("/login");
      })
      .finally(() => {
        isLoading.value = false;
      });
}

// Initialize data when component is mounted
initData();
</script>

<style scoped>
/* Add any scoped styles here */
</style>
