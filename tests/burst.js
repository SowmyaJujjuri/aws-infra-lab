import http from 'k6/http';
import { check } from 'k6';

export const options = {
  scenarios: {
    burst: {
      executor: 'ramping-arrival-rate',
      startRate: 10,
      timeUnit: '1s',
      preAllocatedVUs: 5,
      stages: [
        { duration: '15s', target: 10 },
        { duration: '1s', target: 50 },
        { duration: '10s', target: 50 },
        { duration: '1s', target: 10 },
        { duration: '15s', target: 10 },
      ],
    },
  },
  thresholds: { checks: ['rate==1'] },
};

export default function () {
  const shortUrl = encodeURIComponent(__ENV.SHORT_URL);
  const response = http.get(
    `http://127.0.0.1:8080/entry?shortUrl=${shortUrl}`,
    { redirects: 0 },
  );

  check(response, {
    'shortener returned 302': (r) => r.status === 302,
  });
}