import { defineConfig, devices } from '@playwright/test';

export default defineConfig({

  // Папка, у якій знаходяться test files
  testDir: './tests',

  /**
   * Базова адреса SUT C.
   *
   * Завдяки цьому в тестах можна писати:
   *
   * page.goto('/index.html')
   *
   * замість повного URL.
   */
  use: {
    baseURL: 'http://127.0.0.1:8080',

    /**
     * Автоматично створювати screenshot,
     * якщо тест завершився помилкою.
     */
    screenshot: 'only-on-failure',

    /**
     * Зберігати Playwright Trace
     * для тестів, які впали.
     *
     * Trace дозволяє побачити:
     * - actions;
     * - DOM snapshots;
     * - network;
     * - console;
     * - screenshots.
     */
    trace: 'retain-on-failure'
  },

  /**
   * Cross-browser запуск.
   *
   * Один і той самий test suite
   * можна запускати в Chromium і Firefox.
   */
  projects: [
    {
      name: 'chromium',
      use: {
        ...devices['Desktop Chrome']
      }
    },

    {
      name: 'firefox',
      use: {
        ...devices['Desktop Firefox']
      }
    }
  ],

  /**
   * HTML report після виконання тестів.
   */
  reporter: 'html'
});