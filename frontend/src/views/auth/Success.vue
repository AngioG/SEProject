<template>
  <v-container
      fluid
      class="fill-height justify-center"
      style="margin-top: 10%"
  >
    <v-card class="elevation-12 w-50" min-width="300">
      <v-toolbar color="primary">
        <v-toolbar-title>Verify Email</v-toolbar-title>
      </v-toolbar>
      <v-card-text>
        <v-alert
            v-if="success"
            color="success"
            icon="$success"
            title="Success!"
            text="You have successfully verified your email address! You will be redirected to the home page."
        ></v-alert>
        <v-alert
            v-if="resetFail"
            color="error"
            icon="error"
            title="Something went wrong"
            text="We were not able to verify your email address. Probably the link expired, try generating a new one."
        ></v-alert>
      </v-card-text>
    </v-card>
  </v-container>
</template>

<script setup>

import {useRoute} from "vue-router";
import {ref} from "vue";
import axios from "axios";
import config from "../../../config.js";
import router from "@/router/index.js";
import {useAuthStore} from "@/stores/AuthStore.js";

const success = ref(false);
const resetFail = ref(false);

const authStore = useAuthStore();
const route = useRoute()

async function start(){
  await axios.post(config["API_URL"] + "/auth/validateEmail/"+ route.params.token)
      .then(res => {
        if(res.status === 200)
        {
          success.value = true
        }
      })
      .catch(err => {
        resetFail.value = true;
      })

  if(success.value){
    authStore.logout()
    await new Promise(resolve => setTimeout(resolve, 3000));
    await router.push("/");
  }

}
start()

</script>