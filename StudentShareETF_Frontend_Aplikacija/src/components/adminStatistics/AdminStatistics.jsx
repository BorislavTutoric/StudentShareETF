import { useState } from "react";
import { Activity, Users, FileCheck, Share2 } from "lucide-react";
import AdminUsageStatistics from "../admin/AdminUsageStatistics";
import StudentsStatisticsTab from "./StudentsStatisticsTab";
import MaterialRequestsStatisticsTab from "./MaterialRequestsStatisticsTab";
import ParticipationStatisticsTab from "./ParticipationStatisticsTab";
import { isoDatum, prijeDana, ui } from "./shared";

const TABOVI = [
  { kljuc: "koristenje", naziv: "Korištenje aplikacije", ikona: Activity, Komponenta: AdminUsageStatistics, koristiPeriod: true },
  { kljuc: "studenti", naziv: "Studenti", ikona: Users, Komponenta: StudentsStatisticsTab, koristiPeriod: false },
  { kljuc: "zahtjevi", naziv: "Zahtjevi za materijale", ikona: FileCheck, Komponenta: MaterialRequestsStatisticsTab, koristiPeriod: true },
  { kljuc: "ucesce", naziv: "Učešće u dijeljenju", ikona: Share2, Komponenta: ParticipationStatisticsTab, koristiPeriod: true },
];

const PERIODI = [
  { kljuc: "sve", naziv: "Cijelo vrijeme", dana: null },
  { kljuc: "7", naziv: "Zadnjih 7 dana", dana: 7 },
  { kljuc: "30", naziv: "Zadnjih 30 dana", dana: 30 },
  { kljuc: "365", naziv: "Zadnjih 12 mjeseci", dana: 365 },
];

function AdminStatistics() {
  const danas = isoDatum(new Date());
  const [aktivni, setAktivni] = useState(TABOVI[0].kljuc);
  const [od, setOd] = useState(null);
  const [doDatuma, setDoDatuma] = useState(danas);

  const tab = TABOVI.find((t) => t.kljuc === aktivni);
  const { Komponenta } = tab;
  const aktivniPeriod = doDatuma === danas
    ? PERIODI.find((p) => (p.dana == null ? od == null : prijeDana(p.dana - 1) === od))?.kljuc
    : undefined;

  const izaberiPeriod = (p) => {
    setOd(p.dana == null ? null : prijeDana(p.dana - 1));
    setDoDatuma(danas);
  };

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <h2 style={styles.title}>Statistika</h2>
        <div style={styles.tabs} role="tablist">
          {TABOVI.map(({ kljuc, naziv, ikona }) => {
            const Ikona = ikona;
            const izabran = kljuc === aktivni;
            return (
              <button key={kljuc} role="tab" aria-selected={izabran}
                      style={{ ...styles.tab, ...(izabran ? styles.tabActive : {}) }}
                      onClick={() => setAktivni(kljuc)}>
                <Ikona size={16} /> {naziv}
              </button>
            );
          })}
        </div>
      </div>

      {tab.koristiPeriod && (
        <div style={styles.periodBar}>
          <>
            <div style={ui.chips}>
              <span style={ui.chipLabel}>Period</span>
              {PERIODI.map((p) => (
                <button key={p.kljuc} style={{ ...ui.chip, ...(aktivniPeriod === p.kljuc ? ui.chipActive : {}) }}
                        onClick={() => izaberiPeriod(p)}>
                  {p.naziv}
                </button>
              ))}
            </div>
            <div style={{ flex: 1 }} />
            <label style={styles.field}>
              <span style={styles.label}>Od</span>
              <input type="date" style={styles.input} value={od ?? ""} max={doDatuma}
                     onChange={(e) => setOd(e.target.value || null)} />
            </label>
            <label style={styles.field}>
              <span style={styles.label}>Do</span>
              <input type="date" style={styles.input} value={doDatuma} min={od ?? undefined} max={danas} required
                     onChange={(e) => e.target.value && setDoDatuma(e.target.value)} />
            </label>
          </>
        </div>
      )}

      <div role="tabpanel">
        <Komponenta key={aktivni} od={od} doDatuma={doDatuma} />
      </div>
    </div>
  );
}

const styles = {
  container: { padding: 24, color: "#fff" },
  header: {
    display: "flex", justifyContent: "space-between", alignItems: "center", gap: 16, flexWrap: "wrap",
    paddingBottom: 16, borderBottom: "2px solid rgba(255,107,53,0.2)",
  },
  title: { margin: 0, fontSize: 28, fontWeight: 700 },
  tabs: { display: "flex", gap: 6, background: "rgba(255,255,255,0.05)", padding: 4, borderRadius: 12, flexWrap: "wrap" },
  tab: {
    display: "flex", alignItems: "center", gap: 8, background: "transparent", color: "rgba(255,255,255,0.75)",
    border: "none", borderRadius: 9, padding: "9px 14px", fontSize: 14, fontWeight: 600, cursor: "pointer",
    fontFamily: "inherit", transition: "all 0.2s ease",
  },
  tabActive: { background: "rgba(255,107,53,0.18)", color: "#ff6b35", boxShadow: "inset 0 0 0 1px rgba(255,107,53,0.5)" },
  periodBar: {
    display: "flex", gap: 12, flexWrap: "wrap", alignItems: "flex-end", minHeight: 58,
    margin: "16px 0 4px", padding: "12px 16px", background: "rgba(255,255,255,0.04)", borderRadius: 14,
  },
  field: { display: "flex", flexDirection: "column", gap: 6, minWidth: 150 },
  label: { fontSize: 12, color: "#cbd5e1", textTransform: "uppercase", letterSpacing: 0.4, fontWeight: 600 },
  input: {
    background: "rgba(255,255,255,0.08)", color: "#fff", border: "1px solid rgba(255,107,53,0.5)", borderRadius: 10,
    padding: "8px 10px", fontSize: 14, outline: "none", colorScheme: "dark", fontFamily: "inherit",
  },
};

export default AdminStatistics;
