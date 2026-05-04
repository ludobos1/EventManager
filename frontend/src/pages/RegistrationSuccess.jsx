import {Link} from "react-router-dom";
import "./RegistrationSuccess.css";


function RegistrationSuccess(){
    return (
        <div>
            <p>Registered successfully. <Link to={"/login"}>Return to login page</Link></p>
        </div>
    );
}
export default RegistrationSuccess;