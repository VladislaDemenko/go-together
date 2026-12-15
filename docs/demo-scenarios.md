# Демонстрационные сценарии

## Сценарий 1. Happy path (успешный сквозной сценарий)

**Участники:** Client → Gateway → profile-service → trip-service → request-service → RabbitMQ → notification-service.

### Шаги

1. **Обновить профиль** (создаётся при первом обращении):
   ```bash
   curl -X PUT http://localhost:8080/api/v1/profiles/me \
     -H "X-User-Id: 11111111-1111-1111-1111-111111111111" \
     -H "Idempotency-Key: $(uuidgen)" \
     -H "Content-Type: application/json" \
     -d '{"university":"МГТУ им. Баумана","faculty":"ИУ"}'