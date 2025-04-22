<template>
  <v-container>
    <v-card elevation="4" class="pa-4">
      <v-toolbar flat color="primary" dark class="rounded mb-4">
        <v-toolbar-title>Product List</v-toolbar-title>
      </v-toolbar>

      <v-row class="mb-0" align="center" justify="space-between">
        <v-col cols="12" sm="6">
          <v-text-field
              v-model="searchName"
              label="Search by name"
              prepend-inner-icon="mdi-magnify"
              clearable
              @click:clear="searchName = ''"
          />
        </v-col>

        <v-col cols="12" sm="6">
          <v-select
              v-model="selectedTags"
              :items="allTags"
              item-title="name"
              item-value="id"
              label="Filter by tags"
              multiple
              clearable
              prepend-inner-icon="mdi-tag-multiple"
              @click:clear="selectedTags = []"
          />
        </v-col>
      </v-row>

      <v-table>
        <thead>
        <tr>
          <th class="text-left">Product Name</th>
          <th class="text-left">Description</th>
          <th class="text-left">Price (€)</th>
          <th class="text-left">Expiration Date</th>
          <th class="text-left">Actions</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="product in filteredProducts" :key="product.id">
          <td>{{ product.name }}</td>
          <td>{{ product.description }}</td>
          <td>
            {{ productPrices[product.id] !== 0
              ? `€${productPrices[product.id].toFixed(2)}`
              : 'Out of stock' }}
          </td>
          <td>{{ productExpirations[product.id] || '–' }}</td>
          <td>
            <v-btn icon variant="text" class="mx-1" @click="editProduct(product.id)">
              <v-icon color="primary">mdi-pencil</v-icon>
            </v-btn>
            <v-btn icon variant="text" class="mx-1" @click="$emit('manage-batches', product.id)">
              <v-icon color="orange">mdi-package-variant-closed</v-icon>
            </v-btn>
            <v-btn icon variant="text" class="mx-1" @click="deleteProduct(product.id)">
              <v-icon color="red-darken-1">mdi-delete</v-icon>
            </v-btn>
          </td>
        </tr>
        </tbody>
      </v-table>
    </v-card>
  </v-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, defineEmits } from 'vue';
import { useRouter } from 'vue-router';
import api from '@/axios';
import config from "../../../config";
import { useAuthStore } from '@/stores/AuthStore';
import { PermissionStore } from "@/stores/PermissionStore";
import { Product } from '@/models/Product';

const router = useRouter();
const emit = defineEmits(["manage-batches"]);
const authStore = useAuthStore();
const permissionStore = PermissionStore();

const products = ref<Product[]>([]);
const productPrices = ref<Record<number, number>>({});
const productExpirations = ref<Record<number, string>>({});
const allTags = ref<any[]>([]);
const selectedTags = ref<number[]>([]);
const searchName = ref<string>('');
const loading = ref(true);

const headers = [
  { text: 'Product Name', value: 'name' },
  { text: 'Description', value: 'description' },
  { text: 'Price (€)', value: 'price' },
  { text: 'Expiration Date', value: 'nextExpiration' },
  { text: 'Actions', value: 'actions', sortable: false },
];

const filteredProducts = computed(() => {
  return products.value.filter((product) => {
    const matchName = product.name.toLowerCase().includes(searchName.value.toLowerCase());
    const matchTags =
        selectedTags.value.length === 0 ||
        (product.tags && selectedTags.value.every(tagId =>
            product.tags.some((tag: any) => tag.id === tagId)
        ));
    return matchName && matchTags && productPrices.value[product.id] > 0;
  });
});

onMounted(() => {
  fetchProducts();
  fetchTags();
});

async function fetchProducts() {
  await api
      .get(config["API_URL"] + '/products', { headers: authStore.authHeader() })
      .then(async (response) => {
        products.value = response.data;
        for (const product of products.value) {
          await fetchProductPrice(product.id);
          await fetchProductExpiration(product.id);
        }
      })
      .catch((error) => console.error('Error fetching products:', error))
      .finally(() => loading.value = false);
}

async function fetchProductPrice(productId: number) {
  await api
      .get(config["API_URL"] + `/products/${productId}/price`, { headers: authStore.authHeader() })
      .then((response) => {
        productPrices.value[productId] = response.data;
      })
      .catch(() => {
        productPrices.value[productId] = 0;
      });
}

async function fetchProductExpiration(productId: number) {
  await api
      .get(config["API_URL"] + `/api/batches/product/${productId}`, { headers: authStore.authHeader() })
      .then((response) => {
        const batches = response.data;
        const validBatches = batches
            .filter((batch: any) => !batch.expirationDate || new Date(batch.expirationDate) > new Date())
            .sort((a: any, b: any) => new Date(a.expirationDate).getTime() - new Date(b.expirationDate).getTime());

        productExpirations.value[productId] = validBatches.length > 0
            ? new Date(validBatches[0].expirationDate).toLocaleDateString()
            : '–';
      })
      .catch((error) => {
        console.error(`Errore expiration per product ${productId}:`, error.response?.data || error.message);
        productExpirations.value[productId] = '–';
      });
}

async function fetchTags() {
  await api
      .get(config["API_URL"] + '/tags', { headers: authStore.authHeader() })
      .then((response) => {
        allTags.value = response.data;
      })
      .catch((error) => console.error('Error fetching tags:', error));
}

function editProduct(productId: number) {
  router.push({ name: 'AdminEditProduct', params: { id: productId } });
}

async function deleteProduct(productId: number) {
  if (!confirm("Are you sure you want to delete this product?")) return;
  await api
      .delete(config["API_URL"] + `/products/${productId}`, { headers: authStore.authHeader() })
      .then(() => {
        fetchProducts();
      })
      .catch((error) => console.error('Error deleting product:', error));
}
</script>