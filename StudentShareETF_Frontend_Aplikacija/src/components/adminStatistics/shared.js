import { MJESECI_KRATKO, isoDatum, prijeDana, formatTrajanje } from "../myActivities/shared";

export { isoDatum, prijeDana, formatTrajanje };

export const nazivMjeseca = (ym) => {
  const [g, m] = ym.split("-").map(Number);
  return `${MJESECI_KRATKO[m - 1]} ${g}`;
};

export const formatProcenat = (v) => `${Number(v ?? 0).toLocaleString("bs-BA", { maximumFractionDigits: 1 })}%`;

export const BOJA_NIJE_UNESENO = "#6b7280";
export const BOJA_JEDNA_SERIJA = "#3987e5";

export const BOJE_STATUSA = {
  odobreno: "#199e70",
  odbijeno: "#d95926",
  naCekanju: "#3987e5",
};

export const ui = {
  section: { background: "rgba(255,255,255,0.04)", borderRadius: 16, padding: 20, border: "1px solid rgba(255,107,53,0.12)" },
  sectionTitle: { margin: "0 0 6px", fontSize: 18, fontWeight: 700, color: "#fff" },
  hint: { margin: "0 0 14px", fontSize: 13, color: "#cbd5e1", lineHeight: 1.5 },
  grid2: { display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(340px, 1fr))", gap: 20 },
  stack: { display: "flex", flexDirection: "column", gap: 20 },
  cards: { display: "flex", gap: 14, flexWrap: "wrap" },
  card: { flex: "1 1 170px", background: "rgba(255,255,255,0.06)", borderRadius: 14, padding: "14px 18px",
          borderLeft: "4px solid #ff6b35" },
  cardLabel: { fontSize: 13, color: "#cbd5e1", marginBottom: 6 },
  cardValue: { fontSize: 24, fontWeight: 800, color: "#fff", fontVariantNumeric: "tabular-nums" },
  cardSub: { fontSize: 12, color: "#94a3b8", marginTop: 4 },
  chips: { display: "flex", gap: 8, flexWrap: "wrap", alignItems: "center" },
  chipLabel: { fontSize: 12, color: "#cbd5e1", textTransform: "uppercase", letterSpacing: 0.4, fontWeight: 600, marginRight: 4 },
  chip: {
    background: "rgba(255,255,255,0.06)", color: "#fff", border: "1px solid rgba(255,255,255,0.15)",
    borderRadius: 999, padding: "6px 14px", fontSize: 13, cursor: "pointer", fontFamily: "inherit",
  },
  chipActive: { background: "rgba(255,107,53,0.18)", borderColor: "#ff6b35", color: "#ff6b35", fontWeight: 600 },
  table: { width: "100%", borderCollapse: "collapse", fontSize: 14 },
  th: { textAlign: "left", padding: "8px 10px", color: "#f7a600", borderBottom: "1px solid rgba(255,255,255,0.15)",
        fontWeight: 600 },
  thNum: { textAlign: "right" },
  td: { padding: "8px 10px", borderBottom: "1px solid rgba(255,255,255,0.08)", color: "#fff" },
  tdNum: { textAlign: "right", fontVariantNumeric: "tabular-nums" },
  message: { padding: 32, textAlign: "center", color: "#cbd5e1" },
  error: { padding: 32, textAlign: "center", color: "#f87171" },
  empty: { color: "#cbd5e1", margin: 0 },
  tooltip: { background: "#1a1a2e", border: "1px solid rgba(255,107,53,0.5)", borderRadius: 8, color: "#fff" },
  tooltipItem: { color: "#fff" },
  axis: "#cbd5e1",
  grid: "rgba(255,255,255,0.08)",
  cursor: { fill: "rgba(255,255,255,0.06)" },
};
