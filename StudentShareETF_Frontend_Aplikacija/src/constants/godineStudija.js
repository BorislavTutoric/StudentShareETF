export const GODINE_STUDIJA = [
  { value: 1, label: "1. godina" },
  { value: 2, label: "2. godina" },
  { value: 3, label: "3. godina" },
  { value: 4, label: "4. godina" },
  { value: 5, label: "Master" },
];

export const NIJE_UNESENO = "Nije uneseno";

export const nazivGodineStudija = (godina) => {
  if (godina === null || godina === undefined || godina === "") return NIJE_UNESENO;
  return GODINE_STUDIJA.find((g) => g.value === Number(godina))?.label ?? String(godina);
};
