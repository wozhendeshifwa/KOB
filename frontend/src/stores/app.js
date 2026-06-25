import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

export const useAppStore = defineStore('app', () => {
  const title = ref('Vue 3 Frontend')

  const greeting = computed(() => `Welcome to ${title.value}`)

  function setTitle(value) {
    title.value = value
  }

  return { title, greeting, setTitle }
})
