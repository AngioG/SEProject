<template>
  <v-container>
    <v-toolbar color="primary">
      <v-icon icon="mdi-package-variant" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Product Management Panel</v-toolbar-title>
      <v-btn color="green" class="ml-auto" @click="addProduct">
        <v-icon left>mdi-plus</v-icon> Add Product
      </v-btn>
    </v-toolbar>

    <ProductTable @manage-batches="manageBatches" />
  </v-container>
</template>

<script lang="ts" setup>
import { useRouter } from 'vue-router';
import ProductTable from '@/views/products/ProductsTable.vue';

const router = useRouter();

const addProduct = () => {
  router.push({ name: 'AdminAddProduct' });
};

const manageBatches = (productId: number) => {
  router.push({ name: 'AdminProductBatches', params: { productId } });
};
</script>