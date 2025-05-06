<template>
    <v-snackbar v-model="snackbarSuccess" color="success" timeout="2000">
      {{ saveMessage }}
    </v-snackbar>
    <v-snackbar v-model="snackbarError" color="error" timeout="2000">
      {{ errorMessage }}
    </v-snackbar>

    <v-card elevation="4" class="pa-4">
      <v-toolbar flat color="primary" dark class="rounded mb-4">
        <v-icon icon="mdi-shopping" style="margin-left:2%"></v-icon>
        <v-toolbar-title>Available Products</v-toolbar-title>
        <v-spacer></v-spacer>
        <v-btn
            v-if="permissionStore.hasPermission('buy_products') && !admin"
            class="mr-4"
            color="secondary"
            variant="flat"
            @click="showShoppingList = !showShoppingList">
          Shopping List ({{ shoppingList.products ? totalShoppingListQuantity : 0 }})
        </v-btn>
        <v-btn
            class="mr-4" color="white"
            variant="outlined"
            @click="router.back()"
            v-if="admin">
          Back
        </v-btn>
      </v-toolbar>

      <v-row class="mb-0" align="center" justify="space-between">
        <v-col cols="12" sm="6">
          <v-text-field
              v-model="searchName"
              label="Search by name"
              prepend-inner-icon="mdi-magnify"
              clearable
              @click:clear="searchName = ''"
          ></v-text-field>
        </v-col>

        <v-col cols="12" sm="6">
          <v-select
              v-model="selectedTags"
              :items="allTags"
              item-title="name"
              item-value="id"
              label="Filter by tags"
              multiple
              clearable
              prepend-inner-icon="mdi-tag"
              @click:clear="selectedTags = []"
          />
        </v-col>
      </v-row>
      <div class="text-right mx-4 mb-2" v-if="!admin">
        <v-chip variant="tonal" rounded="0">Your Balance: {{ currentUser.imagineCoinBalance }}</v-chip>
      </div>
      <v-table>
        <thead>
        <tr>
          <th class="text-left">Product Name</th>
          <th class="text-left">Description</th>
          <th class="text-left">Price</th>
          <th v-if="permissionStore.hasPermission('buy_products')"
              class="text-right">Add to cart</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="product in filteredProducts" :key="product.id">
          <td>
            <RouterLink :to="`/products/${product.id}`" class="text-decoration-none text-primary">
              {{ product.name }}
            </RouterLink>
          </td>
          <td>{{ product.description }}</td>
          <td>
            <span v-if="(productPrices[product.id] ?? 0) > 0">
              {{ ((productPrices[product.id] ?? 0) * conversion_rate).toFixed(2) }} (€{{ productPrices[product.id] }})
            </span>
            <span v-else>
              Out of stock
            </span>
          </td>
          <td class="text-right" v-if="(productPrices[product.id] ?? 0) > 0 && permissionStore.hasPermission('buy_products')">
            <v-btn
                icon="mdi-cart-plus"
                size="small"
                rounded="lg"
                v-if="!admin"
                color="success"
                @click="addToShoppingList(product)"
            ></v-btn>
            <v-btn
                icon="mdi-plus"
                size="small"
                rounded="lg"
                v-else
                color="success"
                @click="addToUserShoppingList(product)"
            ></v-btn>
          </td>
        </tr>
        </tbody>
      </v-table>
    </v-card>

    <v-navigation-drawer v-model="showShoppingList" right temporary>
      <h2 class="mt-4 text-center">Shopping List</h2>
      <v-list>
        <v-list-item v-for="(shoppingProduct, index) in shoppingList.products" :key="index" class="ma-2">
          <div class="d-flex justify-space-between">
            <v-list-item-title class="text-truncate">
              {{ shoppingProduct.product.name }}
            </v-list-item-title>
            <v-chip variant="outlined" size="x-small" class="ml-2">x{{ shoppingProduct.quantity }}</v-chip>
          </div>
          <div class="d-flex justify-space-between mb-2">
            <v-list-item-subtitle>{{ ((productPrices[shoppingProduct.product.id] ?? 0)*conversion_rate).toFixed(2) }} (€{{ productPrices[shoppingProduct.product.id] }})</v-list-item-subtitle>
            <v-btn variant="tonal" size="x-small" color="red" @click="removeFromShoppingList(shoppingProduct)" class="ml-2">
              Remove
            </v-btn>
          </div>
          <v-divider v-if="index < shoppingList.products.length - 1" style="opacity: 0.5;"></v-divider>
        </v-list-item>
      </v-list>

      <v-card variant="elevated" class="ml-3 mr-3 px-4">
        <div class="d-flex justify-space-between mt-4 mb-1">
          <p class="body-1 font-weight-bold">Total:</p>
          <v-chip label color="green" text-color="white" class="body-1 font-weight-bold">
            {{ parseFloat(totalShoppingListPrice) * conversion_rate }} (€{{ totalShoppingListPrice }})
          </v-chip>
        </div>
        <div class="pb-4">
          <v-btn block color="success" variant="elevated" to="/products/checkout" :disabled="totalShoppingListQuantity === 0">
            Checkout
          </v-btn>
        </div>
      </v-card>
    </v-navigation-drawer>
</template>

