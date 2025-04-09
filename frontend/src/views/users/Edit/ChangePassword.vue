<template>
  <v-toolbar color="secondary" style="margin-top:3%; margin-bottom:3%" >
    <v-icon icon="mdi-lock-reset" style="margin-left:2%"></v-icon>
    <v-toolbar-title>CHANGE PASSWORD</v-toolbar-title>
  </v-toolbar>


    Current Password:
    <v-text-field
        :append-icon="showPasswordCurrent ? 'mdi-eye' : 'mdi-eye-off'"
        prepend-icon="mdi-lock"
        label="Insert your password"
        :type="showPasswordCurrent ? 'text' : 'password'"
        v-model="passwordCurrent"
        @click:append="showPasswordCurrent = !showPasswordCurrent"
        style="margin-bottom:3%"
    ></v-text-field>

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
      v-model="wrongPassword"
      variant="tonal"
      border="start"
      closable
      close-label="Close Alert"
      color="error"
      title="Error: password not correct"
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
  <v-btn
  color="secondary"
  style="margin-top:3%; width: 100%"
  @click="changePassword()">
    <v-icon icon="mdi-plus" style="margin-right: 5%"></v-icon>
    Change Password
  </v-btn>
</template>

<script setup>
import {ref} from "vue";
import axios from "axios";
import config from "../../../../config.js";
import router from "@/router/index.js";
import {Passwords} from "@/models/User.js";
import {useAuthStore} from "@/stores/AuthStore";

const authStore = useAuthStore()

const passwordCurrent = ref('')
const showPasswordCurrent = ref(false)
const passwordNew = ref('')
const showPasswordNew = ref(false)
const passwordConfirm = ref('')
const showPasswordConfirm = ref(false)

const differentPasswords = ref(false)
const wrongPassword = ref(false)

const error = ref(false)
const errorMessages = ref([])

function changePassword() {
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

  const body = new Passwords(passwordCurrent.value, passwordNew.value, passwordConfirm.value);

  axios.post(config["API_URL"] + "/users/changePassword", body, {headers: authStore.authHeader()})
      .then(() => {
        router.push("/login")
      })
      .catch((error) => {
        wrongPassword.value = true;
        console.log(error);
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