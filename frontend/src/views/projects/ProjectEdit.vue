<script setup lang="ts">
import {useRoute, useRouter} from "vue-router";
import {ref} from "vue";
import {Project, Status} from "@/models/Project";
import axios from "axios";
import config from "../../../config";
import {useAuthStore} from "@/stores/AuthStore";
import {User} from "@/models/User";
import {PermissionStore} from "@/stores/PermissionStore";

const route = useRoute();
const action = ref("edit")
const project = ref<Project>(new Project(0, '', '', Status.Draft, new Array<User>(), ""))
const authStore = useAuthStore();

const errorMessage = ref<string>("");
const saveMessage = ref<string>("");
const snackbarSuccess = ref<boolean>(false);
const snackbarError = ref<boolean>(false);

const fieldErrors = ref<Map<string, string>>(new Map());
const router = useRouter();

const users = ref<User[]>([]);

const statusOptions = Object.values(Status);
const permissionStore = PermissionStore()

const imageFile = ref<File | null>(null);

async function getUsers()
{
  axios.get(config["API_URL"] + "/users", {headers: authStore.authHeader()})
      .then((response) => {
        users.value = response.data;
        console.log("USERS: " + users.value);
      }).catch((error) => {
    snackbarError.value = true;
    errorMessage.value = error.response.data.message;
  })
}

async function getProject()
{
  axios.get(config["API_URL"] + "/projects/" + route.params.id, {headers: authStore.authHeader()})
      .then((response) => {
        project.value = response.data;
      }).catch((error) => {
    snackbarError.value = true;
    errorMessage.value = error.response.data.message;
    router.back()
  })
}

async function init()
{
  await getUsers();

  if (route.params.id === "new") {
    permissionStore.isAllowed('manage_projects')
    action.value = "new";
    return;
  }

  await getProject();
}

init();

async function save()
{
  const errors: string[] = [];

  // Validation rules
  if (!project.value.name) errors.push("Project name is required.");
  if (!project.value.description) errors.push("Project description is required.");
  if (!project.value.status) errors.push("Project status is required.");
  if (project.value.contributors.length <= 0) errors.push("Project contributors are required.");

  // If there are errors, display them and stop execution
  if (errors.length > 0) {
    errorMessage.value = errors.join(" ");
    snackbarError.value = true;
    return;
  }

  const formData = new FormData();
  formData.append("project", new Blob([JSON.stringify(project.value)], { type: "application/json" })); // JSON so it can append the form data, BLOB so spring can read it

  if (imageFile.value)
  {
    formData.append("image", imageFile.value);
  }

  if (action.value === "new") {
    await axios.put(config["API_URL"] + "/projects/new", formData, {headers: {...authStore.authHeader(), 'Content-Type': 'multipart/form-data'}})
        .then(async () => {
          saveMessage.value = "Project saved successfully"
          snackbarSuccess.value = true;
          await new Promise(resolve => setTimeout(resolve, 1500));
          router.push("/projects")
        })
        .catch((error) => {
          snackbarError.value = true;
          if (error.response.data.message) {
            errorMessage.value = error.response.data.message;
          } else if (typeof error.response.data === "object") {
            errorMessage.value = "Something went wrong.";
            for (let key in error.response.data) {
              fieldErrors.value.set(key as string, error.response.data[key])
            }
          }
        })
  } else {
    await axios.post(config["API_URL"] + "/projects/" + route.params.id, formData, {headers: {...authStore.authHeader(), 'Content-Type': 'multipart/form-data'}})
        .then(async () => {
          saveMessage.value = "Project updated successfully"
          snackbarSuccess.value = true;
          permissionStore.getPermissions();
          await new Promise(resolve => setTimeout(resolve, 1500));
          router.push("/projects")
        })
        .catch((error) => {
          snackbarError.value = true;
          if (error.response.data.message) {
            errorMessage.value = error.response.data.message;
          } else if (typeof error.response.data === "object") {
            errorMessage.value = "Something went wrong.";
            for (let key in error.response.data) {
              fieldErrors.value.set(key as string, error.response.data[key])
            }
          }
        })
  }
}

</script>

<template>
  <v-snackbar v-model="snackbarSuccess" color="success" timeout="1500">
    {{ saveMessage }}
  </v-snackbar>
  <v-snackbar v-model="snackbarError" color="error" timeout="1500">
    {{ errorMessage }}
  </v-snackbar>

  <div class="pa-5">
    <h2 v-if="action === 'edit'">Edit Project</h2>
    <h2 v-if="action === 'new'">Create Project</h2>

    <v-text-field
        v-model="project.name"
        :counter="30"
        label="Project name"
        required
        class="mt-2"
    ></v-text-field>

    <v-textarea
        v-model="project.description"
        label="Project description"
        required
    ></v-textarea>

    <v-file-input v-model="imageFile" label="Project Image" accept="image/*"></v-file-input>

    <v-select
        v-model="project.status"
        :items="statusOptions"
        label="Project Status"
        required
    ></v-select>

    <v-combobox
        multiple
        chips
        label="Contributors"
        v-model="project.contributors"
        :items="users"
        :item-title="(user) => `${user.firstName} ${user.lastName}`"
        item-value="id"
    ></v-combobox>


    <div class="d-flex justify-space-between">
      <v-btn
          class="ml-2"
          color="secondary"
          to="/projects"
          :readonly="snackbarSuccess"
      >
        Back
      </v-btn>
      <v-spacer></v-spacer>
      <v-btn
          color="success"
          @click="save"
          :readonly="snackbarSuccess"
      >
        Save
      </v-btn>
    </div>

  </div>
</template>

<style scoped>

</style>