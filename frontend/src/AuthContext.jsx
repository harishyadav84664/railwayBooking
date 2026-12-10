import { createContext, useCallback, useContext, useEffect, useState } from "react";
import { api, setToken, setUnauthorizedHandler } from "./api.js";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null); // { username, role }
  const [loading, setLoading] = useState(true);

  const clear = useCallback(() => {
    setToken(null);
    setUser(null);
  }, []);

  // restore the session from a saved token
  useEffect(() => {
    setUnauthorizedHandler(clear);
    if (!localStorage.getItem("token")) {
      setLoading(false);
      return;
    }
    api
      .me()
      .then(setUser)
      .catch(clear)
      .finally(() => setLoading(false));
  }, [clear]);

  async function login(username, password) {
    const res = await api.login(username, password);
    setToken(res.token);
    setUser({ username: res.username, role: res.role });
  }

  async function logout() {
    try {
      await api.logout();
    } catch {
      /* token may already be expired */
    }
    clear();
  }

  return (
    <AuthContext.Provider value={{ user, loading, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
