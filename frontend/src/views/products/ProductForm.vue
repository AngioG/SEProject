<template>
  <div class="pa-5">
    <h2 v-if="isEditing">Edit Product</h2>
    <h2 v-if="!isEditing">Add New Product</h2>
      <v-form ref="form" @submit.prevent="submitForm">
        <v-text-field
            v-model="product.name"
            label="Product Name"
            :rules="[rules.required]"
            outlined
            class="mb-3 mt-2"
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
        <div class="d-flex justify-space-between">
          <v-btn color="secondary" class="mb-3" @click="goBack">
            Back
          </v-btn>
          <v-spacer></v-spacer>
          <v-btn class="mr-2"  color="tertiary" @click="goToTagManagement">Manage Tags</v-btn>
          <v-btn class="mr-2" v-if="isEditing"  color="tertiary" @click="manageBatches">Manage Batches</v-btn>
          <v-btn  type="submit" color="success">{{ isEditing ? 'Update Product' : 'Add Product' }}</v-btn>
        </div>
      </v-form>

      <v-alert v-if="message" :type="alertType" class="mt-3">
        {{ message }}
      </v-alert>
    </div>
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