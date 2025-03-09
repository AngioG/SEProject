<template>
  <v-toolbar color="primary">
    <v-icon icon="mdi-package-variant" style="margin-left:2%"></v-icon>
    <v-toolbar-title>Product Management Panel</v-toolbar-title>
  </v-toolbar>

  <div class="container">
    <ProductTable />
  </div>
</template>

<script lang="ts" setup>
import ProductTable from './ProductsTable.vue';
</script>