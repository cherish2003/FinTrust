import axiosClient from '../utils/axiosClient';

export interface AuditLog {
  id: number;
  username: string;
  actionType: string;
  action: string;
  details: string;
  ipAddress: string;
  timestamp: string;
  status: string;
  errorMessage?: string;
}

export interface AuditLogsPage {
  content: AuditLog[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export interface AccountStatusRequest {
  accountNumber: string;
  status: string;
  reason?: string;
}

export const adminApi = {
  getAuditLogs: async (params?: {
    page?: number;
    size?: number;
    username?: string;
    actionType?: string;
    startDate?: string;
    endDate?: string;
  }) => {
    const response = await axiosClient.get<{ data: AuditLogsPage }>('/admin/audit-logs', { params });
    return response.data.data;
  },

  changeAccountStatus: async (request: AccountStatusRequest) => {
    const response = await axiosClient.post('/admin/accounts/change-status', request);
    return response.data;
  },

  suspendAccount: async (accountNumber: string, reason?: string) => {
    const response = await axiosClient.post('/admin/accounts/suspend', {
      accountNumber,
      reason,
    });
    return response.data;
  },

  blockAccount: async (accountNumber: string, reason?: string) => {
    const response = await axiosClient.post('/admin/accounts/block', {
      accountNumber,
      reason,
    });
    return response.data;
  },

  activateAccount: async (accountNumber: string, reason?: string) => {
    const response = await axiosClient.post('/admin/accounts/activate', {
      accountNumber,
      reason,
    });
    return response.data;
  },

  closeAccount: async (accountNumber: string, reason?: string) => {
    const response = await axiosClient.post('/admin/accounts/close', {
      accountNumber,
      reason,
    });
    return response.data;
  },
};
