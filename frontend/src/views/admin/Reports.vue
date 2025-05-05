<template>
  <v-card elevation="4" class="pa-4">
    <v-toolbar flat color="primary" dark class="rounded mb-4">
      <v-icon icon="mdi-bug" style="margin-left:2%"></v-icon>
      <v-toolbar-title>Reports</v-toolbar-title>
    </v-toolbar>

    <div class="mb-4">
      <v-btn
          style="height: inherit"
          :to="'/admin'"
          color="secondary"
          class="mr-2 py-1">
        <v-icon icon="mdi-arrow-left"></v-icon>
      </v-btn>
    </div>

    <v-card color="tertiary">
      <v-card-title>Stock Report</v-card-title>
      <v-card-subtitle>Download Report in PDF format</v-card-subtitle>
      <v-btn :disabled="st_report.length==0" @click="downloadCSV(st_report, 'stock')" class="ma-4" color="primary">Download</v-btn>
      <v-card-subtitle>View Report</v-card-subtitle>
      <v-btn v-if="!stock" @click="stock = true;" class="ma-4" color="primary">View</v-btn>
      <v-card v-if="stock" class="ma-4 pa-4">
        <div class="d-flex justify-space-between">
          <p>Stock Report</p>
          <v-btn @click="stock = false;" color="secondary" size="small">Close</v-btn>
        </div>
        <v-divider class="my-4" thickness="3" />
        <v-table v-if="st_report.length">
          <thead>
          <tr>
            <th class="text-left mr-2" v-for="(header, index) in st_tableHeaders" :key="index">
              {{ header }}
            </th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="(row, rowIndex) in st_tableData" :key="rowIndex">
            <td v-for="(cell, cellIndex) in row" :key="cellIndex">{{ cell }}</td>
          </tr>
          </tbody>
        </v-table>
      </v-card>
    </v-card>

    <v-card color="tertiary" class="mt-4">
      <v-card-title>Projects Report</v-card-title>
      <v-card-subtitle>Download Report in PDF format</v-card-subtitle>
      <v-btn :disabled="pr_report.length==0" @click="downloadCSV(pr_report, 'project')" class="ma-4" color="primary">Download</v-btn>
      <v-card-subtitle>View Report</v-card-subtitle>
      <v-btn v-if="!project" @click="project = true" class="ma-4" color="primary">View</v-btn>
      <v-card v-if="project" class="ma-4 pa-4">
        <div class="d-flex justify-space-between">
          <p>Projects Report: </p>
          <v-btn @click="project = false" color="secondary" size="small">Close</v-btn>
        </div>
        <v-divider class="my-4" thickness="3" />
        <v-table v-if="pr_report.length">
          <thead>
          <tr>
            <th class="text-left mr-2" v-for="(header, index) in pr_tableHeaders" :key="index">
              {{ header }}
            </th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="(row, rowIndex) in pr_tableData" :key="rowIndex">
            <td v-for="(cell, cellIndex) in row" :key="cellIndex">{{ cell }}</td>
          </tr>
          </tbody>
        </v-table>
      </v-card>
    </v-card>

    <v-card color="tertiary" class="mt-4">
      <v-card-title>Events Report</v-card-title>
      <v-card-subtitle>Download Report in PDF format</v-card-subtitle>
      <v-btn :disabled="ev_report.length==0" @click="downloadCSV(ev_report, 'event')"  class="ma-4" color="primary">Download</v-btn>
      <v-card-subtitle>View Report</v-card-subtitle>
      <v-btn v-if="!event" @click="event = true" class="ma-4" color="primary">View</v-btn>
      <v-card v-if="event" class="ma-4 pa-4">
        <div class="d-flex justify-space-between">
          <p>Events Report</p>
          <v-btn @click="event = false" color="secondary" size="small">Close</v-btn>
        </div>
        <v-divider class="my-4" thickness="3" />
        <v-table v-if="ev_report.length">
          <thead>
          <tr>
            <th class="text-left mr-2" v-for="(header, index) in ev_tableHeaders" :key="index">
              {{ header }}
            </th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="(row, rowIndex) in ev_tableData" :key="rowIndex">
            <td v-for="(cell, cellIndex) in row" :key="cellIndex">{{ cell }}</td>
          </tr>
          </tbody>
        </v-table>
      </v-card>
    </v-card>

  </v-card>
</template>

<script setup lang="ts">

import {onMounted, ref} from "vue";
import config from "../../../config";
import axios from "axios";
import {useAuthStore} from "@/stores/AuthStore";

const project = ref(false);
const event = ref(false);
const stock = ref(false);

const auth = useAuthStore();

const pr_report = ref("");
const pr_tableData = ref([]);
const pr_tableHeaders = ref([]);

const ev_report = ref("");
const ev_tableData = ref([]);
const ev_tableHeaders = ref([]);

const st_report = ref("");
const st_tableData = ref([]);
const st_tableHeaders = ref([]);

async function getProjectReport()
{
  const report = await axios.get(config['API_URL'] + "/api/reporting/ProjectReport", {headers: auth.authHeader()})
  if(report && report.data)
  {
    pr_report.value = report.data;
    const { headers, data } = parseCSV(pr_report.value);
    pr_tableData.value = data;
    pr_tableHeaders.value = headers;
  }
  else { console.log(report.status); }
}

async function getEventReport()
{
  const report = await axios.get(config['API_URL'] + "/api/reporting/EventReport", {headers: auth.authHeader()})
  if(report && report.data)
  {
    ev_report.value = report.data;
    const { headers, data } = parseCSV(ev_report.value);
    ev_tableData.value = data;
    ev_tableHeaders.value = headers;
  }
  else { console.log(report.status); }
}

async function getStockReport()
{
  const report = await axios.get(config['API_URL'] + "/api/reporting/StockReport", {headers: auth.authHeader()})
  if(report && report.data)
  {
    st_report.value = report.data;
    const { headers, data } = parseCSV(st_report.value);
    st_tableData.value = data;
    st_tableHeaders.value = headers;
  }
  else { console.log(report.status); }
}

function parseCSV(csv: string) {
  const rows = csv.split("\n");
  const headers = rows[0].split(",");
  const data = rows.slice(1).map(row => row.split(","));

  return { headers, data }; // Return both headers and data
}

function downloadCSV(report: string, name: string) {
  const csvContent = "data:text/csv;charset=utf-8," + report;
  const encodedUri = encodeURI(csvContent);
  const link = document.createElement("a");
  link.setAttribute("href", encodedUri);
  const reportName = name + "_report.csv";
  link.setAttribute("download", reportName);
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
}

onMounted(()=>{
  getProjectReport();
  getEventReport();
  getStockReport();
})

</script>

<style scoped>

</style>