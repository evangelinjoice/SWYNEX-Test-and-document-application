# Assumptions and decisions

- Supplied practice data is synthetic and is preserved unchanged in `data/`.
- The five movement fields remain `movement_id`, `sku`, `direction`, `quantity`, and `warehouse`.
- Opening stock used in the concurrent test is a clearly labelled synthetic test fixture (100 units), not a supplied business fact.
- Quantity must be a positive integer; direction must be `in` or `out`.
- An outbound movement cannot exceed the available balance.
- Inventory changes are synchronized per service instance to make concurrent calls atomic in this in-memory demonstration.
- The test harness is a local Java demonstration, not a production multi-process inventory service.
- No real customer data, credentials, or production systems are used.
