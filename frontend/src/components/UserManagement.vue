<template>
    <button @click="OpenUserManagement"> User Management</button>
    <div v-if="open">
        List of users
    </div>
</template>

<script>
    export default{
        data() {
            return {
                open: false
            }
        },
        methods: {
            OpenUserManagement() {
                this.open = !this.open
            }
        }
    }
</script>

<style scoped>
div {
    display: block

}
buttons {
  display: flex;
  justify-content: flex-start; /* Aligns items to the left */
  align-items: flex-start; /* Aligns items to the top */
  height: 100vh; /* Full viewport height */
  margin: 0; /* Remove default body margin */
}

</style>
