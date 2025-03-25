<template>
    <div>
    <v-toolbar color="secondary" style="margin-top:3%; margin-bottom:3%" >
        <v-icon icon="mdi-currency-eur" style="margin-left:2%"></v-icon>
        <v-toolbar-title>CHECKOUT</v-toolbar-title>
    </v-toolbar>

    <h2 class="mt-4 text-center">Shopping List</h2>
        <v-list>
            <v-list-item v-for="(shoppingProduct, index) in shoppingListProducts" :key="index" class="ma-2">

                <div class="d-flex justify-space-between w-100">
                    <div>{{ shoppingProduct.product.name }}</div>
                    <div>€{{ shoppingProduct.product.price }}</div>
                </div>

                <v-divider style="opacity: 0.5;"></v-divider>

            </v-list-item>
        </v-list>

        <v-card class="pa-4 ma-2" elevation="2">
            <div class="d-flex justify-space-between w-100">
                <div>Total: </div>
                <div>€{{ totalPrice }}</div>
            </div>
        </v-card>
    
    <v-alert v-if="alertType" :type="alertType" class="mt-3">
        {{ message }}
    </v-alert>

    <v-btn color="secondary" style="margin-top:3%; width: 100%" @click="finishCheckout">
        Pay with Imagine coin
    </v-btn>
  </div>
</template>

<script>
    import axios from 'axios';
    import config from "@/../config";
    import {useAuthStore} from "@/stores/AuthStore";
    import {PermissionStore} from "@/stores/PermissionStore.js";

    export default{
        data() {
            return {
                authStore: null,
                permissionStore: null,
                shoppingListProducts: null,
                alertType: null,
                message: "",
                totalPrice: 0
            }
        },
        async created() {
            this.authStore = useAuthStore();
            this.permissionStore = PermissionStore();
            this.refresch()
        },
        methods: {
            async refresch() {
                await this.fetchShoppingListProducts();
                this.getTotalPrice()
            },
            async finishCheckout() {
                // Remove the correct amount of imagine coins from the user that is logged-in
                try {
                    await axios.post(config["API_URL"] + '/users/removeCoins/' + this.totalPrice,
                    {},
                    {headers: this.authStore.authHeader()});
                } catch (error) {
                    if (error.response) {
                        if (error.response.status === 400) {
                            this.message = "You do not have enough coins to complete this purchase. Add to your balance and try again.";
                            this.alertType = "error"
                        } else {
                            console.error("Unexpected error: ", error.response.data);
                        }
                    } else {
                        console.error("Network or server error: ", error);
                    }
                    // Stop the checkout if the user does not have enough balance
                    return
                }

                // Remove all items from the shopping list
                try {
                    await axios.delete(config["API_URL"] + '/shopping-list/removeAll', {headers: this.authStore.authHeader()});
                } catch (error) {
                    console.error("Error deleting all products: ", error)
                }
                this.refresch()
                this.message = "Payment successfull"
                this.alertType = "success"
                
                window.location.href = "/products"
            },
            async fetchShoppingListProducts() {
                try {
                    const response = await axios.get(config["API_URL"] + "/shopping-list",  {headers: this.authStore.authHeader()})
                    const shoppingList = response.data;
                    this.shoppingListProducts = shoppingList.products
                } catch(error) {
                    console.error("Error fetching shopping list products:", error)
                }
            },
            getTotalPrice() {
                this.totalPrice = 0;
                for (let i = 0; i < this.shoppingListProducts.length; i++) {
                    this.totalPrice += this.shoppingListProducts[i].product.price;
                }
            }
        }
    }
</script>
