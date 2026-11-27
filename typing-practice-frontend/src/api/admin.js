import request from "./request.js";


export const listUsersApi = keyword =>
    request.get('/admin/users', { params: { keyword } })

export const updateUserApi = (id, data) =>
    request.put(`/admin/user/${id}`, data)

export const updateUserStatusApi = (id, status) =>
    request.put(`/admin/user/${id}/status`, { status })