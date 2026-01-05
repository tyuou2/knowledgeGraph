import request from '@/utils/request.ts'
import { ElMessage } from 'element-plus'
import router from '@/router'
const authItemName = "token"


function storeAccessToken(
  token: string,
  remember: boolean,
  expire: number,
  role: number,
  username: string,
  accountId: string
) {
  const authobj = { token, expires: expire, role, username, accountId }
  const str = JSON.stringify(authobj)
  if (remember) {
    localStorage.setItem('token', token)
    localStorage.setItem('accountId', accountId)
    localStorage.setItem('role', String(role))
    localStorage.setItem('username', username)
  } else {
    localStorage.setItem('token', token)
    localStorage.setItem('accountId', accountId)
    localStorage.setItem('role', String(role))
    localStorage.setItem('username', username)
  }
}



export function login(
  username: string,
  password: string,
  remember: boolean,
  success?: (data: any) => void,
  failure?: (err: any) => void
) {
  request.post('auth/login',
    new URLSearchParams({
      username,
      password
    }),
    { headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
  )
    .then(data => {
      console.log('登录返回数据:', data)
      storeAccessToken(
        data.data.token,
        remember,
        data.data.expire,
        data.data.role,
        data.data.username,
        data.data.accountId
      )
      ElMessage.success(`登录成功,欢迎 ${data.data.username}`)

      console.log(data.data.role)
      if (data.data.role ===0) {
        console.log('/HomePage')
        router.push('/KnowledgeGraph/homePage')
      } else if (data.data.role === 1) {
        console.log('/HomePage')
        router.push('/KnowledgeGraph/homePage')
      } else if (data.data.role === 2) {
        console.log('/HomePage')
        router.push('/KnowledgeGraph/homePage')
      } else {
        router.push('/') // 其他角色就是出错，直接返回登录吧
      }
      success && success(data)
    })
    .catch(err => {
      ElMessage.error('登录失败')
      failure && failure(err)
    })
}
export function resetPassword(
  email: string,
  code: string,
  password: string,
  success?: (data: any) => void,
  failure?: (err: any) => void
) {
  const params = new URLSearchParams();
  params.append('email', email);
  params.append('code', code);
  params.append('password', password);

  request.post(
    '/auth/reset_password',
    params,
    {
      headers: {
        'content-type': 'application/x-www-form-urlencoded'
      }
    }
  )
    .then(data => {
      if (success) success(data);
    })
    .catch(err => {
      if (failure) failure(err);
    });
  localStorage.getItem('accountId')
}

export function getAccountById(accountId: number) {
    return request.get(`/account/${accountId}`)
}