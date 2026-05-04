import {createContext, useContext, useEffect, useState} from "react";
import {jwtDecode} from "jwt-decode";


const AuthContext = createContext();

export function AuthProvider({ children }) {
    const [user, setUser] = useState(null);

    const login = (authResponse) => {
        localStorage.setItem('token', authResponse.token);
        const userData = decodeUserFromToken(authResponse.token);
        setUser(userData);
    };

    const logout = () => {
        localStorage.removeItem('token');
        setUser(null);
    };

    const hasRole = (role) => {
        return user?.roles?.includes(role);
    };

    useEffect(() => {
        const token = localStorage.getItem('token');
        if (token) {
            const userData = decodeUserFromToken(token);
            if (userData) setUser(userData);
        }
    }, []);

    return (
        <AuthContext.Provider value={{ user, isAuthenticated: !!user, login, logout, hasRole }}>
            {children}
        </AuthContext.Provider>
    );
}

export const useAuth = () => useContext(AuthContext);

const decodeUserFromToken = (token) => {
    try {
        const decoded = jwtDecode(token);
        return {
            username: decoded.sub,
            roles: decoded.roles || []
        };
    } catch {
        return null;
    }
};