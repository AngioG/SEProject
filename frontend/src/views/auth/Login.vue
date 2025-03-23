<template>
  <v-container
      fluid
      class="fill-height justify-center"
      style="margin-top: 10%"
  >
    <v-card class="elevation-12 w-50" min-width="300">
      <v-toolbar color="primary">
        <v-toolbar-title>Login</v-toolbar-title>
      </v-toolbar>
      <v-card-text>
        <v-form>
          <v-text-field
              prepend-icon="mdi-account"
              name="email"
              label="Email"
              type="email"
              v-model="email"
              :disabled="isLoading"
          ></v-text-field>

          <v-text-field
              id="password"
              :append-icon="showPassword ? 'mdi-eye' : 'mdi-eye-off'"
              prepend-icon="mdi-lock"
              name="password"
              label="Password"
              :type="showPassword ? 'text' : 'password'"
              v-model="password"
              @click:append="showPassword = !showPassword"
              :disabled="isLoading"
          ></v-text-field>
        </v-form>

        <!-- Error Alert -->
        <v-alert
            v-if="showError"
            v-model="showError"
            variant="tonal"
            border="start"
            closable
            close-label="Close Alert"
            color="error"
            title="Something went wrong: wrong email or password"
        ></v-alert>

        <!-- Success Alert -->
        <v-alert
            v-if="showSuccess"
            v-model="showSuccess"
            variant="tonal"
            border="start"
            closable
            close-label="Close Alert"
            color="success"
            title="Success: Logged in successfully"
        >
          Redirecting...
        </v-alert>
      </v-card-text>

      <v-card-actions>
        <v-spacer></v-spacer>

        <!-- Login Button -->
        <v-btn
            color="primary"
            @click="login"
            :disabled="isLoading"
        >
          <v-icon v-if="isLoading" spin>mdi-loading</v-icon> Login
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-container>
</template>

<script lang="ts" setup>
import { ref } from "vue";
import { useAuthStore } from "@/stores/AuthStore";
import { UserCredentials } from "@/models/Login";
import { useRouter } from "vue-router";

// Reactive state variables
const email = ref<string>("");
const password = ref<string>("");
const showPassword = ref<boolean>(false);
const showError = ref<boolean>(false);
const showSuccess = ref<boolean>(false);
const isLoading = ref<boolean>(false);
const router = useRouter();
const authStore = useAuthStore();

// Login function
function login() {
  // Prevent login if already loading
  if (isLoading.value) return;

  const loginCredentials = new UserCredentials(email.value, password.value);
  isLoading.value = true; // Set loading state to true

  authStore
      .login(loginCredentials)
      .then(() => {
        console.log("Login success");
        showSuccess.value = true;
        setTimeout(() => {
          router.push("/");
        }, 1000); // Redirect after a short delay
      })
      .catch(() => {
        console.log("Login error");
        showError.value = true;
      })
      .finally(() => {
        isLoading.value = false; // Reset loading state
      });
}
</script>

<style scoped>
/* Scoped styles for the login form */
</style>
