import axios from 'axios'

// Create axios instance with base configuration
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// URL Shortener API service
export const urlService = {
  // Create short URL with custom code
  createCustomUrl: (data) => api.post('/urls/custom', data),
  
  // Create short URL with auto-generated code
  createAutoUrl: (data) => api.post('/urls', data),
  
  // Get all active URLs
  getAllUrls: () => api.get('/urls'),
  
  // Get URL by short code
  getUrlByCode: (shortCode) => api.get(`/urls/info/${shortCode}`),
  
  // Update URL
  updateUrl: (id, data) => api.put(`/urls/${id}`, data),
  
  // Delete URL
  deleteUrl: (id) => api.delete(`/urls/${id}`),
  
  // Generate unique short code
  generateCode: () => api.get('/urls/generate-code'),
  
  // Get redirect URL
  getRedirectUrl: (shortCode) => `${api.defaults.baseURL}/urls/redirect/${shortCode}`
}

export default api
