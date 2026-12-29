import { onMounted, onUnmounted } from 'vue'

// Refresh after a tab switch without polling or resetting the current filter.
export function onReturn(reload) {
  function resume() {
    if (!document.hidden && !document.querySelector('dialog[open]')) reload()
  }
  onMounted(() => document.addEventListener('visibilitychange', resume))
  onUnmounted(() => document.removeEventListener('visibilitychange', resume))
}
