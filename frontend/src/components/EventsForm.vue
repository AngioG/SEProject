<script lang="ts" setup>
import {ref, onMounted} from 'vue';
import { useRoute, useRouter } from 'vue-router';
import axios from 'axios';
import {useAuthStore} from "@/stores/AuthStore"
import { Event } from '@/models/Event';
import {User} from "@/models/User";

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
  participants: new Set<{User}>(), // Set of selected participants
  coverPictureURL: '',
});

// Track whether the user is editing an existing event
const isEditing = ref(false);
// Store selected file for upload
const selectedFile = ref<File | null>(null);
// Store list of users for participant selection
const users = ref<Array<User>>();

// Fetch event details and users on component mount
onMounted(async () => {
  if (route.params.id) { // If an ID exists, we are editing an event
    isEditing.value = true;
    try {
      const res = await axios.get(`http://localhost:8080/api/events/${route.params.id}`, {headers: authStore.authHeader()});
      event.value = res.data;
    } catch (error) {
      console.error('Error fetching event:', error);
    }
  } else {
    // If no ID, create a new event
    isEditing.value = false;
    event.value = {
      name: '', description: '', date: '', duration: 0, location: '', coverPictureURL: '', participants: []};
  }

  // Fetch list of users
  try {
    const response = await axios.get('http://localhost:8080/users', {
      headers: authStore.authHeader(),  // Include authorization header
    });
    users.value = response.data; // Store fetched users
  } catch (error) {
    console.error("Error fetching users:", error);
  }
});

// Handle file selection for image upload
const handleFileUpload = (e: Event) => {
  const input = e.target as HTMLInputElement;
  if (input.files && input.files.length > 0) {
    selectedFile.value = input.files[0];
  }
};

// Save or update event
const saveEvent = async () => {
  try {
    if(selectedFile.value){
      // Upload the image first
      const formData = new FormData();
      formData.append("file", selectedFile.value);

      const imageResponse = await axios.post('http://localhost:8080/api/events/uploadPicture', formData, {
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
      eventResponse = await axios.put(`http://localhost:8080/api/events/${event.value.id}`, eventDTO, {
        headers: {
          'Content-Type': 'application/json',  // Ensure JSON format
          ...authStore.authHeader()  // Include auth header
        }
      });
    } else {
      // Create new event using POST
      eventResponse = await axios.post('http://localhost:8080/api/events', eventDTO, {
        headers: {
          'Content-Type': 'application/json',  // Ensure JSON format
          ...authStore.authHeader()  // Include auth header
        }
      });
    }

    console.log("Event created:", eventResponse.data);
    router.push("/events/admin"); // Navigate to event list page
  } catch (error) {
    console.error("Error creating event:", error);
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
        <v-file-input label="Cover Image" @change="handleFileUpload"></v-file-input>

        <!-- Participant selection -->
        <v-select
            v-model="event.participants"
            :items="users"
            label="Select Participants"
            multiple
            :item-title="user => `${user.firstName} ${user.lastName}`"
            item-value="id"
            return-object
        ></v-select>

        <!-- Action buttons -->
        <v-row class="mt-4" justify="end">
          <v-btn color="blue" type="submit">
            {{ isEditing ? 'Update' : 'Create' }}
          </v-btn>
          <v-btn color="grey" class="ml-3" @click="router.push('/events/admin')">
            Cancel
          </v-btn>
        </v-row>
      </v-form>
    </v-card>
  </v-container>
</template>

<style scoped>
.elevated-btn {
  font-size: 1.2rem;
  font-weight: bold;
  padding: 14px 28px;
  border-radius: 10px;
}
</style>