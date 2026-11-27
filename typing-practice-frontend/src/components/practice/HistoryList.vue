<template>
  <div class="history-list">
    <div v-if="best" class="best-record">
      🏆 最佳纪录：{{ best.wpm }} WPM，准确率 {{ best.accuracy }}%
    </div>

    <h3 class="title">最近记录</h3>

    <div v-if="records.length === 0" class="empty">
      还没有练习记录，去打一段吧
    </div>

    <ul v-else class="list">
      <li v-for="r in records" :key="r.id" class="item">
        <span class="wpm">{{ r.wpm }} WPM</span>
        <span class="acc">{{ r.accuracy }}%</span>
        <span class="dur">{{ r.duration }}s</span>
        <span class="time">{{ formatTime(r.createTime) }}</span>
      </li>
    </ul>
  </div>
</template>

<script setup>
defineProps({
  records: { type: Array, default: () => [] },
  best: { type: Object, default: null },
})

function formatTime(t) {
  if (!t) return ''
  const d = new Date(t)
  const pad = n => String(n).padStart(2, '0')
  return `${d.getMonth() + 1}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}
</script>

<style scoped>
.history-list {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  margin-top: 20px;
}
.best-record {
  background: #fef3c7;
  color: #92400e;
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 16px;
}
.title {
  margin: 0 0 12px;
  font-size: 16px;
  color: #374151;
}
.empty {
  text-align: center;
  color: #9ca3af;
  font-size: 14px;
  padding: 20px 0;
}
.list {
  list-style: none;
  padding: 0;
  margin: 0;
}
.item {
  display: grid;
  grid-template-columns: 80px 60px 60px 1fr;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid #f3f4f6;
  font-size: 14px;
  color: #4b5563;
}
.item:last-child {
  border-bottom: none;
}
.wpm {
  font-weight: 600;
  color: #3b82f6;
}
.acc {
  color: #16a34a;
}
.dur {
  color: #6b7280;
}
.time {
  text-align: right;
  color: #9ca3af;
  font-size: 13px;
}
</style>