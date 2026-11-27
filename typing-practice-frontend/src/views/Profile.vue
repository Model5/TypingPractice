<template>
  <div class="profile-topbar">
    <button class="back-btn" @click="router.push('/practice')">← 返回</button>
  </div>
  <div class="profile-page">
    <div class="profile-layout">

      <aside class="profile-avatar-panel">
        <img :src="avatarPreview" class="avatar-large" alt="头像" />
        <p class="username">{{ auth.nickname || '用户' }}</p>
        <label class="upload-btn">
          更换头像
          <input type="file" accept="image/*" @change="onFileChange" hidden />
        </label>
        <p class="hint">支持 jpg / png / webp，≤ 5MB</p>
        <router-link
              v-if="auth.role === 'ADMIN'"
              to="/admin"

          >
            管理后台
        </router-link>
      </aside>

      <main class="profile-info-panel">
        <section class="section">
          <h3>昵称</h3>
          <input v-model="nicknameInput" placeholder="新昵称" />
          <button @click="saveNickname" :disabled="saving">保存昵称</button>
        </section>

        <section class="section">
          <h3>修改密码</h3>
          <input v-model="pwd.old" type="password" placeholder="原密码" />
          <input v-model="pwd.new1" type="password" placeholder="新密码（至少 6 位）" />
          <input v-model="pwd.new2" type="password" placeholder="再次输入新密码" />
          <button @click="savePassword" :disabled="saving">修改密码</button>
        </section>

        <section class="section danger">
          <h3>账号操作</h3>
          <button class="logout" @click="handleLogout">退出登录</button>
          <button class="delete" @click="handleDelete">注销账号（不可恢复）</button>
        </section>
      </main>

    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useMessage } from '../composables/useMessage'
import {
  getUserInfoApi,
  updateNicknameApi,
  updatePasswordApi,
  deleteAccountApi,
  uploadAvatarApi,
} from '../api/user'
import {compressImage} from "../utils/compressImage.js";

const defaultAvatar =
    'data:image/svg+xml;base64,' +
    btoa('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 40 40"><rect width="40" height="40" fill="#e5e7eb"/><circle cx="20" cy="15" r="7" fill="#9ca3af"/><path d="M6 36c0-7 6-12 14-12s14 5 14 12" fill="#9ca3af"/></svg>')

const auth = useAuthStore()
const router = useRouter()
const message = useMessage()

const nicknameInput = ref(auth.nickname)
const pwd = ref({ old: '', new1: '', new2: '' })
const saving = ref(false)
const avatarLocal = ref('')

const avatarPreview = computed(() => avatarLocal.value || auth.avatar || defaultAvatar)

onMounted(async () => {
  try {
    const res = await getUserInfoApi()
    if (res.code === 200 && res.data) {
      nicknameInput.value = res.data.nickname || ''
      auth.setAvatar(res.data.avatar || '')
    }
  } catch { /* 忽略 */ }
})

async function onFileChange(e) {
  const rawFile = e.target.files?.[0]
  if (!rawFile) return

  if (!rawFile.type.startsWith('image/')) {
    return message.error('请选择图片文件')
  }
  if (rawFile.size > 10 * 1024 * 1024) {
    return message.error('图片不能超过 10MB')
  }

  try {
    const file = await compressImage(rawFile, { maxSize: 512, quality: 0.8 })
    console.log(`[压缩] 原图 ${(rawFile.size / 1024).toFixed(0)}KB → ${(file.size / 1024).toFixed(0)}KB`)

    const res = await uploadAvatarApi(file)
    if (res.code === 200) {
      auth.setAvatar(res.data)
      message.success('头像已更新')
    } else {
      message.error(res.msg || '上传失败')
    }
  } catch (err) {
    console.error('[头像] 异常:', err)
    message.error(err.message || '上传失败')
  } finally {
    e.target.value = ''
  }
}

async function saveNickname() {
  if (!nicknameInput.value.trim()) return message.error('昵称不能为空')
  saving.value = true
  try {
    const res = await updateNicknameApi({ nickname: nicknameInput.value.trim() })
    if (res.code === 200) {
      auth.nickname = nicknameInput.value.trim()
      localStorage.setItem('nickname', auth.nickname)
      message.success('昵称已修改')
    } else message.error(res.msg)
  } finally {
    saving.value = false
  }
}

async function savePassword() {
  if (!pwd.value.old || !pwd.value.new1) return message.error('请填写完整')
  if (pwd.value.new1.length < 6) return message.error('新密码至少 6 位')
  if (pwd.value.new1 !== pwd.value.new2) return message.error('两次输入不一致')

  saving.value = true
  try {
    const res = await updatePasswordApi({
      oldPassword: pwd.value.old,
      newPassword: pwd.value.new1,
    })
    if (res.code === 200) {
      message.success('密码已修改，请重新登录')
      auth.logout()
      router.push('/login')
    } else message.error(res.msg)
  } finally {
    saving.value = false
  }
}

function handleLogout() {
  auth.logout()
  router.push('/login')
}

async function handleDelete() {
  const pwdInput = prompt('输入密码确认注销（不可恢复）')
  if (pwdInput === null) return
  if (!pwdInput) return message.error('密码不能为空')

  try {
    const res = await deleteAccountApi({ password: pwdInput })
    if (res.code === 200) {
      message.success('账号已注销')
      auth.logout()
      router.push('/login')
    } else message.error(res.msg)
  } catch {
    message.error('注销失败')
  }
}
</script>

<style scoped src="../assets/styles/profile.css"></style>