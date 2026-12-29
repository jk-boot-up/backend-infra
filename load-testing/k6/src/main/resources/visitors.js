import http from 'k6/http';
import { check } from 'k6';

// Customers arrive at a steady rate, whether the kiosk keeps up or not, just like real people.
export const options = {
  scenarios: {
    visitors: {
      executor: 'constant-arrival-rate',
      rate: Number(__ENV.RATE),
      timeUnit: '1s',
      duration: `${__ENV.SECONDS}s`,
      preAllocatedVUs: 50,
      maxVUs: 150,
    },
  },
  // The promise: 95 of 100 customers are served within 300 milliseconds, and nobody is sent away.
  thresholds: {
    http_req_duration: ['p(95)<300'],
    http_req_failed: ['rate==0'],
  },
};

export default function () {
  const answer = http.get(`http://host.testcontainers.internal:${__ENV.PORT}/order`);
  check(answer, { 'got a snack': (r) => r.status === 200 });
}

export function handleSummary(data) {
  const time = data.metrics.http_req_duration.values;
  const numbers = [data.metrics.http_reqs.values.rate, time.avg, time.med, time['p(95)'], data.metrics.http_req_failed.values.rate];
  return { stdout: numbers.map((n) => n.toFixed(3)).join(' ') };
}
