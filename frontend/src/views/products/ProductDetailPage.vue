<template>
  <v-container>
    <v-card class="pa-4" elevation="4">
      <v-card-title>{{ product.name }}</v-card-title>

      <v-img
          :src="product.imageUrl || '/No_Image_Available.jpg'"
          max-height="300"
          contain
          class="mb-4"
      ></v-img>

      <v-card-text>
        <div class="mb-2">
          <strong>Description:</strong> {{ product.description }}
        </div>

        <div class="mb-2">
          <strong>Price:</strong>
          <span v-if="price && price !== 0">€{{ price.toFixed(2) }}</span>
          <span v-else class="text-grey">Out of stock</span>
        </div>

        <div class="mb-2">
          <strong>Tags:</strong>
          <v-chip-group>
            <v-chip
                v-for="tag in product.tags"
                :key="tag.id"
                class="ma-1"
                :color="tag.color"
                text-color="white"
            >
              {{ tag.name }}
            </v-chip>
          </v-chip-group>
        </div>
      </v-card-text>

      <v-card-actions v-if="canEdit">
        <v-btn color="primary" @click="goToEdit">Edit Product</v-btn>
      </v-card-actions>
    </v-card>
  </v-container>
</template>

<script lang="ts" setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import api from '@/axios';
import { useAuthStore } from '@/stores/AuthStore';
import { PermissionStore } from '@/stores/PermissionStore';

const authStore = useAuthStore();
const permissionStore = PermissionStore();
const route = useRoute();
const router = useRouter();

const productId = route.params.id as string;
const product = ref({
  name: '',
  description: '',
  imageUrl: '',
  tags: [],
});

const price = ref<number | null>(null);
const canEdit = permissionStore.isAllowed('manage_products');

const goToEdit = () => {
  router.push(`/admin/products/${productId}/edit`);
};

const fetchProduct = async () => {
  try {
    const response = await api.get(`products/${productId}`, {
      headers: authStore.authHeader(),
    });
    product.value = response.data;
  } catch (error) {
    console.error('Error loading product:', error);
  }
};

const fetchPrice = async () => {
  try {
    const response = await api.get(`products/${productId}/price`, {
      headers: authStore.authHeader(),
    });
    price.value = response.data;
  } catch (error) {
    console.error('Error fetching price:', error);
    price.value = 0;
  }
};

onMounted(() => {
  fetchProduct();
  fetchPrice();
});
</script>