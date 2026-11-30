import { useEffect, useState } from 'react';
import { customersApi, errorMessage } from '../api';
import { isAdmin } from '../keycloak';
import { Alert, EventLog, afterProjection, useForm } from './common';

const EMPTY = { name: '', address: '', email: '', phone: '' };

export default function Customers() {
  const [customers, setCustomers] = useState([]);
  const [editing, setEditing] = useState(null);
  const [message, setMessage] = useState(null);
  const [events, setEvents] = useState(null);
  const form = useForm(EMPTY);

  const load = () => customersApi.list().then(setCustomers).catch((e) => setMessage({ type: 'danger', text: errorMessage(e) }));
  useEffect(() => { load(); }, []);

  const submit = async (e) => {
    e.preventDefault();
    try {
      if (editing) await customersApi.update(editing, form.values);
      else await customersApi.create(form.values);
      setMessage({ type: 'success', text: editing ? 'Client modifié' : 'Client créé' });
      form.reset();
      setEditing(null);
      afterProjection(load);
    } catch (err) {
      setMessage({ type: 'danger', text: errorMessage(err) });
    }
  };

  const edit = (c) => { setEditing(c.id); form.setValues({ name: c.name, address: c.address, email: c.email, phone: c.phone }); };

  return (
    <>
      <h3 className="mb-3">Clients</h3>
      <Alert message={message} onClose={() => setMessage(null)} />
      {isAdmin() && (
        <form className="card card-body mb-3" onSubmit={submit}>
          <div className="row g-2">
            <div className="col-md-3"><input className="form-control" placeholder="Nom" required {...form.bind('name')} /></div>
            <div className="col-md-3"><input className="form-control" placeholder="Adresse" {...form.bind('address')} /></div>
            <div className="col-md-3"><input className="form-control" type="email" placeholder="Email" required {...form.bind('email')} /></div>
            <div className="col-md-2"><input className="form-control" placeholder="Téléphone" {...form.bind('phone')} /></div>
            <div className="col-md-1 d-grid"><button className="btn btn-primary">{editing ? 'Modifier' : 'Ajouter'}</button></div>
          </div>
        </form>
      )}
      <table className="table table-hover bg-white">
        <thead><tr><th>Nom</th><th>Adresse</th><th>Email</th><th>Téléphone</th><th></th></tr></thead>
        <tbody>
          {customers.map((c) => (
            <tr key={c.id}>
              <td>{c.name}</td><td>{c.address}</td><td>{c.email}</td><td>{c.phone}</td>
              <td className="text-end">
                {isAdmin() && <button className="btn btn-sm btn-outline-primary me-2" onClick={() => edit(c)}>Modifier</button>}
                <button className="btn btn-sm btn-outline-secondary" onClick={() => customersApi.events(c.id).then(setEvents)}>Événements</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <EventLog title="client" events={events} onClose={() => setEvents(null)} />
    </>
  );
}
