import { useState } from 'react'
import { useAuthStore } from '../store/authStore'
import { useNavigate } from 'react-router-dom'
import { LogOut } from 'lucide-react'
import { ThemeToggle } from '../components/theme/ThemeToggle'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { accountApi, AccountResponse } from '../api/accountApi'
import { adminApi, AuditLog } from '../api/adminApi'
import { Button } from '../components/ui/button'
import { Card } from '../components/ui/card'
import toast from 'react-hot-toast'

type TabType = 'accounts' | 'audit-logs' | 'stats'

export default function EnhancedAdminDashboard() {
  const { user, logout } = useAuthStore()
  const navigate = useNavigate()
  const qc = useQueryClient()

  const [activeTab, setActiveTab] = useState<TabType>('accounts')
  const [selectedAccount, setSelectedAccount] = useState<AccountResponse | null>(null)
  const [actionReason, setActionReason] = useState('')
  const [showActionDialog, setShowActionDialog] = useState(false)
  const [actionType, setActionType] = useState<'suspend' | 'block' | 'activate' | 'close'>('suspend')

  const [auditPage, setAuditPage] = useState(0)
  const [auditFilters, setAuditFilters] = useState({
    username: '',
    actionType: '',
  })

  const { data: allAccounts, isLoading: accountsLoading } = useQuery<AccountResponse[]>({
    queryKey: ['allAccounts'],
    queryFn: accountApi.all,
  })

  const { data: auditLogs, isLoading: auditLoading } = useQuery({
    queryKey: ['audit-logs', auditPage, auditFilters],
    queryFn: () =>
      adminApi.getAuditLogs({
        page: auditPage,
        size: 20,
        ...auditFilters,
      }),
    enabled: activeTab === 'audit-logs',
  })

  const accountActionMutation = useMutation({
    mutationFn: ({ accountNumber, action, reason }: { accountNumber: string; action: string; reason: string }) => {
      switch (action) {
        case 'suspend':
          return adminApi.suspendAccount(accountNumber, reason)
        case 'block':
          return adminApi.blockAccount(accountNumber, reason)
        case 'activate':
          return adminApi.activateAccount(accountNumber, reason)
        case 'close':
          return adminApi.closeAccount(accountNumber, reason)
        default:
          throw new Error('Invalid action')
      }
    },
    onSuccess: () => {
      toast.success('Account status updated')
      qc.invalidateQueries({ queryKey: ['allAccounts'] })
      setShowActionDialog(false)
      setSelectedAccount(null)
      setActionReason('')
    },
    onError: () => toast.error('Action failed'),
  })

  const approveMutation = useMutation({
    mutationFn: accountApi.approve,
    onSuccess: () => {
      toast.success('Account approved')
      qc.invalidateQueries({ queryKey: ['allAccounts'] })
    },
    onError: () => toast.error('Approval failed'),
  })

  const rejectMutation = useMutation({
    mutationFn: accountApi.reject,
    onSuccess: () => {
      toast.success('Account rejected')
      qc.invalidateQueries({ queryKey: ['allAccounts'] })
    },
    onError: () => toast.error('Rejection failed'),
  })

  const handleAccountAction = (account: AccountResponse, action: typeof actionType) => {
    setSelectedAccount(account)
    setActionType(action)
    setShowActionDialog(true)
  }

  const confirmAction = () => {
    if (!selectedAccount) return
    accountActionMutation.mutate({
      accountNumber: selectedAccount.accountNumber,
      action: actionType,
      reason: actionReason,
    })
  }

  const getStatusBadgeClass = (status: string) => {
    switch (status.toUpperCase()) {
      case 'ACTIVE':
        return 'bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-300'
      case 'PENDING':
        return 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900 dark:text-yellow-300'
      case 'SUSPENDED':
        return 'bg-orange-100 text-orange-800 dark:bg-orange-900 dark:text-orange-300'
      case 'BLOCKED':
        return 'bg-red-100 text-red-800 dark:bg-red-900 dark:text-red-300'
      case 'CLOSED':
        return 'bg-gray-100 text-gray-800 dark:bg-gray-800 dark:text-gray-300'
      default:
        return 'bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-300'
    }
  }

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const renderAccounts = () => (
    <div className="space-y-4">
      <h2 className="text-2xl font-bold">Account Management</h2>
      {accountsLoading ? (
        <div className="text-center py-8">Loading accounts...</div>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full border-collapse">
            <thead>
              <tr className="bg-muted border-b">
                <th className="text-left p-4">Account Number</th>
                <th className="text-left p-4">Customer</th>
                <th className="text-left p-4">Type</th>
                <th className="text-left p-4">Balance</th>
                <th className="text-left p-4">Status</th>
                <th className="text-left p-4">Created</th>
                <th className="text-left p-4">Actions</th>
              </tr>
            </thead>
            <tbody>
              {allAccounts?.map((account) => (
                <tr key={account.id} className="border-b hover:bg-muted/50">
                  <td className="p-4 font-mono text-sm">{account.accountNumber}</td>
                  <td className="p-4">{account.customerName || account.customerId}</td>
                  <td className="p-4">{account.type}</td>
                  <td className="p-4 font-mono">${account.balance.toFixed(2)}</td>
                  <td className="p-4">
                    <span className={`px-2 py-1 rounded text-xs font-semibold ${getStatusBadgeClass(account.status)}`}>
                      {account.status}
                    </span>
                  </td>
                  <td className="p-4 text-sm">{new Date(account.createdAt).toLocaleDateString()}</td>
                  <td className="p-4">
                    <div className="flex gap-2 flex-wrap">
                      {account.status === 'PENDING' && (
                        <>
                          <Button size="sm" onClick={() => approveMutation.mutate(account.id)}>
                            Approve
                          </Button>
                          <Button
                            size="sm"
                            variant="destructive"
                            onClick={() => {
                              const reason = prompt('Rejection reason:')
                              if (reason) {
                                rejectMutation.mutate(account.id)
                              }
                            }}
                          >
                            Reject
                          </Button>
                        </>
                      )}
                      {account.status === 'ACTIVE' && (
                        <>
                          <Button size="sm" variant="outline" onClick={() => handleAccountAction(account, 'suspend')}>
                            Suspend
                          </Button>
                          <Button size="sm" variant="outline" onClick={() => handleAccountAction(account, 'block')}>
                            Block
                          </Button>
                        </>
                      )}
                      {(account.status === 'SUSPENDED' || account.status === 'BLOCKED') && (
                        <Button size="sm" onClick={() => handleAccountAction(account, 'activate')}>
                          Activate
                        </Button>
                      )}
                      {account.status !== 'CLOSED' && (
                        <Button size="sm" variant="outline" onClick={() => handleAccountAction(account, 'close')}>
                          Close
                        </Button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )

  const renderAuditLogs = () => (
    <div className="space-y-4">
      <h2 className="text-2xl font-bold">Audit Logs</h2>
      <Card className="p-4">
        <div className="grid grid-cols-2 gap-4">
          <input
            type="text"
            placeholder="Username"
            className="px-3 py-2 border rounded bg-background"
            value={auditFilters.username}
            onChange={(e) => setAuditFilters({ ...auditFilters, username: e.target.value })}
          />
          <select
            className="px-3 py-2 border rounded bg-background"
            value={auditFilters.actionType}
            onChange={(e) => setAuditFilters({ ...auditFilters, actionType: e.target.value })}
          >
            <option value="">All Actions</option>
            <option value="AUTHENTICATION">Authentication</option>
            <option value="ACCOUNT_MANAGEMENT">Account Management</option>
            <option value="TRANSACTION">Transaction</option>
            <option value="ADMIN_ACTION">Admin Action</option>
            <option value="SYSTEM">System</option>
          </select>
        </div>
      </Card>

      {auditLoading ? (
        <div className="text-center py-8">Loading audit logs...</div>
      ) : (
        <>
          <div className="overflow-x-auto">
            <table className="w-full border-collapse">
              <thead>
                <tr className="bg-muted border-b">
                  <th className="text-left p-4">Timestamp</th>
                  <th className="text-left p-4">Username</th>
                  <th className="text-left p-4">Action Type</th>
                  <th className="text-left p-4">Action</th>
                  <th className="text-left p-4">Details</th>
                  <th className="text-left p-4">Status</th>
                </tr>
              </thead>
              <tbody>
                {auditLogs?.content.map((log: AuditLog) => (
                  <tr key={log.id} className="border-b hover:bg-muted/50">
                    <td className="p-4 text-sm">{new Date(log.timestamp).toLocaleString()}</td>
                    <td className="p-4 font-medium">{log.username}</td>
                    <td className="p-4">
                      <span className="px-2 py-1 bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-300 rounded text-xs">
                        {log.actionType}
                      </span>
                    </td>
                    <td className="p-4 font-mono text-sm">{log.action}</td>
                    <td className="p-4 text-sm max-w-md truncate">{log.details}</td>
                    <td className="p-4">
                      <span
                        className={`px-2 py-1 rounded text-xs font-semibold ${
                          log.status === 'SUCCESS'
                            ? 'bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-300'
                            : 'bg-red-100 text-red-800 dark:bg-red-900 dark:text-red-300'
                        }`}
                      >
                        {log.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="flex justify-between items-center mt-4">
            <div className="text-sm">
              Page {(auditLogs?.number ?? 0) + 1} of {auditLogs?.totalPages ?? 1} ({auditLogs?.totalElements ?? 0} total)
            </div>
            <div className="flex gap-2">
              <Button variant="outline" size="sm" disabled={auditPage === 0} onClick={() => setAuditPage(Math.max(0, auditPage - 1))}>
                Previous
              </Button>
              <Button
                variant="outline"
                size="sm"
                disabled={auditPage >= (auditLogs?.totalPages ?? 1) - 1}
                onClick={() => setAuditPage(auditPage + 1)}
              >
                Next
              </Button>
            </div>
          </div>
        </>
      )}
    </div>
  )

  const renderStats = () => (
    <div className="space-y-4">
      <h2 className="text-2xl font-bold">System Statistics</h2>
      <div className="grid grid-cols-3 gap-4">
        <Card className="p-6">
          <h3 className="text-lg font-semibold mb-2">Total Accounts</h3>
          <p className="text-3xl font-bold">{allAccounts?.length ?? 0}</p>
        </Card>
        <Card className="p-6">
          <h3 className="text-lg font-semibold mb-2">Active Accounts</h3>
          <p className="text-3xl font-bold text-green-600">
            {allAccounts?.filter((a) => a.status === 'ACTIVE').length ?? 0}
          </p>
        </Card>
        <Card className="p-6">
          <h3 className="text-lg font-semibold mb-2">Pending Approval</h3>
          <p className="text-3xl font-bold text-yellow-600">
            {allAccounts?.filter((a) => a.status === 'PENDING').length ?? 0}
          </p>
        </Card>
      </div>
    </div>
  )

  return (
    <div className="min-h-screen bg-background">
      <header className="border-b bg-card/50 backdrop-blur h-16 flex items-center">
        <div className="max-w-7xl mx-auto w-full px-4 flex justify-between items-center">
          <h1 className="text-xl font-semibold">FinTrust Admin Panel</h1>
          <div className="flex items-center gap-3">
            <ThemeToggle />
            <span className="text-sm text-muted-foreground">{user?.username}</span>
            <Button variant="destructive" size="sm" onClick={handleLogout}>
              <LogOut className="w-4 h-4 mr-1" /> Logout
            </Button>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 py-8">
        <div className="flex gap-2 mb-6 border-b">
          <button
            className={`px-4 py-2 font-medium ${
              activeTab === 'accounts' ? 'border-b-2 border-primary text-primary' : 'text-muted-foreground hover:text-foreground'
            }`}
            onClick={() => setActiveTab('accounts')}
          >
            Accounts
          </button>
          <button
            className={`px-4 py-2 font-medium ${
              activeTab === 'audit-logs' ? 'border-b-2 border-primary text-primary' : 'text-muted-foreground hover:text-foreground'
            }`}
            onClick={() => setActiveTab('audit-logs')}
          >
            Audit Logs
          </button>
          <button
            className={`px-4 py-2 font-medium ${
              activeTab === 'stats' ? 'border-b-2 border-primary text-primary' : 'text-muted-foreground hover:text-foreground'
            }`}
            onClick={() => setActiveTab('stats')}
          >
            Statistics
          </button>
        </div>

        {activeTab === 'accounts' && renderAccounts()}
        {activeTab === 'audit-logs' && renderAuditLogs()}
        {activeTab === 'stats' && renderStats()}
      </main>

      {/* Action Dialog */}
      {showActionDialog && selectedAccount && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <Card className="w-full max-w-md p-6">
            <h3 className="text-xl font-bold mb-4">{actionType.charAt(0).toUpperCase() + actionType.slice(1)} Account</h3>
            <p className="mb-4">
              Account: <span className="font-mono">{selectedAccount.accountNumber}</span>
            </p>
            <label className="block mb-2 font-medium">Reason</label>
            <textarea
              className="w-full px-3 py-2 border rounded mb-4 bg-background"
              rows={3}
              value={actionReason}
              onChange={(e) => setActionReason(e.target.value)}
              placeholder="Enter reason for this action"
            />
            <div className="flex gap-2">
              <Button onClick={confirmAction} isLoading={accountActionMutation.isPending}>
                Confirm
              </Button>
              <Button
                variant="outline"
                onClick={() => {
                  setShowActionDialog(false)
                  setSelectedAccount(null)
                  setActionReason('')
                }}
              >
                Cancel
              </Button>
            </div>
          </Card>
        </div>
      )}
    </div>
  )
}
