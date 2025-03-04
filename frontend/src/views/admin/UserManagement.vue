<template>
    <v-toolbar color="primary" >
      <v-icon icon="mdi-wrench" style="margin-left:2%"></v-icon>
      <v-toolbar-title>User Management Panel</v-toolbar-title>
    </v-toolbar>
    <button @click="getUsers">Get users</button>
    Users {{ users }}
    <ul>
      <li v-for="user in users" :key="user.id" data-test="user">
          Test {{ user.name }}
      </li>
    </ul>
  </template>

<script>
    import axios from 'axios'

    export default {
        data () {
            return {
                users: null
            }
        },
        methods: {
            async getUsers() {
                try {
                    const response = await axios.get('http://localhost:8080/users');
                    this.users = response.data;
                    console.log(this.users);
                } catch (error) {
                    console.error("Error fetching users:", error);
                }
            }
        }
    }
</script>

