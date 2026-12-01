import api from "./api";

export const getMyActivityApi = async (od, doDatuma) => {
  const params = {};
  if (od) params.od = od;
  if (doDatuma) params["do"] = doDatuma;
  const response = await api.get("api/activity/me", { params });
  return response.data;
};
