import axios from 'axios'
import { useEffect, useMemo, useState } from 'react'
import type { FormEvent, ReactElement } from 'react'
import { Link, Navigate, Route, Routes, useNavigate, useParams } from 'react-router-dom'

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api/v1'

type AuthTokens = { accessToken: string; refreshToken: string }
type Portfolio = { id: string; name: string; description?: string }
type Holding = { id: string; ticker: string; quantity: number; purchasePrice: number; assetClass: string; purchaseDate: string }

function authClient(token?: string) {
  return axios.create({
    baseURL: API_BASE,
    headers: token ? { Authorization: `Bearer ${token}` } : undefined,
  })
}

function useAuth() {
  const [token, setTokenState] = useState<string | null>(() => localStorage.getItem('accessToken'))
  const setToken = (next: string | null) => {
    setTokenState(next)
    if (next) localStorage.setItem('accessToken', next)
    else localStorage.removeItem('accessToken')
  }
  return { token, setToken }
}

function AuthPage({ mode, onAuthenticated }: { mode: 'login' | 'register'; onAuthenticated: (token: string) => void }) {
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setLoading(true)
    setError(null)
    try {
      const path = mode === 'login' ? '/auth/login' : '/auth/register'
      const { data } = await authClient().post<AuthTokens>(path, { email, password })
      onAuthenticated(data.accessToken)
      navigate('/portfolios')
    } catch (err: any) {
      setError(err?.response?.data?.error ?? 'Authentication failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="page centered">
      <div className="card auth">
        <h1>{mode === 'login' ? 'Login' : 'Register'}</h1>
        <form onSubmit={submit}>
          <label>Email</label>
          <input value={email} onChange={(e) => setEmail(e.target.value)} type="email" required />
          <label>Password</label>
          <input value={password} onChange={(e) => setPassword(e.target.value)} type="password" required />
          {error ? <p className="error">{error}</p> : null}
          <button disabled={loading}>{loading ? 'Please wait...' : mode === 'login' ? 'Login' : 'Create account'}</button>
        </form>
        {mode === 'login' ? (
          <p>New here? <Link to="/register">Create account</Link></p>
        ) : (
          <p>Already have an account? <Link to="/login">Login</Link></p>
        )}
      </div>
    </div>
  )
}

function PortfoliosPage({ token, onLogout }: { token: string; onLogout: () => void }) {
  const client = useMemo(() => authClient(token), [token])
  const [portfolios, setPortfolios] = useState<Portfolio[]>([])
  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [error, setError] = useState<string | null>(null)

  const load = async () => {
    const { data } = await client.get<Portfolio[]>('/portfolios')
    setPortfolios(data)
  }

  useEffect(() => {
    load().catch(() => setError('Failed to load portfolios'))
  }, [])

  const createPortfolio = async (e: FormEvent) => {
    e.preventDefault()
    setError(null)
    try {
      await client.post('/portfolios', {
        name,
        description,
        targetAllocation: { STOCKS: 0.6, BONDS: 0.3, CRYPTO: 0.1 },
      })
      setName('')
      setDescription('')
      await load()
    } catch (err: any) {
      setError(err?.response?.data?.error ?? 'Failed to create portfolio')
    }
  }

  return (
    <div className="page">
      <header className="topbar">
        <h1>EQUILIBRIUM</h1>
        <button onClick={onLogout}>Logout</button>
      </header>
      <div className="grid">
        <section className="card">
          <h2>Create Portfolio</h2>
          <form onSubmit={createPortfolio}>
            <label>Name</label>
            <input value={name} onChange={(e) => setName(e.target.value)} required />
            <label>Description</label>
            <input value={description} onChange={(e) => setDescription(e.target.value)} />
            <button>Create</button>
          </form>
        </section>
        <section className="card">
          <h2>Your Portfolios</h2>
          {error ? <p className="error">{error}</p> : null}
          <ul className="list">
            {portfolios.map((p) => (
              <li key={p.id}>
                <div>
                  <strong>{p.name}</strong>
                  <p>{p.description ?? 'No description'}</p>
                </div>
                <Link to={`/portfolios/${p.id}`}>Open</Link>
              </li>
            ))}
          </ul>
        </section>
      </div>
    </div>
  )
}

function PortfolioDetailPage({ token }: { token: string }) {
  const client = useMemo(() => authClient(token), [token])
  const { portfolioId = '' } = useParams()
  const [holdings, setHoldings] = useState<Holding[]>([])
  const [allocation, setAllocation] = useState<any>(null)
  const [recommendations, setRecommendations] = useState<any[]>([])
  const [ticker, setTicker] = useState('AAPL')
  const [quantity, setQuantity] = useState('10')
  const [purchasePrice, setPurchasePrice] = useState('100')
  const [purchaseDate, setPurchaseDate] = useState('2024-01-01')

  const load = async () => {
    const [h, a, r] = await Promise.all([
      client.get<Holding[]>(`/portfolios/${portfolioId}/holdings`),
      client.get(`/portfolios/${portfolioId}/allocation`),
      client.get(`/portfolios/${portfolioId}/recommendations/rebalancing?threshold=0.02`),
    ])
    setHoldings(h.data)
    setAllocation(a.data)
    setRecommendations(r.data.recommendations ?? [])
  }

  useEffect(() => {
    load().catch(() => undefined)
  }, [portfolioId])

  const addHolding = async (e: FormEvent) => {
    e.preventDefault()
    await client.post(`/portfolios/${portfolioId}/holdings`, {
      ticker,
      assetClass: 'STOCKS',
      quantity: Number(quantity),
      purchasePrice: Number(purchasePrice),
      purchaseDate,
    })
    await load()
  }

  return (
    <div className="page">
      <header className="topbar">
        <h1>Portfolio Details</h1>
        <Link to="/portfolios">Back</Link>
      </header>
      <div className="grid">
        <section className="card">
          <h2>Add Holding</h2>
          <form onSubmit={addHolding}>
            <label>Ticker</label>
            <input value={ticker} onChange={(e) => setTicker(e.target.value)} required />
            <label>Quantity</label>
            <input value={quantity} onChange={(e) => setQuantity(e.target.value)} required />
            <label>Purchase Price</label>
            <input value={purchasePrice} onChange={(e) => setPurchasePrice(e.target.value)} required />
            <label>Purchase Date</label>
            <input value={purchaseDate} onChange={(e) => setPurchaseDate(e.target.value)} type="date" required />
            <button>Add Holding</button>
          </form>
        </section>
        <section className="card">
          <h2>Holdings</h2>
          <ul className="list">
            {holdings.map((h) => (
              <li key={h.id}>
                <div>
                  <strong>{h.ticker}</strong>
                  <p>{h.quantity} @ ${h.purchasePrice}</p>
                </div>
              </li>
            ))}
          </ul>
        </section>
        <section className="card">
          <h2>Allocation</h2>
          <pre>{JSON.stringify(allocation, null, 2)}</pre>
        </section>
        <section className="card">
          <h2>Rebalancing Recommendations</h2>
          <pre>{JSON.stringify(recommendations, null, 2)}</pre>
        </section>
      </div>
    </div>
  )
}

function Protected({ token, children }: { token: string | null; children: ReactElement }) {
  if (!token) return <Navigate to="/login" replace />
  return children
}

function App() {
  const { token, setToken } = useAuth()

  return (
    <Routes>
      <Route path="/" element={<Navigate to={token ? '/portfolios' : '/login'} replace />} />
      <Route path="/login" element={<AuthPage mode="login" onAuthenticated={setToken} />} />
      <Route path="/register" element={<AuthPage mode="register" onAuthenticated={setToken} />} />
      <Route
        path="/portfolios"
        element={
          <Protected token={token}>
            <PortfoliosPage token={token!} onLogout={() => setToken(null)} />
          </Protected>
        }
      />
      <Route
        path="/portfolios/:portfolioId"
        element={
          <Protected token={token}>
            <PortfolioDetailPage token={token!} />
          </Protected>
        }
      />
    </Routes>
  )
}

export default App
