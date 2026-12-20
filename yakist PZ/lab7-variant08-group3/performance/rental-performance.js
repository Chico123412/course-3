import http from 'k6/http';
import { check, sleep } from 'k6';
import exec from 'k6/execution';

const baseUrl = __ENV.BASE_URL || 'http://127.0.0.1:8080';
const testType = __ENV.TEST_TYPE || 'baseline';

const profiles = {
  baseline: { executor: 'constant-vus', vus: 1, duration: '30s' },
  load: {
    executor: 'ramping-vus',
    startVUs: 1,
    stages: [
      { duration: '15s', target: 10 },
      { duration: '45s', target: 10 },
    ],
  },
  spike: {
    executor: 'ramping-vus',
    startVUs: 1,
    stages: [
      { duration: '5s', target: 30 },
      { duration: '25s', target: 30 },
    ],
  },
};

if (!profiles[testType]) {
  throw new Error(`Unknown TEST_TYPE: ${testType}`);
}

export const options = {
  scenarios: { rental_workflow: profiles[testType] },
  thresholds: {
    http_req_duration: ['p(95)<500'],
    http_req_failed: ['rate<0.01'],
    checks: ['rate>0.99'],
  },
};

const jsonHeaders = { headers: { 'Content-Type': 'application/json' } };

export default function () {
  const suffix = `${Date.now()}-${exec.vu.idInTest}-${exec.scenario.iterationInTest}`;
  const equipmentCode = `K6-EQ-${suffix}`;
  const rentalReference = `K6-RENT-${suffix}`;

  const equipmentResponse = http.post(
    `${baseUrl}/equipment`,
    JSON.stringify({ code: equipmentCode, dailyRate: 10000, stock: 20 }),
    jsonHeaders,
  );

  const equipmentCreated = check(equipmentResponse, {
    'equipment created: status 201': (response) => response.status === 201,
    'equipment created: id returned': (response) => Number(response.json('id')) > 0,
  });

  if (!equipmentCreated) return;

  const equipmentId = equipmentResponse.json('id');
  const equipmentReadResponse = http.get(`${baseUrl}/equipment/${equipmentId}`);
  check(equipmentReadResponse, {
    'equipment read: status 200': (response) => response.status === 200,
    'equipment read: correct id': (response) => response.json('id') === equipmentId,
  });

  const rentalResponse = http.post(
    `${baseUrl}/rentals`,
    JSON.stringify({
      reference: rentalReference,
      equipmentId,
      quantity: 2,
      days: 7,
      premium: false,
    }),
    jsonHeaders,
  );

  const rentalCreated = check(rentalResponse, {
    'rental created: status 201': (response) => response.status === 201,
    'rental created: id returned': (response) => Number(response.json('id')) > 0,
    'rental created: active status': (response) => response.json('status') === 'Active',
    'rental created: total calculated': (response) => response.json('total') === 140000,
    'rental created: deposit calculated': (response) => response.json('deposit') === 21000,
  });

  if (!rentalCreated) return;

  const rentalId = rentalResponse.json('id');
  const activeRentalResponse = http.get(`${baseUrl}/rentals/${rentalId}`);
  check(activeRentalResponse, {
    'active rental read: status 200': (response) => response.status === 200,
    'active rental read: correct id': (response) => response.json('id') === rentalId,
    'active rental read: active status': (response) => response.json('status') === 'Active',
  });

  const returnResponse = http.post(`${baseUrl}/rentals/${rentalId}/return`);
  check(returnResponse, {
    'rental returned: status 200': (response) => response.status === 200,
    'rental returned: returned status': (response) => response.json('status') === 'Returned',
  });

  const returnedRentalResponse = http.get(`${baseUrl}/rentals/${rentalId}`);
  check(returnedRentalResponse, {
    'returned rental read: status 200': (response) => response.status === 200,
    'returned rental read: state persisted': (response) => response.json('status') === 'Returned',
  });

  sleep(0.3);
}
