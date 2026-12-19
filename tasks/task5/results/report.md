# Task 5. Istio Service Mesh

## 1. Цель работы

Настроить Istio Service Mesh для управления трафиком между двумя
версиями Booking Service. Реализовать Canary Release, Fallback,
Retry, Circuit Breaking и Feature Flag.

## 2. Окружение

- Kubernetes: Minikube.
- Istio: 1.32.1, demo profile.
- Namespace: default.
- Автоматическая инъекция Envoy sidecar включена для default.

## 3. Реализованные механизмы

### Canary Release

Настроено распределение трафика:
- v1 — 90%;
- v2 — 10%.

В тесте выполнено 100 запросов:
- pong-v1 — 88;
- pong-v2 — 12.

Полученное распределение соответствует ожидаемому соотношению
с учётом статистического отклонения.

### Fallback

Реализован переход с v1 на v2 при ошибке v1.
Проверка выполнена с отключёнными репликами v1.

Результат: запрос успешно обслужен версией v2.

### Retry

Настроены повторные попытки:
- attempts: 2;
- perTryTimeout: 1s;
- retryOn: 5xx, connect-failure, refused-stream;
- общий timeout: 5s.

### Circuit Breaking

Настроены ограничения соединений:
- maxConnections: 10;
- http1MaxPendingRequests: 10;
- maxRequestsPerConnection: 10.

Настроено исключение нестабильных endpoints:
- consecutive5xxErrors: 3;
- interval: 5s;
- baseEjectionTime: 30s;
- maxEjectionPercent: 100.

### Feature Flag

Реализована маршрутизация по заголовку
X-Feature-Enabled: true.

При наличии заголовка запрос направляется на v2.

Результат проверки: pong-v2.

## 4. Результаты проверок

| Проверка | Результат |
|---|---|
| Установка Istio | Успешно |
| Sidecar Injection | Успешно |
| Canary Release | 88/12 на 100 запросах |
| Fallback v1 -> v2 | Успешно |
| Feature Flag | Успешно |
| Istio Analyze | Предупреждение IST0133 |

IST0133 предупреждает об использовании EnvoyFilter,
который зависит от внутренних деталей реализации Envoy.
Это предупреждение, а не ошибка применения конфигурации.

Retry и Circuit Breaking настроены в DestinationRule
и VirtualService. Отдельный fault-injection тест этих механизмов
в рамках данного прогона не выполнялся.

## 5. Артефакты

- values-v1.yaml, values-v2.yaml — конфигурации версий сервиса.
- virtual-service.yaml — правила маршрутизации и Retry.
- destination-rule.yaml — subsets и Circuit Breaking.
- envoy-filter.yaml — Feature Flag и Fallback.
- verification.log — результаты основных проверок.
- fallback.log — результат проверки Fallback.
- analyze.log — анализ конфигурации Istio.
- Файлы *-live.yaml — снимки применённых ресурсов Kubernetes.

