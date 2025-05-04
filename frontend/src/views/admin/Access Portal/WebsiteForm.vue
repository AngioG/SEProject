<template>
  <div class="pa-5">
    <h2>Add New Website</h2>
        <v-form ref="form" @submit.prevent="addWebsite">
            <v-text-field
                v-model="website.name"
                label="Website name"
                :rules="[rules.required]"
                class="mt-2"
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

          <div class="d-flex justify-space-between">
            <v-btn
                color="secondary"
                to="/admin/accessPortal"
            >
              Back
            </v-btn>
            <v-spacer></v-spacer>
            <v-btn
                type="submit"
                color="success"
                :disabled="!isFormValid"
            >
              Save
            </v-btn>
          </div>
        </v-form>

        <v-alert v-if="message" :type="alertType" class="mt-3">
          {{ message }}
        </v-alert>
  </div>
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