"""Client HTTP minimal (bibliothèque standard) pour les scripts de démonstration et de vérification.

Toutes les requêtes passent par la Gateway avec un jeton JWT obtenu auprès de Keycloak.
Le grant « password » du client public ecom-frontend est réservé à ces scripts locaux.
"""
import json
import os
import time
import urllib.error
import urllib.parse
import urllib.request

GATEWAY = os.environ.get("GATEWAY_URL", "http://localhost:9999")
KEYCLOAK = os.environ.get("KEYCLOAK_URL", "http://localhost:8180")
REALM = os.environ.get("KEYCLOAK_REALM", "ecom-realm")
CLIENT_ID = os.environ.get("KEYCLOAK_CLIENT", "ecom-frontend")


def token(username, password):
    data = urllib.parse.urlencode({
        "grant_type": "password", "client_id": CLIENT_ID,
        "username": username, "password": password,
    }).encode()
    url = f"{KEYCLOAK}/realms/{REALM}/protocol/openid-connect/token"
    with urllib.request.urlopen(urllib.request.Request(url, data=data), timeout=90) as response:
        return json.load(response)["access_token"]


def call(method, path, jwt=None, body=None, base=GATEWAY):
    """Renvoie (statut HTTP, corps JSON ou texte)."""
    headers = {"Accept": "application/json"}
    data = None
    if body is not None:
        data = json.dumps(body).encode()
        headers["Content-Type"] = "application/json"
    if jwt:
        headers["Authorization"] = f"Bearer {jwt}"
    request = urllib.request.Request(base + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            return response.status, _decode(response.read())
    except urllib.error.HTTPError as error:
        return error.code, _decode(error.read())


def _decode(raw):
    text = raw.decode("utf-8", "replace")
    try:
        return json.loads(text)
    except ValueError:
        return text


def expect(method, path, jwt, body=None, status=200):
    code, payload = call(method, path, jwt, body)
    if code != status:
        raise AssertionError(f"{method} {path} : HTTP {code} au lieu de {status} -> {payload}")
    return payload


def eventually(probe, timeout=30, interval=0.5, what="condition"):
    """Attend la cohérence à terme entre la partie commande et la projection."""
    deadline = time.time() + timeout
    last = None
    while time.time() < deadline:
        try:
            last = probe()
            if last:
                return last
        except AssertionError:
            pass
        time.sleep(interval)
    raise AssertionError(f"délai dépassé en attendant : {what} (dernier résultat : {last})")
