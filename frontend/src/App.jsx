import { useEffect, useState } from "react";
import { Link, Navigate, Route, Routes, useNavigate, useParams } from "react-router-dom";
import axios from "axios";
import {
  CalendarDays, ChevronRight, CircleUserRound, LayoutDashboard, LogOut,
  MapPin, Search, Ticket, Users, IndianRupee, Menu, X, Plus
} from "lucide-react";

const api = axios.create({ baseURL: "http://localhost:8080/api" });
api.interceptors.request.use(config => {
  const token = localStorage.getItem("token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

function App() {
  const [auth, setAuth] = useState(() => JSON.parse(localStorage.getItem("auth") || "null"));
  const [menuOpen, setMenuOpen] = useState(false);
  const navigate = useNavigate();

  const logout = () => {
    localStorage.removeItem("auth");
    localStorage.removeItem("token");
    setAuth(null);
    navigate("/");
  };

  return (
    <div className="app">
      <header className="nav-shell">
        <nav className="nav container">
          <Link className="brand" to="/">Event<span>ly</span></Link>
          <button className="mobile-menu" onClick={() => setMenuOpen(!menuOpen)} aria-label="Toggle menu">
            {menuOpen ? <X /> : <Menu />}
          </button>
          <div className={`nav-links ${menuOpen ? "open" : ""}`}>
            <Link to="/" onClick={() => setMenuOpen(false)}>Home</Link>
            <Link to="/events" onClick={() => setMenuOpen(false)}>Explore Events</Link>
            <Link to="/about" onClick={() => setMenuOpen(false)}>About</Link>
            <Link to="/contact" onClick={() => setMenuOpen(false)}>Contact</Link>
          </div>
          <div className="nav-actions">
            {auth ? (
              <>
                {auth.role === "ADMIN" && <Link className="btn btn-ghost" to="/admin"><LayoutDashboard size={17}/> Admin</Link>}
                {auth.role === "ORGANIZER" && <Link className="btn btn-ghost" to="/organizer"><LayoutDashboard size={17}/> Organizer</Link>}
                {auth.role === "USER" && <Link className="btn btn-ghost" to="/dashboard"><LayoutDashboard size={17}/> Dashboard</Link>}
                {auth.role === "USER" && <Link className="btn btn-ghost" to="/bookings"><Ticket size={17}/> My Bookings</Link>}
                <button className="icon-btn" onClick={logout} title="Logout"><LogOut size={19}/></button>
              </>
            ) : (
              <>
                <Link className="btn btn-ghost" to="/login">Sign In</Link>
                <Link className="btn btn-primary" to="/register">Get Started</Link>
              </>
            )}
          </div>
        </nav>
      </header>

      <Routes>
        <Route path="/" element={<Home/>}/>
        <Route path="/events" element={<Events/>}/>
        <Route path="/events/:id" element={<EventDetails auth={auth}/>}/>
        <Route path="/login" element={<RoleLoginPortal/>}/>
        <Route path="/login/:role" element={<AuthPage mode="login" setAuth={setAuth}/>}/>
        <Route path="/register" element={<AuthPage mode="register" setAuth={setAuth}/>}/>
        <Route path="/bookings" element={auth?.role === "USER" ? <Bookings/> : <Navigate to="/login/user"/>}/>
        <Route path="/bookings/confirmation/:id" element={auth?.role === "USER" ? <BookingConfirmation/> : <Navigate to="/login/user"/>}/>
        <Route path="/dashboard" element={auth?.role === "USER" ? <UserDashboard/> : <Navigate to="/"/>}/>
        <Route path="/admin" element={auth?.role === "ADMIN" ? <Admin/> : <Navigate to="/"/>}/>
        <Route path="/organizer" element={auth?.role === "ORGANIZER" ? <OrganizerDashboard/> : <Navigate to="/"/>}/>
        <Route path="/about" element={<AboutPage/>}/>
        <Route path="/contact" element={<ContactPage/>}/>
      </Routes>
      <Footer/>
    </div>
  );
}

function Home() {
  const [events, setEvents] = useState([]);
  useEffect(() => { api.get("/events").then(r => setEvents(r.data)).catch(() => setEvents([])); }, []);
  return (
    <>
      <section className="hero">
        <div className="hero-glow"></div>
        <div className="container hero-inner">
          <div className="hero-copy">
            <p className="eyebrow">DISCOVER YOUR NEXT EXPERIENCE</p>
            <h1>Find your <em>next</em><br/>unforgettable event</h1>
            <p className="hero-sub">Explore concerts, conferences, festivals, and experiences happening around you.</p>
            <Link className="btn btn-primary btn-large" to="/events">Explore Events <ChevronRight size={18}/></Link>
          </div>
          <div className="hero-art">
            <div className="orb orb-one"></div>
            <div className="orb orb-two"></div>
            <div className="hero-card card-a"><span>♪</span><b>Live Music</b></div>
            <div className="hero-card card-b"><span>♟</span><b>Tech Summit</b></div>
            <div className="hero-ticket">
              <CalendarDays size={28}/>
              <div><strong>Upcoming events</strong><small>Curated for you</small></div>
            </div>
          </div>
        </div>
      </section>
      <section className="section container">
        <div className="section-heading">
          <div><p className="eyebrow dark">WHAT'S HAPPENING</p><h2>Popular events</h2></div>
          <Link className="text-link" to="/events">View all <ChevronRight size={16}/></Link>
        </div>
        <EventGrid events={events.slice(0, 3)}/>
      </section>
      <section className="home-journey-section">
        <div className="container">
          <div className="section-heading">
            <div><p className="eyebrow dark">A BETTER WAY TO MAKE PLANS</p><h2>Find it. Book it. Look forward to it.</h2></div>
            <Link className="text-link" to="/events">Explore events <ChevronRight size={16}/></Link>
          </div>
          <div className="home-journey-grid">
            <article className="home-journey-card">
              <span className="journey-icon"><Search size={21}/></span>
              <span className="journey-number">01</span>
              <h3>Find your kind of event</h3>
              <p>Explore by name, venue, category, or date to find something that fits your plans.</p>
            </article>
            <article className="home-journey-card">
              <span className="journey-icon"><Ticket size={21}/></span>
              <span className="journey-number">02</span>
              <h3>Choose your tickets</h3>
              <p>Check availability, select a quantity, and see the total before confirming your booking.</p>
            </article>
            <article className="home-journey-card">
              <span className="journey-icon"><CalendarDays size={21}/></span>
              <span className="journey-number">03</span>
              <h3>Keep your plans close</h3>
              <p>Review your booking details and status any time from your bookings page.</p>
            </article>
          </div>
        </div>
      </section>
      <section className="home-organizer-wrap container">
        <div className="home-organizer-banner">
          <div>
            <p className="eyebrow">FOR EVENT ORGANIZERS</p>
            <h2>Have an event people should know about?</h2>
            <p>Create and manage your events from the organizer workspace.</p>
          </div>
          <Link className="btn btn-primary btn-large" to="/login/organizer">Organizer sign in <ChevronRight size={18}/></Link>
        </div>
      </section>
    </>
  );
}

function Events() {
  const [events, setEvents] = useState([]);
  const [categories, setCategories] = useState([]);
  const [search, setSearch] = useState("");
  const [category, setCategory] = useState("");
  const [date, setDate] = useState("");

  const load = () => {
    const params = {};
    if (search) params.search = search;
    if (category) params.categoryId = category;
    if (date) params.date = date;
    api.get("/events", { params }).then(r => setEvents(r.data)).catch(() => setEvents([]));
  };
  useEffect(() => {
    load();
    api.get("/categories").then(r => setCategories(r.data)).catch(() => setCategories([]));
  }, [search, category, date]);

  return (
    <main className="page container">
      <div className="page-title"><p className="eyebrow dark">DISCOVER</p><h1>Explore events</h1></div>
      <div className="filters">
        <label className="search-box"><Search size={18}/><input value={search} onChange={e => setSearch(e.target.value)} placeholder="Search event or venue"/></label>
        <select value={category} onChange={e => setCategory(e.target.value)}>
          <option value="">All categories</option>
          {categories.map(c => <option value={c.id} key={c.id}>{c.name}</option>)}
        </select>
        <input type="date" value={date} onChange={e => setDate(e.target.value)} />
      </div>
      <EventGrid events={events}/>
      {events.length === 0 && <div className="empty-state"><CalendarDays/><h3>No events found</h3><p>Try changing your search or filters.</p></div>}
    </main>
  );
}

function EventGrid({ events }) {
  return (
    <div className="event-grid">
      {events.map(event => (
        <Link className="event-card" to={`/events/${event.id}`} key={event.id}>
          <div className="event-image" style={{ backgroundImage: `linear-gradient(150deg, transparent 45%, rgba(7,10,35,.72)), url(${event.imageUrl || "https://images.unsplash.com/photo-1492684223066-81342ee5ff30"})` }}>
            <span className="category-pill">{event.category?.name || "Event"}</span>
          </div>
          <div className="event-body">
            <div className="event-date"><CalendarDays size={16}/>{new Date(event.eventDate).toLocaleDateTimeString ? new Date(event.eventDate).toLocaleDateString() : event.eventDate}</div>
            <h3>{event.name}</h3>
            <p><MapPin size={15}/>{event.venue}</p>
            <div className="event-footer"><span><b>₹{event.ticketPrice}</b> / ticket</span><span>{event.availableTickets} left</span></div>
          </div>
        </Link>
      ))}
    </div>
  );
}

function EventDetails({ auth }) {
  const { id } = useParams();
  const navigate = useNavigate();
  const [event, setEvent] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [message, setMessage] = useState("");
  useEffect(() => { api.get(`/events/${id}`).then(r => setEvent(r.data)).catch(() => setEvent(null)); }, [id]);

  const book = async () => {
    if (!auth) return navigate("/login");
    try {
      const response = await api.post(`/bookings/events/${id}`, { quantity });
      navigate(`/bookings/confirmation/${response.data.id}`);
    } catch (e) {
      setMessage(e.response?.data?.detail || e.response?.data?.message || "Booking could not be completed");
    }
  };
  if (!event) return <main className="page container"><div className="empty-state">Loading event...</div></main>;
  return (
    <main className="detail-page container">
      <div className="detail-hero" style={{ backgroundImage: `linear-gradient(90deg, rgba(8,12,39,.9), rgba(8,12,39,.15)), url(${event.imageUrl || "https://images.unsplash.com/photo-1492684223066-81342ee5ff30"})` }}>
        <div><span className="category-pill">{event.category?.name}</span><h1>{event.name}</h1></div>
      </div>
      <div className="detail-layout">
        <article className="detail-copy">
          <h2>About this event</h2>
          <p>{event.description}</p>
          <div className="detail-info">
            <div><CalendarDays/><span><small>Date & time</small><b>{new Date(event.eventDate).toLocaleString()}</b></span></div>
            <div><MapPin/><span><small>Venue</small><b>{event.venue}</b></span></div>
          </div>
        </article>
        <aside className="booking-card">
          <p>Ticket price</p><h2>₹{event.ticketPrice}</h2>
          <label>Quantity
            <div className="quantity"><button onClick={() => setQuantity(Math.max(1, quantity - 1))}>−</button><span>{quantity}</span><button onClick={() => setQuantity(Math.min(event.availableTickets, quantity + 1))}>+</button></div>
          </label>
          <div className="total"><span>Total</span><b>₹{Number(event.ticketPrice) * quantity}</b></div>
          <div className="payment-placeholder" role="note">
            <strong>Online payment <span>Coming soon</span></strong>
            <p>Payment is optional and not enabled yet. Booking now will not collect payment.</p>
          </div>
          {message && <p className="error">{message}</p>}
          <button className="btn btn-primary btn-full" onClick={book}><Ticket size={18}/> Book Tickets</button>
          <p className="availability">{event.availableTickets} tickets available</p>
        </aside>
      </div>
    </main>
  );
}

function RoleLoginPortal() {
  const roles = [
    { key: "user", title: "Attendee", description: "Discover events, book tickets, and manage your bookings.", email: "user@eventbooking.com", password: "user123" },
    { key: "organizer", title: "Organizer", description: "Create and manage your own events and ticket inventory.", email: "organizer@eventbooking.com", password: "organizer123" },
    { key: "admin", title: "Administrator", description: "Manage events, categories, users, bookings, and platform statistics.", email: "admin@eventbooking.com", password: "admin123" }
  ];
  return (
    <main className="auth-page role-login-page">
      <div className="role-login-content">
        <div className="page-title"><p className="eyebrow dark">EVENTLY PORTAL</p><h1>Choose your sign-in</h1><p>Each account type has a separate sign-in and workspace.</p></div>
        <div className="role-login-grid">{roles.map(role => (
          <article className="role-login-card" key={role.key}>
            <div className="auth-mark">{role.title[0]}</div>
            <h2>{role.title}</h2>
            <p>{role.description}</p>
            <Link className="btn btn-primary btn-full" to={`/login/${role.key}`}>Sign in as {role.title}</Link>
            <details><summary>Demo account</summary><p>Email: <code>{role.email}</code><br/>Password: <code>{role.password}</code></p></details>
          </article>
        ))}</div>
        <p className="role-login-register">New attendee? <Link to="/register">Create a user account</Link></p>
      </div>
    </main>
  );
}

function AuthPage({ mode, setAuth }) {
  const { role: routeRole } = useParams();
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: "", email: "", password: "" });
  const [error, setError] = useState("");
  const role = ["user", "admin", "organizer"].includes((routeRole || "").toLowerCase())
    ? routeRole.toLowerCase()
    : null;
  const submitFixed = async e => {
    e.preventDefault();
    setError("");
    try {
      if (mode === "login" && !role) {
        setError("Choose a sign-in type from the login page.");
        return;
      }
      const endpoint = mode === "login" ? `/auth/login/${role}` : "/auth/register";
      const payload = mode === "login" ? { email: form.email, password: form.password } : form;
      const r = await api.post(endpoint, payload);
      localStorage.setItem("token", r.data.token);
      localStorage.setItem("auth", JSON.stringify(r.data));
      setAuth(r.data);
      navigate(r.data.role === "ADMIN" ? "/admin" : r.data.role === "ORGANIZER" ? "/organizer" : "/");
    } catch (e) {
      setError(e.response?.data?.detail || e.response?.data?.message || "Authentication failed");
    }
  };
  return (
    <main className="auth-page">
      <form className="auth-card" onSubmit={submitFixed}>
        <div className="auth-mark">E</div>
        <p className="eyebrow dark">{mode === "login" ? `${role?.toUpperCase()} SIGN IN` : "JOIN EVENTLY"}</p>
        <h1>{mode === "login" ? `Sign in as ${role || "attendee"}` : "Create your attendee account"}</h1>
        {mode === "register" && <label>Full name<input value={form.name} onChange={e => setForm({...form,name:e.target.value})} required/></label>}
        <label>Email address<input type="email" value={form.email} onChange={e => setForm({...form,email:e.target.value})} required/></label>
        <label>Password<input type="password" minLength={6} value={form.password} onChange={e => setForm({...form,password:e.target.value})} required/></label>
        {error && <p className="error">{error}</p>}
        <button className="btn btn-primary btn-full" type="submit">{mode === "login" ? `Sign In as ${role || "Attendee"}` : "Create Account"}</button>
        <p className="auth-switch">{mode === "login" ? <>Different account type? <Link to="/login">Choose sign-in</Link></> : <>Already have an account? <Link to="/login/user">Sign in</Link></>}</p>
      </form>
    </main>
  );
}

function Bookings() {
  const [bookings, setBookings] = useState([]);
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState("");
  const load = async () => {
    setLoadError("");
    try {
      const response = await api.get("/bookings/my");
      setBookings(response.data);
    } catch (e) {
      setLoadError(e.response?.data?.detail || e.response?.data?.message || "Unable to load bookings. Please sign in again.");
    } finally {
      setLoading(false);
    }
  };
  useEffect(() => { load(); }, []);
  const cancel = async id => {
    try { await api.put(`/bookings/${id}/cancel`); setMessage("Booking cancelled successfully"); await load(); }
    catch (e) { setMessage(e.response?.data?.detail || "Unable to cancel booking"); }
  };
  return (
    <main className="page container">
      <div className="page-title"><p className="eyebrow dark">TICKET HISTORY</p><h1>My bookings</h1></div>
      {message && <p className="notice">{message}</p>}
      <div className="booking-list">
        {loading ? <p>Loading your bookings...</p> : loadError ? <p className="error">{loadError}</p> : bookings.length === 0 ? (
          <div className="empty-state"><Ticket/><h3>No bookings yet</h3><Link className="btn btn-primary" to="/events">Explore events</Link></div>
        ) : bookings.map(b => (
          <article className="booking-row" key={b.id}>
            <div className="booking-icon"><Ticket/></div>
            <div className="booking-main"><h3>{b.event.name}</h3><p><MapPin size={14}/>{b.event.venue}</p><small>Ref: {b.bookingReference}</small></div>
            <div className="booking-meta"><b>{b.ticketQuantity} ticket(s)</b><span>₹{b.totalAmount}</span></div>
            <div><span className={`status ${b.status.toLowerCase()}`}>{b.status}</span><Link className="cancel-btn" to={`/bookings/confirmation/${b.id}`}>Details</Link>{b.status === "CONFIRMED" && <button className="cancel-btn" onClick={() => cancel(b.id)}>Cancel</button>}</div>
          </article>
        ))}
      </div>
    </main>
  );
}

function BookingConfirmation() {
  const { id } = useParams();
  const [booking, setBooking] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api.get(`/bookings/${id}`)
      .then(response => { if (active) setBooking(response.data); })
      .catch(e => {
        if (active) setError(e.response?.data?.detail || e.response?.data?.message || "Unable to load booking details.");
      });
    return () => { active = false; };
  }, [id]);

  return (
    <main className="page container">
      <div className="page-title"><p className="eyebrow dark">BOOKING DETAILS</p><h1>{booking ? "Booking confirmed" : "Booking confirmation"}</h1></div>
      {error ? <p className="error">{error}</p> : !booking ? <p>Loading booking details...</p> : (
        <article className="booking-row confirmation-card">
          <div className="booking-icon"><Ticket/></div>
          <div className="booking-main"><h3>{booking.event.name}</h3><p><MapPin size={14}/>{booking.event.venue}</p><small>Booking reference: {booking.bookingReference}</small></div>
          <div className="booking-meta"><b>{booking.ticketQuantity} ticket(s)</b><span>₹{booking.totalAmount}</span></div>
          <div><span className={`status ${booking.status.toLowerCase()}`}>{booking.status}</span></div>
        </article>
      )}
      <div className="confirmation-actions"><Link className="btn btn-primary" to="/bookings">View my bookings</Link><Link className="btn btn-ghost" to="/events">Explore events</Link></div>
    </main>
  );
}

