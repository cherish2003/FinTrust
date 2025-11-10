import { useAuthStore } from '../store/authStore'
import { useNavigate } from 'react-router-dom'
import { LogOut, Wallet, ArrowUpRight, ArrowDownRight, Users, Plus } from 'lucide-react'
import { ThemeToggle } from '../components/theme/ThemeToggle'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { accountApi, AccountResponse, CreateAccountRequest } from '../api/accountApi'
import { transactionApi, TransactionRequestDTO, TransactionResponse } from '../api/transactionApi'
import { useState } from 'react'
import toast from 'react-hot-toast'
import { Button } from '../components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../components/ui/card'

export default function CustomerDashboard() {
  const { user, logout } = useAuthStore()
  const navigate = useNavigate()
  const qc = useQueryClient()
  const [showCreate, setShowCreate] = useState(false)
  const [showDeposit, setShowDeposit] = useState(false)
  const [showWithdraw, setShowWithdraw] = useState(false)
  const [showTransfer, setShowTransfer] = useState(false)
  const [txnForm, setTxnForm] = useState<TransactionRequestDTO>({ accountNumber: '', amount: 0 })
  const [createForm, setCreateForm] = useState<CreateAccountRequest>({ type: 'SAVINGS', initialBalance: 0 })

  const { data: accounts, isLoading: accountsLoading } = useQuery<AccountResponse[]>({
    queryKey: ['myAccounts'],
    queryFn: accountApi.mine,
  })

  const createMutation = useMutation({
    mutationFn: accountApi.create,
    onSuccess: () => {
      toast.success('Account request submitted')
      setShowCreate(false)
      qc.invalidateQueries({ queryKey: ['myAccounts'] })
    },
    onError: (e: any) => {
      toast.error(e.response?.data?.message || 'Failed to create account')
    },
  })

  const depositMutation = useMutation({
    mutationFn: transactionApi.deposit,
    onSuccess: () => { toast.success('Deposit complete'); setShowDeposit(false); qc.invalidateQueries({ queryKey: ['myAccounts'] }) },
    onError: (e: any) => toast.error(e.response?.data?.message || 'Deposit failed')
  })
  const withdrawMutation = useMutation({
    mutationFn: transactionApi.withdraw,
    onSuccess: () => { toast.success('Withdrawal complete'); setShowWithdraw(false); qc.invalidateQueries({ queryKey: ['myAccounts'] }) },
    onError: (e: any) => toast.error(e.response?.data?.message || 'Withdrawal failed')
  })
  const transferMutation = useMutation({
    mutationFn: transactionApi.transfer,
    onSuccess: () => { toast.success('Transfer complete'); setShowTransfer(false); qc.invalidateQueries({ queryKey: ['myAccounts'] }) },
    onError: (e: any) => toast.error(e.response?.data?.message || 'Transfer failed')
  })

  const { data: recentTx } = useQuery<TransactionResponse[]>({
    queryKey: ['recentTx'],
    queryFn: transactionApi.recent
  })

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const totalBalance = accounts?.filter(a => a.status === 'ACTIVE').reduce((sum, a) => sum + a.balance, 0) || 0

  return (
    <div className="min-h-screen bg-background">
      <header className="border-b bg-card/50 backdrop-blur supports-[backdrop-filter]:bg-card/60">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between">
          <h1 className="text-xl font-semibold">FinTrust Banking</h1>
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
          <Card className="bg-gradient-to-br from-blue-600 to-indigo-600 text-white col-span-1 md:col-span-1">
            <CardHeader>
              <CardTitle className="flex items-center gap-2 text-white text-lg"><Wallet className="w-5 h-5" /> Total Balance</CardTitle>
              <CardDescription className="text-blue-100">Active account funds</CardDescription>
            </CardHeader>
            <CardContent>
              <p className="text-3xl font-bold">${totalBalance.toFixed(2)}</p>
            </CardContent>
          </Card>
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2 text-sm font-medium"><ArrowDownRight className="w-4 h-4 text-green-600" /> Pending Accounts</CardTitle>
              <CardDescription>Awaiting approval</CardDescription>
            </CardHeader>
            <CardContent>
              <p className="text-3xl font-bold">{accounts?.filter(a => a.status === 'PENDING').length || 0}</p>
            </CardContent>
          </Card>
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2 text-sm font-medium"><ArrowUpRight className="w-4 h-4 text-indigo-600" /> Active Accounts</CardTitle>
              <CardDescription>Your usable accounts</CardDescription>
            </CardHeader>
            <CardContent>
              <p className="text-3xl font-bold">{accounts?.filter(a => a.status === 'ACTIVE').length || 0}</p>
            </CardContent>
          </Card>
        </div>

        <Card>
          <CardHeader className="flex-row items-center justify-between">
            <div>
              <CardTitle>My Accounts</CardTitle>
              <CardDescription>Overview of your accounts</CardDescription>
            </div>
            <div className="flex gap-2">
              <Button size="sm" onClick={() => setShowCreate(true)}><Plus className="w-4 h-4 mr-1" /> New Account</Button>
              {accounts && accounts.length > 0 && (
                <>
                  <Button size="sm" variant="outline" onClick={() => { setTxnForm(f => ({ ...f, accountNumber: accounts[0].accountNumber })); setShowDeposit(true) }}>Deposit</Button>
                  <Button size="sm" variant="outline" onClick={() => { setTxnForm(f => ({ ...f, accountNumber: accounts[0].accountNumber })); setShowWithdraw(true) }}>Withdraw</Button>
                  <Button size="sm" variant="outline" onClick={() => { setTxnForm(f => ({ ...f, accountNumber: accounts[0].accountNumber })); setShowTransfer(true) }}>Transfer</Button>
                </>
              )}
            </div>
          </CardHeader>
          <CardContent>
            {accountsLoading && <p className="text-sm text-muted-foreground">Loading accounts...</p>}
            {!accountsLoading && (!accounts || accounts.length === 0) && (
              <div className="py-10 text-center text-sm text-muted-foreground flex flex-col items-center">
                <Users className="w-10 h-10 mb-3 text-muted-foreground/40" />
                No accounts yet.
              </div>
            )}
            {!accountsLoading && accounts && accounts.length > 0 && (
              <div className="overflow-x-auto -mx-2">
                <table className="min-w-full text-sm">
                  <thead>
                    <tr className="border-b text-left">
                      <th className="py-2 px-2 font-medium">Number</th>
                      <th className="py-2 px-2 font-medium">Type</th>
                      <th className="py-2 px-2 font-medium">Status</th>
                      <th className="py-2 px-2 font-medium text-right">Balance</th>
                      <th className="py-2 px-2 font-medium">Created</th>
                    </tr>
                  </thead>
                  <tbody>
                    {accounts.map(a => (
                      <tr key={a.id} className="border-b last:border-0">
                        <td className="py-2 px-2 font-mono text-xs">{a.accountNumber}</td>
                        <td className="py-2 px-2">{a.type}</td>
                        <td className="py-2 px-2">
                          <span className={`inline-flex items-center rounded-full px-2 py-0.5 text-[10px] font-medium border ${a.status === 'ACTIVE' ? 'bg-green-50 text-green-700 border-green-200' : a.status === 'PENDING' ? 'bg-amber-50 text-amber-700 border-amber-200' : 'bg-gray-50 text-gray-600 border-gray-200'}`}>{a.status}</span>
                        </td>
                        <td className="py-2 px-2 text-right">${a.balance.toFixed(2)}</td>
                        <td className="py-2 px-2 text-xs">{new Date(a.createdAt).toLocaleDateString()}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </CardContent>
        </Card>

        {showCreate && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
            <div className="bg-card border rounded-lg w-full max-w-md p-6 space-y-4">
              <h3 className="text-lg font-semibold">Request New Account</h3>
              <div className="space-y-2">
                <label className="text-sm font-medium">Account Type</label>
                <select
                  className="w-full border rounded-md h-10 px-3 bg-background"
                  value={createForm.type}
                  onChange={e => setCreateForm(f => ({ ...f, type: e.target.value }))}
                >
                  <option value="SAVINGS">SAVINGS</option>
                  <option value="TERM">TERM</option>
                </select>
              </div>
              <div className="space-y-2">
                <label className="text-sm font-medium">Initial Deposit (optional)</label>
                <input
                  type="number"
                  className="w-full border rounded-md h-10 px-3 bg-background"
                  value={createForm.initialBalance}
                  onChange={e => setCreateForm(f => ({ ...f, initialBalance: Number(e.target.value) }))}
                  min={0}
                />
              </div>
              <div className="flex justify-end gap-3 pt-2">
                <Button variant="ghost" type="button" onClick={() => setShowCreate(false)}>Cancel</Button>
                <Button
                  onClick={() => createMutation.mutate(createForm)}
                  isLoading={createMutation.isPending}
                >Submit</Button>
              </div>
            </div>
          </div>
        )}

        {showDeposit && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
            <div className="bg-card border rounded-lg w-full max-w-md p-6 space-y-4">
              <h3 className="text-lg font-semibold">Deposit</h3>
              <div className="space-y-2">
                <label className="text-sm font-medium">Account</label>
                <select className="w-full border rounded-md h-10 px-3 bg-background" value={txnForm.accountNumber} onChange={e => setTxnForm(f => ({ ...f, accountNumber: e.target.value }))}>
                  {accounts?.map(a => <option key={a.id} value={a.accountNumber}>{a.accountNumber}</option>)}
                </select>
              </div>
              <div className="space-y-2">
                <label className="text-sm font-medium">Amount</label>
                <input type="number" className="w-full border rounded-md h-10 px-3 bg-background" value={txnForm.amount} onChange={e => setTxnForm(f => ({ ...f, amount: Number(e.target.value) }))} />
              </div>
              <div className="flex justify-end gap-3 pt-2">
                <Button variant="ghost" onClick={() => setShowDeposit(false)}>Cancel</Button>
                <Button isLoading={depositMutation.isPending} onClick={() => depositMutation.mutate(txnForm)}>Submit</Button>
              </div>
            </div>
          </div>
        )}

        {showWithdraw && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
            <div className="bg-card border rounded-lg w-full max-w-md p-6 space-y-4">
              <h3 className="text-lg font-semibold">Withdraw</h3>
              <div className="space-y-2">
                <label className="text-sm font-medium">Account</label>
                <select className="w-full border rounded-md h-10 px-3 bg-background" value={txnForm.accountNumber} onChange={e => setTxnForm(f => ({ ...f, accountNumber: e.target.value }))}>
                  {accounts?.map(a => <option key={a.id} value={a.accountNumber}>{a.accountNumber}</option>)}
                </select>
              </div>
              <div className="space-y-2">
                <label className="text-sm font-medium">Amount</label>
                <input type="number" className="w-full border rounded-md h-10 px-3 bg-background" value={txnForm.amount} onChange={e => setTxnForm(f => ({ ...f, amount: Number(e.target.value) }))} />
              </div>
              <div className="flex justify-end gap-3 pt-2">
                <Button variant="ghost" onClick={() => setShowWithdraw(false)}>Cancel</Button>
                <Button isLoading={withdrawMutation.isPending} onClick={() => withdrawMutation.mutate(txnForm)}>Submit</Button>
              </div>
            </div>
          </div>
        )}

        {showTransfer && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
            <div className="bg-card border rounded-lg w-full max-w-md p-6 space-y-4">
              <h3 className="text-lg font-semibold">Transfer</h3>
              <div className="space-y-2">
                <label className="text-sm font-medium">From Account</label>
                <select className="w-full border rounded-md h-10 px-3 bg-background" value={txnForm.accountNumber} onChange={e => setTxnForm(f => ({ ...f, accountNumber: e.target.value }))}>
                  {accounts?.map(a => <option key={a.id} value={a.accountNumber}>{a.accountNumber}</option>)}
                </select>
              </div>
              <div className="space-y-2">
                <label className="text-sm font-medium">To Account Number</label>
                <input className="w-full border rounded-md h-10 px-3 bg-background" value={txnForm.targetAccountNumber || ''} onChange={e => setTxnForm(f => ({ ...f, targetAccountNumber: e.target.value }))} />
              </div>
              <div className="space-y-2">
                <label className="text-sm font-medium">Amount</label>
                <input type="number" className="w-full border rounded-md h-10 px-3 bg-background" value={txnForm.amount} onChange={e => setTxnForm(f => ({ ...f, amount: Number(e.target.value) }))} />
              </div>
              <div className="flex justify-end gap-3 pt-2">
                <Button variant="ghost" onClick={() => setShowTransfer(false)}>Cancel</Button>
                <Button isLoading={transferMutation.isPending} onClick={() => transferMutation.mutate(txnForm)}>Submit</Button>
              </div>
            </div>
          </div>
        )}

        <Card>
          <CardHeader>
            <CardTitle>Recent Transactions</CardTitle>
            <CardDescription>Last 20 (placeholder until backend optimization)</CardDescription>
          </CardHeader>
          <CardContent>
            {!recentTx || recentTx.length === 0 ? (
              <p className="text-sm text-muted-foreground">No transactions yet.</p>
            ) : (
              <div className="overflow-x-auto -mx-2">
                <table className="min-w-full text-sm">
                  <thead>
                    <tr className="border-b text-left">
                      <th className="py-2 px-2">Ref</th>
                      <th className="py-2 px-2">Type</th>
                      <th className="py-2 px-2">Account</th>
                      <th className="py-2 px-2 text-right">Amount</th>
                      <th className="py-2 px-2">Time</th>
                    </tr>
                  </thead>
                  <tbody>
                    {recentTx.map(t => (
                      <tr key={t.id} className="border-b last:border-0">
                        <td className="py-2 px-2 font-mono text-xs">{t.referenceNumber}</td>
                        <td className="py-2 px-2">{t.type}</td>
                        <td className="py-2 px-2 text-xs">{t.accountNumber}</td>
                        <td className="py-2 px-2 text-right">${t.amount.toFixed(2)}</td>
                        <td className="py-2 px-2 text-xs">{new Date(t.timestamp).toLocaleTimeString()}</td>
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
