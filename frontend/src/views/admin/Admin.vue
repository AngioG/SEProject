<template>
  <v-container>
    <v-toolbar color="primary">
      <v-icon icon="mdi-wrench" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Admin Panel</v-toolbar-title>
    </v-toolbar>

    <!-- Loading state with circular progress -->
    <v-row v-if="isLoading" justify="center">
      <v-col cols="12" class="text-center">
        <v-progress-circular indeterminate color="primary"></v-progress-circular>
        <p>Loading admin data...</p>
      </v-col>
    </v-row>

    <!-- Error state -->
    <v-alert
        v-if="errorOccurred"
        variant="outlined"
        color="red"
        icon="mdi-alert-circle"
        :dense="true"
        type="error"
    >
      There was an issue fetching the admin data. Please try again later.
    </v-alert>

    <!-- Admin Panel Cards -->
    <v-row style="margin-top:2rem">
      <v-col cols="12" md="4">
        <v-card
            v-if="!isLoading && !errorOccurred"
            prepend-icon="mdi-account"
            title="Manage Users"
            text="Go to the user management panel"
            hover
            to="/admin/users"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4">
        <v-card
            v-if="!isLoading && !errorOccurred"
            prepend-icon="mdi-account-group"
            title="Manage Groups"
            text="Go to the group management panel"
            hover
            to="/admin/groups"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4">
        <v-card
            v-if="!isLoading && !errorOccurred"
            prepend-icon="mdi-key"
            title="Manage Permissions"
            text="Go to the permission management panel"
            hover
            to="/permissions"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4">
        <v-card
            v-if="!isLoading && !errorOccurred"
            prepend-icon="mdi-alien-outline"
            title="Place Order"
            text="Description"
            hover
            to="/home"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4">
        <v-card
            v-if="!isLoading && !errorOccurred"
            prepend-icon="mdi-account-group"
            title="Manage Products"
            text="Create and edit products"
            hover
            to="/admin/products"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4">
        <v-card
            v-if="!isLoading && !errorOccurred"
            prepend-icon="mdi-application"
            title="Manage Projects"
            text="Go to the project management panel"
            hover
            to="/projects/allProjects"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4">
        <v-card
            v-if="!isLoading && !errorOccurred"
            prepend-icon="mdi-application"
            title="Manage Events"
            text="Go to the event management panel"
            hover
            to="/events/admin"
        ></v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script lang="ts" setup>
import { ref, onMounted } from "vue";
import { useAuthStore } from "@/stores/AuthStore";

const authStore = useAuthStore();
const isLoading = ref(true);
const errorOccurred = ref(false);

const fetchAdminData = async () => {
  try {
    // Simulate fetching admin data (e.g., user stats, group stats)
    isLoading.value = true;
    errorOccurred.value = false;

    // Simulated API call (replace with your actual API call logic)
    await new Promise((resolve) => setTimeout(resolve, 500)); // Simulate delay

    // In a real scenario, handle the API response and set the data accordingly.
    // For example, fetching counts of users, groups, etc.
  } catch (error) {
    errorOccurred.value = true;
    console.error("Error fetching admin data:", error);
  } finally {
    isLoading.value = false;
  }
};

// Fetch admin data when component mounts
onMounted(() => {
  fetchAdminData();
});
</script>
