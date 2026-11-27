import { ref, computed } from 'vue'

const progress = ref({ cleared: [] })
let currentKey = null

function keyOf(userId) {
    return userId ? `practice_progress_${userId}` : 'practice_progress_guest'
}

function load(userId) {
    currentKey = keyOf(userId)
    try {
        const raw = localStorage.getItem(currentKey)
        if (!raw) return { cleared: [] }
        const parsed = JSON.parse(raw)
        return { cleared: Array.isArray(parsed.cleared) ? parsed.cleared : [] }
    } catch {
        return { cleared: [] }
    }
}

export function useLevelProgress() {
    const cleared = computed(() => progress.value.cleared)

    /** 登录后调用，按当前用户加载进度 */
    function initForUser(userId) {
        progress.value = load(userId)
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

    function reset() {
        progress.value = { cleared: [] }
        if (currentKey) {
            localStorage.setItem(currentKey, JSON.stringify(progress.value))
        }
    }

    return { cleared, initForUser, isCleared, markCleared, isUnlocked, reset }
}