<template>
  <v-card class="d-flex flex-column ma-4 pt-3 text-center">
    <h1 style="color:red;">404 - Page Not Found</h1>
    <p>Sorry, we couldn't find the page you were looking for.</p>
    <v-btn class="ma-4" to="/">
      <v-icon class="mr-2" icon="mdi-home"></v-icon>
      Home
    </v-btn>
  </v-card>
</template>

<script>
export default {
  name: 'NotFound'
};
</script>

<style scoped>
.not-found {
  text-align: center;
  margin-top: 50px;
}

.not-found h1 {
  font-size: 3rem;
  color: #f44336; /* Red color */
}

.not-found p {
  font-size: 1.25rem;
}

.not-found a {
  color: #2196f3; /* Blue color */
  text-decoration: underline;
}
</style>
