import request from '@/utils/request.ts'

export interface adminAccount {
  accountId?:number
  username: string
  password:string
  email:string
  accountNumber:string
  role:number
  picture: string
}

export function getCountByRole(role:number){
  return request.get('/account/count', {
    params: {
      role
    }
  })
}

export function getAccountById(accountId: number) {
  return request.get(`/account/${accountId}`)
}

export function updatePassword(accountId: number, oldPassword: string, newPassword: string) {
  return request.post(`/account/updatePassword`, {
    accountId,
    oldPassword,
    newPassword
  })
}


export function uploadAvatar(accountId: number, file: File) {
  const formData = new FormData()
  formData.append('accountId', accountId.toString())
  formData.append('file', file)

  return request.post(`/account/uploadAvatar`, formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 上传Excel批量添加用户
export function uploadStudentExcel(role: number, file: File) {
  const formData = new FormData()
  formData.append('role', role.toString())
  formData.append('file', file)
  return request.post('/account/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

