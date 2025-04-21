<script lang="ts" setup>
import {computed, onMounted, ref} from 'vue';
import {useRouter} from 'vue-router';
import {useAuthStore} from "@/stores/AuthStore";
import api from "@/axios"
import {PermissionStore} from "@/stores/PermissionStore";

const permissionStore = PermissionStore()
// Access authentication store for authorization headers
const authStore = useAuthStore();
// Reactive reference to store event data
const events = ref([]);
// Reactive references for error handling
const errorMessage = ref('');
const snackbarVisible = ref(false);
// Vue Router instance for navigation
const router = useRouter();
const searchQuery = ref('');
const startDate = ref('');
const endDate = ref('');
const currentPage = ref(1); // Track the current page
const eventsPerPage = 5; // Number of events per page
const isLoading = ref(true);
const permissionStore = PermissionStore()
function getParticipants(event)
{
  return event.participants.filter(
      (user) => !user.visibleInEvents
  ).length;
}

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
    const response = await api.get('/events', { headers: authStore.authHeader() });
    events.value = response.data;

    // Loop through events and fetch corresponding images if available
    for (let event of events.value) {
      if (event.coverPictureURL) {
        try {
          const imageResponse = await api.get(
              `/images/${event.coverPictureURL}`,
              {
                headers: authStore.authHeader(), // Include authorization header
                responseType: "blob", // Fetch image as a blob
              }
          );
          // Convert blob to object URL and set it as the new coverPictureURL
          event.coverPictureURL = URL.createObjectURL(imageResponse.data);
        } catch (imgError) {
          console.error(`Error loading image for event ${event.id}:`, imgError);
          errorMessage.value = 'Error loading event images.';
          snackbarVisible.value = true;
        }
      }
    }
  } catch (error) {
    console.error('Error fetching events:', error);
    errorMessage.value = 'Failed to fetch events. Please try again later.';
    snackbarVisible.value = true;
  } finally {
    setTimeout(() => {
      isLoading.value = false; // Set loading to false after a short delay
      console.log("Loading finished."); // Check loading state
    }, 500);  // Delay in milliseconds (500ms = 0.5s)
  }
};

// Function to delete an event with confirmation
const deleteEvent = async (eventId: number) => {
  if (!confirm("Are you sure you want to delete this event?")) return;
  try {
    await api.delete(`/events/${eventId}`, { headers: authStore.authHeader() });
    await fetchEvents(); // Refresh event list after deletion
  } catch (error) {
    console.error('Error deleting event:', error);
    errorMessage.value = 'Failed to delete event. Please try again later.';
    snackbarVisible.value = true;
  }
};

// Function to navigate to the edit event page
const editEvent = (eventId: number) => {
  router.push({ name: 'EditEvent', params: { id: eventId } });
};
// ✅ Computed Filter: Name + Date Range
const filteredEvents = computed(() => {
  const nameQuery = searchQuery.value.trim().toLowerCase();

  return events.value.filter(event => {
    const nameMatch = event.name.toLowerCase().includes(nameQuery);

    // Date filtering logic
    const eventDate = event.date ? new Date(event.date) : null;
    const start = startDate.value ? new Date(startDate.value) : null;
    const end = endDate.value ? new Date(endDate.value) : null;

    // Set time for start date to 00:00 (start of the day)
    if (start) {
      start.setHours(0, 0, 0, 0);
    }

    // Set time for end date to 23:59 (end of the day)
    if (end) {
      end.setHours(23, 59, 59, 999);
    }

    if ((start > end || end < start) && (start && end)){
      console.error('Start date must be smaller than the end date');
      errorMessage.value = 'Please select a start date smaller than the end date';
      snackbarVisible.value = true;
      return;
    }

    let dateMatch = true; // default: match all if no range
    if (start && end && eventDate) {
      dateMatch = eventDate >= start && eventDate <= end;
    } else if (start && eventDate) {
      dateMatch = eventDate >= start;
    } else if (end && eventDate) {
      dateMatch = eventDate <= end;
    }

    return nameMatch && dateMatch;
  });
});
// 📝 Paginate filtered events
const paginatedEvents = computed(() => {
  const start = (currentPage.value - 1) * eventsPerPage;
  const end = currentPage.value * eventsPerPage;
  return filteredEvents.value.slice(start, end);
});

// Handlers for changing pages
const nextPage = () => {
  if (currentPage.value * eventsPerPage < filteredEvents.value.length) {
    currentPage.value++;
  }
  setTimeout(() => {
    isLoading.value = false; // Set loading to false after a short delay
    console.log("Loading finished."); // Check loading state
  }, 500);  // Delay in milliseconds (500ms = 0.5s)
};

