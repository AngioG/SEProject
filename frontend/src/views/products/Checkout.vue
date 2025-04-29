<template>
  <v-card elevation="4" class="pa-4">
    <div v-if="!paymentCompleted">
    <v-toolbar flat color="primary" dark class="rounded mb-4">
      <v-icon icon="mdi-currency-eur" style="margin-left:2%"></v-icon>
      <v-toolbar-title>CHECKOUT</v-toolbar-title>
      <v-chip variant="tonal" rounded="0" class="mx-4">
        Your Balance: {{ currentUser.imagineCoinBalance }}
      </v-chip>
    </v-toolbar>

      <h2 class="mt-4 text-center">Shopping List</h2>
      <v-list>
        <v-list-item v-for="(shoppingProduct, index) in shoppingList.products" :key="index" class="ma-2">
          <div class="d-flex justify-space-between">
            <div>
              <div class="d-flex justify-space-between">
                <v-list-item-title class="text-truncate">
                  {{ shoppingProduct.product.name }}
                </v-list-item-title>
                <v-chip variant="outlined" size="x-small" class="ml-2">x{{ shoppingProduct.quantity }}</v-chip>
              </div>
              <v-chip class="pl-0" variant="plain" size="small">
                Price/Unit {{ ((productPrices[shoppingProduct.product.id] ?? 0) * conversion_rate).toFixed(2)}} (€{{ (productPrices[shoppingProduct.product.id] ?? 0).toFixed(2) }})
              </v-chip>
            </div>

            <div>
              <v-chip variant="text">
                {{ (shoppingProduct.quantity * conversion_rate * (productPrices[shoppingProduct.product.id] ?? 0)).toFixed(2) }}
                (€{{ (shoppingProduct.quantity * (productPrices[shoppingProduct.product.id] ?? 0)).toFixed(2) }})
              </v-chip>
              <v-btn
                  icon="mdi-delete"
                  rounded="lg"
                  size="x-small"
                  color="red"
                  @click="removeFromShoppingList(shoppingProduct)"
                  class="ml-2"></v-btn>
            </div>
          </div>
          <v-divider v-if="index < shoppingList.products.length - 1" style="opacity: 0.5;"></v-divider>
        </v-list-item>
      </v-list>

      <v-card class="pa-4 ma-2" elevation="2" color="tertiary">
        <div class="d-flex justify-space-between w-100">
          <div>Total: </div>
          <div>{{ parseFloat(totalShoppingListPrice.toFixed(2)) * conversion_rate }} (€{{ totalShoppingListPrice.toFixed(2) }})</div>
        </div>
      </v-card>

      <v-alert v-if="alertType" :type="alertType" class="mt-3">
        {{ message }}
      </v-alert>

      <v-btn color="secondary" style="margin-top:3%; width: 100%" @click="finishCheckout" :disabled="totalShoppingListPrice <= 0.00">
        Pay with Imagine coin
      </v-btn>
    </div>

    <div v-else class="text-center mt-8">
      <h2>Payment completed successfully</h2>
      <v-icon icon="mdi-check-circle" size="80" color="green" class="my-4"></v-icon>
      <p>Thank you for your purchase. You can now return to the product page.</p>
      <v-btn color="secondary" class="mt-4" @click="goToProducts">Go back to products</v-btn>
    </div>
  </v-card>
</template>

<script setup lang="ts">
import axios from "axios";
import config from "@/../config";
import { useAuthStore } from "@/stores/AuthStore";
import { PermissionStore } from "@/stores/PermissionStore.js";
import { computed, onMounted, ref } from "vue";
import { User } from "@/models/User.js";
import { ShoppingList } from "@/models/ShoppingList";
import { ShoppingListProduct } from "@/models/ShoppingListProduct";

const authStore = useAuthStore();
const shoppingList = ref<ShoppingList>(new ShoppingList(0, new Array<ShoppingListProduct>()));
const alertType = ref<"error" | "success" | "info" | "warning" | "">("");
const message = ref<string>("");
const currentUser = ref<User>(new User(0, "", "", "", 0));
const paymentCompleted = ref<boolean>(false);
const productPrices = ref<Record<number, number>>({});
const permissionStore = PermissionStore();
const conversion_rate = ref<number>();
permissionStore.isAllowed("buy_products");

const totalShoppingListPrice = computed(() => {
  return shoppingList.value.products.reduce((total, item) => {
    const price = productPrices.value[item.product.id] ?? 0;
    return total + (price * item.quantity);
  }, 0);
});

onMounted(() => {
  permissionStore.isAllowed("buy_products");
  refresh();
});

async function refresh() {
  await fetchShoppingList();
  await getUser();
  await getConversionRate();
}

async function getUser() {
  const res = await axios.get(config["API_URL"] + "/users/current", { headers: authStore.authHeader() }).catch(err => {
    console.log(err);
    authStore.logout();
  });
  if (res && res.data && res.status === 200) currentUser.value = res.data;
}

async function finishCheckout() {
  try {
    await axios.post(
        config["API_URL"] + `/shopping-list/checkout/${permissionStore.UserID}?total=${totalShoppingListPrice.value * conversion_rate.value}`,
        {},
        { headers: authStore.authHeader() }
    );

    await refresh();
    message.value = "Payment successful";
    alertType.value = "success";
    paymentCompleted.value = true;
  } catch (error) {
    if (error.response) {
      if (error.response.status === 400) {
        message.value = error.response.data || "Error during checkout";
        alertType.value = "error";
      } else {
        console.error("Unexpected error: ", error.response.data);
      }
    } else {
      console.error("Network or server error: ", error);
    }
  }
}

async function fetchShoppingList() {
  try {
    const response = await axios.get(config["API_URL"] + "/shopping-list/" + permissionStore.UserID, {
      headers: authStore.authHeader()
    });
    shoppingList.value = response.data;
    for (const item of shoppingList.value.products) {
      await fetchProductPrice(item.product.id);
    }
  } catch (error) {
    console.error("Error fetching shopping list products:", error);
  }
}

async function fetchProductPrice(productId: number) {
  await axios
      .get(config["API_URL"] + `/products/${productId}/price`, { headers: authStore.authHeader() })
      .then((response) => {
        productPrices.value[productId] = response.data;
      })
      .catch((error) => {
        console.error(`Error fetching price for product ${productId}:`, error);
        productPrices.value[productId] = 0;
      });
}

async function removeFromShoppingList(product: ShoppingListProduct) {
  await axios
      .delete(config["API_URL"] + "/shopping-list/remove/" + permissionStore.UserID + "/" + product.id, {
        headers: authStore.authHeader()
      })
      .then(() => {
        fetchShoppingList();
      })
      .catch(error => console.error("Error deleting shopping list:", error));
}

function goToProducts() {
  window.location.href = "/products";
}

async function getConversionRate() {
  try {
    const response = await axios.get(config["API_URL"] + '/paypal/conversion_rate', {headers: authStore.authHeader()});
    conversion_rate.value = response.data
    console.log("Conversion rate: ", response.data)
  } catch (error) {
    console.error("Error fetching conversion rate: " + error);
  }
}
</script>