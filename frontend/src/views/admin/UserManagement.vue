<template>
    <v-toolbar color="primary" >
      <v-icon icon="mdi-wrench" style="margin-left:2%"></v-icon>
      <v-toolbar-title>User Management Panel</v-toolbar-title>
    </v-toolbar>

    <div class="container">
        <UserTable></UserTable>
    </div>
  </template>

<script>
    import UserTable from '@/components/UserTable.vue'

    export default {
        components: { UserTable },
        data () {
            return {
                users: null
            }
        }
    }
</script>

