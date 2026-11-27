<template>
  <div class="leaderboard-page">
    <h2 class="page-title">🏆 排行榜</h2>
    <p class="page-sub">按每位用户的最高综合分排序</p>

    <div v-if="loading" class="empty">加载中...</div>
    <div v-else-if="list.length === 0" class="empty">还没有人上榜，快去练习吧</div>

    <div v-else class="board">
      <div
          v-for="(item, i) in list"
          :key="item.userId"
          class="row"
          :class="{ top3: i < 3 }"
          @click="goProfile(item.userId)"
      >
        <span class="rank" :class="`rank-${i + 1}`">{{ i + 1 }}</span>
        <img :src="item.avatar || defaultAvatar" class="row-avatar" alt="头像" />
        <span class="row-name">{{ item.nickname || '匿名用户' }}</span>
        <span class="row-score">{{ item.score }} 分</span>
        <span class="row-detail">{{ item.wpm }} WPM · {{ item.accuracy }}%</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getLeaderboardApi } from '../api/practice'

const router = useRouter()
const list = ref([])
const loading = ref(true)

const defaultAvatar =
    'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 40 40"><rect width="40" height="40" fill="%23e5e7eb"/><circle cx="20" cy="15" r="7" fill="%239ca3af"/><path d="M6 36c0-7 6-12 14-12s14 5 14 12" fill="%239ca3af"/></svg>'

onMounted(async () => {
  try {
    const res = await getLeaderboardApi()
    if (res.code === 200) list.value = res.data || []
  } finally {
    loading.value = false
  }
})

function goProfile(id) {
  router.push(`/user/${id}`)
}
</script>

<style scoped src="../assets/styles/leaderboard.css"></style>