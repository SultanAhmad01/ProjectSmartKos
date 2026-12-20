import { useCallback, useEffect, useState } from "react";
import {
  ajukanKeluhan,
  bayarTagihan,
  buatKontrak,
  getKamarAktifPenghuni,
  getKamarKosong,
  getKeluhanPenghuni,
  getTagihanPenghuni,
  getTransaksiPenghuni,
} from "../api/api";
import { formatRupiah, getTagihanStatusMeta } from "../utils/format";
import RoomCard from "./RoomCard";
import RoomFilterBar from "./RoomFilterBar";

const TABS = [
  ["kamar", "Kamar Kosong & Sewa"],
  ["tagihan", "Tagihan & Bayar"],
  ["riwayat", "Riwayat Pembayaran"],
  ["keluhan", "Ajukan & Cek Keluhan"],
  ["profil", "Profil Saya"],
];

export default function PenghuniDashboard({ user, showNotice, onOpenInvoice }) {
  const [activeTab, setActiveTab] = useState("kamar");

  // Available rooms + VIP filter
  const [tipeFilter, setTipeFilter] = useState("ALL");
  const [vipCapFilter, setVipCapFilter] = useState([]);
  const [kamarList, setKamarList] = useState([]);
  const [rentTarget, setRentTarget] = useState(null);
  const [rentDurasi, setRentDurasi] = useState(6);

  // Bills & Payment
  const [myTagihan, setMyTagihan] = useState([]);
  const [payTarget, setPayTarget] = useState(null);
  const [payDiskon, setPayDiskon] = useState(0);
  const [payMetode, setPayMetode] = useState("Transfer");
  const [payNominal, setPayNominal] = useState("");
  const [myTransaksi, setMyTransaksi] = useState([]);

  // Active rooms & Complaints
  const [myActiveRooms, setMyActiveRooms] = useState([]);
  const [keluhanRoom, setKeluhanRoom] = useState("");
  const [keluhanDesc, setKeluhanDesc] = useState("");
  const [myKeluhan, setMyKeluhan] = useState([]);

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

  const loadPenghuniData = useCallback(async () => {
    try {
      const [tagihan, activeRooms, keluhan, transaksi] = await Promise.all([
        getTagihanPenghuni(user.nik),
        getKamarAktifPenghuni(user.nik),
        getKeluhanPenghuni(user.nik),
        getTransaksiPenghuni(user.nik),
      ]);
      setMyTagihan(tagihan);
      setMyActiveRooms(activeRooms);
      setMyKeluhan(keluhan);
      setMyTransaksi(transaksi);

      setKeluhanRoom((prev) => {
        if (activeRooms.length === 0) return "";
        if (activeRooms.length === 1) return activeRooms[0].nomorKamar;
        const stillValid = activeRooms.some((r) => r.nomorKamar === prev);
        return stillValid ? prev : activeRooms[0].nomorKamar;
      });
    } catch (err) {
      showNotice("error", err.message);
    }
  }, [user.nik, showNotice]);

  useEffect(() => {
    loadRooms();
  }, [loadRooms]);

  useEffect(() => {
    loadPenghuniData();
  }, [loadPenghuniData]);

  const handleRentSubmit = async (e) => {
    e.preventDefault();
    if (!rentTarget) return;
    try {
      const res = await buatKontrak({
        nikPenghuni: user.nik,
        nomorKamar: rentTarget.nomorKamar,
        tanggalMulai: new Date().toISOString().slice(0, 10),
        durasiBulan: Number(rentDurasi),
        bulanTagihan: "Desember 2026",
      });
      const rentedNo = rentTarget.nomorKamar;
      setRentTarget(null);
      await Promise.all([loadRooms(), loadPenghuniData()]);
      showNotice(
        "success",
        `Berhasil menyewa Kamar ${rentedNo}! Kontrak ${res.kontrak.idKontrak} & Tagihan ${res.tagihan.idTagihan} telah dibuat.`,
      );
    } catch (err) {
      showNotice("error", err.message);
    }
  };

  const handleDiskonChange = (value) => {
    setPayDiskon(value);
    if (payTarget) {
      const discounted = Math.max(
        (payTarget.totalTagihan || 0) - (Number(value) || 0),
        0,
      );
      setPayNominal(String(discounted));
    }
  };

  const handlePaySubmit = async (e) => {
    e.preventDefault();
    if (!payTarget) return;
    try {
      const invoice = await bayarTagihan(payTarget.idTagihan, {
        jumlahBayar: Number(payNominal),
        diskon: Number(payDiskon) || 0,
        metodeBayar: payMetode,
        tanggalBayar: new Date().toISOString().slice(0, 10),
      });
      setPayTarget(null);
      setPayDiskon(0);
      setPayNominal("");
      await loadPenghuniData();
      onOpenInvoice?.(invoice.idTransaksi);
    } catch (err) {
      showNotice("error", err.message);
    }
  };

  const handleKeluhanSubmit = async (e) => {
    e.preventDefault();
    if (!keluhanRoom) {
      showNotice("error", "Anda belum memiliki kamar aktif.");
      return;
    }
    try {
      const res = await ajukanKeluhan({
        nikPenghuni: user.nik,
        nomorKamar: keluhanRoom,
        deskripsi: keluhanDesc.trim(),
      });
      setKeluhanDesc("");
      await loadPenghuniData();
      showNotice(
        "success",
        `Keluhan ${res.idKeluhan} untuk Kamar ${keluhanRoom} berhasil dikirim.`,
      );
    } catch (err) {
      showNotice("error", err.message);
    }
  };

  const discountedPayTotal = payTarget
    ? Math.max((payTarget.totalTagihan || 0) - (Number(payDiskon) || 0), 0)
    : 0;

  return (
    <>
      <div className="sk-tabs">
        {TABS.map(([id, label]) => (
          <button
            key={id}
            type="button"
            className={`sk-tab ${activeTab === id ? "sk-tab-active" : ""}`}
            onClick={() => setActiveTab(id)}
          >
            {label}
          </button>
        ))}
      </div>

      {activeTab === "profil" && (
        <section className="sk-card">
          <h2 className="sk-card-title">Profil Penghuni Kos</h2>
          <pre className="sk-pre">{user.infoProfil}</pre>
        </section>
      )}

      {activeTab === "kamar" && (
        <section className="sk-card">
          <h2 className="sk-card-title">Cek Kamar Kosong & Ajukan Sewa</h2>
          <RoomFilterBar
            tipe={tipeFilter}
            setTipe={setTipeFilter}
            vipCaps={vipCapFilter}
            setVipCaps={setVipCapFilter}
            totalCount={kamarList.length}
          />

          {rentTarget && (
            <form
              onSubmit={handleRentSubmit}
              className="sk-card sk-card-highlight-blue"
            >
              <h3 className="sk-card-title">
                Ajukan Sewa Kamar {rentTarget.nomorKamar} (
                {rentTarget.tipeKamar} — {rentTarget.kapasitas} Orang)
              </h3>
              <div className="sk-form-inline">
                <div>
                  <label>Durasi Sewa (Bulan)</label>
                  <input
                    className="sk-input"
                    type="number"
                    min="1"
                    value={rentDurasi}
                    onChange={(e) => setRentDurasi(e.target.value)}
                    required
                  />
                </div>
                <div>
                  <small className="sk-muted" style={{ display: "block" }}>
                    Estimasi Total Kontrak
                  </small>
                  <strong>
                    {formatRupiah(
                      rentTarget.totalHargaSewa * (Number(rentDurasi) || 1),
                    )}
                  </strong>
                </div>
                <div className="sk-actions-row">
                  <button type="submit" className="sk-btn">
                    Konfirmasi Sewa
                  </button>
                  <button
                    type="button"
                    className="sk-btn-outline"
                    onClick={() => setRentTarget(null)}
                  >
                    Batal
                  </button>
                </div>
              </div>
            </form>
          )}

          {kamarList.length === 0 ? (
            <p className="sk-muted">
              Tidak ada kamar kosong yang cocok dengan filter.
            </p>
          ) : (
            <div className="sk-rooms-grid">
              {kamarList.map((k) => (
                <RoomCard
                  key={k.nomorKamar}
                  kamar={k}
                  actionSlot={
                    <button
                      type="button"
                      className="sk-btn sk-btn-full"
                      onClick={() => {
                        setRentTarget(k);
                        setRentDurasi(6);
                      }}
                    >
                      Ajukan Sewa
                    </button>
                  }
                />
              ))}
            </div>
          )}
        </section>
      )}

      {activeTab === "tagihan" && (
        <section className="sk-card">
          <h2 className="sk-card-title">Tagihan Bulanan Saya</h2>
          <div className="sk-legend">
            <span>Status:</span>
            <span className="sk-badge sk-badge-success">● LUNAS (Aman)</span>
            <span className="sk-badge sk-badge-warn">
              ● BELUM LUNAS (Peringatan Dini)
            </span>
            <span className="sk-badge sk-badge-danger">
              ● TERLAMBAT (Tindakan Mendesak)
            </span>
          </div>
          {payTarget && (
            <div className="sk-modal-backdrop">
              <form
                onSubmit={handlePaySubmit}
                className="sk-payment-modal"
              >
                <div className="sk-payment-modal-head">
                  <span className="sk-eyebrow">KONFIRMASI PEMBAYARAN</span>
                  <h3 className="sk-card-title">
                    Selesaikan tagihan {payTarget.idTagihan}
                  </h3>
                  <p className="sk-muted">Periode {payTarget.bulanTagihan}. Periksa rincian sebelum melanjutkan.</p>
                </div>
              <div className="sk-form-inline">
                <div>
                  <label>Diskon Promo (Rp)</label>
                  <input
                    className="sk-input"
                    type="number"
                    min="0"
                    value={payDiskon}
                    onChange={(e) => handleDiskonChange(e.target.value)}
                  />
                </div>
                <div>
                  <label>Metode Pembayaran</label>
                  <select
                    className="sk-select"
                    value={payMetode}
                    onChange={(e) => setPayMetode(e.target.value)}
                  >
                    <option value="Transfer">Transfer</option>
                    <option value="Tunai">Tunai</option>
                  </select>
                </div>
                <div>
                  <label>Nominal Pembayaran (Rp)</label>
                  <input
                    className="sk-input"
                    type="number"
                    min="0"
                    placeholder={String(discountedPayTotal)}
                    value={payNominal}
                    onChange={(e) => setPayNominal(e.target.value)}
                    required
                  />
                </div>
                <div>
                  <small className="sk-muted" style={{ display: "block" }}>
                    Wajib Bayar Setelah Diskon
                  </small>
                  <strong>{formatRupiah(discountedPayTotal)}</strong>
                </div>
              </div>
              <div className="sk-actions-row" style={{ marginTop: 12 }}>
                <button type="submit" className="sk-btn-success">
                  Bayar Sekarang
                </button>
                <button
                  type="button"
                  className="sk-btn-outline"
                  onClick={() => setPayTarget(null)}
                >
                  Batal
                </button>
              </div>
              </form>
            </div>
          )}

          <div className="sk-table-wrap">
            <table className="sk-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Bulan</th>
                  <th>Nominal</th>
                  <th>Denda</th>
                  <th>Total</th>
                  <th>Status</th>
                  <th>Aksi</th>
                </tr>
              </thead>
              <tbody>
                {myTagihan.map((t) => (
                  <tr key={t.idTagihan}>
                    <td>{t.idTagihan}</td>
                    <td>{t.bulanTagihan}</td>
                    <td>{formatRupiah(t.nominal)}</td>
                    <td>{formatRupiah(t.denda)}</td>
                    <td>{formatRupiah(t.totalTagihan)}</td>
                    {(() => {
                      const meta = getTagihanStatusMeta(t);
                      return (
                        <td>
                          <span className={`sk-badge ${meta.className}`}>
                            {meta.label}
                          </span>
                        </td>
                      );
                    })()}
                    <td>
                      {!t.statusLunas ? (
                        <button
                          type="button"
                          className="sk-btn"
                          onClick={() => {
                            setPayTarget(t);
                            setPayDiskon(0);
                            setPayNominal(String(t.totalTagihan));
                          }}
                        >
                          Bayar
                        </button>
                      ) : (
                        <span className="sk-muted">Lunas</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}

      {activeTab === "riwayat" && (
        <section className="sk-card">
          <div className="sk-section-heading">
            <div>
              <span className="sk-eyebrow">BUKTI PEMBAYARAN</span>
              <h2 className="sk-card-title">Riwayat Pembayaran Saya</h2>
              <p className="sk-muted">Setiap transaksi yang berhasil memiliki invoice yang dapat diunduh kembali.</p>
            </div>
          </div>
          {myTransaksi.length === 0 ? (
            <p className="sk-muted">Belum ada transaksi pembayaran.</p>
          ) : (
            <div className="sk-table-wrap">
              <table className="sk-table">
                <thead>
                  <tr>
                    <th>ID Transaksi</th>
                    <th>Tanggal</th>
                    <th>Tagihan</th>
                    <th>Metode</th>
                    <th>Total Dibayar</th>
                    <th>Invoice</th>
                  </tr>
                </thead>
                <tbody>
                  {myTransaksi.map((trx) => (
                    <tr key={trx.idTransaksi}>
                      <td><strong>{trx.idTransaksi}</strong></td>
                      <td>{trx.tanggalBayar}</td>
                      <td>{trx.idTagihan} · {trx.bulanTagihan}</td>
                      <td>{trx.metodeBayar}</td>
                      <td>{formatRupiah(trx.jumlahDibayar)}</td>
                      <td>
                        <button type="button" className="sk-btn-outline" onClick={() => onOpenInvoice?.(trx.idTransaksi)}>
                          Lihat Invoice
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {activeTab === "keluhan" && (
        <>
          <section className="sk-card">
            <h2 className="sk-card-title">Ajukan Keluhan Fasilitas</h2>
            {myActiveRooms.length === 0 ? (
              <p className="sk-text-danger">
                Anda belum memiliki kontrak sewa kamar yang aktif. Silakan sewa
                kamar terlebih dahulu sebelum mengajukan keluhan.
              </p>
            ) : (
              <form onSubmit={handleKeluhanSubmit}>
                <div className="sk-form-row">
                  <label>Kamar Aktif</label>
                  {myActiveRooms.length === 1 ? (
                    <div className="sk-input sk-input-readonly">
                      Terdeteksi otomatis:{" "}
                      <strong>Kamar {myActiveRooms[0].nomorKamar}</strong> [
                      {myActiveRooms[0].tipeKamar}]
                    </div>
                  ) : (
                    <select
                      className="sk-select"
                      value={keluhanRoom}
                      onChange={(e) => setKeluhanRoom(e.target.value)}
                    >
                      {myActiveRooms.map((r) => (
                        <option key={r.nomorKamar} value={r.nomorKamar}>
                          Kamar {r.nomorKamar} [{r.tipeKamar}]
                        </option>
                      ))}
                    </select>
                  )}
                </div>
                <div className="sk-form-row">
                  <label>Deskripsi Keluhan</label>
                  <textarea
                    className="sk-textarea"
                    rows="3"
                    placeholder="Jelaskan kendala fasilitas di kamar Anda..."
                    value={keluhanDesc}
                    onChange={(e) => setKeluhanDesc(e.target.value)}
                    required
                  />
                </div>
                <button type="submit" className="sk-btn">
                  Kirim Keluhan
                </button>
              </form>
            )}
          </section>

          <section className="sk-card">
            <h3 className="sk-card-title">Status Keluhan Saya</h3>
            {myKeluhan.length === 0 ? (
              <p className="sk-muted">Anda belum pernah mengajukan keluhan.</p>
            ) : (
              <div className="sk-table-wrap">
                <table className="sk-table">
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Kamar</th>
                      <th>Deskripsi</th>
                      <th>Status Perbaikan</th>
                    </tr>
                  </thead>
                  <tbody>
                    {myKeluhan.map((klh) => (
                      <tr key={klh.idKeluhan}>
                        <td>{klh.idKeluhan}</td>
                        <td>{klh.nomorKamar}</td>
                        <td>{klh.deskripsi}</td>
                        <td>
                          <span
                            className={`sk-badge ${
                              klh.statusPerbaikan === "Selesai Diperbaiki"
                                ? "sk-badge-success"
                                : "sk-badge-warn"
                            }`}
                          >
                            {klh.statusPerbaikan}
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        </>
      )}
    </>
  );
}
