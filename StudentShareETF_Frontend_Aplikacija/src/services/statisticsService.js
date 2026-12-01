import api from "./api";

export const getTimePerModuleApi = async (od, doDatuma) => {
  const params = {};
  if (od) params.od = od;
  if (doDatuma) params["do"] = doDatuma;
  const res = await api.get("api/admin/statistics/time-per-module", { params });
  return res.data;
};

export const getUsageApi = async (godina) => {
  const res = await api.get("api/admin/statistics/usage", { params: { godina } });
  return res.data;
};

const periodParams = (od, doDatuma) => {
  const params = {};
  if (od) params.od = od;
  if (doDatuma) params["do"] = doDatuma;
  return params;
};

export const getStudentStatisticsApi = async (samoAktivni = false) => {
  const res = await api.get("api/admin/statistics/students", { params: { samoAktivni } });
  return res.data;
};

export const getMaterialRequestsStatisticsApi = async (od, doDatuma) => {
  const res = await api.get("api/admin/statistics/material-requests", { params: periodParams(od, doDatuma) });
  return res.data;
};

export const getParticipationStatisticsApi = async (od, doDatuma, samoOdobreni = true, samoAktivni = true) => {
  const res = await api.get("api/admin/statistics/participation", {
    params: { ...periodParams(od, doDatuma), samoOdobreni, samoAktivni },
  });
  return res.data;
};
