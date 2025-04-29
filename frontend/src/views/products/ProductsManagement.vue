<template>
    <v-card elevation="4" class="pa-4">
      <v-toolbar flat color="primary" dark class="rounded mb-4">
        <v-icon icon="mdi-package-variant" style="margin-left:2%"></v-icon>
        <v-toolbar-title>Product Management Panel</v-toolbar-title>
      </v-toolbar>

    <div class="d-flex justify-space-between my-4">
      <v-btn
          style="height: inherit"
          :to="'/admin'"
          color="secondary"
          class="mr-2 py-1">
        <v-icon icon="mdi-arrow-left"></v-icon>
        Back
      </v-btn>
      <v-spacer></v-spacer>
      <v-btn color="tertiary" class="mr-2" @click="goToTagManagement" elevation="2">
        <v-icon left>mdi-tag-multiple</v-icon>
        Manage Tags
      </v-btn>
      <v-btn color="tertiary" class="mr-2" @click="addProduct" elevation="2">
        <v-icon left>mdi-plus</v-icon>
        Add Product
      </v-btn>
      <v-btn color="tertiary" class="mr-2" @click="goToExpiringBatches" elevation="2">
        <v-icon left>mdi-calendar-alert</v-icon>
        Expiring Batches
      </v-btn>
      <v-btn color="red" @click="deleteEmptyBatches" elevation="2">
        <v-icon left>mdi-trash-can-outline</v-icon>
        Delete Empty Batches
      </v-btn>
    </div>

    <ProductTable @manage-batches="manageBatches" />
  </v-card>
</template>

<script lang="ts" setup>
import { useRouter } from 'vue-router';
import ProductTable from '@/views/products/ProductsTable.vue';
import { PermissionStore } from "@/stores/PermissionStore";
import api from '@/axios';
import config from "@/../config";
import { useAuthStore } from '@/stores/AuthStore';

const router = useRouter();
const permissionStore = PermissionStore();
permissionStore.isAllowed("manage_products");
const authStore = useAuthStore();

const addProduct = () => {
  router.push({ name: 'AdminAddProduct' });
};

const goToTagManagement = () => {
  router.push({ name: 'AdminTagsManagement' });
};

const goToExpiringBatches = () => {
  router.push({ name: 'AdminExpiringBatches' });
};

const manageBatches = (productId: number) => {
  router.push({ name: 'AdminProductBatches', params: { productId } });
};

const deleteEmptyBatches = async () => {
  try {
    const response = await api.get(config["API_URL"] + '/products', { headers: authStore.authHeader() });
    for (const product of response.data) {
      await api.delete(config["API_URL"] + `/products/${product.id}/batches/empty`, { headers: authStore.authHeader() });
    }
    alert('All empty batches have been deleted successfully.');
  } catch (error) {
    console.error('Error deleting empty batches:', error);
  }
};
</script>