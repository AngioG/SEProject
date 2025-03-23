<template>
  <v-container>
    <v-toolbar color="primary">
      <v-icon icon="mdi-package-variant" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Product Management Panel</v-toolbar-title>
      <v-btn color="green" class="ml-auto" @click="addProduct">
        <v-icon left>mdi-plus</v-icon> Add Product
      </v-btn>
    </v-toolbar>

    <!-- Error Message Alert -->
    <v-alert v-if="errorMessage" type="error" class="mt-3">
      {{ errorMessage }}
    </v-alert>

    <ProductTable @manage-batches="manageBatches" />
  </v-container>
</template>

<script lang="ts" setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import ProductTable from '@/views/products/ProductsTable.vue';

// State for handling error messages
const errorMessage = ref<string | null>(null);

const router = useRouter();

// Add Product button
const addProduct = () => {
  try {
    router.push({ name: 'AdminAddProduct' });
  } catch (error) {
    console.error("Error navigating to Add Product page:", error);
    errorMessage.value = 'Failed to navigate to Add Product page. Please try again later.';
  }
};

// Manage Batches for a specific product
const manageBatches = (productId: number) => {
  try {
    router.push({ name: 'AdminProductBatches', params: { productId } });
  } catch (error) {
    console.error("Error navigating to Manage Batches page:", error);
    errorMessage.value = 'Failed to navigate to Manage Batches page. Please try again later.';
  }
};
</script>