function UserDashboard() {
  const [bookings, setBookings] = useState([]);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api.get("/bookings/my")
      .then(response => { if (active) setBookings(response.data); })
      .catch(e => {
        if (active) setError(e.response?.data?.detail || e.response?.data?.message || "Unable to load your dashboard.");
      });
    return () => { active = false; };
  }, []);

  const confirmed = bookings.filter(booking => booking.status === "CONFIRMED");
  const upcoming = confirmed.filter(booking => new Date(booking.event.eventDate) > new Date()).length;
  const totalSpent = confirmed.reduce((total, booking) => total + Number(booking.totalAmount), 0);

  return (
    <main className="admin-page container">
      <div className="page-title"><p className="eyebrow dark">YOUR EVENTLY</p><h1>User dashboard</h1></div>
      {error && <p className="error">{error}</p>}
      <div className="stats-grid">
        <Stat icon={<Ticket/>} label="Total bookings" value={bookings.length}/>
        <Stat icon={<CalendarDays/>} label="Upcoming events" value={upcoming}/>
        <Stat icon={<Ticket/>} label="Confirmed bookings" value={confirmed.length}/>
        <Stat icon={<IndianRupee/>} label="Confirmed spend" value={`₹${totalSpent.toFixed(2)}`}/>
      </div>
      <section className="admin-table">
        <div className="admin-section-heading"><h2>Recent bookings</h2><Link className="text-link" to="/bookings">Booking history <ChevronRight size={16}/></Link></div>
        <div className="table-wrap">
          <table><thead><tr><th>Event</th><th>Date</th><th>Tickets</th><th>Status</th></tr></thead>
            <tbody>{bookings.slice(0, 5).map(booking => (
              <tr key={booking.id}>
                <td><Link to={`/bookings/confirmation/${booking.id}`}>{booking.event.name}</Link></td>
                <td>{new Date(booking.event.eventDate).toLocaleString()}</td>
                <td>{booking.ticketQuantity}</td>
                <td><span className={`status ${booking.status.toLowerCase()}`}>{booking.status}</span></td>
              </tr>
            ))}</tbody>
          </table>
          {bookings.length === 0 && !error && <div className="empty-state"><Ticket/><h3>No bookings yet</h3><Link className="btn btn-primary" to="/events">Explore events</Link></div>}
        </div>
      </section>
    </main>
  );
}

