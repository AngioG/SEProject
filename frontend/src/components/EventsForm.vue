<script lang="ts" setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import axios from 'axios';
import { useAuthStore } from "@/stores/AuthStore";
import { Event } from '@/models/Event';
import { User } from "@/models/User";
import api from '@/axios';
import config from "../../config";

// Initialize authentication store
const authStore = useAuthStore();
// Get route and router instances
const route = useRoute();
const router = useRouter();

// Reactive event object
const event = ref({
  id: null,
  name: '',
  description: '',
  date: '',
  duration: 0,
  location: '',
  participants: new Set<{ User }>(), // Set of selected participants
  coverPictureURL: '',
});

// Track whether the user is editing an existing event
const isEditing = ref(false);
// Store selected file for upload
const selectedFile = ref<File | null>(null);
// Store list of users for participant selection
const users = ref<Array<User>>();
// Loading indicator state
const isLoading = ref(false); // Prevent multiple submissions
// Error message state
const errorMessage = ref(''); // For holding error messages
const snackbarVisible = ref(false); // To show the snackbar

// Fetch event details and users on component mount
onMounted(async () => {
  if (route.params.id) { // If an ID exists, we are editing an event
    isEditing.value = true;
    try {
      const res = await api.get(`/events/${route.params.id}`, { headers: authStore.authHeader() });
      event.value = res.data;
    } catch (error) {
      showError('Error fetching event details. Please try again later.');
    }
  } else {
    // If no ID, create a new event
    isEditing.value = false;
    event.value = {
      name: '', description: '', date: '', duration: 0, location: '', coverPictureURL: '', participants: [] };
  }

  // Fetch list of users
  try {
    const response = await axios.get(config["API_URL"] + '/users', {
      headers: authStore.authHeader(),  // Include authorization header
    });
    users.value = response.data; // Store fetched users
  } catch (error) {
    showError('Error fetching users. Please try again later.');
  }
});

// Handle file selection for image upload
const handleFileUpload = (e: Event) => {
  const input = e.target as HTMLInputElement;
  if (input.files && input.files.length > 0) {
    const file = input.files[0];
    // Check if the file is an image (JPEG, PNG, GIF, etc.)
    const validImageTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'];
    if (validImageTypes.includes(file.type)) {
      selectedFile.value = file;
    } else {
      // Show an error if the file is not an image
      showError('Please upload a valid image file (JPEG, PNG, GIF, WEBP).');
      selectedFile.value = null; // Clear the selected file if it's invalid
    }
  }
};

// Show error in a Snackbar
const showError = (message: string) => {
  errorMessage.value = message;
  snackbarVisible.value = true;
};

// Validate the form data before sending it
const validateForm = () => {
  if (!event.value.name || !event.value.description || !event.value.date || !event.value.duration || !event.value.location) {
    showError('Please fill in all the required fields (name, description, date, duration, and location).');
    return false;
  }
  if (event.value.duration<1){
    showError("Please select a duration larger than 0 (positive numbers)")
    return false;
  }
  return true
};

// Save or update event
const saveEvent = async () => {
  if (isLoading.value) return; // Prevent multiple submissions

  if (!validateForm()) return; // Validate form before proceeding

  isLoading.value = true; // Set loading state to true
  try {
    if (selectedFile.value) {
      // Upload the image first
      const formData = new FormData();
      formData.append("file", selectedFile.value);

      const imageResponse = await api.post('/images/uploadPicture', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
          ...authStore.authHeader()  // Include auth header
        }
      });
      event.value.coverPictureURL = imageResponse.data; // Store uploaded image filename
    }

    // Create event object with formatted date
    const eventDTO = new Event(
        event.value.name,
        event.value.description,
        new Date(event.value.date).toISOString(),  // Convert date to ISO format
        event.value.duration,
        event.value.location,
        event.value.coverPictureURL,  // Use stored image filename
        event.value.participants,
    );

    let eventResponse;

    if (isEditing.value) {
      // Update existing event using PUT
      eventResponse = await api.put(`/events/${event.value.id}`, eventDTO, {
        headers: {
          'Content-Type': 'application/json',  // Ensure JSON format
          ...authStore.authHeader()  // Include auth header
        }
      });
    } else {
      // Create new event using POST
      eventResponse = await api.post('/events', eventDTO, {
        headers: {
          'Content-Type': 'application/json',  // Ensure JSON format
          ...authStore.authHeader()  // Include auth header
        }
      });
    }

    console.log("Event created:", eventResponse.data);
    router.push("/events/admin"); // Navigate to event list page
  } catch (error) {
    if (error.response) {
      // Server-side error
      showError('Error creating event: ' + error.response.data.message || 'Please try again later.');
    } else {
      // Client-side error or network error
      showError('Network error or server is unavailable. Please try again later.');
    }
  } finally {
    isLoading.value = false; // Reset loading state
  }
};
</script>

<template>
  <v-container>
    <v-card class="pa-5" max-width="1000" outlined>
      <v-card-title class="text-h5">
        {{ isEditing ? 'Edit Event' : 'Add Event' }}
      </v-card-title>

      <!-- Form for creating or editing an event -->
      <v-form @submit.prevent="saveEvent">
        <v-text-field v-model="event.name" label="Event Name" required></v-text-field>
        <v-textarea v-model="event.description" label="Description" required></v-textarea>
        <v-text-field v-model="event.date" label="Event Date and Time" type="datetime-local" required></v-text-field>
        <v-text-field v-model="event.duration" label="Duration (minutes)" type="number" required></v-text-field>
        <v-text-field v-model="event.location" label="Location" required></v-text-field>

        <!-- Image Upload -->
        <v-file-input label="Cover Image" @change="handleFileUpload" :disabled="isLoading"></v-file-input>

        <!-- Participant selection -->
        <v-select
            v-model="event.participants"
            :items="users"
            label="Select Participants"
            multiple
            :item-title="user => `${user.firstName} ${user.lastName}`"
            item-value="id"
            return-object
            :disabled="isLoading"
        ></v-select>

        <!-- Action buttons -->
        <v-row class="mt-4" justify="end">
          <v-btn color="blue" type="submit" :loading="isLoading" :disabled="isLoading">
            {{ isEditing ? 'Update' : 'Create' }}
          </v-btn>
          <v-btn color="grey" class="ml-3" @click="router.push('/events/admin')">
            Cancel
          </v-btn>
        </v-row>
      </v-form>
    </v-card>
  </v-container>

  <!-- Error Snackbar -->
  <v-snackbar v-model="snackbarVisible" timeout="5000" color="red" top>
    {{ errorMessage }}
    <v-btn color="white" text @click="snackbarVisible = false">Close</v-btn>
  </v-snackbar>
</template>

<style scoped>
.elevated-btn {
  font-size: 1.2rem;
  font-weight: bold;
  padding: 14px 28px;
  border-radius: 10px;
}
</style>
