import './App.css'
import {BrowserRouter, Link, Route, Routes} from "react-router-dom";
import Home from "./pages/Home.jsx";
import LoginForm from "./pages/LoginForm.jsx";
import RegistrationForm from "./pages/RegistrationForm.jsx"
import RegistrationSuccess from "./pages/RegistrationSuccess.jsx";
import EventListPage from "./pages/EventListPage.jsx";
import MyRegistrations from "./pages/MyRegistrations.jsx";
import NotFoundPage from "./pages/NotFoundPage.jsx";
import {useAuth} from "./AuthContext.jsx";

function App() {
    const { isAuthenticated, logout } = useAuth();
  return (
      <>
          <header>
              <h1>Event Manager</h1>
          </header>
          <BrowserRouter>
          <nav>
                  <Link to={"/"} className={"link-button"}>Home</Link>
                  <Link to={"/event"} className={"link-button"}>Events</Link>
                  { isAuthenticated ? (
                      <button onClick={logout} className={"link-button"}>Logout</button>
                  ) : (
                      <Link to={"/login"} className={"link-button"}>log in</Link>

                  )}
              </nav>
              <Routes>
                  <Route path="/" element={<Home/>}/>
                  <Route path={"/login"} element={<LoginForm/>}/>
                  <Route path={"/registrationSuccess"} element={<RegistrationSuccess/>}/>
                  <Route path={"/registrationForm"} element={<RegistrationForm/>}/>
                  <Route path={"/event"} element={<EventListPage/>}></Route>
                  <Route path={"/myRegistrations"} element={<MyRegistrations/>}/>
                  <Route path="*" element={<NotFoundPage/>}/>
              </Routes>
          </BrowserRouter>
      </>
  )
}

export default App
