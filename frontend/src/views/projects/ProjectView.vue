<script setup lang="ts">
import {useRoute, useRouter} from "vue-router";
import {ref} from "vue";
import {Project} from "@/models/Project.js";
import axios from "axios";
import config from "../../../config.js";
import {useAuthStore} from "@/stores/AuthStore";
import {PermissionStore} from "@/stores/PermissionStore";

const route = useRoute();
const project = ref<Project>(new Project(0, '', '', '', ''))
const authStore = useAuthStore();
const router = useRouter();
const permissionStore = PermissionStore()



async function init()
{
  await axios.get(config["API_URL"] + "/projects/" + route.params.id, {headers: authStore.authHeader()})
      .then((response) => {
        project.value = response.data;
      }).catch((error) => {
        router.back()
      })

}
init();

</script>

<template>
  <v-container>
    <v-card class="pa-5">
      <v-card-title class="d-flex justify-space-between align-center">
        <span class="text-h3">{{ project.name }}</span>
        <v-btn color="secondary" :to="'/projects/edit/' + project.id">
          Edit Project
        </v-btn>
      </v-card-title>

      <v-card-subtitle>
        <v-chip class="ma-2" color="blue lighten-2" text-color="white" label>
          {{ project.status }}
        </v-chip>
      </v-card-subtitle>

      <v-card-text>
        <v-sheet class="pa-3 mb-4" elevation="2">
          <h3 class="text-h6">Description</h3>
          <p>{{ project.description }}</p>
        </v-sheet>

        <v-sheet class="pa-3" elevation="2">
          <h3 class="text-h6">Contributors</h3>
          <v-chip v-for="user in project.contributors" :key="user" class="ma-1" color="green lighten-2" text-color="white">
            {{ user.firstName }} {{ user.lastName }}
          </v-chip>
        </v-sheet>
      </v-card-text>
    </v-card>

    <v-btn
    color="primary"
    class="mt-4"
    :to="'/projects/myProjects'"
    >BACK</v-btn>
  </v-container>
</template>


<style scoped>

</style>