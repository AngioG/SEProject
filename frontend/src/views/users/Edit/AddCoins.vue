<template>
    <v-toolbar color="secondary" style="margin-top:3%; margin-bottom:3%" >
        <v-icon icon="mdi-currency-eur" style="margin-left:2%"></v-icon>
        <v-toolbar-title>ADD IMAGINECOINS</v-toolbar-title>
    </v-toolbar>

    Enter the amount of Imagine coins you want to add:
    <v-text-field
        v-model="amount"
        :rules="[rules.required, rules.positive]"
    ></v-text-field>
  
    <v-alert v-if="message" :type="alertType" class="mt-3">
        {{ message }}
    </v-alert>

    <v-btn color="secondary" style="margin-top:3%; width: 100%" :to="'/profile/checkout/' + amount" :disabled="!isFormValid">
        Checkout
    </v-btn>
</template>

<script>
  export default {
    data() {
      return {
        amount: 0,
        message: null,
        alertType: "success",
        rules: {
          required: (value) => !!value || "This field is required",
          positive: (value) => value > 0 || "The field should be bigger than 0"
        },
        authStore: null,
        isFormValid: false,
      };
    },
    computed: {
      isFormValid() {
        return this.rules.required(this.amount) === true && this.rules.positive(this.amount) === true;
      }
    },
  };
</script>