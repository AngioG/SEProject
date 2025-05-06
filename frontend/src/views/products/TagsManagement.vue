<template>
  <v-card elevation="4" class="pa-4">
    <v-toolbar flat color="primary" dark class="rounded mb-4">
      <v-icon icon="mdi-tag" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Manage Tags</v-toolbar-title>
    </v-toolbar>

      <v-form @submit.prevent="saveTag">
        <v-text-field
            v-model="newTag.name"
            label="New Tag Name"
            :rules="[rules.required]"
            outlined
            class="mb-3"
        ></v-text-field>

        <v-btn class="mb-3 mr-2" color="secondary" to="/admin/products">
          <v-icon icon="mdi-arrow-left"></v-icon>BACK</v-btn>
        <v-btn type="submit" color="primary" class="mb-3">Add Tag</v-btn>
      </v-form>

      <v-alert v-if="message" :type="alertType" class="mb-3">{{ message }}</v-alert>

      <v-data-table
          :headers="headers"
          :items="tags"
          item-value="id"
          class="elevation-1 mt-5 bg-tertiary text-white"
          hide-default-footer
      >
        <template #item.name="{ item }">
          <v-text-field
              v-model="item.name"
              hide-details
              density="compact"
              class="ma-0"
              style="min-width: 200px"
          ></v-text-field>
        </template>

        <template #item.actions="{ item }">
          <div class="text-right">
            <v-btn size="small" rounded="lg" icon color="green" class="ma-1" @click="updateTag(item)">
              <v-icon>mdi-content-save</v-icon>
            </v-btn>
            <v-btn size="small" rounded="lg" icon color="red" class="ma-1" @click="deleteTag(item.id)">
              <v-icon>mdi-delete</v-icon>
            </v-btn>
          </div>
        </template>
      </v-data-table>
    </v-card>
</template>

<script lang="ts" setup>
import { onMounted, ref } from 'vue';
import api from '@/axios';
import { useAuthStore } from '@/stores/AuthStore';
import { PermissionStore } from "@/stores/PermissionStore";

const permissionStore = PermissionStore();
permissionStore.isAllowed('manage_products')
const authStore = useAuthStore();

const headers = [
  { title: 'Name', key: 'name' },
  { title: 'Actions', key: 'actions', sortable: false, align:'end'},
];

const tags = ref<any[]>([]);
const newTag = ref({ name: '' });
const message = ref<string | null>(null);
const alertType = ref<'success' | 'error'>('success');

const rules = {
  required: (v: string) => !!v || 'This field is required',
};

const fetchTags = async () => {
  try {
    const res = await api.get('tags', { headers: authStore.authHeader() });
    tags.value = res.data;
  } catch (err) {
    message.value = 'Failed to load tags';
    alertType.value = 'error';
  }
};

const saveTag = async () => {
  try {
    const res = await api.post('tags', newTag.value, { headers: authStore.authHeader() });
    tags.value.push(res.data);
    newTag.value = { name: '' };
    message.value = 'Tag created successfully';
    alertType.value = 'success';
  } catch {
    message.value = 'Failed to create tag';
    alertType.value = 'error';
  }
};

const updateTag = async (tag: any) => {
  try {
    await api.put(`tags/${tag.id}`, tag, { headers: authStore.authHeader() });
    message.value = 'Tag updated';
    alertType.value = 'success';
  } catch {
    message.value = 'Failed to update tag';
    alertType.value = 'error';
  }
};

const deleteTag = async (id: number) => {
  try {
    await api.delete(`tags/${id}`, { headers: authStore.authHeader() });
    tags.value = tags.value.filter(t => t.id !== id);
    message.value = 'Tag deleted';
    alertType.value = 'success';
  } catch {
    message.value = 'Failed to delete tag';
    alertType.value = 'error';
  }
};

onMounted(() => {
  fetchTags();
});
</script>