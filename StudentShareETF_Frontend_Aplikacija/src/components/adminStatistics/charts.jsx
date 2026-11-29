import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Cell, LabelList,
} from "recharts";
import { BOJA_JEDNA_SERIJA, ui } from "./shared";

export function StatCard({ label, value, sub, accent }) {
  return (
    <div style={{ ...ui.card, ...(accent ? { borderLeft: `4px solid ${accent}` } : {}) }}>
      <div style={ui.cardLabel}>{label}</div>
      <div style={ui.cardValue}>{value}</div>
      {sub && <div style={ui.cardSub}>{sub}</div>}
    </div>
  );
}

export function ChipGroup({ label, options, value, onChange }) {
  return (
    <div style={ui.chips} role="radiogroup" aria-label={label}>
      <span style={ui.chipLabel}>{label}</span>
      {options.map((o) => (
        <button key={String(o.value)} role="radio" aria-checked={value === o.value}
                style={{ ...ui.chip, ...(value === o.value ? ui.chipActive : {}) }}
                onClick={() => onChange(o.value)}>
          {o.label}
        </button>
      ))}
    </div>
  );
}

export function HorizontalBars({ data, formatVrijednosti = (v) => v, domain, tooltipSadrzaj, naziv }) {
  const visina = Math.max(120, data.length * 44 + 40);
  return (
    <div style={{ width: "100%", height: visina }}>
      <ResponsiveContainer>
        <BarChart data={data} layout="vertical" margin={{ top: 4, right: 56, bottom: 4, left: 8 }} barCategoryGap={10}>
          <CartesianGrid horizontal={false} strokeDasharray="3 3" stroke={ui.grid} />
          <XAxis type="number" stroke={ui.axis} domain={domain ?? [0, "auto"]} allowDecimals={false}
                 tickFormatter={formatVrijednosti} fontSize={12} />
          <YAxis type="category" dataKey="name" stroke={ui.axis} width={170} fontSize={13} tickLine={false} />
          <Tooltip cursor={ui.cursor} contentStyle={ui.tooltip} itemStyle={ui.tooltipItem} labelStyle={ui.tooltipItem}
                   formatter={(v, _n, item) => [tooltipSadrzaj ? tooltipSadrzaj(item.payload) : formatVrijednosti(v), naziv]} />
          <Bar dataKey="value" name={naziv} radius={[0, 4, 4, 0]} maxBarSize={26}>
            {data.map((d) => <Cell key={d.name} fill={d.boja ?? BOJA_JEDNA_SERIJA} />)}
            <LabelList dataKey="value" position="right" fill="#fff" fontSize={12} formatter={formatVrijednosti} />
          </Bar>
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}
