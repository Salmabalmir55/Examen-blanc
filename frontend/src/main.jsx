import React from 'react';
import ReactDOM from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import 'bootstrap/dist/css/bootstrap.min.css';
import './styles.css';
import keycloak from './keycloak';
import App from './App';

const root = ReactDOM.createRoot(document.getElementById('root'));

// Connexion obligatoire (OIDC) avant d'afficher l'application
keycloak
  .init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false })
  .then(() =>
    root.render(
      <React.StrictMode>
        <BrowserRouter>
          <App />
        </BrowserRouter>
      </React.StrictMode>,
    ),
  )
  .catch(() =>
    root.render(
      <div className="container py-5">
        <div className="alert alert-danger">Keycloak est injoignable : impossible de s'authentifier.</div>
      </div>,
    ),
  );
