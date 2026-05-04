import React from 'react';
import { Link } from 'react-router-dom';
import "./NotFoundPage.css";

const NotFoundPage = () => (
    <div style={{ textAlign: 'center', marginTop: '5rem' }}>
        <h2>404 – Page not found</h2>
        <Link to="/" className={"l"}>Take me home</Link>
    </div>
);

export default NotFoundPage;