"""Vérification de bout en bout du système lancé (Gateway, Keycloak, Axon Server, MySQL, Kafka).

Chaque exécution crée ses propres données. Le résultat est écrit dans docs/smoke-result.json.
Usage : python scripts/smoke.py
"""
import datetime
import json
import pathlib
import sys
import time
import uuid

from ecom_client import call, eventually, expect, token

RESULTS = []


def scenario(name):
    def decorator(function):
        def run(*args):
            started = time.time()
            try:
                details = function(*args)
                RESULTS.append({"scenario": name, "status": "OK", "details": details,
                                "durationMs": int((time.time() - started) * 1000)})
                print(f"[OK]    {name}")
            except Exception as error:
                RESULTS.append({"scenario": name, "status": "ECHEC", "details": str(error)})
                print(f"[ECHEC] {name} : {error}")
        return run
    return decorator


ctx = {}


@scenario("Sécurité : jeton obligatoire et rôles USER / ADMIN")
def security():
    ctx["admin"] = token("admin1", "1234")
    ctx["user"] = token("user1", "1234")
    anonymous = call("GET", "/customer-service/queries/customers")[0]
    user_read = call("GET", "/customer-service/queries/customers", ctx["user"])[0]
    user_write = call("POST", "/inventory-service/commands/categories", ctx["user"],
                      {"name": "interdit", "description": "USER ne peut pas écrire"})[0]
    assert anonymous == 401, anonymous
    assert user_read == 200, user_read
    assert user_write == 403, user_write
    return {"sansJeton": anonymous, "lectureUser": user_read, "ecritureCategorieUser": user_write}


@scenario("Customer : commande -> événement -> projection MySQL")
def customer():
    suffix = uuid.uuid4().hex[:6]
    identifier = expect("POST", "/customer-service/commands/customers", ctx["admin"], {
        "name": f"Client test {suffix}", "address": "ENSET Mohammedia",
        "email": f"test.{suffix}@example.ma", "phone": "0600000000"})
    view = eventually(lambda: expect("GET", f"/customer-service/queries/customers/{identifier}", ctx["admin"]),
                      what="projection client")
    invalid = call("POST", "/customer-service/commands/customers", ctx["admin"],
                   {"name": "X", "address": "", "email": "pas-un-email", "phone": ""})
    assert invalid[0] == 400, invalid
    ctx["customer"] = identifier
    return {"id": identifier, "nomProjete": view["name"], "emailInvalide": invalid[0]}


@scenario("Inventory : catégorie, produit et règles de stock")
def inventory():
    category = expect("POST", "/inventory-service/commands/categories", ctx["admin"],
                      {"name": "Catégorie test", "description": "smoke"})
    eventually(lambda: expect("GET", f"/inventory-service/queries/categories/{category}", ctx["admin"]),
               what="projection catégorie")
    product = expect("POST", "/inventory-service/commands/products", ctx["admin"],
                     {"name": "Produit test", "price": 100.0, "quantity": 5, "categoryId": category})
    view = eventually(lambda: expect("GET", f"/inventory-service/queries/products/{product}", ctx["admin"]),
                      what="projection produit")
    unknown = call("POST", "/inventory-service/commands/products", ctx["admin"],
                   {"name": "Orphelin", "price": 1.0, "quantity": 1, "categoryId": "inexistante"})[0]
    assert view["state"] == "DISPONIBLE", view
    assert unknown == 404, unknown
    ctx["product"] = product
    return {"categorie": category, "produit": product, "etat": view["state"], "categorieInconnue": unknown}


