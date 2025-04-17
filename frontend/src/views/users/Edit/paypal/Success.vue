<template>
    <div>
      <v-alert v-if="message" :type="alertType" class="mt-3">
        {{ message }}
      </v-alert>
    </div>
  </template>
  
<script>
    import axios from "axios";
    import { useAuthStore } from "@/stores/AuthStore";
    import config from "@/../config";
    import {PermissionStore} from "@/stores/PermissionStore.js";

    const permissionStore = PermissionStore();
    permissionStore.isAllowed("add_money_paypal");

    export default {
        data() {
            return {
                message: "Processing payment...",
                alertType: "info",
                authStore: null,
            };
        },
        async created() {
            this.authStore = useAuthStore();

            const urlParams = new URLSearchParams(window.location.search);
            const paymentId = urlParams.get("paymentId");
            const payerId = urlParams.get("PayerID");

            if (paymentId && payerId) {
                try {
                    const response = await axios.post(config["API_URL"]+ "/paypal/payment/success/" + paymentId + "/" + payerId,
                    {},
                    { headers: this.authStore.authHeader() });
                
                    if (response.status === 200) {
                        this.message = "Payment successful! Your ImagineCoins have been added.";
                        this.alertType = "success";
                    } else {
                        this.message = "Payment failed. Please try again.";
                        this.alertType = "error";
                    }
                } catch (error) {
                    console.error("Error processing payment: ", error);
                    this.message = "An error occurred while confirming the payment.";
                    this.alertType = "error";
                }
            } else {
                this.message = "Missing payment information. Please try again.";
                this.alertType = "error";
            }
        },
    }
</script>
  