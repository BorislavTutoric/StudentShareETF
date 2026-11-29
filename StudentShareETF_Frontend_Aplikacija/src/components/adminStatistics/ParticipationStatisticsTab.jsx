import { useState } from "react";
import useUcitavanje from "../myActivities/useUcitavanje";
import { getParticipationStatisticsApi } from "../../services/statisticsService";
import { nazivGodineStudija, NIJE_UNESENO } from "../../constants/godineStudija";
import { BOJA_NIJE_UNESENO, formatProcenat, ui } from "./shared";
import { ChipGroup, HorizontalBars, StatCard } from "./charts";

const UCESNICI = [
  { value: true, label: "Bar jedan odobren materijal" },
  { value: false, label: "Bilo šta postavljeno" },
];
const OSNOVICE = [
  { value: true, label: "Verifikovani i aktivni" },
  { value: false, label: "Svi registrovani" },
];

const uStubice = (grupe, naziv = (n) => n ?? NIJE_UNESENO) =>
  grupe.map((g) => ({
    name: naziv(g.name),
    value: g.percentage,
    ucesnici: g.participants,
    ukupno: g.totalStudents,
    ...(g.name == null ? { boja: BOJA_NIJE_UNESENO } : {}),
  }));

const tooltip = (d) => `${formatProcenat(d.value)} (${d.ucesnici} od ${d.ukupno})`;

function ParticipationStatisticsTab({ od, doDatuma }) {
  const [samoOdobreni, setSamoOdobreni] = useState(true);
  const [samoAktivni, setSamoAktivni] = useState(true);
  const kljuc = `${od ?? ""}|${doDatuma ?? ""}|${samoOdobreni}|${samoAktivni}`;
  const rezultat = useUcitavanje(kljuc,
    () => getParticipationStatisticsApi(od, doDatuma, samoOdobreni, samoAktivni),
    "Greška pri učitavanju statistike učešća.");
  const podaci = rezultat.data;
  const error = rezultat.kljuc === kljuc ? rezultat.error : null;

  if (error && !podaci) return <div style={ui.error}>{error}</div>;
  if (!podaci) return <div style={ui.message}>Učitavanje statistike...</div>;

  const opisUcesnika = podaci.onlyApproved
    ? "studenti sa bar jednim odobrenim materijalom u periodu"
    : "studenti koji su u periodu postavili bar jedan materijal (odobren, odbijen ili na čekanju)";
  const opisOsnovice = podaci.onlyActive ? "verifikovanih i aktivnih studenata" : "svih registrovanih studenata";

  return (
    <div style={{ ...ui.stack, marginTop: 16, opacity: rezultat.kljuc === kljuc ? 1 : 0.6 }}>
      <div style={{ ...ui.stack, gap: 10 }}>
        <ChipGroup label="Učesnik" options={UCESNICI} value={samoOdobreni} onChange={setSamoOdobreni} />
        <ChipGroup label="Osnovica (100%)" options={OSNOVICE} value={samoAktivni} onChange={setSamoAktivni} />
      </div>
      {error && <div style={ui.error}>{error}</div>}

      <div style={ui.cards}>
        <StatCard label="Učešće u dijeljenju" value={formatProcenat(podaci.percentage)}
                  sub={`${podaci.participants} od ${podaci.totalStudents} ${opisOsnovice}`} />
        <StatCard label="Studenata (osnovica)" value={podaci.totalStudents} sub={opisOsnovice} />
        <StatCard label="Podijelili materijal" value={podaci.participants} sub={opisUcesnika} />
      </div>

      {!podaci.onlyApproved && (
        <p style={{ ...ui.hint, margin: 0 }}>
          Odbijeni materijali se čuvaju tek od uvođenja ove statistike, pa se za raniji period
          broje samo odobreni i oni na čekanju.
        </p>
      )}

      {podaci.totalStudents === 0 ? (
        <p style={ui.empty}>Nema studenata za prikaz.</p>
      ) : (
        <div style={ui.grid2}>
          <div style={ui.section}>
            <h3 style={ui.sectionTitle}>Po smjeru</h3>
            <p style={ui.hint}>Procenat studenata smjera koji su podijelili materijal.</p>
            <HorizontalBars data={uStubice(podaci.byMajor)} naziv="Učešće" domain={[0, 100]}
                            formatVrijednosti={formatProcenat} tooltipSadrzaj={tooltip} />
          </div>
          <div style={ui.section}>
            <h3 style={ui.sectionTitle}>Po godini studija</h3>
            <p style={ui.hint}>Procenat studenata godine koji su podijelili materijal.</p>
            <HorizontalBars data={uStubice(podaci.byYear, (n) => nazivGodineStudija(n))} naziv="Učešće"
                            domain={[0, 100]} formatVrijednosti={formatProcenat} tooltipSadrzaj={tooltip} />
          </div>
        </div>
      )}
    </div>
  );
}

export default ParticipationStatisticsTab;
