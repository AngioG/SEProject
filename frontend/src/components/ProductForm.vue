<template>
  <div>
    <h2>{{ productId ? 'Edit Product' : 'Add New Product' }}</h2>
    <form @submit.prevent="submitForm">
      <div>
        <label for="name">Name:</label>
        <input type="text" v-model="product.name" required />
      </div>
      <div>
        <label for="description">Description:</label>
        <input type="text" v-model="product.description" required />
      </div>
      <div>
        <label for="price">Price:</label>
        <input type="number" v-model="product.price" required />
      </div>
      <button type="submit">{{ productId ? 'Update' : 'Add' }} Product</button>
    </form>
  </div>
</template>

<script>
import api from '../axios';  // Importa la configurazione di axios
import { ref, onMounted } from 'vue';  // Importa i hooks di Vue

export default {
  data() {
    return {
      productId: this.$route.params.id || null, // Se esiste un ID nel percorso, è per la modifica
      product: {
        name: '',
        description: '',
        price: '',
      },
    };
  },
  created() {
    if (this.productId) {
      this.fetchProduct();  // Carica il prodotto se stai modificando un prodotto esistente
    }
  },
  methods: {
    async fetchProduct() {
      try {
        const response = await api.get(`products/${this.productId}`);
        this.product = response.data;  // Prepara i dati per la modifica
      } catch (error) {
        console.error("Error fetching product:", error);
      }
    },
    async submitForm() {
      try {
        if (this.productId) {
          await api.put(`products/${this.productId}`, this.product);  // Modifica il prodotto esistente
        } else {
          await api.post('products', this.product);  // Aggiungi un nuovo prodotto
        }
        this.$router.push('/products');  // Torna alla lista dei prodotti
      } catch (error) {
        console.error("Error submitting form:", error);
      }
    },
  },
};
</script>

<style scoped>
form {
  display: flex;
  flex-direction: column;
}
div {
  margin-bottom: 10px;
}
label {
  margin-right: 10px;
}
button {
  margin-top: 20px;
  padding: 10px;
  cursor: pointer;
}
</style>