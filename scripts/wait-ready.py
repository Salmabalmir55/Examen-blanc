"""Attend que les applications soient enregistrées dans Eureka et que la Gateway serve les lectures.

Usage : python scripts/wait-ready.py [délai_en_secondes]
"""
import sys
import time
import urllib.request
import json

from ecom_client import call, token

EXPECTED = {
    "GATEWAY-SERVICE", "CUSTOMER-COMMAND-SERVICE", "CUSTOMER-QUERY-SERVICE",
    "INVENTORY-COMMAND-SERVICE", "INVENTORY-QUERY-SERVICE", "ORDER-COMMAND-SERVICE",
    "ORDER-QUERY-SERVICE", "ANALYTICS-SERVICE",
}
READ_PATHS = [
    "/customer-service/queries/customers",
    "/inventory-service/queries/categories",
    "/order-service/queries/orders",
    "/analytics-service/analytics/stats?seconds=5",
]


def registered():
    request = urllib.request.Request("http://localhost:8761/eureka/apps", headers={"Accept": "application/json"})
    with urllib.request.urlopen(request, timeout=5) as response:
        apps = json.load(response)["applications"]["application"]
    return {app["name"] for app in apps if any(i["status"] == "UP" for i in app["instance"])}


def main():
    timeout = int(sys.argv[1]) if len(sys.argv) > 1 else 600
    deadline = time.time() + timeout
    while time.time() < deadline:
        try:
            missing = EXPECTED - registered()
            if not missing:
                jwt = token("user1", "1234")
                codes = {path: call("GET", path, jwt)[0] for path in READ_PATHS}
                if all(code == 200 for code in codes.values()):
                    print("Système prêt : 8 applications UP dans Eureka, lectures servies par la Gateway.")
                    return 0
                print("Lectures pas encore prêtes :", codes)
            else:
                print("En attente d'Eureka :", ", ".join(sorted(missing)))
        except Exception as error:  # services encore en démarrage
            print("En attente :", error)
        time.sleep(10)
    print("Délai dépassé.")
    return 1


if __name__ == "__main__":
    sys.exit(main())
