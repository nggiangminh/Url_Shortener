<template>
  <div class="home">
    <UrlForm @url-created="handleUrlCreated" />
    <UrlList 
      ref="urlList"
      @url-updated="handleUrlUpdated"
      @url-deleted="handleUrlDeleted"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import UrlForm from '../components/UrlForm.vue'
import UrlList from '../components/UrlList.vue'

const urlList = ref(null)

const handleUrlCreated = (urlData) => {
  // Refresh the URL list when a new URL is created
  urlList.value?.refreshUrls()
}

const handleUrlUpdated = (urlData) => {
  // Handle URL update if needed
  console.log('URL updated:', urlData)
}

const handleUrlDeleted = (urlId) => {
  // Handle URL deletion if needed
  console.log('URL deleted:', urlId)
}
</script>

<style scoped>
.home {
  /* Styles are handled by individual components */
}
</style>
