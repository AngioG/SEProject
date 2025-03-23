<template>
  <v-toolbar color="primary">
    <v-icon icon="mdi-wrench" style="margin-left:2%"></v-icon>
    <v-toolbar-title>Admin Panel</v-toolbar-title>
  </v-toolbar>

  <v-row style="margin-top:2rem">
    <v-col cols="12" md="4">
      <v-card
          prepend-icon="mdi-account"
          title="Manage Users"
          text="Go to the user management panel"
          hover
          to="/admin/users"
      ></v-card>
    </v-col>
    <v-col cols="12" md="4">
      <v-card
          prepend-icon="mdi-account-group"
          title="Manage Groups"
          text="Go to the group management panel"
          hover
          to="/admin/groups"
      ></v-card>
    </v-col>
    <v-col cols="12" md="4">
      <v-card
          prepend-icon="mdi-key"
          title="Manage Permissions"
          text="Go to the permission management panel"
          hover
          to="/permissions"
      ></v-card>
    </v-col>
    <v-col cols="12" md="4">
      <v-card
          prepend-icon="mdi-alien-outline"
          title="Place older"
          text="Description"
          hover
          to="/home"
      ></v-card>
    </v-col>
    <v-col cols="12" md="4">
      <v-card
          prepend-icon="mdi-account-group"
          title="Manage Products"
          text="Create and edit products"
          hover
          to="/admin/products"
      ></v-card>
    </v-col>
    <v-col cols="12" md="4">
      <v-card
          prepend-icon="mdi-application"
          title="Manage Projects"
          text="Go to the project management panel"
          hover
          to="/projects/allProjects"
      ></v-card>
    </v-col>
      <v-col cols="12" md="4">
        <v-card
            prepend-icon="mdi-application"
            title="Manage Events"
            text="Go to the event management panel"
            hover
            to="/events/admin"
        ></v-card>
    </v-col>
  </v-row>
</template>

<script lang="ts" setup>
import { useAuthStore } from "@/stores/AuthStore";

const authStore = useAuthStore();
</script>