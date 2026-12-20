import { formatRupiah } from "../utils/format";

export default function RoomCard({ kamar, actionSlot }) {
  const isVip = kamar.tipeKamar === "VIP";

  return (
    <div className={`sk-room-card ${isVip ? "sk-room-vip" : ""}`}>
      <div className="sk-room-head">
        <div>
          <span
            className={`sk-badge ${isVip ? "sk-badge-vip" : "sk-badge-reg"}`}
          >
            {kamar.tipeKamar}
          </span>
          <h4 className="sk-room-title">Kamar {kamar.nomorKamar}</h4>
        </div>
        <span
          className={`sk-badge ${
            kamar.statusTerisi ? "sk-badge-danger" : "sk-badge-success"
          }`}
        >
          {kamar.statusTerisi ? "Terisi" : "Kosong"}
        </span>
      </div>

      <div className="sk-room-meta">
        <span>
          Kapasitas: <strong>{kamar.kapasitas} Orang</strong>
        </span>
        <span className="sk-price">
          {formatRupiah(kamar.totalHargaSewa)} / bulan
        </span>
      </div>

      {kamar.daftarFasilitas?.length > 0 && (
        <div className="sk-tags">
          {kamar.daftarFasilitas.map((fas, idx) => (
            <span key={fas.kodeFasilitas || idx} className="sk-tag">
              {typeof fas === "string" ? fas : `${fas.namaBarang}${fas.jumlah > 1 ? ` (${fas.jumlah})` : ""}`}
            </span>
          ))}
        </div>
      )}

      {actionSlot && <div className="sk-room-action">{actionSlot}</div>}
    </div>
  );
}
