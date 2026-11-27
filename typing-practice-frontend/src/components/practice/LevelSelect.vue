<template>
  <div class="level-select">
    <button
        v-for="lv in levels"
        :key="lv.id"
        class="level-btn"
        :class="{
        active: lv.id === currentId,
        cleared: isCleared(lv.id),
        locked: !isUnlocked(lv.id),
      }"
        :disabled="!isUnlocked(lv.id)"
        @click="$emit('select', lv)"
    >
      <span class="level-num">{{ lv.id }}</span>
      <span class="level-title">{{ lv.title }}</span>
      <span class="level-diff" :class="lv.difficulty">
        {{ difficultyLabel[lv.difficulty] }}
      </span>
      <span v-if="isCleared(lv.id)" class="level-check">✓</span>
      <span v-else-if="!isUnlocked(lv.id)" class="level-lock">🔒</span>
    </button>
  </div>
</template>

<script setup>
import { levels, difficultyLabel } from '../../data/levels'
import { useLevelProgress } from '../../composables/useLevelProgress'

defineProps({
  currentId: { type: Number, required: true },
})
defineEmits(['select'])

const { isCleared, isUnlocked } = useLevelProgress()
</script>

<style scoped src="../../assets/styles/level-select.css"></style>