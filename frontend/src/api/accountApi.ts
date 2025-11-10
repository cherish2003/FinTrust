import axiosClient from '../utils/axiosClient'

export interface CreateAccountRequest {
  type: string
  initialBalance?: number
  interestRate?: number
}

export interface AccountResponse {
  id: number
  accountNumber: string
  balance: number
  type: string
  status: string
  customerId?: number
  customerName?: string
  interestRate?: number
  createdAt: string
}

export const accountApi = {
  create: async (payload: CreateAccountRequest) => {
    const res = await axiosClient.post<{ data: AccountResponse }>("/accounts", payload)
    return res.data.data
  },
  mine: async (): Promise<AccountResponse[]> => {
    const res = await axiosClient.get<{ data: AccountResponse[] }>("/accounts/me")
    return res.data.data
  },
  pending: async (): Promise<AccountResponse[]> => {
    const res = await axiosClient.get<{ data: AccountResponse[] }>("/accounts/pending")
    return res.data.data
  },
  approve: async (id: number) => {
    const res = await axiosClient.post<{ data: AccountResponse }>(`/accounts/${id}/approve`)
    return res.data.data
  },
  reject: async (id: number) => {
    const res = await axiosClient.post<{ data: AccountResponse }>(`/accounts/${id}/reject`)
    return res.data.data
  },
  all: async (): Promise<AccountResponse[]> => {
    const res = await axiosClient.get<{ data: AccountResponse[] }>("/accounts")
    return res.data.data
  }
}
