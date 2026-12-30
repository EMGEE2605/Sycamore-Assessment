import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = 'https://quickpizza.grafana.com';

export const options = {
  stages: [
    { duration: '30s', target: 10 }, // Ramp up from 0 to 10 VUs
    { duration: '1m', target: 10 },  // Hold 10 VUs for 1 minute
    { duration: '15s', target: 0 },  // Ramp down to 0 VUs
  ],
  thresholds: {
    http_req_duration: ['p(95)<800'], // 95% of requests under 800 ms
    http_req_failed: ['rate<0.01'],   // Fewer than 1% failed requests
  },
};

export function setup() {
  const uniqueId = `${Date.now()}_${Math.floor(Math.random() * 100000)}`;
  const username = `k6user_${uniqueId}`;
  const password = `Pass!${uniqueId}`;
  const headers = { 'Content-Type': 'application/json' };

  // 1. Register a unique user
  const registerRes = http.post(
    `${BASE_URL}/api/users`,
    JSON.stringify({ username, password }),
    {
      headers,
      tags: { name: 'POST /api/users' },
    }
  );

  check(registerRes, {
    'setup: register status is 201': (r) => r.status === 201,
  });

  // 2. Log in to obtain an auth token.
  const loginRes = http.post(
    `${BASE_URL}/api/users/token/login`,
    JSON.stringify({ username: 'default', password: '12345678' }),
    {
      headers,
      tags: { name: 'POST /api/users/token/login' },
    }
  );

  const loginOk = check(loginRes, {
    'setup: login status is 200': (r) => r.status === 200,
    'setup: auth token present': (r) => Boolean(r.json('token')),
  });

  if (!loginOk) {
    throw new Error(
      `Login failed: status=${loginRes.status}, body=${loginRes.body}`
    );
  }

  return { token: loginRes.json('token'), registeredUser: username };
}

export default function (data) {
  const headers = {
    'Content-Type': 'application/json',
    Authorization: `Token ${data.token}`,
  };

  // 1. Authenticated GET to list ratings records
  const listRes = http.get(`${BASE_URL}/api/ratings`, {
    headers,
    tags: { name: 'GET /api/ratings' },
  });

  check(listRes, {
    'list ratings status is 200': (r) => r.status === 200,
  });

  // 2. Authenticated POST to create a rating record
  const createRes = http.post(
    `${BASE_URL}/api/ratings`,
    JSON.stringify({
      pizza_id: 1,
      stars: (__ITER % 5) + 1,
    }),
    {
      headers,
      tags: { name: 'POST /api/ratings' },
    }
  );

  check(createRes, {
    'create rating status is 201': (r) => r.status === 201,
  });

  sleep(1);
}
