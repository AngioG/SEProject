<template>
  <v-container>
    <v-toolbar color="primary">
      <v-icon icon="mdi-wrench" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Group Management Panel</v-toolbar-title>
    </v-toolbar>

    <!-- Loading State -->
    <v-row v-if="isLoading" justify="center">
      <v-col cols="12" class="text-center">
        <v-progress-circular indeterminate color="primary"></v-progress-circular>
        <p>Loading groups...</p>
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
      There was an issue fetching the group data. Please try again later.
    </v-alert>

    <!-- Group Table Component -->
    <div class="container">
      <GroupTable v-if="!isLoading && !errorOccurred" />
    </div>
  </v-container>
</template>

<script>
import {ref, onMounted} from "vue";
import GroupTable from "@/components/GroupTable.vue";

export default {
  components: {
    GroupTable,
  },
  setup() {
    const isLoading = ref(true);
    const errorOccurred = ref(false);

    // Simulated API call for fetching group data
    const fetchGroupData = async () => {
      try {
        isLoading.value = true;
        errorOccurred.value = false;

        // Simulate an API call
        await new Promise((resolve, reject) => setTimeout(resolve, 500)); // Simulating delay of 2 seconds

        // If there's an actual API, replace this with the actual data fetching logic
        // Example: const response = await api.get('/groups');

      } catch (error) {
        console.error("Error fetching group data:", error);
        errorOccurred.value = true;
      } finally {
        isLoading.value = false;
      }
    };

    // Fetch the data when the component is mounted
    onMounted(fetchGroupData);

    return {
      isLoading,
      errorOccurred,
    };
  },
};
</script>
