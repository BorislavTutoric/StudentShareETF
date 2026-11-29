import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend,
} from "recharts";
import useUcitavanje from "../myActivities/useUcitavanje";
import { getMaterialRequestsStatisticsApi } from "../../services/statisticsService";
import { BOJE_STATUSA, formatProcenat, formatTrajanje, nazivMjeseca, ui } from "./shared";
import { StatCard } from "./charts";

const formatObrada = (sek) => {
  if (sek == null) return "—";
  if (sek < 86400) return formatTrajanje(sek);
  const d = Math.floor(sek / 86400);
  const h = Math.floor((sek % 86400) / 3600);
  return h > 0 ? `${d} d ${h} h` : `${d} d`;
};

const tekstLegende = (v) => <span style={{ color: "#e2e8f0" }}>{v}</span>;

const SERIJE = [
  { kljuc: "odobreno", naziv: "Odobreno", boja: BOJE_STATUSA.odobreno },
  { kljuc: "odbijeno", naziv: "Odbijeno", boja: BOJE_STATUSA.odbijeno },
  { kljuc: "naCekanju", naziv: "Na čekanju", boja: BOJE_STATUSA.naCekanju },
];

function MaterialRequestsStatisticsTab({ od, doDatuma }) {
  const kljuc = `${od ?? ""}|${doDatuma ?? ""}`;
  const rezultat = useUcitavanje(kljuc, () => getMaterialRequestsStatisticsApi(od, doDatuma),
    "Greška pri učitavanju statistike zahtjeva.");
  const podaci = rezultat.data;
  const error = rezultat.kljuc === kljuc ? rezultat.error : null;

  if (error && !podaci) return <div style={ui.error}>{error}</div>;
  if (!podaci) return <div style={ui.message}>Učitavanje statistike...</div>;

  const udio = (n) => formatProcenat(podaci.total === 0 ? 0 : Math.round((1000 * n) / podaci.total) / 10);
  const mjeseci = podaci.months.map((m) => ({
    name: nazivMjeseca(m.month), odobreno: m.approved, odbijeno: m.rejected, naCekanju: m.pending,
  }));
  const moderatori = podaci.moderators.map((m) => ({
    name: m.moderator, odobreno: m.approved, odbijeno: m.rejected,
  }));

  return (
    <div style={{ ...ui.stack, marginTop: 16, opacity: rezultat.kljuc === kljuc ? 1 : 0.6 }}>
      {error && <div style={ui.error}>{error}</div>}

      <div style={ui.cards}>
        <StatCard label="Ukupno zahtjeva" value={podaci.total} sub="postavljenih u periodu" />
        <StatCard label="Odobreno" value={podaci.approved} sub={udio(podaci.approved)} accent={BOJE_STATUSA.odobreno} />
        <StatCard label="Odbijeno" value={podaci.rejected} sub={udio(podaci.rejected)} accent={BOJE_STATUSA.odbijeno} />
        <StatCard label="Na čekanju" value={podaci.pending} sub={udio(podaci.pending)} accent={BOJE_STATUSA.naCekanju} />
        <StatCard label="Prosječno vrijeme obrade" value={formatObrada(podaci.averageProcessingSeconds)}
                  sub={podaci.processedWithDate > 0
                    ? `na osnovu ${podaci.processedWithDate} obrađenih zahtjeva`
                    : "još nema zahtjeva sa upisanim datumom obrade"} />
      </div>

      <p style={{ ...ui.hint, margin: 0 }}>
        Period se odnosi na datum postavljanja zahtjeva. Odbijeni materijali se čuvaju tek od uvođenja ove
        statistike (ranije su brisani), a vrijeme obrade se računa samo za zahtjeve obrađene od tada.
      </p>

      <div style={ui.section}>
        <h3 style={ui.sectionTitle}>Odobreno i odbijeno po mjesecima</h3>
        <p style={ui.hint}>Broj zahtjeva po mjesecu postavljanja, prema trenutnom statusu.</p>
        {mjeseci.length === 0 ? (
          <p style={ui.empty}>Nema zahtjeva u izabranom periodu.</p>
        ) : (
          <div style={{ width: "100%", height: 300 }}>
            <ResponsiveContainer>
              <BarChart data={mjeseci} margin={{ top: 8, right: 16, bottom: 4, left: 0 }}>
                <CartesianGrid vertical={false} strokeDasharray="3 3" stroke={ui.grid} />
                <XAxis dataKey="name" stroke={ui.axis} fontSize={12} />
                <YAxis stroke={ui.axis} allowDecimals={false} fontSize={12} />
                <Tooltip cursor={ui.cursor} contentStyle={ui.tooltip} itemStyle={ui.tooltipItem} labelStyle={ui.tooltipItem} />
                <Legend formatter={tekstLegende} />
                {SERIJE.map((s, i) => (
                  <Bar key={s.kljuc} dataKey={s.kljuc} name={s.naziv} stackId="status" fill={s.boja}
                       stroke="#16213e" strokeWidth={1} maxBarSize={48}
                       radius={i === SERIJE.length - 1 ? [4, 4, 0, 0] : 0} />
                ))}
              </BarChart>
            </ResponsiveContainer>
          </div>
        )}
      </div>

      <div style={ui.section}>
        <h3 style={ui.sectionTitle}>Po moderatoru</h3>
        <p style={ui.hint}>Zahtjevi iz perioda koje je moderator obradio (odobrio ili odbio).</p>
        {podaci.moderators.length === 0 ? (
          <p style={ui.empty}>Nijedan zahtjev iz izabranog perioda još nije obrađen.</p>
        ) : (
          <div style={ui.grid2}>
            <div style={{ width: "100%", height: Math.max(140, moderatori.length * 46 + 60) }}>
              <ResponsiveContainer>
                <BarChart data={moderatori} layout="vertical" margin={{ top: 4, right: 16, bottom: 4, left: 8 }}>
                  <CartesianGrid horizontal={false} strokeDasharray="3 3" stroke={ui.grid} />
                  <XAxis type="number" stroke={ui.axis} allowDecimals={false} fontSize={12} />
                  <YAxis type="category" dataKey="name" stroke={ui.axis} width={150} fontSize={13} tickLine={false} />
                  <Tooltip cursor={ui.cursor} contentStyle={ui.tooltip} itemStyle={ui.tooltipItem} labelStyle={ui.tooltipItem} />
                  <Legend formatter={tekstLegende} />
                  {SERIJE.slice(0, 2).map((s, i) => (
                    <Bar key={s.kljuc} dataKey={s.kljuc} name={s.naziv} stackId="moderator" fill={s.boja}
                         stroke="#16213e" strokeWidth={1} maxBarSize={26}
                         radius={i === 1 ? [0, 4, 4, 0] : 0} />
                  ))}
                </BarChart>
              </ResponsiveContainer>
            </div>

            <div style={{ overflowX: "auto" }}>
              <table style={ui.table}>
                <thead>
                  <tr>
                    <th style={ui.th}>Moderator</th>
                    <th style={{ ...ui.th, ...ui.thNum }}>Obradio</th>
                    <th style={{ ...ui.th, ...ui.thNum }}>Odobrio</th>
                    <th style={{ ...ui.th, ...ui.thNum }}>Odbio</th>
                    <th style={{ ...ui.th, ...ui.thNum }}>Prosj. obrada</th>
                  </tr>
                </thead>
                <tbody>
                  {podaci.moderators.map((m) => (
                    <tr key={m.moderatorId}>
                      <td style={ui.td}>
                        {m.moderator}
                        <div style={{ fontSize: 12, color: "#94a3b8" }}>@{m.username}</div>
                      </td>
                      <td style={{ ...ui.td, ...ui.tdNum }}>{m.processed}</td>
                      <td style={{ ...ui.td, ...ui.tdNum }}>{m.approved}</td>
                      <td style={{ ...ui.td, ...ui.tdNum }}>{m.rejected}</td>
                      <td style={{ ...ui.td, ...ui.tdNum }}>{formatObrada(m.averageProcessingSeconds)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

export default MaterialRequestsStatisticsTab;
