<template>
  <v-container>
    <!-- Error Message Alert -->
    <v-alert v-if="errorMessage" type="error" class="mt-3">
      {{ errorMessage }}
    </v-alert>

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
  </v-container>
</template>

<script lang="ts" setup>
import { ref, onMounted, defineEmits } from 'vue';
import { useRouter } from 'vue-router';
import axios from '@/axios';

const router = useRouter();
const products = ref([]);
const errorMessage = ref<string | null>(null); // State for error messages
const emit = defineEmits(["manage-batches"]);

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
    errorMessage.value = null; // Clear error message if fetching is successful
  } catch (error) {
    console.error('Error fetching products:', error);
    errorMessage.value = 'Failed to load products. Please try again later.'; // Display error message
  }
};

const editProduct = (productId: number) => {
  try {
    router.push({ name: 'AdminEditProduct', params: { id: productId } });
  } catch (error) {
    console.error('Error navigating to edit product:', error);
    errorMessage.value = 'Failed to navigate to edit product page. Please try again later.';
  }
};

const deleteProduct = async (productId: number) => {
  if (!confirm("Are you sure you want to delete this product?")) return;
  try {
    await axios.delete(`products/${productId}`);
    await fetchProducts(); // Reload the products list after deletion
  } catch (error) {
    console.error('Error deleting product:', error);
    errorMessage.value = 'Failed to delete product. Please try again later.'; // Display error message
  }
};

onMounted(fetchProducts);
</script>
