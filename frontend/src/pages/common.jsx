import { useState } from 'react';

export function Alert({ message, onClose }) {
  if (!message) return null;
  return (
    <div className={`alert alert-${message.type} alert-dismissible`}>
      {message.text}
      <button type="button" className="btn-close" onClick={onClose} />
    </div>
  );
}

/** Journal d'événements d'un agrégat (Event Sourcing). */
export function EventLog({ title, events, onClose }) {
  if (!events) return null;
  return (
    <div className="card mt-3 events">
      <div className="card-header d-flex justify-content-between">
        <strong>Event store : {title}</strong>
        <button className="btn-close" onClick={onClose} />
      </div>
      <div className="card-body">
        <pre>{JSON.stringify(events, null, 2)}</pre>
      </div>
    </div>
  );
}

export function useForm(initial) {
  const [values, setValues] = useState(initial);
  const bind = (name) => ({
    value: values[name],
    onChange: (e) => setValues({ ...values, [name]: e.target.value }),
  });
  return { values, setValues, bind, reset: () => setValues(initial) };
}

/** Les projections sont asynchrones : on relit le modèle de lecture après un court délai. */
export const afterProjection = (fn) => setTimeout(fn, 700);

export const money = (v) => `${Number(v).toFixed(2)} MAD`;
