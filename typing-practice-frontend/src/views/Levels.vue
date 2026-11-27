<template>
  <div class="levels-page">
    <div class="levels-header">
      <h2>选择关卡</h2>
      <button class="free-practice-btn" @click="goFreePractice">自由练习</button>
    </div>

    <div class="level-grid">
      <div
          v-for="lv in levels"
          :key="lv.id"
          class="level-card"
          :class="{
          cleared: isCleared(lv.id),
          locked: !isUnlocked(lv.id),
          active: isUnlocked(lv.id),
        }"
          @click="enterLevel(lv)"
      >
        <div class="level-head">
          <span class="level-num">{{ lv.id }}</span>
          <span class="level-diff" :class="lv.difficulty">
            {{ difficultyLabel[lv.difficulty] }}
          </span>
        </div>
        <h3 class="level-title">{{ lv.title }}</h3>
        <p class="level-desc">{{ lv.desc }}</p>
        <div class="level-foot">
          <span v-if="isCleared(lv.id)" class="badge cleared-badge">✓ 已通关</span>
          <span v-else-if="!isUnlocked(lv.id)" class="badge locked-badge">🔒 未解锁</span>
          <span v-else class="badge go-badge">开始挑战 →</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { levels, difficultyLabel } from '../data/levels'
import { useLevelProgress } from '../composables/useLevelProgress'

const router = useRouter()
const { isCleared, isUnlocked } = useLevelProgress()

function enterLevel(lv) {
  if (!isUnlocked(lv.id)) return
  router.push(`/practice/${lv.id}`)
}

function goFreePractice() {
  router.push('/practice')
}
</script>

<style scoped src="../assets/styles/levels.css"></style>