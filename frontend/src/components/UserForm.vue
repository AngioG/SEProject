<template>
  <div class="pa-5">
    <h2>Add New User</h2>
        <v-form ref="form" @submit.prevent="addUser" class="mt-2">
            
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
                :rules="[rules.required, rules.passwordValid]"
            ></v-text-field>

            <v-text-field
                v-model="user.repeatPassword"
                label="Enter password again"
                type="password"
                :rules="[rules.required, rules.passwordMatch]"
            ></v-text-field>
          <div class="d-flex justify-space-between">
            <v-btn color="secondary" :to="'/admin/users'">
              back
            </v-btn>
            <v-spacer></v-spacer>
            <v-btn type="submit" color="success" class="mt-3">Add User</v-btn>

          </div>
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
      </div>
</template>
  
<script>
import axios from "axios";
import config from "@/../config";
import {useAuthStore} from "@/stores/AuthStore";
import {ref} from "vue";
import {PermissionStore} from "@/stores/PermissionStore.js";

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
        createAdmin: false,
        message: null,
        alertType: "success",
        rules: {
          required: (value) => (!!value || value === 0) || "This field is required",
          email: (value) => /.+@.+\..+/.test(value) || "Enter a valid email address",
          integer: (value) => Number.isInteger(Number(value)) || "The coin balance must be an integer",
          passwordMatch: (value) => value === this.user.password || "Passwords must match",
          passwordValid: (value) => this.validPassword(value) || "Passwords must be between 8 and 14 characters long, contain at least one uppercase letter, one lowercase letter and a digit"
        },
        authStore: null,
        permissionStore: null,
      };
    },
    created() {
      this.createAdmin = ref(false);
      this.authStore = useAuthStore();
      this.permissionStore = PermissionStore()
      this.permissionStore.isAllowed("manage_users")
    },
    methods: {
      async addUser() {
        if(this.user.firstName === "Admin"){
          this.createAdmin = true;
          return;
        }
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