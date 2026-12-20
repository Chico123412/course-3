import { test, expect, Page } from '@playwright/test';

/**
 * Unique value for every test run.
 * Useful because rooms/bookings remain in the database.
 */
function uniqueValue(prefix: string): string {
  return `${prefix}-${Date.now()}-${Math.floor(Math.random() * 10000)}`;
}

/**
 * Creates a room through the UI.
 *
 * After successful creation the frontend automatically puts room.id
 * into the booking form.
 */
async function createRoom(
  page: Page,
  capacity: number = 2,
  price: number = 1000
) {
  const roomNumber = `R${Date.now().toString().slice(-7)}`;

  await page
    .getByLabel('Номер кімнати')
    .fill(roomNumber);

  await page
    .getByLabel('Місткість')
    .fill(String(capacity));

  await page
    .getByLabel('Ціна за ніч, грн')
    .fill(String(price));

  await page
    .getByRole('button', {
      name: 'Створити номер'
    })
    .click();

  await expect(
    page.getByTestId('room-result')
  ).toBeVisible();

  await expect(
    page.locator('#room-title')
  ).toContainText(roomNumber);

  await expect(
    page.getByRole('status')
  ).toContainText('Номер створено');

  return roomNumber;
}

/**
 * Creates a booking through the UI.
 */
async function createBooking(
  page: Page,
  nights: number,
  guests: number
) {
  const reference = uniqueValue('STAY');

  await page
    .getByLabel('Код бронювання')
    .fill(reference);

  await page
    .getByLabel('Кількість ночей')
    .fill(String(nights));

  await page
    .getByLabel('Кількість гостей')
    .fill(String(guests));

  await page
    .getByRole('button', {
      name: 'Забронювати'
    })
    .click();

  await expect(
    page.getByTestId('booking-result')
  ).toBeVisible();

  return reference;
}


/* =========================================================
   COMMON SETUP
   ========================================================= */

test.beforeEach(async ({ page }) => {
  await page.goto('/index.html');
});


/* =========================================================
   TEST 1
   Positive scenario:
   create room + create booking
   ========================================================= */

test('creates room and booking successfully', async ({ page }) => {

  await createRoom(page, 2, 1000);

  await createBooking(page, 3, 2);

  // User-visible status
  await expect(
    page.getByTestId('booking-status')
  ).toHaveText('Підтверджено');

  // Actual API status
  await expect(
    page.getByTestId('booking-status')
  ).toHaveAttribute(
    'data-status',
    'CONFIRMED'
  );

  // Booking ID must exist
  await expect(
    page.getByTestId('booking-id')
  ).not.toHaveText('');

  // URL contains created booking ID
  await expect(page).toHaveURL(
    /\?booking=\d+#booking/
  );

  // Successful operation message
  await expect(
    page.getByRole('status')
  ).toHaveText('Бронювання створено.');
});


/* =========================================================
   TEST 2
   Business action + persisted state after reload
   ========================================================= */

test('cancels booking and keeps cancelled status after reload', async ({ page }) => {

  await createRoom(page, 2, 1000);
  await createBooking(page, 3, 2);

  await expect(
    page.getByTestId('booking-status')
  ).toHaveAttribute(
    'data-status',
    'CONFIRMED'
  );

  // Business action
  await page
    .getByRole('button', {
      name: 'Скасувати бронювання'
    })
    .click();

  await expect(
    page.getByTestId('booking-status')
  ).toHaveText('Скасовано');

  await expect(
    page.getByTestId('booking-status')
  ).toHaveAttribute(
    'data-status',
    'CANCELLED'
  );

  // Reload page.
  // Current URL contains ?booking=<id>, therefore
  // frontend loads the booking again from backend.
  await page.reload();

  await expect(
    page.getByTestId('booking-result')
  ).toBeVisible();

  // Persisted state must still be CANCELLED
  await expect(
    page.getByTestId('booking-status')
  ).toHaveText('Скасовано');

  await expect(
    page.getByTestId('booking-status')
  ).toHaveAttribute(
    'data-status',
    'CANCELLED'
  );
});


/* =========================================================
   TEST 3
   Backend business rejection:
   repeated cancellation
   ========================================================= */

test('shows backend error when cancelled booking is cancelled again', async ({ page }) => {

  await createRoom(page, 2, 1000);
  await createBooking(page, 3, 2);

  // First cancellation — valid
  await page
    .getByRole('button', {
      name: 'Скасувати бронювання'
    })
    .click();

  await expect(
    page.getByTestId('booking-status')
  ).toHaveAttribute(
    'data-status',
    'CANCELLED'
  );

  // Second cancellation — business rejection
  await page
    .getByRole('button', {
      name: 'Скасувати бронювання'
    })
    .click();

  const error = page.getByRole('alert');

  await expect(error).toBeVisible();

  await expect(error).not.toHaveText('');

  // Status must remain CANCELLED
  await expect(
    page.getByTestId('booking-status')
  ).toHaveAttribute(
    'data-status',
    'CANCELLED'
  );
});


/* =========================================================
   TEST 4
   Backend business rejection:
   guests exceed room capacity
   ========================================================= */

test('rejects booking when guest count exceeds room capacity', async ({ page }) => {

  // Room allows only 2 guests
  await createRoom(page, 2, 1000);

  const reference = uniqueValue('CAPACITY');

  await page
    .getByLabel('Код бронювання')
    .fill(reference);

  await page
    .getByLabel('Кількість ночей')
    .fill('2');

  // HTML allows up to 4,
  // but backend business rule must reject 3 for capacity=2.
  await page
    .getByLabel('Кількість гостей')
    .fill('3');

  await page
    .getByRole('button', {
      name: 'Забронювати'
    })
    .click();

  const error = page.getByRole('alert');

  await expect(error).toBeVisible();

  await expect(error).not.toHaveText('');

  // No successful booking result should be displayed.
  await expect(
    page.getByTestId('booking-result')
  ).toBeHidden();
});


/* =========================================================
   TEST 5
   Personal business rule:
   discount starts from 7 nights
   ========================================================= */

const discountCases = [
  {
    name: 'discount does not apply for 6 nights',
    nights: 6,
    expectedKopecks: '600000'
  },
  {
    name: '5 percent discount applies for 7 nights',
    nights: 7,
    expectedKopecks: '665000'
  }
];

for (const data of discountCases) {

  test(data.name, async ({ page }) => {

    // 1000 UAH / night
    await createRoom(page, 2, 1000);

    await createBooking(
      page,
      data.nights,
      2
    );

    await expect(
      page.getByTestId('booking-status')
    ).toHaveAttribute(
      'data-status',
      'CONFIRMED'
    );

    /*
     * 6 nights:
     * 1000 × 6 = 6000 UAH = 600000 kopecks
     *
     * 7 nights:
     * 1000 × 7 = 7000 UAH
     * 5% discount = 6650 UAH = 665000 kopecks
     */
    await expect(
      page.getByTestId('booking-total')
    ).toHaveAttribute(
      'data-kopecks',
      data.expectedKopecks
    );
  });
}