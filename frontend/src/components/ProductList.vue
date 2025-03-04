<template>
  <div>
    <h1>Product List</h1>
    <div v-if="loading">Loading...</div>
    <table v-else>
      <thead>
      <tr>
        <th>Name</th>
        <th>Description</th>
        <th>Price</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="product in products" :key="product.id">
        <td>{{ product.name }}</td>
        <td>{{ product.description }}</td>
        <td>{{ product.price }}</td>
      </tr>
      </tbody>
    </table>
  </div>
</template>

<script>
import api from '../axios';  // Importa la configurazione di axios

export default {
  data() {
    return {
      products: [],   // Array che conterrà i prodotti
      loading: true,  // Flag per la visualizzazione del caricamento
    };
  },
  created() {
    this.fetchProducts();  // Quando la componente viene creata, carica i prodotti
  },
  methods: {
    async fetchProducts() {
      try {
        const response = await api.get('products');  // Richiesta GET per ottenere i prodotti
        this.products = response.data;  // Memorizza i dati dei prodotti
      } catch (error) {
        console.error("Error fetching products:", error);
      } finally {
        this.loading = false;  // Disabilita il loading quando i dati sono caricati
      }
    },
  },
};
</script>

<style scoped>
table {
  width: 100%;
  border-collapse: collapse;
}
th, td {
  padding: 8px 12px;
  border: 1px solid #ddd;
}
</style>