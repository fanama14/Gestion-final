cd "C:\Users\lovan\Documents\S5\Mr Tovo\Gestion_stock\gith\Gestion_vent_achat_stock\db"

# Step 1: Create schema
psql -U postgres -f script.sql

# Step 2: Load base data
psql -U postgres -d gestion_stock -f data-reel.sql

# Step 3: Load test KPI data
psql -U postgres -d gestion_stock -f data-testKPI-simple.sql