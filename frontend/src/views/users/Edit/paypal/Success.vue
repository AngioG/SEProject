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

    export default {
        data() {
            return {
                currentUserId: null,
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

            const res = await axios.get(config["API_URL"] + "/users/current", {headers: this.authStore.authHeader()});
            if(res && res.data && res.status === 200) {
                this.currentUserId = res.data.id;
            }
            console.log("User id: ", this.currentUserId)

            if (paymentId && payerId) {
                try {
                    const response = await axios.post(config["API_URL"]+ "/paypal/payment/success/" + this.currentUserId + "/" + paymentId + "/" + payerId,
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
  