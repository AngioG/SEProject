<template>
  <v-card elevation="4" class="pa-4">
    <v-toolbar flat color="primary" dark class="rounded mb-4">
      <v-icon icon="mdi-cog" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Admin Settings</v-toolbar-title>
    </v-toolbar>
    <div class="mb-4">
      <v-btn
          style="height: inherit"
          :to="'/admin'"
          color="secondary"
          class="mr-2 py-1">
        <v-icon icon="mdi-arrow-left"></v-icon>
      </v-btn>
      <v-btn
          style="height: inherit"
          color="tertiary"
          @click="saveSettings" :disabled="!isFormValid"
          class="mr-2 py-1">
        <v-icon class="mr-2" icon="mdi-content-save"></v-icon>
        Save
      </v-btn>
    </div>
        <div v-if="showInfo">
            Change how much €1 is worth in Imaginecoins. Currently €1 is worth {{ conversion_rate }} Imaginecoins.
        </div>
        <v-text-field
            label="Conversion rate"
            v-model="conversion_rate"
            :rules="[rules.required, rules.positive]"
            dense
            hide-details="auto"
        >  
            <template #append>
                <v-icon small @click="showInfo = !showInfo">
                  mdi-information
                </v-icon>
            </template>
        </v-text-field>

        <v-alert v-if="message" :type="alertType" class="mt-3">
            {{ message }}
        </v-alert>
  </v-card>
</template>


<script>
    import axios from "axios";
    import config from "@/../config";
    import {useAuthStore} from "@/stores/AuthStore";
    import {PermissionStore} from "@/stores/PermissionStore.js";

    export default {
        data() {
            return {
                conversion_rate: 1,
                isFormValid: false,
                showInfo: false,
                message: "",
                alertType: "",
                rules: {
                  required: (value) => !!value || "This field is required",
                  positive: (value) => value > 0 || "The field should be bigger than 0",
                },
            };
        },
        created() {
          this.permissionStore = PermissionStore();
          this.authStore = useAuthStore()
          this.permissionStore.isAllowed("add_money_paypal");

          this.getSettings()
        },
        computed: {
            isFormValid() {
              return this.rules.required(this.conversion_rate) === true && this.rules.positive(this.conversion_rate) === true;
            }
        },
        methods: {
            async saveSettings() {
                try {
                    await axios.post(config["API_URL"] + '/paypal/conversion_rate/' + this.conversion_rate, {}, {headers: this.authStore.authHeader()});
                    this.message = "Saved changes"
                    this.alertType = "success"
                } catch (error) {
                    console.error("Error creating payment: " + error);
                    this.message = "Failed to save changes"
                    this.alertType = "error"
                }
            },
            async getSettings() {
                try {
                    const response = await axios.get(config["API_URL"] + '/paypal/conversion_rate', {headers: this.authStore.authHeader()});
                    this.conversion_rate = response.data
                } catch (error) {
                    console.error("Error fetching conversion rate: " + error);
                }
            }
        }
    }
</script>