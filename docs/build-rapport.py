"""Génère docs/rapport.pdf à partir du README, des captures et des résultats de validation.

Usage : python docs/build-rapport.py
Prérequis : Python 3 + `pip install playwright` + `playwright install chromium`.
Les bibliothèques marked (Markdown) et mermaid (diagrammes) sont chargées depuis un CDN au moment du rendu.
"""
import html
import json
import pathlib
import re

from playwright.sync_api import sync_playwright

DOCS = pathlib.Path(__file__).resolve().parent
ROOT = DOCS.parent
README = (ROOT / "README.md").read_text(encoding="utf-8")
SMOKE = json.loads((DOCS / "smoke-result.json").read_text(encoding="utf-8"))

# --- corps : de « Organisation du projet » jusqu'aux tests (sans l'aperçu ni « À suivre »)
start = README.index("## Organisation du projet")
end = README.index("## À suivre ultérieurement")
body = README[start:end].rstrip().rstrip("-").rstrip()
body = re.sub(r"\(docs/images/", "(images/", body)

# --- annexe : captures
FIGURES = [
    ("keycloak-login.png", "Connexion OIDC via Keycloak (Authorization Code + PKCE)"),
    ("orders.png", "Commandes : statuts, lignes, remises et totaux"),
    ("order-form.png", "Formulaire de commande (le prix unitaire est lu côté serveur)"),
    ("order-events.png", "Journal d'événements d'une commande (Event Sourcing)"),
    ("analytics.png", "Analytics temps réel : fenêtres de 5 secondes (Kafka Streams)"),
    ("inventory.png", "Inventaire : produits, états et stocks"),
    ("customers.png", "Clients"),
    ("inventory-user.png", "Rôle USER : lecture seule, aucun bouton d'écriture"),
    ("mobile-orders.png", "Vue mobile (390 px)"),
    ("eureka.png", "Eureka : applications enregistrées"),
    ("axon-console.png", "Console Axon Server"),
    ("swagger-order-query.png", "Swagger de la partie requête d'Order-Service"),
]
figures = "".join(
    f'<figure><img src="images/{name}" alt=""><figcaption>Figure {i} : {html.escape(caption)}</figcaption></figure>'
    for i, (name, caption) in enumerate(FIGURES, start=1))

rows = "".join(
    f"<tr><td>{html.escape(s['scenario'])}</td><td class='ok'>{html.escape(s['status'])}</td>"
    f"<td>{s.get('durationMs', '')} ms</td></tr>" for s in SMOKE["scenarios"])
smoke_table = (f"<table><tr><th>Scénario (scripts/smoke.py)</th><th>Résultat</th><th>Durée</th></tr>{rows}</table>"
               f"<p><strong>{SMOKE['reussis']}/{SMOKE['total']} scénarios réussis</strong> sur le système complet lancé "
               f"avec Docker, à travers la Gateway, Keycloak, Axon Server, MySQL et Kafka "
               f"(exécution du {SMOKE['date'][:10]}).</p>")


CONFORMITE = [
    ("1", "Établir une architecture technique du projet", "Diagramme d'architecture et flux d'une commande", "1"),
    ("2", "Établir un diagramme de classes global", "Modèles de lecture, agrégats, saga et messages", "2"),
    ("3", "Déployer Axon Server ou Kafka Broker", "Les deux, par docker-compose (Axon Server en version figée)", "3"),
    ("4", "Développer Customer-Service", "customer-command-service et customer-query-service", "4"),
    ("5", "Développer Inventory-Service", "inventory-command-service et inventory-query-service", "5"),
    ("6", "Développer Order-Service", "order-command-service (agrégat, saga) et order-query-service", "6"),
    ("7", "Gateway, Eureka ou Consul, Config Service", "gateway-service, discovery-service (Eureka), config-service", "7"),
    ("8", "Real time analytics avec Kafka Streams (nombre et total par fenêtre de 5 s)", "analytics-service", "8"),
    ("9", "Frontend Angular ou React", "Application React", "9"),
    ("10", "Sécurité OAuth2/OIDC avec Keycloak ou Spring Security + JWT", "Keycloak, rôles USER et ADMIN", "10"),
    ("11", "docker-compose.yml pour le déploiement", "17 conteneurs, démarrage progressif", "11"),
]
conformite_rows = "".join(
    f"<tr><td>{n}</td><td>{html.escape(req)}</td><td>{html.escape(done)}</td><td>§ {sec}</td></tr>"
    for n, req, done, sec in CONFORMITE)
