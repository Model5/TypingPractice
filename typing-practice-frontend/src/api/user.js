import request from './request'

export const getUserInfoApi = () => request.get('/user/info')
export const updateNicknameApi = data => request.put('/user/nickname', data)
export const updatePasswordApi = data => request.put('/user/password', data)
export const deleteAccountApi = data => request.delete('/user/account', { data })
export const getPublicProfileApi = id => request.get(`/user/${id}/public`)

export const uploadAvatarApi = file => {
    const fd = new FormData()
    fd.append('file', file)
    return request.post('/user/avatar', fd)
}