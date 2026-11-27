<template>
  <div class="practice-page">
    <div class="practice-layout">
      <div class="practice-main">
        <div class="practice-header">
          <div>
            <h2>{{ pageTitle }}</h2>
            <p v-if="!level && unlockedLevels.length" class="practice-sub">
              自由练习 · 当前范围：第 {{ unlockedLevels[0].id }}～{{ unlockedLevels[unlockedLevels.length - 1].id }} 关
            </p>
          </div>
          <div class="header-actions">
            <button class="ghost-btn" @click="goLeaderboard">🏆 排行榜</button>
            <button class="ghost-btn" @click="goBack">挑战关卡</button>
            <button class="ghost-btn" @click="changeText">换一题</button>
            <button class="ghost-btn danger" @click="clearHistory">清除记录</button>
          </div>
        </div>
        <div v-if="!level" class="difficulty-filter">
          <button
              v-for="d in ['easy', 'medium', 'hard']"
              :key="d"
              class="ghost-btn"
              :class="{ active: freeDifficulty === d }"
              @click="setFreeDifficulty(d)"
          >{{ difficultyLabel[d] }}</button>
        </div>

        <p class="target-text">
          <span
              v-for="(char, i) in target"
              :key="i"
              :class="[charStatus[i], { current: i === input.length }]"
          >{{ char }}</span>
        </p>

        <input
            class="practice-input"
            :value="input"
            @input="onInput"
            @paste.prevent
            @drop.prevent
            @cut.prevent
            @copy.prevent
            :disabled="status !== 'running'"
            placeholder="点「开始」后在这里输入..."
        />

        <div class="practice-actions">
          <button @click="start" :disabled="status === 'running'" class="start">开始</button>
          <button @click="reset" class="reset">重置</button>
        </div>

        <div class="stats">
          <span>WPM: <strong>{{ wpm }}</strong></span>
          <span>准确率: <strong>{{ accuracy }}%</strong></span>
          <span>用时: <strong>{{ duration }}s</strong></span>
        </div>

        <div v-if="status === 'finished'" class="result-panel">
          <h3>{{ resultTitle }}</h3>
          <p>速度 {{ wpm }} WPM，准确率 {{ accuracy }}%，用时 {{ duration }} 秒</p>
        </div>
      </div>

      <aside class="practice-side">
        <HistoryList :records="records" :best="best" />
      </aside>

    </div>
  </div>
  <div v-if="status === 'finished'" class="result-panel">
    <h3>{{ resultTitle }}</h3>
    <p>速度 {{ wpm }} WPM，准确率 {{ accuracy }}%，用时 {{ duration }} 秒</p>
    <p v-if="accuracy >= 90" class="jump-hint">
      {{ levelId && levelId < levels.length ? '即将进入下一关...' : '即将返回关卡页...' }}
    </p>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, onUnmounted , ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {levels, randomTextOfLevel, randomTextFromLevels, difficultyLabel} from '../data/levels'
import { usePractice } from '../composables/usePractice'
import { usePracticeHistory } from '../composables/usePracticeHistory'
import HistoryList from '../components/practice/HistoryList.vue'
import { useLevelProgress } from '../composables/useLevelProgress'
import {clearHistoryApi} from "../api/practice.js";
import {useMessage} from "../composables/useMessage.js";

const message = useMessage()

const { isUnlocked } = useLevelProgress()

const route = useRoute()
const router = useRouter()

const unlockedLevels = computed(() => levels.filter(l => isUnlocked(l.id)))

const freeDifficulty = ref(null)

const levelId = computed(() => {
  const id = route.params.levelId
  return id ? Number(id) : null
})

const level = computed(() =>
    levelId.value ? levels.find(l => l.id === levelId.value) : null
)

const pageTitle = computed(() =>
    level.value ? level.value.title : '自由练习'
)

const initialText = levelId.value
    ? randomTextOfLevel(levelId.value)
    : pickFreeText()

const {
  target, input, status, duration,
  charStatus, wpm, accuracy,
  setText, start, onInput, reset, finish,
} = usePractice(initialText, levelId.value, () => reloadHistory())

let autoJumpTimer = null

function pickFreeText() {
  let pool = unlockedLevels.value
  if (freeDifficulty.value) {
    pool = pool.filter(l => l.difficulty === freeDifficulty.value)
  }
  if (pool.length === 0) {
    message.info('当前难度没有已解锁的关卡，已切换为不限难度')
    freeDifficulty.value = null
    pool = unlockedLevels.value
  }
  return randomTextFromLevels(pool.map(l => l.id))
}

function setFreeDifficulty(d) {
  freeDifficulty.value = freeDifficulty.value === d ? null : d
  changeText()
}


watch(levelId, () => {
  const text = levelId.value
      ? randomTextOfLevel(levelId.value)
      : pickFreeText()
  setText(text)
})

watch(status, (val) => {
  if (autoJumpTimer) {
    clearTimeout(autoJumpTimer)
    autoJumpTimer = null
  }

  if (val !== 'finished') return
  if (accuracy.value < 90) return

  const nextId = levelId.value ? levelId.value + 1 : null
  const nextLevel = nextId ? levels.find(l => l.id === nextId) : null

  autoJumpTimer = setTimeout(() => {
    if (nextLevel) {
      router.push(`/practice/${nextLevel.id}`)
    } else {
      router.push('/levels')
    }
  }, 1500)
})

onUnmounted(() => {
  if (autoJumpTimer) clearTimeout(autoJumpTimer)
})

function cancelAutoJump() {
  if (autoJumpTimer) {
    clearTimeout(autoJumpTimer)
    autoJumpTimer = null
  }
}

function changeText() {
  cancelAutoJump()
  const text = levelId.value
      ? randomTextOfLevel(levelId.value)
      : pickFreeText()
  setText(text)
}

function goBack() {
  cancelAutoJump()
  router.push('/levels')
}

const resultTitle = computed(() => {
  if (accuracy.value >= 90) {
    return levelId.value ? '通关！' : '完成！'
  }
  return '准确率不足 90%，再挑战一次'
})

watch(input, async () => {
  await nextTick()
  const el = document.querySelector('.target-text span.current')
  el?.scrollIntoView({ block: 'center', behavior: 'smooth' })
})

onMounted(() => {
  if (levelId.value && !isUnlocked(levelId.value)) {
    router.replace('/levels')
  }

  console.log('[调试] unlockedLevels =', unlockedLevels.value.map(l => l.id))
  console.log('[调试] isUnlocked(1) =', isUnlocked(1))
  console.log('[调试] isUnlocked(2) =', isUnlocked(2))
  console.log('[调试] isUnlocked(3) =', isUnlocked(3))
})

const { records, best, reload: reloadHistory } = usePracticeHistory()

function goLeaderboard() {
  router.push('/leaderboard')
}

async function clearHistory() {
  if (!confirm('确定清除所有练习记录吗？此操作不可恢复。')) return
  try {
    const res = await clearHistoryApi()
    if (res.code === 200) {
      message.success(res.msg || '记录已清除')
      await reloadHistory()
    } else {
      message.error(res.msg || '清除失败')
    }
  } catch {
    message.error('清除失败，请检查网络')
  }
}
</script>

<style scoped src="../assets/styles/practice.css"></style>