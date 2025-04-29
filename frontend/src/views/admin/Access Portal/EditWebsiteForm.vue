<template>
    <v-container>
      <v-card class="pa-4" elevation="4">
        <v-card-title>Edit Website</v-card-title>
  
        <v-form ref="form" @submit.prevent="editWebsite">
            <v-btn color="primary" :to="'/admin/accessPortal'">
                back
            </v-btn>

            <v-text-field
                v-model="website.name"
                label="Name"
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
         
            <v-btn
                v-if="this.permissionStore.hasPermission('manage_access_portal')"
                type="submit" color="primary"
                class="mt-3"
                :disabled="!isFormValid">Save changes
            </v-btn>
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
        websiteId: null,
        website: { name: "", description: "", link: ""},
        message: null,
        authStore: null,
        alertType: "success",
        permissionStore: null,
        rules: {
          required: (value) => (!!value || value === 0) || "This field is required"
        },
      };
    },
    created() {
      this.permissionStore = PermissionStore();
      this.permissionStore.isAllowed("manage_access_portal");
      this.authStore = useAuthStore()
      this.websiteId = this.$route.params.id.trim()
      this.getWebsite()
    },
    computed: {
      isFormValid() {
        return this.rules.required(this.website["name"]) === true && this.rules.required(this.website["description"]) === true && this.rules.required(this.website["link"]) === true;
      }
    },
    methods: {
      async getWebsite() {
        try {
          const response = await axios.get(config["API_URL"] + '/websites/' + this.websiteId, {headers: this.authStore.authHeader()});
          this.website = response.data;
        } catch (error) {
          console.error("Error getting website with id ", this.websiteId, ": ", error)
        }
      },
      async editWebsite() {
        try {
            await axios.post(config["API_URL"] + '/websites/edit/' + this.websiteId, this.website, {headers: this.authStore.authHeader()});
            this.message = "Website edited successfully!";
            this.alertType = "success";
            
            // Reset form
            this.getWebsite()
            this.$refs.form.resetValidation();
        } catch (error) {
            this.message = "Failed to edit website. Please try again.";
            this.alertType = "error";
        }
      },
    },
  };
</script>