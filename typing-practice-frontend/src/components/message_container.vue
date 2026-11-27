<template>
  <div class="message-container">
    <transition-group name="msg">
      <div
          v-for="m in state.list"
          :key="m.id"
          class="message"
          :class="m.type"
      >
        {{ m.text }}
      </div>
    </transition-group>
  </div>
</template>

<script setup>
import { useMessage } from '../composables/useMessage'
const { state } = useMessage()
</script>

<style scoped src="../assets/styles/message-container.css"></style>