import { useCallback, useEffect, useState } from "react";
import {
  getAllKamar,
  getAllKeluhan,
  getAllTagihan,
  getAllTransaksi,
  getLaporan,
  tambahKamar,
  updateStatusKeluhan,
  validasiTagihan,
} from "../api/api";
import { formatRupiah, getTagihanStatusMeta } from "../utils/format";
import RoomCard from "./RoomCard";
import RoomFilterBar from "./RoomFilterBar";

const TABS = [
  ["kamar", "Daftar Kamar & Hunian"],
  ["tagihan", "Validasi Pembayaran"],
  ["transaksi", "Riwayat Invoice"],
  ["keluhan", "Keluhan Penghuni"],
  ["laporan", "Laporan Keuangan"],
  ["profil", "Profil Pemilik"],
];

export default function PemilikDashboard({ user, showNotice, onOpenInvoice }) {
  const [activeTab, setActiveTab] = useState("kamar");

  // Kamar & VIP filter
  const [tipeFilter, setTipeFilter] = useState("ALL");
  const [vipCapFilter, setVipCapFilter] = useState([]);
  const [kamarList, setKamarList] = useState([]);
  const [newRoom, setNewRoom] = useState({
    tipe: "VIP",
    nomorKamar: "",
    kapasitas: 1,
  });

  // Tagihan & Keluhan
  const [allTagihan, setAllTagihan] = useState([]);
  const [allKeluhan, setAllKeluhan] = useState([]);
  const [allTransaksi, setAllTransaksi] = useState([]);

  // Laporan Keuangan
  const [laporanMode, setLaporanMode] = useState("RINGKAS");
  const [laporanStatusFilter, setLaporanStatusFilter] = useState("LUNAS");
  const [laporanPeriode, setLaporanPeriode] = useState("Desember 2026");
  const [laporanData, setLaporanData] = useState(null);

  const loadRooms = useCallback(async () => {
    try {
      const data = await getAllKamar({
        tipe: tipeFilter,
        vipKapasitas: vipCapFilter,
      });
      setKamarList(data);
    } catch (err) {
      showNotice("error", err.message);
    }
  }, [tipeFilter, vipCapFilter, showNotice]);

  const loadManagementData = useCallback(async () => {
    try {
      const [tagihan, keluhan, transaksi] = await Promise.all([
        getAllTagihan(),
        getAllKeluhan(),
        getAllTransaksi(),
      ]);
      setAllTagihan(tagihan);
      setAllKeluhan(keluhan);
      setAllTransaksi(transaksi);
    } catch (err) {
      showNotice("error", err.message);
    }
  }, [showNotice]);

  const loadLaporan = useCallback(async () => {
    try {
      const statusParam = laporanMode === "FILTER" ? laporanStatusFilter : "";
      const data = await getLaporan(laporanPeriode, statusParam);
      setLaporanData(data);
    } catch (err) {
      showNotice("error", err.message);
    }
  }, [laporanMode, laporanStatusFilter, laporanPeriode, showNotice]);

  useEffect(() => {
    loadRooms();
  }, [loadRooms]);

  useEffect(() => {
    loadManagementData();
  }, [loadManagementData]);

  useEffect(() => {
    loadLaporan();
  }, [loadLaporan]);

  const handleAddRoom = async (e) => {
    e.preventDefault();
    try {
      await tambahKamar({
        tipe: newRoom.tipe,
        nomorKamar: newRoom.nomorKamar.trim(),
        kapasitas: newRoom.tipe === "VIP" ? Number(newRoom.kapasitas) : 1,
      });
      setNewRoom({ tipe: "VIP", nomorKamar: "", kapasitas: 1 });
      await loadRooms();
      showNotice("success", "Kamar baru berhasil ditambahkan.");
    } catch (err) {
      showNotice("error", err.message);
    }
  };

  const handleValidasi = async (idTagihan) => {
    try {
      const invoice = await validasiTagihan(idTagihan);
      await Promise.all([loadManagementData(), loadLaporan()]);
      showNotice("success", `Tagihan ${idTagihan} berhasil divalidasi dan invoice diterbitkan.`);
      if (invoice?.idTransaksi) {
        onOpenInvoice?.(invoice.idTransaksi);
      }
    } catch (err) {
      showNotice("error", err.message);
    }
  };

  const handleSelesaiKeluhan = async (idKeluhan) => {
    try {
      await updateStatusKeluhan(idKeluhan, "Selesai Diperbaiki");
      await loadManagementData();
      showNotice(
        "success",
        `Status keluhan ${idKeluhan} diperbarui menjadi "Selesai Diperbaiki".`,
      );
    } catch (err) {
      showNotice("error", err.message);
    }
  };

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
          <h2 className="sk-card-title">Profil Pemilik Kos</h2>
          <pre className="sk-pre">{user.infoProfil}</pre>
        </section>
      )}

      {activeTab === "kamar" && (
        <>
          <section className="sk-card">
            <h3 className="sk-card-title">Tambah Kamar Baru</h3>
            <form onSubmit={handleAddRoom} className="sk-form-inline">
              <div>
                <label>Tipe Kamar</label>
                <select
                  className="sk-select"
                  value={newRoom.tipe}
                  onChange={(e) =>
                    setNewRoom({
                      ...newRoom,
                      tipe: e.target.value,
                      kapasitas:
                        e.target.value === "REGULER" ? 1 : newRoom.kapasitas,
                    })
                  }
                >
                  <option value="VIP">VIP</option>
                  <option value="REGULER">Reguler</option>
                </select>
              </div>
              <div>
                <label>Nomor Kamar</label>
                <input
                  className="sk-input"
                  placeholder="Contoh: B-05"
                  value={newRoom.nomorKamar}
                  onChange={(e) =>
                    setNewRoom({ ...newRoom, nomorKamar: e.target.value })
                  }
                  required
                />
              </div>
              {newRoom.tipe === "VIP" && (
                <div>
                  <label>Kapasitas VIP (Orang)</label>
                  <input
                    className="sk-input"
                    type="number"
                    min="1"
                    value={newRoom.kapasitas}
                    onChange={(e) =>
                      setNewRoom({ ...newRoom, kapasitas: e.target.value })
                    }
                    required
                  />
                </div>
              )}
              <button type="submit" className="sk-btn">
                + Tambah Kamar
              </button>
            </form>
          </section>

          <section className="sk-card">
            <h2 className="sk-card-title">Semua Kamar & Status Hunian</h2>
            <RoomFilterBar
              tipe={tipeFilter}
              setTipe={setTipeFilter}
              vipCaps={vipCapFilter}
              setVipCaps={setVipCapFilter}
              totalCount={kamarList.length}
            />
            {kamarList.length === 0 ? (
              <p className="sk-muted">
                Tidak ada kamar yang sesuai dengan filter.
              </p>
            ) : (
              <div className="sk-rooms-grid">
                {kamarList.map((k) => (
                  <RoomCard key={k.nomorKamar} kamar={k} />
                ))}
              </div>
            )}
          </section>
        </>
      )}

      {activeTab === "tagihan" && (
        <section className="sk-card">
          <h2 className="sk-card-title">Validasi Pembayaran Penghuni</h2>
          <p className="sk-muted">
            Rekening Tujuan: <strong>{user.rekeningTujuan}</strong>
          </p>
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
          <div className="sk-table-wrap">
            <table className="sk-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Penghuni</th>
                  <th>NIK</th>
                  <th>Bulan</th>
                  <th>Total Tagihan</th>
                  <th>Status</th>
                  <th>Aksi</th>
                </tr>
              </thead>
              <tbody>
                {allTagihan.map((t) => (
                  <tr key={t.idTagihan}>
                    <td>{t.idTagihan}</td>
                    <td>{t.namaPenghuni}</td>
                    <td>{t.nikPenghuni}</td>
                    <td>{t.bulanTagihan}</td>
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
                          className="sk-btn-success"
                          onClick={() => handleValidasi(t.idTagihan)}
                        >
                          Validasi Lunas
                        </button>
                      ) : (
                        <span className="sk-muted">Terverifikasi</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}

      {activeTab === "transaksi" && (
        <section className="sk-card">
          <div className="sk-section-heading">
            <div>
              <span className="sk-eyebrow">DOKUMEN PEMBAYARAN</span>
              <h2 className="sk-card-title">Riwayat Transaksi & Invoice</h2>
              <p className="sk-muted">Pemilik dapat membuka dan mengunduh ulang bukti pembayaran yang tersimpan.</p>
            </div>
            <span className="sk-summary-count">{allTransaksi.length} transaksi</span>
          </div>
          {allTransaksi.length === 0 ? (
            <p className="sk-muted">Belum ada transaksi pembayaran.</p>
          ) : (
            <div className="sk-table-wrap">
              <table className="sk-table">
                <thead>
                  <tr>
                    <th>ID Transaksi</th>
                    <th>Penghuni</th>
                    <th>Tanggal</th>
                    <th>Tagihan</th>
                    <th>Metode</th>
                    <th>Total Dibayar</th>
                    <th>Invoice</th>
                  </tr>
                </thead>
                <tbody>
                  {allTransaksi.map((trx) => (
                    <tr key={trx.idTransaksi}>
                      <td><strong>{trx.idTransaksi}</strong></td>
                      <td>{trx.namaPenghuni}<br /><small className="sk-muted">{trx.nikPenghuni}</small></td>
                      <td>{trx.tanggalBayar}</td>
                      <td>{trx.idTagihan}<br /><small className="sk-muted">{trx.bulanTagihan}</small></td>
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
        <section className="sk-card">
          <h2 className="sk-card-title">Daftar Keluhan Penghuni</h2>
          {allKeluhan.length === 0 ? (
            <p className="sk-muted">Belum ada keluhan masuk.</p>
          ) : (
            <div className="sk-table-wrap">
              <table className="sk-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Pelapor</th>
                    <th>Kamar</th>
                    <th>Deskripsi</th>
                    <th>Status</th>
                    <th>Aksi</th>
                  </tr>
                </thead>
                <tbody>
                  {allKeluhan.map((klh) => (
                    <tr key={klh.idKeluhan}>
                      <td>{klh.idKeluhan}</td>
                      <td>
                        {klh.pelapor?.nama || "-"}
                        <br />
                        <small className="sk-muted">{klh.pelapor?.nik}</small>
                      </td>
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
                      <td>
                        {klh.statusPerbaikan !== "Selesai Diperbaiki" ? (
                          <button
                            type="button"
                            className="sk-btn-success"
                            onClick={() => handleSelesaiKeluhan(klh.idKeluhan)}
                          >
                            Selesai Diperbaiki
                          </button>
                        ) : (
                          <span className="sk-muted">Selesai</span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {activeTab === "laporan" && (
        <section className="sk-card">
          <h2 className="sk-card-title">Laporan Keuangan Kos</h2>
          <div className="sk-form-inline" style={{ marginBottom: 16 }}>
            <div>
              <label>Periode</label>
              <input
                className="sk-input"
                value={laporanPeriode}
                onChange={(e) => setLaporanPeriode(e.target.value)}
              />
            </div>
            <div>
              <label>Jenis Laporan</label>
              <select
                className="sk-select"
                value={laporanMode}
                onChange={(e) => setLaporanMode(e.target.value)}
              >
                <option value="RINGKAS">1. Ringkas</option>
                <option value="FILTER">2. Filter Status</option>
                <option value="DETAIL">3. Detail</option>
              </select>
            </div>
            {laporanMode === "FILTER" && (
              <div>
                <label>Filter Status</label>
                <select
                  className="sk-select"
                  value={laporanStatusFilter}
                  onChange={(e) => setLaporanStatusFilter(e.target.value)}
                >
                  <option value="LUNAS">LUNAS</option>
                  <option value="BELUM LUNAS">BELUM LUNAS</option>
                </select>
              </div>
            )}
            <button type="button" className="sk-btn" onClick={loadLaporan}>
              Muat Laporan
            </button>
          </div>

          {laporanData && (
            <>
              <div className="sk-stats">
                <div className="sk-stat">
                  <small>Kamar Terisi</small>
                  <strong>{laporanData.jumlahKamarTerisi} Kamar</strong>
                </div>
                <div className="sk-stat">
                  <small>Total Pemasukan</small>
                  <strong className="sk-text-success">
                    {formatRupiah(laporanData.totalPemasukan)}
                  </strong>
                </div>
                <div className="sk-stat">
                  <small>Total Tunggakan</small>
                  <strong className="sk-text-danger">
                    {formatRupiah(laporanData.totalTunggakan)}
                  </strong>
                </div>
              </div>
              <pre className="sk-pre">
                {laporanMode === "DETAIL"
                  ? laporanData.detail
                  : laporanData.ringkasan}
              </pre>
            </>
          )}
        </section>
      )}
    </>
  );
}
