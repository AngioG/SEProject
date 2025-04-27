<script setup lang="ts">

import {Project, Status} from "@/models/Project.js";
import {onMounted, ref} from "vue";
import axios from "axios";
import config from "../../../config";
import {useAuthStore} from "@/stores/AuthStore";
import {useRoute} from "vue-router";
import {PermissionStore} from "@/stores/PermissionStore";

const authStore = useAuthStore();
const projects = ref<Array<Project>>([])
const deleteProjectId = ref<number>();
const deleteDialog = ref<boolean>(false);
const showError = ref<boolean>(false);
const errorMessage = ref<string>("");
const isAdmin = ref<boolean>(false);
const permissionStore = PermissionStore()

const showMyProjects = ref<boolean>(false);
const myProjects = ref<Array<Project>>([])

async function initData()
{
  permissionStore.isAllowed('see_projects')

  if(permissionStore.hasPermission('manage_projects'))
    isAdmin.value = true

  const res = await axios.get(config["API_URL"] + '/projects', {headers: authStore.authHeader()});
  if(res && res.data)
  {
    projects.value = res.data;
  }
  else
  {
    projects.value = [];
    console.log("No data returned from API: " + res.status)
  }

  const my = await axios.get(config["API_URL"] + '/projects/user/' + permissionStore.UserID, {headers: authStore.authHeader()});
  if(my && my.data)
  {
    myProjects.value = my.data;
  }
  else
  {
    myProjects.value = [];
    console.log("No data returned from API: " + my.status)
  }
}
onMounted(() => {
  initData();
})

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

function deleteProject(id: number | undefined) {
  if(!id) {
    return;
  }
  axios.delete(config["API_URL"] + "/projects/" + id, {headers: authStore.authHeader()})
      .then(() => {
        initData();
        deleteDialog.value = false;
      })
      .catch((err) => {
        deleteDialog.value = false;
        showError.value = true;
        if(err.response.data.message) {
          errorMessage.value = err.response.data.message;
        }
      });
}

</script>

<template>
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
    <v-toolbar color="primary">
      <v-icon icon="mdi-application" style="margin-left:2%"></v-icon>
      <v-toolbar-title v-if="isAdmin">Project Management</v-toolbar-title>
      <v-toolbar-title v-if="!isAdmin">Projects</v-toolbar-title>
      <v-btn icon="mdi-plus"
          v-if="isAdmin"
          :to="'/projects/edit/new'"
      ></v-btn>
    </v-toolbar>
    <div>
      <v-sheet elevation="1"  class="pl-3 mb-4 ml-2 mr-2 ">
        <v-switch
            v-if="permissionStore.hasPermission('join_projects')"
            v-model="showMyProjects"
            hide-details
            color="primary"
            :label="`My Projects`"
        ></v-switch>
      </v-sheet>
    </div>
    <v-container class="pa-0 mt-0" >
      <v-row>
        <v-col
            v-for="project in showMyProjects ? myProjects : projects"
            :key="project.id"
            cols="12" sm="6" md="4"
        >
          <v-card
              outlined
              class="pa-2 d-flex flex-column justify-space-between elevation-2 hover:elevation-4"
              :style="{ backgroundColor: '#f9f9f9', borderRadius: '10px' }"
          >
            <v-img class="elevation-2" cover v-if="project.imageName" height="170" :src='config["API_URL"]+"/image/"+project.imageName'  alt="Project Image"></v-img>
            <v-img class="elevation-2" cover v-if="!project.imageName" height="170" :src='config["API_URL"]+"/image/imaginelab_logo.png"'  alt="Project Image"></v-img>

            <v-card-title class="text-h6 font-weight-bold">
              {{ project.name }}
            </v-card-title>



            <v-card-subtitle class="d-flex justify-space-between align-center">
              <v-chip
                  class="mb-3 rounded-lg font-weight-bold"
                  :color="getStatusColor(project.status)"
              >
                {{ project.status }}
              </v-chip>

              <div>
                <v-btn
                    icon="mdi-eye-outline"
                    color="primary"
                    :to="'/projects/' + project.id"
                    size="x-small"
                    class="mx-1"
                ></v-btn>

                <v-btn
                    icon="mdi-pencil"
                    color="primary"
                    v-if="(permissionStore.hasPermission('project_'+project.name)
                          || isAdmin) && permissionStore.hasPermission('join_projects')"
                    :to="'/projects/edit/' + project.id"
                    size="x-small"
                    class="mx-1"
                ></v-btn>

                <v-btn
                    icon="mdi-delete"
                    color="error"
                    v-if="isAdmin"
                    @click="deleteDialog = true; deleteProjectId = project.id"
                    size="x-small"
                    class="mx-1"
                ></v-btn>
              </div>
            </v-card-subtitle>
          </v-card>
        </v-col>
      </v-row>
    </v-container>

    <v-dialog
        v-model="deleteDialog"
        max-width="300"
    >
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