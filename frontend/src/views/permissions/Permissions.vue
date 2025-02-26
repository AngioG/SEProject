<template>
  <v-toolbar color="primary" >
    <v-icon icon="mdi-key" style="margin-left:2%"></v-icon>
    <v-toolbar-title>Permission Panel</v-toolbar-title>
  </v-toolbar>
  <v-table>
    <thead>
    <tr>
      <th class="text-left">
        Id
      </th>
      <th class="text-left">
        Name
      </th>
      <th class="text-left">
        Type
      </th>
      <th class="text-left">
        Actions
      </th>
    </tr>
    </thead>
    <tbody>
    <tr
        v-for="p in permissions"
        :key="p.id"
    >
      <td>{{ p.id }}</td>
      <td>{{ p.name }}</td>
      <td>{{ p.type }}</td>
      <td>
        <v-btn
            color="primary"
            icon="mdi-pencil"
            size="x-small"
            :to="'/permissions/' + p.id"
        >
        </v-btn>
        <v-btn
            class="ml-1 ml-xs-0"
            color="error"
            icon="mdi-delete"
            size="x-small"
            @click="deleteDialog = true;
                      getPermissions(p.id);"
        >
        </v-btn>
      </td>
    </tr>
    </tbody>
  </v-table>

  <v-dialog
      v-model="deleteDialog"
      max-width="300"
  >
    <v-card>
      <v-card-text>
        Are you sure you want to delete the permission {{ currentPermission.name }}?
        This action cannot be undone. It's recommended to not perform this action.
      </v-card-text>
      <v-card-actions>
        <v-btn color="error" @click="deleteUser(currentPermission.id)">Confirm</v-btn>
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
import {useRoute, useRouter} from "vue-router";
import {types} from "sass-embedded";
import Null = types.Null;

const route = useRoute();
const router = useRouter();

const permissions = ref<Array<Permission>>([]);
const deleteDialog = ref<boolean>(false);
let currentPermission = ref<Permission>(Null);
const authStore = useAuthStore();

async function initData() {
  const res = await axios.get(config["API_URL"] + "/permissions/all", {headers: authStore.authHeader()});
  if(res && res.data) {
    permissions.value = res.data;
  } else {
    permissions.value = [];
    console.log("No data returned from API: " + res.status)
  }
}
initData();

function getPermissions(id: number | undefined) {
  if (!id)
    return;
  currentPermission = ref(permissions.find((p) => p.id === id));
  if (!currentPermission.value)
    return;
}

function deleteUser(id: number | undefined) {
  if(!id) {
    return;
  }
  axios.delete(config["API_URL"] + "/permissions/" + id, {headers: authStore.authHeader()})
      .then(() => {
        initData();
        deleteDialog.value = false;
      })
      .catch((err) => {
        console.log(err);
      });
}
</script>