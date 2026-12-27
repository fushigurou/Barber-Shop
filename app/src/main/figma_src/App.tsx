import { useEffect, useRef, useState, type ReactNode } from "react";
import {
  conflictFor,
  dateLabel,
  endTime,
  phoneLabel,
  sampleDate,
  seed,
  services,
  type Booking,
  type Role,
  type Status,
} from "./booking";

function Icon({ name, size = 24 }: { name: string; size?: number }) {
  return (
    <span aria-hidden="true" className="ms" style={{ fontSize: size }}>
      {name}
    </span>
  );
}
function Button({
  children,
  onClick,
  disabled,
  variant = "filled",
  icon,
  type = "button",
}: {
  children: ReactNode;
  onClick?: () => void;
  disabled?: boolean;
  variant?: "filled" | "outlined" | "text" | "danger";
  icon?: string;
  type?: "submit" | "button";
}) {
  return (
    <button
      type={type}
      data-layer={`Button/${variant}/${disabled ? "Disabled" : "Default"}`}
      className={`btn ${variant}`}
      onClick={onClick}
      disabled={disabled}
    >
      {icon && <Icon name={icon} size={20} />}
      {children}
    </button>
  );
}
function IconButton({
  name,
  label,
  onClick,
}: {
  name: string;
  label: string;
  onClick: () => void;
}) {
  return (
    <button type="button" className="icon-btn" aria-label={label} onClick={onClick}>
      <Icon name={name} />
    </button>
  );
}
function Brand({ large = false }: { large?: boolean }) {
  return (
    <div className={`brand ${large ? "large" : ""}`}>
      <div className="brand-mark">
        <Icon name="content_cut" size={large ? 48 : 24} />
        <svg width={large ? 53 : 28} height="14" viewBox="0 0 53 14" fill="none" aria-hidden="true">
          <path
            d="M2 2H51M4 2V12M10 2V12M16 2V12M22 2V12M28 2V12M34 2V12M40 2V12M46 2V12"
            stroke="currentColor"
            strokeWidth="2.5"
            strokeLinecap="round"
          />
        </svg>
      </div>
      {!large && (
        <span>
          Barber<span className="gold">Book</span>
          <small>GOOD HAIR. BETTER DAYS.</small>
        </span>
      )}
    </div>
  );
}
function PhoneField({
  value,
  onChange,
  error,
}: {
  value: string;
  onChange: (v: string) => void;
  error?: string;
}) {
  return (
    <div>
      <label className={`field ${error ? "invalid" : ""}`}>
        <Icon name="call" size={21} />
        <span className="prefix">+216</span>
        <span className="field-body">
          <span>Phone number</span>
          <input
            type="tel"
            inputMode="numeric"
            autoComplete="tel-national"
            placeholder="20 123 456"
            value={value}
            onChange={(e) => onChange(e.target.value.replace(/\D/g, "").slice(0, 8))}
          />
        </span>
      </label>
      {error && (
        <p className="field-error" role="alert">
          {error}
        </p>
      )}
    </div>
  );
}
function TextField({
  label,
  value,
  onChange,
  icon,
  password,
}: {
  label: string;
  value: string;
  onChange: (v: string) => void;
  icon: string;
  password?: boolean;
}) {
  const [show, setShow] = useState(false);
  return (
    <label className="field">
      <Icon name={icon} size={21} />
      <span className="field-body">
        <span>{label}</span>
        <input
          required
          autoComplete={password ? "current-password" : "name"}
          type={password && !show ? "password" : "text"}
          placeholder={label}
          value={value}
          onChange={(e) => onChange(e.target.value)}
        />
      </span>
      {password && (
        <IconButton
          name={show ? "visibility_off" : "visibility"}
          label={show ? "Hide password" : "Show password"}
          onClick={() => setShow(!show)}
        />
      )}
    </label>
  );
}
const statusIcons: Record<Status, string> = {
  Pending: "schedule",
  Accepted: "event_available",
  Done: "check_circle",
  Cancelled: "cancel",
};
function StatusChip({ status }: { status: Status }) {
  return (
    <span data-layer={`StatusChip/${status}`} className={`status ${status.toLowerCase()}`}>
      <Icon name={statusIcons[status]} size={14} />
      {status}
    </span>
  );
}
function Modal({
  title,
  children,
  onClose,
  icon,
}: {
  title: string;
  children: ReactNode;
  onClose: () => void;
  icon?: string;
}) {
  const ref = useRef<HTMLDialogElement>(null);
  useEffect(() => {
    const d = ref.current;
    d?.showModal();
    return () => d?.close();
  }, []);
  return (
    <dialog
      ref={ref}
      className="modal"
      aria-label={title}
      onCancel={(e) => {
        e.preventDefault();
        onClose();
      }}
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className="modal-body">
        {icon && (
          <div className="dialog-icon">
            <Icon name={icon} size={30} />
          </div>
        )}
        <h2>{title}</h2>
        {children}
      </div>
    </dialog>
  );
}
function PickerField({
  kind,
  value,
  onChange,
}: {
  kind: "date" | "time";
  value: string;
  onChange: (v: string) => void;
}) {
  const [open, setOpen] = useState(false);
  const [draft, setDraft] = useState(value || (kind === "date" ? sampleDate : "09:00"));
  const [month, setMonth] = useState(() => (value || sampleDate).slice(0, 7));
  const [year, mon] = month.split("-").map(Number);
  const days = new Date(year, mon, 0).getDate(),
    offset = new Date(year, mon - 1, 1).getDay();
  const [period, setPeriod] = useState(Number((value || "09:00").slice(0, 2)) >= 12 ? "PM" : "AM");
  const [hour, setHour] = useState(String(Number((value || "09:00").slice(0, 2)) % 12 || 12));
  const [minute, setMinute] = useState((value || "09:00").slice(3));
  const validTime =
    /^\d{1,2}$/.test(hour) &&
    Number(hour) >= 1 &&
    Number(hour) <= 12 &&
    /^\d{1,2}$/.test(minute) &&
    Number(minute) <= 59;
  const changeMonth = (by: number) => {
    const d = new Date(year, mon - 1 + by, 1);
    setMonth(`${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}`);
  };
  return (
    <>
      <button
        type="button"
        className="field picker-field"
        onClick={() => {
          setDraft(value || (kind === "date" ? sampleDate : "09:00"));
          setOpen(true);
        }}
      >
        <Icon name={kind === "date" ? "calendar_month" : "schedule"} size={21} />
        <span className="field-body">
          <span>{kind === "date" ? "Date" : "Time"}</span>
          <strong className={!value ? "muted" : ""}>
            {kind === "date" ? dateLabel(value) : value || "Select time"}
          </strong>
        </span>
        <Icon name="expand_more" size={18} />
      </button>
      {open && (
        <Modal
          title={kind === "date" ? "Select date" : "Enter time"}
          onClose={() => setOpen(false)}
        >
          {kind === "date" ? (
            <>
              <p className="calendar-head">{dateLabel(draft)}</p>
              <div className="month-row">
                <strong>
                  {new Date(year, mon - 1).toLocaleDateString("en", {
                    month: "long",
                    year: "numeric",
                  })}
                </strong>
                <div>
                  <IconButton
                    name="chevron_left"
                    label="Previous month"
                    onClick={() => changeMonth(-1)}
                  />
                  <IconButton
                    name="chevron_right"
                    label="Next month"
                    onClick={() => changeMonth(1)}
                  />
                </div>
              </div>
              <div className="calendar">
                {["S", "M", "T", "W", "T", "F", "S"].map((d, i) => (
                  <span className="weekday" key={i}>
                    {d}
                  </span>
                ))}
                {Array.from({ length: offset }, (_, i) => (
                  <span key={`s${i}`} />
                ))}
                {Array.from({ length: days }, (_, i) => {
                  const day = `${month}-${String(i + 1).padStart(2, "0")}`;
                  return (
                    <button
                      type="button"
                      aria-label={dateLabel(day)}
                      aria-pressed={draft === day}
                      key={day}
                      className={draft === day ? "selected" : ""}
                      onClick={() => setDraft(day)}
                    >
                      {i + 1}
                    </button>
                  );
                })}
              </div>
              <label className="manual-date">
                Or enter a date
                <input
                  aria-label="Enter date"
                  type="date"
                  value={draft}
                  onChange={(e) => setDraft(e.target.value)}
                />
              </label>
            </>
          ) : (
            <div className="time-entry">
              <label>
                <input
                  aria-label="Hour"
                  inputMode="numeric"
                  maxLength={2}
                  value={hour}
                  onChange={(e) => setHour(e.target.value.replace(/\D/g, ""))}
                />
                <span>Hour</span>
              </label>
              <b>:</b>
              <label>
                <input
                  aria-label="Minute"
                  inputMode="numeric"
                  maxLength={2}
                  value={minute}
                  onChange={(e) => setMinute(e.target.value.replace(/\D/g, ""))}
                />
                <span>Minute</span>
              </label>
              <div className="period">
                {["AM", "PM"].map((p) => (
                  <button
                    key={p}
                    aria-pressed={period === p}
                    className={period === p ? "selected" : ""}
                    onClick={() => setPeriod(p)}
                  >
                    {p}
                  </button>
                ))}
              </div>
              {!validTime && (
                <p className="field-error">Enter an hour from 1–12 and minutes from 00–59.</p>
              )}
            </div>
          )}
          <div className="dialog-actions">
            <Button variant="text" onClick={() => setOpen(false)}>
              Cancel
            </Button>
            <Button
              disabled={kind === "time" ? !validTime : !draft}
              onClick={() => {
                onChange(
                  kind === "date"
                    ? draft
                    : `${String((Number(hour) % 12) + (period === "PM" ? 12 : 0)).padStart(2, "0")}:${minute.padStart(2, "0")}`,
                );
                setOpen(false);
              }}
            >
              OK
            </Button>
          </div>
        </Modal>
      )}
    </>
  );
}
function Summary({ service }: { service: number | null }) {
  const s = service === null ? null : services[service];
  return (
    <div className="summary">
      {[
        ["Price", s ? `${s.price} TND` : "—", "payments"],
        ["Duration", s ? `${s.duration} min` : "—", "timer"],
      ].map(([label, value, icon]) => (
        <div key={label}>
          <span className="summary-label">
            <Icon name={icon} size={17} />
            {label}
            <span className="auto">
              <Icon name="lock" size={10} />
              Auto
            </span>
          </span>
          <strong>{value}</strong>
        </div>
      ))}
    </div>
  );
}
function Empty({ status, client }: { status: string; client?: boolean }) {
  return (
    <div className="empty">
      <div className="empty-art">
        <Icon name="event_available" size={64} />
        <span>
          <Icon name="content_cut" size={22} />
        </span>
      </div>
      <h2>{client ? "No requests yet" : `No ${status.toLowerCase()} requests`}</h2>
      <p>
        {client ? "Book your first service." : "You’re all caught up. Requests will appear here."}
      </p>
    </div>
  );
}
function RequestCard({
  booking: b,
  role,
  conflict,
  onModify,
  onAccept,
  onDone,
  onCancel,
}: {
  booking: Booking;
  role: Role;
  conflict?: Booking;
  onModify: () => void;
  onAccept: () => void;
  onDone: () => void;
  onCancel: () => void;
}) {
  const s = services[b.service],
    barber = role === "BARBER";
  return (
    <article
      data-layer={`RequestCard/${barber ? "Barber" : "Client"}/${b.status}${conflict ? "/Conflict" : ""}`}
      className={`request-card ${conflict ? "has-conflict" : ""}`}
    >
      <div className="card-top">
        <div className={`avatar ${!barber ? "service-avatar" : ""}`}>
          {barber ? (
            b.client
              .split(" ")
              .slice(0, 2)
              .map((w) => w[0])
              .join("")
          ) : (
            <Icon name={s.icon} />
          )}
        </div>
        <div className="card-name">
          <h3>{barber ? b.client : s.name}</h3>
          {barber ? (
            <a className="phone-link" href={`tel:+216${b.phone}`}>
              <Icon name="call" size={13} />
              {phoneLabel(b.phone)}
            </a>
          ) : (
            <p>BarberBook · Studio 01</p>
          )}
        </div>
        <StatusChip status={b.status} />
      </div>
      {barber && (
        <div className="service-line">
          <Icon name={s.icon} size={17} />
          <span>{s.name}</span>
        </div>
      )}
      <div className="booking-date">
        <Icon name="calendar_month" size={17} />
        <span>{dateLabel(b.date)}</span>
        <span className="dot">·</span>
        <strong>{b.time}</strong>
      </div>
      <div className="card-meta">
        <span>
          <strong>{s.price}</strong> TND
        </span>
        <span>
          <Icon name="timer" size={15} />
          {s.duration} min
        </span>
        {b.status === "Done" && (
          <span className="completed">
            <Icon name="check_circle" size={15} />
            Completed {dateLabel(b.completed || b.date).replace(/^\w+,? /, "")}
          </span>
        )}
      </div>
      {b.oldTime && b.status === "Accepted" && (
        <div className="change-banner">
          <Icon name="update" size={17} />
          <div>
            <strong>Time changed by the barber</strong>
            <p>
              <del>
                {dateLabel(b.oldDate || b.date)} · {b.oldTime}
              </del>
              <span>
                {dateLabel(b.date)} · {b.time}
              </span>
            </p>
          </div>
        </div>
      )}
      {conflict && (
        <div className="conflict-banner">
          <Icon name="error" size={18} />
          <span>
            Conflicts with accepted appointment:
            <br />
            <strong>
              {conflict.client.split(" ")[0]}, {conflict.time} – {endTime(conflict)}
            </strong>
          </span>
        </div>
      )}
      {barber && b.status === "Pending" && (
        <div className={`card-actions ${conflict ? "suggest-modify" : ""}`}>
          <Button variant="outlined" icon="edit_calendar" onClick={onModify}>
            Modify
          </Button>
          <Button icon="check" disabled={!!conflict} onClick={onAccept}>
            Accept
          </Button>
        </div>
      )}
      {barber && b.status === "Accepted" && (
        <div className="card-actions">
          <Button variant="outlined" icon="task_alt" onClick={onDone}>
            Mark as done
          </Button>
          <Button variant="danger" icon="cancel" onClick={onCancel}>
            Cancelled
          </Button>
        </div>
      )}
    </article>
  );
}
function Auth({
  register,
  onBack,
  onLogin,
  onRegister,
  onCreate,
}: {
  register: boolean;
  onBack: () => void;
  onLogin: (phone: string, password: string) => boolean;
  onRegister: () => void;
  onCreate: (name: string, phone: string, password: string) => string | null;
}) {
  const [phone, setPhone] = useState(""),
    [password, setPassword] = useState(""),
    [name, setName] = useState(""),
    [confirm, setConfirm] = useState(""),
    [error, setError] = useState("");
  const submit = () => {
    if (register) {
      if (!name.trim()) return setError("Enter your full name");
      if (phone.length !== 8) return setError("Enter a valid 8-digit number");
      if (password.length < 6) return setError("Use at least 6 characters for your password");
      if (password !== confirm) return setError("Passwords do not match");
      setError(onCreate(name, phone, password) || "");
    } else if (!onLogin(phone, password)) setError("Incorrect phone number or password");
  };
  return (
    <div className="auth-page">
      <div className={`auth-banner ${register ? "compact" : ""}`}>
        {register && (
          <div className="auth-back">
            <IconButton name="arrow_back" label="Back to login" onClick={onBack} />
          </div>
        )}
        <Brand />
        <div className="barber-pole" aria-hidden="true">
          <div />
        </div>
        <div className="banner-lines" />
      </div>
      <div className="auth-content">
        <span className="eyebrow">
          {register ? "YOUR NEXT FRESH START" : "YOUR CHAIR IS WAITING"}
        </span>
        <h1>{register ? "Join the good side." : "Welcome back."}</h1>
        <p className="page-description">
          {register
            ? "Create a client account. Your next fresh cut is a few taps away."
            : "A fresh look starts with a little planning."}
        </p>
        <form
          onSubmit={(e) => {
            e.preventDefault();
            submit();
          }}
          className="auth-form"
        >
          {register && (
            <TextField label="Full name" icon="person" value={name} onChange={setName} />
          )}
          <PhoneField
            value={phone}
            onChange={setPhone}
            error={
              register && (error.includes("number") || error.includes("registered"))
                ? error
                : undefined
            }
          />
          <TextField
            label="Password"
            icon="lock"
            password
            value={password}
            onChange={setPassword}
          />
          {register && (
            <TextField
              label="Confirm password"
              icon="lock_reset"
              password
              value={confirm}
              onChange={setConfirm}
            />
          )}
          {error && !(register && (error.includes("number") || error.includes("registered"))) && (
            <p role="alert" className="field-error">
              {error}
            </p>
          )}
          <Button type="submit" icon="arrow_forward">
            {register ? "Register" : "Login"}
          </Button>
        </form>
        <div className="auth-link">
          {register ? (
            <p>
              Already have an account? <button onClick={onBack}>Login</button>
            </p>
          ) : (
            <Button variant="text" onClick={onRegister}>
              Create a client account
            </Button>
          )}
        </div>
        {!register && (
          <div className="demo-panel">
            <span className="eyebrow">EXPLORE THE PROTOTYPE</span>
            <p>Use a sample account to try either experience.</p>
            <div>
              {[
                ["Client", "20123456"],
                ["Barber", "98111222"],
              ].map(([label, number]) => (
                <button
                  key={label}
                  onClick={() => {
                    setPhone(number);
                    setPassword("barber123");
                    setError("");
                  }}
                >
                  <Icon name={label === "Client" ? "person" : "content_cut"} size={18} />
                  {label}
                  <span>{phoneLabel(number)}</span>
                  <Icon name="north_east" size={16} />
                </button>
              ))}
            </div>
            <small>Password: barber123 · Demo only, resets on refresh</small>
          </div>
        )}
      </div>
    </div>
  );
}
function Modify({
  booking,
  bookings,
  onClose,
  onSave,
}: {
  booking: Booking;
  bookings: Booking[];
  onClose: () => void;
  onSave: (b: Booking) => void;
}) {
  const [date, setDate] = useState(booking.date),
    [time, setTime] = useState(booking.time);
  const updated = { ...booking, date, time },
    conflict = conflictFor(updated, bookings);
  return (
    <Modal title="Modify request" onClose={onClose}>
      <p className="dialog-description">
        Find a time that works. The client will see your updated schedule.
      </p>
      <div className="readonly-person">
        <Icon name="person" />
        <div>
          <strong>{booking.client}</strong>
          <span>{services[booking.service].name}</span>
        </div>
        <Icon name="lock" size={17} />
      </div>
      <Summary service={booking.service} />
      <div className="picker-row">
        <PickerField kind="date" value={date} onChange={setDate} />
        <PickerField kind="time" value={time} onChange={setTime} />
      </div>
      <div aria-live="polite" className={`availability ${conflict ? "unavailable" : ""}`}>
        <Icon name={conflict ? "error" : "check_circle"} size={18} />
        {conflict ? `Slot already accepted for ${conflict.client.split(" ")[0]}` : "Slot available"}
      </div>
      <div className="dialog-actions">
        <Button variant="text" onClick={onClose}>
          Cancel
        </Button>
        <Button disabled={!!conflict || !date || !time} onClick={() => onSave(updated)}>
          Save
        </Button>
      </div>
    </Modal>
  );
}
function NewRequest({
  onBack,
  onSend,
}: {
  onBack: () => void;
  onSend: (service: number, date: string, time: string) => void;
}) {
  const [service, setService] = useState<number | null>(null),
    [date, setDate] = useState(""),
    [time, setTime] = useState("");
  return (
    <>
      <header className="appbar">
        <IconButton name="arrow_back" label="Back to requests" onClick={onBack} />
        <h1>New request</h1>
        <span className="private-label">
          <Icon name="lock" size={15} />
          CLIENT
        </span>
      </header>
      <main className="new-content">
        <div className="intro">
          <span className="eyebrow">MAKE TIME FOR YOURSELF</span>
          <h2>What’s the plan?</h2>
          <p>Choose your service. We’ll take care of the rest.</p>
        </div>
        <h3 className="step-heading">
          <span>1</span>Choose a service
        </h3>
        <div className="service-options">
          {services.map((s, i) => (
            <button
              key={s.name}
              aria-pressed={service === i}
              className={`service-option ${service === i ? "chosen" : ""}`}
              onClick={() => setService(i)}
            >
              <span className="service-option-icon">
                <Icon name={s.icon} />
              </span>
              <span>
                <strong>{s.name}</strong>
                <small>
                  {s.duration} min · {s.detail}
                </small>
              </span>
              <span className="service-price">
                {s.price}
                <small>TND</small>
              </span>
              <span className="radio">{service === i && <span />}</span>
            </button>
          ))}
        </div>
        <h3 className="step-heading">
          <span>2</span>Pick your moment
        </h3>
        <div className="picker-row">
          <PickerField kind="date" value={date} onChange={setDate} />
          <PickerField kind="time" value={time} onChange={setTime} />
        </div>
        <Summary service={service} />
        <div className="info-note">
          <Icon name="info" size={19} />
          <p>
            This is a request, not a confirmed booking. The barber may adjust your time before
            accepting.
          </p>
        </div>
        <div className="send-area">
          <Button
            icon="send"
            disabled={service === null || !date || !time}
            onClick={() => service !== null && onSend(service, date, time)}
          >
            Send request
          </Button>
          <p>You can’t edit the date or time after sending.</p>
        </div>
      </main>
    </>
  );
}
export default function App() {
  const [screen, setScreen] = useState<"splash" | "login" | "register" | "home" | "new">("splash");
  const [account, setAccount] = useState<{ role: Role; name: string; phone: string }>({
    role: "CLIENT",
    name: "Ahmed Ben Salah",
    phone: "20123456",
  });
  const [accounts, setAccounts] = useState([
    { role: "CLIENT" as Role, name: "Ahmed Ben Salah", phone: "20123456", password: "barber123" },
    { role: "BARBER" as Role, name: "Amine", phone: "98111222", password: "barber123" },
  ]);
  const [bookings, setBookings] = useState<Booking[]>(seed),
    [filter, setFilter] = useState<Status | "All">("All"),
    [barberTab, setBarberTab] = useState<Status>("Pending");
  const [menu, setMenu] = useState(false),
    [modal, setModal] = useState<{ type: "modify" | "done"; booking: Booking } | null>(null);
  const [snack, setSnack] = useState<{ text: string; error?: boolean } | null>(null);
  useEffect(() => {
    const timer = setTimeout(() => setScreen("login"), 1700);
    return () => clearTimeout(timer);
  }, []);
  useEffect(() => {
    if (snack) {
      const timer = setTimeout(() => setSnack(null), 5000);
      return () => clearTimeout(timer);
    }
  }, [snack]);
  const barber = account.role === "BARBER";
  const visible = bookings
    .filter((b) =>
      barber
        ? b.status === barberTab
        : b.phone === account.phone && (filter === "All" || b.status === filter),
    )
    .sort((a, b) => `${a.date}${a.time}`.localeCompare(`${b.date}${b.time}`));
  const notify = (text: string, error = false) => setSnack({ text, error });
  const accept = (b: Booking) => {
    if (b.status !== "Pending") return;
    if (conflictFor(b, bookings)) return notify("This time slot is already booked", true);
    setBookings((bs) => bs.map((x) => (x.id === b.id ? { ...x, status: "Accepted" } : x)));
    setBarberTab("Accepted");
    notify("Request accepted");
  };
  return (
    <div className="app theme-light">
      <div className={`statusbar ${screen === "splash" ? "on-navy" : ""}`}>
        <span>9:41</span>
        <span>
          <Icon name="signal_cellular_alt" size={16} />
          <Icon name="wifi" size={16} />
          <Icon name="battery_full" size={17} />
        </span>
      </div>
      {screen === "splash" ? (
        <div className="splash">
          <div className="splash-center">
            <Brand large />
            <h1>
              Barber<span>Book</span>
            </h1>
            <p>A little time. A whole new you.</p>
            <div className="loader">
              <span />
            </div>
          </div>
          <span className="splash-footer">LOOK GOOD. FEEL READY.</span>
        </div>
      ) : screen === "login" || screen === "register" ? (
        <Auth
          key={screen}
          register={screen === "register"}
          onBack={() => setScreen("login")}
          onRegister={() => setScreen("register")}
          onLogin={(phone, password) => {
            const found = accounts.find((a) => a.phone === phone && a.password === password);
            if (!found) return false;
            setAccount(found);
            setFilter("All");
            setBarberTab("Pending");
            setScreen("home");
            return true;
          }}
          onCreate={(name, phone, password) => {
            if (accounts.some((a) => a.phone === phone))
              return "This phone number is already registered";
            const created = { role: "CLIENT" as Role, name, phone, password };
            setAccounts((a) => [...a, created]);
            setAccount(created);
            setFilter("All");
            setScreen("home");
            notify("Your client account is ready");
            return null;
          }}
        />
      ) : screen === "new" ? (
        <NewRequest
          onBack={() => setScreen("home")}
          onSend={(service, date, time) => {
            setBookings((bs) => [
              ...bs,
              {
                id: Date.now(),
                client: account.name,
                phone: account.phone,
                service,
                date,
                time,
                status: "Pending",
              },
            ]);
            setFilter("All");
            setScreen("home");
            notify("Request sent. Waiting for the barber.");
          }}
        />
      ) : (
        <>
          <header className="appbar">
            <div className="appbar-title">
              <span className="mini-mark">
                <Icon name="content_cut" size={20} />
              </span>
              <h1>{barber ? "The appointment book" : "My requests"}</h1>
            </div>
            <div className="profile-wrap">
              <button
                className="profile-avatar"
                aria-label="Profile and logout menu"
                aria-expanded={menu}
                onClick={() => setMenu(!menu)}
              >
                {account.name[0]}
              </button>
              {menu && (
                <div className="profile-menu">
                  <strong>{account.name}</strong>
                  <span>{phoneLabel(account.phone)}</span>
                  <small>{barber ? "Barber account" : "Client account"}</small>
                  <button
                    onClick={() => {
                      setMenu(false);
                      setScreen("login");
                      setSnack(null);
                    }}
                  >
                    <Icon name="logout" size={18} />
                    Logout / switch account
                  </button>
                </div>
              )}
            </div>
          </header>
          <main className="home-content">
            <section className={`welcome-card ${barber ? "barber-welcome" : ""}`}>
              <div>
                <span className="eyebrow">
                  {barber ? "BEHIND THE CHAIR" : "A LITTLE SELF-CARE, BOOKED."}
                </span>
                <h2>
                  {barber
                    ? `Let’s make it a good day, ${account.name.split(" ")[0]}.`
                    : `Looking sharp, ${account.name.split(" ")[0]}.`}
                </h2>
                <p>
                  {barber
                    ? `${bookings.filter((b) => b.status === "Pending").length} requests waiting for your touch.`
                    : "Your next fresh start is right here."}
                </p>
              </div>
              <div className="welcome-art">
                <Icon name={barber ? "content_cut" : "chair"} size={52} />
              </div>
              <span className="welcome-deco" />
            </section>
            {barber ? (
              <>
                <div className="section-top">
                  <h2>Your appointments</h2>
                  <span className="live-dot">LIVE BOOK</span>
                </div>
                <div role="tablist" aria-label="Appointment status" className="tabbar">
                  {(["Pending", "Accepted", "Done", "Cancelled"] as Status[]).map((t) => (
                    <button
                      role="tab"
                      aria-selected={barberTab === t}
                      key={t}
                      onClick={() => setBarberTab(t)}
                      className={barberTab === t ? "active" : ""}
                    >
                      {t}
                      {t === "Pending" && (
                        <span>{bookings.filter((b) => b.status === "Pending").length}</span>
                      )}
                    </button>
                  ))}
                </div>
              </>
            ) : (
              <>
                <div className="section-top">
                  <h2>Your appointments</h2>
                  <span>{bookings.filter((b) => b.phone === account.phone).length} total</span>
                </div>
                <div className="filters">
                  {(["All", "Pending", "Accepted", "Done"] as const).map((t) => (
                    <button
                      aria-pressed={filter === t}
                      onClick={() => setFilter(t)}
                      key={t}
                      className={filter === t ? "active" : ""}
                    >
                      {filter === t && <Icon name="check" size={15} />}
                      {t}
                    </button>
                  ))}
                </div>
              </>
            )}
            <div className="list-label">
              <span>{barber ? `${barberTab.toUpperCase()} REQUESTS` : "YOUR BOOKING JOURNEY"}</span>
              <span>
                {visible.length} {visible.length === 1 ? "request" : "requests"}
              </span>
            </div>
            <div className="request-list">
              {visible.map((b) => (
                <RequestCard
                  key={b.id}
                  booking={b}
                  role={account.role}
                  conflict={barber && b.status === "Pending" ? conflictFor(b, bookings) : undefined}
                  onModify={() => setModal({ type: "modify", booking: b })}
                  onAccept={() => accept(b)}
                  onDone={() => setModal({ type: "done", booking: b })}
                  onCancel={() => {
                    if (!barber || b.status !== "Accepted") return;
                    setBookings((bs) =>
                      bs.map((request) =>
                        request.id === b.id && request.status === "Accepted"
                          ? { ...request, status: "Cancelled" }
                          : request,
                      ),
                    );
                    setBarberTab("Cancelled");
                    notify("Request cancelled");
                  }}
                />
              ))}
            </div>
            {!visible.length && <Empty status={barber ? barberTab : filter} client={!barber} />}
            {!!visible.length && (
              <p className="list-footer">
                <Icon name="verified_user" size={15} />
                {barber
                  ? "Only accepted appointments reserve a time slot."
                  : "You’re in good hands. We’ll keep you posted."}
              </p>
            )}
          </main>
          {!barber && (
            <div className="fab-wrap">
              <Button icon="add" onClick={() => setScreen("new")}>
                New request
              </Button>
            </div>
          )}
        </>
      )}
      {modal?.type === "modify" && (
        <Modify
          booking={modal.booking}
          bookings={bookings}
          onClose={() => setModal(null)}
          onSave={(b) => {
            if (conflictFor(b, bookings)) return notify("This time slot is already booked", true);
            setBookings((bs) =>
              bs.map((x) =>
                x.id === b.id
                  ? { ...b, oldDate: x.oldDate || x.date, oldTime: x.oldTime || x.time }
                  : x,
              ),
            );
            setModal(null);
            notify("Request updated");
          }}
        />
      )}
      {modal?.type === "done" && (
        <Modal title="Mark this service as done?" icon="task_alt" onClose={() => setModal(null)}>
          <p className="dialog-description">
            Confirm that {services[modal.booking.service].name.toLowerCase()} for{" "}
            {modal.booking.client.split(" ")[0]} is complete.
          </p>
          <div className="dialog-actions">
            <Button variant="text" onClick={() => setModal(null)}>
              Cancel
            </Button>
            <Button
              onClick={() => {
                setBookings((bs) =>
                  bs.map((b) =>
                    b.id === modal.booking.id && b.status === "Accepted"
                      ? { ...b, status: "Done", completed: new Date().toISOString().slice(0, 10) }
                      : b,
                  ),
                );
                setModal(null);
                setBarberTab("Done");
                notify("Service marked as done");
              }}
            >
              Confirm
            </Button>
          </div>
        </Modal>
      )}
      {snack && (
        <div
          role={snack.error ? "alert" : "status"}
          data-layer={`Snackbar/${snack.error ? "Error" : "Success"}`}
          className={`snackbar ${snack.error ? "error" : ""}`}
        >
          <Icon name={snack.error ? "error" : "check_circle"} size={22} />
          <span>{snack.text}</span>
          <IconButton name="close" label="Dismiss notification" onClick={() => setSnack(null)} />
        </div>
      )}
      <div className={`gesture ${screen === "splash" ? "on-navy" : ""}`}>
        <span />
      </div>
    </div>
  );
}
