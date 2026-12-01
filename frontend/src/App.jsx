import { NavLink, Navigate, Route, Routes } from 'react-router-dom';
import keycloak, { isAdmin } from './keycloak';
import Customers from './pages/Customers';
import Inventory from './pages/Inventory';
import Orders from './pages/Orders';
import Analytics from './pages/Analytics';

export default function App() {
  const username = keycloak.tokenParsed?.preferred_username;
  const links = [
    ['/customers', 'Clients'],
    ['/inventory', 'Inventaire'],
    ['/orders', 'Commandes'],
    ['/analytics', 'Analytics temps réel'],
  ];
  return (
    <>
      <nav className="navbar navbar-expand navbar-dark app-navbar px-3">
        <span className="navbar-brand">E-Com CQRS</span>
        <ul className="navbar-nav me-auto">
          {links.map(([to, label]) => (
            <li className="nav-item" key={to}>
              <NavLink className="nav-link" to={to}>{label}</NavLink>
            </li>
          ))}
        </ul>
        <span className="text-light me-3">
          {username} <span className="badge bg-light text-primary">{isAdmin() ? 'ADMIN' : 'USER'}</span>
        </span>
        <button className="btn btn-outline-light btn-sm" onClick={() => keycloak.logout()}>Déconnexion</button>
      </nav>
      <main className="container py-4">
        <Routes>
          <Route path="/customers" element={<Customers />} />
          <Route path="/inventory" element={<Inventory />} />
          <Route path="/orders" element={<Orders />} />
          <Route path="/analytics" element={<Analytics />} />
          <Route path="*" element={<Navigate to="/orders" />} />
        </Routes>
      </main>
    </>
  );
}
