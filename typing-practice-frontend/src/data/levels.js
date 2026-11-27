export const levels = [
    {
        id: 1,
        title: '第 1 关 · 入门',
        difficulty: 'easy',
        desc: '短句热身，熟悉手感',
        texts: [
            'the cat sat on the mat and looked at the dog',
            'a quick brown fox jumps over the lazy dog every morning',
            'she loves to read books in the quiet library after class',
            'he can swim very well and often goes to the beach on weekends',
        ],
    },
    {
        id: 2,
        title: '第 2 关 · 短段落',
        difficulty: 'easy',
        desc: '两三句话，练习连贯输入',
        texts: [
            'Practice every day if you want to get better. Small steps taken consistently will always beat big leaps taken rarely. Keep going, and the results will come.',
            'The morning sun rose slowly over the hills. Birds began to sing, and the air was cool and fresh. It was the perfect time to start a new day.',
            'Reading is a habit that pays off for a lifetime. It opens doors to new ideas, helps you think more clearly, and gives you a quiet place to rest your mind.',
        ],
    },
    {
        id: 3,
        title: '第 3 关 · 常用词',
        difficulty: 'medium',
        desc: '带标点的中等长度段落',
        texts: [
            'Practice makes perfect, and perfect practice makes perfect performance. It is not enough to repeat something; you must repeat it with full attention and a clear goal in mind.',
            'Success is not final, failure is not fatal. What matters most is the courage to keep going. Every mistake is a lesson, and every lesson is a step closer to where you want to be.',
            'The journey of a thousand miles begins with a single step. No matter how far the goal seems, you can always start today. The only thing you truly control is what you do next.',
        ],
    },
    {
        id: 4,
        title: '第 4 关 · 标点',
        difficulty: 'medium',
        desc: '引号、缩写、逗号密集',
        texts: [
            "Don't stop when you're tired. Stop when you're done. He said, \"I will be back soon,\" and then he walked away without looking back.",
            "It's not about being the best; it's about being better than yesterday. She asked, \"Why not try again?\" and I didn't have a good answer.",
            "The teacher said, \"Read carefully, write clearly, and don't rush.\" We listened, nodded, and opened our books. It was going to be a long afternoon.",
        ],
    },
    {
        id: 5,
        title: '第 5 关 · 进阶',
        difficulty: 'hard',
        desc: '长段落，考验耐力和稳定性',
        texts: [
            'The only way to do great work is to love what you do. If you have not found it yet, keep looking, and do not settle. As with all matters of the heart, you will know when you find it. And like any great relationship, it just gets better and better as the years roll on.',
            'In the middle of difficulty lies opportunity, and every problem is a chance to grow stronger. When things go wrong, do not waste time blaming yourself or others. Instead, ask what you can learn, what you can change, and what you can do next.',
            'A good habit is like compound interest: it grows quietly in the background until one day you look back and see how far you have come. Start small, stay consistent, and trust the process even when the results are not visible yet.',
        ],
    },
    {
        id: 6,
        title: '第 6 关 · 长文挑战',
        difficulty: 'hard',
        desc: '整段文章，适合冲刺高分',
        texts: [
            'Typing is a skill that improves with deliberate practice. It is not enough to type quickly; you must also type accurately. Speed without accuracy is useless, because every mistake costs time to fix. Focus on hitting the right keys first, and speed will follow naturally. Set a small goal each day, track your progress, and celebrate small wins along the way.',
            'The best time to plant a tree was twenty years ago. The second best time is now. This simple idea applies to almost everything in life: learning a language, building a habit, starting a project, or simply becoming a better version of yourself. You do not need perfect conditions to begin. You only need to decide, and then take the first step.',
            'Technology has changed the way we work, learn, and communicate. It has made information easier to find but harder to focus on. It has connected us across the world while sometimes leaving us alone in the same room. The question is not whether technology is good or bad, but how we choose to use it every single day.',
        ],
    }
]

export const difficultyLabel = {
    easy: '简单',
    medium: '中等',
    hard: '困难',
}

export function randomTextOfLevel(levelId) {
    const level = levels.find(l => l.id === levelId)
    if (!level) return null
    const arr = level.texts
    return arr[Math.floor(Math.random() * arr.length)]
}

export function randomTextFromLevels(levelIds) {
    const pool = levels
        .filter(l => levelIds.includes(l.id))
        .flatMap(l => l.texts)

    if (pool.length === 0) {
        return levels[0].texts[Math.floor(Math.random() * levels[0].texts.length)]
    }
    return pool[Math.floor(Math.random() * pool.length)]
}