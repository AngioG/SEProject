<template>
    checkout for an amount of: {{ amount }}
</template>

<script>
    import axios from "axios";
    import config from "@/../config";
    import {useAuthStore} from "@/stores/AuthStore";

    export default {
        data() {
            return {
                amount: 0
            }
        },
        created() {
            this.authStore = useAuthStore()
            this.amount = this.$route.params.amount
        },
        props: {
            amount: 0
        }
    }
</script>
