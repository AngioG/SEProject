<template>
  <v-container>
    <v-toolbar color="primary">
      <v-icon icon="mdi-package-variant" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Product Management Panel</v-toolbar-title>
    </v-toolbar>

    <div class="d-flex justify-end mt-4 mb-2">
      <v-btn color="green" class="mr-2" @click="goToTagManagement" elevation="2">
        <v-icon left>mdi-tag-multiple</v-icon>
        Manage Tags
      </v-btn>
      <v-btn color="primary" class="mr-2" @click="addProduct" elevation="2">
        <v-icon left>mdi-plus</v-icon>
        Add Product
      </v-btn>
      <v-btn color="red" @click="deleteEmptyBatches" elevation="2">
        <v-icon left>mdi-trash-can-outline</v-icon>
        Delete Empty Batches
      </v-btn>
    </div>

    <ProductTable @manage-batches="manageBatches" />
  </v-container>
</template>

<script lang="ts" setup>
import axios from "axios";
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