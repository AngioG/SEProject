<script setup>
import { defineComponent } from 'vue';
import { RouterLink } from 'vue-router';  // Importa il RouterLink per la navigazione
</script>

<template>
  <header>
    <img alt="Vue logo" class="logo" src="./assets/logo.svg" width="125" height="125" />

    <div class="wrapper">
      <h1>Product Management</h1>
      <nav>
        <!-- Link per navigare tra le diverse pagine -->
        <RouterLink to="/products">Product List</RouterLink>
        <RouterLink to="/products/new">Add Product</RouterLink>
      </nav>
    </div>
  </header>

  <!-- Visualizza i componenti in base alla route -->
  <main>
    <router-view></router-view>
  </main>
</template>

<style scoped>
header {
  line-height: 1.5;
}

.logo {
  display: block;
  margin: 0 auto 2rem;
}

nav {
  margin-top: 1rem;
}

nav a {
  margin-right: 1rem;
  text-decoration: none;
  color: #42b983;
  font-weight: bold;
}

@media (min-width: 1024px) {
  header {
    display: flex;
    place-items: center;
    padding-right: calc(var(--section-gap) / 2);
  }

  .logo {
    margin: 0 2rem 0 0;
  }

  header .wrapper {
    display: flex;
    place-items: flex-start;
    flex-wrap: wrap;
  }
}
</style>