function OrganizerDashboard() {
  const [events, setEvents] = useState([]);
  const [categories, setCategories] = useState([]);
  const [editing, setEditing] = useState(null);
  const [message, setMessage] = useState("");
  const [form, setForm] = useState({
    name: "", description: "", venue: "", eventDate: "", capacity: 100,
    ticketPrice: 0, categoryId: "", imageUrl: "", active: true
  });

  const load = async () => {
    try {
      const response = await api.get("/organizer/events");
      setEvents(response.data);
    } catch (e) {
      setMessage(e.response?.data?.detail || e.response?.data?.message || "Unable to load your events.");
    }
  };
  useEffect(() => {
    load();
    api.get("/categories").then(response => setCategories(response.data))
      .catch(e => setMessage(e.response?.data?.detail || "Unable to load event categories."));
  }, []);

  const save = async e => {
    e.preventDefault();
    setMessage("");
    try {
      const payload = { ...form, eventDate: new Date(form.eventDate).toISOString() };
      if (editing) await api.put(`/organizer/events/${editing}`, payload);
      else await api.post("/organizer/events", payload);
      setEditing(null);
      setForm({ name: "", description: "", venue: "", eventDate: "", capacity: 100, ticketPrice: 0, categoryId: "", imageUrl: "", active: true });
      setMessage("Event saved.");
      await load();
    } catch (err) {
      setMessage(err.response?.data?.detail || err.response?.data?.message || "Could not save event.");
    }
  };

  const edit = event => {
    setEditing(event.id);
    setForm({
      name: event.name, description: event.description || "", venue: event.venue || "",
      eventDate: event.eventDate?.slice(0, 16) || "", capacity: event.capacity,
      ticketPrice: event.ticketPrice, categoryId: event.category?.id || "",
      imageUrl: event.imageUrl || "", active: event.active
    });
  };

  const deactivate = async id => {
    if (!window.confirm("Deactivate this event?")) return;
    setMessage("");
    try {
      await api.delete(`/organizer/events/${id}`);
      setMessage("Event deactivated.");
      await load();
    } catch (e) {
      setMessage(e.response?.data?.detail || e.response?.data?.message || "Could not deactivate event.");
    }
  };

  const activeCount = events.filter(event => event.active).length;
  const inventory = events.reduce((sum, event) => sum + event.availableTickets, 0);

  return (
    <main className="admin-page container">
      <div className="page-title"><p className="eyebrow dark">ORGANIZER WORKSPACE</p><h1>Your events</h1><p>Create and manage events owned by your organizer account.</p></div>
      <div className="stats-grid">
        <Stat icon={<CalendarDays/>} label="Your events" value={events.length}/>
        <Stat icon={<CalendarDays/>} label="Active events" value={activeCount}/>
        <Stat icon={<Ticket/>} label="Tickets available" value={inventory}/>
      </div>
      {message && <p className={message.startsWith("Could not") || message.startsWith("Unable") ? "error" : "notice"}>{message}</p>}
      <div className="admin-layout">
        <section className="admin-table">
          <div className="admin-section-heading"><h2>Events you manage</h2><span>{events.length} events</span></div>
          <div className="table-wrap">
            <table><thead><tr><th>Event</th><th>Date</th><th>Tickets</th><th>Status</th><th></th></tr></thead>
              <tbody>{events.map(event => (
                <tr key={event.id}>
                  <td><b>{event.name}</b><small>{event.venue}</small></td>
                  <td>{new Date(event.eventDate).toLocaleDateString()}</td>
                  <td>{event.availableTickets}/{event.capacity}</td>
                  <td><span className={`status ${event.active ? "confirmed" : "cancelled"}`}>{event.active ? "ACTIVE" : "INACTIVE"}</span></td>
                  <td><button className="table-action" onClick={() => edit(event)}>Edit</button>{event.active && <button className="table-action danger" onClick={() => deactivate(event.id)}>Deactivate</button>}</td>
                </tr>
              ))}</tbody>
            </table>
            {events.length === 0 && <div className="empty-state"><CalendarDays/><h3>No events yet</h3><p>Create an event to see it in your organizer workspace.</p></div>}
          </div>
        </section>
        <aside className="event-form-card">
          <h2>{editing ? "Edit your event" : "Create an event"}</h2>
          <form onSubmit={save}>
            <label>Event name<input value={form.name} onChange={e => setForm({...form,name:e.target.value})} required/></label>
            <label>Description<textarea value={form.description} onChange={e => setForm({...form,description:e.target.value})}/></label>
            <label>Venue<input value={form.venue} onChange={e => setForm({...form,venue:e.target.value})} required/></label>
            <label>Date & time<input type="datetime-local" value={form.eventDate} onChange={e => setForm({...form,eventDate:e.target.value})} required/></label>
            <div className="form-row"><label>Capacity<input type="number" min="1" value={form.capacity} onChange={e => setForm({...form,capacity:+e.target.value})} required/></label><label>Price ₹<input type="number" min="0" value={form.ticketPrice} onChange={e => setForm({...form,ticketPrice:+e.target.value})} required/></label></div>
            <label>Category<select value={form.categoryId} onChange={e => setForm({...form,categoryId:+e.target.value})} required disabled={!categories.length}><option value="">Select category</option>{categories.map(category => <option value={category.id} key={category.id}>{category.name}</option>)}</select></label>
            <label>Image URL<input value={form.imageUrl} onChange={e => setForm({...form,imageUrl:e.target.value})} placeholder="https://..."/></label>
            <label className="check-label"><input type="checkbox" checked={form.active} onChange={e => setForm({...form,active:e.target.checked})}/> Active event</label>
            <button className="btn btn-primary btn-full" type="submit"><Plus size={17}/>{editing ? "Update event" : "Create event"}</button>
            {editing && <button className="btn btn-ghost btn-full" type="button" onClick={() => { setEditing(null); setForm({ name: "", description: "", venue: "", eventDate: "", capacity: 100, ticketPrice: 0, categoryId: "", imageUrl: "", active: true }); }}>Cancel edit</button>}
          </form>
        </aside>
      </div>
    </main>
  );
}

