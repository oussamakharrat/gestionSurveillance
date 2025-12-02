import React, { createContext, useContext, useState, useEffect } from 'react';
import authService from '../services/authService';

const AuthContext = createContext();

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

export const AuthProvider = ({ children }) => {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [loading, setLoading] = useState(true);
  const [currentUser, setCurrentUser] = useState(null);
  const [userRole, setUserRole] = useState(null);
  const [userProfile, setUserProfile] = useState(null);

  useEffect(() => {
    const token = authService.getToken();
    if (token && !authService.isTokenExpired()) {
      setIsAuthenticated(true);
      // Extract user info from token
      try {
        const payload = JSON.parse(atob(token.split('.')[1]));
        const user = { email: payload.sub };
        const role = payload.roles ? payload.roles[0] : null; // Extract role from JWT
        setCurrentUser(user);
        setUserRole(role);
      } catch (error) {
        console.error('Error parsing token:', error);
      }
    } else if (token && authService.isTokenExpired()) {
      authService.logout();
      setCurrentUser(null);
      setUserRole(null);
    }
    setLoading(false);
  }, []);

  const login = async (email, password) => {
    try {
      const response = await authService.login(email, password);
      setIsAuthenticated(true);
      const user = { email, ...response.user };
      setCurrentUser(user);
      return { success: true };
    } catch (error) {
      return { success: false, error: error.message };
    }
  };

  const logout = () => {
    authService.logout();
    setIsAuthenticated(false);
    setCurrentUser(null);
  };

  const value = {
    isAuthenticated,
    login,
    logout,
    loading,
    currentUser,
    userRole,
    userProfile,
    setUserProfile,
  };

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
};