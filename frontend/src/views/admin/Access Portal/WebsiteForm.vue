<template>
    <v-container>
      <v-card class="pa-4" elevation="4">
        <v-card-title>Add New Website</v-card-title>
  
        <v-form ref="form" @submit.prevent="addWebsite">
            <v-btn color="primary" :to="'/admin/accessPortal'">
            back
            </v-btn>
            
            <v-text-field
                v-model="website.name"
                label="Website name"
                :rules="[rules.required]"
            ></v-text-field>

            <v-text-field
                v-model="website.description"
                label="Website description"
                :rules="[rules.required]"
            ></v-text-field>
            
            <v-text-field
                v-model="website.link"
                label="Website link"
                :rules="[rules.required]"
            ></v-text-field>
         
            <v-btn type="submit" color="primary" class="mt-3" :disabled="!isFormValid">Add Website</v-btn>
        </v-form>

        <v-alert v-if="message" :type="alertType" class="mt-3">
          {{ message }}
        </v-alert>
      </v-card>
    </v-container>
</template>
  
<script>
import axios from "axios";
import config from "@/../config";
import {useAuthStore} from "@/stores/AuthStore";
import {PermissionStore} from "@/stores/PermissionStore.js";

export default {
    data() {
      return {
        website: {
                name: "",
                description: "",
                link: ""
        },
        message: null,
        alertType: "success",
        rules: {
          required: (value) => (!!value || value === 0) || "This field is required",
        },
        authStore: null,
        permissionStore: null,
      };
    },
    created() {
      this.authStore = useAuthStore();
      this.permissionStore = PermissionStore()
      this.permissionStore.isAllowed("manage_access_portal")
    },
    computed: {
      isFormValid() {
        return this.rules.required(this.website["name"]) === true && this.rules.required(this.website["description"]) === true && this.rules.required(this.website["link"]) === true;
      }
    },
    methods: {
      async addWebsite() {
        try {
            await axios.put(config["API_URL"] + '/websites/new', this.website, {headers: this.authStore.authHeader()});
            this.message = "Website added successfully!";
            this.alertType = "success";
            
            // Reset form
            this.website = {
                name: "",
                description: "",
                link: ""
            };
            this.$refs.form.resetValidation();
        } catch (error) {
            this.message = "Failed to add website. Please try again.";
            this.alertType = "error";
        }
      },
    },
  };
</script>