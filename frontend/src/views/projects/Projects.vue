<script setup lang="ts">

import {Project} from "@/models/Project.js";
import {ref} from "vue";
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

const route = useRoute();
const isAdmin = ref<boolean>(false);
const permissionStore = PermissionStore()



async function initData()
{
  if(permissionStore.hasPermission('manage_projects'))
    isAdmin.value = true

  const res = await axios.get(config["API_URL"] + route.fullPath, {headers: authStore.authHeader()});
  if(res && res.data)
  {
    projects.value = res.data;
    console.log(projects.value)
  }
  else
  {
    projects.value = [];
    console.log("No data returned from API: " + res.status)
  }
}
initData();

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

    <v-container class="pa-0 mt-4" >
      <v-row>
        <v-col
            v-for="project in projects"
            :key="project.id"
            cols="12" sm="6" md="4"
        >
          <v-card
              outlined
              class="pa-2 d-flex flex-column justify-space-between elevation-2 hover:elevation-4"
              :style="{ backgroundColor: '#f9f9f9', borderRadius: '10px' }"
          >
            <v-card-title class="text-h6 font-weight-bold">
              {{ project.name }}
            </v-card-title>

            <v-card-subtitle class="d-flex justify-space-between align-center">
              <v-chip class="mb-3 rounded-lg font-weight-bold">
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