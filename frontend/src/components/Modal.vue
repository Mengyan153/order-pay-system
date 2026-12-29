<script setup>
import { onMounted, ref } from 'vue'
import { X } from 'lucide-vue-next'
defineProps({ title: String })
const emit = defineEmits(['close'])
const dialog = ref()
onMounted(() => dialog.value.showModal())
</script>

<template>
  <dialog ref="dialog" :aria-label="title" @cancel.prevent="emit('close')" @click.self="emit('close')">
    <article>
      <header class="row"><h2>{{ title }}</h2><button class="icon-btn" aria-label="关闭" @click="emit('close')"><X /></button></header>
      <slot />
    </article>
  </dialog>
</template>
