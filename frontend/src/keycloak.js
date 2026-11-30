import Keycloak from 'keycloak-js';

// Client public OIDC (Authorization Code + PKCE) déclaré dans le realm ecom-realm
const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL || 'http://localhost:8180',
  realm: import.meta.env.VITE_KEYCLOAK_REALM || 'ecom-realm',
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT || 'ecom-frontend',
});

export const isAdmin = () => keycloak.hasRealmRole('ADMIN');

export default keycloak;
