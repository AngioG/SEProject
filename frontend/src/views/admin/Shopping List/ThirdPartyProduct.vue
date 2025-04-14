<template>
  <v-toolbar color="primary">
    <v-icon icon="mdi-cart-outline" style="margin-left:2%"></v-icon>
    <v-toolbar-title>Add a third party product to the cart</v-toolbar-title>
    <v-spacer></v-spacer>
    <v-btn
        class="mr-4" color="white"
        variant="outlined"
        @click="router.back()">
      Back
    </v-btn>
  </v-toolbar>
  <v-container>
    <v-card class="pa-4" elevation="4">

      <v-form ref="form" @submit.prevent="submitForm()">

        <v-text-field
            v-model="product.name"
            label="Product Name"
            :rules="[rules.required]"
            outlined
            class="mb-3"
        />

        <v-text-field
            v-model="product.description"
            label="Description"
            outlined
            class="mb-3"
        />

        <v-text-field
            v-model="product.price"
            prefix="€"
            label="Price"
            :rules="[rules.required]"
            outlined
            type="number"
            class="mb-3">
        </v-text-field>

        <v-row class="mt-4" dense>
          <v-spacer></v-spacer>
          <v-col cols="12" sm="4">
            <v-btn block type="submit" color="primary">Add to cart</v-btn>
          </v-col>
        </v-row>
      </v-form>

      <v-alert v-if="message" :type="alertType" class="mt-3">
        {{ message }}
      </v-alert>
    </v-card>
  </v-container>
</template>

<script lang="ts" setup>
import {ref} from 'vue';
import {useAuthStore} from '@/stores/AuthStore';
import {PermissionStore} from '@/stores/PermissionStore';
import {ThirdPartyProduct} from "@/models/ThirdPartyProduct";
import axios from "axios";
import config from "../../../../config";
import router from "@/router";
import {useRoute} from "vue-router";

const route = useRoute()
const authStore = useAuthStore();
const permissionStore = PermissionStore();
permissionStore.isAllowed("manage_shopping_list");

const product = ref(new ThirdPartyProduct("", "", 0));

const message = ref<string | null>(null);
const alertType = ref<'success' | 'error'>('success');

const rules = {
  required: (value: string | number) => !!value || 'This field is required',
  //Use third party products for discounts!
  //positive: (value: number) => value > 0 || 'Price must be greater than zero',
};

async function submitForm() {
  await axios.post(config["API_URL"] + '/shopping-list/thirdParty/' + permissionStore.UserID, product.value, {headers: authStore.authHeader()})
      .then(async res => {
        message.value = 'Product saved successfully!';
        alertType.value = 'success';
        await new Promise(resolve => setTimeout(resolve, 1000));
        await router.push("/admin/shoppingList/"+route.params.id);
      }).catch (error =>{
    message.value = 'Failed to save product!';
    alertType.value = 'error';
  });
}

</script>