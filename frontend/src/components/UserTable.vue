<template>
  <div>
    <h1>User List</h1>
    <v-btn style="height: inherit" @click="getUsers">
        <v-icon icon="mdi-refresh"></v-icon>
    </v-btn>

    <v-btn style="height: inherit" href='/addUser'>
        <v-icon icon="mdi-plus"></v-icon>
    </v-btn>
  </div>
  <div>
    <v-table>
      <thead>
      <tr>
        <th class="text-left">First name</th>
        <th class="text-left">Last name</th>
        <th class="text-left">Email</th>
        <th class="text-left">Imaginecoin balance</th>
        <th class="text-left"></th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="user in users" :key="user.id">
        <td>{{ user.firstName }}</td>
        <td>{{ user.lastName }}</td>
        <td>{{ user.email }}</td>
        <td>{{ user.imagineCoinBalance }}</td>
        <td>
          <v-btn style="height: inherit" :to="'/editUser/' + user.id">
            <v-icon icon="mdi-pencil"></v-icon>
          </v-btn>
          <v-btn style="height: inherit" @click="deleteUser(user.id)">
            <v-icon icon="mdi-delete"></v-icon>
          </v-btn>
        </td>
      </tr>
      </tbody>
    </v-table>
  </div>
</template>
  
<script>
  import axios from 'axios'

  export default{
    name: 'Table',
    data () {
      return {
        users: null
      }
    },
    created() {
      this.getUsers()
    },
    methods: {
      async getUsers() {
        try {
          const response = await axios.get('http://localhost:8080/users');
          this.users = response.data;
        } catch (error) {
          console.error("Error fetching users:", error);
        }
      },
      async deleteUser(id) {
        try {
          await axios.delete('http://localhost:8080/users/' + id);
          this.getUsers()
        } catch (error) {
          console.error("Error deleting user with id ", id, ": ", error)
        }
      }
    }
  }
</script>