function Admin() {
  const [stats, setStats] = useState({});
  const [statsLoaded, setStatsLoaded] = useState(false);
  const [statsError, setStatsError] = useState("");
  const [events, setEvents] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [contactMessages, setContactMessages] = useState([]);
  const [bookingMessage, setBookingMessage] = useState(null);
  const [cancellingBookingId, setCancellingBookingId] = useState(null);
  const [users, setUsers] = useState([]);
  const [categories, setCategories] = useState([]);
  const [categoryName, setCategoryName] = useState("");
  const [editingCategoryId, setEditingCategoryId] = useState(null);
  const [categoryMessage, setCategoryMessage] = useState("");
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState({
    name: "", description: "", venue: "", eventDate: "", capacity: 100,
    ticketPrice: 0, categoryId: 1, imageUrl: "", active: true
  });

  const load = () => {
    setStatsError("");
    api.get("/admin/dashboard")
      .then(r => setStats(r.data))
      .catch(e => setStatsError(e.response?.data?.detail || e.response?.data?.message || "Unable to load dashboard statistics."))
      .finally(() => setStatsLoaded(true));
    api.get("/admin/events").then(r => setEvents(r.data)).catch(() => {});
    api.get("/admin/bookings").then(r => setBookings(r.data)).catch(() => {});
    api.get("/admin/contact-messages").then(r => setContactMessages(r.data)).catch(() => {});
    api.get("/admin/users").then(r => setUsers(r.data)).catch(() => {});
    api.get("/categories").then(r => setCategories(r.data)).catch(() => {});
  };
  useEffect(load, []);

  const cancelBooking = async (id, reference) => {
    if (!window.confirm(`Cancel booking ${reference}? Its tickets will return to event availability.`)) return;
    setBookingMessage(null);
    setCancellingBookingId(id);
    try {
      await api.put(`/bookings/${id}/cancel`);
      setBookingMessage({ text: `Booking ${reference} cancelled; ticket availability restored.`, error: false });
      load();
    } catch (err) {
      setBookingMessage({
        text: err.response?.data?.detail || err.response?.data?.message || "Could not cancel booking.",
        error: true
      });
    } finally {
      setCancellingBookingId(null);
    }
  };

  const saveCategory = async e => {
    e.preventDefault();
    setCategoryMessage("");
    try {
      if (editingCategoryId) await api.put(`/admin/categories/${editingCategoryId}`, { name: categoryName });
      else await api.post("/admin/categories", { name: categoryName });
      setCategoryName("");
      setEditingCategoryId(null);
      setCategoryMessage("Category saved.");
      load();
    } catch (err) {
      setCategoryMessage(err.response?.data?.detail || err.response?.data?.message || "Could not save category.");
    }
  };

  const deleteCategory = async id => {
    if (!window.confirm("Delete this category? Categories used by events cannot be deleted.")) return;
    setCategoryMessage("");
    try {
      await api.delete(`/admin/categories/${id}`);
      setCategoryMessage("Category deleted.");
      load();
    } catch (err) {
      setCategoryMessage(err.response?.data?.detail || err.response?.data?.message || "Could not delete category.");
    }
  };

  const save = async e => {
    e.preventDefault();
    const payload = { ...form, eventDate: new Date(form.eventDate).toISOString() };
    try {
      if (editing) await api.put(`/admin/events/${editing}`, payload);
      else await api.post("/admin/events", payload);
      setEditing(null);
      setForm({ name: "", description: "", venue: "", eventDate: "", capacity: 100, ticketPrice: 0, categoryId: 1, imageUrl: "", active: true });
      load();
    } catch (err) { alert(err.response?.data?.detail || "Could not save event"); }
  };

  const edit = event => {
    setEditing(event.id);
    setForm({
      name: event.name, description: event.description || "", venue: event.venue || "",
      eventDate: event.eventDate?.slice(0,16) || "", capacity: event.capacity,
      ticketPrice: event.ticketPrice, categoryId: event.category?.id || 1,
      imageUrl: event.imageUrl || "", active: event.active
    });
  };

  const remove = async event => {
    if (!window.confirm(`Delete "${event.name}" from public listings? Booking history will be preserved.`)) return;
    try {
      await api.delete(`/admin/events/${event.id}`);
      load();
    } catch (err) {
      alert(err.response?.data?.detail || err.response?.data?.message || "Could not delete event.");
    }
  };

  return (
    <main className="admin-page container">
      <div className="page-title"><p className="eyebrow dark">CONTROL CENTER</p><h1>Admin dashboard</h1></div>
      {statsError && <p className="error" role="alert">{statsError}</p>}
      <div className="stats-grid">
        <Stat icon={<Users/>} label="Registered users" value={statsLoaded ? stats.totalUsers ?? 0 : "…"}/>
        <Stat icon={<CalendarDays/>} label="Total events" value={statsLoaded ? stats.totalEvents ?? 0 : "…"}/>
        <Stat icon={<Ticket/>} label="Total bookings" value={statsLoaded ? stats.totalBookings ?? 0 : "…"}/>
        <Stat icon={<IndianRupee/>} label="Confirmed" value={statsLoaded ? stats.confirmedBookings ?? 0 : "…"}/>
        <Stat icon={<Ticket/>} label="Cancelled" value={statsLoaded ? stats.cancelledBookings ?? 0 : "…"}/>
        <Stat icon={<CalendarDays/>} label="Upcoming events" value={statsLoaded ? stats.upcomingEvents ?? 0 : "…"}/>
      </div>
      <div className="admin-layout">
        <section className="admin-table">
          <div className="admin-section-heading"><h2>Event management</h2><span>{events.length} events</span></div>
          <div className="table-wrap">
            <table>
              <thead><tr><th>Event</th><th>Date</th><th>Tickets</th><th>Status</th><th></th></tr></thead>
              <tbody>{events.map(e => (
                <tr key={e.id}><td><b>{e.name}</b><small>{e.venue}</small></td><td>{new Date(e.eventDate).toLocaleDateString()}</td><td>{e.availableTickets}/{e.capacity}</td><td><span className={`status ${e.active ? "confirmed" : "cancelled"}`}>{e.active ? "ACTIVE" : "INACTIVE"}</span></td><td><button className="table-action" onClick={() => edit(e)}>Edit</button>{e.active && <button className="table-action danger" onClick={() => remove(e)}>Delete</button>}</td></tr>
              ))}</tbody>
            </table>
          </div>
        </section>
        <aside className="event-form-card">
          <h2>{editing ? "Edit event" : "Add new event"}</h2>
          <form onSubmit={save}>
            <label>Event name<input value={form.name} onChange={e => setForm({...form,name:e.target.value})} required/></label>
            <label>Description<textarea value={form.description} onChange={e => setForm({...form,description:e.target.value})}/></label>
            <label>Venue<input value={form.venue} onChange={e => setForm({...form,venue:e.target.value})} required/></label>
            <label>Date & time<input type="datetime-local" value={form.eventDate} onChange={e => setForm({...form,eventDate:e.target.value})} required/></label>
            <div className="form-row"><label>Capacity<input type="number" min="1" value={form.capacity} onChange={e => setForm({...form,capacity:+e.target.value})} required/></label><label>Price ₹<input type="number" min="0" value={form.ticketPrice} onChange={e => setForm({...form,ticketPrice:+e.target.value})} required/></label></div>
            <label>Category<select value={form.categoryId} onChange={e => setForm({...form,categoryId:+e.target.value})} required disabled={categories.length === 0}><option value="">Select category</option>{categories.map(category => <option value={category.id} key={category.id}>{category.name}</option>)}</select></label>
            <label>Image URL<input value={form.imageUrl} onChange={e => setForm({...form,imageUrl:e.target.value})} placeholder="https://..."/></label>
            <label className="check-label"><input type="checkbox" checked={form.active} onChange={e => setForm({...form,active:e.target.checked})}/> Active event</label>
            <button className="btn btn-primary btn-full" type="submit"><Plus size={17}/>{editing ? "Update event" : "Create event"}</button>
          </form>
        </aside>
      </div>
      <section className="admin-table bookings-table">
        <div className="admin-section-heading"><h2>Booking management</h2><span>{bookings.length} records</span></div>
        {bookingMessage && <p className={bookingMessage.error ? "error" : "notice"}>{bookingMessage.text}</p>}
        <div className="table-wrap"><table><thead><tr><th>Reference</th><th>Guest</th><th>Event</th><th>Tickets</th><th>Status</th><th>Action</th></tr></thead><tbody>{bookings.map(b => <tr key={b.id}><td>{b.bookingReference}</td><td>{b.user?.name}</td><td>{b.event?.name}</td><td>{b.ticketQuantity}</td><td><span className={`status ${b.status.toLowerCase()}`}>{b.status}</span></td><td>{b.status === "CONFIRMED" && <button className="table-action danger" disabled={cancellingBookingId === b.id} onClick={() => cancelBooking(b.id, b.bookingReference)}>{cancellingBookingId === b.id ? "Cancelling…" : "Cancel booking"}</button>}</td></tr>)}</tbody></table></div>
      </section>
      <section className="admin-table bookings-table">
        <div className="admin-section-heading"><h2>Contact messages</h2><span>{contactMessages.length} messages</span></div>
        <div className="table-wrap"><table><thead><tr><th>Received</th><th>Name</th><th>Email</th><th>Topic</th><th>Message</th></tr></thead><tbody>{contactMessages.map(message => <tr key={message.id}><td>{new Date(message.submittedAt).toLocaleString()}</td><td>{message.name}</td><td><a href={`mailto:${message.email}`}>{message.email}</a></td><td>{message.topic}</td><td className="contact-message-cell">{message.message}</td></tr>)}</tbody></table>{contactMessages.length === 0 && <p className="empty-state">No contact messages yet.</p>}</div>
      </section>
      <section className="admin-table bookings-table">
        <div className="admin-section-heading"><h2>Event booking statistics</h2><span>{stats.eventBookingStats?.length || 0} events</span></div>
        <div className="table-wrap"><table><thead><tr><th>Event</th><th>Confirmed bookings</th><th>Cancelled bookings</th></tr></thead><tbody>{(stats.eventBookingStats || []).map(event => <tr key={event.eventId}><td>{event.eventName}</td><td>{event.confirmedBookings}</td><td>{event.cancelledBookings}</td></tr>)}</tbody></table></div>
      </section>
      <section className="admin-layout admin-management">
        <div className="admin-table">
          <div className="admin-section-heading"><h2>Registered users</h2><span>{users.length} accounts</span></div>
          <div className="table-wrap"><table><thead><tr><th>Name</th><th>Email</th><th>Role</th></tr></thead><tbody>{users.map(user => <tr key={user.id}><td>{user.name}</td><td>{user.email}</td><td>{user.role}</td></tr>)}</tbody></table></div>
        </div>
        <aside className="event-form-card">
          <h2>Manage categories</h2>
          <form onSubmit={saveCategory}>
            <label>Category name<input value={categoryName} onChange={e => setCategoryName(e.target.value)} maxLength="100" required/></label>
            {categoryMessage && <p className={categoryMessage.includes("Could not") || categoryMessage.includes("cannot") ? "error" : "notice"}>{categoryMessage}</p>}
            <button className="btn btn-primary btn-full" type="submit">{editingCategoryId ? "Update category" : "Add category"}</button>
            {editingCategoryId && <button className="btn btn-ghost btn-full" type="button" onClick={() => { setEditingCategoryId(null); setCategoryName(""); }}>Cancel edit</button>}
          </form>
          <ul className="category-list">{categories.map(category => (
            <li key={category.id}><span>{category.name}</span><button className="table-action" onClick={() => { setEditingCategoryId(category.id); setCategoryName(category.name); }}>Edit</button><button className="table-action danger" onClick={() => deleteCategory(category.id)}>Delete</button></li>
          ))}</ul>
        </aside>
      </section>
    </main>
  );
}

