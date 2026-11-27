<template>
  <div class="public-profile-page">
    <div v-if="loading" class="empty">加载中...</div>
    <div v-else-if="!profile" class="empty">用户不存在</div>

    <div v-else class="profile-card">
      <img :src="profile.avatar || defaultAvatar" class="avatar" alt="头像" />
      <h2 class="name">{{ profile.nickname || '匿名用户' }}</h2>

      <div class="stats">
        <div class="stat">
          <span class="num">{{ profile.bestScore ?? '—' }}</span>
          <span class="label">最高分</span>
        </div>
        <div class="stat">
          <span class="num">{{ profile.bestWpm ?? '—' }}</span>
          <span class="label">最佳 WPM</span>
        </div>
        <div class="stat">
          <span class="num">{{ profile.bestAccuracy ?? '—' }}%</span>
          <span class="label">准确率</span>
        </div>
        <div class="stat">
          <span class="num">{{ profile.totalCount ?? 0 }}</span>
          <span class="label">总练习</span>
        </div>
      </div>

      <h3 class="section-title">最近记录</h3>
      <HistoryList :records="profile.recentRecords || []" :best="null" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getPublicProfileApi } from '../api/user'
import HistoryList from '../components/practice/HistoryList.vue'

const route = useRoute()
const profile = ref(null)
const loading = ref(true)

const defaultAvatar =
    'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 40 40"><rect width="40" height="40" fill="%23e5e7eb"/><circle cx="20" cy="15" r="7" fill="%239ca3af"/><path d="M6 36c0-7 6-12 14-12s14 5 14 12" fill="%239ca3af"/></svg>'

onMounted(async () => {
  try {
    const res = await getPublicProfileApi(route.params.id)
    if (res.code === 200) profile.value = res.data
  } finally {
    loading.value = false
  }
})
</script>

<style scoped src="../assets/styles/public-profile.css"></style>