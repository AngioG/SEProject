<script lang="ts" setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

const products = ref([]);

const fetchProducts = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/products');
    products.value = response.data;
  } catch (error) {
    console.error('Error fetching products:', error);
  }
};

const deleteProduct = async (productId: number) => {
  if (!confirm("Are you sure you want to delete this product?")) return;
  try {
    await axios.delete(`http://localhost:8080/api/products/${productId}`);
    fetchProducts();
  } catch (error) {
    console.error('Error deleting product:', error);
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
            { text: 'Description', value: 'description' },
            { text: 'Price', value: 'price' },
            { text: 'Actions', value: 'actions', sortable: false }
          ]">
            <template v-slot:item.actions="{ item }">
              <v-btn color="blue" icon="mdi-pencil" @click="$router.push({ name: 'AdminEditProduct', params: { id: item.id } })"></v-btn>
              <v-btn color="red" icon="mdi-delete" @click="deleteProduct(item.id)"></v-btn>
            </template>
          </v-data-table>
        </v-card>
      </v-col>
    </v-row>

    <v-row justify="center" class="mt-5">
      <v-col cols="12" sm="6" md="4">
        <v-btn color="green" block class="elevated-btn large-btn" @click="$router.push({ name: 'AdminAddProduct' })">
          <v-icon left>mdi-plus</v-icon> Add Product
        </v-btn>
      </v-col>
    </v-row>
  </v-container>
</template>

<style scoped>
.elevated-btn {
  font-size: 1.2rem;
  font-weight: bold;
  padding: 14px 28px;
  border-radius: 10px;
}

.large-btn {
  height: 60px;
  font-size: 1.3rem;
}
</style>