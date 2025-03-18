<template>
  <v-container>
    <v-toolbar color="primary">
      <v-toolbar-title>Available Products</v-toolbar-title>
      <v-spacer></v-spacer>
      <v-btn color="secondary" @click="showShoppingList = !showShoppingList">
        Shopping List ({{ shoppingList.length }})
      </v-btn>
    </v-toolbar>

    <v-card class="mt-4">
      <v-data-table :items="products" :headers="headers">
        <template v-slot:item.price="{ item }">
          {{ item.price !== 0 ? `€${item.price.toFixed(2)}` : 'Out of stock' }}
        </template>
        <template v-slot:item.actions="{ item }">
          <v-btn color="success" @click="addToShoppingList(item)">
            + Add
          </v-btn>
        </template>
      </v-data-table>
    </v-card>

    <v-navigation-drawer v-model="showShoppingList" right temporary>
      <v-list>
          <v-list-item v-for="(product, index) in shoppingList" :key="index">
            <v-list-item-title class="d-flex justify-space-between">
              {{ product.name }}
              <v-btn icon="$vuetify" variant="tonal" size="x-small" color="red" @click="removeFromShoppingList(index)" class="ml-2">x</v-btn>
            </v-list-item-title>
              <v-list-item-subtitle>€{{ product.price.toFixed(2) }}</v-list-item-subtitle>

          </v-list-item>
      </v-list>

      <v-divider></v-divider>
    </v-navigation-drawer>
  </v-container>
</template>

<script>
import api from '@/axios';

export default {
  data() {
    return {
      products: [],
      shoppingList: [],
      showShoppingList: false,
      headers: [
        { text: 'Name', value: 'name' },
        { text: 'Description', value: 'description' },
        { text: 'Price', value: 'price' },
        { text: 'Actions', value: 'actions', sortable: false },
      ],
    };
  },
  async created() {
    await this.fetchProducts();
  },
  methods: {
    async fetchProducts() {
      try {
        const response = await api.get('/products');
        this.products = response.data;

        for (const product of this.products) {
          const priceResponse = await api.get(`/products/${product.id}/price`);
          product.price = priceResponse.data;
        }
      } catch (error) {
        console.error("Error fetching products:", error);
      }
    },
    addToShoppingList(product) {
      this.shoppingList.push(product);
    },
    removeFromShoppingList(index) {
      this.shoppingList.splice(index, 1);
    },
  },

};
</script>