<template>
  <div class="redirect-page">
    <div class="redirect-content">
      <div class="loading-spinner" v-if="loading">
        <div class="spinner"></div>
        <p>Redirecting to your destination...</p>
      </div>
      
      <div class="error-content" v-else-if="error">
        <h2>⚠️ Link Not Found</h2>
        <p>{{ error }}</p>
        <button @click="goHome" class="btn btn-primary">
          Go to Homepage
        </button>
      </div>
      
      <div class="redirect-info" v-else>
        <h2>🔗 Redirecting...</h2>
        <p>You will be redirected to:</p>
        <div class="destination-url">
          <a :href="destinationUrl" target="_blank">{{ destinationUrl }}</a>
        </div>
        <p class="redirect-timer">
          Redirecting in <span class="countdown">{{ countdown }}</span> seconds
        </p>
        <div class="redirect-actions">
          <button @click="redirectNow" class="btn btn-primary" :disabled="hasRedirected">
            {{ hasRedirected ? 'Redirecting...' : 'Go Now' }}
          </button>
          <button @click="goHome" class="btn btn-secondary" :disabled="hasRedirected">
            Stay Here
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { urlService } from '../services/api'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const error = ref('')
const destinationUrl = ref('')
const countdown = ref(5)
const redirectTimer = ref(null)
const hasRedirected = ref(false)

const redirectNow = () => {
  if (destinationUrl.value && !hasRedirected.value) {
    hasRedirected.value = true
    
    // Clear the countdown timer
    if (redirectTimer.value) {
      clearInterval(redirectTimer.value)
      redirectTimer.value = null
    }
    
    // Redirect to the destination URL
    window.location.href = destinationUrl.value
  }
}

const goHome = () => {
  router.push('/')
}

const startCountdown = () => {
  redirectTimer.value = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0 && !hasRedirected.value) {
      hasRedirected.value = true
      
      // Clear the timer first
      if (redirectTimer.value) {
        clearInterval(redirectTimer.value)
        redirectTimer.value = null
      }
      // Then redirect
      window.location.href = destinationUrl.value
    }
  }, 1000)
}

const loadUrlData = async () => {
  try {
    const shortCode = route.params.shortCode
    const response = await urlService.getUrlByCode(shortCode)
    const urlData = response.data
    
    destinationUrl.value = urlData.originalUrl
    loading.value = false
    
    // Start countdown for auto-redirect
    startCountdown()
    
  } catch (err) {
    error.value = err.response?.data?.message || 'This short link is invalid or has expired.'
    loading.value = false
  }
}

onMounted(() => {
  loadUrlData()
})

onUnmounted(() => {
  if (redirectTimer.value) {
    clearInterval(redirectTimer.value)
    redirectTimer.value = null
  }
})
</script>

<style scoped>
.redirect-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 2rem;
}

.redirect-content {
  background: white;
  border-radius: 16px;
  padding: 3rem;
  text-align: center;
  max-width: 500px;
  width: 100%;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
}

.loading-spinner {
  padding: 2rem;
}

.spinner {
  width: 60px;
  height: 60px;
  border: 4px solid #e5e7eb;
  border-top: 4px solid #3b82f6;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-spinner p {
  color: #6b7280;
  font-size: 1.125rem;
}

.error-content h2 {
  color: #dc2626;
  margin-bottom: 1rem;
}

.error-content p {
  color: #6b7280;
  margin-bottom: 2rem;
}

.redirect-info h2 {
  color: #059669;
  margin-bottom: 1rem;
}

.redirect-info p {
  color: #6b7280;
  margin-bottom: 1rem;
}

.destination-url {
  background: #f3f4f6;
  padding: 1rem;
  border-radius: 8px;
  margin: 1.5rem 0;
  word-break: break-all;
}

.destination-url a {
  color: #3b82f6;
  text-decoration: none;
  font-weight: 600;
}

.destination-url a:hover {
  text-decoration: underline;
}

.redirect-timer {
  font-size: 1.125rem;
  color: #374151;
}

.countdown {
  font-weight: 700;
  color: #3b82f6;
  font-size: 1.25rem;
}

.redirect-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
  margin-top: 2rem;
}

.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  text-decoration: none;
  display: inline-block;
}

.btn-primary {
  background: #3b82f6;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background: #2563eb;
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  background: #6b7280;
  color: white;
}

.btn-secondary:hover:not(:disabled) {
  background: #4b5563;
}

.btn-secondary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

@media (max-width: 640px) {
  .redirect-content {
    padding: 2rem;
  }
  
  .redirect-actions {
    flex-direction: column;
  }
}
</style>
