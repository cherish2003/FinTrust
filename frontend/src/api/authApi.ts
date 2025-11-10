import axiosClient from '../utils/axiosClient'

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  email: string
  password: string
  name: string
  phone: string
  address: string
}

export interface AuthResponse {
  token: string
  username: string
  email: string
  role: string
  userId: number
}

export const authApi = {
  login: async (data: LoginRequest) => {
    const response = await axiosClient.post<{ data: AuthResponse }>('/auth/login', data)
    return response.data.data
  },

  register: async (data: RegisterRequest) => {
    const response = await axiosClient.post<{ data: AuthResponse }>('/auth/register', data)
    return response.data.data
  },
}
