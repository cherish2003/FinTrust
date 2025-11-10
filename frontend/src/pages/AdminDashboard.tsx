import { useState } from 'react'
import { useAuthStore } from '../store/authStore'
import { useNavigate } from 'react-router-dom'
import { LogOut, Users, DollarSign, TrendingUp, Check, X } from 'lucide-react'
import { ThemeToggle } from '../components/theme/ThemeToggle'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { accountApi, AccountResponse } from '../api/accountApi'
import { adminApi, AuditLog } from '../api/adminApi'
import { Button } from '../components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../components/ui/card'
import toast from 'react-hot-toast'

type TabType = 'accounts' | 'audit-logs' | 'stats';

export default function AdminDashboard() {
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
    startDate: '',
    endDate: '',
  })

  const { data: pendingAccounts, isLoading: loadingPending } = useQuery<AccountResponse[]>({
    queryKey: ['pendingAccounts'],
    queryFn: accountApi.pending,
  })
  const { data: allAccounts } = useQuery<AccountResponse[]>({
    queryKey: ['allAccounts'],
    queryFn: accountApi.all,
  })

  const approveMutation = useMutation({
    mutationFn: accountApi.approve,
    onSuccess: () => {
      toast.success('Account approved')
      qc.invalidateQueries({ queryKey: ['pendingAccounts'] })
      qc.invalidateQueries({ queryKey: ['allAccounts'] })
    },
    onError: () => toast.error('Approval failed'),
  })
  const rejectMutation = useMutation({
    mutationFn: accountApi.reject,
    onSuccess: () => {
      toast.success('Account rejected')
      qc.invalidateQueries({ queryKey: ['pendingAccounts'] })
      qc.invalidateQueries({ queryKey: ['allAccounts'] })
    },
    onError: () => toast.error('Rejection failed'),
  })

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const totalAccounts = allAccounts?.length || 0
  const totalCustomers = new Set(allAccounts?.map(a => a.customerId)).size || 0
  const pendingCount = pendingAccounts?.length || 0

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
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2 text-sm font-medium"><Users className="w-4 h-4 text-blue-600" /> Total Customers</CardTitle>
              <CardDescription>Distinct customer owners</CardDescription>
            </CardHeader>
            <CardContent><p className="text-3xl font-bold">{totalCustomers}</p></CardContent>
          </Card>
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2 text-sm font-medium"><DollarSign className="w-4 h-4 text-green-600" /> Total Accounts</CardTitle>
              <CardDescription>All customer accounts</CardDescription>
            </CardHeader>
            <CardContent><p className="text-3xl font-bold">{totalAccounts}</p></CardContent>
          </Card>
            <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2 text-sm font-medium"><TrendingUp className="w-4 h-4 text-orange-600" /> Pending Approvals</CardTitle>
              <CardDescription>Awaiting action</CardDescription>
            </CardHeader>
            <CardContent><p className="text-3xl font-bold text-orange-600">{pendingCount}</p></CardContent>
          </Card>
        </div>

        <Card>
          <CardHeader>
            <div>
              <CardTitle>Pending Account Approvals</CardTitle>
              <CardDescription>Review and approve or reject new account requests</CardDescription>
            </div>
          </CardHeader>
          <CardContent>
            {loadingPending && <p className="text-sm text-muted-foreground">Loading pending accounts...</p>}
            {!loadingPending && pendingCount === 0 && <p className="text-sm text-muted-foreground">No pending approvals</p>}
            {!loadingPending && pendingAccounts && pendingAccounts.length > 0 && (
              <div className="overflow-x-auto -mx-2">
                <table className="min-w-full text-sm">
                  <thead>
                    <tr className="border-b text-left">
                      <th className="py-2 px-2 font-medium">Number</th>
                      <th className="py-2 px-2 font-medium">Customer</th>
                      <th className="py-2 px-2 font-medium">Type</th>
                      <th className="py-2 px-2 font-medium">Requested</th>
                      <th className="py-2 px-2 font-medium text-right">Balance</th>
                      <th className="py-2 px-2 font-medium">Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {pendingAccounts.map(a => (
                      <tr key={a.id} className="border-b last:border-0">
                        <td className="py-2 px-2 font-mono text-xs">{a.accountNumber}</td>
                        <td className="py-2 px-2 text-xs">{a.customerName || a.customerId}</td>
                        <td className="py-2 px-2">{a.type}</td>
                        <td className="py-2 px-2 text-xs">{new Date(a.createdAt).toLocaleDateString()}</td>
                        <td className="py-2 px-2 text-right">${a.balance.toFixed(2)}</td>
                        <td className="py-2 px-2">
                          <div className="flex gap-2">
                            <Button
                              size="sm"
                              variant="outline"
                              isLoading={approveMutation.isPending && approveMutation.variables === a.id}
                              onClick={() => approveMutation.mutate(a.id)}
                            >
                              <Check className="w-4 h-4" />
                            </Button>
                            <Button
                              size="sm"
                              variant="destructive"
                              isLoading={rejectMutation.isPending && rejectMutation.variables === a.id}
                              onClick={() => rejectMutation.mutate(a.id)}
                            >
                              <X className="w-4 h-4" />
                            </Button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </CardContent>
        </Card>
      </main>
    </div>
  )
}
