import { ref, onMounted } from 'vue'
import { getHistoryApi, getBestApi } from '../api/practice'

export function usePracticeHistory() {
    const records = ref([])
    const best = ref(null)
    const loading = ref(false)

    async function load() {
        loading.value = true
        try {
            const [histRes, bestRes] = await Promise.all([
                getHistoryApi(),
                getBestApi(),
            ])
            if (histRes.code === 200) records.value = histRes.data || []
            if (bestRes.code === 200) best.value = bestRes.data
        } catch (e) {
            console.error('加载历史失败', e)
        } finally {
            loading.value = false
        }
    }

    onMounted(load)

    return { records, best, loading, reload: load }
}