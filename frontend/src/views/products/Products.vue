<script lang="ts" setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

const products = ref([]);

const fetchProducts = async () => {
  try {
    const response = await axios.get('/api/products'); // Endpoint backend
    products.value = response.data;
  } catch (error) {
    console.error('Error fetching products:', error);
  }
};

onMounted(fetchProducts);
</script>

<template>
  <v-container>
    <v-toolbar color="primary">
      <v-icon icon="mdi-package-variant" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Product Management</v-toolbar-title>
    </v-toolbar>

    <v-row>
      <v-col cols="12">
        <v-card>
          <v-card-title>Product List</v-card-title>
          <v-data-table :items="products" :headers="[
            { text: 'Name', value: 'name' },
            { text: 'Quantity', value: 'quantity' },
            { text: 'Actions', value: 'actions', sortable: false }
          ]">
            <template v-slot:item.actions="{ item }">
              <v-btn color="blue" icon="mdi-pencil" @click="$router.push(`/products/edit/${item.id}`)"></v-btn>
              <v-btn color="red" icon="mdi-delete" @click="deleteProduct(item.id)"></v-btn>
            </template>
          </v-data-table>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>