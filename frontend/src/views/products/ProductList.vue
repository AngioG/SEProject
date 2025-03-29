<template>
  <v-container>
    <v-toolbar color="primary">
      <v-toolbar-title>Available Products</v-toolbar-title>
    </v-toolbar>

    <!-- Error Message Alert -->
    <v-alert v-if="errorMessage" type="error" class="mt-3">
      {{ errorMessage }}
    </v-alert>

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
      errorMessage: '',  // Holds error messages for display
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
        // Fetch products
        const response = await api.get('/products');
        this.products = response.data;

        // Fetch prices for each product
        for (const product of this.products) {
          const priceResponse = await api.get(`/products/${product.id}/price`);
          product.price = priceResponse.data;
        }

        // Reset error message if fetching is successful
        this.errorMessage = '';
      } catch (error) {
        console.error("Error fetching products:", error);

        // Set error message to be shown to the user
        this.errorMessage = 'Failed to load products. Please try again later.';
      }
    },
  },
};
</script>
