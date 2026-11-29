import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import {useLevelProgress} from "../composables/useLevelProgress.js";
import {getUserInfoApi} from "../api/user.js";

export const useAuthStore = defineStore('auth', () => {
    const token = ref(localStorage.getItem('token') || '')
    const nickname = ref(localStorage.getItem('nickname') || '')
    const avatar = ref(localStorage.getItem('avatar') || '')   // ← 从 localStorage 读
    const checked = ref(false)
    const isLoggedIn = computed(() => !!token.value)
    const role = ref(localStorage.getItem('role') || '')

    function setLoginInfo(t, n, a, r, userId) {
        console.log('[setLoginInfo] 收到的 userId =', userId)
        token.value = t
        nickname.value = n
        avatar.value = a || ''
        role.value = r || 'USER'
        checked.value = true
        localStorage.setItem('token', t)
        localStorage.setItem('nickname', n)
        localStorage.setItem('avatar', a || '')
        localStorage.setItem('role', r || 'USER')
        const levelProgress = useLevelProgress()
        levelProgress.initForUser(userId)
    }

    function setAvatar(a) {
        avatar.value = a
        localStorage.setItem('avatar', a)
    }

    function logout() {
        token.value = ''
        nickname.value = ''
        avatar.value = ''
        role.value = ''
        checked.value = false
        localStorage.removeItem('token')
        localStorage.removeItem('nickname')
        localStorage.removeItem('avatar')
        localStorage.removeItem('role')

        const { clearMemory } = useLevelProgress()
        clearMemory()
    }

    async function checkAuth() {
        if (!token.value) return false
        if (checked.value) {
            return true
        }
        try {
            const res = await getUserInfoApi()
            if (res.code === 200) {
                if (res.data?.avatar) {
                    avatar.value = res.data.avatar
                    localStorage.setItem('avatar', res.data.avatar)
                }
                if (res.data?.nickname) {
                    nickname.value = res.data.nickname
                    localStorage.setItem('nickname', res.data.nickname)
                }
                if (res.data?.role) {
                    role.value = res.data.role
                    localStorage.setItem('role', res.data.role)
                }
                if (res.data?.id) {
                    const { initForUser } = useLevelProgress()
                    initForUser(res.data.id)
                }
                checked.value = true
                return true
            }
            logout()
            return false
        } catch {
            console.error('[checkAuth] 异常:', e)
            logout()
            return false
        }
    }

    return { token, nickname, avatar, role, isLoggedIn, setLoginInfo, setAvatar, logout, checkAuth }
})