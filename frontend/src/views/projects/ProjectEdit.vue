<script setup lang="ts">
import {useRoute, useRouter} from "vue-router";
import {ref} from "vue";
import {Project, Status} from "@/models/Project";
import axios from "axios";
import config from "../../../config";
import {useAuthStore} from "@/stores/AuthStore";

const route = useRoute();
const action = ref("edit")
const project = ref<Project>(new Project(0, '', '', ''))
const authStore = useAuthStore();
const showError = ref<boolean>(false);
const errorMessage = ref<string>("");
const showSuccess = ref<boolean>(false);
const fieldErrors = ref<Map<string, string>>(new Map());
const router = useRouter();

const statusOptions = Object.values(Status);


async function init() {
  if (route.params.id === "new") {
    action.value = "new";
    return;
  }

  await axios.get(config["API_URL"] + "/projects/" + route.params.id, {headers: authStore.authHeader()})
      .then((response) => {
        project.value = response.data;
      }).catch((error) => {
        showError.value = true;
        errorMessage.value = error.response.data.message;
      })
}

init();

async function save()
{
  if (action.value === "new") {
    await axios.put(config["API_URL"] + "/projects/new", project.value, {headers: authStore.authHeader()})
        .then(async () => {
          showSuccess.value = true;
          await new Promise(resolve => setTimeout(resolve, 1500));
          router.push("/projects")
        })
        .catch((error) => {
          showError.value = true;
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
    await axios.post(config["API_URL"] + "/projects/" + route.params.id, project.value, {headers: authStore.authHeader()})
        .then(async () => {
          showSuccess.value = true;
          await new Promise(resolve => setTimeout(resolve, 1500));
          router.push("/projects")
        })
        .catch((error) => {
          showError.value = true;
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

    <v-text-field
        v-model="project.name"
        :counter="30"
        :error-messages="fieldErrors.get('name')"
        label="Project name"
        required
    ></v-text-field>

    <v-text-field
        v-model="project.description"
        :counter="30"
        :error-messages="fieldErrors.get('description')"
        label="Project description"
        required
    ></v-text-field>

    <v-select
        v-model="project.status"
        :items="statusOptions"
        label="Project Status"
        required
        :error-messages="fieldErrors.get('status')"
    ></v-select>


    <v-row>
      <v-col>
        <v-btn
            color="success"
            @click="save"
        >
          Save
        </v-btn>
        <v-btn
            class="ml-2"
            color="secondary"
            to="/projects"
        >
          Back
        </v-btn>
      </v-col>
    </v-row>
  </div>
</template>

<style scoped>

</style>