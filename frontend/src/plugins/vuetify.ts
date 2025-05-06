/**
 * plugins/vuetify.ts
 *
 * Framework documentation: https://vuetifyjs.com`
 */

// Styles
import 'vuetify/styles'

// Composables
import {createVuetify} from 'vuetify'

// https://vuetifyjs.com/en/introduction/why-vuetify/#feature-guides
export default createVuetify({
  theme: {
    themes: {
      dark: {
        colors:{
          primary: '#1976D2',
          secondary: '#4d93e3',
          tertiary: '#333333',
          background: '#535353',
        }
      },
      light: {
        colors: {
          primary: '#1867C0',
          secondary: '#4fa5ff',
          tertiary: '#f6f6f6'
        },
      },
    },
  },
})
