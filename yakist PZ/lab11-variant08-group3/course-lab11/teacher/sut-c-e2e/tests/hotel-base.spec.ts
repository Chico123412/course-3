import { test, expect } from '@playwright/test';

test('creates room', async ({ page }) => {

  const roomNumber = Date.now().toString().slice(-10);

  console.log(roomNumber);

  await page.goto('/index.html');

  await page
  .getByLabel('Номер кімнати')
  .fill(roomNumber);

  await page
    .getByLabel('Місткість')
    .fill('1');

  await page
    .getByLabel('Ціна за ніч, грн')
    .fill('1000');

  await page
    .getByRole('button', {
      name: 'Створити номер'
    })
    .click();

  await expect(
    page.getByTestId('room-result')
  ).toBeVisible();

  await expect(
  page.getByTestId('booking-status')
).toHaveText('Підтверджено');
});