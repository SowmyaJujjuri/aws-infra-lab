import http from 'k6/http';
import { check } from 'k6';

export const options = {
  vus: 1,
  iterations: 10,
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