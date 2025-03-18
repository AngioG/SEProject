<template>
  <v-container>
    <v-card>
      <v-card-title>Product List</v-card-title>
      <v-data-table :items="products" :headers="headers">
        <template v-slot:item.actions="{ item }">
          <v-btn color="blue" icon @click="editProduct(item.id)">
            <v-icon>mdi-pencil</v-icon>
          </v-btn>
          <v-btn color="red" icon @click="deleteProduct(item.id)">
            <v-icon>mdi-delete</v-icon>
          </v-btn>
          <v-btn color="orange" icon @click="$emit('manage-batches', item.id)">
            <v-icon>mdi-package-variant-closed</v-icon>
          </v-btn>
        </template>
      </v-data-table>
    </v-card>
    <v-row>
      <v-col cols="12">
        <v-card>
          <v-card-title>Product List</v-card-title>
          <v-data-table :items="products" :headers="headers">
            <template v-slot:item.actions="{ item }">
              <v-btn
                  color="blue" icon
                  @click="router.push({ name: 'AdminEditProduct', params: { id: item.id } })"
                  v-if="permissionStore.hasPermission('manage_products')">
                <v-icon>mdi-pencil</v-icon>
              </v-btn>
              <v-btn color="red" icon
                     @click="deleteProduct(item.id)"
                     v-if="permissionStore.hasPermission('manage_products')">
                <v-icon>mdi-delete</v-icon>
              </v-btn>
            </template>
          </v-data-table>
        </v-card>
      </v-col>
    </v-row>
    <v-row justify="center" class="mt-5" v-if="permissionStore.hasPermission('manage_products')">
      <v-col cols="12" sm="6" md="4">
        <v-btn color="green" block class="elevated-btn large-btn" @click="router.push({ name: 'AdminAddProduct' })">
          <v-icon left>mdi-plus</v-icon> Add Product
        </v-btn>
      </v-col>
    </v-row>
  </v-container>
</template>

<script lang="ts" setup>
import { ref, onMounted, defineEmits } from 'vue';
import { useRouter } from 'vue-router';
import axios from '@/axios';
import {PermissionStore} from "@/stores/PermissionStore";

const router = useRouter();
const products = ref([]);
const emit = defineEmits(["manage-batches"]);
const permissionStore = PermissionStore()

const headers = [
  { text: 'Name', value: 'name' },
  { text: 'Description', value: 'description' },
  { text: 'Price', value: 'price' },
  { text: 'Actions', value: 'actions', sortable: false },
];

const fetchProducts = async () => {
  try {
    const response = await axios.get('products');
    products.value = response.data;
  } catch (error) {
    console.error('Error fetching products:', error);
  }
};

const editProduct = (productId: number) => {
  router.push({ name: 'AdminEditProduct', params: { id: productId } });
};

const deleteProduct = async (productId: number) => {
  if (!confirm("Are you sure you want to delete this product?")) return;
  try {
    await axios.delete(`products/${productId}`);
    fetchProducts();
  } catch (error) {
    console.error('Error deleting product:', error);
  }
};

onMounted(fetchProducts);
</script>