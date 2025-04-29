<script setup lang="ts">
import {useRoute, useRouter} from "vue-router";
import {ref} from "vue";
import {Project, Status} from "@/models/Project.js";
import axios from "axios";
import config from "../../../config.js";
import {useAuthStore} from "@/stores/AuthStore";
import {PermissionStore} from "@/stores/PermissionStore";

const route = useRoute();
const project = ref<Project>(new Project(0, '', '', Status.Draft, [], ""))
const authStore = useAuthStore();
const router = useRouter();
const permissionStore = PermissionStore();
const imageUrl = ref<string | null>(null);
const isAdmin = ref<boolean>(false);


const otherContributors = ref<number>(0);

async function init()
{
  if(permissionStore.hasPermission('manage_projects'))
    isAdmin.value = true

  permissionStore.isAllowed("see_projects")

  await axios.get(config["API_URL"] + "/projects/" + route.params.id, {headers: authStore.authHeader()})
      .then((response) => {
        project.value = response.data;
        otherContributors.value = project.value.contributors.filter(
            (user) => !user.visibleInProjects
        ).length;
        if (project.value.imageName)
        {
          imageUrl.value = `${config["API_URL"]}/image/${project.value.imageName}`;
        }
      }).catch(() => {
        router.back()
      })

}
init();

function getStatusColor(status: Status): string
{
  switch (status) {
    case Status.Draft:
      return "grey"; // Draft projects in grey
    case Status.Active:
      return "blue"; // Active projects in blue
    case Status.Completed:
      return "green"; // Completed projects in green
    case Status.Canceled:
      return "red"; // Canceled projects in red
    case Status.On_hold:
      return "orange"; // On-hold projects in orange
    default:
      return "black"; // Fallback color
  }
}

</script>

<template>
    <v-card class="pa-5">
      <v-card-title class="d-flex justify-space-between">
        <span class="pb-2 text-truncate text-h3">{{ project.name }}</span>
        <v-chip class="mb-3 rounded-lg font-weight-bold" text-color="white" label :color="getStatusColor(project.status)">
          {{ project.status }}
        </v-chip>

      </v-card-title>

      <div class="mx-4">
        <v-btn
            color="secondary"
            class="mb-3 mr-2"
            :to="'/projects'"
        >
        <v-icon icon="mdi-arrow-left"></v-icon>BACK</v-btn>
        <v-btn class="mb-3" color="primary" :to="'/projects/edit/' + project.id" v-if="permissionStore.hasPermission('project_' + project.name) || isAdmin">
          Edit Project
        </v-btn>
      </div>

      <v-card-text>
        <v-sheet class="pa-3 mb-4" elevation="2" color="tertiary">
          <h3 class="text-h6">Description</h3>
          <p>{{ project.description }}</p>
        </v-sheet>

        <v-sheet v-if="imageUrl" elevation="2" class="pa-3" color="tertiary">
          <v-img v-if="imageUrl" :src="imageUrl" alt="Project Image" max-height="300" contain></v-img>
        </v-sheet>

        <v-sheet class="pa-3 mt-4" elevation="2" color="tertiary">
          <h3 class="text-h6">Contributors</h3>
          <div class="d-flex ma-1">
            <div v-for="user in project.contributors" :key="user.id" class="mr-1">
              <v-chip color="secondary" text-color="white" v-if="user.visibleInProjects || permissionStore.isAdmin()">
                {{ user.firstName }} {{ user.lastName }}
              </v-chip>
            </div>
            <v-chip color="secondary" text-color="white" v-if="otherContributors!=0 && !permissionStore.isAdmin()">
              +{{otherContributors}} others
            </v-chip>
          </div>
        </v-sheet>
      </v-card-text>
    </v-card>
</template>


<style scoped>

</style>