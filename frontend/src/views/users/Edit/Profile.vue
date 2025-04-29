<template>
  <v-sheet elevation="2" class="pa-4 mt-4" color="tertiary">
    <v-card-title class="text-h5">General Settings</v-card-title>
      <v-text-field
          v-if="editWrongUser"
          v-model="currentUser.firstName"
          disabled
          label="Name"
      ></v-text-field>
      <v-text-field
          v-else
          v-model="currentUser.firstName"
          label="Name"
          :rules="[required]"
      ></v-text-field>
      <v-text-field
          v-model="currentUser.lastName"
          label="Surname"
          :rules="[required]"
      ></v-text-field>
      <v-text-field
          v-model="currentUser.email"
          label="Email"
          disabled
          :rules="[required, email]"
      ></v-text-field>
      <p>Ask an administrator to change your email address.</p>
      <div class="d-flex justify-space-between align-center">
        <v-icon icon="mdi-currency-eur"></v-icon>
        <v-text-field
            disabled
            v-model="currentUser.imagineCoinBalance"
            label="ImagineCoin"
        ></v-text-field>
      </div>
        <v-btn size="x-large"
               color="primary"
               @click="edit()"
               v-if="!editWrongUser">
          <v-icon icon="mdi-pencil" style="margin-right: 5%"></v-icon>
          Edit
        </v-btn>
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
        v-model="editWrongUser"
        border="start"
        variant="tonal"
        closable
        close-label="Close Alert"
        color="error"
        title="You cannot modify this user"
    ></v-alert>
  </v-sheet>

  <v-sheet elevation="2" class="pa-4 mt-4" color="tertiary">
    <v-card-title class="text-h5">Visibility Settings</v-card-title>
    <v-card-subtitle class="text-subtitle-1">Project Visibility</v-card-subtitle>
    <v-switch
        color="primary"
        label="Show Contribution"
        class="ml-4"
        v-model="currentUser.visibleInProjects"
        @update:modelValue="saveVisibilityProjects"
    ></v-switch>
    <v-card-subtitle class="text-subtitle-1">Events Visibility</v-card-subtitle>
    <v-switch
        color="primary"
        label="Show Attendance"
        class="ml-4"
        v-model="currentUser.visibleInEvents"
        @update:modelValue="saveVisibilityEvents"
    ></v-switch>

  </v-sheet>
</template>


<script setup>
import axios from "axios";
import config from "@/../config";
import {ref} from "vue";
import {useAuthStore} from "@/stores/AuthStore"
import router from "@/router";
import {User} from "@/models/User.js";

const editWrongUser = ref(false)
const showSuccess = ref(false);
let currentUser = ref(new User(0, "", "", "", 0, true, true));
const authStore = useAuthStore();

let formerEmail = "";

const required = (value) => (!!value || value === 0) || "This field is required";
const email = (value) => /^[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,6}$/.test(value.toUpperCase()) || "Enter a valid email address";

async function initData() {
  const res = await axios.get(config["API_URL"] + "/users/current",
      {headers: authStore.authHeader()}).catch(err => {
        console.log(err)
        authStore.logout()
    router.push("/login");
  });
  if(res && res.data && res.status === 200) {
    currentUser.value = res.data;

    formerEmail = res.data.email;
    if (currentUser.value.firstName === "Admin") {
      console.log(currentUser.value.firstName)
      editWrongUser.value = true;
    }
  }
}
initData();

async function saveVisibilityProjects(value)
{
  await axios.post(config["API_URL"] + "/users/changeVisibility/project/" + value, null,{headers: authStore.authHeader()})
}

async function saveVisibilityEvents(value)
{
  await axios.post(config["API_URL"] + "/users/changeVisibility/event/" + value, null,{headers: authStore.authHeader()})
}

function edit()
{
  if (currentUser.value.firstName === "Admin"){
    editWrongUser.value = true;
    return;
  }

  if(!required(currentUser.value.firstName) || !required(currentUser.value.lastName) || !required(currentUser.value.email))
    return;

  if(!email(currentUser.value.email))
    return;


  axios.post(config["API_URL"] + "/users/current", currentUser.value, {headers: authStore.authHeader()})
      .then(async () => {
        showSuccess.value = true;
        await new Promise(resolve => setTimeout(resolve, 3000));
        if(formerEmail === currentUser.value.email)
          showSuccess.value = false;
        else
        {
          authStore.logout();
          router.push("/login");
        }
      })
      .catch((error) => {
        console.log(error);
        authStore.logout();
        router.push("/login");
      })
}
</script>