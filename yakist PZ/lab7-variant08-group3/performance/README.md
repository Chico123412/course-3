# Лабораторна робота №7 — Performance and Load Testing

Інструменти: k6 і Apache JMeter. Тестується REST API SUT B варіанта 08. Обидва інструменти виконують однаковий сценарій з максимально близькими workload profiles.

## Сценарій

Одна ітерація виконує повний цикл роботи з орендою:

1. `POST /equipment` — створення обладнання;
2. `GET /equipment/{equipmentId}` — читання за отриманим `equipmentId`;
3. `POST /rentals` — оформлення оренди;
4. `GET /rentals/{rentalId}` — перевірка активної оренди;
5. `POST /rentals/{rentalId}/return` — повернення;
6. `GET /rentals/{rentalId}` — перевірка статусу `Returned`.

`equipmentId` і `rentalId` беруться з JSON-відповідей попередніх POST-запитів. Коди обладнання й оренди унікальні для кожної ітерації.

## Профілі

| Тип | Налаштування | Призначення |
|---|---|---|
| baseline | 1 користувач, 30 секунд | Мінімальне контрольне навантаження |
| load | вихід на 10 користувачів за 15 секунд, загалом 60 секунд | Робоче навантаження |
| spike | вихід на 30 користувачів за 5 секунд, загалом 30 секунд | Різке пікове навантаження |

## Thresholds

- `p(95) < 500 ms`;
- `error rate < 1%`;
- успішність перевірок `checks > 99%`.

Threshold — критерій прийнятності. У k6 thresholds автоматизовані. У JMeter ті самі критерії оцінюються за HTML Dashboard, а HTTP Response Assertions позначають помилкові статуси та відповіді.

## Запуск SUT

```sh
docker start lab6-postgres
JAVA_TOOL_OPTIONS="-Duser.timezone=UTC" DB_HOST=127.0.0.1 DB_PORT=5433 DB_NAME=rental_variant08_test DB_USER=rental_student DB_PASSWORD=rental_pass mvn spring-boot:run
```

## Встановлення інструментів

```sh
brew install k6
k6 version
brew install jmeter
jmeter --version
```

## Запуски k6 та HTML-звіти

Команди виконуються з кореня проєкту:

```sh
mkdir -p performance/results
```

Baseline:

```sh
K6_WEB_DASHBOARD=true K6_WEB_DASHBOARD_EXPORT=performance/results/baseline-report.html TEST_TYPE=baseline k6 run --summary-export=performance/results/baseline-summary.json performance/rental-performance.js
```

Load:

```sh
K6_WEB_DASHBOARD=true K6_WEB_DASHBOARD_EXPORT=performance/results/load-report.html TEST_TYPE=load k6 run --summary-export=performance/results/load-summary.json performance/rental-performance.js
```

Spike:

```sh
K6_WEB_DASHBOARD=true K6_WEB_DASHBOARD_EXPORT=performance/results/spike-report.html TEST_TYPE=spike k6 run --summary-export=performance/results/spike-summary.json performance/rental-performance.js
```

Іншу адресу API можна передати через `BASE_URL`.

## Запуски JMeter та HTML-звіти

Перед повторним запуском відповідну стару папку звіту й `.jtl`-файл потрібно видалити, тому що JMeter створює HTML Dashboard лише в порожньому каталозі.

Baseline:

```sh
jmeter -n -t performance/jmeter/rental-performance.jmx -Jthreads=1 -JrampUp=1 -Jduration=30 -l performance/results/jmeter-baseline.jtl -e -o performance/results/jmeter-baseline-report
```

Load:

```sh
jmeter -n -t performance/jmeter/rental-performance.jmx -Jthreads=10 -JrampUp=15 -Jduration=60 -l performance/results/jmeter-load.jtl -e -o performance/results/jmeter-load-report
```

Spike:

```sh
jmeter -n -t performance/jmeter/rental-performance.jmx -Jthreads=30 -JrampUp=5 -Jduration=30 -l performance/results/jmeter-spike.jtl -e -o performance/results/jmeter-spike-report
```

JMeter GUI потрібен для демонстрації структури сценарію:

```sh
jmeter -t performance/jmeter/rental-performance.jmx
```

Навантажувальні запуски виконуються тільки в non-GUI mode командою `jmeter -n`.

## Результати

Після всіх запусків значення з консолі k6 та JMeter Dashboard переносяться у [`RESULTS.md`](RESULTS.md).

- average — середній час відповіді;
- p95 — час, швидше якого завершилися 95% запитів;
- request rate — кількість HTTP-запитів за секунду;
- error rate — частка невдалих HTTP-запитів.

Очікувана тенденція: зі зростанням навантаження throughput спочатку збільшується, а response time та p95 можуть погіршуватися. Spike майже не має ramp-up, тому найсильніше проявляє затримки або помилки.
