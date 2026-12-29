import { computed, onScopeDispose, ref, shallowRef, watch } from 'vue'
import { api } from '../api'

export const notice = shallowRef(null)
let timer
export function toast(text, error = false) {
  notice.value = { text, error }
  clearTimeout(timer)
  timer = setTimeout(() => { notice.value = null }, error ? 4800 : 2800)
}

export function useResource(loader, dependencies = []) {
  const data = shallowRef(null)
  const pending = ref(false)
  const error = ref('')
  let current
  async function reload() {
    current?.abort()
    const controller = current = new AbortController()
    pending.value = true
    error.value = ''
    try {
      const result = await loader(controller.signal)
      if (!controller.signal.aborted) data.value = result
    } catch (err) {
      if (!controller.signal.aborted) error.value = err.message
    } finally {
      if (!controller.signal.aborted) pending.value = false
    }
  }
  watch(dependencies, reload, { immediate: true })
  onScopeDispose(() => current?.abort())
  return { data, pending, error, reload }
}

export function usePage(module, size = 10, initialStatus = '', initialTerm = '') {
  const page = ref(1)
  const term = ref(initialTerm)
  const status = ref(initialStatus)
  const q = ref(initialTerm)
  let debounce
  function search() {
    clearTimeout(debounce)
    q.value = term.value.trim()
    page.value = 1
  }
  watch(term, () => {
    clearTimeout(debounce)
    debounce = setTimeout(search, 320)
  })
  onScopeDispose(() => clearTimeout(debounce))
  watch(status, () => { page.value = 1 }, { flush: 'sync' })
  const params = computed(() => ({ q: q.value, status: status.value, page: page.value, size }))
  const resource = useResource(signal => api.page(module, params.value, signal), [params])
  const total = computed(() => resource.data.value?.total ?? 0)
  const pages = computed(() => Math.max(1, Math.ceil(total.value / size)))
  watch(pages, n => { page.value = Math.min(page.value, n) })
  return { ...resource, total, pages, page, term, status, search }
}

export function useAction() {
  const busy = ref(false)
  async function run(task) {
    if (busy.value) return
    busy.value = true
    try {
      return await task()
    } catch (err) {
      toast(err.message, true)
    } finally {
      busy.value = false
    }
  }
  return { busy, run }
}
