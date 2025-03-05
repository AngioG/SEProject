<script lang="ts" setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import axios from 'axios';

const route = useRoute();
const router = useRouter();
const product = ref({
  id: null,
  name: '',
  description: '',
  price: 0,
});
const isEditing = ref(false);

onMounted(async () => {
  if (route.params.id) {
    isEditing.value = true;
    try {
      const res = await axios.get(`http://localhost:8080/api/products/${route.params.id}`);
      product.value = res.data;
    } catch (error) {
      console.error('Error fetching product:', error);
    }
  } else {
    isEditing.value = false;
    product.value = { name: '', description: '', price: 0 };
  }
});

const saveProduct = async () => {
  try {
    if (isEditing.value) {
      await axios.put(`http://localhost:8080/api/products/${product.value.id}`, product.value);
    } else {
      await axios.post('http://localhost:8080/api/products', product.value);
    }
    router.push('/admin/products');
  } catch (error) {
    console.error('Error saving product:', error);
  }
};
</script>

<template>
  <v-container>
    <v-card class="pa-5" max-width="500" outlined>
      <v-card-title class="text-h5">
        {{ isEditing ? 'Edit Product' : 'Add Product' }}
      </v-card-title>
      <v-form @submit.prevent="saveProduct">
        <v-text-field v-model="product.name" label="Product Name" required></v-text-field>
        <v-textarea v-model="product.description" label="Description" required></v-textarea>
        <v-text-field v-model="product.price" label="Price" type="number" required></v-text-field>
        <v-row class="mt-4" justify="end">
          <v-btn color="blue" type="submit">
            {{ isEditing ? 'Update' : 'Create' }}
          </v-btn>
          <v-btn color="grey" class="ml-3" @click="router.push('/admin/products')">
            Cancel
          </v-btn>
        </v-row>
      </v-form>
    </v-card>
  </v-container>
</template>