@scenario("Order : saga de réservation du stock puis activation")
def order_activated():
    delivery = (datetime.date.today() + datetime.timedelta(days=3)).isoformat()
    identifier = expect("POST", "/order-service/commands/orders", ctx["admin"], {
        "customerId": ctx["customer"], "deliveryDate": delivery, "deliveryAddress": None,
        "lines": [{"productId": ctx["product"], "quantity": 2, "discount": 10}]})
    view = eventually(lambda: (o := expect("GET", f"/order-service/queries/orders/{identifier}", ctx["admin"]))
                      ["status"] == "ACTIVEE" and o, what="commande ACTIVEE")
    product = eventually(lambda: (p := expect("GET", f"/inventory-service/queries/products/{ctx['product']}",
                                              ctx["admin"]))["quantity"] == 3 and p, what="stock décrémenté")
    assert abs(view["total"] - 180.0) < 0.001, view["total"]
    ctx["order"] = identifier
    ctx["orderCreatedAt"] = time.time()
    return {"commande": identifier, "statut": view["status"], "total": view["total"],
            "stockRestant": product["quantity"]}


@scenario("Order : stock insuffisant -> compensation et ABANDONNEE")
def order_abandoned():
    identifier = expect("POST", "/order-service/commands/orders", ctx["admin"], {
        "customerId": ctx["customer"], "deliveryDate": None, "deliveryAddress": "Rabat",
        "lines": [{"productId": ctx["product"], "quantity": 99, "discount": 0}]})
    view = eventually(lambda: (o := expect("GET", f"/order-service/queries/orders/{identifier}", ctx["admin"]))
                      ["status"] == "ABANDONNEE" and o, what="commande ABANDONNEE")
    product = expect("GET", f"/inventory-service/queries/products/{ctx['product']}", ctx["admin"])
    assert product["quantity"] == 3, product
    return {"commande": identifier, "statut": view["status"], "motif": view["statusReason"],
            "stockInchange": product["quantity"]}


@scenario("Order : cycle de vie et transition interdite")
def lifecycle():
    path = f"/order-service/commands/orders/{ctx['order']}/status"
    for status in ("EN_PREPARATION", "EXPEDIEE", "LIVREE"):
        expect("PUT", path, ctx["admin"], {"status": status, "reason": None})
    forbidden = call("PUT", path, ctx["admin"], {"status": "ABANDONNEE", "reason": "trop tard"})[0]
    view = eventually(lambda: (o := expect("GET", f"/order-service/queries/orders/{ctx['order']}", ctx["admin"]))
                      ["status"] == "LIVREE" and o, what="commande LIVREE")
    events = expect("GET", f"/order-service/commands/orders/{ctx['order']}/events", ctx["admin"])
    assert forbidden == 400, forbidden
    return {"statutFinal": view["status"], "abandonApresLivraison": forbidden,
            "evenements": [event["type"] for event in events]}


@scenario("Analytics : Kafka Streams, fenêtres de 5 secondes")
def analytics():
    windows = eventually(lambda: [w for w in expect("GET", "/analytics-service/analytics/stats?seconds=300",
                                                    ctx["admin"]) if w["count"] > 0],
                         timeout=40, what="fenêtre non vide")
    window = windows[0]
    start = datetime.datetime.fromisoformat(window["windowStart"].replace("Z", "+00:00"))
    end = datetime.datetime.fromisoformat(window["windowEnd"].replace("Z", "+00:00"))
    assert (end - start).total_seconds() == 5, window
    return {"fenetres": len(windows), "derniere": window}


@scenario("Event Sourcing : journal des événements d'un agrégat")
def event_log():
    events = expect("GET", f"/inventory-service/commands/products/{ctx['product']}/events", ctx["admin"])
    types = [event["type"] for event in events]
    assert types[0] == "ProductCreatedEvent", types
    assert "ProductStockDecreasedEvent" in types, types
    return {"evenementsProduit": types}


def main():
    for check in (security, customer, inventory, order_activated, order_abandoned, lifecycle, analytics,
                  event_log):
        check()
    passed = sum(1 for r in RESULTS if r["status"] == "OK")
    summary = {"date": datetime.datetime.now().isoformat(timespec="seconds"), "reussis": passed,
               "total": len(RESULTS), "scenarios": RESULTS}
    output = pathlib.Path(__file__).resolve().parent.parent / "docs" / "smoke-result.json"
    output.parent.mkdir(exist_ok=True)
    output.write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"{passed}/{len(RESULTS)} scénarios réussis -> {output}")
    return 0 if passed == len(RESULTS) else 1


if __name__ == "__main__":
    sys.exit(main())
