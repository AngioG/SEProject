<template>
  <v-container>
    <v-toolbar color="warning">
      <v-icon icon="mdi-calendar-alert" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Expiring Batches</v-toolbar-title>
    </v-toolbar>

    <v-row class="mt-4 mb-2" align="center" justify="start">
      <v-col cols="12" md="4">
        <v-text-field
            v-model.number="daysAhead"
            label="Days until expiration"
            type="number"
            min="1"
            outlined
            dense
        />
      </v-col>
      <v-col cols="12" md="4">
        <v-btn color="primary" class="mt-1" @click="fetchExpiringBatches">
          Load Expiring Batches
        </v-btn>
      </v-col>
    </v-row>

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
  </v-container>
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
