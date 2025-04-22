<template>
  <v-container>
    <v-card>
      <v-card-title>Product List</v-card-title>

      <v-row class="px-4 pt-2 pb-0" align="center" justify="start">
        <v-col cols="12" md="6" class="pb-2">
          <v-text-field
              v-model="searchName"
              label="Search by name"
              prepend-inner-icon="mdi-magnify"
              clearable
              @click:clear="searchName = ''"
              density="compact"
          />
        </v-col>

        <v-col cols="12" md="6" class="pb-2">
          <v-select
              v-model="selectedTags"
              :items="allTags"
              item-title="name"
              item-value="id"
              label="Filter by tags"
              multiple
              chips
              clearable
              prepend-inner-icon="mdi-tag-multiple"
              density="compact"
          ></v-select>
        </v-col>
      </v-row>

      <v-data-table :items="filteredProducts" :headers="headers">
        <template v-slot:item.price="{ item }">
          <span>{{ productPrices[item.id] !== 0 ? `${(productPrices[item.id] * conversion_rate).toFixed(2)} (€${productPrices[item.id].toFixed(2)})` : 'Out of stock' }}</span>
        </template>
        <template v-slot:item.actions="{ item }">
          <v-btn icon variant="text" class="mx-1" @click="editProduct(item.id)">
            <v-icon color="primary">mdi-pencil</v-icon>
          </v-btn>
          <v-btn icon variant="text" class="mx-1" @click="$emit('manage-batches', item.id)">
            <v-icon color="orange">mdi-package-variant-closed</v-icon>
          </v-btn>
          <v-btn icon variant="text" class="mx-1" @click="deleteProduct(item.id)">
            <v-icon color="red-darken-1">mdi-delete</v-icon>
          </v-btn>
        </template>
      </v-data-table>
    </v-card>
  </v-container>
</template>

<script lang="ts" setup>
import axios from "axios";
import config from "../../../config";
import { computed, defineEmits, onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import api from '@/axios';
import { useAuthStore } from '@/stores/AuthStore';
import { PermissionStore } from "@/stores/PermissionStore";

const router = useRouter();
const emit = defineEmits(["manage-batches"]);
const authStore = useAuthStore();
const permissionStore = PermissionStore();

const products = ref([]);
const productPrices = ref<Record<number, number>>({});
const allTags = ref([]);
const selectedTags = ref<number[]>([]);
const searchName = ref('');
const loading = ref(true);

const conversion_rate = ref<number>(1)

const headers = [
  { text: 'Name', value: 'name' },
  { text: 'Description', value: 'description' },
  { text: 'Price', value: 'price' },
  { text: 'Actions', value: 'actions', sortable: false },
];

const filteredProducts = computed(() => {
  return products.value.filter((product: any) => {
    const matchesName = product.name.toLowerCase().includes(searchName.value.toLowerCase());
    const matchesTags =
        selectedTags.value.length === 0 ||
        (product.tags &&
            selectedTags.value.every((selectedId) =>
                product.tags.some((tag: any) => tag.id === selectedId)
            ));
    return matchesName && matchesTags && productPrices.value[product.id] > 0;
  });
});

const fetchProducts = async () => {
  try {
    const response = await api.get('products', { headers: authStore.authHeader() });
    products.value = response.data;
    for (const product of products.value) {
      await fetchProductPrice(product.id);
    }
  } catch (error) {
    console.error('Error fetching products:', error);
  } finally {
    loading.value = false;
  }
};

const fetchProductPrice = async (productId: number) => {
  try {
    const response = await api.get(`products/${productId}/price`, { headers: authStore.authHeader() });
    productPrices.value[productId] = response.data;
  } catch (error) {
    productPrices.value[productId] = 0;
  }
};

const fetchTags = async () => {
  try {
    const response = await api.get('tags', { headers: authStore.authHeader() });
    allTags.value = response.data;
  } catch (error) {
    console.error('Error fetching tags:', error);
  }
};

const editProduct = (productId: number) => {
  router.push({ name: 'AdminEditProduct', params: { id: productId } });
};

const deleteProduct = async (productId: number) => {
  if (!confirm("Are you sure you want to delete this product?")) return;
  try {
    await api.delete(`products/${productId}`, { headers: authStore.authHeader() });
    fetchProducts();
  } catch (error) {
    console.error('Error deleting product:', error);
  }
};

async function getConversionRate() {
  try {
    const response = await axios.get(config["API_URL"] + '/paypal/conversion_rate', {headers: authStore.authHeader()});
    conversion_rate.value = response.data
    console.log("Conversion rate: ", response.data)
  } catch (error) {
    console.error("Error fetching conversion rate: " + error);
  }
}

onMounted(() => {
  fetchProducts();
  fetchTags();
  getConversionRate();
});
</script>