const prevPage = () => {
  if (currentPage.value > 1) {
    currentPage.value--;
  }
  setTimeout(() => {
    isLoading.value = false; // Set loading to false after a short delay
    console.log("Loading finished."); // Check loading state
  }, 500);  // Delay in milliseconds (500ms = 0.5s)
};

// Fetch events when the component is mounted
onMounted(()=>{
  permissionStore.isAllowed("manage_events");
  fetchEvents;
});
</script>

<template>
  <v-container fluid class="main-container">
    <!-- Top Toolbar -->
    <v-toolbar color="primary">
      <v-icon icon="mdi-calendar" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Event Management</v-toolbar-title>
    </v-toolbar>

    <!-- Loading State -->
    <v-row v-if="isLoading" justify="center">
      <v-col cols="12" class="text-center">
        <v-progress-circular indeterminate color="primary"></v-progress-circular>
        <p>Loading Events...</p>
      </v-col>
    </v-row>

    <!-- Event List -->
    <v-row v-else justify="center">
      <v-col cols="12" md="10">
        <v-card class="pa-5">
          <v-container>
            <!-- 🔎 Search by Name -->
            <v-text-field
                v-model="searchQuery"
                label="Search events by name"
                prepend-inner-icon="mdi-magnify"
                clearable
                outlined
                class="mb-5"
            ></v-text-field>

            <!-- 📅 Search by Date Range -->
            <v-row class="mb-5">
              <v-col cols="12" md="6">
                <v-text-field
                    v-model="startDate"
                    label="Start Date"
                    type="date"
                    prepend-inner-icon="mdi-calendar-start"
                    clearable
                    outlined
                ></v-text-field>
              </v-col>
              <v-col cols="12" md="6">
                <v-text-field
                    v-model="endDate"
                    label="End Date"
                    type="date"
                    prepend-inner-icon="mdi-calendar-end"
                    clearable
                    outlined
                ></v-text-field>
              </v-col>
            </v-row>
            <!-- 📝 Filtered and Paginated Events -->
            <v-row v-for="(event, index) in paginatedEvents" :key="index" class="event-row">
              <!-- First row: Event Details -->
              <v-col cols="8">
                <h3>{{ event.name }}</h3>
                <p><strong>Description:</strong> {{ event.description }}</p>
                <p><strong>Date:</strong> {{ formatDate(event.date) }}</p>
                <p><strong>Location:</strong> {{ event.location }}</p>
                <p><strong>Duration:</strong> {{ event.duration + ' ' + 'minutes'}}</p>
                <p><strong>Participants:</strong>
                  <span class="ma-1" v-if="event.participants.length">
                    <span v-for="user in event.participants" :key="user.id" class="mr-1">
                      <v-chip size="small" color="black lighten-2" text-color="white" v-if="user.visibleInEvents || permissionStore.isAdmin()">
                        {{ user.firstName }} {{ user.lastName }}
                      </v-chip>
                    </span>
                    <v-chip size="small" color="black lighten-2" text-color="white" v-if="getParticipants(event)!=0 && !permissionStore.isAdmin()">
                      +{{getParticipants(event)}} others
                    </v-chip>
                  </span>
                  <span v-else>
                    &nbsp;No Participants
                  </span>
                </p>
              </v-col>

              <!-- Actions Column: Edit and Delete buttons -->
              <v-col cols="4" class="d-flex justify-end actions-col">
                <v-btn color="primary" icon="mdi-pencil" @click="editEvent(event.id)"></v-btn>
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
            <!-- Pagination Controls -->
            <v-row justify="center" class="mt-5">
              <v-col cols="auto">
                <v-btn @click="isLoading = true; prevPage" :disabled="currentPage === 1">Previous</v-btn>
                <v-btn @click="isLoading = true; nextPage" :disabled="currentPage * eventsPerPage >= filteredEvents.length">Next</v-btn>
              </v-col>
            </v-row>
            <!-- No Results -->
            <v-row v-if="filteredEvents.length === 0">
              <v-col cols="12" class="text-center">
                <p>No events found matching your search.</p>
              </v-col>
            </v-row>
          </v-container>
        </v-card>
      </v-col>
    </v-row>

    <!-- Add Event Button -->
    <v-row justify="center" class="mt-5" v-if="!isLoading">
      <v-col cols="12" sm="6" md="4">
        <v-btn color="green" block class="elevated-btn large-btn" @click="router.push({ name: 'AddEvent' })">
          <v-icon left>mdi-plus</v-icon> Add Event
        </v-btn>
      </v-col>
    </v-row>


    <!-- Error Snackbar for showing error messages -->
    <v-snackbar v-model="snackbarVisible" color="red" top>
      {{ errorMessage }}
      <v-btn color="white" text @click="snackbarVisible = false">Close</v-btn>
    </v-snackbar>
  </v-container>
</template>
