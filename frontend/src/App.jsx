import React, { useState } from 'react';

const API_BASE = `${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'}/wallet`;

function App() {
  const [user, setUser] = useState(null);
  const [isRegistering, setIsRegistering] = useState(false);
  const [authForm, setAuthForm] = useState({ upiId: '', pin: '', phoneNumber: '' });
  const [txForm, setTxForm] = useState({ receiverUpi: '', amount: '' });
  const [addMoneyAmount, setAddMoneyAmount] = useState('');
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleLogin = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const response = await fetch(`${API_BASE}/login?upiId=${authForm.upiId}&pin=${authForm.pin}`, {
        method: 'POST'
      });
      if (!response.ok) {
        const msg = await response.text();
        throw new Error(msg || 'Invalid credentials');
      }
      const data = await response.json();
      setUser(data);
      fetchTransactions(data.upiId);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const response = await fetch(`${API_BASE}/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          upiId: authForm.upiId,
          phoneNumber: authForm.phoneNumber,
          pin: authForm.pin
        })
      });
      if (!response.ok) {
        const msg = await response.text();
        throw new Error(msg || 'Registration failed');
      }
      const data = await response.json();
      setUser(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleAddMoney = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const response = await fetch(`${API_BASE}/addMoney?upiId=${user.upiId}&amount=${addMoneyAmount}`, {
        method: 'POST'
      });
      if (!response.ok) {
        const msg = await response.text();
        throw new Error(msg || 'Failed to add money');
      }
      const newBalance = await response.json();
      setUser({ ...user, balance: newBalance });
      setAddMoneyAmount('');
      fetchTransactions(user.upiId);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleSendMoney = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const response = await fetch(`${API_BASE}/sendMoney?senderUpi=${user.upiId}&receiverUpi=${txForm.receiverUpi}&amount=${txForm.amount}`, {
        method: 'POST'
      });
      const message = await response.text();
      if (!response.ok) {
        throw new Error(message || 'Transaction failed');
      }
      
      // Success
      fetchUserData(user.upiId);
      setTxForm({ receiverUpi: '', amount: '' });
      setError(''); // Clear any previous error
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const fetchUserData = async (upiId) => {
    try {
      const response = await fetch(`${API_BASE}/users`);
      const allUsers = await response.json();
      const updatedUser = allUsers.find(u => u.upiId === upiId);
      if (updatedUser) setUser(updatedUser);
      fetchTransactions(upiId);
    } catch {
      console.error('Failed to fetch user data');
    }
  };

  const fetchTransactions = async (upiId) => {
    try {
      const response = await fetch(`${API_BASE}/transactions?upiId=${upiId}`);
      const data = await response.json();
      // Backend uses "time", frontend was expecting "timestamp"
      setTransactions(data.reverse()); 
    } catch {
      console.error('Failed to fetch transactions');
    }
  };

  const logout = () => {
    setUser(null);
    setAuthForm({ upiId: '', pin: '', phoneNumber: '' });
    setError('');
  };

  if (!user) {
    return (
      <div className="app-container">
        <div className="glass auth-card">
          <div className="logo">
            <div className="logo-icon">P</div>
            <span className="gradient-text">PayFlow</span>
          </div>
          <h2>{isRegistering ? 'Create Account' : 'Welcome Back'}</h2>
          <p style={{ color: 'var(--text-muted)' }}>
            {isRegistering ? 'Join the future of payments' : 'Sign in to your wallet'}
          </p>
          
          <form onSubmit={isRegistering ? handleRegister : handleLogin} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
            <input 
              placeholder="UPI ID (e.g. user@payflow)" 
              value={authForm.upiId}
              onChange={e => setAuthForm({ ...authForm, upiId: e.target.value })}
              required
            />
            {isRegistering && (
              <input 
                placeholder="Phone Number" 
                value={authForm.phoneNumber}
                onChange={e => setAuthForm({ ...authForm, phoneNumber: e.target.value })}
                required
              />
            )}
            <input 
              type="password" 
              placeholder="4-Digit PIN" 
              maxLength="4"
              value={authForm.pin}
              onChange={e => setAuthForm({ ...authForm, pin: e.target.value })}
              required
            />
            
            {error && <p style={{ color: 'var(--error)', fontSize: '0.875rem' }}>{error}</p>}
            
            <button type="submit" className="btn-primary" disabled={loading}>
              {loading ? <div className="loader" style={{ margin: '0 auto' }}></div> : (isRegistering ? 'Register' : 'Login')}
            </button>
          </form>
          
          <button className="btn-outline" onClick={() => setIsRegistering(!isRegistering)}>
            {isRegistering ? 'Already have an account? Login' : "Don't have an account? Register"}
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="app-container">
      <nav>
        <div className="logo">
          <div className="logo-icon">P</div>
          <span className="gradient-text">PayFlow</span>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '1.5rem' }}>
          <span>{user.upiId}</span>
          <button className="btn-outline" onClick={logout}>Logout</button>
        </div>
      </nav>

      <div className="dashboard">
        {/* Wallet Balance Card */}
        <div className="glass card">
          <h3 style={{ color: 'var(--text-muted)' }}>Available Balance</h3>
          <h1 style={{ fontSize: '3rem' }}>₹{user.balance.toFixed(2)}</h1>
          
          <form onSubmit={handleAddMoney} style={{ display: 'flex', gap: '0.5rem', marginTop: '1rem' }}>
            <input 
              type="number" 
              placeholder="Amount to add" 
              value={addMoneyAmount}
              onChange={e => setAddMoneyAmount(e.target.value)}
              required
            />
            <button type="submit" className="btn-primary" disabled={loading}>Add</button>
          </form>
        </div>

        {/* Send Money Card */}
        <div className="glass card">
          <h3>Send Money</h3>
          <form onSubmit={handleSendMoney} style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
            <input 
              placeholder="Receiver UPI ID" 
              value={txForm.receiverUpi}
              onChange={e => setTxForm({ ...txForm, receiverUpi: e.target.value })}
              required
            />
            <input 
              type="number" 
              placeholder="Amount" 
              value={txForm.amount}
              onChange={e => setTxForm({ ...txForm, amount: e.target.value })}
              required
            />
            <button type="submit" className="btn-primary" disabled={loading}>Transfer Now</button>
          </form>
          {error && <p style={{ color: 'var(--error)', fontSize: '0.875rem' }}>{error}</p>}
        </div>

        {/* Transaction History Card */}
        <div className="glass card" style={{ gridColumn: '1 / -1' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <h3>Recent Transactions</h3>
            <button onClick={() => fetchTransactions(user.upiId)} style={{ fontSize: '0.875rem' }} className="btn-outline">Refresh</button>
          </div>
          <div style={{ marginTop: '1rem' }}>
            {transactions.length === 0 ? (
              <p style={{ textAlign: 'center', color: 'var(--text-muted)', padding: '2rem' }}>No transactions yet.</p>
            ) : (
              transactions.map((tx, idx) => (
                <div key={idx} className="transaction-item">
                  <div>
                    <div style={{ fontWeight: '600' }}>
                      {tx.senderUpi === user.upiId ? `Sent to ${tx.receiverUpi}` : `Received from ${tx.senderUpi}`}
                    </div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                      {tx.time ? new Date(tx.time).toLocaleString() : 'Just now'}
                    </div>
                  </div>
                  <div className={tx.senderUpi === user.upiId ? 'amount-negative' : 'amount-positive'} style={{ fontWeight: '700' }}>
                    {tx.senderUpi === user.upiId ? '-' : '+'}₹{tx.amount.toFixed(2)}
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

export default App;
