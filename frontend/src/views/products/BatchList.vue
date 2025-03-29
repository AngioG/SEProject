<template>
  <v-container>
    <!-- Toolbar -->
    <v-toolbar color="primary">
      <v-icon icon="mdi-package-variant" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Batch Management</v-toolbar-title>
    </v-toolbar>

    <!-- Go back button -->
    <v-btn color="primary" class="mt-4" @click="goBack">
      <v-icon left>mdi-arrow-left</v-icon> Go back to Product Management
    </v-btn>

    <!-- Batches Table -->
    <v-card class="mt-4">
      <v-card-title>Batches for {{ productName }}</v-card-title>
      <v-data-table :items="batches" :headers="headers">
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

    <!-- Add New Batch Form -->
    <v-card class="mt-4 pa-4">
      <v-card-title>Add New Batch</v-card-title>
      <v-form ref="form" @submit.prevent="submitBatch">
        <v-text-field v-model="newBatch.quantity" label="Quantity" type="number" outlined class="mb-3"></v-text-field>
        <v-text-field v-model="newBatch.purchasePrice" label="Purchase Price" type="number" step="0.01" outlined class="mb-3"></v-text-field>
        <v-btn type="submit" color="green">Add Batch</v-btn>
      </v-form>
    </v-card>

    <!-- Edit Batch Dialog -->
    <v-dialog v-model="editDialog" max-width="500px">
      <v-card>
        <v-card-title>Edit Batch</v-card-title>
        <v-card-text>
          <v-form ref="editForm" @submit.prevent="updateBatch">
            <v-text-field v-model="editedBatch.quantity" label="Quantity" type="number" outlined class="mb-3"></v-text-field>
            <v-text-field v-model="editedBatch.purchasePrice" label="Purchase Price" type="number" step="0.01" outlined class="mb-3"></v-text-field>
            <v-btn type="submit" color="primary">Update Batch</v-btn>
          </v-form>
        </v-card-text>
        <v-card-actions>
          <v-btn color="red" text @click="editDialog = false">Cancel</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- Error Snackbar -->
    <v-snackbar v-model="snackbarVisible" color="red" top>
      {{ errorMessage }}
      <v-btn color="white" text @click="snackbarVisible = false">Close</v-btn>
    </v-snackbar>
  </v-container>
</template>

<script>
import { useRoute, useRouter } from 'vue-router';
import { ref, onMounted } from 'vue';
import api from '@/axios';
import { useAuthStore } from '@/stores/AuthStore';

export default {
  setup() {
    const authStore = useAuthStore();
    const route = useRoute();
    const router = useRouter();

    const productId = route.params.productId;
    const productName = ref('');
    const batches = ref([]);
    const newBatch = ref({ quantity: 0, purchasePrice: 0.0 });
    const editedBatch = ref({});
    const editDialog = ref(false);

    const snackbarVisible = ref(false);  // Controls snackbar visibility
    const errorMessage = ref('');  // Holds error messages

    const headers = [
      { text: 'Quantity', value: 'quantity' },
      { text: 'Purchase Price', value: 'purchasePrice' },
      { text: 'Purchase Date', value: 'purchaseDate' },
      { text: 'Actions', value: 'actions', sortable: false },
    ];

    const fetchBatches = async () => {
      try {
        const response = await api.get(`/batches/product/${productId}`, {
          headers: authStore.authHeader()
        });
        batches.value = response.data;

        const productResponse = await api.get(`/products/${productId}`, {
          headers: authStore.authHeader()
        });
        productName.value = productResponse.data.name;
      } catch (error) {
        console.error('Error fetching batches:', error);
        errorMessage.value = 'Failed to load batches. Please try again later.';
        snackbarVisible.value = true; // Show error snackbar
      }
    };

    const goBack = () => {
      router.push('/admin/products');
    };

    const submitBatch = async () => {
      try {
        if (!validateFormNew()) return; // Validate form before proceeding
        await api.post('/batches', {
          productId: productId,
          quantity: newBatch.value.quantity,
          purchasePrice: newBatch.value.purchasePrice
        }, {
          headers: authStore.authHeader()
        });

        newBatch.value = { quantity: 0, purchasePrice: 0.0 };
        await fetchBatches();
      } catch (error) {
        console.error('Error adding batch:', error);
        errorMessage.value = 'Failed to add batch. Please try again later.';
        snackbarVisible.value = true; // Show error snackbar
      }
    };

    const deleteBatch = async (batchId) => {
      if (!confirm('Are you sure you want to delete this batch?')) return;
      try {
        await api.delete(`/batches/${batchId}`, {
          headers: authStore.authHeader()
        });
        await fetchBatches();
      } catch (error) {
        console.error('Error deleting batch:', error);
        errorMessage.value = 'Failed to delete batch. Please try again later.';
        snackbarVisible.value = true; // Show error snackbar
      }
    };

    const openEditDialog = (batch) => {
      editedBatch.value = { ...batch };
      editDialog.value = true;
    };
    const validateFormNew = () => {
      if (!newBatch.value.quantity || !newBatch.value.purchasePrice) {
        showError('Please fill in all the required fields (quantity and purchasePrice).');
        return false;
      }
      return true;
    };
    const validateFormEdit = () => {
      if (!editedBatch.value.quantity || !editedBatch.value.purchasePrice) {
        showError('Please fill in all the required fields (quantity and purchasePrice).');
        return false;
      }
      return true;
    };

    const updateBatch = async () => {
      try {
        if (!validateFormEdit()) return; // Validate form before proceeding
        await api.put(`/batches/${editedBatch.value.id}`, {
          quantity: editedBatch.value.quantity,
          purchasePrice: editedBatch.value.purchasePrice
        }, {
          headers: authStore.authHeader()
        });

        editDialog.value = false;
        await fetchBatches();
      } catch (error) {
        console.error('Error updating batch:', error);
        errorMessage.value = 'Failed to update batch. Please try again later.';
        snackbarVisible.value = true; // Show error snackbar
      }
    };

    onMounted(fetchBatches);

    return {
      productId,
      productName,
      batches,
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
      snackbarVisible,
      errorMessage,
    };
  },
};
</script>
