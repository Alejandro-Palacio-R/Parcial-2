import { useEffect, useMemo, useState } from "react";

const initialAuth = () => JSON.parse(localStorage.getItem("poolAuth") || "null");

export default function App() {
    const [mode, setMode] = useState("login");
    const [auth, setAuth] = useState(initialAuth);
    const [email, setEmail] = useState("user@pool.com");
    const [password, setPassword] = useState("user123");
    const [entryTime, setEntryTime] = useState("");
    const [tickets, setTickets] = useState([]);
    const [slots, setSlots] = useState([]);
    const [sortBy, setSortBy] = useState("entryTime");
    const [direction, setDirection] = useState("asc");
    const [message, setMessage] = useState("");

    const isAdmin = auth?.role === "ADMIN";

    useEffect(() => {
        if (!auth) return;
        loadSlots();
    }, [auth]);

    useEffect(() => {
        if (!auth) return;
        loadTickets();
    }, [auth, sortBy, direction]);

    const roleLabel = useMemo(() => {
        if (!auth) return "Sesion";
        return isAdmin ? "Administrador" : "Usuario";
    }, [auth, isAdmin]);

    async function submitAuth(event) {
        event.preventDefault();
        setMessage("");
        const path = mode === "login" ? "/api/auth/login" : "/api/auth/register";
        const response = await request(path, {
            method: "POST",
            body: JSON.stringify({ email, password })
        });
        if (!response.ok) return;
        localStorage.setItem("poolAuth", JSON.stringify(response.data));
        setAuth(response.data);
    }

    async function buyTicket(event) {
        event.preventDefault();
        setMessage("");
        const normalizedTime = entryTime.length === 16 ? `${entryTime}:00` : entryTime;
        const response = await request("/api/tickets", {
            method: "POST",
            auth: true,
            body: JSON.stringify({ entryTime: normalizedTime })
        });
        if (!response.ok) return;
        setMessage("Entrada comprada.");
        setEntryTime("");
        await loadTickets();
    }

    async function loadTickets() {
        const path = isAdmin ? "/api/tickets/admin/all" : "/api/tickets/mine";
        const query = new URLSearchParams({ sortBy, direction });
        const response = await request(`${path}?${query}`, { auth: true });
        if (response.ok) setTickets(response.data);
    }

    async function loadSlots() {
        const response = await request("/api/pool/slots");
        if (response.ok) setSlots(response.data);
    }

    async function request(path, options = {}) {
        try {
            const headers = { "Content-Type": "application/json" };
            if (options.auth) headers.Authorization = `Bearer ${auth.token}`;
            const response = await fetch(path, { ...options, headers });
            const text = await response.text();
            const data = text ? JSON.parse(text) : null;
            if (!response.ok) {
                setMessage(data?.message || data?.error || "Solicitud rechazada.");
                return { ok: false, data };
            }
            return { ok: true, data };
        } catch {
            setMessage("No se pudo conectar con el servidor.");
            return { ok: false, data: null };
        }
    }

    function logout() {
        localStorage.removeItem("poolAuth");
        setAuth(null);
        setTickets([]);
        setSlots([]);
        setMessage("");
    }

    if (!auth) {
        return (
            <main className="shell">
                <section className="panel auth-panel">
                    <div>
                        <p className="eyebrow">Piscina publica</p>
                        <h1>Entradas por horario</h1>
                    </div>
                    <div className="tabs">
                        <button className={`tab ${mode === "login" ? "active" : ""}`} onClick={() => setMode("login")}>
                            Ingresar
                        </button>
                        <button className={`tab ${mode === "register" ? "active" : ""}`} onClick={() => setMode("register")}>
                            Registro
                        </button>
                    </div>
                    <form className="stack" onSubmit={submitAuth}>
                        <label>
                            Email
                            <input type="email" required value={email} onChange={event => setEmail(event.target.value)} />
                        </label>
                        <label>
                            Contrasena
                            <input type="password" required minLength="6" value={password} onChange={event => setPassword(event.target.value)} />
                        </label>
                        <button type="submit">{mode === "login" ? "Ingresar" : "Crear cuenta"}</button>
                    </form>
                    <div className="message">{message}</div>
                    <p className="hint">Admin inicial: admin@pool.com / admin123. Usuario inicial: user@pool.com / user123.</p>
                </section>
            </main>
        );
    }

    return (
        <main className="shell">
            <section className="panel app-panel">
                <header className="topbar">
                    <div>
                        <p className="eyebrow">{roleLabel}</p>
                        <h2>{auth.email}</h2>
                    </div>
                    <button className="secondary" onClick={logout}>Salir</button>
                </header>

                <div className="toolbar">
                    <form className="buy-form" onSubmit={buyTicket}>
                        <label>
                            Hora de entrada
                            <input type="datetime-local" required value={entryTime} onChange={event => setEntryTime(event.target.value)} />
                        </label>
                        <button type="submit">Comprar entrada</button>
                    </form>
                    <div className="sort-controls">
                        <label>
                            Ordenar por
                            <select value={sortBy} onChange={event => setSortBy(event.target.value)}>
                                <option value="entryTime">Hora</option>
                                <option value="id">ID</option>
                                <option value="userEmail">Usuario</option>
                                <option value="price">Precio</option>
                                <option value="status">Estado</option>
                            </select>
                        </label>
                        <label>
                            Direccion
                            <select value={direction} onChange={event => setDirection(event.target.value)}>
                                <option value="asc">Ascendente</option>
                                <option value="desc">Descendente</option>
                            </select>
                        </label>
                    </div>
                </div>

                <section className="slots" aria-label="Horarios disponibles">
                    <h3>Horarios disponibles</h3>
                    <div className="slot-list">
                        {slots.map(slot => (
                            <span className="slot" key={slot.time}>{slot.time} - {slot.capacity} cupos</span>
                        ))}
                    </div>
                </section>

                <div className="message">{message}</div>
                <div className="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Usuario</th>
                            <th>Hora</th>
                            <th>Precio</th>
                            <th>Estado</th>
                        </tr>
                        </thead>
                        <tbody>
                        {tickets.map(ticket => (
                            <tr key={ticket.id}>
                                <td>{ticket.id}</td>
                                <td>{ticket.userEmail}</td>
                                <td>{formatDate(ticket.entryTime)}</td>
                                <td>${Number(ticket.price).toLocaleString("es-CO")}</td>
                                <td>{ticket.status}</td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                </div>
            </section>
        </main>
    );
}

function formatDate(value) {
    return new Date(value).toLocaleString("es-CO", { dateStyle: "medium", timeStyle: "short" });
}
