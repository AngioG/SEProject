<script lang="ts" setup>
import {onMounted, ref} from 'vue';
import {useRoute, useRouter} from 'vue-router';
import axios from 'axios';
import {useAuthStore} from "@/stores/AuthStore";
import {Event} from '@/models/Event';
import {User} from "@/models/User";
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
  startTime: '',
  endTime: '',
  location: '',
  participants: new Set<{ User }>(), // Set of selected participants
  coverPictureName: '',
});

// Track whether the user is editing an existing event
const isEditing = ref(false);
// Store list of users for participant selection
const users = ref<Array<User>>();
// Loading indicator state
const isLoading = ref(false); // Prevent multiple submissions
// Error message state
const errorMessage = ref(''); // For holding error messages
const snackbarVisible = ref(false); // To show the snackbar

const imageFile = ref<File | null>(null);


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
      name: '', description: '', startTime: '', endTime: '', duration: 0, location: '', coverPictureURL: '', participants: [] };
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


// Show error in a Snackbar
const showError = (message: string) => {
  errorMessage.value = message;
  snackbarVisible.value = true;
};

// Validate the form data before sending it
const validateForm = () => {
  if (!event.value.name || !event.value.description || !event.value.startTime || !event.value.endTime || !event.value.location) {
    showError('Please fill in all the required fields (name, description, date, duration, and location).');
    return false;
  }

  const start = new Date(event.value.startTime);
  const end = new Date(event.value.endTime);

  if (end <= start)
  {
    showError('End date must be after start date!')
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
    // Create event object with formatted date
    const eventDTO = new Event(
        event.value.name,
        event.value.description,
        new Date(event.value.startTime).toISOString(),  // Convert date to ISO format
        new Date(event.value.endTime).toISOString(),  // Convert date to ISO format
        event.value.location,
        event.value.coverPictureName,  // Use stored image filename
        event.value.participants,
    );

    let eventResponse;

    const formData = new FormData();
    formData.append("event", new Blob([JSON.stringify((eventDTO))], {type: "application/json"}))
    if(imageFile.value)
      formData.append("image", imageFile.value);

    if (isEditing.value) {
      // Update existing event using PUT
      eventResponse = await api.put(config["API_URL"] +`/events/${event.value.id}`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data',  // Ensure JSON format
          ...authStore.authHeader()  // Include auth header
        }
      });
    } else {
      // Create new event using POST
      eventResponse = await api.post(config["API_URL"] +'/events', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',  // Ensure JSON format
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
  <div class="pa-5">
    <h2 v-if="isEditing">Edit Event</h2>
    <h2 v-if="!isEditing">Add Event</h2>

      <!-- Form for creating or editing an event -->
      <v-form @submit.prevent="saveEvent" class="mt-2">
        <v-text-field v-model="event.name" label="Event Name" required></v-text-field>
        <v-textarea v-model="event.description" label="Description" required></v-textarea>
        <v-text-field v-model="event.startTime" label="Event Start Date and Time" type="datetime-local" required></v-text-field>
        <v-text-field v-model="event.endTime" label="Event End Date and Time" type="datetime-local" required></v-text-field>
        <v-text-field v-model="event.location" label="Location" required></v-text-field>

        <!-- Image Upload -->
        <v-file-input v-model="imageFile" label="Cover Image" accept="image/*" :disabled="isLoading"></v-file-input>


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
        <div class="d-flex justify-space-between">
          <v-btn color="secondary" @click="router.push('/events/admin')">
            Back
          </v-btn>
          <v-spacer></v-spacer>
          <v-btn color="success" type="submit" :loading="isLoading" :disabled="isLoading">
            {{ isEditing ? 'Update' : 'Create' }}
          </v-btn>
        </div>
      </v-form>
    </div>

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
