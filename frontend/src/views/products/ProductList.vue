<template>
  <v-container>
    <v-snackbar v-model="snackbarSuccess" color="success" timeout="2000">
      {{ saveMessage }}
    </v-snackbar>
    <v-snackbar v-model="snackbarError" color="error" timeout="2000">
      {{ errorMessage }}
    </v-snackbar>

    <v-card elevation="4" class="pa-4">
      <v-toolbar flat color="primary" dark class="rounded mb-4">
        <v-toolbar-title>Available Products</v-toolbar-title>
        <v-spacer></v-spacer>
        <v-btn color="white" variant="outlined" @click="showShoppingList = !showShoppingList">
          Shopping List ({{ shoppingList.products ? shoppingList.products.length : 0 }})
        </v-btn>
      </v-toolbar>

      <v-row class="mb-4" align="center" justify="space-between">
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
        <tr v-for="product in filteredProducts" :key="product.id">
          <td>
            <RouterLink :to="`/products/${product.id}`" class="text-decoration-none text-primary">
              {{ product.name }}
            </RouterLink>
          </td>
          <td>{{ product.description }}</td>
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
          <v-divider v-if="index < shoppingList.products.length - 1" style="opacity: 0.5;"></v-divider>
        </v-list-item>
      </v-list>

      <div class="pl-4 pr-4 pb-4">
        <v-btn block color="success" variant="elevated">Checkout</v-btn>
      </div>
    </v-navigation-drawer>
  </v-container>
</template>

<script setup lang="ts">
import axios from 'axios';
import config from '../../../config.js';
import { useAuthStore } from '@/stores/AuthStore';
import { ShoppingList } from '@/models/ShoppingList.js';
import { Product } from '@/models/Product.js';
import { ShoppingListProduct } from '@/models/ShoppingListProduct';
import { ref, computed, onMounted } from 'vue';
import { RouterLink } from 'vue-router';

const authStore = useAuthStore();
const products = ref<Product[]>([]);
const allTags = ref<any[]>([]);
const searchName = ref<string>('');
const shoppingList = ref<ShoppingList>(new ShoppingList(0, new Array<ShoppingListProduct>()));
const showShoppingList = ref<boolean>(false);
const saveMessage = ref<string>('');
const errorMessage = ref<string>('');
const snackbarError = ref<boolean>(false);
const snackbarSuccess = ref<boolean>(false);
const selectedTags = ref<number[]>([]);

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

onMounted(() => {
  fetchProducts();
  fetchTags();
  fetchShoppingList();
});

async function fetchProducts() {
  await axios
      .get(config['API_URL'] + '/api/products', { headers: authStore.authHeader() })
      .then((response) => {
        products.value = response.data;
      })
      .catch((error) => console.error('Error fetching products:', error));
}

async function fetchTags() {
  await axios
      .get(config['API_URL'] + '/api/tags', { headers: authStore.authHeader() })
      .then((response) => {
        allTags.value = response.data;
        console.log("Loaded tags:", allTags.value);
      })
      .catch((error) => console.error('Error fetching tags:', error));
}

async function addToShoppingList(product: Product) {
  await axios
      .post(config['API_URL'] + '/shopping-list/add/' + product.id, {}, { headers: authStore.authHeader() })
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
  await axios
      .delete(config['API_URL'] + '/shopping-list/remove/' + product.product.id, {
        headers: authStore.authHeader()
      })
      .then(() => {
        fetchShoppingList();
      })
      .catch((error) => console.error('Error deleting shopping list:', error));
}

async function fetchShoppingList() {
  await axios
      .get(config['API_URL'] + '/shopping-list', { headers: authStore.authHeader() })
      .then((response) => {
        shoppingList.value = response.data;
      })
      .catch((error) => console.error('Error fetching shopping list:', error));
}
</script>

<style scoped>
a {
  text-decoration: none;
}
</style>
