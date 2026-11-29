import { useState } from "react";
import useUcitavanje from "../myActivities/useUcitavanje";
import { getStudentStatisticsApi } from "../../services/statisticsService";
import { nazivGodineStudija, NIJE_UNESENO } from "../../constants/godineStudija";
import { BOJA_NIJE_UNESENO, formatProcenat, ui } from "./shared";
import { ChipGroup, HorizontalBars, StatCard } from "./charts";

const OSNOVICE = [
  { value: false, label: "Svi registrovani" },
  { value: true, label: "Verifikovani i aktivni" },
];

const uStubice = (stavke, naziv = (n) => n ?? NIJE_UNESENO) =>
  stavke.map((s) => ({
    name: naziv(s.name),
    value: s.count,
    postotak: s.percentage,
    ...(s.name == null ? { boja: BOJA_NIJE_UNESENO } : {}),
  }));

const tooltip = (d) => `${d.value} (${formatProcenat(d.postotak)})`;

function StudentsStatisticsTab() {
  const [samoAktivni, setSamoAktivni] = useState(false);
  const kljuc = String(samoAktivni);
  const rezultat = useUcitavanje(kljuc, () => getStudentStatisticsApi(samoAktivni),
    "Greška pri učitavanju statistike studenata.");
  const podaci = rezultat.data;
  const error = rezultat.kljuc === kljuc ? rezultat.error : null;

  if (error && !podaci) return <div style={ui.error}>{error}</div>;
  if (!podaci) return <div style={ui.message}>Učitavanje statistike...</div>;

  const godine = uStubice(podaci.byYear, (n) => nazivGodineStudija(n));

  return (
    <div style={{ ...ui.stack, marginTop: 16, opacity: rezultat.kljuc === kljuc ? 1 : 0.6 }}>
      <ChipGroup label="Osnovica" options={OSNOVICE} value={samoAktivni} onChange={setSamoAktivni} />
      {error && <div style={ui.error}>{error}</div>}

      <div style={ui.cards}>
        <StatCard label="Ukupno studenata" value={podaci.totalStudents}
                  sub={samoAktivni ? "verifikovani i aktivni nalozi" : "svi registrovani nalozi"} />
      </div>

      {podaci.totalStudents === 0 ? (
        <p style={ui.empty}>Nema studenata za prikaz.</p>
      ) : (
        <>
          <div style={ui.section}>
            <h3 style={ui.sectionTitle}>Po godini studija</h3>
            <HorizontalBars data={godine} naziv="Studenata" tooltipSadrzaj={tooltip} />
          </div>
          <div style={ui.grid2}>
            <div style={ui.section}>
              <h3 style={ui.sectionTitle}>Po smjeru</h3>
              <HorizontalBars data={uStubice(podaci.byMajor)} naziv="Studenata" tooltipSadrzaj={tooltip} />
            </div>
            <div style={ui.section}>
              <h3 style={ui.sectionTitle}>Po studijskom programu</h3>
              <HorizontalBars data={uStubice(podaci.byStudyProgram)} naziv="Studenata" tooltipSadrzaj={tooltip} />
            </div>
          </div>
        </>
      )}
    </div>
  );
}

export default StudentsStatisticsTab;
