<template>
    <v-alert :type="alertType" class="mt-3">
        An error occured please try again
    </v-alert>
</template>

<script>
    export default {
        data() {
            return {
                alertType: "error",
            };
        },
    }
</script>