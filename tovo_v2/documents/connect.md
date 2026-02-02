docker exec -it postgres_db psql -U postgres -d gestion_stock

# Etape fampidirana donnée 

# Etape 1 
- Ampidiro ilay data-reel.sql 

# Etape 2 
- Ampiasao ny api ao amin'ny test-auth.http hakana an'ilay token 

POST {{baseUrl}}/api/auth/login
Content-Type: application/json

{
  "email": "admin@gestion-stock.local",
  "password": "admin123"
}

# Etape 3 
- Soloy ilay token ao amin'ny test-faker 
- Alefaso ity api ity 

POST {{baseUrl}}/api/admin/generate-data
Authorization: {{adminToken}}
Content-Type: application/json