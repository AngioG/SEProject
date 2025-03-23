<template>
  <v-container>
    <v-card class="pa-4" elevation="4">
      <v-card-title>Add New Group</v-card-title>

      <v-form ref="form" @submit.prevent="addGroup">
        <!-- Back Button -->
        <v-btn color="primary" :to='"/admin/groups"'>
          Back
        </v-btn>

        <!-- Group Name Input Field -->
        <v-text-field
            v-model="group.name"
            label="Group Name"
            :rules="[rules.required]"
        ></v-text-field>

        <!-- Submit Button -->
        <v-btn
            type="submit"
            color="primary"
            class="mt-3"
            :loading="isSubmitting"
            :disabled="isSubmitting"
        >
          Add Group
        </v-btn>
      </v-form>

      <!-- Message Alert -->
      <v-alert v-if="message" :type="alertType" class="mt-3">
        {{ message }}
      </v-alert>

      <!-- Loading Spinner -->
      <v-spinner v-if="isSubmitting" size="56" class="mx-auto my-4" color="primary"></v-spinner>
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
      group: { name: "" },
      authStore: null,
      message: null,
      alertType: "success",
      isSubmitting: false,  // Track if form is being submitted
      rules: {
        required: (value) => !!value || "This field is required",
      },
    };
  },
  created() {
    this.authStore = useAuthStore();
  },
  methods: {
    async addGroup() {
      this.isSubmitting = true; // Start submitting
      try {
        // Sending request to add group
        await axios.put(config["API_URL"] + "/groups/new", this.group, {
          headers: this.authStore.authHeader(),
        });
        this.message = "Group added successfully!";
        this.alertType = "success";

        // Reset form after successful submission
        this.group = { name: "" };
        this.$refs.form.resetValidation();
      } catch (error) {
        // Handle error if request fails
        this.message = "Failed to add group. Please try again.";
        this.alertType = "error";
      } finally {
        this.isSubmitting = false; // Stop submitting
      }
    },
  },
};
</script>
