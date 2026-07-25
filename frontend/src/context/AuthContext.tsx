import { createContext, useContext, useState, ReactNode } from 'react';

interface AuthState {
  username: string | null;
  totalXp: number;
  token: string | null;
  login: (username: string, token: string, totalXp: number) => void;
  logout: () => void;
}

const AuthContext = createContext<AuthState | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [username, setUsername] = useState<string | null>(localStorage.getItem('cq_username'));
  const [token, setToken] = useState<string | null>(localStorage.getItem('cq_token'));
  const [totalXp, setTotalXp] = useState<number>(Number(localStorage.getItem('cq_xp') || 0));

  const login = (username: string, token: string, totalXp: number) => {
    localStorage.setItem('cq_token', token);
    localStorage.setItem('cq_username', username);
    localStorage.setItem('cq_xp', String(totalXp));
    setUsername(username);
    setToken(token);
    setTotalXp(totalXp);
  };

  const logout = () => {
    localStorage.removeItem('cq_token');
    localStorage.removeItem('cq_username');
    localStorage.removeItem('cq_xp');
    setUsername(null);
    setToken(null);
    setTotalXp(0);
  };

  return (
    <AuthContext.Provider value={{ username, token, totalXp, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
