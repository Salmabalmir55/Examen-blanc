import { useEffect, useState } from 'react';
import { analyticsApi, errorMessage } from '../api';
import { money } from './common';

const time = (iso) => new Date(iso).toLocaleTimeString('fr-FR');

/** Graphique en barres (SVG) : nombre de commandes par fenêtre de 5 secondes. */
function BarChart({ windows }) {
  const data = [...windows].reverse();
  const max = Math.max(1, ...data.map((w) => w.count));
  const width = 720;
  const height = 200;
  const barWidth = data.length ? width / data.length : width;
  return (
    <svg className="bar-chart w-100" viewBox={`0 0 ${width} ${height + 20}`}>
      {data.map((w, i) => {
        const h = (w.count / max) * height;
        return (
          <g key={w.windowStart}>
            <rect x={i * barWidth + 4} y={height - h} width={barWidth - 8} height={h} fill="#1565c0" rx="3">
              <title>{`${time(w.windowStart)} : ${w.count} commande(s), ${money(w.total)}`}</title>
            </rect>
            <text x={i * barWidth + barWidth / 2} y={height + 15} fontSize="10" textAnchor="middle">{time(w.windowStart)}</text>
          </g>
        );
      })}
    </svg>
  );
}

export default function Analytics() {
  const [windows, setWindows] = useState([]);
  const [error, setError] = useState(null);

  useEffect(() => {
    const refresh = () => analyticsApi.stats(120).then((w) => { setWindows(w); setError(null); })
      .catch((e) => setError(errorMessage(e)));
    refresh();
    const timer = setInterval(refresh, 2000);
    return () => clearInterval(timer);
  }, []);

  const current = windows[0];
  const totalCount = windows.reduce((s, w) => s + w.count, 0);
  const totalAmount = windows.reduce((s, w) => s + w.total, 0);

  return (
    <>
      <h3 className="mb-1">Analytics temps réel</h3>
      <p className="text-muted">Kafka Streams : nombre et total des commandes par fenêtre de 5 secondes (2 dernières minutes, actualisé toutes les 2 s).</p>
      {error && <div className="alert alert-warning">{error}</div>}
      <div className="row g-3 mb-3">
        <div className="col-md-3"><div className="card card-body"><div className="text-muted">Dernière fenêtre</div><div className="kpi">{current ? current.count : 0}</div><div className="small">{current ? `${time(current.windowStart)} → ${time(current.windowEnd)}` : '—'}</div></div></div>
        <div className="col-md-3"><div className="card card-body"><div className="text-muted">Total dernière fenêtre</div><div className="kpi">{money(current ? current.total : 0)}</div></div></div>
        <div className="col-md-3"><div className="card card-body"><div className="text-muted">Commandes (2 min)</div><div className="kpi">{totalCount}</div></div></div>
        <div className="col-md-3"><div className="card card-body"><div className="text-muted">Chiffre d'affaires (2 min)</div><div className="kpi">{money(totalAmount)}</div></div></div>
      </div>
      <div className="card card-body mb-3">
        {windows.length ? <BarChart windows={windows} /> : <span className="text-muted">Aucune commande récente : créez des commandes pour voir les fenêtres apparaître.</span>}
      </div>
      <table className="table table-sm bg-white">
        <thead><tr><th>Début</th><th>Fin</th><th>Nombre</th><th>Total</th><th>Panier moyen</th></tr></thead>
        <tbody>
          {windows.map((w) => (
            <tr key={w.windowStart}><td>{time(w.windowStart)}</td><td>{time(w.windowEnd)}</td><td>{w.count}</td><td>{money(w.total)}</td><td>{money(w.average)}</td></tr>
          ))}
        </tbody>
      </table>
    </>
  );
}
