<template>
  <v-container>
    <v-card class="pa-4" elevation="4">
      <v-card-title>{{ isEditing ? 'Edit Product' : 'Add New Product' }}</v-card-title>

      <v-form ref="form" @submit.prevent="submitForm">
        <v-btn color="primary" class="mb-3" @click="goBack">
          Back
        </v-btn>

        <v-text-field v-model="product.name" label="Product Name" :rules="[rules.required]" outlined class="mb-3"></v-text-field>
        <v-text-field v-model="product.description" label="Description" :rules="[rules.required]" outlined class="mb-3"></v-text-field>

        <v-btn v-if="isEditing" color="orange" class="mb-3" @click="manageBatches">
          Manage Batches
        </v-btn>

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
const isEditing = ref(!!productId);

const product = ref({
  name: '',
  description: '',
});

const message = ref<string | null>(null);
const alertType = ref<'success' | 'error'>('success');

const rules = {
  required: (value: string | number) => !!value || 'This field is required',
};

onMounted(async () => {
  if (productId) {
    try {
      const response = await api.get(`products/${productId}`);
      product.value = response.data;
    } catch (error) {
      console.error('Error fetching product:', error);
    }
  }
});

const submitForm = async () => {
  try {
    if (isEditing.value) {
      await api.put(`products/${productId}`, product.value);
    } else {
      await api.post('products', product.value);
    }
    message.value = 'Product saved successfully!';
  } catch (error) {
    message.value = 'Failed to save product!';
  }
};

const goBack = () => {
  router.push('/admin/products');
};

const manageBatches = () => {
  router.push(`/admin/products/${productId}/batches`);
};
</script>