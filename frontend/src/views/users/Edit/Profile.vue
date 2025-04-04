<template>
          <v-row style="margin-top:3%;">
            <v-col class="v-col-auto" style="margin-top:3%">
              NAME:
            </v-col>
            <v-col>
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
              ></v-text-field>
            </v-col>
          </v-row>
      <v-row style="margin-top:3%">
        <v-col class="v-col-auto" style="margin-top:3%">
          SURNAME:
        </v-col>
        <v-col>
          <v-text-field
              v-model="currentUser.lastName"
              label="Surname"
          ></v-text-field>
        </v-col>
      </v-row>
      <v-row style="margin-top:3%">
        <v-col class="v-col-auto" style="margin-top:3%">
          EMAIL:
        </v-col>
        <v-col>
          <v-text-field
              disabled
          >{{currentUser.email}}</v-text-field>
          Ask an administrator to change your email address.
        </v-col>
      </v-row>
      <v-row style="margin-top:3%">
        <v-col class="v-col-auto" style="margin-top:3%;margin-left:3%;">
          <v-icon icon="mdi-currency-eur"></v-icon>
        </v-col>
        <v-col>
          <v-text-field
              disabled
          >{{currentUser.imagineCoinBalance}}</v-text-field>
        </v-col>
        <v-spacer></v-spacer>
        <v-col>
          <v-btn size="x-large"
                 color="primary"
                 @click="edit()"
                v-if="!editWrongUser">
            <v-icon icon="mdi-pencil" style="margin-right: 5%"></v-icon>
            Edit
          </v-btn>
        </v-col>
      </v-row>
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
</template>


<script setup>
import axios from "axios";
import config from "@/../config";
import {ref} from "vue";
import {useAuthStore} from "@/stores/AuthStore"
import router from "@/router";
import {useRoute} from "vue-router";
import {User} from "@/models/User.js";
const editWrongUser = ref(false)
const showSuccess = ref(false);
let currentUser = ref(new User(0, "", "", "", 0));
const authStore = useAuthStore();
async function initData() {
  const res = await axios.get(config["API_URL"] + "/users/current",
      {headers: authStore.authHeader()}).catch(err => {
        console.log(err)
        authStore.logout()
    router.push("/login");
  });
  if(res && res.data && res.status === 200) {
    currentUser.value = res.data;
    if (currentUser.value.firstName === "Admin") {
      console.log(currentUser.value.firstName)
      editWrongUser.value = true;
    }
  }
}
initData();

function edit()
{
  if (currentUser.value.firstName === "Admin"){
    editWrongUser.value = true;
    return;
  }


  axios.post(config["API_URL"] + "/users/current", currentUser.value, {headers: authStore.authHeader()})
      .then(async () => {
        showSuccess.value = true;
        await new Promise(resolve => setTimeout(resolve, 3000));
        showSuccess.value = false;
      })
      .catch((error) => {
        console.log(error);
        authStore.logout();
        router.push("/login");
      })
}
</script>