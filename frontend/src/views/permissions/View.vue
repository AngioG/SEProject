<template>
  <!-- Success and Deleted Alerts -->
  <v-alert
      v-model="showSuccess"
      border="start"
      variant="tonal"
      closable
      close-label="Close Alert"
      color="success"
      title="Saved successfully"
  ></v-alert>
  <v-alert
      v-model="showDeleted"
      border="start"
      variant="tonal"
      closable
      close-label="Close Alert"
      color="error"
      title="Deleted successfully"
  ></v-alert>

  <!-- Permission Edit Page -->
  <v-toolbar color="primary">
    <v-icon icon="mdi-key" style="margin-left:2%"></v-icon>
    <v-toolbar-title>{{ permission.name }}</v-toolbar-title>
  </v-toolbar>

  <!-- Permission Description Textarea -->
  <v-row style="margin-top:3%; margin-left:5%; margin-right:5%">
    <v-col cols="v-col-12">
      <v-textarea
          label="Description"
          name="input-7-1"
          variant="filled"
          auto-grow
          v-model="permission.description"
      ></v-textarea>
    </v-col>
  </v-row>

  <!-- Edit and Delete Buttons -->
  <v-row style="margin-top:3%;margin-right:10%;margin-left:10%;">
    <v-col cols="auto">
      <v-btn size="x-large" color="primary" @click="edit()">
        <v-icon icon="mdi-pencil" style="margin-right: 5%"></v-icon> Edit
      </v-btn>
    </v-col>
    <v-spacer></v-spacer>
    <v-col cols="auto">
      <v-btn size="x-large" color="red" @click="deleteDialog = true">
        <v-icon icon="mdi-delete-alert" style="margin-right: 5%"></v-icon> Delete
      </v-btn>
    </v-col>
  </v-row>

  <!-- Delete Confirmation Dialog -->
  <v-dialog v-model="deleteDialog" max-width="300">
    <v-card>
      <v-card-text>
        Are you sure you want to delete the permission {{ permission.name }}? This action cannot be undone.
      </v-card-text>
      <v-card-actions>
        <v-btn color="error" @click="deletePermission()">Confirm</v-btn>
        <v-btn color="secondary" @click="deleteDialog = false">Cancel</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>

  <!-- Error Snackbar -->
  <v-snackbar v-model="snackbarVisible" color="red" top>
    {{ errorMessage }}
    <v-btn color="white" text @click="snackbarVisible = false">Close</v-btn>
  </v-snackbar>

</template>

<script lang="ts" setup>
import axios from "axios";
import config from "../../../config";
import { ref } from "vue";
import { Permission } from "@/models/Permission";
import { useAuthStore } from "@/stores/AuthStore";
import router from "@/router";
import { useRoute } from "vue-router";

// Reactive Variables
const route = useRoute();
const permission = ref<Permission>(new Permission(0, "", ""));
const showSuccess = ref(false);
const showDeleted = ref(false);
const deleteDialog = ref(false);
const errorMessage = ref('');
const snackbarVisible = ref(false);

// Auth Store
const authStore = useAuthStore();

// Fetch permission data when component is mounted
async function initData() {
  const id = route.params.id;
  try {
    const res = await axios.get(config["API_URL"] + "/permissions/get/" + id, { headers: authStore.authHeader() });
    if (res && res.data) {
      permission.value = res.data;
    } else {
      permission.value = new Permission(0, "", "");
      console.log("No data returned from API: " + res.status);
    }
  } catch (err) {
    console.error('Error fetching permission data:', err);
    errorMessage.value = 'Failed to load permission. Please try again later.';
    snackbarVisible.value = true; // Show error snackbar
  }
}

// Delete permission
function deletePermission() {
  const id = permission.value.id;
  axios.delete(config["API_URL"] + "/permissions/" + id, { headers: authStore.authHeader() })
      .then(async () => {
        deleteDialog.value = false;
        showDeleted.value = true;
        await new Promise(resolve => setTimeout(resolve, 1000));
        await router.push("/permissions");
      })
      .catch((err) => {
        console.error('Error deleting permission:', err);
        errorMessage.value = 'Failed to delete permission. Please try again later.';
        snackbarVisible.value = true; // Show error snackbar
      });
}

// Edit permission
function edit() {
  const id = permission.value.id;
  axios.post(config["API_URL"] + "/permissions/" + id, permission.value, { headers: authStore.authHeader() })
      .then(async () => {
        showSuccess.value = true;
        await new Promise(resolve => setTimeout(resolve, 1000));
        router.push("/permissions");
      })
      .catch((error) => {
        console.error('Error editing permission:', error);
        errorMessage.value = 'Failed to update permission. Please try again later.';
        snackbarVisible.value = true; // Show error snackbar
      });
}

// Initialize data when the component is mounted
initData();
</script>