function Stat({ icon, label, value }) {
  return <div className="stat-card"><div className="stat-icon">{icon}</div><div><strong>{value}</strong><span>{label}</span></div></div>;
}

function AboutPage() {
  return (
    <main className="about-page">
      <section className="about-hero">
        <div className="container about-hero-inner">
          <div className="about-hero-copy">
            <p className="eyebrow dark">ABOUT EVENTLY</p>
            <h1>Make room for the moments that stay with you.</h1>
            <p>Evently helps you discover local experiences, understand your ticket options, and keep your plans organized in one place.</p>
            <Link className="btn btn-primary btn-large" to="/events">Find your next event <ChevronRight size={18}/></Link>
          </div>
          <div className="about-visual" aria-hidden="true">
            <div className="about-orbit about-orbit-one"></div>
            <div className="about-orbit about-orbit-two"></div>
            <div className="about-ticket">
              <span className="about-ticket-icon"><CalendarDays size={22}/></span>
              <div><small>MAKE A PLAN</small><strong>Something to look forward to</strong></div>
              <Ticket size={22}/>
            </div>
            <span className="about-floating-card about-floating-top"><MapPin size={16}/> Find your place</span>
            <span className="about-floating-card about-floating-bottom"><Users size={16}/> Share the experience</span>
          </div>
        </div>
      </section>
      <section className="container about-mission">
        <div>
          <p className="eyebrow dark">WHY WE BUILT EVENTLY</p>
          <h2>Less searching. More showing up.</h2>
        </div>
        <p>Great experiences bring people together. We designed Evently to make the practical parts—finding an event, checking availability, and keeping booking details—feel straightforward, so you can focus on the day itself.</p>
      </section>
      <section className="container about-pillars">
        <article className="about-pillar">
          <span className="pillar-icon"><Search size={21}/></span>
          <h3>Discover with ease</h3>
          <p>Browse events and narrow your search by category or date.</p>
        </article>
        <article className="about-pillar">
          <span className="pillar-icon"><Ticket size={21}/></span>
          <h3>Know your booking</h3>
          <p>See ticket availability, quantity, total, and booking status together.</p>
        </article>
        <article className="about-pillar">
          <span className="pillar-icon"><Users size={21}/></span>
          <h3>Made for both sides</h3>
          <p>Attendees can manage bookings, while organizers manage their own events.</p>
        </article>
      </section>
      <section className="container about-bottom-cta">
        <div><p className="eyebrow">YOUR NEXT PLAN STARTS HERE</p><h2>See what’s happening around you.</h2></div>
        <Link className="btn btn-primary btn-large" to="/events">Explore events <ChevronRight size={18}/></Link>
      </section>
    </main>
  );
}

