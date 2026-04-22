import http from "k6/http";
import { check, sleep } from "k6";

export const options = {
  vus: 20,
  duration: "30s",
  thresholds: {
    http_req_duration: ["p(95)<500"],
    http_req_failed: ["rate<0.01"],
  },
};

export default function () {
  const portfolioId = __ENV.PORTFOLIO_ID || "00000000-0000-0000-0000-000000000000";
  const token = __ENV.TOKEN || "";
  const res = http.get(`http://localhost:8080/api/v1/portfolios/${portfolioId}/allocation`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  check(res, { "status is 200 or 401": (r) => r.status === 200 || r.status === 401 });
  sleep(1);
}
