import { useCallback, useEffect, useState } from "react";
import "./App.css";
import { getHealth } from "./api/api";
import GuestView from "./components/GuestView";
import Header from "./components/Header";
import PemilikDashboard from "./components/PemilikDashboard";
import PenghuniDashboard from "./components/PenghuniDashboard";

export default function App() {
  const [health, setHealth] = useState({
    ok: false,
    message: "Memeriksa backend...",
  });
  const [user, setUser] = useState(null);
  const [notice, setNotice] = useState({ type: "", text: "" });

  const showNotice = useCallback((type, text) => {
    setNotice({ type, text });
    window.scrollTo({ top: 0, behavior: "smooth" });
  }, []);

  useEffect(() => {
    getHealth()
      .then((data) =>
        setHealth({ ok: true, message: data.message || "Backend aktif" }),
      )
      .catch(() =>
        setHealth({ ok: false, message: "Backend belum terhubung" }),
      );
  }, []);

  const handleLoginSuccess = (loggedInUser) => {
    setUser(loggedInUser);
    showNotice("success", `Selamat datang, ${loggedInUser.nama}!`);
  };

  const handleLogout = () => {
    setUser(null);
    showNotice("success", "Berhasil logout.");
  };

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

        {!user && (
          <GuestView
            onLoginSuccess={handleLoginSuccess}
            showNotice={showNotice}
          />
        )}

        {user?.role === "PEMILIK" && (
          <PemilikDashboard user={user} showNotice={showNotice} />
        )}

        {user?.role === "PENGHUNI" && (
          <PenghuniDashboard user={user} showNotice={showNotice} />
        )}
      </main>
    </div>
  );
}
