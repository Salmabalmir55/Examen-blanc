import { useEffect, useState } from 'react';
import { customersApi, errorMessage, inventoryApi, ordersApi } from '../api';
import { isAdmin } from '../keycloak';
import { Alert, EventLog, afterProjection, money } from './common';

const NEXT = {
  CREEE: ['ACTIVEE', 'ABANDONNEE'],
  ACTIVEE: ['EN_PREPARATION', 'ABANDONNEE'],
  EN_PREPARATION: ['EXPEDIEE', 'ABANDONNEE'],
  EXPEDIEE: ['LIVREE'],
  LIVREE: [],
  ABANDONNEE: [],
};
const COLORS = { CREEE: 'secondary', ACTIVEE: 'primary', EN_PREPARATION: 'info', EXPEDIEE: 'warning', LIVREE: 'success', ABANDONNEE: 'danger' };
const tomorrow = () => new Date(Date.now() + 86400000).toISOString().slice(0, 10);

export default function Orders() {
  const [orders, setOrders] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [products, setProducts] = useState([]);
  const [message, setMessage] = useState(null);
  const [events, setEvents] = useState(null);
  const [form, setForm] = useState({ customerId: '', deliveryDate: tomorrow(), deliveryAddress: '' });
  const [lines, setLines] = useState([{ productId: '', quantity: 1, discount: 0 }]);

  const fail = (e) => setMessage({ type: 'danger', text: errorMessage(e) });
  const load = () => ordersApi.list().then(setOrders).catch(fail);
  useEffect(() => {
    load();
    customersApi.list().then(setCustomers).catch(fail);
    inventoryApi.products().then(setProducts).catch(fail);
  }, []);

  const setLine = (i, field, value) => setLines(lines.map((l, j) => (j === i ? { ...l, [field]: value } : l)));
  const estimate = lines.reduce((sum, l) => {
    const p = products.find((x) => x.id === l.productId);
    return sum + (p ? p.price * l.quantity * (1 - l.discount / 100) : 0);
  }, 0);

  const submit = async (e) => {
    e.preventDefault();
    try {
      await ordersApi.create({
        ...form,
        lines: lines.map((l) => ({ productId: l.productId, quantity: Number(l.quantity), discount: Number(l.discount) })),
      });
      setMessage({ type: 'success', text: 'Commande créée : la saga réserve le stock puis l’active (ou l’abandonne).' });
      setLines([{ productId: '', quantity: 1, discount: 0 }]);
      afterProjection(load);
      setTimeout(load, 2500);
    } catch (err) {
      fail(err);
    }
  };

  const changeStatus = (o, status) => {
    const reason = status === 'ABANDONNEE' ? window.prompt('Motif de l’abandon ?', 'Annulée par le client') : null;
    ordersApi.changeStatus(o.id, status, reason).then(() => afterProjection(load)).catch(fail);
  };

  return (
    <>
      <h3 className="mb-3">Commandes</h3>
      <Alert message={message} onClose={() => setMessage(null)} />
      <form className="card card-body mb-3" onSubmit={submit}>
        <h6>Nouvelle commande</h6>
        <div className="row g-2 mb-2">
          <div className="col-md-4">
            <select className="form-select" required value={form.customerId}
              onChange={(e) => setForm({ ...form, customerId: e.target.value })}>
              <option value="">Client…</option>
              {customers.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
          </div>
          <div className="col-md-3">
            <input type="date" className="form-control" value={form.deliveryDate}
              onChange={(e) => setForm({ ...form, deliveryDate: e.target.value })} />
          </div>
          <div className="col-md-5">
            <input className="form-control" placeholder="Adresse de livraison (par défaut : celle du client)"
              value={form.deliveryAddress} onChange={(e) => setForm({ ...form, deliveryAddress: e.target.value })} />
          </div>
        </div>
        {lines.map((l, i) => (
          <div className="row g-2 mb-2" key={i}>
            <div className="col-md-6">
              <select className="form-select" required value={l.productId} onChange={(e) => setLine(i, 'productId', e.target.value)}>
                <option value="">Produit…</option>
                {products.map((p) => (
                  <option key={p.id} value={p.id} disabled={p.state !== 'DISPONIBLE'}>
                    {p.name} – {money(p.price)} (stock {p.quantity}, {p.state})
                  </option>
                ))}
              </select>
            </div>
            <div className="col-md-2"><input type="number" min="1" className="form-control" value={l.quantity} onChange={(e) => setLine(i, 'quantity', e.target.value)} title="Quantité" /></div>
            <div className="col-md-2">
              <div className="input-group">
                <input type="number" min="0" max="100" className="form-control" value={l.discount} onChange={(e) => setLine(i, 'discount', e.target.value)} title="Remise" />
                <span className="input-group-text">%</span>
              </div>
            </div>
            <div className="col-md-2 d-grid">
              <button type="button" className="btn btn-outline-danger" disabled={lines.length === 1}
                onClick={() => setLines(lines.filter((_, j) => j !== i))}>Retirer</button>
            </div>
          </div>
        ))}
        <div className="d-flex justify-content-between align-items-center">
          <button type="button" className="btn btn-outline-secondary btn-sm"
            onClick={() => setLines([...lines, { productId: '', quantity: 1, discount: 0 }])}>+ Ligne</button>
          <span>Total estimé : <strong>{money(estimate)}</strong></span>
          <button className="btn btn-primary">Commander</button>
        </div>
      </form>

      <div className="d-flex justify-content-end mb-2">
        <button className="btn btn-sm btn-outline-secondary" onClick={load}>Actualiser</button>
      </div>
      <table className="table bg-white">
        <thead><tr><th>Date</th><th>Client</th><th>Lignes</th><th>Livraison</th><th>Total</th><th>Statut</th><th></th></tr></thead>
        <tbody>
          {orders.map((o) => (
            <tr key={o.id}>
              <td>{o.orderDate}</td>
              <td>{o.customerName}</td>
              <td className="small">
                {o.lines.map((l) => <div key={l.id}>{l.quantity} × {l.productName} @ {money(l.unitPrice)}{l.discount > 0 && ` −${l.discount}%`}</div>)}
              </td>
              <td className="small">{o.deliveryDate}<div className="text-muted">{o.deliveryAddress}</div></td>
              <td>{money(o.total)}</td>
              <td>
                <span className={`badge bg-${COLORS[o.status]}`}>{o.status}</span>
                {o.statusReason && <div className="small text-muted">{o.statusReason}</div>}
              </td>
              <td className="text-end text-nowrap">
                {isAdmin() && NEXT[o.status].map((s) => (
                  <button key={s} className="btn btn-sm btn-outline-primary me-1" onClick={() => changeStatus(o, s)}>{s}</button>
                ))}
                <button className="btn btn-sm btn-outline-secondary" onClick={() => ordersApi.events(o.id).then(setEvents)}>Événements</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <EventLog title="commande" events={events} onClose={() => setEvents(null)} />
    </>
  );
}
