<template>
  <div class="url-form">
    <h2>Create Short URL</h2>
    
    <div class="form-tabs">
      <button 
        :class="{ active: activeTab === 'auto' }" 
        @click="activeTab = 'auto'"
      >
        Auto Generate
      </button>
      <button 
        :class="{ active: activeTab === 'custom' }" 
        @click="activeTab = 'custom'"
      >
        Custom Code
      </button>
    </div>

    <form @submit.prevent="handleSubmit" class="form">
      <div class="form-group">
        <label for="originalUrl">Original URL *</label>
        <input
          id="originalUrl"
          v-model="form.originalUrl"
          type="url"
          placeholder="https://example.com"
          required
          class="form-input"
        />
      </div>

      <div v-if="activeTab === 'custom'" class="form-group">
        <label for="shortCode">Custom Short Code</label>
        <input
          id="shortCode"
          v-model="form.shortCode"
          type="text"
          placeholder="my-custom-code"
          maxlength="10"
          pattern="[a-zA-Z0-9-_]+"
          class="form-input"
        />
        <small>Only letters, numbers, hyphens and underscores allowed (max 10 characters)</small>
      </div>

      <div class="form-group">
        <label for="expiresAt">Expiration Date (Optional)</label>
        <input
          id="expiresAt"
          v-model="form.expiresAt"
          type="datetime-local"
          class="form-input"
        />
      </div>

      <button type="submit" class="btn btn-primary" :disabled="loading">
        {{ loading ? 'Creating...' : 'Create Short URL' }}
      </button>
    </form>

    <div v-if="result" class="result">
      <h3>Short URL Created!</h3>
      <div class="short-url">
        <input 
          :value="result.shortUrl" 
          readonly 
          class="result-input"
        />
        <button @click="copyToClipboard" class="btn btn-secondary">
          Copy
        </button>
      </div>
      <p class="stats">
        <span>Original: {{ result.originalUrl }}</span>
        <span>Code: {{ result.shortCode }}</span>
        <span>Clicks: {{ result.clickCount }}</span>
      </p>
    </div>

    <div v-if="error" class="error">
      {{ error }}
    </div>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { urlService } from '../services/api'

export default {
  name: 'UrlForm',
  emits: ['url-created'],
  setup(props, { emit }) {
    const activeTab = ref('auto')
    const loading = ref(false)
    const error = ref('')
    const result = ref(null)

    const form = reactive({
      originalUrl: '',
      shortCode: '',
      expiresAt: ''
    })

    const handleSubmit = async () => {
      loading.value = true
      error.value = ''
      result.value = null

      try {
        const data = {
          originalUrl: form.originalUrl,
          expiresAt: form.expiresAt ? form.expiresAt + ':00' : null
        }

        let response
        if (activeTab.value === 'custom') {
          if (!form.shortCode) {
            throw new Error('Custom code is required')
          }
          data.shortCode = form.shortCode
          response = await urlService.createCustomUrl(data)
        } else {
          response = await urlService.createAutoUrl(data)
        }

        const urlData = response.data
        result.value = {
          shortUrl: urlData.shortUrl,
          originalUrl: urlData.originalUrl,
          shortCode: urlData.shortCode,
          clickCount: urlData.clickCount
        }

        // Emit event to parent
        emit('url-created', urlData)
        
        // Reset form
        form.originalUrl = ''
        form.shortCode = ''
        form.expiresAt = ''

      } catch (err) {
        error.value = err.response?.data?.message || err.message || 'An error occurred'
      } finally {
        loading.value = false
      }
    }

    const copyToClipboard = async () => {
      try {
        await navigator.clipboard.writeText(result.value.shortUrl)
        // You could add a toast notification here
      } catch (err) {
        console.error('Failed to copy:', err)
      }
    }

    return {
      activeTab,
      form,
      loading,
      error,
      result,
      handleSubmit,
      copyToClipboard
    }
  }
}
</script>

<style scoped>
.url-form {
  max-width: 600px;
  margin: 0 auto;
  padding: 2rem;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.form-tabs {
  display: flex;
  margin-bottom: 2rem;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #e2e8f0;
}

.form-tabs button {
  flex: 1;
  padding: 0.75rem 1rem;
  border: none;
  background: #f8fafc;
  cursor: pointer;
  transition: all 0.2s;
}

.form-tabs button.active {
  background: #3b82f6;
  color: white;
}

.form-tabs button:hover:not(.active) {
  background: #e2e8f0;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 600;
  color: #374151;
}

.form-input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 1rem;
  transition: border-color 0.2s;
}

.form-input:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.form-input[readonly] {
  background: #f9fafb;
  cursor: text;
}

small {
  color: #6b7280;
  font-size: 0.875rem;
}

.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 6px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-primary {
  background: #3b82f6;
  color: white;
  width: 100%;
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
  padding: 0.5rem 1rem;
}

.btn-secondary:hover {
  background: #4b5563;
}

.result {
  margin-top: 2rem;
  padding: 1.5rem;
  background: #f0f9ff;
  border: 1px solid #0ea5e9;
  border-radius: 8px;
}

.result h3 {
  margin: 0 0 1rem 0;
  color: #0369a1;
}

.short-url {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1rem;
}

.result-input {
  flex: 1;
  padding: 0.75rem;
  border: 1px solid #0ea5e9;
  border-radius: 6px;
  background: white;
  font-family: monospace;
  font-size: 0.875rem;
}

.stats {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  font-size: 0.875rem;
  color: #0369a1;
}

.error {
  margin-top: 1rem;
  padding: 1rem;
  background: #fef2f2;
  border: 1px solid #ef4444;
  border-radius: 6px;
  color: #dc2626;
}
</style>
