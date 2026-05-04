import { useState } from "react";
import axios from "axios";
import {Link, useNavigate} from "react-router-dom";
import "./LoginForm.css";
import { useAuth } from '../AuthContext.jsx';

function LoginForm() {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [errorMsg, setErrorMsg] = useState("");
    const navigate = useNavigate();
    const { login } = useAuth();

    const handleSubmit = async (e) => {
        e.preventDefault();

        try {
            const res = await axios.post("http://localhost:8080/api/auth/login", {
                username,
                password
            });
            login(res.data);
            setErrorMsg("");
            navigate("/");
        } catch (err) {
            setErrorMsg("Nieprawidłowy login lub hasło.");
        }
    };

    return (
        <>
        <div className="login-container">
            <h2 className="login-title">Login</h2>
            <form onSubmit={handleSubmit} className="login-form">
                <input
                    type="text"
                    placeholder="Login"
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                    className="login-input"
                />
                <input
                    type="password"
                    placeholder="password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    className="login-input"
                />
                <button type="submit" className="login-button">
                    Log in
                </button>
                {errorMsg && <p className="error-message">{errorMsg}</p>}
            </form>
        </div>
        <div className={"register-redirect"}>
            <p>don't have an account? <Link to={"/RegistrationForm"}>Register now</Link></p>
        </div>
        </>
    );
}

export default LoginForm;