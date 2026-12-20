import { useCallback, useEffect, useState } from "react";
import { getKamarKosong, loginUser } from "../api/api";
import RoomCard from "./RoomCard";
import RoomFilterBar from "./RoomFilterBar";

const DEMO_ACCOUNTS = [
  ["Pemilik (admin)", "admin", "admin123"],
  ["Rizky", "rizky", "rizky123"],
  ["Nadia", "nadia", "nadia123"],
  ["Dimas", "dimas", "dimas123"],
];

export default function GuestView({ onLoginSuccess, showNotice }) {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);

  const [tipeFilter, setTipeFilter] = useState("ALL");
  const [vipCapFilter, setVipCapFilter] = useState([]);
  const [kamarList, setKamarList] = useState([]);

  const loadRooms = useCallback(async () => {
    try {
      const data = await getKamarKosong({
        tipe: tipeFilter,
        vipKapasitas: vipCapFilter,
      });
      setKamarList(data);
    } catch (err) {
      showNotice("error", err.message);
    }
  }, [tipeFilter, vipCapFilter, showNotice]);

  useEffect(() => {
    loadRooms();
  }, [loadRooms]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const loggedIn = await loginUser(username.trim(), password);
      setUsername("");
      setPassword("");
      onLoginSuccess(loggedIn);
    } catch (err) {
      showNotice("error", err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="sk-grid-guest">
      <section className="sk-card">
        <h2 className="sk-card-title">Login SmartKos</h2>
        <form onSubmit={handleSubmit}>
          <div className="sk-form-row">
            <label htmlFor="sk-username">Username</label>
            <input
              id="sk-username"
              className="sk-input"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Masukkan username"
              required
            />
          </div>
          <div className="sk-form-row">
            <label htmlFor="sk-password">Password</label>
            <input
              id="sk-password"
              className="sk-input"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Masukkan password"
              required
            />
          </div>
          <button
            type="submit"
            className="sk-btn sk-btn-full"
            disabled={loading}
          >
            {loading ? "Memproses..." : "Masuk"}
          </button>
        </form>

        <div className="sk-demo-box">
          <small className="sk-muted">
            <strong>Akun Demo (klik untuk isi cepat):</strong>
          </small>
          <div className="sk-demo-btns">
            {DEMO_ACCOUNTS.map(([label, u, p]) => (
              <button
                key={u}
                type="button"
                className="sk-btn-outline"
                onClick={() => {
                  setUsername(u);
                  setPassword(p);
                }}
              >
                {label}
              </button>
            ))}
          </div>
        </div>
      </section>

      <section className="sk-card">
        <h2 className="sk-card-title">Daftar Kamar Tersedia</h2>
        <RoomFilterBar
          tipe={tipeFilter}
          setTipe={setTipeFilter}
          vipCaps={vipCapFilter}
          setVipCaps={setVipCapFilter}
          totalCount={kamarList.length}
        />
        {kamarList.length === 0 ? (
          <p className="sk-muted">
            Tidak ada kamar kosong yang sesuai dengan filter.
          </p>
        ) : (
          <div className="sk-rooms-grid">
            {kamarList.map((k) => (
              <RoomCard key={k.nomorKamar} kamar={k} />
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
