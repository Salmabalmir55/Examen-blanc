"""Crée un jeu de démonstration via les API réelles (Gateway + Keycloak), sans données simulées.

Usage : python scripts/seed-demo.py
"""
import datetime

from ecom_client import eventually, expect, token

ADMIN = token("admin1", "1234")

CATEGORIES = [
    ("Informatique", "Ordinateurs, écrans et accessoires"),
    ("Bureautique", "Fournitures et mobilier de bureau"),
]
PRODUCTS = [
    ("Ordinateur portable 15\"", 8990.0, 12, 0),
    ("Écran 27\" QHD", 2490.0, 20, 0),
    ("Souris sans fil", 149.0, 80, 0),
    ("Chaise ergonomique", 1890.0, 6, 1),
    ("Ramette papier A4", 49.0, 200, 1),
]
CUSTOMERS = [
    ("Salma Alaoui", "12 bd Hassan II, Mohammedia", "salma.alaoui@example.ma", "0661000001"),
    ("Youssef Benali", "5 rue des Orangers, Casablanca", "y.benali@example.ma", "0662000002"),
    ("Imane Chraibi", "Quartier Agdal, Rabat", "imane.chraibi@example.ma", "0663000003"),
]


def wait_for(path, identifier):
    eventually(lambda: expect("GET", f"{path}/{identifier}", ADMIN), what=f"projection {path}/{identifier}")


def main():
    categories = []
    for name, description in CATEGORIES:
        identifier = expect("POST", "/inventory-service/commands/categories", ADMIN,
                            {"name": name, "description": description})
        wait_for("/inventory-service/queries/categories", identifier)
        categories.append(identifier)
    products = []
    for name, price, quantity, category in PRODUCTS:
        identifier = expect("POST", "/inventory-service/commands/products", ADMIN,
                            {"name": name, "price": price, "quantity": quantity,
                             "categoryId": categories[category]})
        wait_for("/inventory-service/queries/products", identifier)
        products.append(identifier)
    customers = []
    for name, address, email, phone in CUSTOMERS:
        identifier = expect("POST", "/customer-service/commands/customers", ADMIN,
                            {"name": name, "address": address, "email": email, "phone": phone})
        wait_for("/customer-service/queries/customers", identifier)
        customers.append(identifier)

    delivery = (datetime.date.today() + datetime.timedelta(days=5)).isoformat()
    orders = [
        (0, [(0, 1, 5), (2, 2, 0)]),
        (1, [(1, 2, 10)]),
        (2, [(3, 2, 0), (4, 10, 15)]),
        (0, [(3, 50, 0)]),            # dépasse le stock : abandonnée par la saga
    ]
    created = []
    for customer, lines in orders:
        identifier = expect("POST", "/order-service/commands/orders", ADMIN, {
            "customerId": customers[customer], "deliveryDate": delivery, "deliveryAddress": None,
            "lines": [{"productId": products[p], "quantity": q, "discount": d} for p, q, d in lines],
        })
        created.append(identifier)
    first = created[0]
    eventually(lambda: expect("GET", f"/order-service/queries/orders/{first}", ADMIN)["status"] == "ACTIVEE",
               what="activation de la première commande")
    for status in ("EN_PREPARATION", "EXPEDIEE"):
        expect("PUT", f"/order-service/commands/orders/{first}/status", ADMIN, {"status": status, "reason": None})
    print(f"{len(categories)} catégories, {len(products)} produits, {len(customers)} clients, "
          f"{len(created)} commandes créés.")


if __name__ == "__main__":
    main()
