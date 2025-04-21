<script lang="ts" setup>
import {computed, onMounted, ref} from 'vue';
import axios from 'axios';
import api from "@/axios";
import config from "../../../config";
import {useAuthStore} from "@/stores/AuthStore";
import {useRouter} from 'vue-router';
import {User} from "@/models/User";
import {PermissionStore} from "@/stores/PermissionStore";

const permissionStore = PermissionStore()
const authStore = useAuthStore();
const events = ref([]);
const loggedInUser = ref(User);
const currentPage = ref(1);
const eventsPerPage = 3;
const router = useRouter();
const snackbarSuccess = ref(false);
const successMessage = ref('');
const errorMessage = ref(''); // For holding error messages
const snackbarError = ref(false); // To show the snackbar
const isLoading = ref(true);
const permissionStore = PermissionStore()
function getParticipants(event)
{
  return event.participants.filter(
      (user) => !user.visibleInEvents
  ).length;
}

const fetchJoinedEvents = async () => {
  try {
    const userResponse = await axios.get(config["API_URL"] + `/users/current`, {
      headers: authStore.authHeader()
    });
    loggedInUser.value = userResponse.data;

    const response = await api.get('/events', {
      headers: authStore.authHeader()
    });

    // Filter events to include only those the user joined
    events.value = response.data.filter(event =>
        event.participants.some((p: any) => p.id === loggedInUser.value.id)
    );

    // Optional: Load images if needed
    for (let event of events.value) {
      if (event.coverPictureURL) {
        try {
          const imageResponse = await api.get(`/images/${event.coverPictureURL}`, {
            headers: authStore.authHeader(),
            responseType: "blob",
          });
          event.coverPictureURL = URL.createObjectURL(imageResponse.data);
        } catch (imgError) {
          console.error(`Error loading image for event ${event.id}:`, imgError);
          snackbarError.value = true;
          errorMessage.value = "There was a problem loading the images, please try again later";
        }
      }
    }
  } catch (error) {
    console.error('Error fetching joined events:', error);
    snackbarError.value = true;
    errorMessage.value = "There was a problem fetching the events, please try again later";
  } finally {
    setTimeout(() => {
      isLoading.value = false; // Set loading to false after a short delay
      console.log("Loading finished."); // Check loading state
    }, 500);  // Delay in milliseconds (500ms = 0.5s)
  }
};

const paginatedEvents = computed(() => {
  const start = (currentPage.value - 1) * eventsPerPage;
  const end = currentPage.value * eventsPerPage;
  return events.value.slice(start, end);
});

const nextPage = () => {
  if (currentPage.value * eventsPerPage < events.value.length) currentPage.value++;
  setTimeout(() => {
    isLoading.value = false; // Set loading to false after a short delay
    console.log("Loading finished."); // Check loading state
  }, 500);  // Delay in milliseconds (500ms = 0.5s)
};

const prevPage = () => {
  if (currentPage.value > 1) currentPage.value--;
  setTimeout(() => {
    isLoading.value = false; // Set loading to false after a short delay
    console.log("Loading finished."); // Check loading state
  }, 500);  // Delay in milliseconds (500ms = 0.5s)
};

const leaveEvent = async (eventId: number) => {
  try {
    await api.put(`/events/leave/${eventId}`, loggedInUser.value, {
      headers: authStore.authHeader()
    });
    successMessage.value = "Successfully left the event!";
    snackbarSuccess.value = true;

    setTimeout(() => {
      window.location.reload();
    }, 3000);
  } catch (error) {
    console.error('Error leaving event:', error);
    snackbarError.value = true;
    errorMessage.value = "There was a problem leaving the event, please try again later";
  }
};

const formatDate = (dateString: string) => {
  if (!dateString) return "No Date";
  return new Intl.DateTimeFormat("en-GB", {
    year: "numeric", month: "short", day: "2-digit", hour: "2-digit", minute: "2-digit",
  }).format(new Date(dateString));
};

onMounted(() => {
  permissionStore.isAllowed("join_events");
  fetchJoinedEvents;});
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
                  color="secondary"
                  prepend-icon="mdi-magnify"
                  class="text-white"
                  @click="router.push({name : 'EventsView'})"
              >
                Search for events
              </v-btn>
            </v-row>
            <!-- 📝 Filtered and Paginated Events -->
            <v-row v-if="paginatedEvents.length" v-for="(event, index) in paginatedEvents" :key="index" class="event-row">
            <v-col cols="8">
                <h3>{{ event.name }}</h3>
                <p><strong>Description:</strong> {{ event.description }}</p>
                <p><strong>Date:</strong> {{ formatDate(event.date) }}</p>
                <p><strong>Location:</strong> {{ event.location }}</p>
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
              <v-col cols="4" class="d-flex justify-end actions-col">
                <v-btn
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

            <v-row v-else>
              <v-col cols="12" class="text-center">
                <p>You have not joined any events yet.</p>
              </v-col>
            </v-row>

            <!-- Pagination Controls -->
            <v-row justify="center" class="mt-5">
              <v-col cols="auto">
                <v-btn @click="prevPage" :disabled="currentPage === 1">Previous</v-btn>
                <v-btn @click="nextPage" :disabled="currentPage * eventsPerPage >= events.length">Next</v-btn>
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
