<template>
    <v-container>
      <v-card class="pa-4" elevation="4">
        <v-card-title>Edit User</v-card-title>
  
        <v-form ref="form" @submit.prevent="editUser">
            <v-btn color="primary" :to="'/admin/users'">
            back
            </v-btn>
            
            <v-btn color="primary" @click="togglePassword">
                <p v-if="changePassword">Keep password</p>
                <p v-else>Change password</p>
            </v-btn>

            <v-text-field
                v-model="user.firstName"
                label="First Name"
                :rules="[rules.required]"
                v-if="!editWrongUser"
            ></v-text-field>
          <v-text-field
              v-model="user.firstName"
              label="First Name"
              disabled
              v-else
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
                label="Imaginecoin balance"
                type="number"
                :rules="[rules.required, rules.integer]"
            ></v-text-field>

            <v-text-field
                v-if="changePassword"
                v-model="user.password"
                label="Password"
                type="password"
                :rules="[rules.required, rules.passwordValid]"
            ></v-text-field>

            <v-text-field
                v-if="changePassword"
                v-model="user.repeatPassword"
                label="Enter password again"
                type="password"
                :rules="[rules.required, rules.passwordMatch]"
            ></v-text-field>            
            <v-btn
                v-if="this.permissionStore.hasPermission('manage_users') && !editWrongUser"
                type="submit" color="primary"
                class="mt-3">Save changes</v-btn>
        </v-form>

        <v-alert
            v-model="editWrongUser"
            border="start"
            variant="tonal"
            closable
            close-label="Close Alert"
            color="error"
            title="You cannot modify this user"
        ></v-alert>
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
import {PermissionStore} from "@/stores/PermissionStore.js";
import {ref} from "vue";

export default {
    data() {
      return {
        userId: null,
        user: { firstName: "", lastName: "", email: "", imagineCoinBalance: 0, password: "", repeatPassword: "" },
        changePassword: false,
        message: null,
        editWrongUser: null,
        authStore: null,
        alertType: "success",
        permissionStore: null,
        rules: {
          required: (value) => (!!value || value === 0) || "This field is required",
          email: (value) => /.+@.+\..+/.test(value) || "Enter a valid email address",
          integer: (value) => Number.isInteger(Number(value)) || "The coin balance must be an integer",
          passwordMatch: (value) => value === this.user.password || "Passwords must match",
          passwordValid: (value) => this.validPassword(value) || "Passwords must be between 8 and 14 characters long, contain at least one uppercase letter, one lowercase letter and a digit",
        },
      };
    },
    created() {
      this.editWrongUser = ref(false);
      this.permissionStore = PermissionStore();
      this.permissionStore.isAllowed("manage_users");
      this.authStore = useAuthStore()
      this.userId = this.$route.params.userId.trim()
      this.getUser()
    },
    methods: {
      togglePassword() {
        this.changePassword = !this.changePassword
      },
      async getUser() {
        try {
          const response = await axios.get(config["API_URL"] + '/users/' + this.userId, {headers: this.authStore.authHeader()});
          this.user = response.data;
          if(this.user.firstName === 'Admin'){
            this.editWrongUser = true;
          }
        } catch (error) {
          console.error("Error getting user with id ", this.userId, ": ", error)
        }
      },
      async editUser() {
        if (this.changePassword) {
            this.editUserWithPw()
        } else {
            this.editUserWithoutPw()
        }
      },
      async editUserWithPw() {
        if(this.user.firstName === 'Admin'){
          this.editWrongUser.value = true;
          return;
        }
        try {
            await axios.post(config["API_URL"] + '/users/edit_with_password/' + this.userId, this.user, {headers: this.authStore.authHeader()});
            this.message = "User edited successfully!";
            this.alertType = "success";
            
            // Reset form
            this.getUser()
            this.$refs.form.resetValidation();
        } catch (error) {
            this.message = "Failed to edit user. Please try again.";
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
      async editUserWithoutPw() {
        if(this.user.firstName === 'Admin'){
          this.editWrongUser.value = true;
          return;
        }
        try {
          await axios.post(config["API_URL"] + '/users/edit_without_password/' + this.userId, this.user, {headers: this.authStore.authHeader()});
            this.message = "User edited successfully!";
            this.alertType = "success";
            
            // Reset form
            this.getUser()
            this.$refs.form.resetValidation();
        } catch (error) {
            this.message = "Failed to edit user. Please try again.";
            this.alertType = "error";
        }
      },
    },
  };
</script>