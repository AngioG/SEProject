<template>
  <v-card elevation="4" class="pa-4">
    <v-toolbar flat color="warning" dark class="rounded mb-4">
      <v-icon icon="mdi-calendar-alert" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Expiring Batches</v-toolbar-title>
    </v-toolbar>

      <v-text-field
          v-model.number="daysAhead"
          label="Days until expiration"
          type="number"
          min="1"
          outlined
          dense
      />

    <div>
      <v-btn class="mb-3 mr-2" color="secondary" to="/admin/products">
        <v-icon icon="mdi-arrow-left"></v-icon>BACK</v-btn>
      <v-btn class="mb-3 mr-2" color="primary" @click="fetchExpiringBatches">
        Load Expiring Batches
      </v-btn>
    </div>

    <v-alert type="info" v-if="hasFetched && batches.length === 0" class="mt-4">
      No batches expiring within the next {{ daysAhead }} days.
    </v-alert>

    <v-data-table
        v-if="batches.length > 0"
        :headers="headers"
        :items="batches"
        class="mt-4"
    >
      <template v-slot:item.expirationDate="{ item }">
        {{ new Date(item.expirationDate).toLocaleDateString() }}
      </template>
      <template v-slot:item.product.name="{ item }">
        {{ item.product?.name || '–' }}
      </template>
    </v-data-table>
  </v-card>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useAuthStore } from '@/stores/AuthStore';
import api from '@/axios';
import config from "@/../config";

const authStore = useAuthStore();
const daysAhead = ref(7);
const batches = ref<any[]>([]);

const headers = [
  { text: 'Product Name', value: 'product.name' },
  { text: 'Quantity', value: 'quantity' },
  { text: 'Expiration Date', value: 'expirationDate' }
];

const hasFetched = ref(false);

const fetchExpiringBatches = async () => {
  try {
    const response = await api.get(config["API_URL"] + `/api/batches/expiring-soon?daysAhead=${daysAhead.value}`, {
      headers: authStore.authHeader()
    });
    batches.value = response.data;
  } catch (error) {
    console.error('Error fetching expiring batches:', error);
    batches.value = [];
  } finally {
    hasFetched.value = true;
  }
};

fetchExpiringBatches();
</script>