conformite = ("<section class='toc'><h2 style='margin-top:0'>Conformité au cahier des charges</h2>"
              "<p>Chaque micro-service fonctionnel (clients, inventaire, commandes) est découpé en deux applications "
              "indépendantes, partie commande et partie requête, selon les patterns Event Sourcing et CQRS.</p>"
              "<table><tr><th>#</th><th>Exigence du sujet</th><th>Réalisation</th><th>Section</th></tr>"
              f"{conformite_rows}</table></section>")

CSS = """
@page { size: A4; margin: 18mm 16mm 18mm 16mm; }
* { box-sizing: border-box; }
body { font-family: 'Segoe UI', Arial, sans-serif; font-size: 10.5pt; line-height: 1.5; color: #1c2b3a; }
h1, h2, h3 { color: #0d47a1; line-height: 1.25; }
h2 { font-size: 17pt; border-bottom: 2px solid #1565c0; padding-bottom: 4px; margin-top: 26px; page-break-after: avoid; }
h3 { font-size: 13pt; page-break-after: avoid; }
table { border-collapse: collapse; width: 100%; margin: 10px 0 14px; font-size: 9.5pt; page-break-inside: avoid; }
th { background: #e8f0fb; text-align: left; }
th, td { border: 1px solid #c9d6ea; padding: 5px 8px; vertical-align: top; }
code { font-family: Consolas, monospace; font-size: 9pt; background: #f1f4f9; padding: 1px 4px; border-radius: 3px; }
pre { background: #0f2238; color: #e6eef8; padding: 10px 12px; border-radius: 6px; font-size: 8.5pt; white-space: pre-wrap;
      page-break-inside: avoid; }
pre code { background: none; color: inherit; padding: 0; }
pre.mermaid { background: #fff; color: #1c2b3a; text-align: center; border: 1px solid #d8e2f1; padding: 8px; }
pre.mermaid svg { max-width: 100%; height: auto; }
.cover { height: 250mm; display: flex; flex-direction: column; justify-content: center; page-break-after: always;
         border-left: 10px solid #1565c0; padding-left: 28px; }
.cover .kicker { letter-spacing: .16em; text-transform: uppercase; color: #5a6b7d; font-size: 11pt; }
.cover h1 { font-size: 30pt; margin: 14px 0 6px; }
.cover .sub { font-size: 14pt; color: #34495e; margin-bottom: 40px; }
.cover dl { display: grid; grid-template-columns: 170px 1fr; gap: 6px 14px; font-size: 12pt; }
.cover dt { color: #5a6b7d; } .cover dd { margin: 0; font-weight: 600; }
.toc { page-break-after: always; } .toc ol { list-style: none; padding-left: 0; } .toc li { margin: 3px 0; }
.toc li.l3 { padding-left: 22px; font-size: 9.5pt; color: #34495e; }
figure { margin: 14px 0; page-break-inside: avoid; text-align: center; }
figure img { max-width: 100%; max-height: 118mm; border: 1px solid #c9d6ea; border-radius: 4px; }
figcaption { font-size: 9pt; color: #5a6b7d; margin-top: 4px; }
td.ok { color: #1b6b3f; font-weight: 700; }
.annex { page-break-before: always; }
@page wide { size: A4 landscape; margin: 12mm 12mm 14mm 12mm; }
.wide { page: wide; break-before: page; break-after: page; }
.wide h2, .wide h3 { margin-top: 0; }
.wide pre.mermaid { border: none; padding: 0; }
.wide pre.mermaid svg { max-height: 158mm; width: auto; max-width: 100%; }
"""

