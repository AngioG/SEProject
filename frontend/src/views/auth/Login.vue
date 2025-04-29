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
                prepend-icon="mdi-account" name="email" label="Email"
                type="email"
                v-model="email"
            ></v-text-field>
            <v-text-field
                id="password"
                :append-icon="showPassword ? 'mdi-eye' : 'mdi-eye-off'"
                prepend-icon="mdi-lock"
                name="password"
                label="Password"
                @keydown.enter="login"
                :type="showPassword ? 'text' : 'password'"
                v-model="password"
                @click:append="showPassword = !showPassword"
            ></v-text-field>
          </v-form>
          <v-alert
              v-model="showError"
              variant="tonal"
              border="start"
              closable
              close-label="Close Alert"
              color="error"
              title="Something went wrong: wrong email or password"
          ></v-alert>
        </v-card-text>
        <v-card-actions>
          <v-btn color="primary" href="/forgotPassword">Reset my password</v-btn>
          <v-btn color="primary" href="/register">Register</v-btn>
          <v-spacer></v-spacer>
          <v-btn color="primary" @click="login()">Login</v-btn>
        </v-card-actions>
      </v-card>
    </v-container>
</template>

<!-- src/views/auth/Login.vue -->
<script lang="ts" setup>
import { ref } from "vue";
import { useAuthStore } from "@/stores/AuthStore";
import { UserCredentials } from "@/models/Login";
import { useRouter } from "vue-router";
import axios from "axios";
import config from "@/../config";

const email = ref<string>("");
const password = ref<string>("");
const showPassword = ref<boolean>(false);
const showError = ref<boolean>(false);

const router = useRouter();
const authStore = useAuthStore();

async function login() {
  const loginCredentials = new UserCredentials(email.value, password.value);

  try {
    await authStore.login(loginCredentials);

    const { data: user } = await axios.get(
        `${config.API_URL}/users/current`,
        { headers: authStore.authHeader() }
    );

    if (!user.gdprAccepted) {
      router.push("/gdpr");
    } else {
      router.push("/");
    }
  } catch (err) {
    console.error("login error", err);
    showError.value = true;
  }
}
</script>