<template>
    <v-container>
      <v-card class="pa-4" elevation="4">
        <v-card-title>Add New Group</v-card-title>
  
        <v-form ref="form" @submit.prevent="addGroup">
            <v-btn color="primary" :to='"/admin/groups"'>
            back
            </v-btn>
            
            <v-text-field
                v-model="group.name"
                label="Group Name"
                :rules="[rules.required]"
            ></v-text-field>
                     
            <v-btn type="submit" color="primary" class="mt-3">Add Group</v-btn>
        </v-form>
  
        <v-alert v-if="message" :type="alertType" class="mt-3">
          {{ message }}
        </v-alert>
      </v-card>
    </v-container>
</template>-->
  
<script>
  import axios from "axios";
  import config from "@/../config";
  import {useAuthStore} from "@/stores/AuthStore";
  
  export default {
    data() {
      return {
        group: {name: ""},
        authStore: null,
        message: null,
        alertType: "success",
        rules: {
          required: (value) => !!value || "This field is required",
          email: (value) => /.+@.+\..+/.test(value) || "Enter a valid email address",
          integer: (value) => Number.isInteger(Number(value)) || "The coin balance must be an integer"
        },
      };
    },
    created() {
      this.authStore = useAuthStore();
    },
    methods: {
      async addGroup() {
        try {
            console.log("New group: ", this.group)
            await axios.put(config["API_URL"] + '/groups/new', this.group, {headers: this.authStore.authHeader()});
            this.message = "Group added successfully!";
            this.alertType = "success";
            
            // Reset form
            this.group = {name: ""};
            this.$refs.form.resetValidation();
        } catch (error) {
            this.message = "Failed to add user. Please try again.";
            this.alertType = "error";
        }
      },
    },
  };
</script>