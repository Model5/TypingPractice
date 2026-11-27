import { reactive } from "vue";

const state = reactive({
    list : []
})

let seed = 0;

export function useMessage() {
    function show(text, type = 'info', duration = 2000) {
        const id = ++seed;
        state.list.push({type,id, text, duration});
        setTimeout(() => {
            const idx = state.list.findIndex(item => item.id === id);
            if (idx >= 0) state.list.splice(idx, 1);
        }, duration);
    }

    return {
        state,
        success: (text, duration) => show(text, 'success', duration),
        error: (text, duration) => show(text, 'error', duration),
        info: (text, duration) => show(text, 'info', duration),
    }
}