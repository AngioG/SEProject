<template>
  <div>
    <v-toolbar color="secondary" style="margin-top:3%; margin-bottom:3%" >
      <v-icon icon="mdi-currency-eur" style="margin-left:2%"></v-icon>
      <v-toolbar-title>PURCHASE HISTORY</v-toolbar-title>
    </v-toolbar>
    <v-table>
      <thead>
        <tr>
          <th class="text-left">Purchase date</th>
          <th class="text-left">Cost in euro</th>
          <th class="text-left">Cost in Imagine coins</th>
          <th class="text-left"></th>
        </tr>
      </thead>
      <template v-for="(purchase, index) in purchases" :key="index">
        <tbody>
          <tr>
            <td>{{ formatDate(purchase.date) }}</td>
            <td>€{{ purchase.euroPrice }}</td>
            <td>{{ purchase.imagineCoinPrice }}</td>
            <td>
              <v-icon icon="mdi-information" @click="togglePurchase(index)"></v-icon>
            </td>
          </tr>
          <tr v-if="showInformation[index]">
            <td colspan="4">
              <v-table density="compact">
                <thead>
                  <tr>
                    <th class="text-left">Item name</th>
                    <th class="text-left">Quantity</th>
                    <th class="text-left">Unit price</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(item, i) in purchase.productList" :key="i">
                    <td>{{ item.name }}</td>
                    <td>{{ item.quantity }}</td>
                    <td>€{{ item.price }}</td>
                  </tr>
                </tbody>
              </v-table>
            </td>
          </tr> 
        </tbody>
      </template>
    </v-table>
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
        purchases: [],
        showInformation: [],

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
      },
      togglePurchase(index) {
        this.showInformation[index] = !this.showInformation[index]
      },
      formatDate(isoString) {
        const date = new Date(isoString);
        return date.toLocaleString('en-US', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit',
          hour12: false
        }).replace(',', '');
      }
    }
  };
</script>