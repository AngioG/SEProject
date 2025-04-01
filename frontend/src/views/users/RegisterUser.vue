<template>
    <v-container
        fluid
        class="fill-height justify-center"
        style="margin-top: 10%"
    >
      <v-card class="elevation-12 w-50" min-width="300">
        <v-toolbar color="primary">
          <v-toolbar-title>Register</v-toolbar-title>
        </v-toolbar>
        <v-card-text>
          <v-form>
            <v-text-field
                prepend-icon="mdi-account" name="first name" label="First name"
                v-model="firstName"
                :rules="[rules.required]"
            ></v-text-field>
            <v-text-field
                prepend-icon="mdi-account" name="last name" label="Last name"
                v-model="lastName"
                :rules="[rules.required]"
            ></v-text-field>
            <v-text-field
                prepend-icon="mdi-account" name="email" label="Email"
                type="email"
                v-model="email"
                :rules="[rules.required, rules.email]"
            ></v-text-field>
            <v-text-field
                id="password"
                :append-icon="showPassword ? 'mdi-eye' : 'mdi-eye-off'"
                prepend-icon="mdi-lock"
                name="password"
                label="Password"
                :type="showPassword ? 'text' : 'password'"
                :rules="[rules.required]"
                v-model="password"
                @click:append="showPassword = !showPassword"
            ></v-text-field>
            <v-text-field
                id="repeat password"
                :append-icon="showRepeatPassword ? 'mdi-eye' : 'mdi-eye-off'"
                prepend-icon="mdi-lock"
                name="Repeat password"
                label="Repeat password"
                :type="showRepeatPassword ? 'text' : 'password'"
                :rules="[rules.required, rules.passwordMatch]"
                v-model="repeatPassword"
                @click:append="showRepeatPassword = !showRepeatPassword"
            ></v-text-field>
          </v-form>
          <v-alert
              v-model="showMessage"
              variant="tonal"
              border="start"
              closable
              close-label="Close Alert"
              :color="messageType"
              :title="message"
          ></v-alert>
        </v-card-text>
        <v-card-actions>
            <v-btn color="primary" to="/login">Login</v-btn>
            <v-spacer></v-spacer>
            <v-btn color="primary" @click="register()" :disabled="!isFormValid">Register</v-btn>
        </v-card-actions>
      </v-card>
    </v-container>
</template>

<script lang="ts" setup>
import axios from "axios";
import config from "@/../config";
import {ref, computed} from "vue";
import {useRouter} from "vue-router";

const firstName = ref<string>('')
const lastName = ref<string>('')
const email = ref<string>('')
const password = ref<string>('')
const repeatPassword = ref<string>('')

const showPassword = ref<boolean>(false)
const showRepeatPassword = ref<boolean>(false)

const showMessage = ref<boolean>(false)
const message = ref<string>("Something went wrong: wrong email or password")
const messageType = ref<string>('error')

const rules = ref({
          required: (value) => !!value || "This field is required",
          email: (value) => /.+@.+\..+/.test(value) || "Enter a valid email address",
          passwordMatch: (value) => value === password.value || "Passwords must match"
        })

const isFormValid = computed(() => {
    return rules.value.required(firstName.value) === true &&
         rules.value.required(lastName.value) === true &&
         rules.value.required(email.value) === true &&
         rules.value.required(password.value) === true &&
         rules.value.required(repeatPassword.value) === true &&
         rules.value.email(email.value) === true &&
         rules.value.passwordMatch(repeatPassword.value) === true;
});


async function register(){
    try {
        const user = {
            firstName: firstName.value,
            lastName: lastName.value,
            email: email.value,
            password: password.value,
            repeatPassword: repeatPassword.value,
        }
        await axios.put(config["API_URL"] + '/users/registerNewUser', user);
        
        firstName.value = ''
        lastName.value = ''
        email.value = ''
        password.value = ''
        repeatPassword.value = ''

        messageType.value = 'success'
        message.value = 'Registered succesfully'
        showMessage.value = true

    } catch (error) {
        if (error.response) {
            message.value = error.response.data.message || "Failed to register. Please try again.";
        } else {
            message.value = "An unexpected error occurred. Please try again.";
        }
        showMessage.value = true
    }
}
</script>