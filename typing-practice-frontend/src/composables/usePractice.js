import { ref, computed, onUnmounted } from 'vue'
import { saveResultApi } from '../api/practice'
import { useMessage } from './useMessage'
import { useLevelProgress } from './useLevelProgress'

export function usePractice(initialText, levelId = null, onSaved = null) {
    const message = useMessage()
    const { markCleared } = useLevelProgress()

    const target = ref(initialText || '')
    const input = ref('')
    const status = ref('idle')
    const startTime = ref(0)
    const duration = ref(0)
    let timer = null

    const charStatus = computed(() =>
        target.value.split('').map((char, i) => {
            if (i >= input.value.length) return 'pending'
            return input.value[i] === char ? 'correct' : 'wrong'
        })
    )

    const correctCount = computed(() =>
        charStatus.value.filter(s => s === 'correct').length
    )
    const wrongCount = computed(() =>
        charStatus.value.filter(s => s === 'wrong').length
    )

    const wpm = computed(() => {
        if (duration.value === 0) return 0
        return Math.round((correctCount.value / 5) / (duration.value / 60))
    })

    const accuracy = computed(() => {
        if (input.value.length === 0) return 100
        return Math.round((correctCount.value / input.value.length) * 100)
    })

    function setText(text) {
        target.value = text
        input.value = ''
        status.value = 'idle'
        duration.value = 0
        clearInterval(timer)
    }

    function start() {
        status.value = 'running'
        input.value = ''
        duration.value = 0
        startTime.value = Date.now()
        timer = setInterval(() => {
            duration.value = Math.floor((Date.now() - startTime.value) / 1000)
        }, 200)
    }

    function onInput(e) {
        if (status.value !== 'running') return

        if (e.inputType === 'insertFromPaste' || e.inputType === 'insertFromDrop') {
            message.error('检测到粘贴，本次成绩无效')
            status.value = 'finished'
            return
        }

        input.value = e.target.value
        if (input.value.length >= target.value.length) finish()
    }

    async function finish() {
        clearInterval(timer)
        status.value = 'finished'

        if (accuracy.value >= 90 && levelId != null) {
            markCleared(levelId)
            message.success('通关！')
        } else if (accuracy.value < 90) {
            message.info('准确率不足 90%，再来一次')
        }
        let saved = false
        try {
            const res = await saveResultApi({
                wpm: wpm.value,
                accuracy: accuracy.value,
                duration: duration.value,
                totalChars: target.value.length,
                wrongChars: wrongCount.value,
            })
            console.log('[保存] res =', res)                          // ← 关键
            console.log('[保存] typeof res =', typeof res)
            console.log('[保存] res?.code =', res?.code, '| res?.msg =', res?.msg)
            if (res.code === 200) {
                message.success('成绩已保存')
                saved = true
            } else {
                message.error(res.msg || '保存失败')
            }
        } catch (e) {
            console.error('[保存] 异常:', e)
            message.error('保存失败')
        }

        if (saved && onSaved) {
            try {
                onSaved()
            } catch (e) {
                console.error('[刷新历史] 异常:', e)
            }
        }
    }

    function reset() {
        clearInterval(timer)
        status.value = 'idle'
        input.value = ''
        duration.value = 0
    }

    onUnmounted(() => clearInterval(timer))

    return {
        target, input, status, duration,
        charStatus, correctCount, wrongCount, wpm, accuracy,
        setText, start, onInput, finish, reset,
    }
}