<script setup lang="ts">
import api from '@/axios';
import { useAuthStore } from '@/stores/AuthStore';
import { ShoppingList } from '@/models/ShoppingList.js';
import { Product } from '@/models/Product.js';
import { ShoppingListProduct } from '@/models/ShoppingListProduct';
import { computed, onMounted, ref } from 'vue';
import {RouterLink, useRoute} from 'vue-router';
import config from "../../../config";
import { PermissionStore } from "@/stores/PermissionStore";
import axios from "axios";
import { User } from "@/models/User";
import router from "@/router";

const authStore = useAuthStore();
const route = useRoute()
const permissionStore = PermissionStore();
permissionStore.isAllowed('see_products')

const products = ref<Product[]>([]);
const productPrices = ref<Record<number, number>>({});
const allTags = ref<any[]>([]);
const searchName = ref<string>('');
const shoppingList = ref<ShoppingList>(new ShoppingList(0, new Array<ShoppingListProduct>()));
const showShoppingList = ref<boolean>(false);
const saveMessage = ref<string>('');
const errorMessage = ref<string>('');
const snackbarError = ref<boolean>(false);
const snackbarSuccess = ref<boolean>(false);
const selectedTags = ref<number[]>([]);
const currentUser = ref<User>(new User(0, "", "", "", 0));
const admin = ref<boolean>(false);
const conversion_rate = ref<number>(1);

const filteredProducts = computed(() => {
  return products.value.filter((product) => {
    const matchName = product.name.toLowerCase().includes(searchName.value.toLowerCase());
    const matchTags =
        selectedTags.value.length === 0 ||
        (product.tags && selectedTags.value.every(tagId =>
            product.tags.some((tag: any) => tag.id === tagId)
        ));
    return matchName && matchTags;
  });
});

const totalShoppingListPrice = computed(() => {
  return (shoppingList.value.products ?? []).reduce((total, item) => {
    const price = productPrices.value[item.product.id] || 0;
    return total + (price * item.quantity);
  }, 0).toFixed(2);
});

const totalShoppingListQuantity = computed(() => {
  return (shoppingList.value.products ?? []).reduce((total, item) => {
    return total + item.quantity;
  }, 0);
});

onMounted(() => {
  admin.value = route.name === "Products to List";
  if(admin.value)
    permissionStore.isAllowed("manage_shopping_list");
  fetchProducts();
  fetchTags();
  fetchShoppingList();
  getUser();
  getConversionRate();
});

async function fetchProducts() {
  await api
      .get(config["API_URL"] + '/products', { headers: authStore.authHeader() })
      .then(async (response) => {
        products.value = response.data;
        for (const product of products.value) {
          await fetchProductPrice(product.id);
        }
      })
      .catch((error) => console.error('Error fetching products:', error));
}

async function fetchProductPrice(productId: number) {
  await api
      .get(config["API_URL"] + `/products/${productId}/price`, { headers: authStore.authHeader() })
      .then((response) => {
        productPrices.value[productId] = response.data;
      })
      .catch((error) => {
        console.error(`Error fetching price for product ${productId}:`, error);
        productPrices.value[productId] = 0;
      });
}

async function getUser() {
  const res = await axios.get(config["API_URL"] + "/users/current", { headers: authStore.authHeader() }).catch(err => { console.log(err); authStore.logout(); });
  if (res && res.data && res.status === 200) currentUser.value = res.data;
}

async function fetchTags() {
  await api
      .get(config["API_URL"] + '/tags', { headers: authStore.authHeader() })
      .then((response) => {
        allTags.value = response.data;
      })
      .catch((error) => console.error('Error fetching tags:', error));
}

async function addToShoppingList(product: Product) {
  await api
      .post(config["API_URL"] + '/shopping-list/add/' + permissionStore.UserID + '/' + product.id, {}, { headers: authStore.authHeader() })
      .then(() => {
        fetchShoppingList();
        saveMessage.value = `Successfully added "${product.name}" to the shopping list`;
        snackbarSuccess.value = false;
        setTimeout(() => {
          snackbarSuccess.value = true;
        }, 100);
      })
      .catch((error) => console.error('Error updating shopping list:', error));
}

async function removeFromShoppingList(product: ShoppingListProduct) {
  await api
      .delete(config["API_URL"] + '/shopping-list/remove/' + permissionStore.UserID + '/' + product.id, { headers: authStore.authHeader() })
      .then(() => {
        fetchShoppingList();
      })
      .catch((error) => console.error('Error deleting shopping list:', error));
}

async function addToUserShoppingList(product: Product) {
  await api
      .post(config["API_URL"] + '/shopping-list/add/' + route.params.id + '/' + product.id, {}, { headers: authStore.authHeader() })
      .then(() => {
        fetchShoppingList();
        saveMessage.value = `Successfully added "${product.name}" to the shopping list`;
        snackbarSuccess.value = false;
        setTimeout(() => {
          snackbarSuccess.value = true;
        }, 100);
      })
      .catch((error) => console.error('Error updating shopping list:', error));
}

async function fetchShoppingList() {
  await api
      .get(config["API_URL"] + '/shopping-list/' + permissionStore.UserID, { headers: authStore.authHeader() })
      .then((response) => {
        shoppingList.value = response.data;
        response.data["products"].forEach((item : ShoppingListProduct) => {
          if(item.product.thirdParty)
            productPrices.value[item.product.id] = item.product.price;
        });
      })
      .catch((error) => console.error('Error fetching shopping list:', error));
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

<style scoped>
a {
  text-decoration: none;
}
</style>