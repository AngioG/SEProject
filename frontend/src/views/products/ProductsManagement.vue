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
      <v-btn color="primary" @click="addProduct" elevation="2">
        <v-icon left>mdi-plus</v-icon>
        Add Product
      </v-btn>
    </div>

    <ProductTable @manage-batches="manageBatches" />
  </v-container>
</template>

<script lang="ts" setup>
import {useRouter} from 'vue-router';
import ProductTable from '@/views/products/ProductsTable.vue';
import {PermissionStore} from "@/stores/PermissionStore";

const router = useRouter();
const permissionStore = PermissionStore();
permissionStore.isAllowe("manage:products");

const addProduct = () => {
  router.push({ name: 'AdminAddProduct' });
};

const goToTagManagement = () => {
  router.push({ name: 'AdminTagsManagement' });
};

const manageBatches = (productId: number) => {
  router.push({ name: 'AdminProductBatches', params: { productId } });
};
</script>