import axiosClient from '../utils/axiosClient'

export interface TransactionResponse {
  id: number
  accountNumber: string
  amount: number
  type: string
  description?: string
  referenceNumber: string
  targetAccountNumber?: string
  balanceAfter: number
  timestamp: string
  status: string
}

export interface TransactionRequestDTO {
  accountNumber: string
  amount: number
  description?: string
  targetAccountNumber?: string
}

export const transactionApi = {
  deposit: async (payload: TransactionRequestDTO) => {
    const res = await axiosClient.post<{ data: TransactionResponse }>("/transactions/deposit", payload)
    return res.data.data
  },
  withdraw: async (payload: TransactionRequestDTO) => {
    const res = await axiosClient.post<{ data: TransactionResponse }>("/transactions/withdraw", payload)
    return res.data.data
  },
  transfer: async (payload: TransactionRequestDTO) => {
    const res = await axiosClient.post<{ data: TransactionResponse }>("/transactions/transfer", payload)
    return res.data.data
  },
  history: async (accountNumber: string, from?: string, to?: string) => {
    const params: Record<string, string> = {}
    if (from) params.from = from
    if (to) params.to = to
    const res = await axiosClient.get<{ data: TransactionResponse[] }>(`/transactions/history/${accountNumber}`, { params })
    return res.data.data
  },
  recent: async () => {
    const res = await axiosClient.get<{ data: TransactionResponse[] }>("/transactions/recent")
    return res.data.data
  }
}
