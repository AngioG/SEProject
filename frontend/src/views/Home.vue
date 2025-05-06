<template>
  <div class="pa-5 text-center">
    <div class="d-flex flex-column justify-center">
      <v-img cover height="300px" max-height="300px" :src='config["API_URL"]+"/image/background.jpg"'>
        <div class="d-flex justify-center fill-height w-100 ">
          <v-img max-width="550px" cover :src='config["API_URL"]+"/image/imaginelab_logo.png"'>
          </v-img>
        </div>
      </v-img>
    </div>
    <v-alert
        class="mt-4 text-left"
        v-if="authStore.isLoggedIn && !permissionStore.hasPermission('email_verified')"
        color="error"
        icon="error"
        title="Verify your email address!"
        text="You have to verify your email address to use the features of this website. Check your inbox or click here to get another link."

    >
      <v-btn color="tertiary" class="mx-2" @click="sendVerificationEmail">Send New Link</v-btn>
    </v-alert>
    <div class="mt-4" v-if="permissionStore.hasPermission('see_events')">
      <v-card color="tertiary">
        <h2 class="mt-4">Upcoming Events</h2>
        <div v-for="event in events.slice(0,2)">
          <v-card
              :to="'/events/'"
              :title="event.name"
              hover
              class="ma-4"
              color="primary"
          >
            <div class="d-flex justify-center mb-4">
              <div class="mr-8">
                <p> {{ event.description }} </p>
                <p><strong>In {{ event.location }} </strong></p>
              </div>
              <v-divider class="border-opacity-50"
                         vertical color="white" thickness="4"></v-divider>
              <div class="ml-8">
                <div class="d-flex">
                  <v-icon>mdi-calendar-range</v-icon>
                  <p> Start: {{formatDate(event.startTime)}}</p>
                </div>
                <div class="d-flex">
                  <v-icon>mdi-calendar-range</v-icon>
                  <p> Stop: {{formatDate(event.endTime)}}</p>
                </div>
              </div>
            </div>
          </v-card>
        </div>
        <v-btn
            :to="'/events'" color="secondary" class="mb-4">
          See More</v-btn>
      </v-card>
    </div>
    <div class="d-flex justify-space-between mt-4">
      <v-card class="mr-4" color="tertiary">
        <h2 class="mt-4">Website Links</h2>
        <div v-for="website in websites" :key="website.id">
          <v-card
              :href="website.link"
              target="_blank"
              rel="noopener noreferrer"
              :title="website.name"
              :text="website.description"
              hover
              class="ma-4"
              color="primary"
          >
          </v-card>
        </div>
      </v-card>
      <v-card color="tertiary" v-if="permissionStore.hasPermission('see_projects')">
        <h2 class="mt-4">Our Projects</h2>
        <div v-for="project in projects.slice(0,2)" :key="project.id">
          <v-card
              :to="'/projects/' + project.id"
              :title="project.name"
              :text="project.description"
              hover
              class="ma-4"
              color="primary"
          >
          </v-card>
        </div>
        <v-btn
        :to="'/projects'" color="secondary" class="mb-4">
          See More</v-btn>
      </v-card>
    </div>
  </div>
</template>

<script lang="ts" setup>
import {onMounted, ref} from 'vue';
import {PermissionStore} from "@/stores/PermissionStore";
import {useAuthStore} from "@/stores/AuthStore";
import {Website} from "@/models/Website";
import {Id} from "@/models/User";
import axios from "axios";
import config from "../../config";
import {Project} from "@/models/Project";
import {Event} from "@/models/Event";

const authStore = useAuthStore()
const permissionStore = PermissionStore()

const websites = ref<Website[]>([])
const projects = ref<Project[]>([])
const events = ref<Event[]>([])



async function sendVerificationEmail() {
  const payload = new Id(permissionStore.UserID)
  await axios.post(config["API_URL"] + '/auth/newVerificationEmail', payload);
}

async function getWebsites() {
  try {
    const res = await axios.get(config["API_URL"] + '/websites');
    websites.value = res.data
  } catch (error) {
    console.error("Error getting websites: " + error);
  }
}

async function getProjects()
{
  if(!permissionStore.hasPermission("see_projects"))
    return;

  const res = await axios.get(config["API_URL"] + '/projects', {headers: authStore.authHeader()});
  if(res && res.data)
  {
    projects.value = res.data;
  }
  else
  {
    projects.value = [];
    console.log("No data returned from API: " + res.status)
  }
}

async function getEvents()
{
  if(!permissionStore.hasPermission("see_events"))
    return;

  const res = await axios.get(config["API_URL"] + '/events', {headers: authStore.authHeader()});
  if(res && res.data)
  {
    events.value = res.data;
  }
  else
  {
    events.value = [];
    console.log("No data returned from API: " + res.status)
  }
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

onMounted(() => {
  getWebsites();
  getProjects();
  getEvents();
});
</script>
