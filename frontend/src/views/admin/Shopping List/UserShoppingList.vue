<template>
  <v-card elevation="4" class="pa-4">
    <v-toolbar flat color="primary" dark class="rounded mb-4">
      <v-icon icon="mdi-cart-outline" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Edit Shopping lists</v-toolbar-title>
    </v-toolbar>

    <div class="d-flex justify-space-between">
      <v-btn
          class="mr-4" color="secondary"
          @click="router.push('/admin/shoppingList')">
        Back
      </v-btn>
      <v-spacer></v-spacer>
      <v-btn class="mr-4" color="primary" @click="goToProductsPage">
        <v-icon icon="mdi-plus"></v-icon>
        Add product from the stock
      </v-btn>
      <v-btn color="primary" @click="goToThirdPartyPage">
        <v-icon icon="mdi-plus"></v-icon>
        Add third party product
      </v-btn>
    </div>

  <v-table density="comfortable" height="50%">
    <thead>
    <tr>
      <th class="text-left">
        Product
      </th>
      <th class="text-left">
        Description
      </th>
      <th class="Items">
        Quantity
      </th>
      <th class="Items text-right">
        Actions
      </th>
    </tr>
    </thead>
    <tbody>
    <tr
        v-for="prod in shoppingList.products"
    >
      <td>{{ prod.product.name }}</td>
      <td>{{ prod.product.description.length < 30
          ? prod.product.description
          : prod.product.description.substring(0, 30) + "..."}}</td>
      <td>{{ prod.quantity }}</td>
      <td class="text-right">
        <v-btn size="small" color="green" @click="add(prod.id)" style="margin-right:2%">
          <v-icon icon="mdi-plus"></v-icon>
        </v-btn>
        <v-btn size="small" color="error" @click="minus(prod.id)" style="margin-right:2%">
          <v-icon icon="mdi-minus"></v-icon>
        </v-btn>
        <v-btn size="small" color="red" @click="remove(prod.id)">
          <v-icon icon="mdi-delete"></v-icon>
        </v-btn>
      </td>
    </tr>
    </tbody>
  </v-table>
  </v-card>
</template>

<script setup lang="ts">
import axios from "axios";
import config from "../../../../config.js";
import {useAuthStore} from "@/stores/AuthStore.js";
import {ref} from "vue";
import {ShoppingList} from '@/models/ShoppingList.js';
import {ShoppingListProduct} from '@/models/ShoppingListProduct';
import {PermissionStore} from "@/stores/PermissionStore.js";
import router from "@/router";
import {useRoute} from "vue-router";

const route = useRoute()
const authStore = useAuthStore();
const permissionStore = PermissionStore()
permissionStore.isAllowed("manage_shopping_list")

const shoppingList = ref<ShoppingList>(new ShoppingList(0, new Array<ShoppingListProduct>()));

async function init()
{
  await axios.get(config["API_URL"] + '/shopping-list/' + route.params.id,{headers: authStore.authHeader()})
      .then(res => {
        shoppingList.value = res.data;
      })
}
init()

function goToThirdPartyPage()
{
  router.push("/admin/products/thirdPartyProduct/" + route.params.id);
}
function goToProductsPage()
{
  router.push("/admin/shoppingList/" + route.params.id + "/addProduct");
}


async function add(productId: number) {
  await axios.post(config["API_URL"] + '/shopping-list/add/' + permissionStore.UserID + "/" + productId, {}, {headers: authStore.authHeader()})
      .then(res => {
        shoppingList.value.products.forEach(product => {
          if(product.id == productId) {
            product.quantity++;
          }
        });
      })
}

async function minus(productId: number) {
  await axios.delete(config["API_URL"] + '/shopping-list/remove/' + permissionStore.UserID + "/" + productId, {headers: authStore.authHeader()})
      .then(res => {
        let remove = -1;
        shoppingList.value.products.forEach(product => {
          if(product.id == productId) {
            product.quantity--;
            if (product.quantity <= 0)
              remove = shoppingList.value.products.indexOf(product);
          }
        });
        if(remove >= 0){
          shoppingList.value.products.splice(remove, 1);
        }
      })
}

async function remove(productId: number) {
  await axios.delete(config["API_URL"] + '/shopping-list/delete/' + permissionStore.UserID + "/" + productId, {headers: authStore.authHeader()})
      .then(res => {
        let remove = -1;
        shoppingList.value.products.forEach(product => {
          if(product.id == productId) {
              remove = shoppingList.value.products.indexOf(product);
          }
        });
        if(remove >= 0){
          shoppingList.value.products.splice(remove, 1);
        }
      })
}
</script>