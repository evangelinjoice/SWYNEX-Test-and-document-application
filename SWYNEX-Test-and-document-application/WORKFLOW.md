# Original-to-output workflow

1. Keep the supplied practice CSV, data dictionary, mock input, and validation template under `data/`.
2. Read and preserve the five supplied movement fields without silently replacing missing values.
3. Compile `InventoryService.java` and `InventoryServiceTest.java` using Java 17 or later.
4. Run the test harness, which covers normal movements, invalid outbound, missing/invalid fields, and concurrent outbound requests.
5. Record expected and observed results in `validation-results.csv`; retain console output in `evidence/test-run.txt`.