function ContactPage() {
  const [formNotice, setFormNotice] = useState("");
  const [formError, setFormError] = useState(false);
  const [sending, setSending] = useState(false);

  const submitMessage = async event => {
    event.preventDefault();
    setFormNotice("");
    setFormError(false);
    setSending(true);
    const formElement = event.currentTarget;
    const fields = Object.fromEntries(new FormData(formElement));
    try {
      const response = await api.post("/contact", fields);
      setFormNotice(response.data.message);
      formElement.reset();
    } catch (error) {
      setFormError(true);
      setFormNotice(error.response?.data?.detail || error.response?.data?.message || "Could not save your message. Please try again.");
    } finally {
      setSending(false);
    }
  };

  return (
    <main className="contact-page">
      <section className="contact-hero">
        <div className="container contact-hero-inner">
          <p className="eyebrow">WE’RE HERE TO HELP</p>
          <h1>Let’s make your next event easier.</h1>
          <p>Questions about a booking or managing an event? Start with the guide that fits what you need.</p>
        </div>
      </section>
      <section className="container contact-content">
        <div className="contact-guides">
          <p className="eyebrow dark">QUICK HELP</p>
          <h2>How can we help?</h2>
          <Link className="contact-guide-card" to="/bookings">
            <span className="contact-guide-icon"><Ticket size={20}/></span>
            <span><strong>Attendee bookings</strong><small>Review your booking details or check cancellation eligibility.</small></span>
            <ChevronRight size={18}/>
          </Link>
          <Link className="contact-guide-card" to="/events">
            <span className="contact-guide-icon"><Search size={20}/></span>
            <span><strong>Finding an event</strong><small>Browse events and filter by category or date.</small></span>
            <ChevronRight size={18}/>
          </Link>
          <Link className="contact-guide-card" to="/login/organizer">
            <span className="contact-guide-icon"><Users size={20}/></span>
            <span><strong>Organizer workspace</strong><small>Sign in to create and manage your events.</small></span>
            <ChevronRight size={18}/>
          </Link>
          <div className="contact-note">
            <strong>Need to cancel a booking?</strong>
            <p>Sign in as an attendee and open My Bookings. Past-event bookings and already-cancelled bookings can’t be cancelled again.</p>
          </div>
        </div>
        <form className="contact-card" onSubmit={submitMessage}>
          <p className="eyebrow dark">SEND A NOTE</p>
          <h2>Tell us what you need</h2>
          <p className="contact-form-intro">Share a few details and we’ll help you find the right next step.</p>
          <label htmlFor="contact-name">Your name<input id="contact-name" name="name" autoComplete="name" required/></label>
          <label htmlFor="contact-email">Email address<input id="contact-email" name="email" type="email" autoComplete="email" required/></label>
          <label htmlFor="contact-topic">Topic
            <select id="contact-topic" name="topic" defaultValue="booking">
              <option value="booking">A booking</option>
              <option value="event">Finding an event</option>
              <option value="organizer">Organizer support</option>
              <option value="other">Something else</option>
            </select>
          </label>
          <label htmlFor="contact-message">Message<textarea id="contact-message" name="message" rows="4" required/></label>
          <p className="contact-demo-note">Messages are saved for administrators to review. This form does not send email.</p>
          <button className="btn btn-primary" type="submit" disabled={sending}>{sending ? "Sending…" : "Send message"}</button>
          {formNotice && <p className={formError ? "error contact-form-notice" : "contact-form-notice"} role={formError ? "alert" : "status"}>{formNotice}</p>}
        </form>
      </section>
    </main>
  );
}

