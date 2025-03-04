<script setup lang="ts">
import {useRoute, useRouter} from "vue-router";
import {ref} from "vue";
import {Project} from "@/models/Project.js";
import axios from "axios";
import config from "../../../config.js";
import {useAuthStore} from "@/stores/AuthStore";

const route = useRoute();
const project = ref<Project>(new Project(0, '', '', ''))
const authStore = useAuthStore();
const router = useRouter();

async function init()
{
  await axios.get(config["API_URL"] + "/projects/" + route.params.id, {headers: authStore.authHeader()})
      .then((response) => {
        project.value = response.data;
      })
}
init();

</script>

<template>
  <div class="pa-5">
    <div class="d-flex justify-space-between">
      <h2>{{ project.name }}</h2>
      <v-btn
        color="primary"
        :to="'/projects/edit/' + project.id">
        Edit Project
      </v-btn>
    </div>
    <h6>{{project.status}}</h6>
    <p>{{project.description}}</p>
  </div>
</template>

<style scoped>

</style>