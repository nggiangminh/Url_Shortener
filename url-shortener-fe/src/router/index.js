import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import UrlRedirect from '../components/UrlRedirect.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/:shortCode',
    name: 'UrlRedirect',
    component: UrlRedirect,
    props: true
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