function Footer() {
  return (
    <footer className="site-footer">
      <div className="container footer-cta">
        <div>
          <p className="eyebrow">YOUR NEXT PLAN STARTS HERE</p>
          <h2>Find a moment worth showing up for.</h2>
          <p>Explore events, choose your tickets, and keep your plans together.</p>
        </div>
        <Link className="btn btn-primary btn-large" to="/events">Explore events <ChevronRight size={18}/></Link>
      </div>
      <div className="container footer-main">
        <div className="footer-brand-column">
          <Link className="brand" to="/">Event<span>ly</span></Link>
          <p>Discover experiences worth remembering. Your next great story could start with a ticket.</p>
        </div>
        <nav className="footer-link-group" aria-label="Explore">
          <h3>Explore</h3>
          <Link to="/events">All events</Link>
          <Link to="/about">About Evently</Link>
          <Link to="/contact">Contact & help</Link>
        </nav>
        <nav className="footer-link-group" aria-label="Your account">
          <h3>Your account</h3>
          <Link to="/login/user">Attendee sign in</Link>
          <Link to="/register">Create account</Link>
          <Link to="/bookings">My bookings</Link>
        </nav>
        <nav className="footer-link-group" aria-label="Event teams">
          <h3>Event teams</h3>
          <Link to="/login/organizer">Organizer sign in</Link>
          <Link to="/login/admin">Admin sign in</Link>
          <Link to="/contact">Get in touch</Link>
        </nav>
      </div>
      <div className="container footer-bottom">
        <p>© {new Date().getFullYear()} Evently. All rights reserved.</p>
        <Link to="/">Made for moments that bring us together.</Link>
      </div>
    </footer>
  );
}

export default App;
