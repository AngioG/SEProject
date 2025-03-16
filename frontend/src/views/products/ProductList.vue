<template>
  <v-container>
    <v-toolbar color="primary">
      <v-toolbar-title>Available Products</v-toolbar-title>
    </v-toolbar>

    <v-card class="mt-4">
      <v-data-table :items="products" :headers="headers">
        <template v-slot:item.price="{ item }">
          {{ item.price !== 0 ? `€${item.price.toFixed(2)}` : 'Out of stock' }}
        </template>
      </v-data-table>
    </v-card>
  </v-container>
</template>

<script>
import api from '@/axios';

export default {
  data() {
    return {
      products: [],
      headers: [
        { text: 'Name', value: 'name' },
        { text: 'Description', value: 'description' },
        { text: 'Price', value: 'price' },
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
  },
};
</script>