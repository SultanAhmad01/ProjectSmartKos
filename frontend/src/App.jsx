import { useCallback, useEffect, useState } from "react";
import "./App.css";
import { getHealth } from "./api/api";
import GuestView from "./components/GuestView";
import Header from "./components/Header";
import PemilikDashboard from "./components/PemilikDashboard";
import PenghuniDashboard from "./components/PenghuniDashboard";
import InvoicePage from "./components/InvoicePage";

function readSavedUser() {
  try {
    const stored = localStorage.getItem("smartkos-user");
    return stored ? JSON.parse(stored) : null;
  } catch {
    localStorage.removeItem("smartkos-user");
    return null;
  }
}

export default function App() {
  const [health, setHealth] = useState({
    ok: false,
    message: "Memeriksa backend...",
  });
  const [user, setUser] = useState(readSavedUser);
  const [notice, setNotice] = useState({ type: "", text: "" });
  const [path, setPath] = useState(window.location.pathname);

  const navigate = useCallback((nextPath) => {
    window.history.pushState({}, "", nextPath);
    setPath(nextPath);
  }, []);

  useEffect(() => {
    const handlePopState = () => setPath(window.location.pathname);
    window.addEventListener("popstate", handlePopState);
    return () => window.removeEventListener("popstate", handlePopState);
  }, []);

  const showNotice = useCallback((type, text) => {
    setNotice({ type, text });
    window.scrollTo({ top: 0, behavior: "smooth" });
  }, []);

  useEffect(() => {
    getHealth()
      .then((data) => setHealth({ ok: true, message: data.message || "Backend aktif" }))
      .catch(() => setHealth({ ok: false, message: "Backend belum terhubung" }));
  }, []);

  const handleLoginSuccess = (loggedInUser) => {
    localStorage.setItem("smartkos-user", JSON.stringify(loggedInUser));
    setUser(loggedInUser);
    showNotice("success", `Selamat datang, ${loggedInUser.nama}!`);
  };

  const handleLogout = () => {
    localStorage.removeItem("smartkos-user");
    setUser(null);
    navigate("/");
    showNotice("success", "Berhasil logout.");
  };

  const invoiceMatch = path.match(/^\/invoice\/([^/]+)$/);
  if (invoiceMatch) {
    return (
      <InvoicePage
        transactionId={decodeURIComponent(invoiceMatch[1])}
        user={user}
        onBack={() => navigate("/")}
      />
    );
  }

  return (
    <div className="sk-app">
      <Header health={health} user={user} onLogout={handleLogout} />

      <main className="sk-main">
        {notice.text && (
          <div className={`sk-alert sk-alert-${notice.type}`}>
            <span>{notice.text}</span>
            <button
              type="button"
              className="sk-btn-outline"
              onClick={() => setNotice({ type: "", text: "" })}
            >
              Tutup
            </button>
          </div>
        )}

        {!user && <GuestView onLoginSuccess={handleLoginSuccess} showNotice={showNotice} />}

        {user?.role === "PEMILIK" && (
          <PemilikDashboard
            user={user}
            showNotice={showNotice}
            onOpenInvoice={(id) => navigate(`/invoice/${encodeURIComponent(id)}`)}
          />
        )}

        {user?.role === "PENGHUNI" && (
          <PenghuniDashboard
            user={user}
            showNotice={showNotice}
            onOpenInvoice={(id) => navigate(`/invoice/${encodeURIComponent(id)}`)}
          />
        )}
      </main>
    </div>
  );
}
