<template>
    <v-card elevation="4" class="pa-4">
      <v-toolbar flat color="primary" dark class="rounded mb-4">
        <v-icon icon="mdi-package-variant" style="margin-left:2%"></v-icon>
        <v-toolbar-title>Batch Management</v-toolbar-title>
      </v-toolbar>

    <v-btn color="primary" class="mr-2" @click="goBack">
      <v-icon left>mdi-arrow-left</v-icon> Go back to Product Management
    </v-btn>

    <v-btn color="red" class="" @click="deleteEmptyBatches">
      <v-icon left>mdi-trash-can-outline</v-icon> Delete Empty Batches
    </v-btn>

    <v-card class="mt-4" color="tertiary">
      <v-card-title>Valid Batches for {{ productName }}</v-card-title>
      <v-data-table :items="validBatches" :headers="headers" class="bg-tertiary text-white">
        <template v-slot:item.expirationDate="{ item }">
          <span>{{ item.expirationDate ? new Date(item.expirationDate).toLocaleDateString() : '–' }}</span>
        </template>
        <template v-slot:item.actions="{ item }">
          <v-btn class="mr-2" color="blue" rounded="lg" size="small" icon @click="openEditDialog(item)">
            <v-icon>mdi-pencil</v-icon>
          </v-btn>
          <v-btn color="red" rounded="lg" size="small" icon @click="deleteBatch(item.id)">
            <v-icon>mdi-delete</v-icon>
          </v-btn>
        </template>
      </v-data-table>
    </v-card>

    <v-card class="mt-4" color="tertiary">
      <v-card-title>Expired Batches</v-card-title>
      <v-data-table :items="expiredBatches" :headers="headers" class="bg-tertiary text-white">
        <template v-slot:item.expirationDate="{ item }">
          <span class="text-red">{{ item.expirationDate ? new Date(item.expirationDate).toLocaleDateString() : '–' }}</span>
        </template>
        <template v-slot:item.actions="{ item }">
          <v-btn color="blue" icon @click="openEditDialog(item)">
            <v-icon>mdi-pencil</v-icon>
          </v-btn>
          <v-btn color="red" icon @click="deleteBatch(item.id)">
            <v-icon>mdi-delete</v-icon>
          </v-btn>
        </template>
      </v-data-table>
    </v-card>

    <v-card class="mt-4 pa-4" color="tertiary">
      <v-card-title>Add New Batch</v-card-title>
      <v-form ref="form" @submit.prevent="submitBatch">
        <v-text-field v-model="newBatch.quantity" label="Quantity" type="number" outlined class="mb-3" />
        <v-text-field v-model="newBatch.purchasePrice" label="Purchase Price" type="number" step="0.01" outlined class="mb-3" />
        <v-text-field v-model="newBatch.expirationDate" label="Expiration Date" type="date" outlined class="mb-3" />
        <v-btn type="submit" color="green">Add Batch</v-btn>
      </v-form>
    </v-card>

    <v-dialog v-model="editDialog" max-width="500px">
      <v-card>
        <v-card-title>Edit Batch</v-card-title>
        <v-card-text>
          <v-form ref="editForm" @submit.prevent="updateBatch">
            <v-text-field v-model="editedBatch.quantity" label="Quantity" type="number" outlined class="mb-3" />
            <v-text-field v-model="editedBatch.purchasePrice" label="Purchase Price" type="number" step="0.01" outlined class="mb-3" />
            <v-text-field v-model="editedBatch.expirationDate" label="Expiration Date" type="date" outlined class="mb-3" />
            <v-btn type="submit" color="primary">Update Batch</v-btn>
          </v-form>
        </v-card-text>
        <v-card-actions>
          <v-btn color="red" text @click="editDialog = false">Cancel</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </v-card>
</template>

<script>
import { useRoute, useRouter } from 'vue-router';
import { onMounted, ref, computed } from 'vue';
import api from '@/axios';
import { useAuthStore } from '@/stores/AuthStore';
import { PermissionStore } from "@/stores/PermissionStore";

