export default function Header({ health, user, onLogout }) {
  return (
    <header className="sk-header">
      <div className="sk-brand">
        <h1>SMARTKOS</h1>
        <span
          className={`sk-status ${health.ok ? "sk-status-ok" : "sk-status-err"}`}
        >
          {health.ok ? "● " : "○ "}
          {health.message}
        </span>
      </div>

      {user && (
        <div className="sk-user-bar">
          <span className="sk-user-name">
            <strong>{user.nama}</strong>{" "}
            <span className="sk-badge sk-badge-vip">{user.role}</span>
          </span>
          <button type="button" className="sk-btn-danger" onClick={onLogout}>
            Logout
          </button>
        </div>
      )}
    </header>
  );
}
