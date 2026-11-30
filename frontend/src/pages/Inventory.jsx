import { useEffect, useState } from 'react';
import { errorMessage, inventoryApi } from '../api';
import { isAdmin } from '../keycloak';
import { Alert, EventLog, afterProjection, money, useForm } from './common';

const STATES = ['DISPONIBLE', 'RUPTURE', 'PRODUCTION', 'ABANDON'];
const STATE_COLORS = { DISPONIBLE: 'success', RUPTURE: 'danger', PRODUCTION: 'warning', ABANDON: 'secondary' };

export default function Inventory() {
  const [categories, setCategories] = useState([]);
  const [products, setProducts] = useState([]);
  const [message, setMessage] = useState(null);
  const [events, setEvents] = useState(null);
  const categoryForm = useForm({ name: '', description: '' });
  const productForm = useForm({ name: '', price: '', quantity: '', categoryId: '' });

  const fail = (e) => setMessage({ type: 'danger', text: errorMessage(e) });
  const load = () => Promise.all([inventoryApi.categories(), inventoryApi.products()])
    .then(([c, p]) => { setCategories(c); setProducts(p); }).catch(fail);
  useEffect(() => { load(); }, []);

  const run = (promise, text) => promise.then(() => { setMessage({ type: 'success', text }); afterProjection(load); }).catch(fail);

  const createCategory = (e) => {
    e.preventDefault();
    run(inventoryApi.createCategory(categoryForm.values), 'Catégorie créée').then(categoryForm.reset);
  };
  const createProduct = (e) => {
    e.preventDefault();
    const v = productForm.values;
    run(inventoryApi.createProduct({ ...v, price: Number(v.price), quantity: Number(v.quantity) }), 'Produit créé')
      .then(productForm.reset);
  };
  const addStock = (p) => {
    const quantity = Number(window.prompt(`Quantité à ajouter pour ${p.name} ?`, '10'));
    if (quantity > 0) run(inventoryApi.addStock(p.id, quantity), 'Stock mis à jour');
  };

  return (
    <>
      <h3 className="mb-3">Inventaire</h3>
      <Alert message={message} onClose={() => setMessage(null)} />
      {isAdmin() && (
        <div className="row g-3 mb-3">
          <div className="col-md-5">
            <form className="card card-body h-100" onSubmit={createCategory}>
              <h6>Nouvelle catégorie</h6>
              <input className="form-control mb-2" placeholder="Nom" required {...categoryForm.bind('name')} />
              <input className="form-control mb-2" placeholder="Description" {...categoryForm.bind('description')} />
              <button className="btn btn-primary">Ajouter</button>
            </form>
          </div>
          <div className="col-md-7">
            <form className="card card-body h-100" onSubmit={createProduct}>
              <h6>Nouveau produit</h6>
              <div className="row g-2">
                <div className="col-6"><input className="form-control" placeholder="Nom" required {...productForm.bind('name')} /></div>
                <div className="col-3"><input className="form-control" type="number" step="0.01" min="0" placeholder="Prix" required {...productForm.bind('price')} /></div>
                <div className="col-3"><input className="form-control" type="number" min="0" placeholder="Quantité" required {...productForm.bind('quantity')} /></div>
                <div className="col-9">
                  <select className="form-select" required {...productForm.bind('categoryId')}>
                    <option value="">Catégorie…</option>
                    {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                  </select>
                </div>
                <div className="col-3 d-grid"><button className="btn btn-primary">Ajouter</button></div>
              </div>
            </form>
          </div>
        </div>
      )}
      <div className="row g-3">
        <div className="col-md-4">
          <table className="table bg-white">
            <thead><tr><th>Catégorie</th><th>Produits</th></tr></thead>
            <tbody>
              {categories.map((c) => (
                <tr key={c.id}><td>{c.name}<div className="small text-muted">{c.description}</div></td><td>{c.productCount}</td></tr>
              ))}
            </tbody>
          </table>
        </div>
        <div className="col-md-8">
          <table className="table table-hover bg-white">
            <thead><tr><th>Produit</th><th>Catégorie</th><th>Prix</th><th>Stock</th><th>État</th><th></th></tr></thead>
            <tbody>
              {products.map((p) => (
                <tr key={p.id}>
                  <td>{p.name}</td>
                  <td>{p.categoryName}</td>
                  <td>{money(p.price)}</td>
                  <td>{p.quantity}</td>
                  <td>
                    {isAdmin() ? (
                      <select className={`form-select form-select-sm text-${STATE_COLORS[p.state]}`} value={p.state}
                        onChange={(e) => run(inventoryApi.changeState(p.id, e.target.value), 'État modifié')}>
                        {STATES.map((s) => <option key={s}>{s}</option>)}
                      </select>
                    ) : <span className={`badge bg-${STATE_COLORS[p.state]}`}>{p.state}</span>}
                  </td>
                  <td className="text-end text-nowrap">
                    {isAdmin() && <button className="btn btn-sm btn-outline-success me-1" onClick={() => addStock(p)}>+ Stock</button>}
                    <button className="btn btn-sm btn-outline-secondary" onClick={() => inventoryApi.events(p.id).then(setEvents)}>Événements</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
      <EventLog title="produit" events={events} onClose={() => setEvents(null)} />
    </>
  );
}
