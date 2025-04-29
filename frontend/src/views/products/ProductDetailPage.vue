<template>
    <v-card class="pa-5">
      <v-card-title>
        <span class="pb-2 text-truncate text-h3">{{ product.name }}</span>
      </v-card-title>

      <div class="mx-4">
        <v-btn class="mb-3 mr-2" color="secondary" @click="goBack">
          <v-icon icon="mdi-arrow-left"></v-icon>BACK</v-btn>
        <v-btn class="mb-3" v-if="canEdit" color="primary" @click="goToEdit">Edit Product</v-btn>
      </div>

      <v-card-text>
      <v-sheet v-if="imageUrl" elevation="2" class="pa-4 mb-4" color="tertiary">
        <v-img v-if="imageUrl" :src="imageUrl" alt="Product Image" max-height="300" contain></v-img>
      </v-sheet>

      <v-sheet class="pa-4" color="tertiary" elevation="2">
        <div class="mb-2">
          <strong>Description:</strong> {{ product.description }}
        </div>

        <div class="mb-2">
          <strong>Price:</strong>
          <span>{{ formattedPrice }}</span>
        </div>

        <div class="mb-2">
          <strong>Next Expiration:</strong>
          <span>{{ formattedExpirationDate }}</span>
        </div>

        <div>
          <strong>Tags:</strong>
          <v-chip-group>
            <v-chip
                v-for="tag in product.tags"
                :key="tag.id"
                class="ma-1"
                text-color="white"
            >
              {{ tag.name }}
            </v-chip>
          </v-chip-group>
        </div>
      </v-sheet>
      </v-card-text>
    </v-card>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import api from '@/axios';
import { useAuthStore } from '@/stores/AuthStore';
import { PermissionStore } from '@/stores/PermissionStore';
import config from "../../../config";

const authStore = useAuthStore();
const permissionStore = PermissionStore();
const route = useRoute();
const router = useRouter();
const imageUrl = ref<string | null>(null);

const productId = route.params.id as string;

const product = ref({
  name: '',
  description: '',
  imageUrl: '',
  tags: [],
});

const price = ref<number | null>(null);
const expirationDate = ref<string | null>(null);

const canEdit = computed(() => permissionStore.isAllowed('manage_products'));

const formattedPrice = computed(() => {
  return typeof price.value === 'number' && price.value > 0
      ? `€${price.value.toFixed(2)}`
      : 'Out of stock';
});

const formattedExpirationDate = computed(() => {
  return expirationDate.value ?? '–';
});

const goToEdit = () => {
  router.push(`/admin/products/${productId}/edit`);
};

const goBack = () => {
  router.back();
};

const fetchProduct = async () => {
  try {
    const response = await api.get(`products/${productId}`, {
      headers: authStore.authHeader(),
    });
    product.value = response.data;
    console.log(product.value)
    if (product.value.imageUrl)
    {
      imageUrl.value = `${config["API_URL"]}/image/${product.value.imageUrl}`;
    }
  } catch (error) {
    console.error('Error loading product:', error);
  }
};

const fetchPrice = async () => {
  try {
    const response = await api.get<number>(`products/${productId}/price`, {
      headers: authStore.authHeader(),
    });
    price.value = response.data;
  } catch (error) {
    console.error('Error fetching price:', error);
    price.value = 0;
  }
};

const fetchExpirationDate = async () => {
  try {
    const response = await api.get(`/api/batches/product/${productId}`, {
      headers: authStore.authHeader()
    });
    const batches = response.data;
    const validBatches = batches
        .filter((batch: any) => !batch.expirationDate || new Date(batch.expirationDate) > new Date())
        .sort((a: any, b: any) => new Date(a.expirationDate).getTime() - new Date(b.expirationDate).getTime());

    expirationDate.value = validBatches.length > 0
        ? new Date(validBatches[0].expirationDate).toLocaleDateString()
        : null;
  } catch (error) {
    console.error('Error fetching expiration date:', error);
    expirationDate.value = null;
  }
};

onMounted(() => {
  fetchProduct();
  fetchPrice();
  fetchExpirationDate();
});
</script>