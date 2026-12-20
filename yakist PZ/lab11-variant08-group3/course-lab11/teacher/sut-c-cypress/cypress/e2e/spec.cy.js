describe('Hotel E2E', () => {

  /**
   * Генеруємо унікальний номер кімнати.
   * Поле має обмеження до 10 символів,
   * тому беремо тільки останні 7 цифр timestamp
   * і додаємо префікс R.
   */
  function uniqueRoomNumber() {
    return `R${Date.now().toString().slice(-7)}`;
  }

  /**
   * Генеруємо унікальний код бронювання.
   * Це потрібно, щоб тести не конфліктували
   * між собою через дані, які залишаються в БД.
   */
  function uniqueBookingReference(prefix = 'STAY') {
    return `${prefix}-${Date.now()}-${Math.floor(Math.random() * 1000)}`;
  }

  /**
   * Допоміжна функція для створення номера через UI.
   *
   * Параметри:
   * capacity — місткість номера;
   * price — ціна за ніч у гривнях.
   *
   * Після успішного створення frontend автоматично
   * підставляє ID номера у форму бронювання.
   */
  function createRoom(capacity = 2, price = 1000) {
    const roomNumber = uniqueRoomNumber();

    // Вводимо номер кімнати
    cy.get('input[name="number"]')
      .clear()
      .type(roomNumber);

    // Встановлюємо місткість
    cy.get('input[name="capacity"]')
      .clear()
      .type(String(capacity));

    // Встановлюємо ціну за ніч
    cy.get('input[name="price"]')
      .clear()
      .type(String(price));

    // Натискаємо кнопку створення номера
    cy.contains('button', 'Створити номер')
      .click();

    // Очікуємо, що блок результату стане видимим
    cy.get('[data-testid="room-result"]')
      .should('be.visible');

    // Перевіряємо, що UI показав саме створений номер
    cy.get('#room-title')
      .should('contain.text', 'roomNumber');

    // Перевіряємо повідомлення про успішну операцію
    cy.get('[role="status"]')
      .should('contain.text', 'Номер створено');

    return roomNumber;
  }

  /**
   * Допоміжна функція для створення бронювання через UI.
   *
   * nights — кількість ночей;
   * guests — кількість гостей;
   * prefix — префікс для унікального коду бронювання.
   */
  function createBooking(
    nights = 3,
    guests = 2,
    prefix = 'STAY'
  ) {
    const reference = uniqueBookingReference(prefix);

    // Вводимо код бронювання
    cy.get('input[name="reference"]')
      .clear()
      .type(reference);

    // Вводимо кількість ночей
    cy.get('input[name="nights"]')
      .clear()
      .type(String(nights));

    // Вводимо кількість гостей
    cy.get('input[name="guests"]')
      .clear()
      .type(String(guests));

    // Надсилаємо форму бронювання
    cy.contains('button', 'Забронювати')
      .click();

    return reference;
  }

  /**
   * Виконується перед кожним тестом.
   * Кожен сценарій починається з головної сторінки.
   */
  beforeEach(() => {
    cy.visit('/index.html');
  });

  /**
   * Позитивний E2E-сценарій.
   *
   * 1. Створюємо номер.
   * 2. Створюємо бронювання.
   * 3. Перевіряємо, що бронювання відображається.
   * 4. Перевіряємо статус CONFIRMED.
   */
  it('creates room and booking successfully', () => {
    createRoom(2, 1000);

    createBooking(3, 2);

    // Блок результату бронювання має бути видимим
    cy.get('[data-testid="booking-result"]')
      .should('be.visible');

    // Перевіряємо текст, який бачить користувач
    cy.get('[data-testid="booking-status"]')
      .should('have.text', 'Підтверджено');

    // Перевіряємо фактичний статус, отриманий від API
    cy.get('[data-testid="booking-status"]')
      .should(
        'have.attr',
        'data-status',
        'CONFIRMED'
      );

    // Перевіряємо, що backend створив ID бронювання
    cy.get('[data-testid="booking-id"]')
      .invoke('text')
      .should('not.be.empty');

    // Після створення URL має містити ID бронювання
    cy.url()
      .should('match', /\?booking=\d+#booking/);

    // Перевіряємо повідомлення про успішне створення
    cy.get('[role="status"]')
      .should(
        'have.text',
        'Бронювання створено.'
      );
  });

  /**
   * Бізнес-дія + перевірка persistence після reload.
   *
   * 1. Створюємо бронювання.
   * 2. Скасовуємо його через UI.
   * 3. Перевіряємо статус CANCELLED.
   * 4. Перезавантажуємо сторінку.
   * 5. Перевіряємо, що статус зберігся.
   */
  it('cancels booking and keeps cancelled state after reload', () => {
    createRoom(2, 1000);

    createBooking(3, 2);

    // Перевіряємо початковий статус
    cy.get('[data-testid="booking-status"]')
      .should(
        'have.attr',
        'data-status',
        'CONFIRMED'
      );

    // Виконуємо бізнес-дію через UI
    cy.contains(
      'button',
      'Скасувати бронювання'
    )
      .click();

    // Перевіряємо відображуваний і технічний статус
    cy.get('[data-testid="booking-status"]')
      .should('have.text', 'Скасовано')
      .and(
        'have.attr',
        'data-status',
        'CANCELLED'
      );

    // Перезавантажуємо сторінку
    cy.reload();

    // Після reload frontend повторно завантажує
    // бронювання з backend за ID із URL
    cy.get('[data-testid="booking-result"]')
      .should('be.visible');

    // Перевіряємо, що статус справді збережений у системі
    cy.get('[data-testid="booking-status"]')
      .should('have.text', 'Скасовано')
      .and(
        'have.attr',
        'data-status',
        'CANCELLED'
      );
  });

  /**
   * Негативний E2E-сценарій:
   * повторне скасування вже скасованого бронювання.
   *
   * Backend повинен відхилити операцію,
   * а UI — показати повідомлення про помилку.
   */
  it('shows backend error when cancelled booking is cancelled again', () => {
    createRoom(2, 1000);

    createBooking(3, 2);

    // Перше скасування — дозволена операція
    cy.contains(
      'button',
      'Скасувати бронювання'
    )
      .click();

    cy.get('[data-testid="booking-status"]')
      .should(
        'have.attr',
        'data-status',
        'CANCELLED'
      );

    /**
     * Перехоплюємо HTTP-запит повторного скасування.
     * Це не mock: запит усе одно йде в реальний backend.
     * Ми лише спостерігаємо за ним.
     */
    cy.intercept(
      'POST',
      '/bookings/*/cancel'
    ).as('cancelAgain');

    // Повторно намагаємося скасувати бронювання
    cy.contains(
      'button',
      'Скасувати бронювання'
    )
      .click();

    // Перевіряємо, що backend повернув business conflict
    cy.wait('@cancelAgain')
      .its('response.statusCode')
      .should('eq', 409);

    // UI має показати повідомлення про помилку
    cy.get('[role="alert"]')
      .should('be.visible')
      .and('not.be.empty');

    // Статус бронювання не повинен змінитися
    cy.get('[data-testid="booking-status"]')
      .should(
        'have.attr',
        'data-status',
        'CANCELLED'
      );
  });

  /**
   * Ще один негативний сценарій:
   * кількість гостей перевищує місткість номера.
   *
   * HTML дозволяє ввести 3 гостей,
   * але backend повинен перевірити бізнес-правило
   * і відхилити бронювання.
   */
  it('rejects booking when guest count exceeds room capacity', () => {
    // Створюємо номер місткістю лише 2 особи
    createRoom(2, 1000);

    const reference =
      uniqueBookingReference('CAPACITY');

    cy.get('input[name="reference"]')
      .clear()
      .type(reference);

    cy.get('input[name="nights"]')
      .clear()
      .type('2');

    // Вводимо 3 гостей при місткості номера 2
    cy.get('input[name="guests"]')
      .clear()
      .type('3');

    // Спостерігаємо за реальним POST /bookings
    cy.intercept(
      'POST',
      '/bookings'
    ).as('invalidBooking');

    cy.contains(
      'button',
      'Забронювати'
    )
      .click();

    // Backend повинен повернути business conflict
    cy.wait('@invalidBooking')
      .its('response.statusCode')
      .should('eq', 409);

    // UI має показати помилку
    cy.get('[role="alert"]')
      .should('be.visible')
      .and('not.be.empty');

    // Результат успішного бронювання не повинен з'явитися
    cy.get('[data-testid="booking-result"]')
      .should('not.be.visible');
  });

  /**
   * Набори даних для перевірки персонального бізнес-правила.
   *
   * Правило:
   * від 7 ночей backend застосовує знижку 5%.
   *
   * Ціна номера — 1000 грн за ніч.
   *
   * 6 ночей:
   * 1000 × 6 = 6000 грн = 600000 копійок.
   *
   * 7 ночей:
   * 1000 × 7 = 7000 грн.
   * Після знижки 5% = 6650 грн = 665000 копійок.
   */
  const discountCases = [
    {
      title: 'does not apply discount for 6 nights',
      nights: 6,
      expectedKopecks: '600000'
    },
    {
      title: 'applies 5 percent discount for 7 nights',
      nights: 7,
      expectedKopecks: '665000'
    }
  ];

  /**
   * Параметризована перевірка персонального правила.
   * Один і той самий сценарій запускається
   * з двома різними наборами даних.
   */
  discountCases.forEach(
    ({
      title,
      nights,
      expectedKopecks
    }) => {

      it(title, () => {
        // Номер коштує 1000 грн за ніч
        createRoom(2, 1000);

        // Створюємо бронювання для 6 або 7 ночей
        createBooking(
          nights,
          2,
          `DISC-${nights}`
        );

        // Бронювання має бути успішним
        cy.get('[data-testid="booking-status"]')
          .should(
            'have.attr',
            'data-status',
            'CONFIRMED'
          );

        /**
         * Перевіряємо не форматований текст у гривнях,
         * а технічне значення total у копійках.
         */
        cy.get('[data-testid="booking-total"]')
          .should(
            'have.attr',
            'data-kopecks',
            expectedKopecks
          );
      });

    }
  );

});