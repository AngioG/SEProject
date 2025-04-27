<template>
    <div>
        <v-toolbar color="secondary" style="margin-top:3%; margin-bottom:3%">
            <v-icon icon="mdi-cog" style="margin-left:2%"></v-icon>
            <v-toolbar-title>ADMIN SETTINGS</v-toolbar-title>
        </v-toolbar>
        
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
    
        
        
        <v-row class="mt-3" dense>
            <v-col cols="6">
                <v-btn color="secondary" block @click="saveSettings" :disabled="!isFormValid">
                    Save changes
                </v-btn>
            </v-col>
            <v-col cols="6">
                <v-btn color="secondary" block to="/admin">
                    Return
                </v-btn>
            </v-col>
        </v-row>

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