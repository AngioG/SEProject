<script lang="ts" setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';
import { useAuthStore } from "@/stores/AuthStore";
import {PermissionStore} from "@/stores/PermissionStore";

// Access authentication store for authorization headers
const authStore = useAuthStore();
// Reactive reference to store event data
const events = ref([]);
// Vue Router instance for navigation
const router = useRouter();
const permissionStore = PermissionStore()

// Function to format date into a readable format
const formatDate = (dateString: string) => {
  if (!dateString) return "No Date";
  return new Intl.DateTimeFormat("en-GB", {
    year: "numeric",
    month: "short",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
  }).format(new Date(dateString));
};

// Function to fetch events from the backend API
const fetchEvents = async () => {
  try {
    console.log("Start fetching information");
    // Fetch events from API with authorization headers
    const response = await axios.get('http://localhost:8080/api/events', {headers: authStore.authHeader()});
    events.value = response.data;

    // Loop through events and fetch corresponding images if available
    for (let event of events.value) {
      if (event.coverPictureURL) {
        try {
          const imageResponse = await axios.get(
              `http://localhost:8080/api/images/${event.coverPictureURL}`,
              {
                headers: authStore.authHeader(), // Include authorization header
                responseType: "blob", // Fetch image as a blob
              }
          );
          // Convert blob to object URL and set it as the new coverPictureURL
          event.coverPictureURL = URL.createObjectURL(imageResponse.data);
        } catch (imgError) {
          console.error(`Error loading image for event ${event.id}:`, imgError);
        }
      }
    }
  } catch (error) {
    console.error('Error fetching events:', error);
  }
};

// Function to delete an event with confirmation
const deleteEvent = async (eventId: number) => {
  if (!confirm("Are you sure you want to delete this event?")) return;
  try {
    await axios.delete(`http://localhost:8080/api/events/${eventId}`, { headers: authStore.authHeader() });
    await fetchEvents(); // Refresh event list after deletion
  } catch (error) {
    console.error('Error deleting event:', error);
  }
};

// Function to navigate to the edit event page
const editEvent = (eventId: number) => {
  router.push({ name: 'EditEvent', params: { id: eventId } });
};

// Fetch events when the component is mounted
onMounted(fetchEvents);
</script>

<template>
  <v-container fluid class="main-container">
    <!-- Top Toolbar -->
    <v-toolbar color="primary">
      <v-icon icon="mdi-calendar" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Event Management</v-toolbar-title>
    </v-toolbar>

    <v-row justify="center">
      <v-col cols="12" md="10">
        <v-card class="pa-5">
          <v-container>
            <!-- Loop through events and render them dynamically -->
            <v-row v-for="(event, index) in events" :key="index" class="event-row">
              <!-- First row: Event Details -->
              <v-col cols="8">
                <h3>{{ event.name }}</h3>
                <p><strong>Description:</strong> {{ event.description }}</p>
                <p><strong>Date:</strong> {{ formatDate(event.date) }}</p>
                <p><strong>Location:</strong> {{ event.location }}</p>
                <p><strong>Participants:</strong>
                  <span v-if="event.participants.length">
                    {{ event.participants.map(p => p.firstName + ' ' + p.lastName).join(', ') }}
                  </span>
                  <span v-else>No Participants</span>
                </p>
              </v-col>

              <!-- Actions Column: Edit and Delete buttons -->
              <v-col cols="4" class="d-flex justify-end actions-col"
                     v-if="permissionStore.hasPermission('manage_products')">
                <v-btn color="blue" icon="mdi-pencil" @click="editEvent(event.id)"></v-btn>
                <v-btn color="red" icon="mdi-delete" @click="deleteEvent(event.id)"></v-btn>
              </v-col>

              <!-- Second row: Event Image Display -->
              <v-col cols="12" class="d-flex justify-center">
                <img
                    v-if="event.coverPictureURL"
                    :src="event.coverPictureURL"
                    class="cover-image"
                    alt="Event Cover"
                />
                <p v-else class="no-image">No Image Available</p>
              </v-col>
              <!-- Divider between events -->
              <v-col cols="12">
                <v-divider></v-divider>
              </v-col>
            </v-row>
          </v-container>
        </v-card>
      </v-col>
    </v-row>

    <!-- Add Event Button -->
    <v-row justify="center" class="mt-5">
      <v-col cols="12" sm="6" md="4">
        <v-btn color="green" block class="elevated-btn large-btn"
               @click="router.push({ name: 'AddEvent' })"
               v-if="permissionStore.hasPermission('manage_products')">
          <v-icon left>mdi-plus</v-icon> Add Event
        </v-btn>
      </v-col>
    </v-row>
  </v-container>
</template>
