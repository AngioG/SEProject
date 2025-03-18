<template>
  <v-container>
    <v-card class="pa-4" elevation="4">
      <v-card-title>{{ isEditing ? 'Edit Product' : 'Add New Product' }}</v-card-title>

      <v-form ref="form" @submit.prevent="submitForm">
        <v-btn color="primary" class="mb-3" @click="goBack">
          Back
        </v-btn>

        <v-text-field
            v-model="product.name"
            label="Product Name"
            :rules="[rules.required]"
            outlined
            class="mb-3"
        ></v-text-field>

        <v-text-field
            v-model="product.description"
            label="Description"
            :rules="[rules.required]"
            outlined
            class="mb-3"
        ></v-text-field>

        <v-text-field
            v-model="product.price"
            label="Price"
            type="number"
            step="0.01"
            :rules="[rules.required, rules.decimal]"
            outlined
            class="mb-3"
        ></v-text-field>

        <v-btn type="submit" color="primary" class="mt-3">
          {{ isEditing ? 'Update Product' : 'Add Product' }}
        </v-btn>
      </v-form>

      <v-alert v-if="message" :type="alertType" class="mt-3">
        {{ message }}
      </v-alert>
    </v-card>
  </v-container>
</template>

<script lang="ts" setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import api from '@/axios';
import {PermissionStore} from "@/stores/PermissionStore";

const permissionStore = PermissionStore()
permissionStore.isAllowed("manage_products")
const route = useRoute();
const router = useRouter();

const productId = route.params.id as string | undefined;
const isEditing = ref(false);

const product = ref({
  name: '',
  description: '',
  price: 0.0,
});

const message = ref<string | null>(null);
const alertType = ref<'success' | 'error'>('success');

const rules = {
  required: (value: string | number) => !!value || 'This field is required',
  decimal: (value: string | number) =>
      !isNaN(Number(value)) && Number(value) >= 0 || 'Price must be a valid number',
};

onMounted(async () => {
  if (productId) {
    isEditing.value = true;
    try {
      const response = await api.get(`products/${productId}`);
      product.value = response.data;
    } catch (error) {
      console.error('Error fetching product:', error);
    }
  }
});

async function submitForm() {
  try {
    if (isEditing.value && productId) {
      await api.put(`products/${productId}`, product.value);
      message.value = 'Product updated successfully!';
    } else {
      await api.post('products', product.value);
      message.value = 'Product added successfully!';
    }
    alertType.value = 'success';
  } catch (error) {
    console.error('Error saving product:', error);
    message.value = 'Failed to save product. Please try again.';
    alertType.value = 'error';
  }
}

function goBack() {
  router.push('/products');
}
</script>

<style scoped>
.mb-3 {
  margin-bottom: 1rem;
}
</style>