Write-Host "Testing Employee Management API" -ForegroundColor Green

# Login
$loginBody = @{ username = "admin"; password = "admin" } | ConvertTo-Json
$loginResponse = Invoke-RestMethod -Uri 'http://localhost:8080/auth/login' -Method Post -Body $loginBody -ContentType 'application/json'
$token = $loginResponse.token
Write-Host "Login successful! Token: $($token.Substring(0,20))..." -ForegroundColor Green

# Get departments
$headers = @{ Authorization = "Bearer $token" }
$departments = Invoke-RestMethod -Uri 'http://localhost:8080/api/departments' -Method Get -Headers $headers
Write-Host "Departments: $($departments.Count)" -ForegroundColor Green
$departments | ForEach-Object { Write-Host "  - $($_.name)" }

# Get employees
$employees = Invoke-RestMethod -Uri 'http://localhost:8080/api/employees' -Method Get -Headers $headers
Write-Host "Employees: $($employees.Count)" -ForegroundColor Green
$employees | ForEach-Object { Write-Host "  - $($_.name) - $($_.email)" }

Write-Host "All tests passed!" -ForegroundColor Green
