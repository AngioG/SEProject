<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import axios from 'axios';

const route = useRoute();
const router = useRouter();
const product = ref({ name: '', quantity: 0 });
const isEditing = ref(false);

onMounted(async () => {
  if (route.params.id) {
    isEditing.value = true;
    try {
      const response = await axios.get(`/api/products/${route.params.id}`);
      product.value = response.data;
    } catch (error) {
      console.error('Error fetching product:', error);
    }
  }
});

const saveProduct = async () => {
  try {
    if (isEditing.value) {
      await axios.put(`/api/products/${product.value.id}`, product.value);
    } else {
      await axios.post('/api/products', product.value);
    }
    router.push('/products'); // Torna alla lista dopo il salvataggio
  } catch (error) {
    console.error('Error saving product:', error);
  }
};
</script>

<template>
  <div>
    <h2>{{ isEditing ? 'Edit Product' : 'Add Product' }}</h2>
    <form @submit.prevent="saveProduct">
      <label for="name">Product Name:</label>
      <input v-model="product.name" id="name" required />

      <label for="quantity">Quantity:</label>
      <input v-model="product.quantity" id="quantity" type="number" required />

      <button type="submit">{{ isEditing ? 'Update' : 'Create' }}</button>
      <button type="button" @click="router.push('/products')">Cancel</button>
    </form>
  </div>
</template>

<style scoped>
form {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 300px;
}

button {
  margin-top: 10px;
}
</style>