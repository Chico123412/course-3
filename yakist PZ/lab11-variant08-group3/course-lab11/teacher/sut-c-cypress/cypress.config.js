const { defineConfig } = require('cypress');

module.exports = defineConfig({

  e2e: {
    // Базова адреса SUT B + SUT C
    baseUrl: 'http://127.0.0.1:8080'
  },

  // Папка для screenshot
  screenshotsFolder: 'cypress/screenshots',

  // Папка для відеозаписів тестів, якщо вони ввімкнені
  videosFolder: 'cypress/videos',

  // Автоматично робити screenshot при падінні тесту
  screenshotOnRunFailure: true
});