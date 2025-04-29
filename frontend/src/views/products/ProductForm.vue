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
        />

        <v-text-field
            v-model="product.description"
            label="Description"
            :rules="[rules.required]"
            outlined
            class="mb-3"
        />

        <v-file-input v-model="imageFile" label="Project Image" accept="image/*"></v-file-input>

        <v-select
            v-model="product.tags"
            :items="tags"
            item-title="name"
            item-value="id"
            label="Tags"
            multiple
            return-object
            outlined
            class="mb-3"
        />

        <v-row class="mt-4" dense>
          <v-col cols="12" sm="4">
            <v-btn block color="secondary" @click="goToTagManagement">Manage Tags</v-btn>
          </v-col>
          <v-col cols="12" sm="4" v-if="isEditing">
            <v-btn block color="orange" @click="manageBatches">Manage Batches</v-btn>
          </v-col>
          <v-col cols="12" sm="4">
            <v-btn block type="submit" color="primary">{{ isEditing ? 'Update Product' : 'Add Product' }}</v-btn>
          </v-col>
        </v-row>
      </v-form>

      <v-alert v-if="message" :type="alertType" class="mt-3">
        {{ message }}
      </v-alert>
    </v-card>
  </v-container>
</template>

<script lang="ts" setup>
import { onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import api from '@/axios';
import { useAuthStore } from '@/stores/AuthStore';
import { PermissionStore } from '@/stores/PermissionStore';

const authStore = useAuthStore();
const permissionStore = PermissionStore();

const route = useRoute();
const router = useRouter();

const productId = route.params.id as string | undefined;
const isEditing = ref(!!productId);

const imageFile = ref<File | null>(null);

const product = ref({
  name: '',
  description: '',
  imageUrl: '',
  tags: [] as number[],
});

const tags = ref<any[]>([]);

const message = ref<string | null>(null);
const alertType = ref<'success' | 'error'>('success');

const rules = {
  required: (value: string | number) => !!value || 'This field is required',
};

onMounted(async () => {
  permissionStore.isAllowed("manage_products");
  try {
    const tagResponse = await api.get('tags', { headers: authStore.authHeader() });
    tags.value = tagResponse.data;

    if (productId) {
      const response = await api.get(`products/${productId}`, { headers: authStore.authHeader() });
      const productData = response.data;
      product.value = {
        ...productData,
        tags: productData.tags || [],
      };
    }
  } catch (error) {
    console.error('Error loading product or tags:', error);
  }
});

const submitForm = async () => {
  try {
    const formData = new FormData();
    formData.append("product", new Blob([JSON.stringify(product.value)], { type: "application/json" })); // JSON so it can append the form data, BLOB so spring can read it

    if (imageFile.value)
    {
      formData.append("image", imageFile.value);
    }

    if (isEditing.value) {
      await api.put(`products/${productId}`, formData, {headers: {...authStore.authHeader(), 'Content-Type': 'multipart/form-data'}});
    } else {
      await api.post('products', formData, {headers: {...authStore.authHeader(), 'Content-Type': 'multipart/form-data'}});
    }
    message.value = 'Product saved successfully!';
    alertType.value = 'success';
  } catch (error) {
    message.value = 'Failed to save product!';
    alertType.value = 'error';
  }
};

const goBack = () => {
  router.push('/admin/products');
};

const manageBatches = () => {
  router.push(`/admin/products/${productId}/batches`);
};

const goToTagManagement = () => {
  router.push('/admin/tags');
};
</script>