<script setup lang="ts">
import { useRoute, useRouter } from "vue-router";
import { ref } from "vue";
import { Project, Status } from "@/models/Project";
import axios from "axios";
import config from "../../../config";
import { useAuthStore } from "@/stores/AuthStore";
import { User } from "@/models/User";

const route = useRoute();
const action = ref("edit");
const project = ref<Project>(new Project(0, '', '', Status.Draft, new Array<User>()));
const authStore = useAuthStore();
const showError = ref<boolean>(false);
const errorMessage = ref<string>("");
const showSuccess = ref<boolean>(false);
const fieldErrors = ref<Map<string, string>>(new Map());
const router = useRouter();

const users = ref<User[]>([]);

const statusOptions = Object.values(Status);

const snackbarVisible = ref(false); // To show the snackbar

// Function to get the list of users
async function getUsers() {
  axios.get(config["API_URL"] + "/users", { headers: authStore.authHeader() })
      .then((response) => {
        users.value = response.data;
        console.log("USERS: " + users.value);
      }).catch((error) => {
    showError.value = true;
    errorMessage.value = error.response?.data?.message || 'Failed to load users.';
  })
}

// Function to get the project data
async function getProject() {
  axios.get(config["API_URL"] + "/projects/" + route.params.id, { headers: authStore.authHeader() })
      .then((response) => {
        project.value = response.data;
      }).catch((error) => {
    showError.value = true;
    errorMessage.value = error.response?.data?.message || 'Failed to load project.';
  })
}

// Initialize function
async function init() {
  await getUsers();

  if (route.params.id === "new") {
    action.value = "new";
    return;
  }

  await getProject();
}

init();


const validateForm = () => {
  if (!project.value.name || !project.value.description || !project.value.status || project.value.contributors.length === 0) {
    showError.value = true;
    errorMessage.value = 'Please fill in all the required fields (name, description, status and contributors).';
    return false;
  }
  return true;
};
// Save the project data (either create or update)
async function save() {
  if (!validateForm()) return; // Validate form before proceeding
  if (action.value === "new") {
    await axios.put(config["API_URL"] + "/projects/new", project.value, { headers: authStore.authHeader() })
        .then(async () => {
          showSuccess.value = true;
          await new Promise(resolve => setTimeout(resolve, 1500));
          router.push("/projects/myProjects");
        })
        .catch((error) => {
          showError.value = true;
          if (error.response?.data?.message) {
            errorMessage.value = error.response.data.message;
          } else if (typeof error.response?.data === "object") {
            errorMessage.value = "Something went wrong.";
            for (let key in error.response.data) {
              fieldErrors.value.set(key as string, error.response.data[key]);
            }
          }
        })
  } else {
    await axios.post(config["API_URL"] + "/projects/" + route.params.id, project.value, { headers: authStore.authHeader() })
        .then(async () => {
          showSuccess.value = true;
          await new Promise(resolve => setTimeout(resolve, 1500));
          router.push("/projects/myProjects");
        })
        .catch((error) => {
          showError.value = true;
          if (error.response?.data?.message) {
            errorMessage.value = error.response.data.message;
          } else if (typeof error.response?.data === "object") {
            errorMessage.value = "Something went wrong.";
            for (let key in error.response.data) {
              fieldErrors.value.set(key as string, error.response.data[key]);
            }
          }
        })
  }
}

</script>

<template>
  <!-- Success Alert -->
  <v-alert
      v-model="showSuccess"
      border="start"
      variant="tonal"
      closable
      close-label="Close Alert"
      color="success"
      title="Saved successfully"
  ></v-alert>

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
    <h2 v-if="action === 'edit'">Edit Project</h2>
    <h2 v-if="action === 'new'">Create Project</h2>

    <!-- Project Name Field -->
    <v-text-field
        v-model="project.name"
        :counter="30"
        :error-messages="fieldErrors.get('name')"
        label="Project name"
        required
    ></v-text-field>

    <!-- Project Description Field -->
    <v-text-field
        v-model="project.description"
        :error-messages="fieldErrors.get('description')"
        label="Project description"
        required
    ></v-text-field>

    <!-- Project Status Select -->
    <v-select
        v-model="project.status"
        :items="statusOptions"
        label="Project Status"
        required
        :error-messages="fieldErrors.get('status')"
    ></v-select>

    <!-- Contributors Combobox -->
    <v-combobox
        multiple
        chips
        label="Contributors"
        v-model="project.contributors"
        :items="users"
        :item-title="(user) => `${user.firstName} ${user.lastName}`"
        item-value="id"
    ></v-combobox>

    <!-- Action Buttons -->
    <v-row>
      <v-col>
        <v-btn color="success" @click="save">
          Save
        </v-btn>
        <v-btn class="ml-2" color="secondary" to="/projects/myProjects">
          Back
        </v-btn>
      </v-col>
    </v-row>
  </div>
  <!-- Error Snackbar -->
  <v-snackbar v-model="snackbarVisible" timeout="5000" color="red" top>
    {{ errorMessage }}
    <v-btn color="white" text @click="snackbarVisible = false">Close</v-btn>
  </v-snackbar>
</template>

<style scoped>
</style>
