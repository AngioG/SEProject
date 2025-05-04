<template>
  <v-card elevation="4" class="pa-4">
    <v-toolbar flat color="primary" dark class="rounded mb-4">
      <v-icon icon="mdi-bug" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Reports</v-toolbar-title>
    </v-toolbar>

    <div class="mb-4">
      <v-btn
          style="height: inherit"
          :to="'/admin'"
          color="secondary"
          class="mr-2 py-1">
        <v-icon icon="mdi-arrow-left"></v-icon>
      </v-btn>
    </div>

    <v-card color="tertiary">
      <v-card-title>Stock Report</v-card-title>
      <v-card-subtitle>Download Report in PDF format</v-card-subtitle>
      <v-btn class="ma-4" color="primary">Download</v-btn>
      <v-card-subtitle>View Report</v-card-subtitle>
      <v-btn v-if="!stock" @click="stock = true;" class="ma-4" color="primary">View</v-btn>
      <v-card v-if="stock" class="ma-4 pa-4">
        <div class="d-flex justify-space-between">
          <p>Stock Report</p>
          <v-btn @click="stock = false;" color="secondary" size="small">Close</v-btn>
        </div>
        <p>test</p>
        <p>test</p>
        <p>test</p>
      </v-card>
    </v-card>

    <v-card color="tertiary" class="mt-4">
      <v-card-title>Projects Report</v-card-title>
      <v-card-subtitle>Download Report in PDF format</v-card-subtitle>
      <v-btn class="ma-4" color="primary">Download</v-btn>
      <v-card-subtitle>View Report</v-card-subtitle>
      <v-btn v-if="!project" @click="project = true" class="ma-4" color="primary">View</v-btn>
      <v-card v-if="project" class="ma-4 pa-4">
        <div class="d-flex justify-space-between">
          <p>Projects Report</p>
          <v-btn @click="project = false" color="secondary" size="small">Close</v-btn>
        </div>
        <p>test</p>
        <p>test</p>
        <p>test</p>
      </v-card>
    </v-card>

    <v-card color="tertiary" class="mt-4">
      <v-card-title>Events Report</v-card-title>
      <v-card-subtitle>Download Report in PDF format</v-card-subtitle>
      <v-btn class="ma-4" color="primary">Download</v-btn>
      <v-card-subtitle>View Report</v-card-subtitle>
      <v-btn v-if="!event" @click="event = true" class="ma-4" color="primary">View</v-btn>
      <v-card v-if="event" class="ma-4 pa-4">
        <div class="d-flex justify-space-between">
          <p>Events Report</p>
          <v-btn @click="event = false" color="secondary" size="small">Close</v-btn>
        </div>
        <p>test</p>
        <p>test</p>
        <p>test</p>
      </v-card>
    </v-card>

  </v-card>
</template>

<script setup lang="ts">

import {ref} from "vue";

const project = ref(false);
const event = ref(false);
const stock = ref(false);

</script>

<style scoped>

</style>