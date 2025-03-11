
<template>
          <v-row style="margin-top:3%;">
            <v-col class="v-col-auto" style="margin-top:3%">
              NAME:
            </v-col>
            <v-col>
              <v-text-field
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
                 @click="edit()">
            <v-icon icon="mdi-pencil" style="margin-right: 5%"></v-icon>
            Edit
          </v-btn>
        </v-col>
      </v-row>
</template>


<script setup>
import axios from "axios";
import config from "@/../config";
import {ref} from "vue";
import {useAuthStore} from "@/stores/AuthStore"
import router from "@/router";
import {useRoute} from "vue-router";
import {User} from "@/models/User.js";

const route = useRoute();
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
  }
}
initData();

function edit()
{
  axios.post(config["API_URL"] + "/users/current", currentUser.value, {headers: authStore.authHeader()})
      .then(async () => {
        await new Promise(resolve => setTimeout(resolve, 1000));
        router.push("/")
      })
      .catch((error) => {
        console.log(error);
        authStore.logout();
        router.push("/login");
      })
}
</script>