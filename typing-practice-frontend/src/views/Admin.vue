<template>
  <div class="admin-page">
    <div class="admin-header">
      <h2>🛠 用户管理</h2>
      <input
          v-model="keyword"
          class="search-input"
          placeholder="搜索用户名或昵称"
          @keyup.enter="load"
      />
      <button class="search-btn" @click="load">搜索</button>
    </div>

    <div v-if="loading" class="empty">加载中...</div>
    <div v-else-if="users.length === 0" class="empty">没有匹配的用户</div>

    <div v-else class="user-list">
      <div v-for="u in users" :key="u.id" class="user-row" :class="{ banned: u.status === 0 }">
        <img :src="u.avatar || defaultAvatar" class="row-avatar" alt="头像" />
        <div class="row-main">
          <div class="row-line">
            <span class="row-name">{{ u.nickname || u.username }}</span>
            <span class="row-username">@{{ u.username }}</span>
            <span class="role-badge" :class="u.role?.toLowerCase()">{{ u.role }}</span>
            <span v-if="u.status === 0" class="banned-badge">已封禁</span>
          </div>
          <span class="row-id">ID: {{ u.id }}</span>
        </div>
        <div class="row-actions">
          <button class="btn-edit" @click="openEdit(u)">编辑</button>
          <button
              v-if="u.status === 1"
              class="btn-ban"
              :disabled="u.id === auth.userId"
              @click="toggleStatus(u, 0)"
          >封号</button>
          <button
              v-else
              class="btn-unban"
              @click="toggleStatus(u, 1)"
          >解封</button>
        </div>
      </div>
    </div>

    <!-- 编辑弹窗 -->
    <div v-if="editing" class="modal-mask" @click.self="editing = null">
      <div class="modal">
        <h3>编辑用户 @{{ editing.username }}</h3>
        <label>昵称</label>
        <input v-model="editForm.nickname" />
        <label>角色</label>
        <select v-model="editForm.role">
          <option value="USER">USER</option>
          <option value="ADMIN">ADMIN</option>
        </select>
        <div class="modal-actions">
          <button class="btn-cancel" @click="editing = null">取消</button>
          <button class="btn-save" @click="saveEdit">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useMessage } from '../composables/useMessage'
import { listUsersApi, updateUserApi, updateUserStatusApi } from '../api/admin'

const auth = useAuthStore()
const message = useMessage()

const users = ref([])
const keyword = ref('')
const loading = ref(true)
const editing = ref(null)
const editForm = ref({ nickname: '', role: 'USER' })

const defaultAvatar =
    'data:image/svg+xml;base64,' +
    btoa('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 40 40"><rect width="40" height="40" fill="#e5e7eb"/><circle cx="20" cy="15" r="7" fill="#9ca3af"/><path d="M6 36c0-7 6-12 14-12s14 5 14 12" fill="#9ca3af"/></svg>')

async function load() {
  loading.value = true
  try {
    const res = await listUsersApi(keyword.value.trim() || undefined)
    if (res.code === 200) users.value = res.data || []
    else message.error(res.msg || '加载失败')
  } catch {
    message.error('加载失败')
  } finally {
    loading.value = false
  }
}

function openEdit(u) {
  editing.value = u
  editForm.value = { nickname: u.nickname || '', role: u.role || 'USER' }
}

async function saveEdit() {
  try {
    const res = await updateUserApi(editing.value.id, {
      nickname: editForm.value.nickname.trim(),
      role: editForm.value.role,
    })
    if (res.code === 200) {
      message.success('已更新')
      editing.value = null
      load()
    } else message.error(res.msg)
  } catch {
    message.error('更新失败')
  }
}

async function toggleStatus(u, status) {
  const action = status === 0 ? '封禁' : '解封'
  if (!confirm(`确定${action}用户 @${u.username} 吗？`)) return
  try {
    const res = await updateUserStatusApi(u.id, status)
    if (res.code === 200) {
      message.success(res.msg || `已${action}`)
      load()
    } else message.error(res.msg)
  } catch {
    message.error(`${action}失败`)
  }
}

onMounted(load)
</script>

<style scoped src="../assets/styles/admin.css"></style>