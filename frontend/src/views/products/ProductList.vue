<template>
  <v-snackbar v-model="snackbarSuccess" color="success" timeout="2000">
    {{ saveMessage }}
  </v-snackbar>
  <v-snackbar v-model="snackbarError" color="error" timeout="2000">
    {{ errorMessage }}
  </v-snackbar>
  <v-container>
    <v-toolbar color="primary">
      <v-toolbar-title>Available Products</v-toolbar-title>
      <v-spacer></v-spacer>
      <v-btn color="secondary" @click="showShoppingList = !showShoppingList" class="mr-4">
        Shopping List ({{ shoppingList.products ?shoppingList.products.length : "O" }})
      </v-btn>
    </v-toolbar>

    <v-card class="mt-4">
      <v-table>
        <thead>
        <tr>
          <th class="text-left">Product Name</th>
          <th class="text-left">Description</th>
          <th class="text-left">Price</th>
          <th class="text-right">Add to cart</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="product in products" :key="product.id">
          <td>{{product.name}}</td>
          <td>{{product.description}}</td>
          <td>{{ product.price !== 0 ? `€${product.price.toFixed(2)}` : 'Out of stock' }}</td>
          <td class="text-right">
            <v-btn icon="mdi-cart-plus" size="small" rounded="sm" v-if="product.price !== 0" color="success" @click="addToShoppingList(product)"></v-btn>
          </td>
        </tr>
        </tbody>
      </v-table>
    </v-card>


    <v-navigation-drawer v-model="showShoppingList" right temporary>
      <h2 class="mt-4 text-center">Shopping List</h2>
      <v-list>
        <v-list-item v-for="(shoppingProduct, index) in shoppingList.products" :key="index" class="ma-2">
          <v-list-item-title class="text-truncate">
            {{ shoppingProduct.product.name }}
          </v-list-item-title>
          <div class="d-flex justify-space-between mb-2">
            <v-list-item-subtitle>€{{ shoppingProduct.product.price }}</v-list-item-subtitle>
            <v-btn variant="tonal" size="x-small" color="red" @click="removeFromShoppingList(shoppingProduct)" class="ml-2">
              Remove
            </v-btn>
          </div>
          <v-divider style="opacity: 0.5;"></v-divider>

        </v-list-item>
      </v-list>


      <div class="pl-4 pr-4 pb-4">
        <v-btn block color="success" variant="elevated" to="/products/checkout">Checkout</v-btn>
      </div>

    </v-navigation-drawer>
  </v-container>
</template>

<script setup lang="ts">
import axios from "axios";
import config from "../../../config.js";
import {useAuthStore} from "@/stores/AuthStore";
import {ShoppingList} from "@/models/ShoppingList.js";
import {Product} from "@/models/Product.js";
import {ref} from "vue";
import {ShoppingListProduct} from "@/models/ShoppingListProduct";

const authStore = useAuthStore();
const products = ref<Product[]>([]);
const shoppingList = ref<ShoppingList>(new ShoppingList(0, new Array<ShoppingListProduct>()));
const showShoppingList = ref<boolean>(false);
const saveMessage = ref<string>("");
const errorMessage = ref<string>("");
const snackbarError = ref<boolean>(false);
const snackbarSuccess = ref<boolean>(false);



fetchProducts();
fetchShoppingList();

async function fetchProducts()
{
  await axios.get(config["API_URL"] + "/api/products", {headers: authStore.authHeader()})
      .then((response) => {
        products.value = response.data;
        console.log(response.data)
      })
      .catch ((error) => console.error("Error fetching products:", error))

}

async function addToShoppingList(product)
{
  await axios.post(config["API_URL"] + "/shopping-list/add/" + product.id, {}, {headers: authStore.authHeader()})
      .then(() =>
      {
        fetchShoppingList();

        // shoppingList.products.value.push(product);
        saveMessage.value = `Successfully added "${product.name}" to the shopping list`;
        snackbarSuccess.value = false;
        // Wait 100ms, so it looks better
        setTimeout(() => {
          snackbarSuccess.value = true;
        }, 100);

      })
      .catch((error) => console.error("Error updating shopping list:", error))
}

async function removeFromShoppingList(product)
{
  await axios.delete(config["API_URL"] + "/shopping-list/remove/" + product.id,  {headers: authStore.authHeader()})
      .then(() =>
      {
        console.log("deleting=" + product.id);
        fetchShoppingList();
      })
      .catch((error) => console.error("Error deleting shopping list:", error))


}

async function fetchShoppingList()
{
  await axios.get(config["API_URL"] + "/shopping-list",  {headers: authStore.authHeader()})
      .then((response) =>
      {
        console.log(response.data);
        shoppingList.value = response.data;
      })
      .catch((error) => console.error("Error fetching shopping list:", error))
}
</script>