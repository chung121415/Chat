import { createApp } from 'vue'
import App from './App.vue'
import router from './router'


import { createPinia } from 'pinia'


import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import vi from 'element-plus/es/locale/lang/vi'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'


import PrimeVue from 'primevue/config';
import Aura from '@primevue/themes/aura'; 
import 'primeicons/primeicons.css';       


const app = createApp(App)


const pinia = createPinia()


app.use(pinia)
app.use(router)
app.use(ElementPlus, { locale: vi })


app.use(PrimeVue, {
  theme: {
    preset: Aura
  }
});



for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.mount('#app')
