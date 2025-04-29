<template>
  <v-container class="pa-4" style="max-width: 700px">
    <v-toolbar color="secondary" class="mb-4">
      <v-icon icon="mdi-lock" class="ml-2"></v-icon>
      <v-toolbar-title>GDPR CONSENT</v-toolbar-title>
    </v-toolbar>

    <p class="mb-4">
      To continue using ImagineFrame, you must read and accept our privacy policy.
      We collect and process personal data (such as email, name, purchase history) in accordance with GDPR regulations.
      You have the right to access, modify or delete your data at any time.
    </p>

    <v-checkbox
        v-model="accepted"
        color="secondary"
    >
      <template #label>
        I have read and accept the&nbsp;
        <a href="/privacy-policy" target="_blank" style="color: #1976d2; text-decoration: underline;">
          privacy policy
        </a>.
      </template>
    </v-checkbox>

    <v-alert
        v-if="showError"
        type="error"
        variant="tonal"
        border="start"
        closable
        title="You must accept the privacy policy to continue."
        class="mt-4"
    />

    <v-btn
        color="secondary"
        class="mt-4"
        style="width: 100%"
        :disabled="!accepted"
        @click="acceptGdpr"
    >
      <v-icon icon="mdi-check" class="mr-2"></v-icon>
      Accept and Continue
    </v-btn>
  </v-container>
</template>

<script setup lang="ts">
import { ref } from "vue";
import axios from "axios";
import router from "@/router";
import config from "@/../config";
import { useAuthStore } from "@/stores/AuthStore";

const accepted = ref(false);
const showError = ref(false);
const authStore = useAuthStore();

const acceptGdpr = async () => {
  if (!accepted.value) {
    showError.value = true;
    return;
  }

  try {
    await axios.put(
        config.API_URL + "/users/accept-gdpr",
        {},
        { headers: authStore.authHeader() }
    );

    await authStore.load_user();
    console.log("GDPR accepted, redirecting...");
    router.push("/").then(() => window.location.reload());
  } catch (error) {
    console.error("Error while accepting GDPR:", error);
    showError.value = true;
  }
};
</script>