export default {
  setup() {
    const authStore = useAuthStore();
    const route = useRoute();
    const router = useRouter();
    const permissionStore = PermissionStore();

    const productId = route.params.productId;
    const productName = ref('');
    const batches = ref([]);
    const newBatch = ref({ quantity: 0, purchasePrice: 0.0, expirationDate: '' });
    const editedBatch = ref({});
    const editDialog = ref(false);

    const headers = [
      { text: 'Quantity', value: 'quantity' },
      { text: 'Purchase Price', value: 'purchasePrice' },
      { text: 'Purchase Date', value: 'purchaseDate' },
      { text: 'Expiration Date', value: 'expirationDate' },
      { text: 'Actions', value: 'actions', sortable: false },
    ];

    const validBatches = computed(() =>
        batches.value.filter(batch =>
            !batch.expirationDate || new Date(batch.expirationDate) >= new Date()
        )
    );

    const expiredBatches = computed(() =>
        batches.value.filter(batch =>
            batch.expirationDate && new Date(batch.expirationDate) < new Date()
        )
    );

    const fetchBatches = async () => {
      try {
        const response = await api.get(`/api/batches/product/${productId}`, {
          headers: authStore.authHeader()
        });
        batches.value = response.data;

        const productResponse = await api.get(`/products/${productId}`, {
          headers: authStore.authHeader()
        });
        productName.value = productResponse.data.name;
      } catch (error) {
        console.error('Error fetching batches:', error);
      }
    };

    const goBack = () => {
      router.push('/admin/products');
    };

    const deleteEmptyBatches = async () => {
      if (!confirm('Are you sure you want to delete empty batches?')) return;
      try {
        await api.delete(`/products/${productId}/batches/empty`, {
          headers: authStore.authHeader()
        });
        await fetchBatches();
        alert('Empty batches deleted successfully.');
      } catch (error) {
        console.error('Error deleting empty batches:', error);
        alert('Failed to delete empty batches.');
      }
    };

    const submitBatch = async () => {
      try {
        await api.post('/api/batches', {
          productId: productId,
          quantity: newBatch.value.quantity,
          purchasePrice: newBatch.value.purchasePrice,
          expirationDate: newBatch.value.expirationDate || null
        }, {
          headers: authStore.authHeader()
        });

        newBatch.value = { quantity: 0, purchasePrice: 0.0, expirationDate: '' };
        await fetchBatches();
      } catch (error) {
        console.error('Error adding batch:', error);
      }
    };

    const deleteBatch = async (batchId) => {
      if (!confirm('Are you sure you want to delete this batch?')) return;
      try {
        await api.delete(`/api/batches/${batchId}`, {
          headers: authStore.authHeader()
        });
        await fetchBatches();
      } catch (error) {
        console.error('Error deleting batch:', error);
        alert('Failed to delete batch: ' + (error.response?.data || 'Unknown error'));
      }
    };

    const openEditDialog = (batch) => {
      editedBatch.value = {
        ...batch,
        expirationDate: batch.expirationDate ? batch.expirationDate.split('T')[0] : ''
      };
      editDialog.value = true;
    };

    const updateBatch = async () => {
      if (editedBatch.value.quantity === 0) {
        alert('To delete a batch, use the delete button. You cannot set quantity to 0.');
        return;
      }
      try {
        await api.put(`/api/batches/${editedBatch.value.id}`, {
          productId: productId,
          quantity: editedBatch.value.quantity,
          purchasePrice: editedBatch.value.purchasePrice,
          expirationDate: editedBatch.value.expirationDate || null
        }, {
          headers: authStore.authHeader()
        });

        editDialog.value = false;
        await fetchBatches();
      } catch (error) {
        console.error('Error updating batch:', error);
        alert('Failed to update batch: ' + (error.response?.data || 'Unknown error'));
      }
    };

    onMounted(() => {
      permissionStore.isAllowed("manage_products");
      fetchBatches();
    });

    return {
      productId,
      productName,
      batches,
      validBatches,
      expiredBatches,
      newBatch,
      editedBatch,
      editDialog,
      headers,
      fetchBatches,
      goBack,
      submitBatch,
      deleteBatch,
      openEditDialog,
      updateBatch,
      deleteEmptyBatches
    };
  },
};
</script>