<template>
  <v-card elevation="4" class="pa-4">
    <v-toolbar flat color="primary" dark class="rounded mb-4">
      <v-icon icon="mdi-wrench" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Admin Panel</v-toolbar-title>
    </v-toolbar>

    <v-row class="mt-1">
      <v-col cols="12" md="4" v-if="permissionStore.hasPermission('see_users')">
        <v-card
            color="tertiary"
            prepend-icon="mdi-account"
            title="Manage Users"
            text="Go to the user management panel"
            hover
            to="/admin/users"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4">
        <v-card
            color="tertiary"
            v-if="permissionStore.hasPermission('see_groups')"
            prepend-icon="mdi-account-group"
            title="Manage Groups"
            text="Go to the group management panel"
            hover
            to="/admin/groups"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4" v-if="permissionStore.hasPermission('see_permissions')">
        <v-card
            color="tertiary"
            prepend-icon="mdi-key"
            title="Manage Permissions"
            text="See all the application's permissions"
            hover
            to="/permissions"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4" v-if="permissionStore.hasPermission('manage_products')">
        <v-card
            color="tertiary"
            prepend-icon="mdi-account-group"
            title="Manage Products"
            text="Create and edit products"
            hover
            to="/admin/products"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4" v-if="permissionStore.hasPermission('manage_events')">
        <v-card
            color="tertiary"
            prepend-icon="mdi-application"
            title="Manage Events"
            text="Go to the event management panel"
            hover
            to="/events/admin"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4" v-if="permissionStore.hasPermission('manage_users')">
        <v-card
            color="tertiary"
            prepend-icon="mdi-check"
            title="Pending users"
            text="Approve or delete newly registered users"
            hover
            to="/admin/pending"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4" v-if="permissionStore.hasPermission('manage_shopping_list')">
        <v-card
            color="tertiary"
            prepend-icon="mdi-cart-outline"
            title="Manage Shopping Cart"
            text="Edit user's shopping lists"
            hover
            to="/admin/shoppingList"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4" v-if="permissionStore.hasPermission('manage_access_portal')">
        <v-card
            prepend-icon="mdi-link-box-variant"
            title="Manage Access Portal"
            text="Edit the links visible on the access portal."
            hover
            to="/admin/accessPortal"
            color="tertiary"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4" v-if="permissionStore.hasPermission('manage_access_portal')">
        <v-card
            prepend-icon="mdi-bug"
            title="Reports"
            text="Download stock, project and events reports."
            hover
            to="/admin/reports"
            color="tertiary"
        ></v-card>
      </v-col>
      <v-col cols="12" md="4" v-if="permissionStore.hasPermission('edit_conversion_rate')">
        <v-card
            color="tertiary"
            prepend-icon="mdi-cog"
            title="Admin settings"
            text="Change settings for the application"
            hover
            to="/admin/settings"
        ></v-card>
      </v-col>
    </v-row>
  </v-card>
</template>

<script lang="ts" setup>
import {PermissionStore} from "@/stores/PermissionStore";
import router from "@/router";

const permissionStore = PermissionStore();

if(!permissionStore.isAdmin()){
  router.back()
}
</script>