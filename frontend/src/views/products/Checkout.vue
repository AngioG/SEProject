<!--TODO :balance after payment-->
<template>
    <div>
    <v-toolbar color="secondary" style="margin-top:3%; margin-bottom:3%" >
        <v-icon icon="mdi-currency-eur" style="margin-left:2%"></v-icon>
        <v-toolbar-title>CHECKOUT</v-toolbar-title>
        <v-chip variant="tonal" rounded="0" class="mx-4">Your Balance: €{{currentUser.imagineCoinBalance}}</v-chip>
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
                <v-chip variant="outlined" size="x-small" class="ml-2">x{{shoppingProduct.quantity}}</v-chip>
              </div>
              <v-chip class="pl-0" variant="plain" size="small"> Price/Unit €{{ shoppingProduct.product.price.toFixed(2) }}</v-chip>
            </div>

            <div>
              <v-chip variant="text"> €{{(shoppingProduct.quantity * shoppingProduct.product.price).toFixed(2)}}</v-chip>
              <v-btn icon="mdi-delete" rounded="0" variant="tonal" size="small" color="red" @click="removeFromShoppingList(shoppingProduct)" class="ml-2"></v-btn>
            </div>
          </div>
          <v-divider v-if="index < shoppingList.products.length - 1" style="opacity: 0.5;"></v-divider>
        </v-list-item>
      </v-list>

        <v-card class="pa-4 ma-2" elevation="2">
            <div class="d-flex justify-space-between w-100">
                <div>Total: </div>
                <div>€{{ totalShoppingListPrice }}</div>
            </div>
        </v-card>
    
    <v-alert v-if="alertType" :type="alertType" class="mt-3">
        {{ message }}
    </v-alert>

    <v-btn color="secondary" style="margin-top:3%; width: 100%" @click="finishCheckout" :disabled="totalShoppingListPrice <= 0.00">
        Pay with Imagine coin
    </v-btn>
  </div>
</template>

<script setup lang="ts">

import axios from "axios";
import config from "@/../config";
import {useAuthStore} from "@/stores/AuthStore";
import {PermissionStore} from "@/stores/PermissionStore.js";
import {computed, onMounted, ref} from "vue";
import {User} from "@/models/User.js";
import {ShoppingList} from "@/models/ShoppingList";
import {ShoppingListProduct} from "@/models/ShoppingListProduct";

const authStore = useAuthStore();
const permissionStore = PermissionStore();
const shoppingList = ref<ShoppingList>(new ShoppingList(0, new Array<ShoppingListProduct>()));
const alertType = ref<string>("");
const message = ref<string>("");
const currentUser = ref<User>(new User(0, "", "", "", 0));

const totalShoppingListPrice = computed(() => {
  return shoppingList.value.products.reduce((total, item) => {
    return total + (item.product.price * item.quantity);
  }, 0).toFixed(2);
});

onMounted(() => {
  refresh();
});

async function refresh()
{
  await fetchShoppingList();
  await getUser();
}

async function getUser()
{
  const res = await axios.get(config["API_URL"] + "/users/current", {headers: authStore.authHeader()}).catch(err => {console.log(err); authStore.logout()});
  if(res && res.data && res.status === 200) currentUser.value = res.data;
}

async function finishCheckout()
{
  // Remove the correct amount of imagine coins from the user that is logged-in
  try {
    await axios.post(config["API_URL"] + '/users/removeCoins/' + totalShoppingListPrice.value,
        {},
        {headers: authStore.authHeader()});
  } catch (error) {
    if (error.response) {
      if (error.response.status === 400) {
        message.value = "You do not have enough coins to complete this purchase. Add to your balance and try again.";
        alertType.value = "error"
      } else {
        console.error("Unexpected error: ", error.response.data);
      }
    } else {
      console.error("Network or server error: ", error);
    }
    // Stop the checkout if the user does not have enough balance
    return
  }

  // Remove all items from the shopping list
  try {
    await axios.delete(config["API_URL"] + '/shopping-list/removeAll', {headers: authStore.authHeader()});
  } catch (error) {
    console.error("Error deleting all products: ", error)
  }
  await refresh()
  message.value = "Payment successful"
  alertType.value = "success"

  window.location.href = "/products"
}

async function fetchShoppingList()
{
  try {
    const response = await axios.get(config["API_URL"] + "/shopping-list/" + permissionStore.UserID,  {headers: authStore.authHeader()})
    shoppingList.value = response.data;
  } catch(error) {
    console.error("Error fetching shopping list products:", error)
  }
}

async function removeFromShoppingList(product: ShoppingListProduct) {
  await axios
      .delete(config["API_URL"] +'/shopping-list/remove/' + permissionStore.UserID + '/' + product.id, { headers: authStore.authHeader() })
      .then(() => {
        fetchShoppingList();
      })
      .catch((error) => console.error('Error deleting shopping list:', error));
}
</script>
