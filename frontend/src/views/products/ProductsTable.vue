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
    <v-row>
      <v-col cols="12">
        <v-card>
          <v-card-title>Product List</v-card-title>
          <v-data-table :items="products" :headers="headers">
            <template v-slot:item.actions="{ item }">
              <v-btn
                  color="blue" icon
                  @click="router.push({ name: 'AdminEditProduct', params: { id: item.id } })"
                  v-if="permissionStore.hasPermission('manage_products')">
                <v-icon>mdi-pencil</v-icon>
              </v-btn>
              <v-btn color="red" icon
                     @click="deleteProduct(item.id)"
                     v-if="permissionStore.hasPermission('manage_products')">
                <v-icon>mdi-delete</v-icon>
              </v-btn>
            </template>
          </v-data-table>
        </v-card>
      </v-col>
    </v-row>
    <v-row justify="center" class="mt-5" v-if="permissionStore.hasPermission('manage_products')">
      <v-col cols="12" sm="6" md="4">
        <v-btn color="green" block class="elevated-btn large-btn" @click="router.push({ name: 'AdminAddProduct' })">
          <v-icon left>mdi-plus</v-icon> Add Product
        </v-btn>
      </v-col>
    </v-row>
  </v-container>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted, defineEmits } from 'vue';
import { useRouter } from 'vue-router';
import axios from '@/axios';
import {PermissionStore} from "@/stores/PermissionStore";

const router = useRouter();
const emit = defineEmits(["manage-batches"]);
const permissionStore = PermissionStore()

const products = ref([]);
const allTags = ref([]);
const selectedTags = ref<number[]>([]);
const searchName = ref('');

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

    return matchesName && matchesTags;
  });
});

const fetchProducts = async () => {
  try {
    const response = await axios.get('products');
    products.value = response.data;
  } catch (error) {
    console.error('Error fetching products:', error);
  }
};

const fetchTags = async () => {
  try {
    const response = await axios.get('tags');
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
    await axios.delete(`products/${productId}`);
    fetchProducts();
  } catch (error) {
    console.error('Error deleting product:', error);
  }
};

onMounted(() => {
  fetchProducts();
  fetchTags();
});
</script>