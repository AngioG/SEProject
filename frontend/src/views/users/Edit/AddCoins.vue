<template>
  <div>
    <v-toolbar color="secondary" style="margin-top:3%; margin-bottom:3%" >
        <v-icon icon="mdi-currency-eur" style="margin-left:2%"></v-icon>
        <v-toolbar-title>ADD IMAGINECOINS</v-toolbar-title>
    </v-toolbar>

    Enter the amount of Imagine coins you want to add:
    <v-text-field
        v-model="payPalPayment.amount"
        :rules="[rules.required, rules.positive, rules.integer]"
        type="number"
    ></v-text-field>
  
    <v-alert v-if="message" :type="alertType" class="mt-3">
        {{ message }}
    </v-alert>

    <v-btn color="secondary" style="margin-top:3%; width: 100%" @click="createPayment" :disabled="!isFormValid">
      <v-icon icon="mdi-credit-card-outline" style="margin-left:2%"></v-icon>
        Pay with PayPal
    </v-btn>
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
        message: null,
        alertType: "success",
        permissionStore : null,
        authStore: null,
        isFormValid: false,
        checkout: false,
        payPalPayment: {
          amount: 0,
          currency: "EUR",
          method: "paypal",
          intent: "sale",
          description: "Top up imageine coin balance.",
          cancelUrl: config["FRONT_END_URL"] + "/profile/addCoins/cancelled",
          successUrl: config["FRONT_END_URL"] + "/profile/addCoins/success",
        },
        rules: {
          required: (value) => !!value || "This field is required",
          positive: (value) => value > 0 || "The field should be bigger than 0",
          integer: (value) => Number.isInteger(Number(value)) || "This field must be an integer",
        },
      };
    },
    created() {
      this.permissionStore = PermissionStore();
      this.authStore = useAuthStore()

      this.permissionStore.isAllowed("add_money_paypal");
    },
    computed: {
      isFormValid() {
        return this.rules.required(this.payPalPayment.amount) === true && this.rules.positive(this.payPalPayment.amount) === true;
      }
    },
    methods: {
      async createPayment() {
        try {
          console.log("Success URL: ", this.payPalPayment.successUrl)
          console.log("Cancel URL: ", this.payPalPayment.cancelUrl)
          const response = await axios.post(config["API_URL"] + '/paypal/create', this.payPalPayment, {headers: this.authStore.authHeader()});
          if (response.status === 200) {
            console.log("Response: ", response)
            const approvalUrl = response.data;
            window.location.href = approvalUrl;
          } else {
            this.message = "Unexpected response from server.";
            this.alertType = "error";
          }
        } catch (error) {
          console.error("Error creating payment: " + error);
          //window.location.href = config["FRONT_END_URL"] + "/profile/addCoins/error";
        }
      }
    }
  };
</script>