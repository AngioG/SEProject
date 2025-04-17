<template>
    <v-alert :type="alertType" class="mt-3">
        The transaction got cancelled please try again
    </v-alert>
</template>

<script>
  import {PermissionStore} from "@/stores/PermissionStore.js";

  const permissionStore = PermissionStore();
  permissionStore.isAllowed("add_money_paypal");

    export default {
        data() {
            return {
                alertType: "error",
            };
        },
    }
</script>