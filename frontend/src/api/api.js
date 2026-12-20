const API_BASE_URL =
  import.meta.env.VITE_API_URL || "http://localhost:8080/api";

export async function apiFetch(endpoint, options = {}) {
  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    headers: {
      "Content-Type": "application/json",
      ...options.headers,
    },
    ...options,
  });

  if (!response.ok) {
    let errorMessage = `Request failed with status ${response.status}`;
    try {
      const errorJson = await response.json();
      if (errorJson.error) errorMessage = errorJson.error;
    } catch {
      const errorText = await response.text();
      if (errorText) errorMessage = errorText;
    }
    throw new Error(errorMessage);
  }

  return response.json();
}

const buildKamarQuery = ({ tipe = "", vipKapasitas = [] } = {}) => {
  const params = new URLSearchParams();
  if (tipe && tipe !== "ALL") params.append("tipe", tipe);
  if (Array.isArray(vipKapasitas) && vipKapasitas.length > 0) {
    params.append("vipKapasitas", vipKapasitas.join(","));
  }
  const qs = params.toString();
  return qs ? `?${qs}` : "";
};

// Health
export const getHealth = () => apiFetch("/health");

// Auth
export const loginUser = (username, password) =>
  apiFetch("/auth/login", {
    method: "POST",
    body: JSON.stringify({ username, password }),
  });

// Kamar & Fasilitas (with VIP capacity filter)
export const getAllKamar = (filters) =>
  apiFetch(`/kamar${buildKamarQuery(filters)}`);
export const getKamarKosong = (filters) =>
  apiFetch(`/kamar/kosong${buildKamarQuery(filters)}`);
export const tambahKamar = (payload) =>
  apiFetch("/kamar", { method: "POST", body: JSON.stringify(payload) });
export const tambahFasilitasKamar = (nomorKamar, payload) =>
  apiFetch(`/kamar/${encodeURIComponent(nomorKamar)}/fasilitas`, {
    method: "POST",
    body: JSON.stringify(payload),
  });

// Kontrak Sewa
export const getAllKontrak = () => apiFetch("/kontrak");
export const getKamarAktifPenghuni = (nik) =>
  apiFetch(`/kontrak/penghuni/${encodeURIComponent(nik)}/kamar-aktif`);
export const buatKontrak = (payload) =>
  apiFetch("/kontrak", { method: "POST", body: JSON.stringify(payload) });
export const akhiriKontrak = (idKontrak) =>
  apiFetch(`/kontrak/${encodeURIComponent(idKontrak)}/akhiri`, {
    method: "PATCH",
  });

// Tagihan & Pembayaran
export const getAllTagihan = () => apiFetch("/tagihan");
export const getTagihanPenghuni = (nik) =>
  apiFetch(`/tagihan/penghuni/${encodeURIComponent(nik)}`);
export const getTagihanBelumLunas = (nik) =>
  apiFetch(`/tagihan/belum-lunas/${encodeURIComponent(nik)}`);
export const bayarTagihan = (idTagihan, payload) =>
  apiFetch(`/tagihan/${encodeURIComponent(idTagihan)}/bayar`, {
    method: "POST",
    body: JSON.stringify(payload),
  });
export const validasiTagihan = (idTagihan) =>
  apiFetch(`/tagihan/${encodeURIComponent(idTagihan)}/validasi`, {
    method: "PATCH",
  });

// Keluhan
export const getAllKeluhan = () => apiFetch("/keluhan");
export const getKeluhanPenghuni = (nik) =>
  apiFetch(`/keluhan/penghuni/${encodeURIComponent(nik)}`);
export const ajukanKeluhan = (payload) =>
  apiFetch("/keluhan", { method: "POST", body: JSON.stringify(payload) });
export const updateStatusKeluhan = (idKeluhan, statusBaru) =>
  apiFetch(`/keluhan/${encodeURIComponent(idKeluhan)}/status`, {
    method: "PATCH",
    body: JSON.stringify({ statusBaru }),
  });

// Laporan Keuangan
export const getLaporan = (periode = "Desember 2026", status = "") => {
  const params = new URLSearchParams({ periode });
  if (status) params.append("status", status);
  return apiFetch(`/laporan?${params.toString()}`);
};
