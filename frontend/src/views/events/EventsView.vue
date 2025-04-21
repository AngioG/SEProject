<script lang="ts" setup>
import {computed, onMounted, ref} from 'vue';
import axios from 'axios';
import {useRouter} from 'vue-router';
import {useAuthStore} from "@/stores/AuthStore";
import config from "../../../config";
import api from "@/axios"
import {User} from "@/models/User";
import {PermissionStore} from "@/stores/PermissionStore";

const permissionStore = PermissionStore()
const authStore = useAuthStore();
const events = ref([]);
const searchQuery = ref('');
const startDate = ref('');
const endDate = ref('');
const router = useRouter();
const currentPage = ref(1); // Track the current page
const eventsPerPage = 3; // Number of events per page
const errorMessage = ref(''); // For holding error messages
const snackbarError = ref(false); // To show the snackbar
const snackbarSuccess = ref(false); // To show the snackbar
const loggedInUser = ref(User)
const successMessage = ref(''); // For holding error messages
const isLoading = ref(true)

const permissionStore = PermissionStore()
function getParticipants(event)
{
  return event.participants.filter(
      (user) => !user.visibleInEvents
  ).length;
}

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



const fetchEvents = async () => {
  try {
    const getUserResponse = await axios.get( config["API_URL"] + `/users/current`, {
      headers: authStore.authHeader()
    });
    loggedInUser.value = getUserResponse.data;
    const response = await api.get('/events', {
      headers: authStore.authHeader()
    });
    events.value = response.data;

    for (let event of events.value) {
      if (event.coverPictureURL) {
        try {
          const imageResponse = await api.get(
              `/images/${event.coverPictureURL}`,
              {
                headers: authStore.authHeader(),
                responseType: "blob",
              }
          );
          event.coverPictureURL = URL.createObjectURL(imageResponse.data);
        } catch (imgError) {
          console.error(`Error loading image for event ${event.id}:`, imgError);
          snackbarError.value = true;
          errorMessage.value = "There was a problem loading the images, please try again later";
        }
      }
    }
  } catch (error) {
    console.error('Error fetching events:', error);
    snackbarError.value = true;
    errorMessage.value = "There was a problem fetching the events, please try again later";
  } finally {
    setTimeout(() => {
      isLoading.value = false; // Set loading to false after a short delay
      console.log("Loading finished."); // Check loading state
    }, 500);  // Delay in milliseconds (500ms = 0.5s)
  }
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
      snackbarError.value = true;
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

const joinEvent = async (eventId: number) => {
  try {
    const response = await api.put( `/events/join/${eventId}`, loggedInUser.value, {
      headers: authStore.authHeader()
    });
    // Handle success response
    console.log('Successfully joined the event', response.data);
    snackbarSuccess.value = true;
    successMessage.value = "You have successfully joined the event!"
    // Wait for 3 seconds (Snackbar visibility) and then reload the page
    setTimeout(() => {
      window.location.reload(); // Reload the page after Snackbar disappears
    }, 3000); // 3000 ms = 3 seconds
  } catch (error) {
    // Handle error
    console.error('Error joining event:', error);
    snackbarError.value = true;
    errorMessage.value = "There was a problem joining the event, please try again later";
  }
}
const leaveEvent = async (eventId: number) => {
  try {
    const response = await api.put( `/events/leave/${eventId}`, loggedInUser.value, {
      headers: authStore.authHeader()
    });
    // Handle success response
    console.log('Successfully left the event', response.data);
    snackbarSuccess.value = true;
    successMessage.value = "Successfully left the event!";
    // Wait for 3 seconds (Snackbar visibility) and then reload the page
    setTimeout(() => {
      window.location.reload(); // Reload the page after Snackbar disappears
    }, 3000); // 3000 ms = 3 seconds
  } catch (error) {
    // Handle error
    console.error('Error leaving event:', error);
    snackbarError.value = true;
    errorMessage.value = "There was a problem leaving the event, please try again later";
  }
}
// Check if the logged-in user is already a participant of the event
const isUserParticipant = (event) => {
  // Check if event has participants and if the logged-in user is among them
  return event.participants.some(p => p.id === loggedInUser.value.id);
};

onMounted(() => {
  permissionStore.isAllowed("see_events");
  fetchEvents();});
</script>

<template>
  <v-container fluid class="main-container">
    <v-toolbar color="primary">
      <v-icon icon="mdi-calendar" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Events</v-toolbar-title>
    </v-toolbar>

    <!-- Loading State -->
    <v-row v-if="isLoading" justify="center">
      <v-col cols="12" class="text-center">
        <v-progress-circular indeterminate color="primary"></v-progress-circular>
        <p>Loading Events...</p>
      </v-col>
    </v-row>

    <v-row v-else justify="center">
      <v-col cols="12" md="10">
        <v-card class="pa-5">
          <v-container>
            <v-row justify="end" class="mb-5">
              <v-btn
                  v-if="permissionStore.hasPermission('join_events')"
                  color="secondary"
                  prepend-icon="mdi-account-check"
                  class="text-white"
                  @click="router.push({name : 'JoinedEvents'})"
              >
                View My Joined Events
              </v-btn>
            </v-row>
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
              <!-- Join Button or Delete Button based on user participation -->
              <v-col cols="4"
                     class="d-flex justify-end actions-col"
                      v-if="permissionStore.hasPermission('manage_products')">
                <v-btn
                    v-if="!isUserParticipant(event)"
                    color="primary"
                    icon="mdi-account-plus"
                    @click="joinEvent(event.id)">
                </v-btn>
                <v-btn
                    v-else
                    color="red"
                    icon="mdi-account-minus"
                    @click="leaveEvent(event.id)">
                </v-btn>
              </v-col>

              <v-col cols="12" class="d-flex justify-center">
                <img
                    v-if="event.coverPictureURL"
                    :src="event.coverPictureURL"
                    class="cover-image"
                    alt="Event Cover"
                />
                <p v-else class="no-image">No Image Available</p>
              </v-col>

              <v-col cols="12">
                <v-divider></v-divider>
              </v-col>
            </v-row>
            <!-- Pagination Controls -->
            <v-row justify="center" class="mt-5">
              <v-col cols="auto">
                <v-btn @click="isLoading = true;prevPage" :disabled="currentPage === 1">Previous</v-btn>
                <v-btn @click="isLoading = true;nextPage" :disabled="currentPage * eventsPerPage >= filteredEvents.length">Next</v-btn>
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
  </v-container>
  <!-- Error Snackbar -->
  <v-snackbar v-model="snackbarError" timeout="3000" color="red" top>
    {{ errorMessage }}
    <v-btn color="white" text @click="snackbarError = false">Close</v-btn>
  </v-snackbar>
  <v-snackbar v-model="snackbarSuccess" color="success" timeout="3000">
    {{successMessage}}
    <v-btn color="white" text @click="snackbarSuccess = false">Close</v-btn>
  </v-snackbar>
</template>

<style scoped>
.cover-image {
  max-width: 100%;
  max-height: 300px;
  object-fit: cover;
}

.no-image {
  color: #999;
  font-style: italic;
}

.event-row {
  margin-bottom: 20px;
}
</style>
