<template>
    <div>
        <v-toolbar color="secondary" style="margin-top:3%; margin-bottom:3%" >
            <v-icon icon="mdi-currency-eur" style="margin-left:2%"></v-icon>
            <v-toolbar-title>PURCHASE HISTORY</v-toolbar-title>
        </v-toolbar>
    </div>
    Purchase history:
    {{ purchases }}
</template>

<script>
  import axios from "axios";
  import config from "@/../config";
  import {useAuthStore} from "@/stores/AuthStore";
  import {PermissionStore} from "@/stores/PermissionStore.js";

  export default {
    data() {
      return {
        purchases: [],

        message: null,
        alertType: "success",

        permissionStore : null,
        authStore: null,
      };
    },
    created() {
      this.permissionStore = PermissionStore();
      this.authStore = useAuthStore()

      this.getPurchaseHistory()
    },
    methods: {
      async getPurchaseHistory() {
        try {
          const response = await axios.get(config["API_URL"] + '/users/current/purchases', {headers: this.authStore.authHeader()});
          this.purchases = response.data
        } catch (error) {
          console.error("Error fetching perchases: " + error);
        }
      }
    }
  };
</script>