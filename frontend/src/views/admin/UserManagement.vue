<template>
  <v-container>
    <v-toolbar color="primary">
      <v-icon icon="mdi-wrench" style="margin-left:2%"></v-icon>
      <v-toolbar-title>User Management Panel</v-toolbar-title>
    </v-toolbar>

    <!-- Loading State -->
    <v-row v-if="isLoading" justify="center">
      <v-col cols="12" class="text-center">
        <v-progress-circular indeterminate color="primary"></v-progress-circular>
        <p>Loading users...</p>
      </v-col>
    </v-row>

    <!-- Error State -->
    <v-alert
        v-if="errorOccurred"
        variant="outlined"
        color="red"
        icon="mdi-alert-circle"
        :dense="true"
        type="error"
    >
      There was an issue fetching the user data. Please try again later.
    </v-alert>

    <!-- User Table Component -->
    <div class="container">
      <UserTable v-if="!isLoading && !errorOccurred" />
    </div>
  </v-container>
</template>

<script>
import {ref, onMounted} from "vue";
import UserTable from "@/components/UserTable.vue";

export default {
  components: {
    UserTable,
  },
  setup() {
    const isLoading = ref(true); // To track if the data is being fetched
    const errorOccurred = ref(false); // To track if an error occurred during the fetch

    // Simulated API call for fetching user data
    const fetchUserData = async () => {
      try {
        isLoading.value = true;
        errorOccurred.value = false;

        // Simulate a delay (replace with actual API call like: await api.get('/users'))
        await new Promise((resolve, reject) => setTimeout(resolve, 500)); // Simulating 2 seconds delay

        // On successful data fetching, you would update the necessary state or pass data to the UserTable
        // Example: const response = await api.get('/users');

      } catch (error) {
        console.error("Error fetching user data:", error);
        errorOccurred.value = true; // Set error flag if an error occurs
      } finally {
        isLoading.value = false; // Set loading to false after the process
      }
    };

    // Fetch the user data when the component is mounted
    onMounted(fetchUserData);

    return {
      isLoading,
      errorOccurred,
    };
  },
};
</script>
