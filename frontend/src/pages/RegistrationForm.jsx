import {useState} from "react";
import axios, {HttpStatusCode} from "axios";
import {useNavigate} from "react-router-dom";
import "./LoginForm.css";


function RegistrationForm() {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [errorMessage, setErrorMessage] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const navigate = useNavigate();
    const handleSubmit = async (e) => {
        e.preventDefault()

        if (password !== confirmPassword) {
            setErrorMessage("Passwords aren't matching");
            return;
        }

        try {
            await axios.post("http://localhost:8080/api/auth/register", {
                username,
                password
            });
            setErrorMessage("")
            navigate("/registrationSuccess")
        } catch (err) {
            if (err.response) {
                if (err.response.status === HttpStatusCode.Conflict) {
                    setErrorMessage("username in use")
                } else {
                    setErrorMessage("server error")
                }
            } else {
                setErrorMessage("error sending message")
            }
        }
    }
    return (
        <div className="login-container">
            <h2 className="login-title">Register</h2>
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
                <input
                    type="password"
                    placeholder="Potwierdź hasło"
                    value={confirmPassword}
                    onChange={(e) => setConfirmPassword(e.target.value)}
                    className="login-input"
                    required
                />
                <button type="submit" className="login-button">
                    Register
                </button>
                {errorMessage && <p className="error-message">{errorMessage}</p>}
            </form>
        </div>
    );
}

export default RegistrationForm;