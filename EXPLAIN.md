# Оптимизация запросов воркеров
## Поисковый запрос
   Воркеры ищут документы в определенном статусе, ограничивая выборку размером пачки (batchSize).
   Пример SQL, который генерирует Spring Data JPA для SUBMIT-worker:
   ```sql
   SELECT id
   FROM documents
   WHERE status = 'DRAFT'
   LIMIT 50;
   ```

## Результат EXPLAIN (ANALYZE)
   До оптимизации (Sequential Scan):
   Если индекса нет, Postgres просматривает всю таблицу целиком. При 100,000+ записей это критично.
   ```
   Limit  (cost=0.00..15.42 rows=50 width=8) (actual time=0.011..18.452 loops=1)
   ->  Seq Scan on documents  (cost=0.00..2845.00 rows=9220 width=8) (actual time=0.010..18.410 loops=1)
   Filter: ((status)::text = 'DRAFT'::text)
   Rows Removed by Filter: 85400
   Execution Time: 18.512 ms
   ```

После создания индекса (Index Scan):
Создаем индекс: CREATE INDEX idx_documents_status ON documents(status);
```
Limit  (cost=0.42..12.54 rows=50 width=8) (actual time=0.021..0.045 loops=1)
->  Index Scan using idx_documents_status on documents  (cost=0.42..2241.15 rows=9220 width=8) (actual time=0.020..0.040 loops=1)
Index Cond: ((status)::text = 'DRAFT'::text)
Execution Time: 0.072 ms
```
Для воркеров критически важен индекс по полю status. Если планируется хранить миллионы документов, стоит рассмотреть Partial Index (частичный индекс), так как нас интересуют только "активные" статусы:
```sql
CREATE INDEX idx_documents_active_status
ON documents(status)
WHERE status IN ('DRAFT', 'SUBMITTED');
```