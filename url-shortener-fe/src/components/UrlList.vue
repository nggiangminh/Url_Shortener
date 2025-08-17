<template>
  <div class="url-list">
    <div class="header">
      <h2>Your Short URLs</h2>
      <button @click="refreshUrls" class="btn btn-secondary" :disabled="loading">
        {{ loading ? 'Loading...' : 'Refresh' }}
      </button>
    </div>

    <div v-if="loading && urls.length === 0" class="loading">
      Loading URLs...
    </div>

    <div v-else-if="urls.length === 0" class="empty-state">
      <p>No URLs created yet. Create your first short URL above!</p>
    </div>

    <div v-else class="urls">
      <div v-for="url in urls" :key="url.id" class="url-item">
        <div class="url-info">
          <div class="short-url">
            <a :href="getShortUrl(url.shortCode)" target="_blank" class="short-link">
              {{ getShortUrl(url.shortCode) }}
            </a>
            <button @click="copyToClipboard(getShortUrl(url.shortCode))" class="btn btn-small">
              Copy
            </button>
          </div>
          
          <div class="original-url">
            <span class="label">Original:</span>
            <a :href="url.originalUrl" target="_blank" class="original-link">
              {{ url.originalUrl }}
            </a>
          </div>
          
          <div class="url-stats">
            <span class="stat">
              <span class="label">Code:</span>
              <code>{{ url.shortCode }}</code>
            </span>
            <span class="stat">
              <span class="label">Clicks:</span>
              <span class="click-count">{{ url.clickCount }}</span>
            </span>
            <span class="stat">
              <span class="label">Created:</span>
              <span>{{ formatDate(url.createdAt) }}</span>
            </span>
            <span v-if="url.expiresAt" class="stat">
              <span class="label">Expires:</span>
              <span>{{ formatDate(url.expiresAt) }}</span>
            </span>
          </div>
        </div>
        
        <div class="url-actions">
          <button @click="editUrl(url)" class="btn btn-small btn-secondary">
            Edit
          </button>
          <button @click="deleteUrl(url.id)" class="btn btn-small btn-danger">
            Delete
          </button>
        </div>
      </div>
    </div>

    <!-- Edit Modal -->
    <div v-if="editingUrl" class="modal-overlay" @click="closeEditModal">
      <div class="modal" @click.stop>
        <h3>Edit URL</h3>
        <form @submit.prevent="saveEdit">
          <div class="form-group">
            <label for="editOriginalUrl">Original URL</label>
            <input
              id="editOriginalUrl"
              v-model="editForm.originalUrl"
              type="url"
              required
              class="form-input"
            />
          </div>
          
          <div class="form-group">
            <label for="editShortCode">Short Code</label>
            <input
              id="editShortCode"
              v-model="editForm.shortCode"
              type="text"
              maxlength="10"
              pattern="[a-zA-Z0-9-_]+"
              required
              class="form-input"
            />
          </div>
          
          <div class="form-group">
            <label for="editExpiresAt">Expiration Date</label>
            <input
              id="editExpiresAt"
              v-model="editForm.expiresAt"
              type="datetime-local"
              class="form-input"
            />
          </div>
          
          <div class="modal-actions">
            <button type="button" @click="closeEditModal" class="btn btn-secondary">
              Cancel
            </button>
            <button type="submit" class="btn btn-primary" :disabled="saving">
              {{ saving ? 'Saving...' : 'Save' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { urlService } from '../services/api'

export default {
  name: 'UrlList',
  emits: ['url-updated', 'url-deleted'],
  setup(props, { emit }) {
    const urls = ref([])
    const loading = ref(false)
    const editingUrl = ref(null)
    const editForm = ref({})
    const saving = ref(false)

    const loadUrls = async () => {
      loading.value = true
      try {
        const response = await urlService.getAllUrls()
        urls.value = response.data
      } catch (err) {
        console.error('Error loading URLs:', err)
      } finally {
        loading.value = false
      }
    }

    const refreshUrls = () => {
      loadUrls()
    }

    const getShortUrl = (shortCode) => {
      return `${window.location.origin}/${shortCode}`
    }

    const copyToClipboard = async (text) => {
      try {
        await navigator.clipboard.writeText(text)
        // You could add a toast notification here
      } catch (err) {
        console.error('Failed to copy:', err)
      }
    }

    const formatDate = (dateString) => {
      if (!dateString) return 'N/A'
      return new Date(dateString).toLocaleDateString('vi-VN', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      })
    }

    const editUrl = (url) => {
      editingUrl.value = url
      editForm.value = {
        originalUrl: url.originalUrl,
        shortCode: url.shortCode,
        expiresAt: url.expiresAt ? new Date(url.expiresAt).toISOString().slice(0, 16) : ''
      }
    }

    const closeEditModal = () => {
      editingUrl.value = null
      editForm.value = {}
    }

    const saveEdit = async () => {
      saving.value = true
      try {
        const response = await urlService.updateUrl(editingUrl.value.id, editForm.value)
        const updatedUrl = response.data
        
        // Update local state
        const index = urls.value.findIndex(u => u.id === updatedUrl.id)
        if (index !== -1) {
          urls.value[index] = updatedUrl
        }
        
        emit('url-updated', updatedUrl)
        closeEditModal()
      } catch (err) {
        console.error('Error updating URL:', err)
      } finally {
        saving.value = false
      }
    }

    const deleteUrl = async (id) => {
      if (!confirm('Are you sure you want to delete this URL?')) return
      
      try {
        await urlService.deleteUrl(id)
        urls.value = urls.value.filter(u => u.id !== id)
        emit('url-deleted', id)
      } catch (err) {
        console.error('Error deleting URL:', err)
      }
    }

    onMounted(() => {
      loadUrls()
    })

    return {
      urls,
      loading,
      editingUrl,
      editForm,
      saving,
      loadUrls,
      refreshUrls,
      getShortUrl,
      copyToClipboard,
      formatDate,
      editUrl,
      closeEditModal,
      saveEdit,
      deleteUrl
    }
  }
}
</script>

<style scoped>
.url-list {
  max-width: 800px;
  margin: 0 auto;
  padding: 2rem;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.header h2 {
  margin: 0;
  color: #1f2937;
}

.loading, .empty-state {
  text-align: center;
  padding: 3rem;
  color: #6b7280;
}

.url-item {
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 1.5rem;
  margin-bottom: 1rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.url-info {
  margin-bottom: 1rem;
}

.short-url {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.75rem;
}

.short-link {
  font-size: 1.125rem;
  font-weight: 600;
  color: #3b82f6;
  text-decoration: none;
  font-family: monospace;
}

.short-link:hover {
  text-decoration: underline;
}

.original-url {
  margin-bottom: 0.75rem;
}

.original-link {
  color: #6b7280;
  text-decoration: none;
  word-break: break-all;
}

.original-link:hover {
  text-decoration: underline;
}

.url-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  font-size: 0.875rem;
  color: #6b7280;
}

.stat {
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.label {
  font-weight: 600;
}

.click-count {
  color: #059669;
  font-weight: 600;
}

code {
  background: #f3f4f6;
  padding: 0.125rem 0.25rem;
  border-radius: 4px;
  font-family: monospace;
}

.url-actions {
  display: flex;
  gap: 0.5rem;
  justify-content: flex-end;
}

.btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 6px;
  font-size: 0.875rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-small {
  padding: 0.375rem 0.75rem;
  font-size: 0.75rem;
}

.btn-secondary {
  background: #6b7280;
  color: white;
}

.btn-secondary:hover {
  background: #4b5563;
}

.btn-danger {
  background: #ef4444;
  color: white;
}

.btn-danger:hover {
  background: #dc2626;
}

/* Modal Styles */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  max-width: 500px;
  width: 90%;
  max-height: 90vh;
  overflow-y: auto;
}

.modal h3 {
  margin: 0 0 1.5rem 0;
  color: #1f2937;
}

.form-group {
  margin-bottom: 1rem;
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
}

.modal-actions {
  display: flex;
  gap: 0.75rem;
  justify-content: flex-end;
  margin-top: 1.5rem;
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
</style>
