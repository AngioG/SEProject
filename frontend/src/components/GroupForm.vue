<template>
      <div class="pa-5">
        <h2>Add New Group</h2>
        <v-form ref="form" @submit.prevent="addGroup" class="mt-2">
            
            <v-text-field
                v-model="group.name"
                label="Group Name"
                :rules="[rules.required]"
            ></v-text-field>

          <div class="d-flex justify-space-between">
            <v-btn color="secondary" :to='"/admin/groups"'>
              back
            </v-btn>
            <v-spacer></v-spacer>
            <v-btn type="submit" color="success" class="mt-3">Add Group</v-btn>
          </div>
        </v-form>
  
        <v-alert v-if="message" :type="alertType" class="mt-3">
          {{ message }}
        </v-alert>
      </div>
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