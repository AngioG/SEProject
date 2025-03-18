<template>
    <v-container>
      <v-card class="pa-4" elevation="4">
        <v-card-title>Add New User</v-card-title>
  
        <v-form ref="form" @submit.prevent="addUser">
            <v-btn color="primary" :to="'/admin/users'">
            back
            </v-btn>
            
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
                v-model="user.imagineCoinBalance"
                label="Imaginecoin start balance"
                type="number"
                :rules="[rules.required, rules.integer]"
            ></v-text-field>

            <v-text-field
                v-model="user.password"
                label="Password"
                type="password"
                :rules="[rules.required]"
            ></v-text-field>

            <v-text-field
                v-model="user.repeatPassword"
                label="Enter password again"
                type="password"
                :rules="[rules.required, rules.passwordMatch]"
            ></v-text-field>            
            <v-btn type="submit" color="primary" class="mt-3">Add User</v-btn>
        </v-form>
  
        <v-alert v-if="message" :type="alertType" class="mt-3">
          {{ message }}
        </v-alert>
      </v-card>
    </v-container>
</template>
  
<script>
  import axios from "axios";
  import config from "@/../config";
  import {useAuthStore} from "@/stores/AuthStore";
  
  export default {
    data() {
      return {
        user: {
          firstName: "",
          lastName: "",
          email: "",
          imagineCoinBalance: null,
          password: "",
          repeatPassword: "",
        },
        message: null,
        alertType: "success",
        rules: {
          required: (value) => !!value || "This field is required",
          email: (value) => /.+@.+\..+/.test(value) || "Enter a valid email address",
          integer: (value) => Number.isInteger(Number(value)) || "The coin balance must be an integer",
          passwordMatch: (value) => value === this.user.password || "Passwords must match"
        },
        authStore: null,
      };
    },
    created() {
      this.authStore = useAuthStore();
    },
    methods: {
      async addUser() {
        try {
            await axios.put(config["API_URL"] + '/users/new', this.user, {headers: this.authStore.authHeader()});
            this.message = "User added successfully!";
            this.alertType = "success";
            
            // Reset form
            this.user = {
                firstName: "",
                lastName: "",
                email: "",
                imagineCoinBalance: null,
                password: "",
                repeatPassword: ""
            };
            this.$refs.form.resetValidation();
        } catch (error) {
            this.message = "Failed to add user. Please try again.";
            this.alertType = "error";
        }
      },
    },
  };
</script>