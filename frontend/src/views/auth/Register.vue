<template>
  <v-container
      fluid
      class="fill-height justify-center"
      style="margin-top: 3%"
  >
    <v-card class="elevation-12 w-50" min-width="300">
      <v-toolbar color="primary">
        <v-toolbar-title>Register</v-toolbar-title>
      </v-toolbar>
        <v-card-text>
          <v-form ref="form" @submit.prevent="register">
            <v-text-field
                v-model="user.firstName"
                label="First Name"
                :rules="[rules.required]"
            ></v-text-field>

            <v-text-field
                v-model="user.lastName"
                label="Last Name"
                :rules="[rules.required]"
            ></v-text-field>

            <v-text-field
                v-model="user.email"
                label="Email"
                type="email"
                :rules="[rules.required, rules.email]"
            ></v-text-field>

            <v-text-field
                v-model="user.password"
                label="Password"
                type="password"
                :rules="[rules.required, rules.passwordValid]"
            ></v-text-field>

            <v-text-field
                v-model="user.repeatPassword"
                label="Enter password again"
                type="password"
                :rules="[rules.required, rules.passwordMatch]"
            ></v-text-field>
          </v-form>

          <v-alert
              v-model="createAdmin"
              border="start"
              variant="tonal"
              closable
              close-label="Close Alert"
              color="error"
              title="You cannot use this name"
          ></v-alert>

          <v-alert v-if="message" :type="alertType" class="mt-3">
            {{ message }}
          </v-alert>
        </v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn  color="primary"
                class="mt-3"
                @click="register">
          Register</v-btn>
      </v-card-actions>
    </v-card>
  </v-container>
</template>

<script>
import axios from "axios";
import config from "@/../config";
import {useAuthStore} from "@/stores/AuthStore";
import {ref} from "vue";
import router from "@/router/index.js";
import {UserCredentials} from "@/models/Login.js";

export default {
  data() {
    return {
      user: {
        firstName: "",
        lastName: "",
        email: "",
        imagineCoinBalance: 0,
        password: "",
        repeatPassword: "",
      },
      createAdmin: false,
      message: null,
      alertType: "success",
      rules: {
        required: (value) => (!!value || value === 0) || "This field is required",
        email: (value) => /^[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,6}$/.test(value.toUpperCase()) || "Enter a valid email address",
        passwordMatch: (value) => value === this.user.password || "Passwords must match",
        passwordValid: (value) => this.validPassword(value) || "Passwords must be between 8 and 14 characters long, contain at least one uppercase letter, one lowercase letter and a digit"
      },
      authStore: null,
    };
  },
  created() {
    this.createAdmin = ref(false);
    this.authStore = useAuthStore();
  },
  methods: {
    async register() {
      if(!this.rules.required(this.user.name))
        return;
      if(!this.rules.required(this.user.lastName))
        return;
      if(!this.rules.required(this.user.email) || !this.rules.email(this.user.email))
        return;
      if(!this.rules.required(this.user.password) || !this.rules.passwordValid(this.user.password))
        return;
      if(!this.rules.passwordMatch(this.user.repeatPassword))
        return;


      if(this.user.firstName === "Admin"){
        this.createAdmin = true;
        return;
      }
      try {
        await axios.put(config["API_URL"] + '/auth/register', this.user, {headers: this.authStore.authHeader()});
        this.message = "The registration was successful. Check your inbox and verify your email!";
        this.alertType = "success";
        new Promise(resolve => setTimeout(resolve, 3000));
        const loginCredentials = new UserCredentials(this.user.email, this.user.password);
        await this.authStore.login(loginCredentials)
        await router.push('/')

      } catch (error) {
        this.message = "Failed to create your account. Please try again.";
        this.alertType = "error";
      }
    },
    validPassword(password) {
      if(password.length < 8)
        return  false;
      if(password.length > 14)
        return false;

      password = password.split("");
      if(!password.some((c) => c === c.toLowerCase()))
        return  false;
      if(!password.some((c) => c === c.toUpperCase()))
        return false;
      if(!password.some((c) =>c >= '0' && c <= '9'))
        return false;

      return true;
    },
  },
};
</script>