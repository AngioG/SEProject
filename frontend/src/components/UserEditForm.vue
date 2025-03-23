<template>
  <v-container>
    <v-card class="pa-4" elevation="4">
      <v-card-title>Edit User</v-card-title>

      <!-- Show error message if fetching user data failed -->
      <v-alert v-if="errorMessage" type="error" class="mt-3">
        {{ errorMessage }}
      </v-alert>

      <!-- Form -->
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
            :rules="[rules.required]"
        ></v-text-field>

        <v-text-field
            v-if="changePassword"
            v-model="user.repeatPassword"
            label="Enter password again"
            type="password"
            :rules="[rules.required, rules.passwordMatch]"
        ></v-text-field>

        <!-- Save Button -->
        <v-btn type="submit" color="primary" class="mt-3">Save changes</v-btn>
      </v-form>

      <!-- Message -->
      <v-alert v-if="message" :type="alertType" class="mt-3">
        {{ message }}
      </v-alert>
    </v-card>
  </v-container>
</template>
<script>
import axios from "axios";
import config from "@/../config";
import { useAuthStore } from "@/stores/AuthStore";

export default {
  data() {
    return {
      userId: null,
      user: {
        firstName: "",
        lastName: "",
        email: "",
        imagineCoinBalance: 0,
        password: "",
        repeatPassword: "",
      },
      changePassword: false,
      message: null,
      errorMessage: null, // For error handling
      authStore: null,
      alertType: "success",
      rules: {
        required: (value) => !!value || "This field is required",
        email: (value) => /.+@.+\..+/.test(value) || "Enter a valid email address",
        integer: (value) => Number.isInteger(Number(value)) || "The coin balance must be an integer",
        passwordMatch: (value) => value === this.user.password || "Passwords must match",
      },
    };
  },
  created() {
    this.authStore = useAuthStore();
    this.userId = this.$route.params.userId.trim();
    this.getUser();
  },
  methods: {
    togglePassword() {
      this.changePassword = !this.changePassword;
    },
    async getUser() {
      try {
        const response = await axios.get(
            config["API_URL"] + "/users/" + this.userId,
            { headers: this.authStore.authHeader() }
        );
        this.user = response.data;
      } catch (error) {
        this.errorMessage = "Error fetching user data. Please try again later.";
        console.error("Error getting user with id ", this.userId, ": ", error);
      }
    },

    // New validateForm function for additional validation
    validateForm() {
      if (!this.user.firstName || !this.user.lastName || !this.user.email) {
        this.message = "Please fill in all the required fields (First Name, Last Name and Email).";
        this.alertType = "error";
        return false;
      }
      if (this.changePassword && (!this.user.password || !this.user.repeatPassword)) {
        this.message = "Please fill in both the password fields.";
        this.alertType = "error";
        return false;
      }
      if (this.changePassword && this.user.password !== this.user.repeatPassword) {
        this.message = "Passwords must match.";
        this.alertType = "error";
        return false;
      }
      return true;
    },

    // Main editUser function that gets triggered on form submit
    async editUser() {
      // First validate the form using the new validateForm function
      if (!this.validateForm()) {
        return; // Prevent form submission if validation fails
      }

      // Proceed with saving the user if validation passes
      if (this.changePassword) {
        this.editUserWithPw();
      } else {
        this.editUserWithoutPw();
      }
    },

    async editUserWithPw() {
      try {
        await axios.post(
            config["API_URL"] + "/users/edit_with_password/" + this.userId,
            this.user,
            { headers: this.authStore.authHeader() }
        );
        this.message = "User edited successfully!";
        this.alertType = "success";

        // Reset form
        this.getUser();
        this.$refs.form.resetValidation();
      } catch (error) {
        this.message = "Failed to edit user. Please try again.";
        this.alertType = "error";
      }
    },

    async editUserWithoutPw() {
      try {
        await axios.post(
            config["API_URL"] + "/users/edit_without_password/" + this.userId,
            this.user,
            { headers: this.authStore.authHeader() }
        );
        this.message = "User edited successfully!";
        this.alertType = "success";

        // Reset form
        this.getUser();
        this.$refs.form.resetValidation();
      } catch (error) {
        this.message = "Failed to edit user. Please try again.";
        this.alertType = "error";
      }
    },
  },
};
</script>

