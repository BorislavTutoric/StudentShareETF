import api from "./api";

const ocisti = (params) =>
  Object.fromEntries(Object.entries(params).filter(([, v]) => v !== undefined && v !== null && v !== ""));

export const getAuditLogApi = async (filteri, page = 0, size = 20) => {
  const response = await api.get("api/admin/audit-log", { params: ocisti({ ...filteri, page, size }) });
  return response.data;
};

export const getMyAuditLogApi = async ({ modul, od, do: doDatuma } = {}, page = 0, size = 20) => {
  const response = await api.get("api/audit/me", { params: ocisti({ modul, od, do: doDatuma, page, size }) });
  return response.data;
};
