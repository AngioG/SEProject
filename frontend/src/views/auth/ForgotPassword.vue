<template>
  <v-container
      fluid
      class="fill-height justify-center"
      style="margin-top: 10%"
  >
    <v-card class="elevation-12 w-50" min-width="300">
      <v-toolbar color="primary">
        <v-toolbar-title>I forgot my password</v-toolbar-title>
      </v-toolbar>
      <v-card-text  v-if="!changePassword">
        <v-form ref="form" @submit.prevent="submit">
          <v-text-field
              v-model="email"
              label="Email"
              type="email"
              :rules="[validEmail]"
          ></v-text-field>

        </v-form>
          <v-alert
              v-if="OTPOkay"
              text="If your account exists you have received a mail containing instructions on how to proceed."
              title="OTP generated"
              type="success"
          ></v-alert>
      </v-card-text>

      <v-card-text v-else>
        New Password:
        <v-text-field
            :append-icon="showPasswordNew ? 'mdi-eye' : 'mdi-eye-off'"
            prepend-icon="mdi-lock"
            label="Password"
            :type="showPasswordNew ? 'text' : 'password'"
            v-model="passwordNew"
            @click:append="showPasswordNew = !showPasswordNew"
            style="margin-bottom:3%"
        ></v-text-field>

        Repeat New Password:
        <v-text-field
            :append-icon="showPasswordConfirm ? 'mdi-eye' : 'mdi-eye-off'"
            prepend-icon="mdi-lock"
            label="Confirm password"
            :type="showPasswordConfirm ? 'text' : 'password'"
            v-model="passwordConfirm"
            @click:append="showPasswordConfirm = !showPasswordConfirm"
        ></v-text-field>
        <v-alert
            v-model="differentPasswords"
            variant="tonal"
            border="start"
            closable
            close-label="Close Alert"
            color="error"
            title="Error: passwords don't match"
        ></v-alert>
        <v-alert
            v-model="resetFail"
            variant="tonal"
            border="start"
            closable
            close-label="Close Alert"
            color="error"
            title="Error: try generating a new link"
        ></v-alert>
        <v-alert
            v-for="err in errorMessages"
            v-model="error"
            variant="tonal"
            border="start"
            closable
            close-label="Close Alert"
            color="error"
        >
          <v-alert-title>{{err}}</v-alert-title>
        </v-alert>
        <v-alert
            v-if="reset"
            text="Your password has been reset correctly. Please log in"
            title="Success"
            type="success"
        ></v-alert>
      </v-card-text>

      <v-card-actions>
        <v-btn color="primary" href="/login">Login</v-btn>
        <v-spacer></v-spacer>
        <v-btn color="primary" @click="submit()">Submit</v-btn>
      </v-card-actions>
    </v-card>
  </v-container>
</template>

<script setup>
import {ref} from "vue";
import axios from "axios";
import config from "../../../config.js";
import {useRoute} from "vue-router";
import {useAuthStore} from "@/stores/AuthStore.js";
import {Passwords} from "@/models/User.js";
import router from "@/router/index.js";
import {UserCredentials} from "@/models/Login.js";

const authStore = useAuthStore()
const route = useRoute()
const validEmail = (value) => /.+@.+\..+/.test(value) || "Enter a valid email address"
const email = ref("")
const OTPOkay = ref(false)

const changePassword = ref(false)

const passwordNew = ref('')
const showPasswordNew = ref(false)
const passwordConfirm = ref('')
const showPasswordConfirm = ref(false)

const error = ref(false)
const errorMessages = ref([])
const differentPasswords = ref(false)

const reset = ref(false)
const resetFail = ref(false)

function init()
{
  if(route.query.token)
    changePassword.value = true
}
init()

async function submit(){
  if(changePassword.value){
    await resetPassword()
  }
  else{
    await generateOTP()
  }
}
async function generateOTP() {
  const loginCredentials = new UserCredentials(email.value, "generateOTP")
  await axios.post(config["API_URL"] + '/auth/OTP', loginCredentials ,{headers: authStore.authHeader()});
  OTPOkay.value = true
}

async function resetPassword() {
  if (! (passwordConfirm.value === passwordNew.value)) {
    differentPasswords.value = true;
    return;
  }

  if(!validPassword(passwordNew.value))
  {
    error.value = true;
    return;
  }
  error.value = false;

  const body = new Passwords(route.query.token, passwordNew.value, passwordConfirm.value);

  await axios.post(config["API_URL"] + "/auth/resetPassword", body, {headers: authStore.authHeader()})
      .then(async (res) => {
        if(res.status === 200)
        {
          reset.value = true
          await new Promise(resolve => setTimeout(resolve, 2000));
          await router.push("/login");
        }
      })
    .catch(err => {
    resetFail.value = true;
  })


}

function validPassword(password) {
    errorMessages.value = [];
    let valid = true
    if(password.length < 8) {
      errorMessages.value.push("Password must be at least 8 characters long");
      valid = false;
    }
    if(password.length > 14) {
      errorMessages.value.push("Password must be shorter than 15 characters");
      valid = false;
    }
    password = password.split("");
    if(!password.some((c) => c === c.toLowerCase())) {
      errorMessages.value.push("Password must contain at least a lower case character");
      valid = false;
    }
    if(!password.some((c) => c === c.toUpperCase())) {
      errorMessages.value.push("Password must contain at least an upper case character");
      valid = false;
    }
    if(!password.some((c) =>c >= '0' && c <= '9')){
      errorMessages.value.push("Password must contain at least one digit");
      valid = false;
    }

    return valid;
  }
</script>