PAGE = f"""<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>Rapport — Examen Systèmes Distribués</title>
<style>{CSS}</style>
<script src="https://cdn.jsdelivr.net/npm/marked@12/marked.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/mermaid@10/dist/mermaid.min.js"></script></head><body>
<section class="cover">
  <div class="kicker">Rapport d'examen · Systèmes Distribués</div>
  <h1>Gestion de commandes en micro-services</h1>
  <div class="sub">Event Sourcing, CQRS, Axon Framework, Kafka Streams, Spring Cloud et Keycloak</div>
  <dl>
    <dt>Auteure</dt><dd>Salma BALMIR</dd>
    <dt>Formation</dt><dd>2ème année Master SDIA</dd>
    <dt>Établissement</dt><dd>ENSET Mohammedia</dd>
    <dt>Module</dt><dd>Systèmes Distribués</dd>
    <dt>Enseignant</dt><dd>Pr Mohamed YOUSSFI</dd>
    <dt>Dépôt</dt><dd>github.com/Salmabalmir55/Examen-blanc</dd>
  </dl>
</section>
<section class="toc"><h2 style="margin-top:0">Sommaire</h2><ol id="toc"></ol></section>
{conformite}
<section id="content"></section>
<section class="annex"><h2>Annexe A — Captures de l'application</h2>
<p>Captures réalisées sur le système complet lancé avec Docker (17 conteneurs), à travers la Gateway et Keycloak.</p>
{figures}</section>
<section class="annex"><h2>Annexe B — Vérification de bout en bout</h2>{smoke_table}</section>
<script>
const md = {json.dumps(body)};
const content = document.getElementById('content');
content.innerHTML = marked.parse(md);
content.querySelectorAll('pre > code.language-mermaid').forEach(c => {{
  const pre = document.createElement('pre'); pre.className = 'mermaid'; pre.textContent = c.textContent;
  c.parentElement.replaceWith(pre);
}});
content.querySelectorAll('pre.mermaid').forEach(pre => {{
  if (!/^(flowchart|classDiagram|sequenceDiagram)/.test(pre.textContent.trim())) return;
  const wrap = document.createElement('div'); wrap.className = 'wide';
  const prev = pre.previousElementSibling;
  pre.parentNode.insertBefore(wrap, pre);
  if (prev && /^H[23]$/.test(prev.tagName)) wrap.appendChild(prev);
  wrap.appendChild(pre);
}});
let n = 0; const toc = document.getElementById('toc');
document.querySelectorAll('#content h2, #content h3, .annex h2').forEach(h => {{
  h.id = 's' + (n++);
  const li = document.createElement('li'); li.className = h.tagName === 'H3' ? 'l3' : 'l2';
  li.textContent = h.textContent; toc.appendChild(li);
}});
mermaid.initialize({{ startOnLoad: false, theme: 'default', flowchart: {{ htmlLabels: true }} }});
mermaid.run({{ querySelector: 'pre.mermaid' }}).then(() => {{ window.__ready = true; }})
  .catch(e => {{ window.__ready = true; window.__error = String(e); }});
</script></body></html>"""

source = DOCS / "_rapport.html"
source.write_text(PAGE, encoding="utf-8")
try:
    with sync_playwright() as p:
        browser = p.chromium.launch()
        page = browser.new_page()
        page.goto(source.as_uri())
        page.wait_for_function("window.__ready === true", timeout=120000)
        error = page.evaluate("window.__error || null")
        if error:
            raise SystemExit(f"Erreur Mermaid : {error}")
        page.wait_for_load_state("networkidle")
        page.pdf(path=str(DOCS / "rapport.pdf"), format="A4", print_background=True, display_header_footer=True,
                 header_template="<div></div>",
                 footer_template="<div style=\"font-size:8px;width:100%;text-align:center;color:#5a6b7d\">"
                                 "Salma BALMIR — Examen Systèmes Distribués — page <span class=\"pageNumber\"></span>"
                                 " / <span class=\"totalPages\"></span></div>",
                 margin={"top": "18mm", "bottom": "18mm", "left": "16mm", "right": "16mm"})
        browser.close()
finally:
    source.unlink(missing_ok=True)
print("docs/rapport.pdf généré")
