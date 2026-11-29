import { ref, computed } from 'vue'

const progress = ref({ cleared: [] })
let currentKey = null
let currentUserId = null

function keyOf(userId) {
    return `practice_progress_${userId}`
}

function load(userId) {
    currentUserId = userId
    currentKey = keyOf(userId)
    try {
        const raw = localStorage.getItem(currentKey)
        console.log('[load] key =', currentKey, '| raw =', raw)
        if (!raw) return { cleared: [] }
        const parsed = JSON.parse(raw)
        return { cleared: Array.isArray(parsed.cleared) ? parsed.cleared : [] }
    } catch {
        return { cleared: [] }
    }
}

export function useLevelProgress() {
    const cleared = computed(() => progress.value.cleared)

    /** 登录后 / checkAuth 成功后调用 */
    function initForUser(userId) {
        console.log('[initForUser] 进入, userId =', userId, '| currentUserId =', currentUserId)
        if (!userId) { progress.value = { cleared: [] }; currentKey = null; return }
        if (currentUserId === userId) {return }
        progress.value = load(userId)
    }

    /** 退出登录时调用，只是清内存，不清 localStorage */
    function clearMemory() {
        progress.value = { cleared: [] }
        currentKey = null
        currentUserId = null
    }

    /** 清空当前用户的进度（"重置进度"按钮用） */
    function reset() {
        progress.value = { cleared: [] }
        if (currentKey) {
            localStorage.setItem(currentKey, JSON.stringify({ cleared: [] }))
        }
    }

    function isCleared(levelId) {
        return cleared.value.includes(levelId)
    }

    function markCleared(levelId) {
        if (!cleared.value.includes(levelId)) {
            progress.value = {
                ...progress.value,
                cleared: [...progress.value.cleared, levelId],
            }
            if (currentKey) {
                localStorage.setItem(currentKey, JSON.stringify(progress.value))
            }
        }
    }

    function isUnlocked(levelId) {
        if (levelId === 1) return true
        return isCleared(levelId - 1)
    }

    return { cleared, initForUser, clearMemory, isCleared, markCleared, isUnlocked, reset }
}