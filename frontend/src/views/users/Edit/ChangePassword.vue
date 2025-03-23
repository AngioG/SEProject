<template>
  <v-toolbar color="secondary" style="margin-top:3%; margin-bottom:3%">
    <v-icon icon="mdi-lock-reset" style="margin-left:2%"></v-icon>
    <v-toolbar-title>CHANGE PASSWORD</v-toolbar-title>
  </v-toolbar>

  <!-- Current Password Field -->
  Current Password:
  <v-text-field
      :append-icon="showPasswordCurrent ? 'mdi-eye' : 'mdi-eye-off'"
      prepend-icon="mdi-lock"
      label="Insert your current password"
      :type="showPasswordCurrent ? 'text' : 'password'"
      v-model="passwordCurrent"
      @click:append="showPasswordCurrent = !showPasswordCurrent"
      style="margin-bottom:3%"
  ></v-text-field>

  <!-- New Password Field -->
  New Password:
  <v-text-field
      :append-icon="showPasswordNew ? 'mdi-eye' : 'mdi-eye-off'"
      prepend-icon="mdi-lock"
      label="New password"
      :type="showPasswordNew ? 'text' : 'password'"
      v-model="passwordNew"
      @click:append="showPasswordNew = !showPasswordNew"
      style="margin-bottom:3%"
  ></v-text-field>

  <!-- Confirm New Password Field -->
  Repeat New Password:
  <v-text-field
      :append-icon="showPasswordConfirm ? 'mdi-eye' : 'mdi-eye-off'"
      prepend-icon="mdi-lock"
      label="Confirm new password"
      :type="showPasswordConfirm ? 'text' : 'password'"
      v-model="passwordConfirm"
      @click:append="showPasswordConfirm = !showPasswordConfirm"
  ></v-text-field>

  <!-- Error Alerts -->
  <v-alert
      v-model="differentPasswords"
      variant="tonal"
      border="start"
      closable
      close-label="Close Alert"
      color="error"
      title="Error: passwords don't match"
  ></v-alert>

  <v-alert
      v-model="wrongPassword"
      variant="tonal"
      border="start"
      closable
      close-label="Close Alert"
      color="error"
      title="Error: current password not correct"
  ></v-alert>

  <!-- Change Password Button -->
  <v-btn
      color="secondary"
      style="margin-top:3%; width: 100%"
      @click="changePassword"
      :loading="isLoading"
  >
    <v-icon icon="mdi-lock-reset" style="margin-right: 5%"></v-icon>
    Change Password
  </v-btn>

  <!-- Success Alert (Optional) -->
  <v-alert
      v-if="showSuccess"
      v-model="showSuccess"
      variant="tonal"
      border="start"
      closable
      close-label="Close Alert"
      color="success"
      title="Password changed successfully"
  ></v-alert>

</template>

<script setup>
import { ref } from "vue";
import axios from "axios";
import config from "../../../../config.js";
import router from "@/router/index.js";
import { Passwords } from "@/models/User.js";
import { useAuthStore } from "@/stores/AuthStore";

const authStore = useAuthStore();

const passwordCurrent = ref("");
const showPasswordCurrent = ref(false);
const passwordNew = ref("");
const showPasswordNew = ref(false);
const passwordConfirm = ref("");
const showPasswordConfirm = ref(false);

const differentPasswords = ref(false);
const wrongPassword = ref(false);
const showSuccess = ref(false);
const isLoading = ref(false);

function changePassword() {
  // Reset error states
  differentPasswords.value = false;
  wrongPassword.value = false;
  showSuccess.value = false;

  // Validate passwords match
  if (passwordConfirm.value !== passwordNew.value) {
    differentPasswords.value = true;
    return;
  }

  // Prepare request body
  const body = new Passwords(passwordCurrent.value, passwordNew.value, passwordConfirm.value);

  // Start loading state
  isLoading.value = true;

  // Send the request to change the password
  axios.post(config["API_URL"] + "/users/changePassword", body, { headers: authStore.authHeader() })
      .then(() => {
        // Successfully changed password
        showSuccess.value = true;
        setTimeout(() => {
          router.push("/login");
        }, 1500);
      })
      .catch((error) => {
        // Handle errors (e.g., incorrect current password)
        wrongPassword.value = true;
        console.error(error);
      })
      .finally(() => {
        // Stop loading state
        isLoading.value = false;
      });
}
</script>
