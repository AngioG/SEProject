<script setup lang="ts">
import { Project } from "@/models/Project.js";
import { ref } from "vue";
import axios from "axios";
import config from "../../../config";
import { useAuthStore } from "@/stores/AuthStore";
import { useRoute } from "vue-router";

const authStore = useAuthStore();
const projects = ref<Array<Project>>([]);
const deleteProjectId = ref<number>();
const deleteDialog = ref<boolean>(false);
const showError = ref<boolean>(false);
const errorMessage = ref<string>("");

const route = useRoute();
const isAdmin = ref<boolean>(false);

// Fetch data based on the route path
async function initData() {
  if (route.fullPath === "/projects/allProjects") {
    isAdmin.value = true;
  }

  try {
    const res = await axios.get(config["API_URL"] + route.fullPath, {
      headers: authStore.authHeader(),
    });
    if (res && res.data) {
      projects.value = res.data;
      console.log(projects.value);
    } else {
      projects.value = [];
      console.log("No data returned from API: " + res.status);
    }
  } catch (err) {
    showError.value = true;
    errorMessage.value = err.response?.data?.message || "Failed to fetch projects.";
  }
}

initData();

// Delete the selected project
function deleteProject(id: number | undefined) {
  if (!id) {
    return;
  }
  axios
      .delete(config["API_URL"] + "/projects/" + id, { headers: authStore.authHeader() })
      .then(() => {
        initData(); // Refresh the list after deletion
        deleteDialog.value = false;
      })
      .catch((err) => {
        deleteDialog.value = false;
        showError.value = true;
        errorMessage.value = err.response?.data?.message || "Failed to delete project.";
      });
}
</script>

<template>
  <!-- Error Alert -->
  <v-alert
      v-model="showError"
      border="start"
      variant="tonal"
      closable
      close-label="Close Alert"
      color="error"
      :title="errorMessage"
  ></v-alert>

  <div class="pa-5">
    <!-- Header and Buttons -->
    <div class="d-flex justify-space-between">
      <h2>Projects</h2>
      <v-btn v-if="isAdmin" color="primary" :to="'/projects/edit/new'">
        Create Project
      </v-btn>
    </div>

    <!-- Information based on Admin role -->
    <p v-if="!isAdmin">Here is a list of your projects:</p>
    <p v-if="isAdmin">Here is a list of all projects:</p>

    <!-- Projects Table -->
    <v-table>
      <thead>
      <tr>
        <th class="text-left">ID</th>
        <th class="text-left">NAME</th>
        <th class="text-left">STATUS</th>
        <th class="text-right">EDIT</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="project in projects" :key="project.id">
        <td>{{ project.id }}</td>
        <td>{{ project.name }}</td>
        <td>{{ project.status }}</td>
        <td class="text-right">
          <v-btn
              class="ml-1 ml-xs-0"
              color="primary"
              icon="mdi-eye-outline"
              size="x-small"
              :to="'/projects/' + project.id"
          ></v-btn>
          <v-btn
              class="ml-1 ml-xs-0"
              color="primary"
              icon="mdi-pencil"
              size="x-small"
              :to="'/projects/edit/' + project.id"
          ></v-btn>
          <v-btn
              class="ml-1 ml-xs-0"
              color="error"
              icon="mdi-delete"
              size="x-small"
              v-if="isAdmin"
              @click="deleteDialog = true; deleteProjectId = project.id"
          ></v-btn>
        </td>
      </tr>
      </tbody>
    </v-table>

    <!-- Delete Confirmation Dialog -->
    <v-dialog v-model="deleteDialog" max-width="300">
      <v-card>
        <v-card-text>
          Are you sure you want to delete this project?
        </v-card-text>
        <v-card-actions>
          <v-btn color="error" @click="deleteProject(deleteProjectId)">Confirm</v-btn>
          <v-btn color="secondary" @click="deleteDialog = false">Cancel</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </div>
</template>

<style scoped>
</style>
