<template>
  <div class="not-found">
    <h1>404 - Page Not Found</h1>
    <p>Sorry, we couldn't find the page you were looking for.</p>
    <router-link to="/">Go to Homepage</router-link>
  </div>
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
