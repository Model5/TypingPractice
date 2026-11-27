import request from './request'

export const saveResultApi = data => request.post('/practice/result', data)
export const getHistoryApi = () => request.get('/practice/history')
export const getBestApi = () => request.get('/practice/best')
export const getLeaderboardApi = () => request.get('/practice/leaderboard')
export const clearHistoryApi = () => request.delete('/practice/clear')