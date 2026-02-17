Write-Host "Testing Employee Management API" -ForegroundColor Green
Write-Host ""

# Login
Write-Host "1. Login..." -ForegroundColor Yellow
$loginBody = @{ username = "admin"; password = "admin" } | ConvertTo-Json
$loginResponse = Invoke-RestMethod -Uri 'http://localhost:8080/auth/login' -Method Post -Body $loginBody -ContentType 'application/json'
$token = $loginResponse.token
Write-Host "✓ Login successful!" -ForegroundColor Green
Write-Host "Token: $($token.Substring(0,30))..." -ForegroundColor Gray
Write-Host ""

# Get departments
Write-Host "2. Get Departments..." -ForegroundColor Yellow
$headers = @{ Authorization = "Bearer $token" }
$departments = Invoke-RestMethod -Uri 'http://localhost:8080/api/departments' -Method Get -Headers $headers
Write-Host "✓ Retrieved $($departments.Count) departments" -ForegroundColor Green
$departments | ForEach-Object { Write-Host "  - ID $($_.id): $($_.name)" -ForegroundColor Gray }
Write-Host ""

# Get employees
Write-Host "3. Get Employees..." -ForegroundColor Yellow
$employees = Invoke-RestMethod -Uri 'http://localhost:8080/api/employees' -Method Get -Headers $headers
Write-Host "✓ Retrieved $($employees.Count) employees" -ForegroundColor Green
$employees | ForEach-Object { Write-Host "  - ID $($_.id): $($_.name) ($($_.email))" -ForegroundColor Gray }
Write-Host ""

# Create department
Write-Host "4. Create Department..." -ForegroundColor Yellow
$newDept = @{ name = "IT Support"; description = "Technical support team" } | ConvertTo-Json
$createdDept = Invoke-RestMethod -Uri 'http://localhost:8080/api/departments' -Method Post -Headers $headers -Body $newDept -ContentType 'application/json'
Write-Host "✓ Created department: $($createdDept.name) (ID: $($createdDept.id))" -ForegroundColor Green
Write-Host ""

# Create employee
Write-Host "5. Create Employee..." -ForegroundColor Yellow
$newEmp = @{ name = "Alice Brown"; email = "alice.brown@example.com"; department = @{ id = 1 } } | ConvertTo-Json
$createdEmp = Invoke-RestMethod -Uri 'http://localhost:8080/api/employees' -Method Post -Headers $headers -Body $newEmp -ContentType 'application/json'
Write-Host "✓ Created employee: $($createdEmp.name) (ID: $($createdEmp.id))" -ForegroundColor Green
Write-Host ""

Write-Host "All tests passed!" -ForegroundColor Green
Write-Host ""
Write-Host "Swagger UI: http://localhost:8080/swagger" -ForegroundColor Cyan
Write-Host "H2 Console: http://localhost:8080/h2-console" -ForegroundColor Cyan
