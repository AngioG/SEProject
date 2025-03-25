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
      v-model="showDeleted"
      border="start"
      variant="tonal"
      closable
      close-label="Close Alert"
      color="error"
      title="Deleted successfully"
  ></v-alert>
  <v-toolbar color="primary" >
    <v-icon icon="mdi-key" style="margin-left:2%"></v-icon>
    <v-toolbar-title>{{ permission.name }}</v-toolbar-title>
  </v-toolbar>

  <v-row style="margin-top:3%;
                margin-left:5%;
                margin-right:5%">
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

  <v-row style="margin-top:3%;margin-right:10%;margin-left:10%;" v-if="permissionStore.hasPermission('manage_permissions')">
    <v-col cols="auto">
      <v-btn size="x-large"
             color="primary"
      @click="edit()">
        <v-icon icon="mdi-pencil" style="margin-right: 5%"></v-icon>
        Edit
      </v-btn>
    </v-col>
    <v-spacer></v-spacer>
    <v-col cols="auto">
      <v-btn size="x-large" color="red"
      @click="deleteDialog=true">
        <v-icon icon="mdi-delete-alert" style="margin-right: 5%"></v-icon>

        Delete</v-btn>
    </v-col>
  </v-row>

  <v-dialog
      v-model="deleteDialog"
      max-width="300"
  >
    <v-card>
      <v-card-text>
        Are you sure you want to delete the permission {{ permission.name }}?
        This action cannot be undone. It's recommended to not perform this action.
      </v-card-text>
      <v-card-actions>
        <v-btn color="error" @click="deletePermission()">Confirm</v-btn>
        <v-btn color="secondary" @click="deleteDialog = false">Cancel</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>

</template>

<script lang="ts" setup>
// Call /api/users with axios
import axios from "axios";
import config from "../../../config";
import {ref} from "vue";
import {Permission} from "@/models/Permission";
import {useAuthStore} from "@/stores/AuthStore"
import router from "@/router";
import {useRoute} from "vue-router";
import {PermissionStore} from "@/stores/PermissionStore";

const route = useRoute();

const showSuccess = ref(false);
const showDeleted = ref(false);
const deleteDialog = ref<boolean>(false);
let permission = ref<Permission>(new Permission(0, "", ""));
const authStore = useAuthStore();

const permissionStore = PermissionStore()
permissionStore.isAllowed("see_permissions")

async function initData() {
  const id = route.params.id;
  const res = await axios.get(config["API_URL"] + "/permissions/get/" + id,
      {headers: authStore.authHeader()}).catch(err => {
        router.push("/permissions");
  });
  if(res && res.data && res.status === 200) {
    permission.value = res.data;
  }
}
initData();

function deletePermission() {
  const id = permission.value.id;
  axios.delete(config["API_URL"] + "/permissions/" + id, {headers: authStore.authHeader()})
      .then(async () => {
        deleteDialog.value = false;
        showDeleted.value = true;
        await new Promise(resolve => setTimeout(resolve, 1000));
        await router.push("/permissions");
      })
      .catch((err) => {
        console.log(err);
      });
}
  function edit()
  {
    const id = permission.value.id;
    axios.post(config["API_URL"] + "/permissions/" + id, permission.value, {headers: authStore.authHeader()})
        .then(async () => {
          showSuccess.value = true;
          await new Promise(resolve => setTimeout(resolve, 1000));
          router.push("/permissions")
        })
        .catch((error) => {router.push("/permissions")
        })
  }

</script>